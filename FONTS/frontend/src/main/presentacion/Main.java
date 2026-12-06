package presentacion;

import javax.swing.SwingUtilities;

/**
 *
 * @author Noa
 */
public class Main {

    public static void main(String[] args) {
        // Cmd+Q cierra las ventanas y lanza windowClosing en vez de matar el
        // programa directamente, para que dé tiempo a guardar la partida.
        System.setProperty("apple.eawt.quitStrategy", "CLOSE_ALL_WINDOWS");

        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                CtrlPresentacion ctrlPresentacion = new CtrlPresentacion();
                ctrlPresentacion.inicializarPresentacion();
            }
        });
    }
}
