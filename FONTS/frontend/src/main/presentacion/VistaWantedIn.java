package presentacion;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Pantalla "WantedIn": los candidatos que se pueden fichar en este momento.
 * Muestra una tarjeta por candidato con su especialidad y su precio, un filtro
 * por especialidad y la caja del Don. El botón FICHAR lo contrata si hay dinero.
 *
 * @author Pol
 */
public class VistaWantedIn extends JPanel {

    private static final String[] ESPECIALIDADES = {
            "Todas", "Conductor", "Asalto", "Hacker", "Cerrajero", "Negociador"
    };
    private static final Color[] COLORES_CABECERA = {
            Estilo.SELECCION, new Color(0x3B2A6B), new Color(0x1F4A55), new Color(0x5A3A1E)
    };
    private static final int ANCHO_TARJETA = 248;
    private static final int SEPARACION_TARJETAS = 16;

    private final CtrlPresentacion iCtrlPresentacion;

    private final JLabel labelTitulo = new JLabel("WANTEDIN");
    private final JLabel labelCaja = new JLabel();
    private final JButton botonVolver = new JButton("VOLVER");

    private final JPanel panelContenido = new JPanel(null);
    private final JComboBox<String> comboEspecialidad = new JComboBox<>(ESPECIALIDADES);
    private final JLabel labelNumCandidatos = new JLabel();
    private final JPanel panelTarjetas = new JPanel(null);

    /**
     * Crea la pantalla y coloca todos sus componentes.
     *
     * @param pCtrlPresentacion controlador de presentación, al que la vista pide todos los datos
     */
    public VistaWantedIn(CtrlPresentacion pCtrlPresentacion) {
        iCtrlPresentacion = pCtrlPresentacion;
        inicializarComponentes();
    }

    /** Configura el diseño visual, el filtro de especialidad, el panel de tarjetas de candidatos, los botones y los eventos de la pantalla. */
    private void inicializarComponentes() {
        setLayout(null);
        setBackground(Estilo.MORADO_OSCURO);

        labelTitulo.setFont(Estilo.fuenteTitulos(38f));
        labelTitulo.setForeground(Estilo.BLANCO);
        labelTitulo.setBounds(24, 16, 440, 60);
        add(labelTitulo);

        labelCaja.setFont(Estilo.fuenteTitulos(24f));
        labelCaja.setForeground(Estilo.VERDE);
        labelCaja.setBounds(480, 24, 240, 44);
        add(labelCaja);

        Estilo.aplicarEstiloBoton(botonVolver, Estilo.MORADO_OSCURO, Estilo.ROSA, 16f);
        botonVolver.setBounds(956, 24, 140, 44);
        add(botonVolver);

        panelContenido.setBackground(Estilo.PANEL);
        panelContenido.setBorder(BorderFactory.createLineBorder(Estilo.BORDE_PANEL, 1));
        panelContenido.setBounds(24, 92, 1072, 514);
        add(panelContenido);

        JLabel labelEspecialidad = new JLabel("Especialidad");
        labelEspecialidad.setFont(Estilo.fuenteTexto(Font.PLAIN, 14));
        labelEspecialidad.setForeground(Estilo.LAVANDA);
        labelEspecialidad.setBounds(16, 18, 84, 28);
        panelContenido.add(labelEspecialidad);

        comboEspecialidad.setFont(Estilo.fuenteTexto(Font.PLAIN, 13));
        Estilo.aplicarColoresSelector(comboEspecialidad, Estilo.PANEL);
        comboEspecialidad.setBounds(106, 16, 132, 32);
        panelContenido.add(comboEspecialidad);

        labelNumCandidatos.setFont(Estilo.fuenteTexto(Font.PLAIN, 13));
        labelNumCandidatos.setForeground(Estilo.LAVANDA);
        labelNumCandidatos.setHorizontalAlignment(SwingConstants.RIGHT);
        labelNumCandidatos.setBounds(456, 18, 600, 28);
        panelContenido.add(labelNumCandidatos);

        panelTarjetas.setOpaque(false);
        panelTarjetas.setBounds(16, 60, 1040, 438);
        panelContenido.add(panelTarjetas);

        botonVolver.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                actionPerformed_botonVolver(event);
            }
        });
        comboEspecialidad.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                actionPerformed_comboEspecialidad(event);
            }
        });
    }

    /**
     * Vuelve a pedir los candidatos en oferta y la caja del Don y redibuja las tarjetas.
     */
    public void actualizar() {
        actualizarCaja();

        List<String[]> candidatos;
        try {
            String especialidad = (String) comboEspecialidad.getSelectedItem();
            if ("Todas".equals(especialidad)) {
                candidatos = iCtrlPresentacion.listarEnOferta();
            } else {
                candidatos = iCtrlPresentacion.listarEnOfertaEspecialidad(especialidad.toUpperCase(Locale.ROOT));
            }
        } catch (RuntimeException e) {
            mostrarError("No se ha podido cargar la oferta", e.getMessage());
            return;
        }

        panelTarjetas.removeAll();
        int numTarjetas = Math.min(candidatos.size(), COLORES_CABECERA.length);
        for (int i = 0; i < numTarjetas; i++) {
            JPanel tarjeta = crearTarjeta(candidatos.get(i), COLORES_CABECERA[i]);
            tarjeta.setBounds(i * (ANCHO_TARJETA + SEPARACION_TARJETAS), 0, ANCHO_TARJETA, 438);
            panelTarjetas.add(tarjeta);
        }
        if (candidatos.isEmpty()) {
            JLabel labelVacio = new JLabel("No hay nadie en oferta ahora mismo. Vuelve cuando se renueve.");
            labelVacio.setFont(Estilo.fuenteTexto(Font.PLAIN, 15));
            labelVacio.setForeground(Estilo.LAVANDA);
            labelVacio.setHorizontalAlignment(SwingConstants.CENTER);
            labelVacio.setBounds(0, 180, 1040, 30);
            panelTarjetas.add(labelVacio);
        }
        panelTarjetas.revalidate();
        panelTarjetas.repaint();

        int total = candidatos.size();
        labelNumCandidatos.setText(total + (total == 1 ? " candidato" : " candidatos")
                + " en oferta · la oferta cambia cada 24 h de juego");
    }


    /** Vuelve a la pantalla principal al pulsar el botón de volver. */
    private void actionPerformed_botonVolver(ActionEvent event) {
        iCtrlPresentacion.mostrarPantalla(VistaPrincipal.PANTALLA_INICIO);
    }

    /** Recarga los candidatos al cambiar el filtro de especialidad. */
    private void actionPerformed_comboEspecialidad(ActionEvent event) {
        actualizar();
    }

    /** Pide confirmación y ficha al candidato indicado con la caja del Don; avisa si no hay dinero suficiente. */
    private void actionPerformed_botonFichar(ActionEvent event, String nombreCandidato, String precio) {
        int opcion = JOptionPane.showConfirmDialog(this,
                "¿Fichar a " + nombreCandidato + " por " + precio + "?",
                "Fichar", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (iCtrlPresentacion.fichar(nombreCandidato)) {
                JOptionPane.showMessageDialog(this, nombreCandidato + " ya es de la banda.",
                        "Fichado", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "No te llega el dinero. En la caja hay " + formatearDinero(iCtrlPresentacion.consultarCaja()) + ".",
                        "No te llega el dinero", JOptionPane.WARNING_MESSAGE);
            }
        } catch (RuntimeException e) {
            mostrarError("No se ha podido fichar", e.getMessage());
        }
        actualizar();
    }


    /** Crea la tarjeta de un candidato con su avatar, sus datos, su precio y el botón para ficharlo. */
    private JPanel crearTarjeta(String[] candidato, Color colorCabecera) {
        final String nombre = candidato[0];
        String apodo = candidato[1];
        final String precio = formatearDinero(Long.parseLong(candidato[3]));

        JPanel tarjeta = new JPanel(null);
        tarjeta.setBackground(Estilo.AVISO_NEUTRO_FONDO);
        tarjeta.setBorder(BorderFactory.createLineBorder(Estilo.BORDE_PANEL, 1));

        JLabel etiquetaHeist = new JLabel("#OpenToHeist");
        etiquetaHeist.setOpaque(true);
        etiquetaHeist.setBackground(Estilo.PANEL);
        etiquetaHeist.setForeground(Estilo.TEXTO);
        etiquetaHeist.setFont(Estilo.fuenteTexto(Font.PLAIN, 11));
        etiquetaHeist.setHorizontalAlignment(SwingConstants.CENTER);
        etiquetaHeist.setBounds(ANCHO_TARJETA - 100, 9, 90, 18);
        tarjeta.add(etiquetaHeist);

        PanelAvatar avatar = new PanelAvatar(iniciales(nombre));
        avatar.setBounds(18, 30, 84, 84);
        tarjeta.add(avatar);

        JPanel cabecera = new JPanel();
        cabecera.setBackground(colorCabecera);
        cabecera.setBounds(1, 1, ANCHO_TARJETA - 2, 70);
        tarjeta.add(cabecera);

        JLabel labelNombre = new JLabel(nombre);
        labelNombre.setFont(Estilo.fuenteTitulos(22f));
        labelNombre.setForeground(Estilo.BLANCO);
        labelNombre.setBounds(18, 124, ANCHO_TARJETA - 30, 30);
        tarjeta.add(labelNombre);

        JLabel labelApodo = new JLabel(apodo.isEmpty() ? "" : "«" + apodo + "»");
        labelApodo.setFont(Estilo.fuenteTexto(Font.PLAIN, 14));
        labelApodo.setForeground(Estilo.TEXTO);
        labelApodo.setBounds(18, 154, ANCHO_TARJETA - 30, 20);
        tarjeta.add(labelApodo);

        JLabel chipEspecialidad = new JLabel(capitalizar(candidato[2]));
        chipEspecialidad.setOpaque(true);
        chipEspecialidad.setBackground(Estilo.LAVANDA);
        chipEspecialidad.setForeground(Estilo.MORADO_OSCURO);
        chipEspecialidad.setFont(Estilo.fuenteTexto(Font.BOLD, 12));
        chipEspecialidad.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
        chipEspecialidad.setBounds(18, 182, chipEspecialidad.getPreferredSize().width, 22);
        tarjeta.add(chipEspecialidad);

        JLabel labelTituloPrecio = new JLabel("Precio de fichaje");
        labelTituloPrecio.setFont(Estilo.fuenteTexto(Font.PLAIN, 12));
        labelTituloPrecio.setForeground(Estilo.LAVANDA);
        labelTituloPrecio.setBounds(18, 310, ANCHO_TARJETA - 30, 16);
        tarjeta.add(labelTituloPrecio);

        JLabel labelPrecio = new JLabel(precio);
        labelPrecio.setFont(Estilo.fuenteTitulos(26f));
        labelPrecio.setForeground(Estilo.VERDE);
        labelPrecio.setBounds(18, 328, ANCHO_TARJETA - 30, 34);
        tarjeta.add(labelPrecio);

        JButton botonFichar = new JButton("FICHAR");
        Estilo.aplicarEstiloBoton(botonFichar, Estilo.ROSA, Estilo.ROSA_OSCURO, 17f);
        botonFichar.setBounds(18, 376, ANCHO_TARJETA - 36, 44);
        botonFichar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                actionPerformed_botonFichar(event, nombre, precio);
            }
        });
        tarjeta.add(botonFichar);

        return tarjeta;
    }

    /** Panel circular que dibuja las iniciales de un candidato como avatar de su tarjeta. */
    private static class PanelAvatar extends JPanel {
        private final String iniciales;

        /** Crea el avatar con las iniciales indicadas. */
        PanelAvatar(String pIniciales) {
            iniciales = pIniciales;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int diametro = Math.min(getWidth(), getHeight()) - 4;
            g2.setColor(Estilo.MORADO_OSCURO);
            g2.fillOval(2, 2, diametro, diametro);
            g2.setColor(Estilo.BLANCO);
            g2.setStroke(new BasicStroke(3f));
            g2.drawOval(2, 2, diametro, diametro);

            g2.setFont(Estilo.fuenteTitulos(30f));
            FontMetrics medidas = g2.getFontMetrics();
            int x = 2 + (diametro - medidas.stringWidth(iniciales)) / 2;
            int y = 2 + (diametro - medidas.getHeight()) / 2 + medidas.getAscent();
            g2.drawString(iniciales, x, y);
            g2.dispose();
        }
    }


    /** Muestra el dinero actual de la caja del Don en la cabecera. */
    private void actualizarCaja() {
        try {
            labelCaja.setText(formatearDinero(iCtrlPresentacion.consultarCaja()));
        } catch (RuntimeException e) {
            labelCaja.setText("");
        }
    }

    /** Devuelve las iniciales (como máximo dos) de un nombre. */
    private static String iniciales(String nombre) {
        String[] palabras = nombre.trim().split("\\s+");
        StringBuilder resultado = new StringBuilder();
        for (int i = 0; i < palabras.length && resultado.length() < 2; i++) {
            if (!palabras[i].isEmpty()) {
                resultado.append(Character.toUpperCase(palabras[i].charAt(0)));
            }
        }
        return resultado.toString();
    }

    /** Devuelve el texto con la primera letra en mayúscula y el resto en minúscula. */
    private static String capitalizar(String texto) {
        if (texto == null || texto.isEmpty()) {
            return "";
        }
        return texto.substring(0, 1).toUpperCase(Locale.ROOT) + texto.substring(1).toLowerCase(Locale.ROOT);
    }

    /** Da formato de dinero a una cantidad. */
    private static String formatearDinero(long cantidad) {
        return String.format(Locale.forLanguageTag("es-ES"), "$%,d", cantidad);
    }

    /** Muestra un cuadro de diálogo de error con el título y el mensaje indicados. */
    private void mostrarError(String titulo, String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, titulo, JOptionPane.ERROR_MESSAGE);
    }
}
