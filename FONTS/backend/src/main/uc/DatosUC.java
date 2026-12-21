package main.uc;

import main.model.*;
import main.ctrl.FactoriaCtrl;
import main.ctrl.CtrlCandidato;
import main.ctrl.CtrlEjecucion;
import main.ctrl.CtrlFichero;
import main.ctrl.CtrlMision;
import main.ctrl.CtrlObjeto;
import main.ctrl.CtrlSecuaz;
import main.persistencia.CtrlPersistencia;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.*;

/**
 * Controlador de los casos de uso de gestion de datos, que se encarga de importar secuaces y misiones desde ficheros de texto (con su revision previa) y de empezar, cargar y guardar la partida. Es la unica clase del dominio que usa CtrlFichero y CtrlPersistencia, por lo que tambien convierte la partida entre las clases del modelo y las filas de texto que guarda la capa de persistencia.
 *
 * @author Alejandro
 */
public class DatosUC {
    private final CtrlFichero ctrlFichero;
    private final CtrlMision ctrlMision;
    private final CtrlSecuaz ctrlSecuaz;
    private final CtrlPersistencia ctrlPersistencia;

    // Solo se guarda al cerrar si la partida se ha empezado o se ha cargado sin errores
    private boolean partidaEmpezada = false;

    /** Crea el controlador con la persistencia en la ruta por defecto. */
    public DatosUC() {
        this(new CtrlPersistencia());
    }

    /**
     * Crea el controlador con la persistencia indicada, lo que se usa en los tests para trabajar con otra ruta.
     *
     * @param ctrlPersistencia controlador de persistencia con el que se carga y se guarda la partida
     */
    public DatosUC(CtrlPersistencia ctrlPersistencia) {
        FactoriaCtrl factoria = FactoriaCtrl.getInstance();
        this.ctrlFichero = factoria.getCtrlFichero();
        this.ctrlMision = factoria.getCtrlMision();
        this.ctrlSecuaz = factoria.getCtrlSecuaz();
        this.ctrlPersistencia = ctrlPersistencia;
    }

    /**
     * Lee un fichero de secuaces y devuelve los datos validos para que el Don los revise, teniendo en cuenta que cada linea contiene el nombre, el rol y, opcionalmente, el apodo. Las lineas vacias, las que no tienen nombre o rol y las que tienen un rol que no existe se descartan y generan un aviso con su numero de linea y el motivo.
     *
     * @param ruta ruta del fichero de texto
     * @param avisos lista que se vacia y se rellena con los avisos de las lineas descartadas
     * @return una fila por secuaz valido con su nombre, rol y apodo (vacio si no tiene)
     * @throws IllegalArgumentException si la ruta es nula o vacia, o si la lista de avisos es nula
     * @throws java.io.UncheckedIOException si el fichero no existe o no se puede leer
     */
    public List<String[]> leerSecuaces(String ruta, List<String> avisos) {
        comprobarLectura(ruta, avisos);
        avisos.clear(); // Garantizamos que no se guarden avisos indeseados

        List<String> lineas = ctrlFichero.leerLineas(ruta);
        List<String[]> filas = new ArrayList<>();

        if (lineas.isEmpty()) {
            avisos.add("El fichero esta vacio");
        }

        for (int i = 0; i < lineas.size(); i++) {
            int numLinea = i + 1;
            String linea = lineas.get(i).trim();    // con trim() se eliminan espacios al inicio y al final para detectar lineas vacias

            if (linea.isEmpty()) {
                avisos.add("Linea " + numLinea + ": esta vacia");
                continue;
            }

            String[] palabras = linea.split("\\s+");
            if (palabras.length < 2) {
                avisos.add("Linea " + numLinea + ": falta el nombre o el rol");
                continue;
            }

            // El rol separa el nombre del apodo opcional
            int posRol = buscarRol(palabras);
            if (posRol < 0) {
                avisos.add("Linea " + numLinea + ": rol invalido");
                continue;
            }

            String nombre = String.join(" ", Arrays.copyOfRange(palabras, 0, posRol));
            String apodo = String.join(" ", Arrays.copyOfRange(palabras, posRol + 1, palabras.length));
            filas.add(new String[] {nombre, StringToTRol(palabras[posRol]).name(), apodo});
        }

        return filas;
    }

    /**
     * Da de alta los secuaces revisados con un identificador nuevo y en estado LIBRE, aunque si algun dato no es valido no se importa ninguno.
     *
     * @param filas filas devueltas por {@link #leerSecuaces(String, List)} con el nombre, el rol y el apodo
     * @throws IllegalArgumentException si la lista es nula o si alguna fila no es valida, indicando su posicion
     */
    public void confirmarSecuaces(List<String[]> filas) {
        if (filas == null) {
            throw new IllegalArgumentException("La lista de secuaces no puede ser null");
        }

        // filas viene de leerSecuaces asi que las posiciones son el nombre, el rol y el apodo
        List<String> nombres = new ArrayList<>();
        List<TRol> roles = new ArrayList<>();
        List<String> apodos = new ArrayList<>();
        for (int i = 0; i < filas.size(); i++) {
            try {
                String[] fila = filas.get(i);
                comprobarFila(fila, 3);
                if (fila[0].isBlank()) {
                    throw new IllegalArgumentException("El nombre no puede estar vacio");
                }
                nombres.add(fila[0].trim());
                roles.add(StringToTRol(fila[1]));
                apodos.add(textoOpcional(fila[2]));
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Secuaz en posicion " + (i + 1) + ": " + e.getMessage());
            }
        }

        for (int i = 0; i < filas.size(); i++) {
            Secuaz secuaz = new Secuaz(ctrlSecuaz.siguienteId(), nombres.get(i), apodos.get(i), roles.get(i));
            ctrlSecuaz.insertar(secuaz);
        }
    }

    /**
     * Lee un fichero de misiones y devuelve los datos validos para que el Don los revise, teniendo en cuenta que cada linea sigue el formato {@code Nombre Botin [ROL n ...] k [Dependencias]} seguido, opcionalmente, de la duracion y la ubicacion. Las lineas vacias o con un formato o unos datos incorrectos se descartan y generan un aviso con su numero de linea y el motivo.
     *
     * @param ruta ruta del fichero de texto
     * @param avisos lista que se vacia y se rellena con los avisos de las lineas descartadas
     * @return una fila por mision valida con el nombre, el botin, la plantilla, la probabilidad de fracaso, las dependencias, la duracion y la ubicacion
     * @throws IllegalArgumentException si la ruta es nula o vacia, o si la lista de avisos es nula
     * @throws java.io.UncheckedIOException si el fichero no existe o no se puede leer
     */
    public List<String[]> leerMisiones(String ruta, List<String> avisos) {
        comprobarLectura(ruta, avisos);
        avisos.clear(); // Garantizamos que no se guarden avisos indeseados

        List<String> lineas = ctrlFichero.leerLineas(ruta);
        List<String[]> filas = new ArrayList<>();

        if (lineas.isEmpty()) {
            avisos.add("El fichero esta vacio");
        }

        for (int i = 0; i < lineas.size(); i++) {
            int numLinea = i + 1;
            String linea = lineas.get(i).trim();    // con trim() se eliminan espacios al inicio y al final para detectar lineas vacias

            if (linea.isEmpty()) {
                avisos.add("Linea " + numLinea + ": esta vacia");
                continue;
            }

            // Antes de devolver la fila se revisa que todos los parametros sean validos
            try {
                String[] fila = separarMision(linea);
                // Aunque no se use la mision asi se reutilizan las validaciones de la constructora
                new Mision(fila[0], textoOpcional(fila[6]), StringToBotin(fila[1]), StringToProbabilidad(fila[3]), StringToDuracion(fila[5]), StringToPlantilla(fila[2]));
                convertirDependencias(fila[4]);
                filas.add(fila);
            } catch (IllegalArgumentException e) {
                avisos.add("Linea " + numLinea + ": " + e.getMessage());
            }
        }

        return filas;
    }

    /**
     * Guarda las misiones revisadas y enlaza sus dependencias, comprobando antes que no haya nombres en clave duplicados, dependencias inexistentes ni ciclos, de modo que si algo falla no se importa ninguna mision.
     *
     * @param filas filas devueltas por {@link #leerMisiones(String, List)}
     * @throws IllegalArgumentException si la lista es nula, alguna fila no es valida, un nombre en clave esta repetido o ya existe, una dependencia no existe ni en el fichero ni en el sistema o las dependencias forman un ciclo
     */
    public void confirmarMisiones(List<String[]> filas) {
        if (filas == null) {
            throw new IllegalArgumentException("La lista de misiones no puede ser null");
        }

        List<Mision> misiones = new ArrayList<>();
        Map<String, List<String>> dependencias = new LinkedHashMap<>();

        for (int i = 0; i < filas.size(); i++) {
            try {
                String[] fila = filas.get(i);
                comprobarFila(fila, 7);
                String nombre = fila[0].trim();

                if (ctrlMision.exists(nombre)) { // Solo se pueden agregar misiones nuevas
                    throw new IllegalArgumentException("Ya existe una mision llamada " + nombre);
                }
                if (dependencias.containsKey(nombre)) {
                    throw new IllegalArgumentException("La mision " + nombre + " esta repetida en el fichero");
                }

                Mision mision = new Mision( nombre,
                                            textoOpcional(fila[6]),
                                            StringToBotin(fila[1]),
                                            StringToProbabilidad(fila[3]),
                                            StringToDuracion(fila[5]),
                                            StringToPlantilla(fila[2]));
                misiones.add(mision);
                dependencias.put(nombre, convertirDependencias(fila[4]));
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Mision en posicion " + (i + 1) + ": " + e.getMessage());
            }
        }

        // Comrpobacion de dependencias
        for (Map.Entry<String, List<String>> entrada : dependencias.entrySet()) {
            for (String dependencia : entrada.getValue()) {
                if (!dependencias.containsKey(dependencia) && !ctrlMision.exists(dependencia)) {
                    throw new IllegalArgumentException("La mision " + entrada.getKey() + " depende de " + dependencia + " que no existe");
                }
            }
        }

        if (hayCiclo(dependencias)) {
            throw  new IllegalArgumentException("Las dependencias forman un ciclo");
        }

        for (Mision mision : misiones) {
            ctrlMision.insertar(mision);
        }
        for (Mision mision : misiones) {
            for (String dependencia : dependencias.get(mision.getNombreClave())) {
                mision.añadirPrerrequisito(ctrlMision.get(dependencia));
            }
        }
    }

    /**
     * Empieza una partida nueva con los datos importados y pone en oferta los primeros candidatos del mercado de secuaces.
     *
     * @throws IllegalStateException si la partida ya ha empezado
     */
    public void empezarPartida() {
        if (partidaEmpezada) {
            throw new IllegalStateException("La partida ya ha empezado");
        }
        SecuacesUC.renovarOferta();
        partidaEmpezada = true;
    }

    /**
     * Indica si existe el fichero de la partida guardada.
     *
     * @return {@code true} si hay una partida guardada, {@code false} en caso contrario
     */
    public boolean hayPartidaGuardada() {
        return ctrlPersistencia.existePartida();
    }

    /**
     * Carga la partida guardada y restaura todo su estado, es decir, los objetos, los candidatos, los secuaces, las misiones con su plantilla, su material y sus prerrequisitos, las ejecuciones con sus participaciones, el reloj y la caja y los movimientos del Don.
     *
     * @throws IllegalStateException si la partida ya ha empezado
     * @throws java.io.UncheckedIOException si no se puede leer el fichero
     * @throws IllegalArgumentException si el fichero tiene un formato o unos datos incorrectos
     */
    public void cargarPartida() {
        if (partidaEmpezada) {
            throw new IllegalStateException("La partida ya ha empezado");
        }
        try {
            importarPartida(ctrlPersistencia.cargarPartida());
        } catch (IOException e) {
            throw new UncheckedIOException("No se puede leer la partida guardada", e);
        }
        partidaEmpezada = true;
    }

    /**
     * Guarda la partida completa en su fichero, que se crea si aun no existia, aunque solo lo hace si la partida se ha empezado o se ha cargado sin errores.
     *
     * @throws java.io.UncheckedIOException si no se puede escribir el fichero
     */
    // Si no hay ninguna partida empezada o cargada sin errores no se guarda nada
    public void guardarPartida() {
        if (!partidaEmpezada) return;
        try {
            ctrlPersistencia.guardarPartida(exportarPartida());
        } catch (IOException e) {
            throw new UncheckedIOException("No se puede guardar la partida", e);
        }
    }

    /** Comprueba que la ruta y la lista de avisos sean validas. */
    private void comprobarLectura(String ruta, List<String> avisos) {
        if (ruta == null || ruta.isBlank()) {
            throw new IllegalArgumentException("La ruta del fichero no puede ser null ni vacia");
        }
        if (avisos == null) {
            throw new IllegalArgumentException("La lista de avisos no puede ser null");
        }
    }

    /** Comprueba que una fila tenga el numero de columnas indicado y que ninguna de ellas sea nula. */
    private void comprobarFila(String[] fila, int columnas) {
        if (fila == null || fila.length != columnas) {
            throw new IllegalArgumentException("la fila debe tener " + columnas + " columnas");
        }
        for (String celda : fila) {
            if (celda == null) {
                throw new IllegalArgumentException("la fila tiene una columna null");
            }
        }
    }

    /*
     * Alejandro:
     * Todas las funciones para cambiar entre tipos son privadas para evitar que la
     * capa de presentacion se acople con la de dominio
     */

    /** Convierte un texto en rol sin distinguir mayusculas y minusculas. */
    private TRol StringToTRol(String texto) {
        try {
            // trim quita los espacios de los extremos y toUpperCase lo pasa a mayus
            return TRol.valueOf(texto.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("rol invalido: " + texto);
        }
    }

    /** Indica si un texto es el nombre de algun rol. */
    private boolean esRol(String texto) {
        try {
            StringToTRol(texto);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    /** Busca la posicion del rol en las palabras de una linea de secuaces sin contar la primera, que siempre forma parte del nombre, y devuelve -1 si no encuentra ninguno. */
    // Se prioriza un rol escrito en mayusculas por si el nombre contiene una palabra que tambien es un rol
    private int buscarRol(String[] palabras) {
        for (int i = 1; i < palabras.length; i++) {
            if (esRol(palabras[i]) && palabras[i].equals(palabras[i].toUpperCase(Locale.ROOT))) return i;
        }
        for (int i = 1; i < palabras.length; i++) {
            if (esRol(palabras[i])) return i;
        }
        return -1;
    }

    /** Convierte un texto vacio en {@code null} y, si no lo esta, le quita los espacios de los extremos. */
    private String textoOpcional(String texto) {
        return texto.isBlank() ? null : texto.trim();
    }

    /** Convierte un texto en duracion, o en {@code null} si esta vacio. */
    private Integer StringToDuracion(String texto) {
        if (texto.isBlank()) return null;
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("la duracion no es un numero entero: " + texto);
        }
    }

    /** Convierte un texto en botin. */
    private long StringToBotin(String texto){
        try {
            return Long.parseLong(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("el botin no es un numero entero: " + texto);
        }
    }

    /** Convierte un texto en probabilidad de fracaso. */
    private double StringToProbabilidad(String texto) {
        try {
            return Double.parseDouble(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("la probabilidad de fracaso no es un numero: " + texto);
        }
    }

    /** Convierte un texto con pares {@code ROL cantidad} en la plantilla de una mision. */
    private Map<TRol, Integer> StringToPlantilla(String texto) {
        // Limpieza del string
        String textoLimpio = texto.trim();

        if (textoLimpio.isEmpty()) {
            throw new IllegalArgumentException("la plantilla esta vacia");
        }

        // \s dice que corte textoLimpio por cada espacio y con el + se consigue que si hay
        // dos seguidos los identifique como uno solo
        String[] palabras = textoLimpio.split("\\s+");
        if (palabras.length % 2 != 0) {
            throw new IllegalArgumentException("la plantilla debe ser una lista de pares ROL cantidad");
        }

        // Creacion de la plantilla
        Map<TRol, Integer> plantilla = new LinkedHashMap<>();
        for (int i = 0; i < palabras.length; i += 2) {
            TRol rol = StringToTRol(palabras[i]);

            if (plantilla.containsKey(rol)) {
                throw new IllegalArgumentException("el rol " + rol + " esta repetido en la plantilla");
            }

            int cantidad;
            try {
                cantidad = Integer.parseInt(palabras[i+1]);
                plantilla.put(rol, cantidad);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("cantidad invalida para " + rol + ": " + palabras[i + 1]);
            }
        }

        return plantilla;
    }

    /** Convierte un texto con nombres en clave separados por espacios en la lista de dependencias, comprobando que no haya ninguno repetido. */
    private List<String> convertirDependencias(String texto) {
        List<String> dependencias = new ArrayList<>();
        String textoLimpio = texto.trim();
        if (textoLimpio.isEmpty()) {
            return dependencias;
        }

        for (String dependencia : textoLimpio.split("\\s+")) {
            if (dependencias.contains(dependencia)) {
                throw new IllegalArgumentException("la dependencia " + dependencia + " esta repetida");
            }
            dependencias.add(dependencia);
        }
        return dependencias;
    }

    /** Indica si las dependencias entre las misiones del fichero forman un ciclo, calculando un orden topologico con un recorrido en anchura. */
    private boolean hayCiclo(Map<String, List<String>> dependencias) {
        Map<String, Integer> pendientes = new HashMap<>();
        Map<String, List<String>> dependientes = new HashMap<>();

        // Preparacion y inicializacion del grafo
        for (String nombre : dependencias.keySet()) {
            pendientes.put(nombre, 0);
            dependientes.put(nombre, new ArrayList<>());
        }

        for (Map.Entry<String, List<String>> entrada : dependencias.entrySet()) {
            for (String dependencia : entrada.getValue()) {
                if (dependencias.containsKey(dependencia)) {
                    pendientes.put(entrada.getKey(), pendientes.get(entrada.getKey()) + 1);   // para cada mision nueva se añade uno al numero de misiones de las que depende
                    dependientes.get(dependencia).add(entrada.getKey());                      // se registra la relacion de forma inversa
                }
            }
        }

        Deque<String> cola = new ArrayDeque<>();  // Deque se utiliza como una cola FIFO para hacer el BFS
        for (Map.Entry<String, Integer> entrada : pendientes.entrySet()) {
            if (entrada.getValue() == 0) {
                cola.add(entrada.getKey());
            }
        }

        // Algoritmo BFS para buscar ciclos
        int procesadas = 0;
        while (!cola.isEmpty()) {
            String actual = cola.poll();
            procesadas++;
            for (String siguiente : dependientes.get(actual)) {
                pendientes.put(siguiente, pendientes.get(siguiente) - 1);
                if (pendientes.get(siguiente) == 0) {
                    cola.add(siguiente);
                }
            }
        }

        return procesadas < dependencias.size();
    }

    /** Separa una linea del fichero de misiones en sus siete campos, que son el nombre, el botin, la plantilla, la probabilidad de fracaso, las dependencias, la duracion y la ubicacion. */
    private String[] separarMision(String linea) {
        // Se identifican los cuatro corchetes
        int abre1 = linea.indexOf('[');
        int cierra1 = linea.indexOf(']');
        int abre2 = linea.lastIndexOf('[');
        int cierra2 = linea.lastIndexOf(']');

        boolean ordenCorrecto = abre1 >= 0 && abre1 < cierra1 && cierra1 < abre2 && abre2 < cierra2;
        boolean solo2Pares = linea.indexOf('[', abre1 + 1) == abre2 && linea.indexOf(']', cierra1 + 1) == cierra2;   // no hay mas de dos pares de corhcetes

        if (!ordenCorrecto || !solo2Pares) {
            throw new IllegalArgumentException("Formato incorrecto: se esperaba Nombre Botin [ROL n ...] k [Dependencias]");
        }

        String[] cabecera = linea.substring(0, abre1).trim().split("\\s+");
        String[] probabilidad = linea.substring(cierra1 + 1, abre2).trim().split("\\s+");
        if (cabecera.length != 2 || probabilidad.length != 1 || probabilidad[0].isEmpty()) {
            throw new IllegalArgumentException("Formato incorrecto: se esperaba Nombre Botin [ROL n ...] k [Dependencias]");
        }

        // Atributos opcionales tras las dependencias: primero la duracion (un entero) y despues la ubicacion
        String opcionales = linea.substring(cierra2 + 1).trim();
        String duracion = "";
        String ubicacion = opcionales;
        if (!opcionales.isEmpty()) {
            String[] partes = opcionales.split("\\s+", 2);
            if (partes[0].matches("-?\\d+")) {
                duracion = partes[0];
                ubicacion = partes.length > 1 ? partes[1] : "";
            }
        }

        return new String[] {
                cabecera[0],
                cabecera[1],
                linea.substring(abre1 + 1, cierra1).trim(),
                probabilidad[0],
                linea.substring(abre2 + 1, cierra2).trim(),
                duracion,
                ubicacion
        };
    }

    /** Convierte toda la partida en filas de texto agrupadas por seccion para poder guardarla. */
    private Map<String, List<String[]>> exportarPartida() {
        FactoriaCtrl factoria = FactoriaCtrl.getInstance();
        Don don = Don.getInstance();
        Map<String, List<String[]>> datos = new LinkedHashMap<>();

        List<String[]> partida = new ArrayList<>();
        partida.add(new String[] {don.getNombre(), String.valueOf(don.getCaja()), String.valueOf(Reloj.getInstance().horaActual())});
        datos.put(CtrlPersistencia.PARTIDA, partida);

        List<String[]> movimientos = new ArrayList<>();
        for (MovimientoCaja m : don.getMovimientos()) {
            movimientos.add(new String[] {String.valueOf(m.getId()), String.valueOf(m.getMomento()), m.getTipo().name(),
                    String.valueOf(m.getImporte()), m.getConcepto()});
        }
        datos.put(CtrlPersistencia.MOVIMIENTOS, movimientos);

        List<String[]> secuaces = new ArrayList<>();
        for (Secuaz s : ctrlSecuaz.all()) {
            secuaces.add(new String[] {String.valueOf(s.getId()), s.getNombre(), s.getApodo(), s.getEspecialidad().name(),
                    s.getEstado().name(), String.valueOf(s.getDineroAcumulado()), String.valueOf(s.getFianza()),
                    String.valueOf(s.getLiberacion())});
        }
        datos.put(CtrlPersistencia.SECUACES, secuaces);

        List<String[]> candidatos = new ArrayList<>();
        for (Candidato c : factoria.getCtrlCandidato().all()) {
            candidatos.add(new String[] {c.getNombre(), String.valueOf(c.isEnOferta()), String.valueOf(c.isFichado())});
        }
        datos.put(CtrlPersistencia.CANDIDATOS, candidatos);

        List<String[]> objetos = new ArrayList<>();
        for (Objeto o : factoria.getCtrlObjeto().all()) {
            objetos.add(new String[] {o.getNombre(), String.valueOf(o.getStock())});
        }
        datos.put(CtrlPersistencia.OBJETOS, objetos);

        List<String[]> misiones = new ArrayList<>();
        List<String[]> plantillas = new ArrayList<>();
        List<String[]> prerrequisitos = new ArrayList<>();
        List<String[]> material = new ArrayList<>();
        for (Mision m : ctrlMision.all()) {
            String nombre = m.getNombreClave();
            misiones.add(new String[] {nombre, m.getUbicacion(), String.valueOf(m.getBotin()), String.valueOf(m.getProbFracaso()),
                    String.valueOf(m.getDuracion()), m.getEstado().name()});
            for (PlantillaRol p : m.getPlantillasRol()) {
                plantillas.add(new String[] {nombre, p.getRol().name(), String.valueOf(p.getCantidad())});
            }
            for (Mision pre : m.getPrerrequisitos()) {
                prerrequisitos.add(new String[] {nombre, pre.getNombreClave()});
            }
            for (RequisitoMaterial r : m.getRequisitosMateriales()) {
                material.add(new String[] {nombre, r.getObjeto().getNombre(), String.valueOf(r.getCantidad())});
            }
        }
        datos.put(CtrlPersistencia.MISIONES, misiones);
        datos.put(CtrlPersistencia.PLANTILLAS, plantillas);
        datos.put(CtrlPersistencia.PRERREQUISITOS, prerrequisitos);
        datos.put(CtrlPersistencia.MATERIAL, material);

        List<String[]> ejecuciones = new ArrayList<>();
        List<String[]> participaciones = new ArrayList<>();
        for (Ejecucion e : factoria.getCtrlEjecucion().all()) {
            String id = String.valueOf(e.getId());
            ejecuciones.add(new String[] {id, e.getMision().getNombreClave(), e.getTipo().name(), String.valueOf(e.getInicio()),
                    String.valueOf(e.getFin()), String.valueOf(e.getProbExito()), e.getResultado().name(),
                    String.valueOf(e.isLeida()), e.getMaterialPerdido()});
            for (Participacion p : e.getParticipaciones()) {
                participaciones.add(new String[] {id, String.valueOf(p.getSecuaz().getId()), p.getRolDesempenado().name(),
                        String.valueOf(p.getCobrado()), p.getConsecuencia().name()});
            }
        }
        datos.put(CtrlPersistencia.EJECUCIONES, ejecuciones);
        datos.put(CtrlPersistencia.PARTICIPACIONES, participaciones);

        return datos;
    }

    /** Restaura la partida a partir de las filas de texto de cada seccion, siguiendo un orden que respeta las relaciones entre las clases. */
    private void importarPartida(Map<String, List<String[]>> datos) {
        FactoriaCtrl factoria = FactoriaCtrl.getInstance();
        CtrlObjeto ctrlObjeto = factoria.getCtrlObjeto();
        CtrlCandidato ctrlCandidato = factoria.getCtrlCandidato();
        CtrlEjecucion ctrlEjecucion = factoria.getCtrlEjecucion();

        for (String[] f : filas(datos, CtrlPersistencia.OBJETOS)) {
            try {
                buscarObjeto(ctrlObjeto, f[0]).restaurar(StringToInt(f[1]));
            } catch (IllegalArgumentException e) {
                throw errorFila(CtrlPersistencia.OBJETOS, f, e);
            }
        }

        for (String[] f : filas(datos, CtrlPersistencia.CANDIDATOS)) {
            try {
                Candidato c = ctrlCandidato.get(f[0]);
                if (c == null) throw new IllegalArgumentException("no existe el candidato " + f[0]);
                c.restaurar(StringToBoolean(f[1]), StringToBoolean(f[2]));
            } catch (IllegalArgumentException e) {
                throw errorFila(CtrlPersistencia.CANDIDATOS, f, e);
            }
        }

        for (String[] f : filas(datos, CtrlPersistencia.SECUACES)) {
            try {
                ctrlSecuaz.insertar(Secuaz.restaurar(StringToInt(f[0]), f[1], textoOpcional(f[2]), StringToTRol(f[3]),
                        TEstadoSec.valueOf(f[4]), StringToLong(f[5]), StringToLong(f[6]), StringToInt(f[7])));
            } catch (IllegalArgumentException e) {
                throw errorFila(CtrlPersistencia.SECUACES, f, e);
            }
        }

        // La plantilla se pasa al crear la mision, asi que primero se agrupa por mision
        Map<String, Map<TRol, Integer>> plantillas = new HashMap<>();
        for (String[] f : filas(datos, CtrlPersistencia.PLANTILLAS)) {
            try {
                Map<TRol, Integer> plantilla = plantillas.computeIfAbsent(f[0], k -> new LinkedHashMap<>());
                if (plantilla.put(StringToTRol(f[1]), StringToInt(f[2])) != null) {
                    throw new IllegalArgumentException("el rol esta repetido");
                }
            } catch (IllegalArgumentException e) {
                throw errorFila(CtrlPersistencia.PLANTILLAS, f, e);
            }
        }
        for (Map.Entry<String, Map<TRol, Integer>> p : plantillas.entrySet()) {
            try {
                Mision.validarPlantilla(p.getValue());
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Seccion " + CtrlPersistencia.PLANTILLAS + ", mision " + p.getKey() + ": " + e.getMessage(), e);
            }
        }

        for (String[] f : filas(datos, CtrlPersistencia.MISIONES)) {
            try {
                ctrlMision.insertar(Mision.restaurar(f[0], textoOpcional(f[1]), StringToLong(f[2]), StringToDouble(f[3]),
                        StringToInt(f[4]), plantillas.get(f[0]), TEstado.valueOf(f[5])));
            } catch (IllegalArgumentException e) {
                throw errorFila(CtrlPersistencia.MISIONES, f, e);
            }
        }

        for (String[] f : filas(datos, CtrlPersistencia.MATERIAL)) {
            try {
                buscarMision(f[0]).añadirRequisitoMaterial(buscarObjeto(ctrlObjeto, f[1]), StringToInt(f[2]));
            } catch (IllegalArgumentException e) {
                throw errorFila(CtrlPersistencia.MATERIAL, f, e);
            }
        }

        for (String[] f : filas(datos, CtrlPersistencia.PRERREQUISITOS)) {
            try {
                buscarMision(f[0]).añadirPrerrequisito(buscarMision(f[1]));
            } catch (IllegalArgumentException e) {
                throw errorFila(CtrlPersistencia.PRERREQUISITOS, f, e);
            }
        }

        for (String[] f : filas(datos, CtrlPersistencia.EJECUCIONES)) {
            try {
                ctrlEjecucion.insertar(Ejecucion.restaurar(StringToInt(f[0]), buscarMision(f[1]), TEjecucion.valueOf(f[2]),
                        StringToInt(f[3]), StringToInt(f[4]), StringToDouble(f[5]), TResultado.valueOf(f[6]),
                        StringToBoolean(f[7]), f[8]));
            } catch (IllegalArgumentException e) {
                throw errorFila(CtrlPersistencia.EJECUCIONES, f, e);
            }
        }

        for (String[] f : filas(datos, CtrlPersistencia.PARTICIPACIONES)) {
            try {
                Ejecucion ejecucion = ctrlEjecucion.get(StringToInt(f[0]));
                if (ejecucion == null) throw new IllegalArgumentException("no existe la ejecucion " + f[0]);
                Secuaz secuaz = ctrlSecuaz.get(StringToInt(f[1]));
                if (secuaz == null) throw new IllegalArgumentException("no existe el secuaz " + f[1]);
                ejecucion.restaurarParticipacion(secuaz, StringToTRol(f[2]), StringToLong(f[3]), TConsecuencia.valueOf(f[4]));
            } catch (IllegalArgumentException e) {
                throw errorFila(CtrlPersistencia.PARTICIPACIONES, f, e);
            }
        }

        // El Reloj va antes que los movimientos porque un movimiento no puede ser posterior a la hora actual
        List<String[]> partida = filas(datos, CtrlPersistencia.PARTIDA);
        if (partida.size() != 1) {
            throw new IllegalArgumentException("Seccion " + CtrlPersistencia.PARTIDA + ": debe tener exactamente una fila");
        }
        String[] f = partida.get(0);
        try {
            Reloj.restaurar(StringToInt(f[2]));
            Don.restaurar(f[0], StringToLong(f[1]));
        } catch (IllegalArgumentException e) {
            throw errorFila(CtrlPersistencia.PARTIDA, f, e);
        }

        for (String[] m : filas(datos, CtrlPersistencia.MOVIMIENTOS)) {
            try {
                Don.getInstance().restaurarMovimiento(StringToInt(m[0]), StringToInt(m[1]), TMovimiento.valueOf(m[2]),
                        StringToLong(m[3]), m[4]);
            } catch (IllegalArgumentException e) {
                throw errorFila(CtrlPersistencia.MOVIMIENTOS, m, e);
            }
        }
    }

    /** Devuelve las filas de una seccion y lanza una excepcion si esa seccion no existe. */
    private List<String[]> filas(Map<String, List<String[]>> datos, String seccion) {
        List<String[]> filas = datos.get(seccion);
        if (filas == null) {
            throw new IllegalArgumentException("Falta la seccion " + seccion);
        }
        return filas;
    }

    /** Crea una excepcion que indica la seccion y la fila en las que se ha producido el error. */
    private IllegalArgumentException errorFila(String seccion, String[] fila, IllegalArgumentException causa) {
        return new IllegalArgumentException("Seccion " + seccion + ", fila " + String.join("|", fila) + ": " + causa.getMessage(), causa);
    }

    /** Busca la mision con el nombre en clave indicado y lanza una excepcion si no existe. */
    private Mision buscarMision(String nombre) {
        Mision mision = ctrlMision.get(nombre);
        if (mision == null) throw new IllegalArgumentException("no existe la mision " + nombre);
        return mision;
    }

    /** Busca el objeto con el nombre indicado y lanza una excepcion si no existe. */
    private Objeto buscarObjeto(CtrlObjeto ctrlObjeto, String nombre) {
        Objeto objeto = ctrlObjeto.get(nombre);
        if (objeto == null) throw new IllegalArgumentException("no existe el objeto " + nombre);
        return objeto;
    }

    /** Convierte un texto en entero. */
    private int StringToInt(String texto) {
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("no es un numero entero: " + texto);
        }
    }

    /** Convierte un texto en long. */
    private long StringToLong(String texto) {
        try {
            return Long.parseLong(texto);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("no es un numero entero: " + texto);
        }
    }

    /** Convierte un texto en double. */
    private double StringToDouble(String texto) {
        try {
            return Double.parseDouble(texto);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("no es un numero: " + texto);
        }
    }

    /** Convierte un texto en booleano aceptando unicamente "true" o "false". */
    // Boolean.parseBoolean devuelve false con cualquier texto, asi que se comprueba a mano
    private boolean StringToBoolean(String texto) {
        if (texto.equals("true")) return true;
        if (texto.equals("false")) return false;
        throw new IllegalArgumentException("no es true ni false: " + texto);
    }
}