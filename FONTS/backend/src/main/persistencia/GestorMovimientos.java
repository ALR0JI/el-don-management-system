package main.persistencia;

/**
 * @author Alejandro
 */
public class GestorMovimientos extends GestorSeccion {

    @Override
    public String getNombreSeccion() {
        return CtrlPersistencia.MOVIMIENTOS;
    }

    @Override
    public String[] getColumnas() {
        return new String[] {"id", "momento", "tipo", "importe", "concepto"};
    }
}
