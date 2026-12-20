package main.persistencia;

/**
 * Gestor de la seccion SECUACES, que guarda los secuaces en las columnas id, nombre, apodo, especialidad, estado, dineroAcumulado, fianza y liberacion.
 *
 * @author Alejandro
 */
public class GestorSecuaces extends GestorSeccion {

    /** Devuelve el nombre de la seccion, {@link CtrlPersistencia#SECUACES}. */
    @Override
    public String getNombreSeccion() {
        return CtrlPersistencia.SECUACES;
    }

    /** Devuelve las columnas id, nombre, apodo, especialidad, estado, dineroAcumulado, fianza y liberacion. */
    @Override
    public String[] getColumnas() {
        return new String[] {"id", "nombre", "apodo", "especialidad", "estado", "dineroAcumulado", "fianza", "liberacion"};
    }
}
