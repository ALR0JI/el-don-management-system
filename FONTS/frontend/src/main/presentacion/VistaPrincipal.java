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
 *
 * @author Noa
 */
public class VistaPrincipal {

    public static final String PANTALLA_TITULO = "titulo";
    public static final String PANTALLA_IMPORTAR = "importar";
    public static final String PANTALLA_INICIO = "inicio";
    public static final String PANTALLA_MISIONES = "misiones";
    public static final String PANTALLA_SECUACES = "secuaces";
    public static final String PANTALLA_WANTEDIN = "wantedin";
    public static final String PANTALLA_MERCADO = "mercado";
    public static final String PANTALLA_PLANIFICACION = "planificacion";
    public static final String PANTALLA_RONDA = "ronda";
    public static final String PANTALLA_ESTADISTICAS = "estadisticas";

    private final CtrlPresentacion iCtrlPresentacion;

    private final JFrame frameVista = new JFrame("Gestiona Tus Atracos");
    private final CardLayout layoutPantallas = new CardLayout();
    private final JPanel panelContenidos = new JPanel(layoutPantallas);

    public VistaPrincipal(CtrlPresentacion pCtrlPresentacion) {
        iCtrlPresentacion = pCtrlPresentacion;
        inicializarComponentes();
    }

    public void anadirPantalla(String nombre, JComponent pantalla) {
        panelContenidos.add(pantalla, nombre);
    }

    public void mostrarPantalla(String nombre) {
        layoutPantallas.show(panelContenidos, nombre);
    }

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

    private static String textoResultado(String resultado) {
        if ("EXITO".equals(resultado)) {
            return "Éxito";
        } else if ("FRACASO".equals(resultado)) {
            return "Fracaso";
        }
        return "En curso";
    }

    public void hacerVisible() {
        frameVista.pack();
        frameVista.setLocationRelativeTo(null);
        frameVista.setVisible(true);
    }

    public void cerrar() {
        frameVista.dispose();
    }
    
    public JFrame getFrame() {
        return frameVista;
    }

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
