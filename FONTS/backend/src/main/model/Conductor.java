package main.model;

/**
 * Rol de conductor, que tiene orden 0, una comision del 15 %, una fianza base de 1500 y una probabilidad de muerte del 10 %, y que ademas redefine esConductor() para que devuelva true.
 *
 * @author Alejandro
 */
public final class Conductor extends TRol {

    /** Constructora visible solo dentro del paquete, ya que la unica instancia se guarda en {@link TRol#CONDUCTOR}. */
    Conductor() {
    }

    /** Devuelve el nombre del rol, CONDUCTOR. */
    @Override
    public String name() {
        return "CONDUCTOR";
    }

    /** Devuelve el orden del rol, 0. */
    @Override
    public int getOrden() {
        return 0;
    }

    /** Devuelve la comision del rol, 15 %. */
    @Override
    public double getComision() {
        return 15;
    }

    /** Devuelve la fianza base del rol, 1500. */
    @Override
    public long getFianzaBase() {
        return 1500;
    }

    /** Devuelve la probabilidad de muerte del rol, 10 %. */
    @Override
    public double getProbMuerte() {
        return 10;
    }

    /** Devuelve true, ya que este rol es el CONDUCTOR. */
    @Override
    public boolean esConductor() {
        return true;
    }
}