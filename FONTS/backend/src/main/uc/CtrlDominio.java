package main.uc;

import main.ctrl.FactoriaCtrl;

import java.util.List;
import java.util.Map;

/**
 * Fachada de la capa de dominio y único punto de entrada desde CtrlPresentacion. Guarda una instancia de cada
 * controlador de caso de uso, que crea al instanciarse por primera vez, y cada uno de sus métodos pasa la llamada
 * al controlador que le corresponde sin añadir lógica, recibiendo y devolviendo solo tipos simples para que la
 * capa de presentación no conozca ninguna clase del modelo.
 *
 * <p>Las excepciones que lanzan los casos de uso no se capturan aquí: llegan tal cual a la capa de presentación,
 * que muestra su mensaje. Sabemos que lo correcto sería que el dominio no generase los textos que ve el usuario,
 * pero se hace así para simplificar la implementación.</p>
 *
 * @author Noa
 */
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

    /** Crea la fachada y una instancia de cada controlador de caso de uso. */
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

    /**
     * Devuelve la instancia única y la crea si no existe.
     *
     * @return instancia única de CtrlDominio
     */
    public static CtrlDominio getInstance() {
        if (instance == null) instance = new CtrlDominio();
        return instance;
    }


    //DatosUC

    /**
     * Lee un fichero de secuaces y devuelve los datos válidos para revisarlos antes de importarlos.
     *
     * @param ruta ruta del fichero de texto
     * @param avisos lista donde se añaden los avisos de las líneas descartadas
     * @return lista de filas {nombre, especialidad, apodo} de los secuaces leídos
     * @see DatosUC#leerSecuaces(String, List)
     */
    public List<String[]> leerSecuaces(String ruta, List<String> avisos) {
        return datosUC.leerSecuaces(ruta, avisos);
    }

    /**
     * Da de alta los secuaces revisados por el Don.
     *
     * @param filas filas de secuaces confirmadas
     * @see DatosUC#confirmarSecuaces(List)
     */
    public void confirmarSecuaces(List<String[]> filas) {
        datosUC.confirmarSecuaces(filas);
    }

    /**
     * Lee un fichero de misiones y devuelve los datos válidos para revisarlos antes de importarlos.
     *
     * @param ruta ruta del fichero de texto
     * @param avisos lista donde se añaden los avisos de las líneas descartadas
     * @return lista de filas de las misiones leídas
     * @see DatosUC#leerMisiones(String, List)
     */
    public List<String[]> leerMisiones(String ruta, List<String> avisos) {
        return datosUC.leerMisiones(ruta, avisos);
    }

    /**
     * Guarda las misiones revisadas por el Don y enlaza sus dependencias.
     *
     * @param filas filas de misiones confirmadas
     * @see DatosUC#confirmarMisiones(List)
     */
    public void confirmarMisiones(List<String[]> filas) {
        datosUC.confirmarMisiones(filas);
    }

    /**
     * Establece el estado inicial de una partida nueva.
     *
     * @see DatosUC#empezarPartida()
     */
    public void empezarPartida() {
        datosUC.empezarPartida();
    }

    /**
     * Indica si hay una partida guardada.
     *
     * @return {@code true} si hay una partida guardada, {@code false} en caso contrario
     * @see DatosUC#hayPartidaGuardada()
     */
    public boolean hayPartidaGuardada() {
        return datosUC.hayPartidaGuardada();
    }

    /**
     * Carga la partida guardada y restaura todo su estado.
     *
     * @see DatosUC#cargarPartida()
     */
    public void cargarPartida() {
        datosUC.cargarPartida();
    }

    /**
     * Guarda la partida completa en su fichero si la partida ya ha empezado.
     *
     * @see DatosUC#guardarPartida()
     */
    public void guardarPartida() {
        datosUC.guardarPartida();
    }


    //TiempoUC

    /**
     * Devuelve la hora de juego actual.
     *
     * @return hora de juego actual
     * @see TiempoUC#horaActual()
     */
    public int horaActual() {
        return tiempoUC.horaActual();
    }

    /**
     * Avanza una hora de juego: finaliza las ejecuciones que acaban, libera a los secuaces que han cumplido
     * la condena y renueva el mercado de secuaces cada 24 horas.
     *
     * @return lista de filas {id, misión, resultado} de las ejecuciones que han terminado en esta hora
     * @see TiempoUC#avanzarHora()
     */
    public List<String[]> avanzarHora() {
        return tiempoUC.avanzarHora();
    }


    //SecuacesUC

    /**
     * Da de alta un secuaz con un identificador nuevo en estado LIBRE.
     *
     * @param nombre nombre del secuaz
     * @param apodo apodo del secuaz (puede ser nulo)
     * @param especialidad nombre del rol en el que es especialista
     * @return identificador asignado al nuevo secuaz
     * @see SecuacesUC#añadirSecuaz(String, String, String)
     */
    public int añadirSecuaz(String nombre, String apodo, String especialidad) {
        return secuacesUC.añadirSecuaz(nombre, apodo, especialidad);
    }

    /**
     * Modifica el nombre y el apodo de un secuaz.
     *
     * @param idSecuaz identificador del secuaz
     * @param nombre nuevo nombre del secuaz
     * @param apodo nuevo apodo del secuaz (puede ser nulo)
     * @see SecuacesUC#modificarSecuaz(int, String, String)
     */
    public void modificarSecuaz(int idSecuaz, String nombre, String apodo) {
        secuacesUC.modificarSecuaz(idSecuaz, nombre, apodo);
    }

    /**
     * Devuelve la ficha de un secuaz.
     *
     * @param idSecuaz identificador del secuaz
     * @return fila de texto {id, nombre, apodo, especialidad, estado, dineroAcumulado, fianza, tiempoRestantePrision}
     * @see SecuacesUC#consultarSecuaz(int)
     */
    public String[] consultarSecuaz(int idSecuaz) {
        return secuacesUC.consultarSecuaz(idSecuaz);
    }

    /**
     * Expulsa a un secuaz si está LIBRE.
     *
     * @param idSecuaz identificador del secuaz
     * @return {@code true} si ha sido expulsado, {@code false} en caso contrario
     * @see SecuacesUC#expulsar(int)
     */
    public boolean expulsar(int idSecuaz) {
        return secuacesUC.expulsar(idSecuaz);
    }

    /**
     * Paga la fianza de un secuaz detenido con la caja del Don y lo libera.
     *
     * @param idSecuaz identificador del secuaz
     * @return {@code true} si se paga la fianza, {@code false} si no hay saldo suficiente en caja
     * @see SecuacesUC#pagarFianza(int)
     */
    public boolean pagarFianza(int idSecuaz) {
        return secuacesUC.pagarFianza(idSecuaz);
    }

    /**
     * Lista los secuaces filtrados por especialidad y por estados.
     *
     * @param especialidad especialidad por la que filtrar, o {@code null} para no filtrar
     * @param estados estados por los que filtrar, o ninguno para no filtrar
     * @return lista de filas {id, nombre, apodo, especialidad, estado}
     * @see SecuacesUC#listarSecuaces(String, String...)
     */
    public List<String[]> listarSecuaces(String especialidad, String... estados) {
        return secuacesUC.listarSecuaces(especialidad, estados);
    }

    /**
     * Lista los candidatos en oferta de una especialidad concreta.
     *
     * @param especialidad especialidad por la que filtrar
     * @return lista de filas {nombre, apodo, especialidad, precioFichaje}
     * @see SecuacesUC#listarEnOfertaEspecialidad(String)
     */
    public List<String[]> listarEnOfertaEspecialidad(String especialidad) {
        return secuacesUC.listarEnOfertaEspecialidad(especialidad);
    }

    /**
     * Lista todos los candidatos en oferta del mercado de secuaces.
     *
     * @return lista de filas {nombre, apodo, especialidad, precioFichaje}
     * @see SecuacesUC#listarEnOferta()
     */
    public List<String[]> listarEnOferta() {
        return secuacesUC.listarEnOferta();
    }

    /**
     * Ficha a un candidato en oferta y lo añade a la banda.
     *
     * @param nombreCandidato nombre del candidato
     * @return {@code true} si se ficha, {@code false} si no hay saldo suficiente en caja
     * @see SecuacesUC#fichar(String)
     */
    public boolean fichar(String nombreCandidato) {
        return secuacesUC.fichar(nombreCandidato);
    }

    /**
     * Renueva la oferta del mercado de secuaces.
     *
     * @see SecuacesUC#renovarOferta()
     */
    public void renovarOferta() {
        SecuacesUC.renovarOferta();
    }


    //MisionesUC

    /**
     * Crea una misión con su plantilla, prerrequisitos y material.
     *
     * @param nombreClave nombre en clave de la misión
     * @param ubicacion ubicación del golpe (opcional)
     * @param botin botín que se obtiene si la misión tiene éxito
     * @param probFracaso probabilidad de fracaso k (%) con la plantilla óptima (0 - 100)
     * @param duracion horas de juego que tarda una ejecución, o {@code null} para usar la duración por defecto
     * @param plantilla cantidad de secuaces requerida para cada rol
     * @param prerrequisitos nombres en clave de las misiones prerrequisito
     * @param material cantidad requerida de cada objeto del mercado negro
     * @see MisionesUC#crearMision(String, String, long, double, Integer, Map, List, Map)
     */
    public void crearMision(String nombreClave, String ubicacion, long botin, double probFracaso,
                            Integer duracion, Map<String, Integer> plantilla,
                            List<String> prerrequisitos, Map<String, Integer> material) {
        misionesUC.crearMision(nombreClave, ubicacion, botin, probFracaso, duracion, plantilla, prerrequisitos, material);
    }

    /**
     * Modifica los datos básicos de una misión.
     *
     * @param nombreClave nombre en clave de la misión
     * @param ubicacion nueva ubicación del golpe (opcional)
     * @param botin nuevo botín de la misión
     * @param probFracaso nueva probabilidad de fracaso k (%)
     * @param duracion nueva duración en horas de juego, o {@code null} para usar la duración por defecto
     * @see MisionesUC#modificarMision(String, String, long, double, Integer)
     */
    public void modificarMision(String nombreClave, String ubicacion, long botin, double probFracaso, Integer duracion) {
        misionesUC.modificarMision(nombreClave, ubicacion, botin, probFracaso, duracion);
    }

    /**
     * Elimina una misión.
     *
     * @param nombreClave nombre en clave de la misión
     * @see MisionesUC#eliminarMision(String)
     */
    public void eliminarMision(String nombreClave) {
        misionesUC.eliminarMision(nombreClave);
    }

    /**
     * Añade un prerrequisito a una misión.
     *
     * @param nombreClave nombre en clave de la misión
     * @param nombrePrerrequisito nombre en clave de la misión que se añade como prerrequisito
     * @see MisionesUC#añadirPrerrequisito(String, String)
     */
    public void añadirPrerrequisito(String nombreClave, String nombrePrerrequisito) {
        misionesUC.añadirPrerrequisito(nombreClave, nombrePrerrequisito);
    }

    /**
     * Quita un prerrequisito de una misión.
     *
     * @param nombreClave nombre en clave de la misión
     * @param nombrePrerrequisito nombre en clave del prerrequisito que se elimina
     * @see MisionesUC#eliminarPrerrequisito(String, String)
     */
    public void eliminarPrerrequisito(String nombreClave, String nombrePrerrequisito) {
        misionesUC.eliminarPrerrequisito(nombreClave, nombrePrerrequisito);
    }

    /**
     * Cambia la cantidad de un rol de la plantilla o lo añade.
     *
     * @param nombreClave nombre en clave de la misión
     * @param rol nombre del rol
     * @param cantidad número de secuaces requeridos para ese rol
     * @see MisionesUC#definirRolPlantilla(String, String, int)
     */
    public void definirRolPlantilla(String nombreClave, String rol, int cantidad) {
        misionesUC.definirRolPlantilla(nombreClave, rol, cantidad);
    }

    /**
     * Quita un rol de la plantilla de una misión.
     *
     * @param nombreClave nombre en clave de la misión
     * @param rol nombre del rol que se elimina
     * @see MisionesUC#eliminarRolPlantilla(String, String)
     */
    public void eliminarRolPlantilla(String nombreClave, String rol) {
        misionesUC.eliminarRolPlantilla(nombreClave, rol);
    }

    /**
     * Cambia la cantidad de un requisito de material o lo añade.
     *
     * @param nombreClave nombre en clave de la misión
     * @param nombreObjeto nombre del objeto requerido
     * @param cantidad unidades necesarias del objeto
     * @see MisionesUC#definirMaterial(String, String, int)
     */
    public void definirMaterial(String nombreClave, String nombreObjeto, int cantidad) {
        misionesUC.definirMaterial(nombreClave, nombreObjeto, cantidad);
    }

    /**
     * Quita un requisito de material de una misión.
     *
     * @param nombreClave nombre en clave de la misión
     * @param nombreObjeto nombre del objeto cuyo requisito se elimina
     * @see MisionesUC#eliminarMaterial(String, String)
     */
    public void eliminarMaterial(String nombreClave, String nombreObjeto) {
        misionesUC.eliminarMaterial(nombreClave, nombreObjeto);
    }

    /**
     * Devuelve los datos básicos de una misión.
     *
     * @param nombreClave nombre en clave de la misión
     * @return fila de texto {nombreClave, ubicación, botín, probFracaso, duración, estado}
     * @see MisionesUC#consultarMision(String)
     */
    public String[] consultarMision(String nombreClave) {
        return misionesUC.consultarMision(nombreClave);
    }

    /**
     * Devuelve los detalles de una misión: plantilla, material, prerrequisitos y dependientes.
     *
     * @param nombreClave nombre en clave de la misión
     * @return lista con los cuatro vectores de detalle de la misión
     * @see MisionesUC#consultarDetallesMision(String)
     */
    public List<String[]> consultarDetallesMision(String nombreClave) {
        return misionesUC.consultarDetallesMision(nombreClave);
    }

    /**
     * Devuelve el coste total del material que falta para ejecutar una misión.
     *
     * @param nombreClave nombre en clave de la misión
     * @return coste total del material faltante según el stock actual
     * @see MisionesUC#consultarCosteMaterialFaltante(String)
     */
    public long consultarCosteMaterialFaltante(String nombreClave) {
        return misionesUC.consultarCosteMaterialFaltante(nombreClave);
    }

    /**
     * Lista las misiones (filtradas por estado si se indica) ordenadas por botín descendente.
     *
     * @param estado estado por el que filtrar, o {@code null} o vacío para listar todas
     * @return lista de filas {nombreClave, ubicación, botín, probFracaso, duración, estado}
     * @see MisionesUC#listarMisiones(String)
     */
    public List<String[]> listarMisiones(String estado) {
        return misionesUC.listarMisiones(estado);
    }


    //MercadoNegroUC

    /**
     * Lista los objetos del mercado negro (filtrados por categoría si se indica).
     *
     * @param categoria categoría por la que filtrar, o {@code null} o vacío para listar todos
     * @return lista de filas {nombre, descripción, precio, uso, categoría, stock}
     * @see MercadoNegroUC#consultarMercadoNegro(String)
     */
    public List<String[]> consultarMercadoNegro(String categoria) {
        return mercadoNegroUC.consultarMercadoNegro(categoria);
    }

    /**
     * Devuelve los datos de un artículo del mercado negro.
     *
     * @param nombreObjeto nombre del artículo
     * @return fila de texto {nombre, descripción, precio, uso, categoría, stock}
     * @see MercadoNegroUC#consultarArticulo(String)
     */
    public String[] consultarArticulo(String nombreObjeto) {
        return mercadoNegroUC.consultarArticulo(nombreObjeto);
    }

    /**
     * Calcula el coste total de comprar una cantidad de unidades de un artículo sin realizar la compra.
     *
     * @param nombreObjeto nombre del artículo
     * @param cantidad número de unidades
     * @return coste total de las unidades indicadas
     * @see MercadoNegroUC#previsualizarCoste(String, int)
     */
    public long previsualizarCoste(String nombreObjeto, int cantidad) {
        return mercadoNegroUC.previsualizarCoste(nombreObjeto, cantidad);
    }

    /**
     * Compra unidades de un artículo con la caja del Don y las añade al stock.
     *
     * @param nombreObjeto nombre del artículo
     * @param cantidad número de unidades que se compran
     * @return {@code true} si se realiza la compra, {@code false} si no hay saldo suficiente en caja
     * @see MercadoNegroUC#pagarArticulo(String, int)
     */
    public boolean pagarArticulo(String nombreObjeto, int cantidad) {
        return mercadoNegroUC.pagarArticulo(nombreObjeto, cantidad);
    }


    //PlanificacionUC

    /**
     * Devuelve las misiones no completadas en el orden en que conviene ejecutarlas según sus dependencias.
     *
     * @return lista de filas {nombreClave, ubicación, botín, probFracaso, duración, estado} en el orden planificado
     * @see PlanificacionUC#planificarEstrategiaGlobal()
     */
    public List<String[]> planificarEstrategiaGlobal() {
        return planificacionUC.planificarEstrategiaGlobal();
    }


    //EjecucionUC

    /**
     * Calcula la probabilidad de éxito de una misión con el equipo indicado, sin iniciarla.
     *
     * @param nombreClave nombre en clave de la misión
     * @param asignacion nombre del rol de cada puesto con los ids de los secuaces elegidos
     * @return probabilidad de éxito (%) con ese equipo
     * @see EjecucionUC#previsualizarProbabilidad(String, Map)
     */
    public double previsualizarProbabilidad(String nombreClave, Map<String, List<Integer>> asignacion) {
        return ejecucionUC.previsualizarProbabilidad(nombreClave, asignacion);
    }

    /**
     * Compra con la caja del Don todo el material que falta para una misión. La compra es de todo o nada.
     *
     * @param nombreClave nombre en clave de la misión
     * @return {@code true} si no faltaba material o se ha comprado, {@code false} si no hay saldo suficiente en caja
     * @see EjecucionUC#comprarMaterialFaltante(String)
     */
    public boolean comprarMaterialFaltante(String nombreClave) {
        return ejecucionUC.comprarMaterialFaltante(nombreClave);
    }

    /**
     * Inicia la ejecución manual de una misión con el equipo indicado.
     *
     * @param nombreClave nombre en clave de la misión
     * @param asignacion nombre del rol de cada puesto con los ids de los secuaces elegidos
     * @return identificador de la ejecución creada
     * @see EjecucionUC#ejecutarMision(String, Map)
     */
    public int ejecutarMision(String nombreClave, Map<String, List<Integer>> asignacion) {
        return ejecucionUC.ejecutarMision(nombreClave, asignacion);
    }

    /**
     * Genera y guarda la propuesta de la ronda automática, sin ejecutar nada.
     *
     * @return lista de filas {misión, probExito, beneficioEsperado, equipo} de las misiones propuestas
     * @see EjecucionUC#proponerEjecucionAutomatica()
     */
    public List<String[]> proponerEjecucionAutomatica() {
        return ejecucionUC.proponerEjecucionAutomatica();
    }

    /**
     * Devuelve las misiones que han quedado fuera de la última propuesta automática, con el motivo.
     *
     * @return lista de misiones excluidas con su motivo (vacía si no hay propuesta)
     * @see EjecucionUC#consultarExcluidasPropuesta()
     */
    public List<String> consultarExcluidasPropuesta() {
        return ejecucionUC.consultarExcluidasPropuesta();
    }

    /**
     * Ejecuta la última propuesta automática.
     *
     * @return avisos de las misiones que se han omitido, con el motivo
     * @see EjecucionUC#confirmarEjecucionAutomatica()
     */
    public List<String> confirmarEjecucionAutomatica() {
        return ejecucionUC.confirmarEjecucionAutomatica();
    }


    //SeguimientoUC

    /**
     * Devuelve el dinero disponible en la caja del Don.
     *
     * @return dinero de la caja del Don
     * @see SeguimientoUC#consultarCaja()
     */
    public long consultarCaja() {
        return seguimientoUC.consultarCaja();
    }

    /**
     * Devuelve todos los movimientos de la caja del Don.
     *
     * @return lista de filas {id, momento, tipo, concepto, importe}
     * @see SeguimientoUC#consultarMovimientos()
     */
    public List<String[]> consultarMovimientos() {
        return seguimientoUC.consultarMovimientos();
    }

    /**
     * Devuelve las ejecuciones que están en curso.
     *
     * @return lista de filas de las ejecuciones en curso
     * @see SeguimientoUC#listarEjecucionesEnCurso()
     */
    public List<String[]> listarEjecucionesEnCurso() {
        return seguimientoUC.listarEjecucionesEnCurso();
    }

    /**
     * Devuelve todas las ejecuciones, de la más reciente a la más antigua.
     *
     * @return lista de filas de las ejecuciones
     * @see SeguimientoUC#consultarHistorial()
     */
    public List<String[]> consultarHistorial() {
        return seguimientoUC.consultarHistorial();
    }

    /**
     * Devuelve el número de ejecuciones terminadas que el Don todavía no ha leído.
     *
     * @return número de notificaciones sin leer
     * @see SeguimientoUC#numeroNoLeidas()
     */
    public int numeroNoLeidas() {
        return seguimientoUC.numeroNoLeidas();
    }

    /**
     * Devuelve el historial de ejecuciones y marca como leídas todas las terminadas.
     *
     * @return lista de filas de las ejecuciones, con su estado de lectura anterior
     * @see SeguimientoUC#abrirNotificaciones()
     */
    public List<String[]> abrirNotificaciones() {
        return seguimientoUC.abrirNotificaciones();
    }

    /**
     * Devuelve el dinero total que ha acumulado un secuaz en los repartos.
     *
     * @param idSecuaz identificador del secuaz
     * @return dinero acumulado del secuaz
     * @see SeguimientoUC#estadoDeCuentas(int)
     */
    public long estadoDeCuentas(int idSecuaz) {
        return seguimientoUC.estadoDeCuentas(idSecuaz);
    }

    /**
     * Devuelve el secuaz con quien más misiones terminadas ha compartido un secuaz.
     *
     * @param idSecuaz identificador del secuaz
     * @return fila de texto del cómplice habitual, o {@code null} si no tiene
     * @see SeguimientoUC#obtenerCompliceHabitual(int)
     */
    public String[] obtenerCompliceHabitual(int idSecuaz) {
        return seguimientoUC.obtenerCompliceHabitual(idSecuaz);
    }

    /**
     * Devuelve las participaciones de un secuaz en ejecuciones terminadas.
     *
     * @param idSecuaz identificador del secuaz
     * @return lista de filas {idEjecucion, misión, resultado, rolDesempeñado, cobrado, consecuencia}
     * @see SeguimientoUC#hojaDeServicios(int)
     */
    public List<String[]> hojaDeServicios(int idSecuaz) {
        return seguimientoUC.hojaDeServicios(idSecuaz);
    }

    /**
     * Devuelve los tres secuaces que han participado en más misiones.
     *
     * @return lista de filas de los secuaces, como máximo tres
     * @see SeguimientoUC#top3Operativos()
     */
    public List<String[]> top3Operativos() {
        return seguimientoUC.top3Operativos();
    }

    /**
     * Devuelve las tres misiones con mayor botín.
     *
     * @return lista de filas de las misiones, como máximo tres
     * @see SeguimientoUC#top3GolpesHistoricos()
     */
    public List<String[]> top3GolpesHistoricos() {
        return seguimientoUC.top3GolpesHistoricos();
    }

    /**
     * Devuelve las tres misiones con más fracasos, entre las que han fracasado al menos una vez.
     *
     * @return lista de filas de las misiones, como máximo tres
     * @see SeguimientoUC#top3PuntosCalientes()
     */
    public List<String[]> top3PuntosCalientes() {
        return seguimientoUC.top3PuntosCalientes();
    }

    /**
     * Devuelve todos los prerrequisitos, directos e indirectos, de una misión.
     *
     * @param nombreClave nombre en clave de la misión
     * @return lista de filas de las misiones prerrequisito
     * @see SeguimientoUC#cadenaPrerrequisitos(String)
     */
    public List<String[]> cadenaPrerrequisitos(String nombreClave) {
        return seguimientoUC.cadenaPrerrequisitos(nombreClave);
    }

    /**
     * Devuelve las misiones que pasarían a DISPONIBLE si una misión se completase.
     *
     * @param nombreClave nombre en clave de la misión
     * @return lista de filas de las misiones que se desbloquearían
     * @see SeguimientoUC#desbloqueosPotenciales(String)
     */
    public List<String[]> desbloqueosPotenciales(String nombreClave) {
        return seguimientoUC.desbloqueosPotenciales(nombreClave);
    }
}
