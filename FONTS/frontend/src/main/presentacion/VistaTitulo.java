package presentacion;

import java.awt.Cursor;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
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
        botonEmpezar.setFont(Estilo.fuenteTitulos(20f));
        botonEmpezar.setForeground(Estilo.BLANCO);
        botonEmpezar.setBackground(Estilo.MORADO_OSCURO);
        botonEmpezar.setOpaque(true); // en Mac, sin esto no se pinta el color de fondo
        botonEmpezar.setBorder(BorderFactory.createLineBorder(Estilo.BLANCO, 2));
        botonEmpezar.setFocusPainted(false);
        botonEmpezar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        botonEmpezar.setBounds(430, 477, 260, 60);

        botonEmpezar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                actionPerformed_botonEmpezar(event);
            }
        });

        //Cambia de color al pasar el raton por encima
        botonEmpezar.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent event) {
                botonEmpezar.setBackground(Estilo.ROSA);
            }

            @Override
            public void mouseExited(MouseEvent event) {
                botonEmpezar.setBackground(Estilo.MORADO_OSCURO);
            }
        });

        add(botonEmpezar);
    }

    private void actionPerformed_botonEmpezar(ActionEvent event) {
        iCtrlPresentacion.pulsarEmpezar();
    }
}
