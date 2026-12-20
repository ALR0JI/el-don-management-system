package presentacion;

import java.awt.Font;
import java.awt.Frame;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Diálogo de pausa que se abre desde el botón de menú de VistaPanelInicio. Permite continuar la partida
 * o salir del juego. Al salir, CtrlPresentacion guarda la partida antes de cerrar.
 *
 * @author Noa
 */
public class VistaMenu extends JDialog {

    private static final int ANCHO = 339;
    private static final int ALTO = 320;

    private final CtrlPresentacion iCtrlPresentacion;

    private final JLabel labelTitulo = new JLabel("MENÚ");
    private final JLabel labelPausa = new JLabel("La partida se queda en pausa mientras está abierto");
    private final JButton botonContinuar = new JButton("CONTINUAR");
    private final JButton botonSalir = new JButton("SALIR");
    private final JLabel labelGuardado = new JLabel("Los datos se guardan solos al cerrar la aplicación.");

    /**
     * Crea el diálogo modal del menú centrado sobre la ventana principal.
     *
     * @param owner ventana sobre la que se abre el diálogo
     * @param pCtrlPresentacion controlador de la capa de presentación
     */
    public VistaMenu(Frame owner, CtrlPresentacion pCtrlPresentacion) {
        super(owner, true);
        iCtrlPresentacion = pCtrlPresentacion;
        inicializarComponentes();
        setLocationRelativeTo(owner);
    }

    /** Configura el diseño visual del diálogo, sus botones y los eventos. */
    private void inicializarComponentes() {
        setUndecorated(true);
        setSize(ANCHO, ALTO);

        JPanel panelRaiz = new JPanel(null);
        panelRaiz.setBackground(Estilo.MORADO_OSCURO);
        panelRaiz.setBorder(BorderFactory.createLineBorder(Estilo.BLANCO, 2));
        setContentPane(panelRaiz);

        labelTitulo.setFont(Estilo.fuenteTitulos(30f));
        labelTitulo.setForeground(Estilo.BLANCO);
        labelTitulo.setHorizontalAlignment(SwingConstants.CENTER);
        labelTitulo.setBounds(0, 16, ANCHO, 40);
        panelRaiz.add(labelTitulo);

        labelPausa.setFont(Estilo.fuenteTexto(Font.PLAIN, 12));
        labelPausa.setForeground(Estilo.TEXTO);
        labelPausa.setHorizontalAlignment(SwingConstants.CENTER);
        labelPausa.setBounds(0, 62, ANCHO, 18);
        panelRaiz.add(labelPausa);

        Estilo.aplicarEstiloBoton(botonContinuar, Estilo.ROSA, Estilo.ROSA_OSCURO, 18f);
        botonContinuar.setBounds(20, 124, ANCHO - 40, 52);
        panelRaiz.add(botonContinuar);

        Estilo.aplicarEstiloBoton(botonSalir, Estilo.MORADO_OSCURO, Estilo.ROSA, 18f);
        botonSalir.setBounds(20, 188, ANCHO - 40, 52);
        panelRaiz.add(botonSalir);

        labelGuardado.setFont(Estilo.fuenteTexto(Font.PLAIN, 12));
        labelGuardado.setForeground(Estilo.TEXTO);
        labelGuardado.setHorizontalAlignment(SwingConstants.CENTER);
        labelGuardado.setBounds(0, 286, ANCHO, 18);
        panelRaiz.add(labelGuardado);

        //Eventos
        botonContinuar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                actionPerformed_botonContinuar(event);
            }
        });

        botonSalir.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                actionPerformed_botonSalir(event);
            }
        });
    }

    /** Cierra el menú y vuelve a la partida. */
    private void actionPerformed_botonContinuar(ActionEvent event) {
        dispose();
    }

    /** Pide confirmación y, si el usuario acepta, pide al controlador que guarde y salga. */
    private void actionPerformed_botonSalir(ActionEvent event) {
        int respuesta = JOptionPane.showConfirmDialog(this,
                "¿Seguro que quieres salir?", "Salir",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (respuesta == JOptionPane.YES_OPTION) {
            iCtrlPresentacion.salir();
        }
    }
}
