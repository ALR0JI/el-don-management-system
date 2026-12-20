package main.uc;

import main.ctrl.CtrlEjecucion;
import main.ctrl.CtrlSecuaz;
import main.ctrl.FactoriaCtrl;
import main.model.Azar;
import main.model.Ejecucion;
import main.model.Reloj;
import main.model.Secuaz;

import java.util.ArrayList;
import java.util.List;

/**
 * Controlador de los casos de uso del paso del tiempo, que se encarga de avanzar el reloj, simular las ejecuciones que terminan, liberar a los secuaces que han cumplido la condena y renovar el mercado de secuaces.
 *
 * @author Alejandro
 */
public class TiempoUC {
    /** Horas de juego que pasan entre dos renovaciones del mercado de secuaces. */
    private static final int HORAS_RENOVACION_TIENDA = 24;
    private final CtrlEjecucion ctrlEjecucion;
    private final CtrlSecuaz ctrlSecuaz;

    /** Crea el controlador obteniendo los almacenes de ejecuciones y secuaces de FactoriaCtrl. */
    public TiempoUC() {
        FactoriaCtrl factoriaCtrl = FactoriaCtrl.getInstance();
        ctrlEjecucion = factoriaCtrl.getCtrlEjecucion();
        ctrlSecuaz = factoriaCtrl.getCtrlSecuaz();
    }

    /**
     * Devuelve la hora de juego actual.
     *
     * @return hora actual del reloj
     */
    public int horaActual() {
        return Reloj.getInstance().horaActual();
    }

    /**
     * Avanza una hora de juego, simula las ejecuciones en curso que llegan a su hora de fin, libera a los secuaces detenidos que ya han cumplido la condena y, cada 24 horas, renueva el mercado de secuaces.
     *
     * @return una fila por ejecucion terminada con su id, el nombre en clave de la mision y el resultado
     */
    public List<String[]> avanzarHora() {
        // Avanza la hora
        Reloj reloj = Reloj.getInstance();
        reloj.avanzar();

        // Actualiza estado de las ejecuciones
        int hora = reloj.horaActual();
        List<String[]> terminadas = new ArrayList<>();
        for (Ejecucion e : ctrlEjecucion.all()) {
            if (e.estaEnCurso() && e.getFin() <= hora) {
                e.finalizar(hora, Azar.getInstance());
                String[] ejecucionString = {String.valueOf(e.getId()), e.getMision().getNombreClave(), e.getResultado().name()};
                terminadas.add(ejecucionString);
            }
        }

        for (Secuaz s : ctrlSecuaz.all()) {
            s.comprobarLiberacionAutomatica(hora);
        }

        if (hora%HORAS_RENOVACION_TIENDA == 0) {
            SecuacesUC.renovarOferta();
            //ALEJANDRO: Hay que revisar si hacerlo asi
            // PD: Llamando a renovarOferta() he tenido que hacer estatica esta funcion y candidatosEnOferta
        }

        return terminadas;
    }
}