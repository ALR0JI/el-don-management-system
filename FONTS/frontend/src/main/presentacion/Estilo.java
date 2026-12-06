package presentacion;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import javax.imageio.ImageIO;

/**
 * Datos que se comparten en todos los ficheros de presentacion
 * @author Noa
 */
public final class Estilo {

    public static final int ANCHO = 1120;
    public static final int ALTO = 630;

    // Paleta
    public static final Color MORADO_OSCURO = new Color(0x2A0E3A);
    public static final Color ROSA = new Color(0xE8458B);
    public static final Color BLANCO = Color.WHITE;
    public static final Color SOMBRA = Color.BLACK;

    private static final String RUTA_FUENTE_TITULOS = "/fuentes/LilitaOne-Regular.ttf";

    private static Font fuenteTitulos;

    private Estilo() {
    }

    /**
     * Fuente de títulos y botones al tamaño indicado.
     */
    public static Font fuenteTitulos(float tamano) {
        if (fuenteTitulos == null) {
            fuenteTitulos = cargarFuente(RUTA_FUENTE_TITULOS);
        }
        return fuenteTitulos.deriveFont(tamano);
    }

    /**
     * Carga una imagen de la carpeta de recursos.
     * Devuelve null si no existe o no se puede leer.
     */
    public static BufferedImage imagen(String ruta) {
        URL url = Estilo.class.getResource(ruta);
        if (url == null) {
            System.err.println("No se encuentra la imagen " + ruta);
            return null;
        }
        try {
            return ImageIO.read(url);
        } catch (IOException e) {
            System.err.println("No se ha podido leer la imagen " + ruta + ": " + e.getMessage());
            return null;
        }
    }

    private static Font cargarFuente(String ruta) {
        try (InputStream entrada = Estilo.class.getResourceAsStream(ruta)) {
            if (entrada != null) {
                return Font.createFont(Font.TRUETYPE_FONT, entrada);
            }
            System.err.println("No se encuentra la fuente " + ruta + ", se usa la de por defecto");
        } catch (FontFormatException | IOException e) {
            System.err.println("No se ha podido cargar la fuente " + ruta + ": " + e.getMessage());
        }
        return new Font(Font.SANS_SERIF, Font.BOLD, 12);
    }
}
