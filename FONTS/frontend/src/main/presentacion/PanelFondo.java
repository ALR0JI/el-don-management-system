package presentacion;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import javax.swing.JPanel;

/**
 * Panel base del que heredan VistaTitulo, VistaImportar y VistaPanelInicio, que son las pantallas que tienen
 * una imagen de fondo. Dibuja una imagen de fondo ajustada al tamaño de la ventana y permite colocar los
 * componentes en posiciones fijas encima de ella.
 *
 * @author Noa
 */
public class PanelFondo extends JPanel {

    private BufferedImage fondo;

    /**
     * Crea el panel con la imagen de fondo indicada y el tamaño de la ventana.
     *
     * @param rutaImagen ruta del recurso de la imagen de fondo
     */
    public PanelFondo(String rutaImagen) {
        fondo = Estilo.imagen(rutaImagen);
        setLayout(null);
        setPreferredSize(new Dimension(Estilo.ANCHO, Estilo.ALTO));
        setBackground(Estilo.MORADO_OSCURO);
    }

    /**
     * Cambia la imagen de fondo y vuelve a dibujar el panel. Lo usa VistaPanelInicio para cambiar la imagen según la hora.
     *
     * @param nuevoFondo nueva imagen de fondo
     */
    public void cambiarFondo(BufferedImage nuevoFondo) {
        fondo = nuevoFondo;
        repaint();
    }

    /** Dibuja la imagen de fondo escalada al tamaño actual del panel. */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (fondo != null) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2.drawImage(fondo, 0, 0, getWidth(), getHeight(), null);
            g2.dispose();
        }
    }
}
