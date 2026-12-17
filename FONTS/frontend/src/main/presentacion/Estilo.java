package presentacion;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.Locale;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * Datos que se comparten en todos los ficheros de presentacion
 * @author Noa
 */
public final class Estilo {

    public static final int ANCHO = 1120;
    public static final int ALTO = 630;

    //Paleta
    public static final Color MORADO_OSCURO = new Color(0x2A0E3A);
    public static final Color ROSA = new Color(0xE8458B);
    public static final Color ROSA_OSCURO = new Color(0xC9306F);
    public static final Color BLANCO = Color.WHITE;
    public static final Color SOMBRA = Color.BLACK;

    //Paneles y tablas
    public static final Color PANEL = new Color(0x1E0A2B);
    public static final Color BORDE_PANEL = new Color(0x6B5A80);
    public static final Color TEXTO = new Color(0xECE6F5);
    public static final Color LAVANDA = new Color(0xB9A3E3);
    public static final Color NARANJA = new Color(0xF2B37E);
    public static final Color VERDE = new Color(0x7CDB8A);
    public static final Color LINEA_TABLA = new Color(0x3A2550);
    public static final Color SELECCION = new Color(0x6B2A57);

    //Avisos
    public static final Color AVISO_OK_FONDO = new Color(0x24402A);
    public static final Color AVISO_OK_TEXTO = new Color(0xA8E29A);
    public static final Color AVISO_FONDO = new Color(0x4A3220);
    public static final Color AVISO_TEXTO = new Color(0xF7C79A);
    public static final Color AVISO_NEUTRO_FONDO = new Color(0x2E1A3D);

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

    public static Font fuenteTexto(int estilo, int tamano) {
        return new Font(Font.SANS_SERIF, estilo, tamano);
    }

    /**
     *Para que todos los botones tengan el mismo estilo
     */
    public static void aplicarEstiloBoton(JButton boton, Color colorNormal, Color colorEncima, float tamanoLetra) {
        boton.setFont(fuenteTitulos(tamanoLetra));
        boton.setForeground(BLANCO);
        boton.setBackground(colorNormal);
        boton.setOpaque(true); //para Mac
        boton.setBorder(BorderFactory.createLineBorder(BLANCO, 2));
        boton.setFocusPainted(false);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        //Cambia de color al pasar el raton por encima
        boton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent event) {
                boton.setBackground(colorEncima);
            }

            @Override
            public void mouseExited(MouseEvent event) {
                boton.setBackground(colorNormal);
            }
        });
    }

    /**
     * Modelo de tabla de solo lectura con las columnas indicadas.
     */
    public static DefaultTableModel crearModelo(String... columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
    }

    /**
     * Para que todas las tablas tengan el mismo estilo.
     * Los anchos se aplican a las columnas en orden.
     */
    public static void configurarTabla(JTable tabla, int... anchos) {
        tabla.setFont(fuenteTexto(Font.PLAIN, 13));
        tabla.setRowHeight(26);
        tabla.setBackground(PANEL);
        tabla.setForeground(TEXTO);
        tabla.setGridColor(LINEA_TABLA);
        tabla.setSelectionBackground(SELECCION);
        tabla.setSelectionForeground(BLANCO);
        tabla.setFillsViewportHeight(true);
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.getTableHeader().setFont(fuenteTexto(Font.BOLD, 12));
        tabla.getTableHeader().setBackground(PANEL);
        tabla.getTableHeader().setForeground(LAVANDA);
        for (int i = 0; i < anchos.length; i++) {
            tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }
    }

    /**
     * Dinero con puntos de miles: 1250000 -> "$1.250.000".
     */
    public static String formatearDinero(long cantidad) {
        return String.format(Locale.forLanguageTag("es-ES"), "$%,d", cantidad);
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
