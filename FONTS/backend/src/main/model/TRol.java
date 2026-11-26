package main.model;

import java.util.List;

/**
 * @author Alejandro
 *
 * TRol es una clase y no una interfaz para poder redefinir las funciones entre otros
 */
public abstract class TRol implements Comparable<TRol> {
    public static final TRol CONDUCTOR = new Conductor();
    public static final TRol ASALTO = new Asalto();
    public static final TRol HACKER = new Hacker();
    public static final TRol CERRAJERO = new Cerrajero();
    public static final TRol NEGOCIADOR = new Negociador();

    private static final List<TRol> VALORES = List.of(CONDUCTOR, ASALTO, HACKER, CERRAJERO, NEGOCIADOR);

    TRol() {}

    public abstract String name();

    public abstract int getOrden();

    public abstract double getComision();

    public abstract long getFianzaBase();

    public abstract double getProbMuerte();

    public static TRol[] values() {
        return VALORES.toArray(new TRol[0]);
    }

    public static TRol valueOf(String nombre) {
        if (nombre == null) {
            throw new IllegalArgumentException("El nombre del rol no puede ser nulo");
        }
        for (TRol rol : VALORES) {
            if (rol.name().equals(nombre)) return rol;
        }
        throw new IllegalArgumentException("No existe el rol " + nombre);
    }

    public double getProbDetencion() {
        return 100 - getProbMuerte();
    }

    public boolean esConductor() {
        return false;
    }

    public TConsecuencia decidirConsecuencia(double tirada) {
        if (tirada < getProbMuerte()) return TConsecuencia.MUERTO;
        else return TConsecuencia.DETENIDO;
    }

    // Redefinicion de las funciones (propias de Java y del Comparable)
    @Override
    public final int compareTo(TRol otro) {
        return Integer.compare(getOrden(), otro.getOrden());
    }

    @Override
    public final boolean equals(Object o) {
        return this == o;
    }

    @Override
    public final int hashCode() {
        return getOrden();
    }

    @Override
    public String toString() {
        return name();
    }
}