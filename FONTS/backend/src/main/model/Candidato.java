package main.model;

import java.util.List;
import java.util.Random;

/**
 * Persona que se puede fichar en el mercado de secuaces. Al ficharla se crea un Secuaz con sus datos.
 *
 * @author Noa
 */
public class Candidato {

    private String nombre;
    private String apodo;
    private long precioFichaje;
    private TRol especialidad;
    private boolean enOferta;
    private boolean fichado;

    /**
     * Crea un candidato del mercado de secuaces, sin estar en oferta ni fichado.
     *
     * @param nombre nombre del candidato (identifica al candidato)
     * @param apodo apodo del candidato (puede ser nulo)
     * @param precioFichaje precio que paga el Don al ficharlo
     * @param especialidad rol en el que es especialista
     * @throws IllegalArgumentException si el nombre o la especialidad son nulos, o el precio de fichaje no es mayor que 0
     */
    public Candidato(String nombre, String apodo, long precioFichaje, TRol especialidad){
        if(nombre == null) throw new IllegalArgumentException("El nombre no puede ser nulo");
        if(especialidad == null) throw new IllegalArgumentException("La especialidad no puede ser nula");
        if(precioFichaje <= 0) throw new IllegalArgumentException("El precio de fichaje debe ser mayor a 0");

        this.nombre = nombre;
        this.apodo = apodo;
        this.precioFichaje = precioFichaje;
        this.especialidad = especialidad;

        enOferta = false;
        fichado = false;
    }

    /** Devuelve el nombre del candidato. */
    public String getNombre() {
        return nombre;
    }

    /** Devuelve el apodo del candidato, o null si no tiene. */
    public String getApodo() {
        return apodo;
    }

    /** Devuelve el precio que paga el Don al ficharlo. */
    public long getPrecioFichaje() {
        return precioFichaje;
    }

    /** Devuelve el rol en el que es especialista. */
    public TRol getEspecialidad() {
        return especialidad;
    }

    /** Indica si está entre las ofertas actuales del mercado. */
    public boolean isEnOferta() {
        return enOferta;
    }

    /** Indica si ya ha sido fichado. */
    public boolean isFichado() {
        return fichado;
    }

    /**
     * Puede ponerse en oferta si todavía no se ha fichado.
     *
     * @return {@code true} si el candidato no se ha fichado, {@code false} en caso contrario
     */
    public boolean esElegible() {
        return !fichado;
    }

    /**
     * Lo pone en oferta. Falla si ya está fichado.
     *
     * @throws IllegalStateException si el candidato ya ha sido fichado
     */
    public void ponerEnOferta() {
        if(!this.esElegible()) throw new IllegalStateException("El candidato no se puede fichar");
        enOferta = true;
    }

    /** Lo saca de la oferta. */
    public void retirarDeOferta() {
        enOferta = false;
    }

    /**
     * Lo marca como fichado y lo retira de la oferta. Falla si no estaba en oferta.
     *
     * @throws IllegalStateException si el candidato no estaba en oferta
     */
    public void marcarFichado() {
        if(!enOferta) throw new IllegalStateException("El candidato no estaba en oferta");
        enOferta = false;
        fichado = true;
    }

    /**
     * Recupera el estado del candidato guardado en la partida. Se usa al cargar la partida.
     *
     * @param enOferta indica si estaba entre las ofertas actuales del mercado
     * @param fichado indica si ya había sido fichado
     * @throws IllegalArgumentException si está fichado y en oferta a la vez
     */
    public void restaurar(boolean enOferta, boolean fichado) {
        if (enOferta && fichado) throw new IllegalArgumentException("Un candidato fichado no puede estar en oferta");
        this.enOferta = enOferta;
        this.fichado = fichado;
    }

}
