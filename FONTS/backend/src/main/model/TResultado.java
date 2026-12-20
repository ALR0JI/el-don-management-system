package main.model;

/**
 * Resultado de una ejecucion.
 *
 * @author Alejandro
 */
public enum TResultado {
    /** La ejecucion todavia no ha terminado. */
    EN_CURSO,
    /** La mision ha tenido exito. */
    EXITO,
    /** La mision ha fracasado. */
    FRACASO;
}