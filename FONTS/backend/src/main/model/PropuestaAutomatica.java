package main.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Resultado de una ronda automática: las misiones que el selector propone
 * ejecutar, cada una con su equipo, y las que ha dejado fuera con el motivo.
 * Es inmutable: el Don solo puede confirmarla o descartarla.
 *
 * @author Pol
 */
public class PropuestaAutomatica {

    private final List<AsignacionPropuesta> asignaciones;
    private final List<String> excluidas;

    /**
     * Crea una propuesta guardando una copia de las dos listas.
     *
     * @param asignaciones misiones propuestas, cada una con su equipo
     * @param excluidas    misiones que no entran, con el formato "nombre: motivo"
     * @throws IllegalArgumentException si alguna de las listas es nula
     */
    public PropuestaAutomatica(List<AsignacionPropuesta> asignaciones,
                               List<String> excluidas) {
        if (asignaciones == null || excluidas == null) {
            throw new IllegalArgumentException("Las listas no pueden ser nulas");
        }
        this.asignaciones = new ArrayList<>(asignaciones);
        this.excluidas = new ArrayList<>(excluidas);
    }

    /**
     * Devuelve las misiones propuestas en el orden en que se ejecutarán.
     *
     * @return las asignaciones de la propuesta (lista no modificable)
     */
    public List<AsignacionPropuesta> getAsignaciones() {
        return Collections.unmodifiableList(asignaciones);
    }

    /**
     * Devuelve las misiones que no entran en la propuesta.
     *
     * @return una línea "nombre: motivo" por misión excluida (lista no modificable)
     */
    public List<String> getExcluidas() {
        return Collections.unmodifiableList(excluidas);
    }
}