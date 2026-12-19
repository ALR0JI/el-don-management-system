package main.persistencia;

/**
 * @author Alejandro
 */
public class GestorParticipaciones extends GestorSeccion {

    @Override
    public String getNombreSeccion() {
        return CtrlPersistencia.PARTICIPACIONES;
    }

    @Override
    public String[] getColumnas() {
        return new String[] {"ejecucion", "secuaz", "rol", "cobrado", "consecuencia"};
    }
}
