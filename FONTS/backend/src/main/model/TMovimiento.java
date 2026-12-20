package main.model;

/**
 * Tipo de movimiento de caja.
 *
 * @author Alejandro
 */
public enum TMovimiento {
    /** Ingreso de la comision del Don tras una mision con exito. */
    COMISION,
    /** Gasto en material del mercado negro. */
    COMPRA,
    /** Gasto en el fichaje de un candidato. */
    FICHAJE,
    /** Gasto en la fianza de un secuaz detenido. */
    FIANZA;
}