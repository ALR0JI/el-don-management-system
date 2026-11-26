package main.model;

/**
 * @author Alejandro
 */
public final class Hacker extends TRol {

    Hacker() {
    }

    @Override
    public String name() {
        return "HACKER";
    }

    @Override
    public int getOrden() {
        return 2;
    }

    @Override
    public double getComision() {
        return 3;
    }

    @Override
    public long getFianzaBase() {
        return 300;
    }

    @Override
    public double getProbMuerte() {
        return 5;
    }
}
