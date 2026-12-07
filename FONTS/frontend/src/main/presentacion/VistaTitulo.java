package presentacion;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;

/**
 *
 * @author Noa
 */
public class VistaTitulo extends PanelFondo {

    private static final String TEXTO_EMPEZAR = "EMPEZAR PARTIDA";
    private static final String TEXTO_CONTINUAR = "CONTINUAR";

    private final CtrlPresentacion iCtrlPresentacion;

    private final JButton botonEmpezar = new JButton(TEXTO_EMPEZAR);

    public VistaTitulo(CtrlPresentacion pCtrlPresentacion) {
        super("/imagenes/portada.jpg");
        iCtrlPresentacion = pCtrlPresentacion;
        inicializarComponentes();
    }

    //Si ya hay datos en la partida, no te da la opcion de empezar de 0
    public void mostrarContinuar(boolean hayPartidaGuardada) {
        if (hayPartidaGuardada) {
            botonEmpezar.setText(TEXTO_CONTINUAR);
        } else {
            botonEmpezar.setText(TEXTO_EMPEZAR);
        }
    }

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

    private void actionPerformed_botonEmpezar(ActionEvent event) {
        iCtrlPresentacion.pulsarEmpezar();
    }
}
