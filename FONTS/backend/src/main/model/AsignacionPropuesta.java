package main.model;

import java.util.*;

/**
 * Una misión de la propuesta automática junto con el equipo que el selector
 * le ha asignado a cada rol, su probabilidad de éxito y su beneficio esperado.
 * Es inmutable: guarda una copia propia del reparto de secuaces.
 *
 * @author Pol
 */

public class AsignacionPropuesta {

    private final Mision mision;
    private final Map<TRol, List<Secuaz>> asignacion;
    private final double probExito;
    private final double beneficioEsperado;

    /**
     * Crea la asignación copiando el reparto de secuaces.
     *
     * @param mision            misión propuesta
     * @param asignacion        secuaces asignados a cada rol de la plantilla
     * @param probExito         probabilidad de éxito con este equipo (0-100)
     * @param beneficioEsperado botín por probabilidad de éxito menos el coste del material que falta
     * @throws IllegalArgumentException si la misión o la asignación son nulas
     */
    public AsignacionPropuesta(Mision mision, Map<TRol, List<Secuaz>> asignacion,
                               double probExito, double beneficioEsperado) {
        if (mision == null || asignacion == null) {
            throw new IllegalArgumentException("Mision y asignacion no pueden ser nulas");
        }
        this.mision = mision;
        // copia propia: si quien la creó la modifica después, la propuesta no cambia
        this.asignacion = new TreeMap<>();
        for (Map.Entry<TRol, List<Secuaz>> e : asignacion.entrySet()) {
            this.asignacion.put(e.getKey(), Collections.unmodifiableList(new ArrayList<>(e.getValue())));
        }
        this.probExito = probExito;
        this.beneficioEsperado = beneficioEsperado;
    }

    /**
     * Devuelve la misión propuesta.
     *
     * @return la misión propuesta
     */
    public Mision getMision() { return mision; }
    /**
     * Devuelve la probabilidad de éxito con el equipo asignado.
     *
     * @return la probabilidad de éxito con el equipo asignado (0-100)
     */
    public double getProbExito() { return probExito; }
    /**
     * Devuelve el beneficio esperado de la misión.
     *
     * @return el beneficio esperado de la misión
     */
    public double getBeneficioEsperado() { return beneficioEsperado; }

    /**
     * Devuelve el reparto de secuaces por rol.
     *
     * @return el reparto de secuaces por rol (mapa no modificable)
     */
    public Map<TRol, List<Secuaz>> getAsignacion() {
        return Collections.unmodifiableMap(asignacion);
    }
}