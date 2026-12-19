package main.persistencia;

/**
 * @author Alejandro
 */
public class GestorObjetos extends GestorSeccion {

    @Override
    public String getNombreSeccion() {
        return CtrlPersistencia.OBJETOS;
    }

    @Override
    public String[] getColumnas() {
        return new String[] {"nombre", "stock"};
    }
}
