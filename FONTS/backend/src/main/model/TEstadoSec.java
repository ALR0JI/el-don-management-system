package main.model;

/**
 * Estado de un secuaz.
 *
 * @author Alejandro
 */
public enum TEstadoSec {
    /** Se le puede asignar a una mision. */
    LIBRE,
    /** Participa en una ejecucion que todavia esta en curso. */
    OCUPADO,
    /** Esta en prision hasta que cumpla la condena o se pague su fianza. */
    DETENIDO,
    /** Ha muerto en una mision. */
    MUERTO,
    /** Ha sido expulsado de la organizacion. */
    EXPULSADO;
}