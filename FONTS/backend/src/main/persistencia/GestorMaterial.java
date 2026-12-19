package main.persistencia;

/**
 * @author Alejandro
 */
public class GestorMaterial extends GestorSeccion {

    @Override
    public String getNombreSeccion() {
        return CtrlPersistencia.MATERIAL;
    }

    @Override
    public String[] getColumnas() {
        return new String[] {"mision", "objeto", "cantidad"};
    }
}
