package main.uc;

import main.ctrl.CtrlEjecucion;
import main.ctrl.CtrlMision;
import main.ctrl.CtrlSecuaz;
import main.ctrl.FactoriaCtrl;
import main.model.*;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Controlador de los casos de uso de seguimiento y estadisticas (panel de inicio, historial, notificaciones, balance de la cuenta, estadisticas de secuaz, estadisticas globales y analisis de impacto de mision), que devuelve los datos como filas de texto para que la capa de presentacion no conozca las clases del modelo.
 *
 * @author Alejandro
 */
public class SeguimientoUC {
    /** Numero de elementos que se muestran en cada ranking. */
    private static final int TAM_TOP = 3;

    private final CtrlMision ctrlMision;
    private final CtrlSecuaz ctrlSecuaz;
    private final CtrlEjecucion ctrlEjecucion;

    /** Crea el controlador obteniendo los almacenes de misiones, secuaces y ejecuciones de FactoriaCtrl. */
    public SeguimientoUC() {
        FactoriaCtrl factoriaCtrl = FactoriaCtrl.getInstance();
        ctrlMision = factoriaCtrl.getCtrlMision();
        ctrlSecuaz = factoriaCtrl.getCtrlSecuaz();
        ctrlEjecucion = factoriaCtrl.getCtrlEjecucion();
    }

    /**
     * Devuelve el dinero que hay actualmente en la caja del Don.
     *
     * @return dinero de la caja
     */
    public long consultarCaja() {
        return Don.getInstance().getCaja();
    }

    /**
     * Devuelve todos los movimientos de la caja del Don.
     *
     * @return una fila por movimiento con su id, momento, tipo, concepto e importe
     */
    public List<String[]> consultarMovimientos() {
        List<String[]> filas = new ArrayList<>();
        for (MovimientoCaja m : Don.getInstance().getMovimientos()) {
            String[] movimientoString = {String.valueOf(m.getId()),
                                        String.valueOf(m.getMomento()),
                                        m.getTipo().name(),
                                        m.getConcepto(),
                                        String.valueOf(m.getImporte())};
            filas.add(movimientoString);
        }
        return filas;
    }

    /**
     * Devuelve las ejecuciones que siguen en curso junto con el tiempo que les queda para terminar.
     *
     * @return una fila por ejecucion en curso con el formato de {@link #consultarHistorial()}
     */
    public List<String[]> listarEjecucionesEnCurso() {
        int hora = Reloj.getInstance().horaActual();
        List<String[]> filas = new ArrayList<>();
        for (Ejecucion e : ctrlEjecucion.all()) {
            if (e.estaEnCurso()) {
                filas.add(ejecucionToStringVec(e, hora));
            }
        }

        return filas;
    }

    /**
     * Devuelve todas las ejecuciones, tanto las que estan en curso como las resueltas, ordenadas de la mas reciente a la mas antigua.
     *
     * @return una fila por ejecucion con su id, mision, tipo, inicio, fin, tiempo restante, resultado, si esta leida, botin, total cobrado por los participantes, comision del Don, muertos, detenidos, material perdido y probabilidad de exito
     */
    public List<String[]> consultarHistorial() {
        int hora = Reloj.getInstance().horaActual();
        List<Ejecucion> ordenadas = new ArrayList<>(ctrlEjecucion.all());
        ordenadas.sort(Comparator.comparingInt(Ejecucion::getInicio)
                .thenComparingInt(Ejecucion::getId)
                .reversed());

        List<String[]> filas = new ArrayList<>();
        for (Ejecucion e : ordenadas) {
            filas.add(ejecucionToStringVec(e, hora));
        }
        return filas;
    }

    /**
     * Cuenta las ejecuciones terminadas que el Don todavia no ha leido.
     *
     * @return numero de notificaciones sin leer
     */
    public int numeroNoLeidas() {
        int count = 0;
        for (Ejecucion e : ctrlEjecucion.all()) {
            if (!e.estaEnCurso() && !e.isLeida()) count++;
        }

        return  count;
    }

    /**
     * Devuelve el historial tal como estaba antes de abrirlo, para poder indicar cuales no se habian leido, y despues marca como leidas todas las ejecuciones terminadas, mientras que las que siguen en curso no se marcan hasta que terminen.
     *
     * @return historial de ejecuciones con el formato de {@link #consultarHistorial()}
     */
    public List<String[]> abrirNotificaciones() {
        // se le da valor antes de actualizar el estado para evitar que esten todas leidas siempre
        List<String[]> filas = consultarHistorial();

        for (Ejecucion e : ctrlEjecucion.all()) {
            e.marcarComoLeida();
        }

        return filas;
    }

    /**
     * Devuelve el dinero total que ha acumulado un secuaz en los repartos.
     *
     * @param idSecuaz identificador del secuaz
     * @return dinero acumulado del secuaz
     * @throws IllegalArgumentException si no existe ningun secuaz con ese id
     */
    public long estadoDeCuentas(int idSecuaz) {
        Secuaz s;
        if ((s = ctrlSecuaz.get(idSecuaz)) == null) {
            throw new IllegalArgumentException("No existe ningún secuaz con id " + idSecuaz);
        }
        return s.getDineroAcumulado();
    }

    /**
     * Devuelve el complice habitual de un secuaz, es decir, el secuaz con quien mas misiones terminadas ha compartido.
     *
     * @param idSecuaz identificador del secuaz
     * @return fila del complice con su id, nombre, apodo, especialidad, estado y numero de misiones, o {@code null} si no tiene
     * @throws IllegalArgumentException si no existe ningun secuaz con ese id
     */
    public String[] obtenerCompliceHabitual(int idSecuaz) {
        Secuaz s, complice;
        if ((s = ctrlSecuaz.get(idSecuaz)) == null) {
            throw new IllegalArgumentException("No existe ningún secuaz con id " + idSecuaz);
        }

        if ((complice = s.obtenerCompliceHabitual()) == null) {
            return null;
        }
        return secuazToStringVec(complice);
    }

    /**
     * Devuelve la hoja de servicios de un secuaz, que esta formada por sus participaciones en ejecuciones terminadas.
     *
     * @param idSecuaz identificador del secuaz
     * @return una fila por participacion con el id de la ejecucion, la mision, el resultado, el rol desempeñado, lo cobrado y la consecuencia
     * @throws IllegalArgumentException si no existe ningun secuaz con ese id
     */
    public List<String[]> hojaDeServicios(int idSecuaz) {
        List<String[]> filas = new ArrayList<>();
        Secuaz s;
        if ((s = ctrlSecuaz.get(idSecuaz)) == null) {
            throw new IllegalArgumentException("No existe ningún secuaz con id " + idSecuaz);
        }

        for (Participacion p : s.hojaDeServicios()) {
            Ejecucion e = p.getEjecucion();
            filas.add(new String[] {
                    String.valueOf(e.getId()),
                    e.getMision().getNombreClave(),
                    e.getResultado().name(),
                    p.getRolDesempenado().name(),
                    String.valueOf(p.getCobrado()),
                    p.getConsecuencia().name()
            });
        }
        return filas;
    }

    /**
     * Ranking de los 3 secuaces que han participado en mas misiones, en el que tambien se incluyen los muertos y los expulsados.
     *
     * @return hasta 3 filas de secuaz con el formato de {@link #obtenerCompliceHabitual(int)}
     */
    public List<String[]> top3Operativos() {
        List<Secuaz> ordenados = new ArrayList<>(ctrlSecuaz.all());
        ordenados.sort(Comparator.comparingInt(Secuaz::numMisiones).reversed());

        List<String[]> filas = new ArrayList<>();
        int cantidad = Math.min(TAM_TOP, ordenados.size());
        for (int i = 0; i < cantidad; i++) {
            filas.add(secuazToStringVec(ordenados.get(i)));
        }

        return filas;
    }

    /**
     * Ranking de las 3 misiones con mayor botin.
     *
     * @return hasta 3 filas de mision con su nombre en clave, ubicacion, botin, estado, numero de intentos y numero de fracasos
     */
    public List<String[]> top3GolpesHistoricos() {
        List<Mision> ordenadas = new ArrayList<>(ctrlMision.all());
        ordenadas.sort(Comparator.comparingLong(Mision::getBotin).reversed());

        List<String[]> filas = new ArrayList<>();
        int cantidad = Math.min(TAM_TOP, ordenadas.size());
        for (int i = 0; i < cantidad; i++) {
            filas.add(misionToStringVec(ordenadas.get(i)));
        }
        return filas;
    }

    /**
     * Ranking de las 3 misiones con mas fracasos, en el que solo se incluyen las que han fracasado al menos una vez.
     *
     * @return hasta 3 filas de mision con el formato de {@link #top3GolpesHistoricos()}
     */
    public List<String[]> top3PuntosCalientes() {
        List<Mision> conFracasos = new ArrayList<>();
        for (Mision m : ctrlMision.all()) {
            if (m.getNumFracasos() > 0) {
                conFracasos.add(m);
            }
        }
        conFracasos.sort(Comparator.comparingInt(Mision::getNumFracasos).reversed());

        List<String[]> filas = new ArrayList<>();
        int cantidad = Math.min(TAM_TOP, conFracasos.size());
        for (int i = 0; i < cantidad; i++) {
            filas.add(misionToStringVec(conFracasos.get(i)));
        }
        return filas;
    }

    /**
     * Devuelve la cadena completa de prerrequisitos, tanto directos como indirectos, que deben completarse antes de poder iniciar una mision.
     *
     * @param nombreClave nombre en clave de la mision
     * @return una fila por prerrequisito con el formato de {@link #top3GolpesHistoricos()}
     * @throws IllegalArgumentException si no existe ninguna mision con ese nombre en clave
     */
    public List<String[]> cadenaPrerrequisitos(String nombreClave) {
        List<String[]> filas = new ArrayList<>();
        for (Mision m : obtenerMision(nombreClave).obtenerCadenaPrerrequisitos()) {
            filas.add(misionToStringVec(m));
        }
        return filas;
    }

    /**
     * Devuelve las misiones que pasarian a estar DISPONIBLE si la mision indicada se completase con exito.
     *
     * @param nombreClave nombre en clave de la mision
     * @return una fila por mision desbloqueada con el formato de {@link #top3GolpesHistoricos()}
     * @throws IllegalArgumentException si no existe ninguna mision con ese nombre en clave
     */
    public List<String[]> desbloqueosPotenciales(String nombreClave) {
        List<String[]> filas = new ArrayList<>();
        for (Mision m : obtenerMision(nombreClave).obtenerDesbloqueosPotenciales()) {
            filas.add(misionToStringVec(m));
        }
        return filas;
    }

    /** Busca la mision con el nombre en clave indicado y lanza una excepcion si no existe. */
    private Mision obtenerMision(String nombreClave) {
        Mision m = ctrlMision.get(nombreClave);
        if (m == null) {
            throw new IllegalArgumentException("No existe ninguna mision llamada " + nombreClave);
        }
        return m;
    }

    /** Convierte una ejecucion en una fila de texto, calculando su tiempo restante a partir de la hora indicada. */
    private String[] ejecucionToStringVec(Ejecucion e, int hora) {
        return new String[] {
                String.valueOf(e.getId()),
                e.getMision().getNombreClave(),
                e.getTipo().name(),
                String.valueOf(e.getInicio()),
                String.valueOf(e.getFin()),
                String.valueOf(e.getTiempoRestante(hora)),
                e.getResultado().name(),
                String.valueOf(e.isLeida()),
                String.valueOf(e.getMision().getBotin()),
                String.valueOf(e.getTotalCobrado()),
                String.valueOf(e.getComisionDon()),
                String.valueOf(e.contarConsecuencias(TConsecuencia.MUERTO)),
                String.valueOf(e.contarConsecuencias(TConsecuencia.DETENIDO)),
                e.getMaterialPerdido(),
                String.valueOf(e.getProbExito())
        };
    }

    /** Convierte un secuaz en una fila de texto. */
    private String[] secuazToStringVec(Secuaz s) {
        return new String[] {
                String.valueOf(s.getId()),
                s.getNombre(),
                s.getApodo() == null ? "" : s.getApodo(),
                s.getEspecialidad().name(),
                s.getEstado().name(),
                String.valueOf(s.numMisiones())
        };
    }

    /** Convierte una mision en una fila de texto. */
    private String[] misionToStringVec(Mision m) {
        return new String[] {
                m.getNombreClave(),
                m.getUbicacion() == null ? "" : m.getUbicacion(),
                String.valueOf(m.getBotin()),
                m.getEstado().name(),
                String.valueOf(m.getNumIntentos()),
                String.valueOf(m.getNumFracasos())
        };
    }


}