package main.model;

import java.util.*;

/**
 * Golpe planificado por el Don. Guarda sus datos, su plantilla de roles, su material, sus dependencias con otras misiones y sus ejecuciones, y calcula su estado.
 *
 * @author Adrià
 */
public class Mision{
    /** Duración en horas si no se indica otra. */
    public static final int DURACION_POR_DEFECTO = 12;

    private final String nombreClave;
    private String ubicacion;
    private long botin;
    private double probFracaso;
    private int duracion;
    private TEstado estado;

    private final List<Mision> prerrequisitos = new ArrayList<>();
    private final List<Mision> dependientes = new ArrayList<>();
    private final List<PlantillaRol> plantillasRol = new ArrayList<>();
    private final List<RequisitoMaterial> requisitosMateriales = new ArrayList<>();
    private final List<Ejecucion> ejecuciones = new ArrayList<>();
    
    /**
     * Crea una misión con sus datos básicos y su plantilla de roles. Si no se indica duración, usa la duración por defecto.
     *
     * @param nombreClave nombre en clave, único por misión
     * @param ubicacion ubicación del golpe (opcional)
     * @param botin botín que se obtiene si la misión tiene éxito
     * @param probFracaso probabilidad de fracaso k (%) con la plantilla óptima (0 - 100)
     * @param duracion horas de juego que tarda una ejecución, o {@code null} para usar {@link #DURACION_POR_DEFECTO}
     * @param plantilla cantidad de secuaces que pide la plantilla por cada rol
     * @throws IllegalArgumentException si el nombre clave es nulo o vacío, el botín no es mayor que 0, la probabilidad de fracaso no está entre 0 y 100, la duración no es mayor que 0, o la plantilla es nula, está vacía, tiene cantidades no positivas o no incluye el rol CONDUCTOR
     */
    public Mision(String nombreClave, String ubicacion, long botin, double probFracaso, Integer duracion, Map<TRol, Integer> plantilla){
        if(nombreClave == null || nombreClave.trim().length() == 0){
            throw new IllegalArgumentException("El nombre clave de la mision no puede ser nulo ni estar vacio.");   
        }

        if(botin <= 0){
            throw new IllegalArgumentException("El botin de la mision ha de ser mayor que 0.");   
        }

        if(!(probFracaso >= 0.0 && probFracaso <= 100.0)){
            throw new IllegalArgumentException("La probabilidad de fracaso de la mision ha de estar entre 0 y 100.");   
        }

        if(duracion != null && duracion <= 0){
            throw new IllegalArgumentException("La duracion de la mision ha de ser mayor que 0.");   
        }

        validarPlantilla(plantilla);

        this.nombreClave = nombreClave;
        this.ubicacion = ubicacion;
        this.botin = botin; 
        this.probFracaso = probFracaso;

        if(duracion != null){
            this.duracion = duracion;
        } else{
            this.duracion = DURACION_POR_DEFECTO;
        }

        for (Map.Entry<TRol, Integer> entry : plantilla.entrySet()){
            this.plantillasRol.add(new PlantillaRol(this, entry.getKey(), entry.getValue()));
        }

        actualizarEstado();
    }
    
    //getters
    /** Devuelve el nombre en clave de la misión. */
    public String getNombreClave(){
        return nombreClave;
    }

    /** Devuelve la ubicación de la misión. */
    public String getUbicacion(){
        return ubicacion;
    }

    /** Devuelve el botín de la misión. */
    public long getBotin(){
        return botin;
    }

    /** Devuelve la probabilidad de fracaso de la misión. */
    public double getProbFracaso(){
        return probFracaso;
    }

    /** Devuelve la duración de la misión en horas de juego. */
    public int getDuracion(){
        return duracion;
    }

    /** Devuelve el estado actual de la misión. */
    public TEstado getEstado(){
        return estado;
    }

    /** Devuelve la lista no modificable de prerrequisitos de la misión. */
    public List<Mision> getPrerrequisitos(){
        return  Collections.unmodifiableList(prerrequisitos);
    }

    /** Devuelve la lista no modificable de misiones dependientes. */
    public List<Mision> getDependientes(){
        return Collections.unmodifiableList(dependientes);
    }

    /** Devuelve la lista no modificable de líneas de la plantilla de roles. */
    public List<PlantillaRol> getPlantillasRol(){
        return Collections.unmodifiableList(plantillasRol);
    }

    /** Devuelve la lista no modificable de requisitos de material de la misión. */
    public List<RequisitoMaterial> getRequisitosMateriales(){
        return Collections.unmodifiableList(requisitosMateriales);
    }

    /** Devuelve la lista no modificable de ejecuciones de la misión. */
    public List<Ejecucion> getEjecuciones(){
        return Collections.unmodifiableList(ejecuciones);
    }

    //setters
    /** Modifica la ubicación de la misión. */
    public void setUbicacion(String ubicacion){
        comprobarEditable();
        this.ubicacion = ubicacion;
    }

    /** Modifica el botín de la misión. */
    public void setBotin(long botin){
        comprobarEditable();
        if (botin <= 0) {
            throw new IllegalArgumentException("El botin de la mision ha de ser mayor que 0.");
        }
        this.botin = botin;
    }

    /** Modifica la probabilidad de fracaso de la misión. */
    public void setProbFracaso(double probFracaso){
        comprobarEditable();
        if (!(probFracaso >= 0.0 && probFracaso <= 100.0)) {
            throw new IllegalArgumentException("La probabilidad de fracaso de la mision ha de estar entre 0 y 100.");
        }
        this.probFracaso = probFracaso;
    }

    /** Modifica la duración de la misión en horas de juego. */
    public void setDuracion(Integer duracion){
        comprobarEditable();
        if (duracion != null && duracion <= 0) {
            throw new IllegalArgumentException("La duracion de la mision ha de ser mayor que 0.");
        }
        if(duracion != null){
            this.duracion = duracion;
        } else{
            this.duracion = DURACION_POR_DEFECTO;
        }
    }

    /**
     * Comprueba si se puede modificar la misión y lanza una excepción si la misión ya tiene ejecuciones (a partir de ese momento ya no se puede editar).
     *
     * @throws IllegalStateException si la misión ya tiene ejecuciones registradas
     */
    public void comprobarEditable(){
        if (tieneEjecuciones()) {
            throw new IllegalStateException("No se puede editar una mision que ya ha sido ejecutada.");
        }
    }

    /**
     * Indica si se ha ejecutado alguna vez.
     *
     * @return {@code true} si la misión tiene al menos una ejecución, {@code false} en caso contrario
     */
    public boolean tieneEjecuciones(){
        return !ejecuciones.isEmpty();
    }

    /**
     * Atributo derivado: número de ejecuciones terminadas.
     *
     * @return número de ejecuciones cuyo resultado no es {@link TResultado#EN_CURSO}
     */
    public int getNumIntentos(){
        int count = 0;
        for (Ejecucion e : ejecuciones) {
            if (e.getResultado() != TResultado.EN_CURSO) {
                count++;
            }
        }
        return count;
    }

    /**
     * Atributo derivado: número de ejecuciones con resultado FRACASO.
     *
     * @return número de ejecuciones con resultado {@link TResultado#FRACASO}
     */
    public int getNumFracasos(){
        int count = 0;
        for (Ejecucion e : ejecuciones) {
            if (e.getResultado() == TResultado.FRACASO) {
                count++;
            }
        }
        return count;
    }

    /**
     * Atributo derivado: número total de secuaces que pide la plantilla (N).
     *
     * @return suma de las cantidades de todos los roles de la plantilla
     */
    public int getPersonalTotal(){
        int total = 0;
        for (PlantillaRol p : plantillasRol) {
            total += p.getCantidad();
        }
        return total;
    }

    /**
     * Cantidad de secuaces que pide la plantilla para un rol (0 si no está).
     *
     * @param rol rol que se consulta
     * @return cantidad de secuaces requerida para {@code rol}, o 0 si no está en la plantilla
     */
    public int getCantidadRol(TRol rol){
        for (PlantillaRol p : plantillasRol) {
            if (p.getRol() == rol) {
                return p.getCantidad();
            }
        }
        return 0;
    }

    /**
     * Recalcula el estado: EN_CURSO si hay una ejecución en curso, COMPLETADA si alguna tuvo éxito (y entonces recalcula sus dependientes), FALLIDA si se ejecutó sin éxito y, si no, BLOQUEADA o DISPONIBLE según sus prerrequisitos.
     */
    public void actualizarEstado(){
        if (tieneEjecuciones()) {
            boolean exito = false;
            boolean seHaEjecutado = false;

            for (Ejecucion e : ejecuciones) {
                if (e.estaEnCurso()) {
                    this.estado = TEstado.EN_CURSO;
                    return;
                }
                if (e.getResultado() == TResultado.EXITO) {
                    exito = true;
                }
                seHaEjecutado = true;
            }

            if (exito) {
                this.estado = TEstado.COMPLETADA;
                for (Mision dep : dependientes) {
                    dep.actualizarEstado(); //se recalcula el estado de las dependientes
                }
                return;
            } else if (seHaEjecutado) {
                this.estado = TEstado.FALLIDA;
                return;
            }
        }

        for (Mision pre : prerrequisitos) {
            if (pre.getEstado() != TEstado.COMPLETADA) {
                this.estado = TEstado.BLOQUEADA;
                return;
            }
        }

        this.estado = TEstado.DISPONIBLE;
    }

    /**
     * Añade una dependencia en los dos sentidos. Rechaza nulos, la propia misión, repetidos y dependencias que formarían un ciclo.
     *
     * @param m misión que se añade como prerrequisito
     * @throws IllegalStateException si la misión ya tiene ejecuciones registradas
     * @throws IllegalArgumentException si {@code m} es nula, es la propia misión, ya es un prerrequisito o formaría un ciclo de dependencias
     */
    public void añadirPrerrequisito(Mision m) {
        comprobarEditable(); 

        if (m == null) {
            throw new IllegalArgumentException("El prerrequisito no puede ser nulo.");
        }
        if (m == this || m.getNombreClave().equals(this.nombreClave)) {
            throw new IllegalArgumentException("Una misión no puede depender de sí misma."); 
        }
        if (prerrequisitos.contains(m)) {
            throw new IllegalArgumentException("La misión " + m.getNombreClave() + " ya es un prerrequisito.");
        }
        if (m.dependeDe(this)) {
            throw new IllegalArgumentException("No se puede añadir el prerrequisito porque se crearía un ciclo de dependencias."); 
        }

        prerrequisitos.add(m);
        m.dependientes.add(this);
        actualizarEstado(); //se vuelve a calcular el estado
    }

    /**
     * Indica si la misión depende, directa o indirectamente, de m (recorrido en profundidad).
     *
     * @param m misión cuya dependencia se comprueba
     * @return {@code true} si esta misión depende de {@code m}, {@code false} en caso contrario
     */
    public boolean dependeDe(Mision m) {
        Set<Mision> visitados = new HashSet<>();
        return dependeDeRec(m, visitados);
    }

    /** Parte recursiva de {@link #dependeDe(Mision)} que recorre los prerrequisitos en profundidad. */
    private boolean dependeDeRec(Mision objetivo, Set<Mision> visitados) {
        for (Mision pre : prerrequisitos) {
            if (pre.equals(objetivo) || pre.getNombreClave().equals(objetivo.getNombreClave())) {
                return true;
            }
            if (visitados.add(pre)) {
                if (pre.dependeDeRec(objetivo, visitados)) {
                    return true;
                }
            }
        }
        return false;
    }
    /**
     * Quita una dependencia directa en los dos sentidos.
     *
     * @param m prerrequisito directo que se quiere eliminar
     * @throws IllegalStateException si la misión ya tiene ejecuciones registradas
     * @throws IllegalArgumentException si {@code m} es nula o no es un prerrequisito directo
     */
    public void eliminarPrerrequisito(Mision m) {
        comprobarEditable(); 

        if (m == null) {
            throw new IllegalArgumentException("El prerrequisito no puede ser nulo.");
        }
        if (!prerrequisitos.contains(m)) {
            throw new IllegalArgumentException("La misión " + m.getNombreClave() + " no es un prerrequisito directo.");
        }

        prerrequisitos.remove(m);
        m.dependientes.remove(this); 
        actualizarEstado(); //se vuelve a calcular el estado
    }

    /**
     * Prepara la eliminación: falla si otras misiones dependen de ella o si tiene ejecuciones, y la quita de los dependientes de sus prerrequisitos.
     *
     * @throws IllegalStateException si hay otras misiones que dependen de ella o si ya tiene ejecuciones registradas
     */
    public void desvincular() {
        if (!dependientes.isEmpty()) {
            throw new IllegalStateException("No se puede eliminar la misión porque hay otras misiones que dependen de ella.");
        }
        if (tieneEjecuciones()) {
            throw new IllegalStateException("No se puede eliminar la misión porque ya tiene ejecuciones registradas."); 
        }

        //se elimina esta mision de la lista de dependientes de cada uno de sus prerrequisitos
        for (Mision pre : prerrequisitos) {
            pre.dependientes.remove(this);
        }
        prerrequisitos.clear();
    }

    /**
     * Añade un rol a la plantilla si no estaba.
     *
     * @param rol rol que se añade a la plantilla
     * @param cantidad número de secuaces requeridos para ese rol
     * @throws IllegalStateException si la misión ya tiene ejecuciones registradas
     * @throws IllegalArgumentException si el rol es nulo, la cantidad no es mayor que 0 o ya existe una plantilla para ese rol
     */
    public void añadirPlantillaRol(TRol rol, int cantidad) {
        comprobarEditable(); 

        if (rol == null) {
            throw new IllegalArgumentException("El rol no puede ser nulo.");
        }
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que 0."); 
        }

        //comprovar que no exista ya una plantilla para ese rol 
        for (PlantillaRol p : plantillasRol) {
            if (p.getRol() == rol) {
                throw new IllegalArgumentException("Ya existe una plantilla configurada para el rol: " + rol);
            }
        }

        plantillasRol.add(new PlantillaRol(this, rol, cantidad));
    }

    /**
     * Quita un rol de la plantilla siempre y cuando no sea el CONDUCTOR.
     *
     * @param rol rol que se quiere eliminar de la plantilla
     * @throws IllegalStateException si la misión ya tiene ejecuciones registradas
     * @throws IllegalArgumentException si el rol es nulo, es CONDUCTOR o no forma parte de la plantilla
     */
    public void eliminarPlantillaRol(TRol rol) {
        comprobarEditable();

        if (rol == null) {
            throw new IllegalArgumentException("El rol no puede ser nulo.");
        }
        if (rol.esConductor()) {
            throw new IllegalArgumentException("No se permite eliminar el rol CONDUCTOR de la plantilla de una misión."); 
        }

        PlantillaRol aEliminar = null;
        for (PlantillaRol p : plantillasRol) {
            if (p.getRol() == rol) {
                aEliminar = p;
                break;
            }
        }

        if (aEliminar == null) {
            throw new IllegalArgumentException("El rol " + rol + " no forma parte de la plantilla.");
        }

        plantillasRol.remove(aEliminar);
    }

    /**
     * Indica si está DISPONIBLE o FALLIDA.
     *
     * @return {@code true} si el estado es {@link TEstado#DISPONIBLE} o {@link TEstado#FALLIDA}, {@code false} en caso contrario
     */
    public boolean puedeIniciarse(){
        return (estado == TEstado.DISPONIBLE || estado == TEstado.FALLIDA);
    }

    /**
     * Devuelve todos los prerrequisitos directos e indirectos, sin repetir (recorrido en profundidad).
     *
     * @return lista con todos los prerrequisitos directos e indirectos sin repetir
     */
    public List<Mision> obtenerCadenaPrerrequisitos() {
        Set<Mision> visitados = new HashSet<>();
        List<Mision> resultado = new ArrayList<>();
        obtenerCadenaPrerrequisitosRec(this, visitados, resultado);
        return resultado;
    }

    /** Parte recursiva de {@link #obtenerCadenaPrerrequisitos()} que acumula los prerrequisitos sin repetir. */
    private void obtenerCadenaPrerrequisitosRec(Mision actual, Set<Mision> visitados, List<Mision> resultado) {
        for (Mision pre : actual.prerrequisitos) {
            if (visitados.add(pre)) {
                obtenerCadenaPrerrequisitosRec(pre, visitados, resultado);
                resultado.add(pre);
            }
        }
    }

    /**
     * Devuelve las dependientes BLOQUEADAS que pasarían a DISPONIBLE si esta misión se completase, es decir, las que tienen ya completados el resto de prerrequisitos.
     *
     * @return lista de misiones dependientes que se desbloquearían al completar esta misión
     */
    public List<Mision> obtenerDesbloqueosPotenciales() {
        List<Mision> resultado = new ArrayList<>();
        if (estado == TEstado.COMPLETADA) {
            return resultado;   // si ja està completada no desbloqueja res de nou
        }
        for (Mision dep : dependientes) {
            if (dep.getEstado() != TEstado.BLOQUEADA) {
                continue;
            }
            // només es desbloqueja si, a part d'aquesta, tots els seus altres prerequisits ja estan completats
            boolean restoCompletado = true;
            for (Mision pre : dep.getPrerrequisitos()) {
                if (pre != this && pre.getEstado() != TEstado.COMPLETADA) {
                    restoCompletado = false;
                    break;
                }
            }
            if (restoCompletado) {
                resultado.add(dep);
            }
        }
        return resultado;
    }

    /**
     * Añade una ejecución y recalcula el estado.
     *
     * @param e ejecución que se añade a la misión
     * @throws IllegalArgumentException si la ejecución es nula
     */
    public void registrarEjecucion(Ejecucion e) {
        if (e == null) {
            throw new IllegalArgumentException("La ejecución no puede ser nula.");
        }
        if (!ejecuciones.contains(e)) {
            ejecuciones.add(e);
            actualizarEstado();
        }
    }
    /**
     * Añade el objeto con esa cantidad a los requisitos de material. Falla si la misión ya tiene ejecuciones, si el objeto es nulo, si la cantidad no es mayor que 0 o si el objeto ya es un requisito (con la misma instancia o el mismo nombre).
     *
     * @param objeto objeto requerido
     * @param cantidad unidades necesarias del objeto
     * @throws IllegalStateException si la misión ya tiene ejecuciones registradas
     * @throws IllegalArgumentException si el objeto es nulo, la cantidad no es mayor que 0 o ya existe un requisito para ese objeto
     */
    public void añadirRequisitoMaterial(Objeto objeto, int cantidad) {
        comprobarEditable();

        if (objeto == null) {
            throw new IllegalArgumentException("El objeto no puede ser nulo.");
        }
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que 0.");
        }

        for (RequisitoMaterial r : requisitosMateriales) {
            if (r.getObjeto() == objeto || r.getObjeto().getNombre().equals(objeto.getNombre())) {
                throw new IllegalArgumentException("Ya existe un requisito de material configurado para el objeto: " + objeto.getNombre());
            }
        }

        requisitosMateriales.add(new RequisitoMaterial(this, objeto, cantidad));
    }

    /**
     * Quita el requisito de material de ese objeto. Falla si la misión ya tiene ejecuciones, si el objeto es nulo o si no forma parte de los requisitos.
     *
     * @param objeto objeto cuyo requisito se elimina
     * @throws IllegalStateException si la misión ya tiene ejecuciones registradas
     * @throws IllegalArgumentException si el objeto es nulo o no forma parte de los requisitos de material
     */
    public void eliminarRequisitoMaterial(Objeto objeto) {
        comprobarEditable();

        if (objeto == null) {
            throw new IllegalArgumentException("El objeto no puede ser nulo.");
        }

        RequisitoMaterial aEliminar = null;
        for (RequisitoMaterial r : requisitosMateriales) {
            if (r.getObjeto() == objeto || r.getObjeto().getNombre().equals(objeto.getNombre())) {
                aEliminar = r;
                break;
            }
        }

        if (aEliminar == null) {
            throw new IllegalArgumentException("El objeto " + objeto.getNombre() + " no forma parte de los requisitos de material.");
        }

        requisitosMateriales.remove(aEliminar);
    }

    /**
     * Unidades que faltan de cada objeto requerido según el stock actual.
     *
     * @return mapa que asocia cada objeto requerido con las unidades que faltan (solo si faltan unidades)
     */
    public Map<Objeto, Integer> materialFaltante() {
        Map<Objeto, Integer> faltante = new LinkedHashMap<>();
        for (RequisitoMaterial r : requisitosMateriales) {
            int faltan = r.unidadesFaltantes();
            if (faltan > 0) {
                faltante.put(r.getObjeto(), faltan);
            }
        }
        return faltante;
    }

    /**
     * Comprueba que una plantilla de roles es válida para una misión.
     *
     * @param plantilla cantidad de secuaces que pide la plantilla por cada rol
     * @throws IllegalArgumentException si la plantilla es nula, está vacía, tiene cantidades no positivas o no incluye el rol CONDUCTOR
     */
    public static void validarPlantilla(Map<TRol, Integer> plantilla) {
        if(plantilla == null || plantilla.isEmpty()){
            throw new IllegalArgumentException("La plantilla de la mision no puede estar vacia");
        }

        boolean tieneConductor = false;
        for (Map.Entry<TRol, Integer> entry : plantilla.entrySet()) {
            if (entry.getValue() == null || entry.getValue() <= 0) {
                throw new IllegalArgumentException("Todas las cantidades de la plantilla han de ser mayores que 0");
            }
            if (entry.getKey() == TRol.CONDUCTOR) {
                tieneConductor = true;
            }
        }

        if(!tieneConductor){
            throw new IllegalArgumentException("Todas las plantillas han de tener un conductor");
        }
    }

    /**
     * Precio total del material que falta.
     *
     * @return coste total de comprar las unidades que faltan de cada objeto requerido
     */
    public long costeMaterialFaltante() {
        long coste = 0;
        for (RequisitoMaterial r : requisitosMateriales) {
            coste += (long) r.unidadesFaltantes() * r.getObjeto().getPrecio();
        }
        return coste;
    }

    /**
     * Crea una misión con el estado guardado en la partida. Se usa al cargar la partida.
     * Los prerrequisitos, el material y las ejecuciones no se restauran aquí: se añaden después.
     *
     * @param nombreClave nombre en clave de la misión
     * @param ubicacion ubicación de la misión (puede ser nula)
     * @param botin botín de la misión (mayor que 0)
     * @param probFracaso probabilidad de fracaso (entre 0 y 100)
     * @param duracion duración en horas (si es nula se usa la duración por defecto)
     * @param plantilla cantidad de secuaces que se necesita de cada rol
     * @param estado estado guardado de la misión
     * @return misión con los datos indicados
     * @throws IllegalArgumentException si el estado es nulo o alguno de los datos que valida la constructora no es válido
     */
    public static Mision restaurar(String nombreClave, String ubicacion, long botin, double probFracaso,
                                   Integer duracion, Map<TRol, Integer> plantilla, TEstado estado) {
        if (estado == null) {
            throw new IllegalArgumentException("El estado de la mision no puede ser nulo.");
        }
        Mision mision = new Mision(nombreClave, ubicacion, botin, probFracaso, duracion, plantilla);
        mision.estado = estado;
        return mision;
    }
}