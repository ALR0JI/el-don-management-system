package main.model;

/**
 * @author Alejandro
 */
public final class Cerrajero extends TRol {

    Cerrajero() {
    }

    @Override
    public String name() {
        return "CERRAJERO";
    }

    @Override
    public int getOrden() {
        return 3;
    }

    @Override
    public double getComision() {
        return 5;
    }

    @Override
    public long getFianzaBase() {
        return 500;
    }

    @Override
    public double getProbMuerte() {
        return 15;
    }
}
