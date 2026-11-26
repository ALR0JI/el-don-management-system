package main.model;

/**
 * @author Alejandro
 */
public final class Asalto extends TRol {

    Asalto() {
    }

    @Override
    public String name() {
        return "ASALTO";
    }

    @Override
    public int getOrden() {
        return 1;
    }

    @Override
    public double getComision() {
        return 20;
    }

    @Override
    public long getFianzaBase() {
        return 2000;
    }

    @Override
    public double getProbMuerte() {
        return 30;
    }
}