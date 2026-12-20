package main.persistencia;

/**
 * Gestor de la seccion CANDIDATOS, que guarda el estado de los candidatos del mercado de secuaces en las columnas nombre, enOferta y fichado, ya que el resto de datos no cambia porque el catalogo es fijo.
 *
 * @author Alejandro
 */
public class GestorCandidatos extends GestorSeccion {

    /** Devuelve el nombre de la seccion, {@link CtrlPersistencia#CANDIDATOS}. */
    @Override
    public String getNombreSeccion() {
        return CtrlPersistencia.CANDIDATOS;
    }

    /** Devuelve las columnas nombre, enOferta y fichado. */
    @Override
    public String[] getColumnas() {
        return new String[] {"nombre", "enOferta", "fichado"};
    }
}
