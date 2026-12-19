package presentacion;

import main.uc.CtrlDominio;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.Map;
import java.io.UncheckedIOException;
import javax.swing.Timer;

/**
 * @author Noa
 */

public class CtrlPresentacion {
    private final CtrlDominio ctrlDominio;
    private final VistaPrincipal vistaPrincipal;
    private final VistaTitulo vistaTitulo;
    private final VistaImportar vistaImportar;
    private final VistaPanelInicio vistaPanelInicio;
    private final VistaMisiones vistaMisiones;
    private final VistaPlanificacion vistaPlanificacion;
    private final VistaEstadisticas vistaEstadisticas;
    private final VistaSecuaces vistaSecuaces;
    private final VistaWantedIn vistaWantedIn;
    private final VistaMercadoNegro vistaMercadoNegro;
    private final VistaRondaAutomatica vistaRondaAutomatica;
    private static final String FICHERO_PARTIDA = "EXE/datos/partida.txt";
    //Cada hora de juego dura 10 segundos reales
    private static final int MILISEGUNDOS_POR_HORA = 10000;

    private boolean partidaCargada = false;
    private String pantallaActual = VistaPrincipal.PANTALLA_TITULO;
    private final Timer temporizador;

    public CtrlPresentacion() {
        temporizador = new Timer(MILISEGUNDOS_POR_HORA, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                avanzarHora();
            }
        });
        ctrlDominio = CtrlDominio.getInstance();
        vistaPrincipal = new VistaPrincipal(this);
        vistaTitulo = new VistaTitulo(this);
        vistaImportar = new VistaImportar(this);
        vistaPanelInicio = new VistaPanelInicio(this);
        vistaMisiones = new VistaMisiones(this);
        vistaPlanificacion = new VistaPlanificacion(this);
        vistaEstadisticas = new VistaEstadisticas(this);
        vistaSecuaces = new VistaSecuaces(this);
        vistaWantedIn = new VistaWantedIn(this);
        vistaMercadoNegro = new VistaMercadoNegro(this);
        vistaRondaAutomatica = new VistaRondaAutomatica(this);
    }

    public void inicializarPresentacion() {
        vistaPrincipal.anadirPantalla(VistaPrincipal.PANTALLA_TITULO, vistaTitulo);
        vistaPrincipal.anadirPantalla(VistaPrincipal.PANTALLA_IMPORTAR, vistaImportar);
        vistaPrincipal.anadirPantalla(VistaPrincipal.PANTALLA_INICIO, vistaPanelInicio);
        vistaPrincipal.anadirPantalla(VistaPrincipal.PANTALLA_MISIONES, vistaMisiones);
        vistaPrincipal.anadirPantalla(VistaPrincipal.PANTALLA_PLANIFICACION, vistaPlanificacion);
        vistaPrincipal.anadirPantalla(VistaPrincipal.PANTALLA_ESTADISTICAS, vistaEstadisticas);
        vistaPrincipal.anadirPantalla(VistaPrincipal.PANTALLA_SECUACES, vistaSecuaces);
        vistaPrincipal.anadirPantalla(VistaPrincipal.PANTALLA_WANTEDIN, vistaWantedIn);
        vistaPrincipal.anadirPantalla(VistaPrincipal.PANTALLA_MERCADO, vistaMercadoNegro);
        vistaPrincipal.anadirPantalla(VistaPrincipal.PANTALLA_RONDA, vistaRondaAutomatica);
        if (ctrlDominio.hayPartidaGuardada() && !cargarPartida()) {
            return;
        }
        vistaTitulo.mostrarContinuar(partidaCargada);
        vistaPrincipal.mostrarPantalla(VistaPrincipal.PANTALLA_TITULO);
        vistaPrincipal.hacerVisible();
    }


    //Navegacion

    public void pulsarEmpezar() {
        if (partidaCargada) {
            mostrarPantalla(VistaPrincipal.PANTALLA_INICIO);
        } else {
            vistaPrincipal.mostrarPantalla(VistaPrincipal.PANTALLA_IMPORTAR);
        }
    }

    public void mostrarPantalla(String nombre) {
        //El reloj empieza a correr la primera vez que se entra al panel principal
        if (VistaPrincipal.PANTALLA_INICIO.equals(nombre) && !temporizador.isRunning()) {
            temporizador.start();
        }
        actualizarPantalla(nombre);
        pantallaActual = nombre;
        vistaPrincipal.mostrarPantalla(nombre);
    }

    //Vuelve a pedir los datos al dominio para la pantalla indicada
    private void actualizarPantalla(String nombre) {
        if (VistaPrincipal.PANTALLA_INICIO.equals(nombre)) {
            vistaPanelInicio.actualizar();
        } else if (VistaPrincipal.PANTALLA_MISIONES.equals(nombre)) {
            vistaMisiones.actualizar();
        } else if (VistaPrincipal.PANTALLA_PLANIFICACION.equals(nombre)) {
            vistaPlanificacion.actualizar();
        } else if (VistaPrincipal.PANTALLA_ESTADISTICAS.equals(nombre)) {
            vistaEstadisticas.actualizar();
        } else if (VistaPrincipal.PANTALLA_SECUACES.equals(nombre)) {
            vistaSecuaces.actualizar();
        } else if (VistaPrincipal.PANTALLA_WANTEDIN.equals(nombre)) {
            vistaWantedIn.actualizar();
        } else if (VistaPrincipal.PANTALLA_MERCADO.equals(nombre)) {
            vistaMercadoNegro.actualizar();
        } else if (VistaPrincipal.PANTALLA_RONDA.equals(nombre)) {
            vistaRondaAutomatica.actualizar();
        }
    }

    public void abrirFormularioMision(String nombreClave) {
        VistaFormularioMision dialogo = new VistaFormularioMision(vistaPrincipal.getFrame(), this, nombreClave);
        dialogo.setVisible(true);
    }

    public void abrirEjecutar(String nombreClave) {
        VistaEjecutar dialogo = new VistaEjecutar(vistaPrincipal.getFrame(), this, nombreClave);
        dialogo.setVisible(true);
    }

    public void abrirFormularioSecuaz(Integer idSecuaz) {
        VistaFormularioSecuaz dialogo = new VistaFormularioSecuaz(vistaPrincipal.getFrame(), this, idSecuaz);
        dialogo.setVisible(true);
    }

    public void abrirEstadisticasSecuaz(int idSecuaz) {
        VistaEstadisticasSecuaz dialogo = new VistaEstadisticasSecuaz(vistaPrincipal.getFrame(), this, idSecuaz);
        dialogo.setVisible(true);
    }

    public void abrirAvisos() {
        VistaAvisos dialogo = new VistaAvisos(vistaPrincipal.getFrame(), this);
        dialogo.setVisible(true);
    }

    public void abrirMenu() {
        VistaMenu dialogo = new VistaMenu(vistaPrincipal.getFrame(), this);
        dialogo.setVisible(true);
    }

    public void salir() {
        //Paramos el reloj para que no avance mientras se guarda
        boolean relojEnMarcha = temporizador.isRunning();
        temporizador.stop();
        try {
            ctrlDominio.guardarPartida();
        } catch (UncheckedIOException | IllegalArgumentException e) {
            vistaPrincipal.mostrarError("No se ha podido guardar la partida",
                    e.getMessage() + ".\nLa aplicación no se cerrará para no perder la partida.");
            if (relojEnMarcha) {
                temporizador.start();
            }
            return;
        }
        vistaPrincipal.cerrar();
        System.exit(0);
    }

    private boolean cargarPartida() {
        try {
            ctrlDominio.cargarPartida();
            partidaCargada = true;
            return true;
        } catch (UncheckedIOException | IllegalArgumentException | IllegalStateException e) {
            vistaPrincipal.mostrarError("No se puede leer la partida guardada",
                    e.getMessage() + ".\n\nPara empezar una partida nueva, borra el fichero " + FICHERO_PARTIDA
                            + " y vuelve a abrir el juego.");
            vistaPrincipal.cerrar();
            System.exit(0);
            return false;
        }
    }

    //Datos

    public List<String[]> leerSecuaces(String ruta, List<String> avisos) {
        return ctrlDominio.leerSecuaces(ruta, avisos);
    }

    public void confirmarSecuaces(List<String[]> filas) {
        ctrlDominio.confirmarSecuaces(filas);
    }

    public List<String[]> leerMisiones(String ruta, List<String> avisos) {
        return ctrlDominio.leerMisiones(ruta, avisos);
    }

    public void confirmarMisiones(List<String[]> filas) {
        ctrlDominio.confirmarMisiones(filas);
    }

    public void empezarPartida() {
        ctrlDominio.empezarPartida();
    }


    //Tiempo

    public int horaActual() {
        return ctrlDominio.horaActual();
    }

    /**
     * Avanza una hora de juego. La llama el temporizador cada 10 segundos y también el botón
     * AVANZAR 1 HORA. Refresca la pantalla actual y avisa de los golpes que han terminado.
     */
    public void avanzarHora() {
        List<String[]> terminadas = ctrlDominio.avanzarHora();
        //La ronda automática no se refresca porque vaciaría la propuesta que se está revisando
        if (!VistaPrincipal.PANTALLA_RONDA.equals(pantallaActual)) {
            actualizarPantalla(pantallaActual);
        }
        if (!terminadas.isEmpty()) {
            //Paramos el reloj mientras el aviso está abierto para que no se acumulen avisos
            boolean relojEnMarcha = temporizador.isRunning();
            temporizador.stop();
            vistaPrincipal.mostrarGolpesTerminados(terminadas);
            if (relojEnMarcha) {
                temporizador.start();
            }
        }
    }


    //Secuaces

    public int añadirSecuaz(String nombre, String apodo, String especialidad) {
        return ctrlDominio.añadirSecuaz(nombre, apodo, especialidad);
    }

    public void modificarSecuaz(int idSecuaz, String nombre, String apodo) {
        ctrlDominio.modificarSecuaz(idSecuaz, nombre, apodo);
    }

    public String[] consultarSecuaz(int idSecuaz) {
        return ctrlDominio.consultarSecuaz(idSecuaz);
    }

    public boolean expulsar(int idSecuaz) {
        return ctrlDominio.expulsar(idSecuaz);
    }

    public boolean pagarFianza(int idSecuaz) {
        return ctrlDominio.pagarFianza(idSecuaz);
    }

    public List<String[]> listarSecuaces(String especialidad, String... estados) {
        return ctrlDominio.listarSecuaces(especialidad, estados);
    }

    public List<String[]> listarEnOfertaEspecialidad(String especialidad) {
        return ctrlDominio.listarEnOfertaEspecialidad(especialidad);
    }

    public List<String[]> listarEnOferta() {
        return ctrlDominio.listarEnOferta();
    }

    public boolean fichar(String nombreCandidato) {
        return ctrlDominio.fichar(nombreCandidato);
    }

    public void renovarOferta() {
        ctrlDominio.renovarOferta();
    }


    //Misiones

    public void crearMision(String nombreClave, String ubicacion, long botin, double probFracaso,
                            Integer duracion, Map<String, Integer> plantilla,
                            List<String> prerrequisitos, Map<String, Integer> material) {
        ctrlDominio.crearMision(nombreClave, ubicacion, botin, probFracaso, duracion, plantilla, prerrequisitos, material);
    }

    public void modificarMision(String nombreClave, String ubicacion, long botin, double probFracaso, Integer duracion) {
        ctrlDominio.modificarMision(nombreClave, ubicacion, botin, probFracaso, duracion);
    }

    public void eliminarMision(String nombreClave) {
        ctrlDominio.eliminarMision(nombreClave);
    }

    public void añadirPrerrequisito(String nombreClave, String nombrePrerrequisito) {
        ctrlDominio.añadirPrerrequisito(nombreClave, nombrePrerrequisito);
    }

    public void eliminarPrerrequisito(String nombreClave, String nombrePrerrequisito) {
        ctrlDominio.eliminarPrerrequisito(nombreClave, nombrePrerrequisito);
    }

    public void definirRolPlantilla(String nombreClave, String rol, int cantidad) {
        ctrlDominio.definirRolPlantilla(nombreClave, rol, cantidad);
    }

    public void eliminarRolPlantilla(String nombreClave, String rol) {
        ctrlDominio.eliminarRolPlantilla(nombreClave, rol);
    }

    public void definirMaterial(String nombreClave, String nombreObjeto, int cantidad) {
        ctrlDominio.definirMaterial(nombreClave, nombreObjeto, cantidad);
    }

    public void eliminarMaterial(String nombreClave, String nombreObjeto) {
        ctrlDominio.eliminarMaterial(nombreClave, nombreObjeto);
    }

    public String[] consultarMision(String nombreClave) {
        return ctrlDominio.consultarMision(nombreClave);
    }

    public List<String[]> listarMisiones(String estado) {
        return ctrlDominio.listarMisiones(estado);
    }

    public List<String[]> consultarDetallesMision(String nombreClave) {
        return ctrlDominio.consultarDetallesMision(nombreClave);
    }

    public long consultarCosteMaterialFaltante(String nombreClave) {
        return ctrlDominio.consultarCosteMaterialFaltante(nombreClave);
    }


    //Mercado Negro

    public List<String[]> consultarMercadoNegro(String categoria) {
        return ctrlDominio.consultarMercadoNegro(categoria);
    }

    public String[] consultarArticulo(String nombreObjeto) {
        return ctrlDominio.consultarArticulo(nombreObjeto);
    }

    public long previsualizarCoste(String nombreObjeto, int cantidad) {
        return ctrlDominio.previsualizarCoste(nombreObjeto, cantidad);
    }

    public boolean pagarArticulo(String nombreObjeto, int cantidad) {
        return ctrlDominio.pagarArticulo(nombreObjeto, cantidad);
    }


    //Planificacion

    public List<String[]> planificarEstrategiaGlobal() {
        return ctrlDominio.planificarEstrategiaGlobal();
    }


    //Ejecucion

    public double previsualizarProbabilidad(String nombreClave, Map<String, List<Integer>> asignacion) {
        return ctrlDominio.previsualizarProbabilidad(nombreClave, asignacion);
    }

    public boolean comprarMaterialFaltante(String nombreClave) {
        return ctrlDominio.comprarMaterialFaltante(nombreClave);
    }

    public int ejecutarMision(String nombreClave, Map<String, List<Integer>> asignacion) {
        return ctrlDominio.ejecutarMision(nombreClave, asignacion);
    }

    public List<String[]> proponerEjecucionAutomatica() {
        return ctrlDominio.proponerEjecucionAutomatica();
    }

    public List<String> consultarExcluidasPropuesta() {
        return ctrlDominio.consultarExcluidasPropuesta();
    }

    public List<String> confirmarEjecucionAutomatica() {
        return ctrlDominio.confirmarEjecucionAutomatica();
    }


    //Seguimiento

    public long consultarCaja() {
        return ctrlDominio.consultarCaja();
    }

    public List<String[]> consultarMovimientos() {
        return ctrlDominio.consultarMovimientos();
    }

    public List<String[]> listarEjecucionesEnCurso() {
        return ctrlDominio.listarEjecucionesEnCurso();
    }

    public List<String[]> consultarHistorial() {
        return ctrlDominio.consultarHistorial();
    }

    public int numeroNoLeidas() {
        return ctrlDominio.numeroNoLeidas();
    }

    public List<String[]> abrirNotificaciones() {
        return ctrlDominio.abrirNotificaciones();
    }

    public long estadoDeCuentas(int idSecuaz) {
        return ctrlDominio.estadoDeCuentas(idSecuaz);
    }

    public String[] obtenerCompliceHabitual(int idSecuaz) {
        return ctrlDominio.obtenerCompliceHabitual(idSecuaz);
    }

    public List<String[]> hojaDeServicios(int idSecuaz) {
        return ctrlDominio.hojaDeServicios(idSecuaz);
    }

    public List<String[]> top3Operativos() {
        return ctrlDominio.top3Operativos();
    }

    public List<String[]> top3GolpesHistoricos() {
        return ctrlDominio.top3GolpesHistoricos();
    }

    public List<String[]> top3PuntosCalientes() {
        return ctrlDominio.top3PuntosCalientes();
    }

    public List<String[]> cadenaPrerrequisitos(String nombreClave) {
        return ctrlDominio.cadenaPrerrequisitos(nombreClave);
    }

    public List<String[]> desbloqueosPotenciales(String nombreClave) {
        return ctrlDominio.desbloqueosPotenciales(nombreClave);
    }
}
