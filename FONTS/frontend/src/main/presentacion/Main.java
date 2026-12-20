package presentacion;

import javax.swing.SwingUtilities;

/**
 * Punto de entrada del programa. Crea el controlador de presentación y arranca la interfaz.
 * También hace que en macOS el atajo Cmd+Q cierre la ventana por el mismo camino que el botón de cerrar,
 * para que dé tiempo a guardar la partida.
 *
 * @author Noa
 */
public class Main {

    /**
     * Arranca la aplicación creando el controlador de presentación en el hilo de eventos de Swing.
     *
     * @param args argumentos de la línea de comandos (no se usan)
     */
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
