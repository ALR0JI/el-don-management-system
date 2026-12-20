package main.model;

/**
 * Rol de cerrajero, que tiene orden 3, una comision del 5 %, una fianza base de 500 y una probabilidad de muerte del 15 %.
 *
 * @author Alejandro
 */
public final class Cerrajero extends TRol {

    /** Constructora visible solo dentro del paquete, ya que la unica instancia se guarda en {@link TRol#CERRAJERO}. */
    Cerrajero() {
    }

    /** Devuelve el nombre del rol, CERRAJERO. */
    @Override
    public String name() {
        return "CERRAJERO";
    }

    /** Devuelve el orden del rol, 3. */
    @Override
    public int getOrden() {
        return 3;
    }

    /** Devuelve la comision del rol, 5 %. */
    @Override
    public double getComision() {
        return 5;
    }

    /** Devuelve la fianza base del rol, 500. */
    @Override
    public long getFianzaBase() {
        return 500;
    }

    /** Devuelve la probabilidad de muerte del rol, 15 %. */
    @Override
    public double getProbMuerte() {
        return 15;
    }
}
