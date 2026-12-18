package main.uc;

import main.model.Mision;
import main.model.TEstado;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

/**
 * Algoritmo de planificación de golpes: orden topológico priorizando el mayor botín entre las misiones listas.
 *
 * @author Adrià
 */
public class Planificador {


    /**
     * Algoritmo de Kahn con una cola de prioridad por botín. Ignora las misiones COMPLETADAS y lanza una excepción si detecta un ciclo.
     *
     * @param misiones lista de misiones que se quieren planificar
     * @return lista de misiones no completadas en orden topológico, priorizando las de mayor botín
     * @throws IllegalArgumentException si la lista de misiones es nula
     * @throws IllegalStateException si existe una dependencia circular entre las misiones
     */
    public List<Mision> planificarGolpes(List<Mision> misiones) {
        if (misiones == null) {
            throw new IllegalArgumentException("La lista de misiones no puede ser nula.");
        }

        Map<Mision, Integer> gradoEntrada = new HashMap<>();

        //Inicializar gradoEntrada para todas las misiones que no estén ya completadas
        for (Mision m : misiones) {
            if (m.getEstado() != TEstado.COMPLETADA) {
                gradoEntrada.put(m, 0);
            }
        }

        //Calcular grados de entrada a partir de los prerrequisitos
        for (Mision m : gradoEntrada.keySet()) {
            for (Mision pre : m.getPrerrequisitos()) {
                if (gradoEntrada.containsKey(pre)) {
                    gradoEntrada.put(m, gradoEntrada.get(m) + 1);
                }
            }
        }

        //PriorityQueue que ordena las misiones sin dependencias de mayor a menor botín
        PriorityQueue<Mision> libres = new PriorityQueue<>(
                (m1, m2) -> m1.getBotin() != m2.getBotin()
                        ? Long.compare(m2.getBotin(), m1.getBotin())
                        : m1.getNombreClave().compareTo(m2.getNombreClave())
        );

        for (Map.Entry<Mision, Integer> entry : gradoEntrada.entrySet()) {
            if (entry.getValue() == 0) {
                libres.add(entry.getKey());
            }
        }

        List<Mision> planOrdenado = new ArrayList<>();

        while (!libres.isEmpty()) {
            Mision actual = libres.poll();
            planOrdenado.add(actual);

            for (Mision dependiente : actual.getDependientes()) {
                if (!gradoEntrada.containsKey(dependiente)) continue;
                int nuevoGrado = gradoEntrada.get(dependiente) - 1;
                gradoEntrada.put(dependiente, nuevoGrado);
                if (nuevoGrado == 0) {
                    libres.add(dependiente);
                }
            }
        }

        if (planOrdenado.size() != gradoEntrada.size()) {
            throw new IllegalStateException(
                    "No se puede generar el plan ordenado porque existe una dependencia circular.");
        }

        return planOrdenado;
    }
}