package presentacion;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import javax.swing.JPanel;

/**
 *
 * @author Noa
 */

//Se hace aparte porque lo utilizan todas las vistas
public class PanelFondo extends JPanel {

    private final BufferedImage fondo;

    public PanelFondo(String rutaImagen) {
        fondo = Estilo.imagen(rutaImagen);
        setLayout(null);
        setPreferredSize(new Dimension(Estilo.ANCHO, Estilo.ALTO));
        setBackground(Estilo.MORADO_OSCURO);
    }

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
