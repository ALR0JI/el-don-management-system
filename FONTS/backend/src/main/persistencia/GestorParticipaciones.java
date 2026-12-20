package main.persistencia;

/**
 * Gestor de la seccion PARTICIPACIONES, que guarda las participaciones de los secuaces en las ejecuciones en las columnas ejecucion, secuaz, rol, cobrado y consecuencia.
 *
 * @author Alejandro
 */
public class GestorParticipaciones extends GestorSeccion {

    /** Devuelve el nombre de la seccion, {@link CtrlPersistencia#PARTICIPACIONES}. */
    @Override
    public String getNombreSeccion() {
        return CtrlPersistencia.PARTICIPACIONES;
    }

    /** Devuelve las columnas ejecucion, secuaz, rol, cobrado y consecuencia. */
    @Override
    public String[] getColumnas() {
        return new String[] {"ejecucion", "secuaz", "rol", "cobrado", "consecuencia"};
    }
}
