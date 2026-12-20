package main.model;

/**
 * Rol de hacker, que tiene orden 2, una comision del 3 %, una fianza base de 300 y una probabilidad de muerte del 5 %.
 *
 * @author Alejandro
 */
public final class Hacker extends TRol {

    /** Constructora visible solo dentro del paquete, ya que la unica instancia se guarda en {@link TRol#HACKER}. */
    Hacker() {
    }

    /** Devuelve el nombre del rol, HACKER. */
    @Override
    public String name() {
        return "HACKER";
    }

    /** Devuelve el orden del rol, 2. */
    @Override
    public int getOrden() {
        return 2;
    }

    /** Devuelve la comision del rol, 3 %. */
    @Override
    public double getComision() {
        return 3;
    }

    /** Devuelve la fianza base del rol, 300. */
    @Override
    public long getFianzaBase() {
        return 300;
    }

    /** Devuelve la probabilidad de muerte del rol, 5 %. */
    @Override
    public double getProbMuerte() {
        return 5;
    }
}
