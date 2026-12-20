package main.persistencia;

/**
 * Gestor de la seccion PRERREQUISITOS, que guarda los prerrequisitos de las misiones en las columnas mision y prerrequisito.
 *
 * @author Alejandro
 */
public class GestorPrerrequisitos extends GestorSeccion {

    /** Devuelve el nombre de la seccion, {@link CtrlPersistencia#PRERREQUISITOS}. */
    @Override
    public String getNombreSeccion() {
        return CtrlPersistencia.PRERREQUISITOS;
    }

    /** Devuelve las columnas mision y prerrequisito. */
    @Override
    public String[] getColumnas() {
        return new String[] {"mision", "prerrequisito"};
    }
}
