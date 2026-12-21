package presentacion;

import main.uc.CtrlDominio;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.Map;
import java.io.UncheckedIOException;
import javax.swing.JDialog;
import javax.swing.Timer;

/**
 * Controlador de la capa de presentación. Crea las vistas, decide qué pantalla se muestra en cada momento y hace
 * de intermediario entre las vistas y CtrlDominio. Recibe las acciones del usuario, las traslada al dominio y
 * devuelve los resultados a las vistas como tipos simples. Al salir del programa se encarga de guardar la partida
 * antes de cerrar.
 *
 * <p>También lleva el reloj del juego: cada hora de juego dura 10 segundos reales.</p>
 *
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
    //Momento real en que empezó a contar la hora de juego actual, para no perder lo ya contado al pausar
    private long inicioHoraActual;

    /** Crea el controlador, el temporizador del reloj del juego y todas las pantallas. */
    public CtrlPresentacion() {
        temporizador = new Timer(MILISEGUNDOS_POR_HORA, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                //La siguiente hora vuelve a durar entera, también si pasarHora para y arranca el reloj
                ((Timer) event.getSource()).setInitialDelay(MILISEGUNDOS_POR_HORA);
                pasarHora();
                //La siguiente hora empieza a contar cuando se cierra el posible aviso de golpes terminados
                inicioHoraActual = System.currentTimeMillis();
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

    /**
     * Añade las pantallas a la ventana principal, carga la partida guardada si existe y muestra la pantalla de título.
     * Si la partida guardada no se puede leer, informa del error y cierra la aplicación.
     */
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

    /**
     * Responde al botón de la pantalla de título: si hay una partida cargada va al panel principal
     * y, si no, a la pantalla de importación.
     */
    public void pulsarEmpezar() {
        if (partidaCargada) {
            mostrarPantalla(VistaPrincipal.PANTALLA_INICIO);
        } else {
            vistaPrincipal.mostrarPantalla(VistaPrincipal.PANTALLA_IMPORTAR);
        }
    }

    /**
     * Actualiza los datos de una pantalla y la muestra. El reloj del juego empieza a correr la primera vez
     * que se entra al panel principal.
     *
     * @param nombre nombre de la pantalla, una de las constantes de {@link VistaPrincipal}
     */
    public void mostrarPantalla(String nombre) {
        //El reloj empieza a correr la primera vez que se entra al panel principal
        if (VistaPrincipal.PANTALLA_INICIO.equals(nombre) && !temporizador.isRunning()) {
            inicioHoraActual = System.currentTimeMillis();
            temporizador.start();
        }
        actualizarPantalla(nombre);
        pantallaActual = nombre;
        vistaPrincipal.mostrarPantalla(nombre);
    }

    /** Vuelve a pedir los datos al dominio para la pantalla indicada. */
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

    /**
     * Abre el formulario para crear una misión o modificar una existente.
     *
     * @param nombreClave nombre en clave de la misión que se modifica, o {@code null} para crear una nueva
     */
    public void abrirFormularioMision(String nombreClave) {
        VistaFormularioMision dialogo = new VistaFormularioMision(vistaPrincipal.getFrame(), this, nombreClave);
        dialogo.setVisible(true);
    }

    /**
     * Abre el diálogo de ejecución manual de una misión. Para el reloj mientras está abierto, igual que
     * el menú de pausa, para que ningún golpe termine mientras se elige el equipo.
     *
     * @param nombreClave nombre en clave de la misión
     */
    public void abrirEjecutar(String nombreClave) {
        mostrarConRelojParado(new VistaEjecutar(vistaPrincipal.getFrame(), this, nombreClave));
    }

    /**
     * Abre el formulario para añadir un secuaz o modificar uno existente.
     *
     * @param idSecuaz identificador del secuaz que se modifica, o {@code null} para añadir uno nuevo
     */
    public void abrirFormularioSecuaz(Integer idSecuaz) {
        VistaFormularioSecuaz dialogo = new VistaFormularioSecuaz(vistaPrincipal.getFrame(), this, idSecuaz);
        dialogo.setVisible(true);
    }

    /**
     * Abre el diálogo de estadísticas de un secuaz.
     *
     * @param idSecuaz identificador del secuaz
     */
    public void abrirEstadisticasSecuaz(int idSecuaz) {
        VistaEstadisticasSecuaz dialogo = new VistaEstadisticasSecuaz(vistaPrincipal.getFrame(), this, idSecuaz);
        dialogo.setVisible(true);
    }

    /**
     * Abre el diálogo de avisos con el historial de golpes. Para el reloj mientras está abierto, igual que
     * el menú de pausa.
     */
    public void abrirAvisos() {
        mostrarConRelojParado(new VistaAvisos(vistaPrincipal.getFrame(), this));
    }

    /**
     * Abre el menú de pausa. Para el reloj mientras el menú está abierto y, al cerrarlo, lo vuelve a poner
     * en marcha si iba, con el tiempo que le faltaba a la hora de juego cuando se abrió.
     */
    public void abrirMenu() {
        mostrarConRelojParado(new VistaMenu(vistaPrincipal.getFrame(), this));
    }

    /**
     * Muestra un diálogo modal con el reloj parado. Al cerrarlo, vuelve a poner el reloj en marcha si iba,
     * con el tiempo que le faltaba a la hora de juego cuando se abrió.
     *
     * @param dialogo diálogo modal que se muestra
     */
    private void mostrarConRelojParado(JDialog dialogo) {
        //Paramos el reloj para que la partida no avance con el diálogo abierto
        boolean relojEnMarcha = temporizador.isRunning();
        temporizador.stop();
        long contado = System.currentTimeMillis() - inicioHoraActual;
        //El diálogo es modal, así que setVisible no vuelve hasta que se cierra
        dialogo.setVisible(true);
        if (relojEnMarcha) {
            //Solo falta lo que no se había contado antes de abrir el diálogo
            long restante = Math.max(0, MILISEGUNDOS_POR_HORA - contado);
            temporizador.setInitialDelay((int) restante);
            inicioHoraActual = System.currentTimeMillis() - contado;
            temporizador.start();
        }
    }

    /**
     * Guarda la partida y cierra la aplicación. Para el reloj mientras se guarda y, si no se puede guardar,
     * informa del error, vuelve a poner el reloj en marcha y no cierra la aplicación.
     */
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

    /** Carga la partida guardada. Si no se puede leer, informa del error, indica cómo empezar una nueva y cierra la aplicación. */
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

    /**
     * Lee un fichero de secuaces para revisarlos antes de importarlos.
     *
     * @param ruta ruta del fichero de texto
     * @param avisos lista donde se añaden los avisos de las líneas descartadas
     * @return lista de filas de los secuaces leídos
     * @see CtrlDominio#leerSecuaces(String, List)
     */
    public List<String[]> leerSecuaces(String ruta, List<String> avisos) {
        return ctrlDominio.leerSecuaces(ruta, avisos);
    }

    /**
     * Da de alta los secuaces revisados.
     *
     * @param filas filas de secuaces confirmadas
     * @see CtrlDominio#confirmarSecuaces(List)
     */
    public void confirmarSecuaces(List<String[]> filas) {
        ctrlDominio.confirmarSecuaces(filas);
    }

    /**
     * Lee un fichero de misiones para revisarlas antes de importarlas.
     *
     * @param ruta ruta del fichero de texto
     * @param avisos lista donde se añaden los avisos de las líneas descartadas
     * @return lista de filas de las misiones leídas
     * @see CtrlDominio#leerMisiones(String, List)
     */
    public List<String[]> leerMisiones(String ruta, List<String> avisos) {
        return ctrlDominio.leerMisiones(ruta, avisos);
    }

    /**
     * Guarda las misiones revisadas.
     *
     * @param filas filas de misiones confirmadas
     * @see CtrlDominio#confirmarMisiones(List)
     */
    public void confirmarMisiones(List<String[]> filas) {
        ctrlDominio.confirmarMisiones(filas);
    }

    /**
     * Establece el estado inicial de una partida nueva.
     *
     * @see CtrlDominio#empezarPartida()
     */
    public void empezarPartida() {
        ctrlDominio.empezarPartida();
    }


    //Tiempo

    /**
     * Devuelve la hora de juego actual.
     *
     * @return hora de juego actual
     * @see CtrlDominio#horaActual()
     */
    public int horaActual() {
        return ctrlDominio.horaActual();
    }

    /**
     * Avanza una hora de juego a mano, con el botón AVANZAR 1 HORA. La cuenta del reloj vuelve a empezar,
     * así la hora siguiente dura otros 10 segundos enteros.
     */
    public void avanzarHora() {
        temporizador.setInitialDelay(MILISEGUNDOS_POR_HORA);
        if (temporizador.isRunning()) {
            temporizador.restart();
        }
        pasarHora();
        //La hora siguiente empieza a contar cuando se cierra el posible aviso de golpes terminados
        inicioHoraActual = System.currentTimeMillis();
    }

    /**
     * Pasa una hora de juego. La llaman el temporizador cada 10 segundos y el botón AVANZAR 1 HORA.
     * Refresca la pantalla actual y avisa de los golpes que han terminado.
     */
    private void pasarHora() {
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

    /**
     * Da de alta un secuaz.
     *
     * @param nombre nombre del secuaz
     * @param apodo apodo del secuaz (puede ser nulo)
     * @param especialidad nombre del rol en el que es especialista
     * @return identificador asignado al nuevo secuaz
     * @see CtrlDominio#añadirSecuaz(String, String, String)
     */
    public int añadirSecuaz(String nombre, String apodo, String especialidad) {
        return ctrlDominio.añadirSecuaz(nombre, apodo, especialidad);
    }

    /**
     * Modifica el nombre y el apodo de un secuaz.
     *
     * @param idSecuaz identificador del secuaz
     * @param nombre nuevo nombre
     * @param apodo nuevo apodo (puede ser nulo)
     * @see CtrlDominio#modificarSecuaz(int, String, String)
     */
    public void modificarSecuaz(int idSecuaz, String nombre, String apodo) {
        ctrlDominio.modificarSecuaz(idSecuaz, nombre, apodo);
    }

    /**
     * Devuelve la ficha de un secuaz.
     *
     * @param idSecuaz identificador del secuaz
     * @return fila de texto {id, nombre, apodo, especialidad, estado, dineroAcumulado, fianza, tiempoRestantePrision}
     * @see CtrlDominio#consultarSecuaz(int)
     */
    public String[] consultarSecuaz(int idSecuaz) {
        return ctrlDominio.consultarSecuaz(idSecuaz);
    }

    /**
     * Expulsa a un secuaz si está LIBRE.
     *
     * @param idSecuaz identificador del secuaz
     * @return {@code true} si ha sido expulsado, {@code false} en caso contrario
     * @see CtrlDominio#expulsar(int)
     */
    public boolean expulsar(int idSecuaz) {
        return ctrlDominio.expulsar(idSecuaz);
    }

    /**
     * Paga la fianza de un secuaz detenido y lo libera.
     *
     * @param idSecuaz identificador del secuaz
     * @return {@code true} si se paga la fianza, {@code false} si no hay saldo suficiente en caja
     * @see CtrlDominio#pagarFianza(int)
     */
    public boolean pagarFianza(int idSecuaz) {
        return ctrlDominio.pagarFianza(idSecuaz);
    }

    /**
     * Lista los secuaces filtrados por especialidad y por estados.
     *
     * @param especialidad especialidad por la que filtrar, o {@code null} para no filtrar
     * @param estados estados por los que filtrar, o ninguno para no filtrar
     * @return lista de filas {id, nombre, apodo, especialidad, estado}
     * @see CtrlDominio#listarSecuaces(String, String...)
     */
    public List<String[]> listarSecuaces(String especialidad, String... estados) {
        return ctrlDominio.listarSecuaces(especialidad, estados);
    }

    /**
     * Lista los candidatos en oferta de una especialidad concreta.
     *
     * @param especialidad especialidad por la que filtrar
     * @return lista de filas {nombre, apodo, especialidad, precioFichaje}
     * @see CtrlDominio#listarEnOfertaEspecialidad(String)
     */
    public List<String[]> listarEnOfertaEspecialidad(String especialidad) {
        return ctrlDominio.listarEnOfertaEspecialidad(especialidad);
    }

    /**
     * Lista todos los candidatos en oferta del mercado de secuaces.
     *
     * @return lista de filas {nombre, apodo, especialidad, precioFichaje}
     * @see CtrlDominio#listarEnOferta()
     */
    public List<String[]> listarEnOferta() {
        return ctrlDominio.listarEnOferta();
    }

    /**
     * Ficha a un candidato en oferta.
     *
     * @param nombreCandidato nombre del candidato
     * @return {@code true} si se ficha, {@code false} si no hay saldo suficiente en caja
     * @see CtrlDominio#fichar(String)
     */
    public boolean fichar(String nombreCandidato) {
        return ctrlDominio.fichar(nombreCandidato);
    }

    /**
     * Renueva la oferta del mercado de secuaces.
     *
     * @see CtrlDominio#renovarOferta()
     */
    public void renovarOferta() {
        ctrlDominio.renovarOferta();
    }


    //Misiones

    /**
     * Crea una misión con su plantilla, prerrequisitos y material.
     *
     * @param nombreClave nombre en clave de la misión
     * @param ubicacion ubicación del golpe (opcional)
     * @param botin botín que se obtiene si la misión tiene éxito
     * @param probFracaso probabilidad de fracaso k (%)
     * @param duracion horas de juego que tarda una ejecución, o {@code null} para usar la duración por defecto
     * @param plantilla cantidad de secuaces requerida para cada rol
     * @param prerrequisitos nombres en clave de las misiones prerrequisito
     * @param material cantidad requerida de cada objeto del mercado negro
     * @see CtrlDominio#crearMision(String, String, long, double, Integer, Map, List, Map)
     */
    public void crearMision(String nombreClave, String ubicacion, long botin, double probFracaso,
                            Integer duracion, Map<String, Integer> plantilla,
                            List<String> prerrequisitos, Map<String, Integer> material) {
        ctrlDominio.crearMision(nombreClave, ubicacion, botin, probFracaso, duracion, plantilla, prerrequisitos, material);
    }

    /**
     * Modifica los datos básicos de una misión.
     *
     * @param nombreClave nombre en clave de la misión
     * @param ubicacion nueva ubicación (opcional)
     * @param botin nuevo botín
     * @param probFracaso nueva probabilidad de fracaso k (%)
     * @param duracion nueva duración en horas de juego, o {@code null} para usar la duración por defecto
     * @see CtrlDominio#modificarMision(String, String, long, double, Integer)
     */
    public void modificarMision(String nombreClave, String ubicacion, long botin, double probFracaso, Integer duracion) {
        ctrlDominio.modificarMision(nombreClave, ubicacion, botin, probFracaso, duracion);
    }

    /**
     * Elimina una misión.
     *
     * @param nombreClave nombre en clave de la misión
     * @see CtrlDominio#eliminarMision(String)
     */
    public void eliminarMision(String nombreClave) {
        ctrlDominio.eliminarMision(nombreClave);
    }

    /**
     * Añade un prerrequisito a una misión.
     *
     * @param nombreClave nombre en clave de la misión
     * @param nombrePrerrequisito nombre en clave de la misión que se añade como prerrequisito
     * @see CtrlDominio#añadirPrerrequisito(String, String)
     */
    public void añadirPrerrequisito(String nombreClave, String nombrePrerrequisito) {
        ctrlDominio.añadirPrerrequisito(nombreClave, nombrePrerrequisito);
    }

    /**
     * Quita un prerrequisito de una misión.
     *
     * @param nombreClave nombre en clave de la misión
     * @param nombrePrerrequisito nombre en clave del prerrequisito que se elimina
     * @see CtrlDominio#eliminarPrerrequisito(String, String)
     */
    public void eliminarPrerrequisito(String nombreClave, String nombrePrerrequisito) {
        ctrlDominio.eliminarPrerrequisito(nombreClave, nombrePrerrequisito);
    }

    /**
     * Cambia la cantidad de un rol de la plantilla o lo añade.
     *
     * @param nombreClave nombre en clave de la misión
     * @param rol nombre del rol
     * @param cantidad número de secuaces requeridos para ese rol
     * @see CtrlDominio#definirRolPlantilla(String, String, int)
     */
    public void definirRolPlantilla(String nombreClave, String rol, int cantidad) {
        ctrlDominio.definirRolPlantilla(nombreClave, rol, cantidad);
    }

    /**
     * Quita un rol de la plantilla de una misión.
     *
     * @param nombreClave nombre en clave de la misión
     * @param rol nombre del rol que se elimina
     * @see CtrlDominio#eliminarRolPlantilla(String, String)
     */
    public void eliminarRolPlantilla(String nombreClave, String rol) {
        ctrlDominio.eliminarRolPlantilla(nombreClave, rol);
    }

    /**
     * Cambia la cantidad de un requisito de material o lo añade.
     *
     * @param nombreClave nombre en clave de la misión
     * @param nombreObjeto nombre del objeto requerido
     * @param cantidad unidades necesarias del objeto
     * @see CtrlDominio#definirMaterial(String, String, int)
     */
    public void definirMaterial(String nombreClave, String nombreObjeto, int cantidad) {
        ctrlDominio.definirMaterial(nombreClave, nombreObjeto, cantidad);
    }

    /**
     * Quita un requisito de material de una misión.
     *
     * @param nombreClave nombre en clave de la misión
     * @param nombreObjeto nombre del objeto cuyo requisito se elimina
     * @see CtrlDominio#eliminarMaterial(String, String)
     */
    public void eliminarMaterial(String nombreClave, String nombreObjeto) {
        ctrlDominio.eliminarMaterial(nombreClave, nombreObjeto);
    }

    /**
     * Devuelve los datos básicos de una misión.
     *
     * @param nombreClave nombre en clave de la misión
     * @return fila de texto {nombreClave, ubicación, botín, probFracaso, duración, estado}
     * @see CtrlDominio#consultarMision(String)
     */
    public String[] consultarMision(String nombreClave) {
        return ctrlDominio.consultarMision(nombreClave);
    }

    /**
     * Lista las misiones (filtradas por estado si se indica) ordenadas por botín descendente.
     *
     * @param estado estado por el que filtrar, o {@code null} o vacío para listar todas
     * @return lista de filas {nombreClave, ubicación, botín, probFracaso, duración, estado}
     * @see CtrlDominio#listarMisiones(String)
     */
    public List<String[]> listarMisiones(String estado) {
        return ctrlDominio.listarMisiones(estado);
    }

    /**
     * Devuelve los detalles de una misión: plantilla, material, prerrequisitos y dependientes.
     *
     * @param nombreClave nombre en clave de la misión
     * @return lista con los cuatro vectores de detalle de la misión
     * @see CtrlDominio#consultarDetallesMision(String)
     */
    public List<String[]> consultarDetallesMision(String nombreClave) {
        return ctrlDominio.consultarDetallesMision(nombreClave);
    }

    /**
     * Devuelve el coste total del material que falta para ejecutar una misión.
     *
     * @param nombreClave nombre en clave de la misión
     * @return coste total del material faltante según el stock actual
     * @see CtrlDominio#consultarCosteMaterialFaltante(String)
     */
    public long consultarCosteMaterialFaltante(String nombreClave) {
        return ctrlDominio.consultarCosteMaterialFaltante(nombreClave);
    }


    //Mercado Negro

    /**
     * Lista los objetos del mercado negro (filtrados por categoría si se indica).
     *
     * @param categoria categoría por la que filtrar, o {@code null} o vacío para listar todos
     * @return lista de filas {nombre, descripción, precio, uso, categoría, stock}
     * @see CtrlDominio#consultarMercadoNegro(String)
     */
    public List<String[]> consultarMercadoNegro(String categoria) {
        return ctrlDominio.consultarMercadoNegro(categoria);
    }

    /**
     * Devuelve los datos de un artículo del mercado negro.
     *
     * @param nombreObjeto nombre del artículo
     * @return fila de texto {nombre, descripción, precio, uso, categoría, stock}
     * @see CtrlDominio#consultarArticulo(String)
     */
    public String[] consultarArticulo(String nombreObjeto) {
        return ctrlDominio.consultarArticulo(nombreObjeto);
    }

    /**
     * Calcula el coste total de comprar una cantidad de unidades de un artículo sin realizar la compra.
     *
     * @param nombreObjeto nombre del artículo
     * @param cantidad número de unidades
     * @return coste total de las unidades indicadas
     * @see CtrlDominio#previsualizarCoste(String, int)
     */
    public long previsualizarCoste(String nombreObjeto, int cantidad) {
        return ctrlDominio.previsualizarCoste(nombreObjeto, cantidad);
    }

    /**
     * Compra unidades de un artículo con la caja del Don.
     *
     * @param nombreObjeto nombre del artículo
     * @param cantidad número de unidades que se compran
     * @return {@code true} si se realiza la compra, {@code false} si no hay saldo suficiente en caja
     * @see CtrlDominio#pagarArticulo(String, int)
     */
    public boolean pagarArticulo(String nombreObjeto, int cantidad) {
        return ctrlDominio.pagarArticulo(nombreObjeto, cantidad);
    }


    //Planificacion

    /**
     * Devuelve las misiones no completadas en el orden en que conviene ejecutarlas.
     *
     * @return lista de filas {nombreClave, ubicación, botín, probFracaso, duración, estado} en el orden planificado
     * @see CtrlDominio#planificarEstrategiaGlobal()
     */
    public List<String[]> planificarEstrategiaGlobal() {
        return ctrlDominio.planificarEstrategiaGlobal();
    }


    //Ejecucion

    /**
     * Calcula la probabilidad de éxito de una misión con el equipo indicado, sin iniciarla.
     *
     * @param nombreClave nombre en clave de la misión
     * @param asignacion nombre del rol de cada puesto con los ids de los secuaces elegidos
     * @return probabilidad de éxito (%) con ese equipo
     * @see CtrlDominio#previsualizarProbabilidad(String, Map)
     */
    public double previsualizarProbabilidad(String nombreClave, Map<String, List<Integer>> asignacion) {
        return ctrlDominio.previsualizarProbabilidad(nombreClave, asignacion);
    }

    /**
     * Compra todo el material que falta para una misión.
     *
     * @param nombreClave nombre en clave de la misión
     * @return {@code true} si no faltaba material o se ha comprado, {@code false} si no hay saldo suficiente en caja
     * @see CtrlDominio#comprarMaterialFaltante(String)
     */
    public boolean comprarMaterialFaltante(String nombreClave) {
        return ctrlDominio.comprarMaterialFaltante(nombreClave);
    }

    /**
     * Inicia la ejecución manual de una misión con el equipo indicado.
     *
     * @param nombreClave nombre en clave de la misión
     * @param asignacion nombre del rol de cada puesto con los ids de los secuaces elegidos
     * @return identificador de la ejecución creada
     * @see CtrlDominio#ejecutarMision(String, Map)
     */
    public int ejecutarMision(String nombreClave, Map<String, List<Integer>> asignacion) {
        return ctrlDominio.ejecutarMision(nombreClave, asignacion);
    }

    /**
     * Genera la propuesta de la ronda automática, sin ejecutar nada.
     *
     * @return lista de filas {misión, probExito, beneficioEsperado, equipo} de las misiones propuestas
     * @see CtrlDominio#proponerEjecucionAutomatica()
     */
    public List<String[]> proponerEjecucionAutomatica() {
        return ctrlDominio.proponerEjecucionAutomatica();
    }

    /**
     * Devuelve las misiones que han quedado fuera de la última propuesta automática, con el motivo.
     *
     * @return lista de misiones excluidas con su motivo
     * @see CtrlDominio#consultarExcluidasPropuesta()
     */
    public List<String> consultarExcluidasPropuesta() {
        return ctrlDominio.consultarExcluidasPropuesta();
    }

    /**
     * Ejecuta la última propuesta automática.
     *
     * @return avisos de las misiones que se han omitido, con el motivo
     * @see CtrlDominio#confirmarEjecucionAutomatica()
     */
    public List<String> confirmarEjecucionAutomatica() {
        return ctrlDominio.confirmarEjecucionAutomatica();
    }


    //Seguimiento

    /**
     * Devuelve el dinero disponible en la caja del Don.
     *
     * @return dinero de la caja del Don
     * @see CtrlDominio#consultarCaja()
     */
    public long consultarCaja() {
        return ctrlDominio.consultarCaja();
    }

    /**
     * Devuelve todos los movimientos de la caja del Don.
     *
     * @return lista de filas {id, momento, tipo, concepto, importe}
     * @see CtrlDominio#consultarMovimientos()
     */
    public List<String[]> consultarMovimientos() {
        return ctrlDominio.consultarMovimientos();
    }

    /**
     * Devuelve las ejecuciones que están en curso.
     *
     * @return lista de filas de las ejecuciones en curso
     * @see CtrlDominio#listarEjecucionesEnCurso()
     */
    public List<String[]> listarEjecucionesEnCurso() {
        return ctrlDominio.listarEjecucionesEnCurso();
    }

    /**
     * Devuelve todas las ejecuciones, de la más reciente a la más antigua.
     *
     * @return lista de filas de las ejecuciones
     * @see CtrlDominio#consultarHistorial()
     */
    public List<String[]> consultarHistorial() {
        return ctrlDominio.consultarHistorial();
    }

    /**
     * Devuelve el número de ejecuciones terminadas que todavía no se han leído.
     *
     * @return número de notificaciones sin leer
     * @see CtrlDominio#numeroNoLeidas()
     */
    public int numeroNoLeidas() {
        return ctrlDominio.numeroNoLeidas();
    }

    /**
     * Devuelve el historial de ejecuciones y marca como leídas todas las terminadas.
     *
     * @return lista de filas de las ejecuciones, con su estado de lectura anterior
     * @see CtrlDominio#abrirNotificaciones()
     */
    public List<String[]> abrirNotificaciones() {
        return ctrlDominio.abrirNotificaciones();
    }

    /**
     * Devuelve el dinero total que ha acumulado un secuaz en los repartos.
     *
     * @param idSecuaz identificador del secuaz
     * @return dinero acumulado del secuaz
     * @see CtrlDominio#estadoDeCuentas(int)
     */
    public long estadoDeCuentas(int idSecuaz) {
        return ctrlDominio.estadoDeCuentas(idSecuaz);
    }

    /**
     * Devuelve el cómplice habitual de un secuaz.
     *
     * @param idSecuaz identificador del secuaz
     * @return fila de texto del cómplice habitual, o {@code null} si no tiene
     * @see CtrlDominio#obtenerCompliceHabitual(int)
     */
    public String[] obtenerCompliceHabitual(int idSecuaz) {
        return ctrlDominio.obtenerCompliceHabitual(idSecuaz);
    }

    /**
     * Devuelve las participaciones de un secuaz en ejecuciones terminadas.
     *
     * @param idSecuaz identificador del secuaz
     * @return lista de filas {idEjecucion, misión, resultado, rolDesempeñado, cobrado, consecuencia}
     * @see CtrlDominio#hojaDeServicios(int)
     */
    public List<String[]> hojaDeServicios(int idSecuaz) {
        return ctrlDominio.hojaDeServicios(idSecuaz);
    }

    /**
     * Devuelve los tres secuaces que han participado en más misiones.
     *
     * @return lista de filas de los secuaces, como máximo tres
     * @see CtrlDominio#top3Operativos()
     */
    public List<String[]> top3Operativos() {
        return ctrlDominio.top3Operativos();
    }

    /**
     * Devuelve las tres misiones con mayor botín.
     *
     * @return lista de filas de las misiones, como máximo tres
     * @see CtrlDominio#top3GolpesHistoricos()
     */
    public List<String[]> top3GolpesHistoricos() {
        return ctrlDominio.top3GolpesHistoricos();
    }

    /**
     * Devuelve las tres misiones con más fracasos.
     *
     * @return lista de filas de las misiones, como máximo tres
     * @see CtrlDominio#top3PuntosCalientes()
     */
    public List<String[]> top3PuntosCalientes() {
        return ctrlDominio.top3PuntosCalientes();
    }

    /**
     * Devuelve todos los prerrequisitos, directos e indirectos, de una misión.
     *
     * @param nombreClave nombre en clave de la misión
     * @return lista de filas de las misiones prerrequisito
     * @see CtrlDominio#cadenaPrerrequisitos(String)
     */
    public List<String[]> cadenaPrerrequisitos(String nombreClave) {
        return ctrlDominio.cadenaPrerrequisitos(nombreClave);
    }

    /**
     * Devuelve las misiones que pasarían a DISPONIBLE si una misión se completase.
     *
     * @param nombreClave nombre en clave de la misión
     * @return lista de filas de las misiones que se desbloquearían
     * @see CtrlDominio#desbloqueosPotenciales(String)
     */
    public List<String[]> desbloqueosPotenciales(String nombreClave) {
        return ctrlDominio.desbloqueosPotenciales(nombreClave);
    }
}
