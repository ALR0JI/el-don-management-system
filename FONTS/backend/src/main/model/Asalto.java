package main.model;

/**
 * Rol de asalto, que tiene orden 1, una comision del 20 %, una fianza base de 2000 y una probabilidad de muerte del 30 %.
 *
 * @author Alejandro
 */
public final class Asalto extends TRol {

    /** Constructora visible solo dentro del paquete, ya que la unica instancia se guarda en {@link TRol#ASALTO}. */
    Asalto() {
    }

    /** Devuelve el nombre del rol, ASALTO. */
    @Override
    public String name() {
        return "ASALTO";
    }

    /** Devuelve el orden del rol, 1. */
    @Override
    public int getOrden() {
        return 1;
    }

    /** Devuelve la comision del rol, 20 %. */
    @Override
    public double getComision() {
        return 20;
    }

    /** Devuelve la fianza base del rol, 2000. */
    @Override
    public long getFianzaBase() {
        return 2000;
    }

    /** Devuelve la probabilidad de muerte del rol, 30 %. */
    @Override
    public double getProbMuerte() {
        return 30;
    }
}