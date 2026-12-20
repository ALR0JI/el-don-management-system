package main.ctrl;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import main.model.Mision;

/**
 * Almacen en memoria de las misiones indexadas por nombre en clave, que permite consultarlas, comprobar si existen, listarlas, insertarlas y eliminarlas.
 *
 * @author Alejandro
 */
public class CtrlMision {
    private final Map<String, Mision> misiones = new LinkedHashMap<>();

    /**
     * Devuelve la mision asociada al nombre en clave indicado, o {@code null} si no existe.
     *
     * @param nombreClave nombre en clave que se consulta
     * @return mision registrada con ese nombre en clave, o {@code null} si no se encuentra
     */
    public Mision get(String nombreClave) {
        return misiones.get(nombreClave);
    }

    /**
     * Indica si existe una mision registrada con el nombre en clave indicado.
     *
     * @param nombreClave nombre en clave que se comprueba
     * @return {@code true} si existe, {@code false} en caso contrario
     */
    public boolean exists(String nombreClave) {
        return misiones.containsKey(nombreClave);
    }

    /**
     * Devuelve una lista no modificable con todas las misiones del almacen.
     *
     * @return copia inmutable de todas las misiones del almacen
     */
    public List<Mision> all() {
        return List.copyOf(misiones.values());
    }

    /**
     * Inserta una mision en el almacen, indexada por su nombre en clave.
     *
     * @param mision mision que se añade al almacen
     * @throws IllegalArgumentException si la mision es nula o si ya existe otra con el mismo nombre en clave
     */
    public void insertar(Mision mision) {
        if (mision == null) {
            throw new IllegalArgumentException("La misión no puede ser null");
        }
        if (misiones.containsKey(mision.getNombreClave())) {
            throw new IllegalArgumentException("La misión " + mision.getNombreClave() + " ya existe");
        }
        misiones.put(mision.getNombreClave(), mision);
    }

    /**
     * Elimina la mision que tiene el nombre en clave indicado.
     *
     * @param nombreClave nombre en clave de la mision que se elimina
     * @throws IllegalArgumentException si el nombre en clave es nulo o si no existe ninguna mision con ese nombre
     */
    public void eliminar(String nombreClave) {
        if (nombreClave == null) {
            throw new IllegalArgumentException("El nombre clave no puede ser null");
        }
        if (!misiones.containsKey(nombreClave)) {
            throw new IllegalArgumentException("La misión " + nombreClave + " no existe");
        }
        misiones.remove(nombreClave);
    }
}