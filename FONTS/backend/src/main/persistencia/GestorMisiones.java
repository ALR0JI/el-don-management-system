package main.persistencia;

/**
 * @author Alejandro
 */
public class GestorMisiones extends GestorSeccion {

    @Override
    public String getNombreSeccion() {
        return CtrlPersistencia.MISIONES;
    }

    @Override
    public String[] getColumnas() {
        return new String[] {"nombreClave", "ubicacion", "botin", "probFracaso", "duracion", "estado"};
    }
}
