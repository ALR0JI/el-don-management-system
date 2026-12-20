package main.model;

/**
 * Consecuencia que sufre un participante al terminar una ejecucion.
 *
 * @author Alejandro
 */
public enum TConsecuencia {
    /** El participante vuelve a estar libre. */
    NINGUNA,
    /** El participante queda detenido. */
    DETENIDO,
    /** El participante muere. */
    MUERTO;
}