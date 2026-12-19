package main.persistencia;

/**
 * @author Alejandro
 */
public class GestorEjecuciones extends GestorSeccion {

    @Override
    public String getNombreSeccion() {
        return CtrlPersistencia.EJECUCIONES;
    }

    @Override
    public String[] getColumnas() {
        return new String[] {"id", "mision", "tipo", "inicio", "fin", "probExito", "resultado", "leida", "materialPerdido"};
    }
}
