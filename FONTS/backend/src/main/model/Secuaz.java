package main.model;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.LinkedHashMap;

/**
 * Miembro de la organización. Guarda su estado, su dinero acumulado, su situación en prisión y sus participaciones.
 *
 * @author Noa
 */
public class Secuaz {

    /** Horas de condena tras una detención. */
    public static final int HORAS_PRISION = 72;

    private final int id;
    private String nombre;
    private String apodo;
    private final TRol especialidad;
    private TEstadoSec estado;
    private long dineroAcumulado;
    private long fianza;
    private int liberacion;
    private List<Participacion> participaciones;

    /**
     * Crea un secuaz en estado LIBRE, sin dinero acumulado, sin fianza y sin participaciones.
     *
     * @param id identificador del secuaz (mayor que 0)
     * @param nombre nombre del secuaz
     * @param apodo apodo del secuaz (puede ser nulo)
     * @param especialidad rol en el que es especialista
     * @throws IllegalArgumentException si el id no es mayor que 0, el nombre es nulo o vacío, o la especialidad es nula
     */
    public Secuaz(int id, String nombre, String apodo, TRol especialidad) {
        if (id <= 0) {
            throw new IllegalArgumentException("El id debe ser mayor que 0");
        }
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre no puede ser nulo ni vacío");
        }
        if (especialidad == null) {
            throw new IllegalArgumentException("La especialidad no puede ser nula");
        }

        this.id = id;
        this.nombre = nombre;
        this.apodo = apodo;
        this.especialidad = especialidad;
        this.estado = TEstadoSec.LIBRE;
        this.dineroAcumulado = 0L;
        this.fianza = 0L;
        this.liberacion = 0;
        this.participaciones = new ArrayList<>();
    }

    /** Devuelve el identificador del secuaz. */
    public int getId(){
        return id;
    }

    /** Devuelve el nombre del secuaz. */
    public String getNombre() {
        return nombre;
    }

    /** Devuelve el apodo del secuaz, o null si no tiene. */
    public String getApodo() {
        return apodo;
    }

    /** Devuelve el rol en el que es especialista. */
    public TRol getEspecialidad() {
        return especialidad;
    }

    /** Devuelve el estado actual del secuaz. */
    public TEstadoSec getEstado() {
        return estado;
    }

    /** Devuelve el total cobrado en los repartos. */
    public long getDineroAcumulado() {
        return dineroAcumulado;
    }

    /** Devuelve la fianza a pagar si está detenido (0 si no). */
    public long getFianza() {
        return fianza;
    }

    /** Devuelve la hora en la que sale de prisión (0 si no está detenido). */
    public int getLiberacion() {
        return liberacion;
    }

    /** Devuelve todas las participaciones del secuaz, incluidas las de ejecuciones en curso. */
    public List<Participacion> getParticipaciones() {
        return participaciones;
    }

    /**
     * Modifica el nombre del secuaz.
     *
     * @param nombre nuevo nombre del secuaz
     * @throws IllegalArgumentException si el nombre es nulo o vacío
     */
    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre no puede ser nulo ni vacío");
        }
        this.nombre = nombre;
    }

    /** Modifica el apodo del secuaz (puede ser nulo). */
    public void setApodo(String apodo) {
        this.apodo = apodo;
    }

    /**
     * Indica si está LIBRE.
     *
     * @return {@code true} si el estado del secuaz es {@link TEstadoSec#LIBRE}, {@code false} en caso contrario
     */
    public boolean esLibre() {
        return estado == TEstadoSec.LIBRE;
    }

    /**
     * Atributo derivado: participaciones en ejecuciones terminadas (experiencia).
     *
     * @return número de ejecuciones terminadas en las que ha participado
     */
    public int numMisiones(){
        int contador = 0;
        for (Participacion p : participaciones) {
            if (p.getEjecucion().getResultado() != TResultado.EN_CURSO) {
                contador++;
            }
        }
        return contador;
    }

    /**
     * Fianza base del rol + 100 por misión + 10 % del dinero acumulado.
     *
     * @return importe de la fianza calculada
     */
    public long calcularFianza(){
        return especialidad.getFianzaBase() + 100L * numMisiones() + Math.round(dineroAcumulado * 0.1);
    }

    /**
     * Atributo derivado: horas de condena que quedan, 0 si no está detenido y -1 si ya debería haber salido.
     *
     * @param horaActual hora de juego actual
     * @return horas de condena que quedan, 0 si no está detenido o -1 si ya ha cumplido la condena
     */
    public int getTiempoRestantePrision(int horaActual){
        if (estado != TEstadoSec.DETENIDO) return 0;
        else {
            int temps = liberacion - horaActual;
            if(temps > 0) return temps;
            else return -1;
        }
    }

    /**
     * Pasa de LIBRE a OCUPADO. Devuelve false si no estaba libre.
     *
     * @return {@code true} si estaba libre y ha pasado a ocupado, {@code false} en caso contrario
     */
    public boolean ocupar(){
        if(estado == TEstadoSec.LIBRE){
            estado = TEstadoSec.OCUPADO;
            return true;
        }
        return false;
    }

    /**
     * Añade una participación.
     *
     * @param p participación que se añade al secuaz
     * @throws IllegalArgumentException si la participación es nula
     */
    public void añadirParticipacion(Participacion p){
        if (p != null) this.participaciones.add(p);
        else throw new IllegalArgumentException("La participacion no puede ser nula");
    }

    /**
     * Suma dinero al acumulado (no admite negativos).
     *
     * @param monto dinero que se suma al acumulado
     * @throws IllegalArgumentException si el monto es negativo
     */
    public void acumularGanancia(long monto){
        if (monto < 0) throw new IllegalArgumentException("No puedes restar ganancias");
        dineroAcumulado += monto;
    }

    /**
     * Al acabar una misión: vuelve a LIBRE, queda DETENIDO (con fianza y hora de liberación) o MUERTO.
     *
     * @param c consecuencia que sufre el secuaz
     * @param horaActual hora de juego actual, usada para calcular la hora de liberación
     * @throws IllegalStateException si el secuaz no está OCUPADO
     * @throws IllegalArgumentException si la consecuencia es nula
     */
    public void procesarConsecuencia(TConsecuencia c, int horaActual){
        if (this.estado != TEstadoSec.OCUPADO) throw new IllegalStateException("El secuaz debe estar OCUPADO para procesar una consecuencia");
        if (c == null) throw new IllegalArgumentException("La consecuencia no puede ser nula");
        if(c == TConsecuencia.NINGUNA) estado = TEstadoSec.LIBRE;
        else if (c == TConsecuencia.DETENIDO) {
            estado = TEstadoSec.DETENIDO;
            fianza = calcularFianza();
            liberacion = horaActual + HORAS_PRISION;
        }
        else {
            estado = TEstadoSec.MUERTO;
            fianza = 0;
            liberacion = 0;
        }
    }

    /**
     * Libera al secuaz si ha cumplido la condena.
     *
     * @param horaActual hora de juego actual
     * @return {@code true} si estaba detenido y ha cumplido la condena, {@code false} en caso contrario
     */
    public boolean comprobarLiberacionAutomatica(int horaActual) {
        if (estado == TEstadoSec.DETENIDO && horaActual >=liberacion){
            liberar();
            return true;
        }
        else return false;
    }

    /**
     * Sale de prisión: vuelve a LIBRE y borra fianza y liberación.
     *
     * @throws IllegalStateException si el secuaz no está DETENIDO
     */
    public void liberar () {
        if (estado != TEstadoSec.DETENIDO) throw new IllegalStateException("El secuaz debe estar DETENIDO para liberarlo");
        estado = TEstadoSec.LIBRE;
        fianza = 0;
        liberacion = 0;
    }

    /**
     * Pasa a EXPULSADO solo si está LIBRE.
     *
     * @return {@code true} si estaba libre y ha sido expulsado, {@code false} en caso contrario
     */
    public boolean expulsar () {
        if (estado == TEstadoSec.LIBRE) {
            estado = TEstadoSec.EXPULSADO;
            return true;
        }
        return false;
    }

    /**
     * Secuaz con quien más misiones terminadas ha compartido (null si ninguno).
     * En caso de empate se queda con el primero que encuentra.
     *
     * @return cómplice habitual del secuaz, o {@code null} si no ha compartido ninguna misión terminada
     */
    public Secuaz obtenerCompliceHabitual(){
        Map<Secuaz, Integer> contadorCompaneros = new LinkedHashMap<>();
        for(Participacion p: hojaDeServicios()){
            Ejecucion ejecucion = p.getEjecucion();
            for(Participacion p2: ejecucion.getParticipaciones()){
                Secuaz companero = p2.getSecuaz();
                if (companero != null && companero.getId() != this.id) {
                    Integer value = contadorCompaneros.get(companero);
                    if (value != null) {
                        value++;
                    }
                    else value = 1;
                    contadorCompaneros.put(companero, value);
                }

            }
        }
        Secuaz complice = null;
        int maxColabos = 0;
        for (Map.Entry<Secuaz, Integer> entry : contadorCompaneros.entrySet()) {
            Secuaz companero = entry.getKey();
            Integer accesos  = entry.getValue();
            if(accesos > maxColabos){
                complice = companero;
                maxColabos = accesos;
            }
        }
        return complice;
    }

    /**
     * Participaciones en ejecuciones terminadas.
     *
     * @return lista de participaciones del secuaz en ejecuciones que ya no están en curso
     */
    public List<Participacion> hojaDeServicios(){
        List<Participacion> resultado = new ArrayList<Participacion>();
        for (Participacion p : participaciones) {
            if (p.getEjecucion().getResultado() != TResultado.EN_CURSO) resultado.add(p);
        }
        return resultado;
    }

    /**
     * Crea un secuaz con el estado guardado en la partida. Se usa al cargar la partida.
     * Las participaciones no se restauran aquí: se añaden después al recrear las ejecuciones.
     *
     * @param id identificador del secuaz (mayor que 0)
     * @param nombre nombre del secuaz
     * @param apodo apodo del secuaz (puede ser nulo)
     * @param especialidad rol en el que es especialista
     * @param estado estado guardado del secuaz
     * @param dineroAcumulado total cobrado en los repartos
     * @param fianza fianza a pagar si está detenido (0 si no)
     * @param liberacion hora en la que sale de prisión (0 si no está detenido)
     * @return secuaz con los datos indicados
     * @throws IllegalArgumentException si el estado es nulo, el dinero acumulado, la fianza o la liberación son negativos,
     *                                  o alguno de los datos que valida la constructora no es válido
     */
    public static Secuaz restaurar(int id, String nombre, String apodo, TRol especialidad, TEstadoSec estado,
                                   long dineroAcumulado, long fianza, int liberacion) {
        if (estado == null) {
            throw new IllegalArgumentException("El estado no puede ser nulo");
        }
        if (dineroAcumulado < 0 || fianza < 0 || liberacion < 0) {
            throw new IllegalArgumentException("El dinero acumulado, la fianza y la liberacion no pueden ser negativos");
        }

        Secuaz s = new Secuaz(id, nombre, apodo, especialidad);
        s.estado = estado;
        s.dineroAcumulado = dineroAcumulado;
        s.fianza = fianza;
        s.liberacion = liberacion;
        return s;
    }

}
