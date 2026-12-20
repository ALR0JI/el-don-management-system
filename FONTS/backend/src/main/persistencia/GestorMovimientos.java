package main.persistencia;

/**
 * Gestor de la seccion MOVIMIENTOS, que guarda los movimientos de la caja del Don en las columnas id, momento, tipo, importe y concepto.
 *
 * @author Alejandro
 */
public class GestorMovimientos extends GestorSeccion {

    /** Devuelve el nombre de la seccion, {@link CtrlPersistencia#MOVIMIENTOS}. */
    @Override
    public String getNombreSeccion() {
        return CtrlPersistencia.MOVIMIENTOS;
    }

    /** Devuelve las columnas id, momento, tipo, importe y concepto. */
    @Override
    public String[] getColumnas() {
        return new String[] {"id", "momento", "tipo", "importe", "concepto"};
    }
}
