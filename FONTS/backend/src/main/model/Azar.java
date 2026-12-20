package main.model;

import java.util.Random;


/**
 * Generador aleatorio compartido por todo el sistema (singleton), que permite fijar la semilla para que las simulaciones y el algoritmo genetico sean reproducibles.
 *
 * @author Alejandro
 */
public class Azar {
    private static Random instance;

    /** Constructora privada para que la clase no se pueda instanciar. */
    private Azar() {}

    /**
     * Devuelve el generador aleatorio unico y lo crea en caso de que todavia no exista.
     *
     * @return generador aleatorio unico
     */
    public static Random getInstance() {
        if (instance == null) instance = new Random();
        return instance;
    }

    /**
     * Sustituye el generador por uno nuevo con la semilla indicada.
     *
     * @param semilla semilla del nuevo generador
     */
    public static void setSemilla(long semilla) {
        instance = new Random(semilla);
    }

    /**
     * Esta funcion se usa unicamente para simplificar el codigo de los tests
     */
    public static void reiniciar() {
        instance = null;
    }
}