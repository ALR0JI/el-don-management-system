package main.persistencia;

/**
 * @author Alejandro
 */
public class GestorPartida extends GestorSeccion {

    @Override
    public String getNombreSeccion() {
        return CtrlPersistencia.PARTIDA;
    }

    @Override
    public String[] getColumnas() {
        return new String[] {"nombreDon", "caja", "horaActual"};
    }
}
