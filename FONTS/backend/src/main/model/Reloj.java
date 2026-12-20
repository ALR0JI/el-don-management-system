package main.model;

/**
 * Reloj interno del juego (singleton), que lleva la hora actual como un entero que avanza de una en una.
 *
 * @author Alejandro
 */

public class Reloj {
    private static Reloj instance;
    private int hora = 0;

    /** Crea el reloj en la hora 0. */
    private Reloj() {}

    /**
     * Devuelve la instancia unica del reloj y la crea en caso de que todavia no exista.
     *
     * @return instancia unica del reloj
     */
    public static Reloj getInstance() {
        if (instance == null) instance = new Reloj();
        return instance;
    }

    /**
     * Devuelve la hora de juego actual.
     *
     * @return hora de juego actual
     */
    public int horaActual() {
        return hora;
    }

    /** Avanza el reloj una hora. */
    public void avanzar() {
        hora++;
    }

    /** Elimina la instancia para poder empezar de cero (se usa en los tests). */
    public static void reiniciar() {
        instance = null;
    }

    /**
     * Sustituye la instancia por un reloj que empieza en la hora indicada, y se usa al cargar una partida guardada.
     *
     * @param hora hora de juego guardada
     * @throws IllegalArgumentException si la hora es negativa
     */
    public static void restaurar(int hora) {
        if (hora < 0) {
            throw new IllegalArgumentException("La hora no puede ser negativa");
        }
        instance = new Reloj();
        instance.hora = hora;
    }
}