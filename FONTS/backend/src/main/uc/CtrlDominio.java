package main.uc;

import main.ctrl.FactoriaCtrl;

import java.util.List;
import java.util.Map;

/**
 * @author Noa
 */
//No tiene nada de lógica, solo recibe parametros y llama a las funciones
//correspondientes de los UC.
//Sabemos que los UC no deberian lanzar los textos de las excepciones, la implementación
//correcta sería que subieran a la capa de presentación, se hace así para facilitar la implementación.

public class CtrlDominio {
    private static CtrlDominio instance;

    private final DatosUC datosUC;
    private final EjecucionUC ejecucionUC;
    private final MercadoNegroUC mercadoNegroUC;
    private final MisionesUC misionesUC;
    private final PlanificacionUC planificacionUC;
    private final SecuacesUC secuacesUC;
    private final SeguimientoUC seguimientoUC;
    private final TiempoUC tiempoUC;

    private CtrlDominio() {
        datosUC = new DatosUC();
        ejecucionUC = new EjecucionUC();
        mercadoNegroUC = new MercadoNegroUC();
        misionesUC = new MisionesUC();
        planificacionUC = new PlanificacionUC(new Planificador(), FactoriaCtrl.getInstance().getCtrlMision());
        secuacesUC = new SecuacesUC();
        seguimientoUC = new SeguimientoUC();
        tiempoUC = new TiempoUC();
    }

    //Patron Singleton
    public static CtrlDominio getInstance() {
        if (instance == null) instance = new CtrlDominio();
        return instance;
    }


    //DatosUC

    public List<String[]> leerSecuaces(String ruta, List<String> avisos) {
        return datosUC.leerSecuaces(ruta, avisos);
    }

    public void confirmarSecuaces(List<String[]> filas) {
        datosUC.confirmarSecuaces(filas);
    }

    public List<String[]> leerMisiones(String ruta, List<String> avisos) {
        return datosUC.leerMisiones(ruta, avisos);
    }

    public void confirmarMisiones(List<String[]> filas) {
        datosUC.confirmarMisiones(filas);
    }

    public void empezarPartida() {
        datosUC.empezarPartida();
    }

    public boolean hayPartidaGuardada() {
        return datosUC.hayPartidaGuardada();
    }

    public void cargarPartida() {
        datosUC.cargarPartida();
    }

    public void guardarPartida() {
        datosUC.guardarPartida();
    }


    //TiempoUC

    public int horaActual() {
        return tiempoUC.horaActual();
    }

    public List<String[]> avanzarHora() {
        return tiempoUC.avanzarHora();
    }


    //SecuacesUC

    public int añadirSecuaz(String nombre, String apodo, String especialidad) {
        return secuacesUC.añadirSecuaz(nombre, apodo, especialidad);
    }

    public void modificarSecuaz(int idSecuaz, String nombre, String apodo) {
        secuacesUC.modificarSecuaz(idSecuaz, nombre, apodo);
    }

    public String[] consultarSecuaz(int idSecuaz) {
        return secuacesUC.consultarSecuaz(idSecuaz);
    }

    public boolean expulsar(int idSecuaz) {
        return secuacesUC.expulsar(idSecuaz);
    }

    public boolean pagarFianza(int idSecuaz) {
        return secuacesUC.pagarFianza(idSecuaz);
    }

    public List<String[]> listarSecuaces(String especialidad, String... estados) {
        return secuacesUC.listarSecuaces(especialidad, estados);
    }

    public List<String[]> listarEnOfertaEspecialidad(String especialidad) {
        return secuacesUC.listarEnOfertaEspecialidad(especialidad);
    }

    public List<String[]> listarEnOferta() {
        return secuacesUC.listarEnOferta();
    }

    public boolean fichar(String nombreCandidato) {
        return secuacesUC.fichar(nombreCandidato);
    }

    public void renovarOferta() {
        SecuacesUC.renovarOferta();
    }


    //MisionesUC

    public void crearMision(String nombreClave, String ubicacion, long botin, double probFracaso,
                            Integer duracion, Map<String, Integer> plantilla,
                            List<String> prerrequisitos, Map<String, Integer> material) {
        misionesUC.crearMision(nombreClave, ubicacion, botin, probFracaso, duracion, plantilla, prerrequisitos, material);
    }

    public void modificarMision(String nombreClave, String ubicacion, long botin, double probFracaso, Integer duracion) {
        misionesUC.modificarMision(nombreClave, ubicacion, botin, probFracaso, duracion);
    }

    public void eliminarMision(String nombreClave) {
        misionesUC.eliminarMision(nombreClave);
    }

    public void añadirPrerrequisito(String nombreClave, String nombrePrerrequisito) {
        misionesUC.añadirPrerrequisito(nombreClave, nombrePrerrequisito);
    }

    public void eliminarPrerrequisito(String nombreClave, String nombrePrerrequisito) {
        misionesUC.eliminarPrerrequisito(nombreClave, nombrePrerrequisito);
    }

    public void definirRolPlantilla(String nombreClave, String rol, int cantidad) {
        misionesUC.definirRolPlantilla(nombreClave, rol, cantidad);
    }

    public void eliminarRolPlantilla(String nombreClave, String rol) {
        misionesUC.eliminarRolPlantilla(nombreClave, rol);
    }

    public void definirMaterial(String nombreClave, String nombreObjeto, int cantidad) {
        misionesUC.definirMaterial(nombreClave, nombreObjeto, cantidad);
    }

    public void eliminarMaterial(String nombreClave, String nombreObjeto) {
        misionesUC.eliminarMaterial(nombreClave, nombreObjeto);
    }

    public String[] consultarMision(String nombreClave) {
        return misionesUC.consultarMision(nombreClave);
    }

    public List<String[]> consultarDetallesMision(String nombreClave) {
        return misionesUC.consultarDetallesMision(nombreClave);
    }

    public long consultarCosteMaterialFaltante(String nombreClave) {
        return misionesUC.consultarCosteMaterialFaltante(nombreClave);
    }

    public List<String[]> listarMisiones(String estado) {
        return misionesUC.listarMisiones(estado);
    }


    //MercadoNegroUC

    public List<String[]> consultarMercadoNegro(String categoria) {
        return mercadoNegroUC.consultarMercadoNegro(categoria);
    }

    public String[] consultarArticulo(String nombreObjeto) {
        return mercadoNegroUC.consultarArticulo(nombreObjeto);
    }

    public long previsualizarCoste(String nombreObjeto, int cantidad) {
        return mercadoNegroUC.previsualizarCoste(nombreObjeto, cantidad);
    }

    public boolean pagarArticulo(String nombreObjeto, int cantidad) {
        return mercadoNegroUC.pagarArticulo(nombreObjeto, cantidad);
    }


    //PlanificacionUC

    public List<String[]> planificarEstrategiaGlobal() {
        return planificacionUC.planificarEstrategiaGlobal();
    }


    //EjecucionUC

    public double previsualizarProbabilidad(String nombreClave, Map<String, List<Integer>> asignacion) {
        return ejecucionUC.previsualizarProbabilidad(nombreClave, asignacion);
    }

    public boolean comprarMaterialFaltante(String nombreClave) {
        return ejecucionUC.comprarMaterialFaltante(nombreClave);
    }

    public int ejecutarMision(String nombreClave, Map<String, List<Integer>> asignacion) {
        return ejecucionUC.ejecutarMision(nombreClave, asignacion);
    }

    public List<String[]> proponerEjecucionAutomatica() {
        return ejecucionUC.proponerEjecucionAutomatica();
    }

    public List<String> consultarExcluidasPropuesta() {
        return ejecucionUC.consultarExcluidasPropuesta();
    }

    public List<String> confirmarEjecucionAutomatica() {
        return ejecucionUC.confirmarEjecucionAutomatica();
    }


    //SeguimientoUC

    public long consultarCaja() {
        return seguimientoUC.consultarCaja();
    }

    public List<String[]> consultarMovimientos() {
        return seguimientoUC.consultarMovimientos();
    }

    public List<String[]> listarEjecucionesEnCurso() {
        return seguimientoUC.listarEjecucionesEnCurso();
    }

    public List<String[]> consultarHistorial() {
        return seguimientoUC.consultarHistorial();
    }

    public int numeroNoLeidas() {
        return seguimientoUC.numeroNoLeidas();
    }

    public List<String[]> abrirNotificaciones() {
        return seguimientoUC.abrirNotificaciones();
    }

    public long estadoDeCuentas(int idSecuaz) {
        return seguimientoUC.estadoDeCuentas(idSecuaz);
    }

    public String[] obtenerCompliceHabitual(int idSecuaz) {
        return seguimientoUC.obtenerCompliceHabitual(idSecuaz);
    }

    public List<String[]> hojaDeServicios(int idSecuaz) {
        return seguimientoUC.hojaDeServicios(idSecuaz);
    }

    public List<String[]> top3Operativos() {
        return seguimientoUC.top3Operativos();
    }

    public List<String[]> top3GolpesHistoricos() {
        return seguimientoUC.top3GolpesHistoricos();
    }

    public List<String[]> top3PuntosCalientes() {
        return seguimientoUC.top3PuntosCalientes();
    }

    public List<String[]> cadenaPrerrequisitos(String nombreClave) {
        return seguimientoUC.cadenaPrerrequisitos(nombreClave);
    }

    public List<String[]> desbloqueosPotenciales(String nombreClave) {
        return seguimientoUC.desbloqueosPotenciales(nombreClave);
    }
}
