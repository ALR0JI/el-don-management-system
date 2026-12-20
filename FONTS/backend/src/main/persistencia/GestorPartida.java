package main.persistencia;

/**
 * Gestor de la seccion PARTIDA, que guarda los datos del Don y del Reloj en las columnas nombreDon, caja y horaActual.
 *
 * @author Alejandro
 */
public class GestorPartida extends GestorSeccion {

    /** Devuelve el nombre de la seccion, {@link CtrlPersistencia#PARTIDA}. */
    @Override
    public String getNombreSeccion() {
        return CtrlPersistencia.PARTIDA;
    }

    /** Devuelve las columnas nombreDon, caja y horaActual. */
    @Override
    public String[] getColumnas() {
        return new String[] {"nombreDon", "caja", "horaActual"};
    }
}
