package main.persistencia;

/**
 * @author Alejandro
 */
public class GestorPrerrequisitos extends GestorSeccion {

    @Override
    public String getNombreSeccion() {
        return CtrlPersistencia.PRERREQUISITOS;
    }

    @Override
    public String[] getColumnas() {
        return new String[] {"mision", "prerrequisito"};
    }
}
