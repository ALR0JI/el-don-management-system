package main.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.HashSet;
import java.util.Set;

/**
 * Un intento de realizar una misión (un golpe). Guarda quién participa, cuándo
 * empieza y acaba, su probabilidad de éxito y, al terminar, el resultado, el
 * material perdido y lo que cobra cada secuaz.
 *
 * Una ejecución se crea con {@link #iniciar} (ocupa a los secuaces y descuenta
 * el material) y se cierra con {@link #finalizar} cuando el reloj llega a su
 * hora de fin, que es cuando se tira el dado del éxito y de los incidentes.
 *
 * @author Pol
 */

public class Ejecucion {

    /**
     * Probabilidad base (en %) de que un participante sufra un incidente si la
     * misión fracasa. Se divide por {@code 1 + 0.1 * numMisiones} del secuaz.
     */
    public static final double PROB_INCIDENTE_BASE = 40;


    private int id;
    private Mision mision;
    private TEjecucion tipo;
    private int inicio;
    private int fin;
    private double probExito;
    private TResultado resultado;
    private boolean leida;
    private String materialPerdido;
    private List<Participacion> participaciones;

    /**
     * Crea una ejecución en curso de la misión indicada, comprobando que los datos sean válidos. Solo se usa
     * desde los métodos de creación de la clase.
     */
    private Ejecucion (int id, Mision mision, TEjecucion tipo, int inicio) {

        if (id <= 0) {
                throw new IllegalArgumentException("El id de la ejecucion debe ser mayor que 0");
        }
        if (mision == null) {
                throw new IllegalArgumentException("La mision no puede ser nula");
        }
        if (tipo == null) {
                throw new IllegalArgumentException("El tipo de ejecucion no puede ser nulo");
        }
        if (inicio < 0) {
                throw new IllegalArgumentException("La hora de inicio no puede ser negativa");
        }

        this.id = id;
        this.mision = mision;
        this.tipo = tipo;
        this.inicio = inicio;
        this.fin = inicio + mision.getDuracion();
        this.resultado = TResultado.EN_CURSO;
        this.leida = false;
        this.materialPerdido = "";
        this.participaciones = new ArrayList<>();
    }

    /**
     * Inicia una ejecución nueva de la misión con el equipo indicado.
     * Primero lo comprueba todo y solo si todo es correcto hace los cambios:
     * crea las participaciones, pone a los secuaces en OCUPADO, descuenta el
     * material del almacén y registra la ejecución en la misión.
     *
     * @param id         identificador de la nueva ejecución (mayor que 0)
     * @param mision     misión que se ejecuta
     * @param tipo       MANUAL o AUTOMATICA
     * @param horaActual hora del reloj en la que empieza
     * @param asignacion secuaces que ocupan cada rol de la plantilla
     * @return la ejecución creada, en estado EN_CURSO
     * @throws IllegalStateException    si la misión no se puede iniciar, algún secuaz no está libre o falta material
     * @throws IllegalArgumentException si el equipo no cubre la plantilla exactamente o tiene secuaces repetidos
     */
    public static Ejecucion iniciar(int id, Mision mision, TEjecucion tipo,
                                    int horaActual, Map<TRol, List<Secuaz>> asignacion) {
        // ---- Validaciones ----
        if (!mision.puedeIniciarse()) {
            throw new IllegalStateException("La mision no se puede iniciar");
        }

        validarEquipo(mision, asignacion);
        for (List<Secuaz> equipo : asignacion.values()) {
            for (Secuaz s : equipo) {
                if (!s.esLibre()) {
                    throw new IllegalStateException("El secuaz " + s.getId() + " no esta libre");
                }
            }
        }

        for (RequisitoMaterial r : mision.getRequisitosMateriales()) {
            if (!r.esSuficienteEnAlmacen()) {
                throw new IllegalStateException("Falta material: " + r.getObjeto().getNombre());
            }
        }

        // ---- Cambios (solo si tod0 lo anterior ha ido bien) ----
        Ejecucion e = new Ejecucion(id, mision, tipo, horaActual);
        e.probExito = calcularProbabilidadExito(mision, asignacion);

        for (Map.Entry<TRol, List<Secuaz>> puesto : asignacion.entrySet()) {
            for (Secuaz s : puesto.getValue()) {
                Participacion p = new Participacion(s, e, puesto.getKey());
                e.participaciones.add(p);
                s.ocupar();
            }
        }
        for (RequisitoMaterial r : mision.getRequisitosMateriales()) {
            r.getObjeto().descontar(r.getCantidad());
        }
        mision.registrarEjecucion(e);
        return e;
    }

    /**
     * Comprueba que el equipo cubre la plantilla de la misión: cada rol con el
     * número exacto de secuaces, ningún rol que no esté en la plantilla y ningún
     * secuaz nulo o repetido. Un secuaz puede ocupar un rol que no es el suyo.
     *
     * @param mision     misión cuya plantilla hay que cubrir
     * @param asignacion secuaces asignados a cada rol
     * @throws IllegalArgumentException si el equipo no es válido
     */
    public static void validarEquipo(Mision mision, Map<TRol, List<Secuaz>> asignacion) {
        for (PlantillaRol pr : mision.getPlantillasRol()) {
            List<Secuaz> equipo = asignacion.get(pr.getRol());
            if (equipo == null || equipo.size() != pr.getCantidad()) {
                throw new IllegalArgumentException("Puesto mal cubierto: " + pr.getRol());
            }
        }
        for (TRol rol : asignacion.keySet()) {
            if (mision.getCantidadRol(rol) == 0) {
                throw new IllegalArgumentException("Puesto que no esta en la plantilla: " + rol);
            }
        }

        Set<Secuaz> vistos = new HashSet<>();
        for (List<Secuaz> equipo : asignacion.values()) {
            for (Secuaz s : equipo) {
                if (s == null || !vistos.add(s)) {
                    throw new IllegalArgumentException("Secuaz nulo o repetido");
                }
            }
        }
    }

    /**
     * Calcula la probabilidad de éxito con un equipo:
     * {@code m / N * (100 - k)}, donde m es el número de secuaces que ocupan un
     * rol de su propia especialidad, N el personal total de la misión y k su
     * probabilidad de fracaso.
     *
     * @param mision     misión que se quiere ejecutar
     * @param asignacion secuaces asignados a cada rol
     * @return la probabilidad de éxito, entre 0 y 100
     */
    public static double calcularProbabilidadExito(Mision mision,
                                                   Map<TRol, List<Secuaz>> asignacion) {
        int n = mision.getPersonalTotal();
        int m = 0;
        for (Map.Entry<TRol, List<Secuaz>> puesto : asignacion.entrySet()) {
            int encajes = 0;
            for (Secuaz s : puesto.getValue()) {
                if (s.getEspecialidad() == puesto.getKey()) encajes++;
            }
            m += Math.min(encajes, mision.getCantidadRol(puesto.getKey()));
        }
        return (double) m / n * (100 - mision.getProbFracaso());
    }
    /**
     * Indica si la ejecución todavía está en curso.
     *
     * @return {@code true} si la ejecución todavía no ha terminado
     */
    public boolean estaEnCurso() {
        return resultado == TResultado.EN_CURSO;
    }

    /**
     * Horas que faltan para que termine la ejecución.
     *
     * @param horaActual hora actual del reloj
     * @return las horas que faltan, o 0 si ya ha llegado a su fin
     */
    public int getTiempoRestante(int horaActual) {
        return Math.max(0, fin - horaActual);
    }

    /**
     * Termina la ejecución y aplica sus efectos. Tira el dado del éxito con
     * la probabilidad calculada al iniciar y, según el resultado:
     * devuelve al almacén el material que no se pierde; si hay éxito, reparte el
     * botín (comisión de cada secuaz y el resto para el Don); si fracasa, cada
     * participante puede morir o ser detenido. Al final actualiza el estado de la misión.
     *
     * @param horaActual hora actual del reloj (debe ser igual o posterior al fin)
     * @param random     generador aleatorio para las tiradas
     * @throws IllegalStateException si la ejecución ya había terminado o todavía no ha llegado a su fin
     */
    public void finalizar(int horaActual, Random random) {
        if (resultado != TResultado.EN_CURSO) {
            throw new IllegalStateException("La ejecucion ya ha terminado");
        }
        if (horaActual < fin) {
            throw new IllegalStateException("La ejecucion aun no ha llegado a su fin");
        }

        // 1. Probabilidad de incidente de cada participante (ANTES de cambiar el resultado)
        double[] probIncidente = new double[participaciones.size()];
        for (int i = 0; i < participaciones.size(); i++) {
            Secuaz s = participaciones.get(i).getSecuaz();
            probIncidente[i] = PROB_INCIDENTE_BASE / (1 + 0.1 * s.numMisiones());
        }

        // 2. Tirada de exito
        boolean exito = random.nextDouble() * 100 < probExito;
        resultado = exito ? TResultado.EXITO : TResultado.FRACASO;

        // 3. Material
        StringBuilder perdido = new StringBuilder();
        for (RequisitoMaterial r : mision.getRequisitosMateriales()) {
            Objeto objeto = r.getObjeto();
            int perdidas = objeto.calcularUnidadesPerdidas(r.getCantidad(), exito, random);
            if (r.getCantidad() - perdidas > 0) {
                objeto.añadir(r.getCantidad() - perdidas);
            }
            if (perdidas > 0) {
                if (perdido.length() > 0) perdido.append(", ");
                perdido.append(objeto.getNombre()).append(" x ").append(perdidas);
            }
        }
        materialPerdido = perdido.toString();

        // 4 y 5. Reparto o consecuencias
        if (exito) {
            long total = 0;
            for (Participacion p : participaciones) {
                total += p.liquidarCobro(mision.getBotin());
            }
            Don.getInstance().registrarComision(mision.getBotin() - total,
                    "Comisión " + mision.getNombreClave());
            for (Participacion p : participaciones) {
                p.aplicarConsecuencia(TConsecuencia.NINGUNA, horaActual);
            }
        } else {
            for (int i = 0; i < participaciones.size(); i++) {
                Participacion p = participaciones.get(i);
                TConsecuencia c = TConsecuencia.NINGUNA;
                if (random.nextDouble() * 100 < probIncidente[i]) {
                    c = p.getSecuaz().getEspecialidad()
                            .decidirConsecuencia(random.nextDouble() * 100);
                }
                p.aplicarConsecuencia(c, horaActual);
            }
        }

        // 6. Actualizar el estado de la mision
        mision.actualizarEstado();
    }

    /**
     * Cuenta cuántos participantes han acabado con una consecuencia.
     *
     * @param c consecuencia que se quiere contar (por ejemplo MUERTO o DETENIDO)
     * @return el número de participaciones con esa consecuencia
     */
    public int contarConsecuencias(TConsecuencia c) {
        int cuenta = 0;
        for (Participacion p : participaciones) {
            if (p.getConsecuencia() == c) {
                cuenta++;
            }
        }
        return cuenta;
    }

    /**
     * Devuelve el total cobrado por los secuaces de esta ejecución.
     *
     * @return la suma de lo que han cobrado todos los secuaces de esta ejecución
     */
    public long getTotalCobrado() {
        long total = 0;
        for (Participacion p : participaciones) {
            total += p.getCobrado();
        }
        return total;
    }

    /**
     * Devuelve la comisión del Don en esta ejecución.
     *
     * @return la parte del botín que se queda el Don si hubo éxito, o 0 si no
     */
    public long getComisionDon() {
        if (resultado == TResultado.EXITO) {
            return mision.getBotin() - getTotalCobrado();
        }
        return 0;
    }

    /**
     * Marca la ejecución como leída en los avisos. No hace nada si todavía está en curso.
     */
    public void marcarComoLeida() {
        if (!estaEnCurso()) {
            leida = true;
        }
    }

    /**
     * Reconstruye una ejecución guardada al cargar la partida, sin volver a
     * aplicar sus efectos (no ocupa secuaces ni descuenta material).
     * Las participaciones se añaden después con {@link #restaurarParticipacion}.
     *
     * @param id              identificador de la ejecución
     * @param mision          misión ejecutada
     * @param tipo            MANUAL o AUTOMATICA
     * @param inicio          hora de inicio
     * @param fin             hora de fin
     * @param probExito       probabilidad de éxito guardada (0-100)
     * @param resultado       resultado guardado
     * @param leida           si el aviso ya se había leído
     * @param materialPerdido texto del material perdido (puede ser nulo)
     * @return la ejecución restaurada
     * @throws IllegalArgumentException si los datos guardados no son coherentes
     */
    public static Ejecucion restaurar(int id, Mision mision, TEjecucion tipo, int inicio, int fin, double probExito,
                                      TResultado resultado, boolean leida, String materialPerdido) {
        if (fin < inicio) {
            throw new IllegalArgumentException("La hora de fin no puede ser anterior a la de inicio");
        }
        if (probExito < 0 || probExito > 100) {
            throw new IllegalArgumentException("La probabilidad de exito debe estar entre 0 y 100");
        }
        if (resultado == null) {
            throw new IllegalArgumentException("El resultado no puede ser nulo");
        }

        Ejecucion e = new Ejecucion(id, mision, tipo, inicio);
        e.fin = fin;
        e.probExito = probExito;
        e.resultado = resultado;
        e.leida = leida;
        e.materialPerdido = materialPerdido == null ? "" : materialPerdido;
        mision.registrarEjecucion(e);
        return e;
    }

    /**
     * Añade una participación guardada al cargar la partida.
     *
     * @param secuaz       secuaz que participó
     * @param rol          rol que ocupó
     * @param cobrado      dinero que cobró
     * @param consecuencia lo que le pasó al terminar
     */
    public void restaurarParticipacion(Secuaz secuaz, TRol rol, long cobrado, TConsecuencia consecuencia) {
        participaciones.add(Participacion.restaurar(secuaz, this, rol, cobrado, consecuencia));
    }


    /**
     * Devuelve el identificador de la ejecución.
     *
     * @return el identificador de la ejecución
     */
    public int getId() {return id; }
    /**
     * Devuelve la misión ejecutada.
     *
     * @return la misión ejecutada
     */
    public Mision getMision() {return mision; }
    /**
     * Devuelve el tipo de la ejecución.
     *
     * @return si la ejecución fue MANUAL o AUTOMATICA
     */
    public TEjecucion getTipo() {return tipo; }
    /**
     * Devuelve la hora de inicio de la ejecución.
     *
     * @return la hora de inicio
     */
    public int getInicio() {return inicio; }
    /**
     * Devuelve la hora de fin de la ejecución.
     *
     * @return la hora de fin (inicio más la duración de la misión)
     */
    public int getFin() {return fin;}
    /**
     * Devuelve la probabilidad de éxito de la ejecución.
     *
     * @return la probabilidad de éxito fijada al iniciar (0-100)
     */
    public double getProbExito() {return probExito; }
    /**
     * Devuelve el resultado de la ejecución.
     *
     * @return EN_CURSO, EXITO o FRACASO
     */
    public TResultado getResultado() { return resultado; }
    /**
     * Indica si el aviso de esta ejecución ya se ha leído.
     *
     * @return {@code true} si el aviso de esta ejecución ya se ha leído
     */
    public boolean isLeida() { return leida; }
    /**
     * Devuelve el material perdido en la ejecución.
     *
     * @return el material perdido, por ejemplo "Taladro x 1, Coche x 2", o vacío si no se perdió nada
     */
    public String getMaterialPerdido() { return materialPerdido; }
    /**
     * Devuelve las participaciones de la ejecución.
     *
     * @return las participaciones de la ejecución (lista no modificable)
     */
    public List<Participacion> getParticipaciones() {
        return Collections.unmodifiableList(participaciones);
    }

}
