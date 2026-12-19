package main.model;

/**
 * @author Alejandro
 */

public class Reloj {
    private static Reloj instance;
    private int hora = 0;

    private Reloj() {}

    public static Reloj getInstance() {
        if (instance == null) instance = new Reloj();
        return instance;
    }

    public int horaActual() {
        return hora;
    }

    public void avanzar() {
        hora++;
    }

    public static void reiniciar() {
        instance = null;
    }

    public static void restaurar(int hora) {
        if (hora < 0) {
            throw new IllegalArgumentException("La hora no puede ser negativa");
        }
        instance = new Reloj();
        instance.hora = hora;
    }
}