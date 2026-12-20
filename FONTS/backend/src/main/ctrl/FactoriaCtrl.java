package main.ctrl;

/**
 * Factoria unica (singleton) que instancia bajo demanda y devuelve siempre la misma instancia de cada controlador de datos (CtrlMision, CtrlSecuaz, CtrlEjecucion, CtrlObjeto, CtrlCandidato y CtrlFichero), y que al crear CtrlObjeto y CtrlCandidato invoca ademas la carga de sus catalogos iniciales.
 *
 * @author Alejandro
 */
public class FactoriaCtrl {
    private static FactoriaCtrl instance;

    private CtrlMision ctrlMision;
    private CtrlSecuaz ctrlSecuaz;
    private CtrlEjecucion ctrlEjecucion;
    private CtrlObjeto ctrlObjeto;
    private CtrlCandidato ctrlCandidato;
    private CtrlFichero ctrlFichero;

    /** Constructora privada para que la instancia solo se pueda obtener con getInstance(). */
    private FactoriaCtrl() {}

    /**
     * Devuelve la instancia unica de la factoria y la crea en caso de que todavia no exista.
     *
     * @return instancia unica de la factoria
     */
    public static  FactoriaCtrl getInstance() {
        if (instance == null) instance = new FactoriaCtrl();
        return instance;
    }

    /**
     * Devuelve el almacen de misiones y lo crea en caso de que todavia no exista.
     *
     * @return instancia unica de CtrlMision
     */
    public CtrlMision getCtrlMision() {
        if (ctrlMision == null) {
            ctrlMision = new CtrlMision();
        }
        return ctrlMision;
    }

    /**
     * Devuelve el almacen de secuaces y lo crea en caso de que todavia no exista.
     *
     * @return instancia unica de CtrlSecuaz
     */
    public CtrlSecuaz getCtrlSecuaz() {
        if (ctrlSecuaz == null) {
            ctrlSecuaz = new CtrlSecuaz();
        }
        return ctrlSecuaz;
    }

    /**
     * Devuelve el almacen de ejecuciones y lo crea en caso de que todavia no exista.
     *
     * @return instancia unica de CtrlEjecucion
     */
    public CtrlEjecucion getCtrlEjecucion() {
        if (ctrlEjecucion == null) {
            ctrlEjecucion = new CtrlEjecucion();
        }
        return ctrlEjecucion;
    }

    /**
     * Devuelve el almacen de objetos y, en caso de que todavia no exista, lo crea y carga el catalogo inicial del mercado negro.
     *
     * @return instancia unica de CtrlObjeto
     */
    public CtrlObjeto getCtrlObjeto() {
        if (ctrlObjeto == null) {
            ctrlObjeto = new CtrlObjeto();
            ctrlObjeto.inicializarObjetos();
        }
        return ctrlObjeto;
    }

    /**
     * Devuelve el almacen de candidatos y, en caso de que todavia no exista, lo crea y carga el catalogo inicial de candidatos.
     *
     * @return instancia unica de CtrlCandidato
     */
    public CtrlCandidato getCtrlCandidato() {
        if (ctrlCandidato == null) {
            ctrlCandidato = new CtrlCandidato();
            ctrlCandidato.inicializarCandidatos();
        }
        return ctrlCandidato;
    }

    /**
     * Devuelve el lector de ficheros de importacion y lo crea en caso de que todavia no exista.
     *
     * @return instancia unica de CtrlFichero
     */
    public CtrlFichero getCtrlFichero() {
        if (ctrlFichero == null) {
            ctrlFichero = new CtrlFichero();
        }
        return ctrlFichero;
    }

    /** Elimina la instancia y, con ella, todos los controladores de datos para poder empezar de cero (se usa en los tests). */
    public static void reiniciar() {
        instance = null;
        // No hace falta hacer delete como en c++ por el trash collector de Java
    }
}