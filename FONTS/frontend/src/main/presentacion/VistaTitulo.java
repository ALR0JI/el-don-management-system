package presentacion;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;

/**
 * Pantalla de inicio del juego. Muestra la portada y un botón para empezar. Si ya hay una partida guardada,
 * el botón permite continuarla en lugar de empezar una nueva.
 *
 * @author Noa
 */
public class VistaTitulo extends PanelFondo {

    private static final String TEXTO_EMPEZAR = "EMPEZAR PARTIDA";
    private static final String TEXTO_CONTINUAR = "CONTINUAR";

    private final CtrlPresentacion iCtrlPresentacion;

    private final JButton botonEmpezar = new JButton(TEXTO_EMPEZAR);

    /**
     * Crea la pantalla de título con la portada e inicializa sus componentes visuales.
     *
     * @param pCtrlPresentacion controlador de la capa de presentación
     */
    public VistaTitulo(CtrlPresentacion pCtrlPresentacion) {
        super("/imagenes/portada.jpg");
        iCtrlPresentacion = pCtrlPresentacion;
        inicializarComponentes();
    }

    /**
     * Cambia el texto del botón según si hay una partida guardada. Si ya hay datos, no se da la opción de empezar de cero.
     *
     * @param hayPartidaGuardada {@code true} si existe una partida guardada, {@code false} en caso contrario
     */
    public void mostrarContinuar(boolean hayPartidaGuardada) {
        if (hayPartidaGuardada) {
            botonEmpezar.setText(TEXTO_CONTINUAR);
        } else {
            botonEmpezar.setText(TEXTO_EMPEZAR);
        }
    }

    /** Configura el botón de empezar y su evento. */
    private void inicializarComponentes() {
        Estilo.aplicarEstiloBoton(botonEmpezar, Estilo.MORADO_OSCURO, Estilo.ROSA, 20f);
        botonEmpezar.setBounds(430, 477, 260, 60);

        botonEmpezar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                actionPerformed_botonEmpezar(event);
            }
        });

        add(botonEmpezar);
    }

    /** Avisa al controlador de que se ha pulsado el botón de empezar o continuar. */
    private void actionPerformed_botonEmpezar(ActionEvent event) {
        iCtrlPresentacion.pulsarEmpezar();
    }
}
