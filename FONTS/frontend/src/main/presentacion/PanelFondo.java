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

//Se hace aparte porque lo utilizan varias vistas
public class PanelFondo extends JPanel {

    private BufferedImage fondo;

    public PanelFondo(String rutaImagen) {
        fondo = Estilo.imagen(rutaImagen);
        setLayout(null);
        setPreferredSize(new Dimension(Estilo.ANCHO, Estilo.ALTO));
        setBackground(Estilo.MORADO_OSCURO);
    }

    //Lo usa el panel principal para cambiar la imagen según la hora
    public void cambiarFondo(BufferedImage nuevoFondo) {
        fondo = nuevoFondo;
        repaint();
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
