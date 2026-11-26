package main.model;

/**
 * @author Alejandro
 */
public final class Conductor extends TRol {

    Conductor() {
    }

    @Override
    public String name() {
        return "CONDUCTOR";
    }

    @Override
    public int getOrden() {
        return 0;
    }

    @Override
    public double getComision() {
        return 15;
    }

    @Override
    public long getFianzaBase() {
        return 1500;
    }

    @Override
    public double getProbMuerte() {
        return 10;
    }

    @Override
    public boolean esConductor() {
        return true;
    }
}