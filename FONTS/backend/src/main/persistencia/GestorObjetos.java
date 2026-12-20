package main.persistencia;

/**
 * Gestor de la seccion OBJETOS, que guarda el stock de los objetos del mercado negro en las columnas nombre y stock, ya que el resto de datos no cambia porque el catalogo es fijo.
 *
 * @author Alejandro
 */
public class GestorObjetos extends GestorSeccion {

    /** Devuelve el nombre de la seccion, {@link CtrlPersistencia#OBJETOS}. */
    @Override
    public String getNombreSeccion() {
        return CtrlPersistencia.OBJETOS;
    }

    /** Devuelve las columnas nombre y stock. */
    @Override
    public String[] getColumnas() {
        return new String[] {"nombre", "stock"};
    }
}
