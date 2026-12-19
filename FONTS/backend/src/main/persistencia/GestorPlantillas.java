package main.persistencia;

/**
 * @author Alejandro
 */
public class GestorPlantillas extends GestorSeccion {

    @Override
    public String getNombreSeccion() {
        return CtrlPersistencia.PLANTILLAS;
    }

    @Override
    public String[] getColumnas() {
        return new String[] {"mision", "rol", "cantidad"};
    }
}
