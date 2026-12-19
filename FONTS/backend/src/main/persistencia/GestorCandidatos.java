package main.persistencia;

/**
 * @author Alejandro
 */
public class GestorCandidatos extends GestorSeccion {

    @Override
    public String getNombreSeccion() {
        return CtrlPersistencia.CANDIDATOS;
    }

    @Override
    public String[] getColumnas() {
        return new String[] {"nombre", "enOferta", "fichado"};
    }
}
