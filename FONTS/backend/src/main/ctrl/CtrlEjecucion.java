package main.ctrl;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import main.model.Ejecucion;

/**
 * Almacen en memoria de las ejecuciones de misiones indexadas por identificador incremental, que permite consultarlas, comprobar si existen, listarlas, insertarlas y obtener el siguiente identificador libre.
 *
 * @author Alejandro
 */
public class CtrlEjecucion {
    private final Map<Integer, Ejecucion> ejecuciones = new LinkedHashMap<>();

    /**
     * Devuelve la ejecucion asociada al identificador indicado, o {@code null} si no existe.
     *
     * @param id identificador que se consulta
     * @return ejecucion registrada con ese identificador, o {@code null} si no se encuentra
     */
    public Ejecucion get(int id) {
        return ejecuciones.get(id);
    }

    /**
     * Indica si existe una ejecucion registrada con el identificador indicado.
     *
     * @param id identificador que se comprueba
     * @return {@code true} si existe, {@code false} en caso contrario
     */
    public boolean exists(int id) {
        return ejecuciones.containsKey(id);
    }

    /**
     * Devuelve una lista no modificable con todas las ejecuciones del almacen.
     *
     * @return copia inmutable de todas las ejecuciones del almacen
     */
    public List<Ejecucion> all() {
        return List.copyOf(ejecuciones.values());
    }

    /**
     * Inserta una ejecucion en el almacen, indexada por su identificador.
     *
     * @param ejecucion ejecucion que se añade al almacen
     * @throws IllegalArgumentException si la ejecucion es nula o si ya existe otra con el mismo identificador
     */
    public void insertar(Ejecucion ejecucion) {
        if (ejecucion == null) {
            throw new IllegalArgumentException("La ejecución no puede ser null");
        }
        if (ejecuciones.containsKey(ejecucion.getId())) {
            throw new IllegalArgumentException("La ejecución con id " + ejecucion.getId() + " ya existe");
        }

        ejecuciones.put(ejecucion.getId(), ejecucion);
    }

    /**
     * Devuelve el siguiente identificador libre, que es el numero de ejecuciones mas uno.
     *
     * @return identificador de la siguiente ejecucion
     */
    public Integer siguienteId() {
        return ejecuciones.size() + 1;
    }
}