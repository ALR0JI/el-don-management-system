package main.uc;

import main.model.Mision;
import main.ctrl.CtrlMision;

import java.util.ArrayList;
import java.util.List;

/**
 * Controlador del caso de uso Consultar orden de misiones secuenciales (planificación de golpes). Recibe el algoritmo y el almacén por la constructora.
 *
 * @author Adrià
 */
public class PlanificacionUC {

    private final Planificador planificador;
    private final CtrlMision ctrlMision;

    /**
     * Crea el controlador de planificación con el algoritmo y el almacén de misiones indicados.
     *
     * @param planificador algoritmo de planificación
     * @param ctrlMision almacén de misiones
     * @throws IllegalArgumentException si alguno de los parámetros es nulo
     */
    public PlanificacionUC(Planificador planificador, CtrlMision ctrlMision) {
        if (planificador == null || ctrlMision == null) {
            throw new IllegalArgumentException("Ninguno de los parametros de entrada pueden ser nulos.");
        }
        this.planificador = planificador;
        this.ctrlMision = ctrlMision;
    }

    /** Convierte una misión en fila {nombreClave, ubicación, botín, probFracaso, duración, estado}. */
    private String[] filaMision(Mision m) {
        String[] resultado = new String[6];
        resultado[0] = m.getNombreClave();
        
        if(m.getUbicacion() != null){
            resultado[1] = m.getUbicacion();
        }else{
            resultado[1] = "";
        }

        resultado[2] = String.valueOf(m.getBotin());

        resultado[3] = String.valueOf(m.getProbFracaso());

        if(String.valueOf(m.getDuracion()) != null){
            resultado[4] = String.valueOf(m.getDuracion());
        }else{
            resultado[4] = "";
        }

        if(m.getEstado() != null){
            resultado[5] = m.getEstado().name();
        }else{
            resultado[5] = "";
        }

        return resultado;
    }

    /**
     * Pide al Planificador el orden de todas las misiones y lo devuelve como filas de texto.
     *
     * @return lista de filas {nombreClave, ubicación, botín, probFracaso, duración, estado} en el orden de ejecución planificado
     * @throws RuntimeException si el planificador detecta un ciclo en las dependencias entre misiones
     */
    public List<String[]> planificarEstrategiaGlobal() {
        List<Mision> todasLasMisiones = ctrlMision.all();
        List<Mision> planOrdenado = planificador.planificarGolpes(todasLasMisiones);

        List<String[]> resultado = new ArrayList<>();
        for (Mision m : planOrdenado) {
            resultado.add(filaMision(m));
        }

        return resultado;
    }
}