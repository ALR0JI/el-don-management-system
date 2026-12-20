package main.persistencia;

/**
 * Gestor de la seccion MISIONES, que guarda las misiones en las columnas nombreClave, ubicacion, botin, probFracaso, duracion y estado.
 *
 * @author Alejandro
 */
public class GestorMisiones extends GestorSeccion {

    /** Devuelve el nombre de la seccion, {@link CtrlPersistencia#MISIONES}. */
    @Override
    public String getNombreSeccion() {
        return CtrlPersistencia.MISIONES;
    }

    /** Devuelve las columnas nombreClave, ubicacion, botin, probFracaso, duracion y estado. */
    @Override
    public String[] getColumnas() {
        return new String[] {"nombreClave", "ubicacion", "botin", "probFracaso", "duracion", "estado"};
    }
}
