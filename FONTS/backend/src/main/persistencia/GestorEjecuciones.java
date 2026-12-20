package main.persistencia;

/**
 * Gestor de la seccion EJECUCIONES, que guarda las ejecuciones en las columnas id, mision, tipo, inicio, fin, probExito, resultado, leida y materialPerdido.
 *
 * @author Alejandro
 */
public class GestorEjecuciones extends GestorSeccion {

    /** Devuelve el nombre de la seccion, {@link CtrlPersistencia#EJECUCIONES}. */
    @Override
    public String getNombreSeccion() {
        return CtrlPersistencia.EJECUCIONES;
    }

    /** Devuelve las columnas id, mision, tipo, inicio, fin, probExito, resultado, leida y materialPerdido. */
    @Override
    public String[] getColumnas() {
        return new String[] {"id", "mision", "tipo", "inicio", "fin", "probExito", "resultado", "leida", "materialPerdido"};
    }
}
