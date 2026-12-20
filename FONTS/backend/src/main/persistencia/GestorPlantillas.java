package main.persistencia;

/**
 * Gestor de la seccion PLANTILLAS, que guarda las plantillas de roles de las misiones en las columnas mision, rol y cantidad.
 *
 * @author Alejandro
 */
public class GestorPlantillas extends GestorSeccion {

    /** Devuelve el nombre de la seccion, {@link CtrlPersistencia#PLANTILLAS}. */
    @Override
    public String getNombreSeccion() {
        return CtrlPersistencia.PLANTILLAS;
    }

    /** Devuelve las columnas mision, rol y cantidad. */
    @Override
    public String[] getColumnas() {
        return new String[] {"mision", "rol", "cantidad"};
    }
}
