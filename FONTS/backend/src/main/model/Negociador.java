package main.model;

/**
 * Rol de negociador, que tiene orden 4, una comision del 10 %, una fianza base de 1000 y una probabilidad de muerte del 10 %.
 *
 * @author Alejandro
 */
public final class Negociador extends TRol {

    /** Constructora visible solo dentro del paquete, ya que la unica instancia se guarda en {@link TRol#NEGOCIADOR}. */
    Negociador() {
    }

    /** Devuelve el nombre del rol, NEGOCIADOR. */
    @Override
    public String name() {
        return "NEGOCIADOR";
    }

    /** Devuelve el orden del rol, 4. */
    @Override
    public int getOrden() {
        return 4;
    }

    /** Devuelve la comision del rol, 10 %. */
    @Override
    public double getComision() {
        return 10;
    }

    /** Devuelve la fianza base del rol, 1000. */
    @Override
    public long getFianzaBase() {
        return 1000;
    }

    /** Devuelve la probabilidad de muerte del rol, 10 %. */
    @Override
    public double getProbMuerte() {
        return 10;
    }
}
