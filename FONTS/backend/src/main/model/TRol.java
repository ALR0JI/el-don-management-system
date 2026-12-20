package main.model;

import java.util.List;

/**
 * Rol de especialista, que se ha implementado como una clase abstracta con una subclase final por rol (Conductor, Asalto, Hacker, Cerrajero y Negociador) en la que se redefinen los datos de ese rol. Cada subclase tiene una unica instancia guardada en una constante de TRol, de modo que el resto del codigo usa los roles como si fueran un enumerado ({@code TRol.CONDUCTOR}, {@code TRol.ASALTO}, etc.) y los compara con {@code ==}.
 * <p>
 * TRol es una clase y no una interfaz para poder redefinir las funciones, entre otros motivos.
 *
 * @author Alejandro
 */
public abstract class TRol implements Comparable<TRol> {
    /** Unica instancia de Conductor. */
    public static final TRol CONDUCTOR = new Conductor();
    /** Unica instancia de Asalto. */
    public static final TRol ASALTO = new Asalto();
    /** Unica instancia de Hacker. */
    public static final TRol HACKER = new Hacker();
    /** Unica instancia de Cerrajero. */
    public static final TRol CERRAJERO = new Cerrajero();
    /** Unica instancia de Negociador. */
    public static final TRol NEGOCIADOR = new Negociador();

    /** Las cinco instancias en un orden fijo, guardadas en una lista inmutable. */
    private static final List<TRol> VALORES = List.of(CONDUCTOR, ASALTO, HACKER, CERRAJERO, NEGOCIADOR);

    /** Constructora visible solo dentro del paquete para que unicamente las subclases puedan crear roles. */
    TRol() {}

    /**
     * Devuelve el nombre del rol en mayusculas, igual que el de un enumerado.
     *
     * @return nombre del rol
     */
    public abstract String name();

    /**
     * Devuelve la posicion del rol, que va de CONDUCTOR = 0 a NEGOCIADOR = 4 y fija el orden en que se comparan.
     *
     * @return orden del rol
     */
    public abstract int getOrden();

    /**
     * Devuelve el porcentaje del botin que cobra un especialista de este rol.
     *
     * @return comision (%) del rol
     */
    public abstract double getComision();

    /**
     * Devuelve la parte fija de la fianza que se paga para liberar a un secuaz de este rol.
     *
     * @return fianza base del rol
     */
    public abstract long getFianzaBase();

    /**
     * Devuelve la probabilidad (%) de que un incidente acabe en muerte.
     *
     * @return probabilidad de muerte del rol
     */
    public abstract double getProbMuerte();

    /**
     * Devuelve las cinco instancias en orden.
     *
     * @return array con todos los roles
     */
    public static TRol[] values() {
        return VALORES.toArray(new TRol[0]);
    }

    /**
     * Devuelve el rol que tiene el nombre indicado.
     *
     * @param nombre nombre del rol en mayusculas
     * @return rol con ese nombre
     * @throws IllegalArgumentException si el nombre es nulo o no existe ningun rol con ese nombre
     */
    public static TRol valueOf(String nombre) {
        if (nombre == null) {
            throw new IllegalArgumentException("El nombre del rol no puede ser nulo");
        }
        for (TRol rol : VALORES) {
            if (rol.name().equals(nombre)) return rol;
        }
        throw new IllegalArgumentException("No existe el rol " + nombre);
    }

    /**
     * Devuelve la probabilidad (%) de que un incidente acabe en detencion, que se calcula como 100 menos la probabilidad de muerte.
     *
     * @return probabilidad de detencion del rol
     */
    public double getProbDetencion() {
        return 100 - getProbMuerte();
    }

    /**
     * Indica si el rol es CONDUCTOR, por lo que aqui devuelve false y solo lo redefine la subclase Conductor.
     *
     * @return {@code true} si el rol es CONDUCTOR, {@code false} en caso contrario
     */
    public boolean esConductor() {
        return false;
    }

    /**
     * Decide la consecuencia de un incidente, que es MUERTO si la tirada es menor que la probabilidad de muerte del rol y DETENIDO en caso contrario.
     *
     * @param tirada valor aleatorio entre 0 y 100
     * @return consecuencia del incidente
     */
    public TConsecuencia decidirConsecuencia(double tirada) {
        if (tirada < getProbMuerte()) return TConsecuencia.MUERTO;
        else return TConsecuencia.DETENIDO;
    }

    // Redefinicion de las funciones (propias de Java y del Comparable)
    /**
     * Compara los roles segun su orden, de modo que se pueden usar como clave de un TreeMap.
     *
     * @param otro rol con el que se compara
     * @return valor negativo, cero o positivo si este rol va antes, en la misma posicion o despues que {@code otro}
     */
    @Override
    public final int compareTo(TRol otro) {
        return Integer.compare(getOrden(), otro.getOrden());
    }

    /**
     * Compara las identidades de los objetos, ya que cada rol tiene una unica instancia.
     *
     * @param o objeto con el que se compara
     * @return {@code true} si es la misma instancia, {@code false} en caso contrario
     */
    @Override
    public final boolean equals(Object o) {
        return this == o;
    }

    /**
     * Devuelve el orden del rol como codigo hash, asi que los roles tambien se pueden usar como clave de un HashMap.
     *
     * @return codigo hash del rol
     */
    @Override
    public final int hashCode() {
        return getOrden();
    }

    /**
     * Devuelve el nombre del rol.
     *
     * @return nombre del rol
     */
    @Override
    public String toString() {
        return name();
    }
}