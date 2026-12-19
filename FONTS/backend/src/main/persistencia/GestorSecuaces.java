package main.persistencia;

/**
 * @author Alejandro
 */
public class GestorSecuaces extends GestorSeccion {

    @Override
    public String getNombreSeccion() {
        return CtrlPersistencia.SECUACES;
    }

    @Override
    public String[] getColumnas() {
        return new String[] {"id", "nombre", "apodo", "especialidad", "estado", "dineroAcumulado", "fianza", "liberacion"};
    }
}
