package main.model;

/**
 * @author Alejandro
 */
public final class Negociador extends TRol {

    Negociador() {
    }

    @Override
    public String name() {
        return "NEGOCIADOR";
    }

    @Override
    public int getOrden() {
        return 4;
    }

    @Override
    public double getComision() {
        return 10;
    }

    @Override
    public long getFianzaBase() {
        return 1000;
    }

    @Override
    public double getProbMuerte() {
        return 10;
    }
}
