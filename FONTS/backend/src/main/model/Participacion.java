
package main.model;

/**
 * Participación de un secuaz en una ejecución. Describe el rol que ocupa, lo que cobra y la consecuencia que sufre.
 * Al crearse se registra en el secuaz.
 *
 * @author Noa
 */
public class Participacion {

    private Secuaz secuaz;
    private Ejecucion ejecucion;
    private TRol rolDesempenado;
    private long cobrado;
    private TConsecuencia consecuencia;

    /**
     * Crea la participación de un secuaz en una ejecución, sin cobro ni consecuencia, y la registra en el secuaz.
     *
     * @param secuaz secuaz que participa
     * @param ejecucion ejecución en la que participa
     * @param rolDesempenado puesto de la plantilla que ocupa (puede no ser su especialidad)
     * @throws IllegalArgumentException si el secuaz, la ejecución o el rol son nulos
     */
    public Participacion(Secuaz secuaz, Ejecucion ejecucion, TRol rolDesempenado) {
        if (secuaz == null) throw new IllegalArgumentException("El secuaz no puede ser nulo");
        if (ejecucion == null) throw new IllegalArgumentException("La ejecucion no puede ser nula");
        if (rolDesempenado == null) throw new IllegalArgumentException("El rol no puede ser nulo");

        this.secuaz = secuaz;
        this.ejecucion = ejecucion;
        this.rolDesempenado = rolDesempenado;

        cobrado = 0;
        consecuencia = TConsecuencia.NINGUNA;

        secuaz.añadirParticipacion(this);
    }

    /** Devuelve el secuaz que participa. */
    public Secuaz getSecuaz() {
        return secuaz;
    }

    /** Devuelve la ejecución en la que participa. */
    public Ejecucion getEjecucion() {
        return ejecucion;
    }

    /** Devuelve el puesto de la plantilla que ocupa. */
    public TRol getRolDesempenado() {
        return rolDesempenado;
    }

    /** Devuelve el dinero cobrado en esta ejecución. */
    public long getCobrado() {
        return cobrado;
    }

    /** Devuelve la consecuencia sufrida en esta ejecución. */
    public TConsecuencia getConsecuencia() {
        return consecuencia;
    }

    /**
     * Indica si el rol ocupado coincide con la especialidad del secuaz.
     *
     * @return {@code true} si el rol desempeñado es la especialidad del secuaz, {@code false} en caso contrario
     */
    public boolean esEnSuEspecialidad(){
        return secuaz.getEspecialidad() == rolDesempenado;
    }

    /**
     * Calcula la comisión según la especialidad del secuaz, redondeada hacia arriba para que nunca
     * cobre menos de su porcentaje, la suma a su dinero acumulado y la devuelve. Solo si la ejecución tuvo éxito.
     *
     * @param botin botín de la misión que se reparte
     * @return dinero cobrado por el secuaz en esta ejecución
     * @throws IllegalStateException si la ejecución no ha terminado con {@link TResultado#EXITO}
     */
    public long liquidarCobro(long botin) {
        if (ejecucion.getResultado() != TResultado.EXITO) throw new IllegalStateException("La misión debe haber acabado con exito");
        double porcentajeComision = secuaz.getEspecialidad().getComision();
        //Se redondea hacia arriba para que el secuaz nunca cobre menos de su porcentaje
        cobrado = (long) Math.ceil((botin * porcentajeComision) / 100);
        secuaz.acumularGanancia(cobrado);
        return cobrado;

    }

    /**
     * Guarda la consecuencia y la aplica al secuaz. Las consecuencias negativas solo se permiten si la ejecución fracasó.
     *
     * @param c consecuencia que sufre el secuaz
     * @param horaActual hora de juego actual, usada para calcular la liberación si queda detenido
     * @throws IllegalArgumentException si la consecuencia es nula, o es negativa y la ejecución no ha fracasado
     * @throws IllegalStateException si la ejecución todavía está en curso
     */
    public void aplicarConsecuencia(TConsecuencia c, int horaActual){
        if(c == null) throw new IllegalArgumentException("La consecuencia no puede ser nula");
        if(ejecucion.getResultado() == TResultado.EN_CURSO) throw new IllegalStateException("La misión debe haber acabado");
        if(c != TConsecuencia.NINGUNA && ejecucion.getResultado() != TResultado.FRACASO) throw new IllegalArgumentException("La consecuencia negativa solo se aplica en ejecuciones de FRACASO");

        consecuencia = c;
         secuaz.procesarConsecuencia(c, horaActual);
    }

    /**
     * Crea una participación con los datos guardados en la partida, sin volver a aplicar sus efectos. Se usa al cargar la partida.
     *
     * @param secuaz secuaz que participó
     * @param ejecucion ejecución en la que participó
     * @param rolDesempenado rol que ocupó
     * @param cobrado dinero que cobró
     * @param consecuencia consecuencia que sufrió al terminar
     * @return participación con los datos indicados
     * @throws IllegalArgumentException si lo cobrado es negativo, la consecuencia es nula
     *                                  o alguno de los datos que valida la constructora no es válido
     */
    public static Participacion restaurar(Secuaz secuaz, Ejecucion ejecucion, TRol rolDesempenado,
                                          long cobrado, TConsecuencia consecuencia) {
        if (cobrado < 0) throw new IllegalArgumentException("Lo cobrado no puede ser negativo");
        if (consecuencia == null) throw new IllegalArgumentException("La consecuencia no puede ser nula");

        Participacion p = new Participacion(secuaz, ejecucion, rolDesempenado);
        p.cobrado = cobrado;
        p.consecuencia = consecuencia;
        return p;
    }

}
