package main.ctrl;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import main.model.Secuaz;

/**
 * Almacen en memoria de los secuaces indexados por identificador incremental, que permite consultarlos, comprobar si existen, listarlos, insertarlos y obtener el siguiente identificador libre.
 *
 * @author Alejandro
 */
public class CtrlSecuaz {
    private final Map<Integer, Secuaz> secuaces = new LinkedHashMap<>();

    /**
     * Devuelve el secuaz asociado al identificador indicado, o {@code null} si no existe.
     *
     * @param id identificador que se consulta
     * @return secuaz registrado con ese identificador, o {@code null} si no se encuentra
     */
    public Secuaz get(int id) {
        return secuaces.get(id);
    }

    /**
     * Indica si existe un secuaz registrado con el identificador indicado.
     *
     * @param id identificador que se comprueba
     * @return {@code true} si existe, {@code false} en caso contrario
     */
    public boolean exists(int id) {
        return secuaces.containsKey(id);
    }

    /**
     * Devuelve una lista no modificable con todos los secuaces del almacen.
     *
     * @return copia inmutable de todos los secuaces del almacen
     */
    public List<Secuaz> all() {
        return List.copyOf(secuaces.values());
    }

    /**
     * Inserta un secuaz en el almacen, indexado por su identificador.
     *
     * @param secuaz secuaz que se añade al almacen
     * @throws IllegalArgumentException si el secuaz es nulo o si ya existe otro con el mismo identificador
     */
    public void insertar(Secuaz secuaz) {
        if (secuaz == null) {
            throw new IllegalArgumentException("El secuaz no puede ser null");
        }
        if (secuaces.containsKey(secuaz.getId())) {
            throw new IllegalArgumentException("El secuaz con id " + secuaz.getId() + " ya existe");
        }
        secuaces.put(secuaz.getId(), secuaz);
    }

    /**
     * Devuelve el siguiente identificador libre, que es el numero de secuaces mas uno.
     *
     * @return identificador del siguiente secuaz
     */
    public int siguienteId() {
        return secuaces.size() + 1;
    }
}