package main.persistencia;

/**
 * Gestor de la seccion MATERIAL, que guarda los requisitos de material de las misiones en las columnas mision, objeto y cantidad.
 *
 * @author Alejandro
 */
public class GestorMaterial extends GestorSeccion {

    /** Devuelve el nombre de la seccion, {@link CtrlPersistencia#MATERIAL}. */
    @Override
    public String getNombreSeccion() {
        return CtrlPersistencia.MATERIAL;
    }

    /** Devuelve las columnas mision, objeto y cantidad. */
    @Override
    public String[] getColumnas() {
        return new String[] {"mision", "objeto", "cantidad"};
    }
}
