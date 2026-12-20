package main.model;

/**
 * Uso de un objeto.
 *
 * @author Alejandro
 */
public enum TUso {
    /** Vuelve al inventario despues de la mision, aunque puede perderse si esta fracasa. */
    REUTILIZABLE,
    /** Se pierde siempre que se usa en una mision. */
    SE_GASTA;
}