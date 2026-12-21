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
import javax.swing.JComboBox;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * Información visual que comparten los elementos de toda la interfaz, como el tamaño de la ventana, las fuentes,
 * la paleta de colores o el estilo de los botones y las tablas. Sirve principalmente para no repetir código.
 *
 * @author Noa
 */
public final class Estilo {

    /** Ancho del contenido de la ventana en píxeles. */
    public static final int ANCHO = 1120;
    /** Alto del contenido de la ventana en píxeles. */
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
    //En macOS los selectores se pintan con el aspecto del sistema, con fondo claro
    private static final boolean ES_MAC = System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("mac");

    //Avisos
    public static final Color AVISO_OK_FONDO = new Color(0x24402A);
    public static final Color AVISO_OK_TEXTO = new Color(0xA8E29A);
    public static final Color AVISO_FONDO = new Color(0x4A3220);
    public static final Color AVISO_TEXTO = new Color(0xF7C79A);
    public static final Color AVISO_NEUTRO_FONDO = new Color(0x2E1A3D);

    private static final String RUTA_FUENTE_TITULOS = "/fuentes/LilitaOne-Regular.ttf";

    private static Font fuenteTitulos;

    /** Constructora privada. */
    private Estilo() {
    }

    /**
     * Fuente de títulos y botones al tamaño indicado. La fuente se carga la primera vez que se pide.
     *
     * @param tamano tamaño de la fuente en puntos
     * @return fuente de títulos con ese tamaño
     */
    public static Font fuenteTitulos(float tamano) {
        if (fuenteTitulos == null) {
            fuenteTitulos = cargarFuente(RUTA_FUENTE_TITULOS);
        }
        return fuenteTitulos.deriveFont(tamano);
    }

    /**
     * Fuente del texto normal de la interfaz.
     *
     * @param estilo estilo de la fuente ({@link Font#PLAIN}, {@link Font#BOLD}...)
     * @param tamano tamaño de la fuente en puntos
     * @return fuente sans serif con ese estilo y tamaño
     */
    public static Font fuenteTexto(int estilo, int tamano) {
        return new Font(Font.SANS_SERIF, estilo, tamano);
    }

    /**
     * Pone los colores de un selector. En macOS el selector se dibuja claro, así que lleva fondo blanco y
     * texto negro para que se lea tanto el selector como su lista. En el resto de sistemas usa el fondo
     * indicado con el texto claro de la interfaz.
     *
     * @param combo selector al que se le ponen los colores
     * @param fondo color de fondo que se usa fuera de macOS
     */
    public static void aplicarColoresSelector(JComboBox<?> combo, Color fondo) {
        if (ES_MAC) {
            combo.setBackground(BLANCO);
            combo.setForeground(Color.BLACK);
        } else {
            combo.setBackground(fondo);
            combo.setForeground(TEXTO);
        }
    }

    /**
     * Aplica a un botón el estilo común de la interfaz, para que todos los botones se vean igual.
     * El botón cambia de color al pasar el ratón por encima.
     *
     * @param boton botón al que se aplica el estilo
     * @param colorNormal color de fondo normal
     * @param colorEncima color de fondo con el ratón encima
     * @param tamanoLetra tamaño de la letra del botón
     */
    public static void aplicarEstiloBoton(JButton boton, Color colorNormal, Color colorEncima, float tamanoLetra) {
        boton.setFont(fuenteTitulos(tamanoLetra));
        boton.setForeground(BLANCO);
        boton.setBackground(colorNormal);
        boton.setOpaque(true); //para Mac
        boton.setBorder(BorderFactory.createLineBorder(BLANCO, 2));
        boton.setFocusPainted(false);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        //Cambia de color al pasar el raton por encima, solo si esta activo para no pisar el color de desactivado
        boton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent event) {
                if (boton.isEnabled()) {
                    boton.setBackground(colorEncima);
                }
            }

            @Override
            public void mouseExited(MouseEvent event) {
                if (boton.isEnabled()) {
                    boton.setBackground(colorNormal);
                }
            }
        });
    }

    /**
     * Crea un modelo de tabla de solo lectura con las columnas indicadas.
     *
     * @param columnas nombres de las columnas
     * @return modelo de tabla vacío cuyas celdas no se pueden editar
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
     * Aplica a una tabla el estilo común de la interfaz, para que todas las tablas se vean igual.
     *
     * @param tabla tabla a la que se aplica el estilo
     * @param anchos anchos preferidos de las columnas, en orden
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
     * Formatea una cantidad de dinero con el símbolo de dólar y puntos de miles.
     *
     * @param cantidad cantidad de dinero
     * @return texto con la cantidad formateada
     */
    public static String formatearDinero(long cantidad) {
        return String.format(Locale.forLanguageTag("es-ES"), "$%,d", cantidad);
    }

    /**
     * Carga una imagen de la carpeta de recursos.
     *
     * @param ruta ruta del recurso de la imagen
     * @return imagen cargada, o {@code null} si no existe o no se puede leer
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

    /** Carga una fuente TrueType de la carpeta de recursos o devuelve una sans serif en negrita si no se puede cargar. */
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
