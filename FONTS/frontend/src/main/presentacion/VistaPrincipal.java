package presentacion;

import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import javax.swing.JOptionPane;

/**
 * Ventana principal de la aplicación. Contiene todas las pantallas y muestra solo una cada vez, cambiando de una
 * a otra cuando lo pide el controlador. Tiene un tamaño fijo y, al cerrarla, no termina el programa directamente,
 * sino que avisa a CtrlPresentacion para que pueda guardar antes de salir.
 *
 * @author Noa
 */
public class VistaPrincipal {

    /** Nombre de la pantalla de título. */
    public static final String PANTALLA_TITULO = "titulo";
    /** Nombre de la pantalla de importación de datos. */
    public static final String PANTALLA_IMPORTAR = "importar";
    /** Nombre del panel principal de la partida. */
    public static final String PANTALLA_INICIO = "inicio";
    /** Nombre de la pantalla de misiones. */
    public static final String PANTALLA_MISIONES = "misiones";
    /** Nombre de la pantalla de secuaces. */
    public static final String PANTALLA_SECUACES = "secuaces";
    /** Nombre de la pantalla del mercado de secuaces WantedIn. */
    public static final String PANTALLA_WANTEDIN = "wantedin";
    /** Nombre de la pantalla del mercado negro. */
    public static final String PANTALLA_MERCADO = "mercado";
    /** Nombre de la pantalla de planificación. */
    public static final String PANTALLA_PLANIFICACION = "planificacion";
    /** Nombre de la pantalla de la ronda automática. */
    public static final String PANTALLA_RONDA = "ronda";
    /** Nombre de la pantalla de estadísticas. */
    public static final String PANTALLA_ESTADISTICAS = "estadisticas";

    private final CtrlPresentacion iCtrlPresentacion;

    private final JFrame frameVista = new JFrame("Gestiona Tus Atracos");
    private final CardLayout layoutPantallas = new CardLayout();
    private final JPanel panelContenidos = new JPanel(layoutPantallas);

    /**
     * Crea la ventana principal e inicializa sus componentes.
     *
     * @param pCtrlPresentacion controlador de la capa de presentación
     */
    public VistaPrincipal(CtrlPresentacion pCtrlPresentacion) {
        iCtrlPresentacion = pCtrlPresentacion;
        inicializarComponentes();
    }

    /**
     * Añade una pantalla a la ventana con el nombre indicado.
     *
     * @param nombre nombre con el que se identifica la pantalla
     * @param pantalla componente de la pantalla
     */
    public void anadirPantalla(String nombre, JComponent pantalla) {
        panelContenidos.add(pantalla, nombre);
    }

    /**
     * Muestra la pantalla con el nombre indicado y oculta la anterior.
     *
     * @param nombre nombre de la pantalla que se muestra
     */
    public void mostrarPantalla(String nombre) {
        layoutPantallas.show(panelContenidos, nombre);
    }

    /**
     * Muestra un cuadro de diálogo de error sobre la ventana principal.
     *
     * @param titulo título del diálogo
     * @param mensaje texto del error
     */
    public void mostrarError(String titulo, String mensaje) {
        JOptionPane.showMessageDialog(frameVista, mensaje, titulo, JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Avisa de los golpes que han terminado al avanzar la hora.
     *
     * @param terminadas filas {id, misión, resultado} de las ejecuciones terminadas
     */
    public void mostrarGolpesTerminados(List<String[]> terminadas) {
        StringBuilder mensaje = new StringBuilder();
        for (String[] ejecucion : terminadas) {
            mensaje.append(ejecucion[1]).append(": ").append(textoResultado(ejecucion[2])).append("\n");
        }
        JOptionPane.showMessageDialog(frameVista, mensaje.toString(),
                "Golpes terminados", JOptionPane.INFORMATION_MESSAGE);
    }

    /** Convierte el resultado de una ejecución en texto legible para mostrarlo en la interfaz. */
    private static String textoResultado(String resultado) {
        if ("EXITO".equals(resultado)) {
            return "Éxito";
        } else if ("FRACASO".equals(resultado)) {
            return "Fracaso";
        }
        return "En curso";
    }

    /** Ajusta la ventana a su contenido, la centra en la pantalla y la hace visible. */
    public void hacerVisible() {
        frameVista.pack();
        frameVista.setLocationRelativeTo(null);
        frameVista.setVisible(true);
    }

    /** Cierra la ventana y libera sus recursos. */
    public void cerrar() {
        frameVista.dispose();
    }

    /** Devuelve la ventana de la aplicación, que se usa como propietaria de los diálogos. */
    public JFrame getFrame() {
        return frameVista;
    }

    /** Fija el tamaño del contenido y hace que cerrar la ventana avise al controlador en lugar de terminar el programa. */
    private void inicializarComponentes() {
        // Fijamos el tamaño del contenido no del JFrame
        panelContenidos.setPreferredSize(new Dimension(Estilo.ANCHO, Estilo.ALTO));
        frameVista.setContentPane(panelContenidos);
        frameVista.setResizable(false);

        // Al cerrar no salimos directamente avisamos al controlador para que guarde antes.
        frameVista.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        frameVista.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                iCtrlPresentacion.salir();
            }
        });
    }
}
