package presentacion;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * Pantalla "Ronda automática". PROPONER RONDA pide al dominio la propuesta
 * del algoritmo genético y la muestra en una tabla (misión, probabilidad de
 * éxito, beneficio esperado y equipo), junto con las misiones excluidas y el
 * beneficio total. CONFIRMAR RONDA la ejecuta y avisa de las misiones que se
 * han tenido que saltar; DESCARTAR la borra sin ejecutar nada.
 *
 * @author Pol
 */
public class VistaRondaAutomatica extends JPanel {

    private static final Pattern PATRON_EQUIPO = Pattern.compile("([A-Z_]+)\\[([^\\]]*)\\]");

    private static final String TEXTO_INICIAL =
            "Pulsa PROPONER RONDA y el Don buscará la mejor combinación de golpes con la gente libre.";
    private static final String TEXTO_SIN_PROPUESTA = "Ninguna combinación es rentable ahora mismo.";

    private final CtrlPresentacion iCtrlPresentacion;

    private final JLabel labelTitulo = new JLabel("RONDA AUTOMÁTICA");
    private final JLabel labelCaja = new JLabel();
    private final JButton botonProponer = new JButton("PROPONER RONDA");
    private final JButton botonVolver = new JButton("VOLVER");

    private final JPanel panelContenido = new JPanel(null);
    private final JLabel labelBeneficio = new JLabel("—");
    private final DefaultTableModel modeloPropuesta =
            Estilo.crearModelo("Misión", "Éxito", "Beneficio esp.", "Equipo");
    private final JTable tablaPropuesta = new JTable(modeloPropuesta);
    private final JScrollPane scrollPropuesta = new JScrollPane(tablaPropuesta);
    private final JLabel labelSinPropuesta = new JLabel();
    private final JLabel labelExcluidas = new JLabel();

    private final JButton botonConfirmar = new JButton("CONFIRMAR RONDA");
    private final JButton botonDescartar = new JButton("DESCARTAR");

    /**
     * Crea la pantalla y coloca todos sus componentes.
     *
     * @param pCtrlPresentacion controlador de presentación, al que la vista pide todos los datos
     */
    public VistaRondaAutomatica(CtrlPresentacion pCtrlPresentacion) {
        iCtrlPresentacion = pCtrlPresentacion;
        inicializarComponentes();
    }

    /** Configura el diseño visual, la tabla de la propuesta, los resúmenes, los botones y los eventos de la pantalla. */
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

        Estilo.aplicarEstiloBoton(botonProponer, Estilo.ROSA, Estilo.ROSA_OSCURO, 16f);
        botonProponer.setBounds(740, 24, 200, 44);
        add(botonProponer);

        Estilo.aplicarEstiloBoton(botonVolver, Estilo.MORADO_OSCURO, Estilo.ROSA, 16f);
        botonVolver.setBounds(956, 24, 140, 44);
        add(botonVolver);

        panelContenido.setBackground(Estilo.PANEL);
        panelContenido.setBorder(BorderFactory.createLineBorder(Estilo.BORDE_PANEL, 1));
        panelContenido.setBounds(24, 92, 1072, 514);
        add(panelContenido);

        JLabel labelPropuesta = new JLabel("PROPUESTA DEL DON");
        labelPropuesta.setFont(Estilo.fuenteTitulos(20f));
        labelPropuesta.setForeground(Estilo.BLANCO);
        labelPropuesta.setBounds(16, 26, 600, 26);
        panelContenido.add(labelPropuesta);

        JLabel labelExplicacion = new JLabel(
                "Golpes a la vez con los secuaces libres, buscando el máximo beneficio esperado. Nadie va a dos golpes.");
        labelExplicacion.setFont(Estilo.fuenteTexto(Font.PLAIN, 12));
        labelExplicacion.setForeground(Estilo.LAVANDA);
        labelExplicacion.setBounds(16, 52, 800, 18);
        panelContenido.add(labelExplicacion);

        JPanel cajaBeneficio = new JPanel(null);
        cajaBeneficio.setBackground(Estilo.PANEL);
        cajaBeneficio.setBorder(BorderFactory.createLineBorder(Estilo.BORDE_PANEL, 1));
        cajaBeneficio.setBounds(880, 16, 176, 58);
        panelContenido.add(cajaBeneficio);

        JLabel labelTituloBeneficio = new JLabel("Beneficio esperado");
        labelTituloBeneficio.setFont(Estilo.fuenteTexto(Font.PLAIN, 12));
        labelTituloBeneficio.setForeground(Estilo.LAVANDA);
        labelTituloBeneficio.setHorizontalAlignment(SwingConstants.RIGHT);
        labelTituloBeneficio.setBounds(10, 6, 154, 18);
        cajaBeneficio.add(labelTituloBeneficio);

        labelBeneficio.setFont(Estilo.fuenteTexto(Font.BOLD, 20));
        labelBeneficio.setForeground(Estilo.VERDE);
        labelBeneficio.setHorizontalAlignment(SwingConstants.RIGHT);
        labelBeneficio.setBounds(10, 24, 154, 28);
        cajaBeneficio.add(labelBeneficio);

        Estilo.configurarTabla(tablaPropuesta, 250, 80, 130, 580);
        tablaPropuesta.setRowHeight(36);
        tablaPropuesta.setShowVerticalLines(false);
        tablaPropuesta.setIntercellSpacing(new Dimension(0, 1));
        tablaPropuesta.setRowSelectionAllowed(false);
        tablaPropuesta.setDefaultRenderer(Object.class, new RendererPropuesta());

        scrollPropuesta.setBorder(BorderFactory.createLineBorder(Estilo.BORDE_PANEL, 1));
        scrollPropuesta.getViewport().setBackground(Estilo.PANEL);
        scrollPropuesta.setBounds(16, 86, 1040, 168);
        panelContenido.add(scrollPropuesta);

        labelSinPropuesta.setFont(Estilo.fuenteTexto(Font.PLAIN, 14));
        labelSinPropuesta.setForeground(Estilo.LAVANDA);
        labelSinPropuesta.setHorizontalAlignment(SwingConstants.CENTER);
        labelSinPropuesta.setBorder(BorderFactory.createLineBorder(Estilo.BORDE_PANEL, 1));
        labelSinPropuesta.setBounds(16, 86, 1040, 168);
        panelContenido.add(labelSinPropuesta);

        JPanel panelExcluidas = new JPanel(null);
        panelExcluidas.setBackground(Estilo.AVISO_NEUTRO_FONDO);
        panelExcluidas.setBorder(BorderFactory.createLineBorder(Estilo.BORDE_PANEL, 1));
        panelExcluidas.setBounds(16, 268, 722, 230);
        panelContenido.add(panelExcluidas);

        JLabel labelTituloExcluidas = new JLabel("SE QUEDAN FUERA");
        labelTituloExcluidas.setFont(Estilo.fuenteTitulos(18f));
        labelTituloExcluidas.setForeground(Estilo.BLANCO);
        labelTituloExcluidas.setBounds(16, 12, 400, 24);
        panelExcluidas.add(labelTituloExcluidas);

        labelExcluidas.setFont(Estilo.fuenteTexto(Font.PLAIN, 13));
        labelExcluidas.setForeground(Estilo.TEXTO);
        labelExcluidas.setVerticalAlignment(SwingConstants.TOP);
        JScrollPane scrollExcluidas = new JScrollPane(labelExcluidas);
        scrollExcluidas.setBorder(BorderFactory.createEmptyBorder());
        scrollExcluidas.getViewport().setBackground(Estilo.AVISO_NEUTRO_FONDO);
        scrollExcluidas.setBounds(16, 44, 690, 172);
        panelExcluidas.add(scrollExcluidas);

        JLabel labelNota = new JLabel(
                "<html>Al confirmar se compra el material que falte y empiezan todos a la vez.</html>");
        labelNota.setFont(Estilo.fuenteTexto(Font.PLAIN, 12));
        labelNota.setForeground(Estilo.LAVANDA);
        labelNota.setBounds(754, 362, 302, 34);
        panelContenido.add(labelNota);

        Estilo.aplicarEstiloBoton(botonConfirmar, Estilo.ROSA, Estilo.ROSA_OSCURO, 18f);
        botonConfirmar.setBounds(754, 402, 302, 48);
        panelContenido.add(botonConfirmar);

        Estilo.aplicarEstiloBoton(botonDescartar, Estilo.MORADO_OSCURO, Estilo.ROSA, 15f);
        botonDescartar.setBounds(754, 458, 302, 40);
        panelContenido.add(botonDescartar);

        vaciar();

        botonProponer.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                actionPerformed_botonProponer(event);
            }
        });
        botonVolver.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                actionPerformed_botonVolver(event);
            }
        });
        botonConfirmar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                actionPerformed_botonConfirmar(event);
            }
        });
        botonDescartar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                actionPerformed_botonDescartar(event);
            }
        });
    }

    /**
     * Deja la pantalla sin propuesta y refresca la caja del Don.
     */
    public void actualizar() {
        actualizarCaja();
        vaciar();
    }


    /** Vuelve a la pantalla principal al pulsar el botón de volver. */
    private void actionPerformed_botonVolver(ActionEvent event) {
        iCtrlPresentacion.mostrarPantalla(VistaPrincipal.PANTALLA_INICIO);
    }

    /** Pide al sistema una propuesta de ronda automática y muestra las misiones elegidas, su beneficio total y las que se quedan fuera. */
    private void actionPerformed_botonProponer(ActionEvent event) {
        List<String[]> propuesta;
        List<String> excluidas;
        try {
            propuesta = iCtrlPresentacion.proponerEjecucionAutomatica();
            excluidas = iCtrlPresentacion.consultarExcluidasPropuesta();
        } catch (RuntimeException e) {
            mostrarError("No se ha podido preparar la ronda", e.getMessage());
            return;
        }

        modeloPropuesta.setRowCount(0);
        long beneficioTotal = 0;
        for (String[] fila : propuesta) {
            long beneficio = Math.round(Double.parseDouble(fila[2]));
            beneficioTotal += beneficio;
            modeloPropuesta.addRow(new Object[] {
                    fila[0],
                    Math.round(Double.parseDouble(fila[1])) + "%",
                    formatearDinero(beneficio),
                    formatearEquipo(fila[3])
            });
        }

        boolean hayPropuesta = !propuesta.isEmpty();
        scrollPropuesta.setVisible(hayPropuesta);
        labelSinPropuesta.setVisible(!hayPropuesta);
        labelSinPropuesta.setText(TEXTO_SIN_PROPUESTA);
        labelBeneficio.setText(hayPropuesta ? formatearDinero(beneficioTotal) : "—");
        labelExcluidas.setText(formatearExcluidas(excluidas));

        activarBoton(botonConfirmar, hayPropuesta, Estilo.ROSA);
        activarBoton(botonDescartar, true, Estilo.MORADO_OSCURO);
    }

    /** Pide confirmación, lanza la ronda propuesta y avisa de los golpes que no se han podido lanzar. */
    private void actionPerformed_botonConfirmar(ActionEvent event) {
        int numGolpes = modeloPropuesta.getRowCount();
        int opcion = JOptionPane.showConfirmDialog(this,
                "Se van a lanzar " + numGolpes + " golpes a la vez.\n"
                        + "Si falta material, se comprará con la caja. ¿Adelante?",
                "Confirmar ronda", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }

        List<String> avisos;
        try {
            avisos = iCtrlPresentacion.confirmarEjecucionAutomatica();
        } catch (RuntimeException e) {
            mostrarError("No se ha podido lanzar la ronda", e.getMessage());
            return;
        }

        int lanzados = numGolpes - avisos.size();
        if (avisos.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ronda en marcha: " + lanzados + " golpes.",
                    "Ronda en marcha", JOptionPane.INFORMATION_MESSAGE);
        } else {
            StringBuilder mensaje = new StringBuilder();
            mensaje.append("Se han lanzado ").append(lanzados).append(" de ").append(numGolpes)
                    .append(" golpes. Estos se han quedado fuera:\n");
            for (String aviso : avisos) {
                mensaje.append("- ").append(aviso).append("\n");
            }
            JOptionPane.showMessageDialog(this, mensaje.toString(),
                    "Ronda en marcha con avisos", JOptionPane.WARNING_MESSAGE);
        }
        actualizar();
    }

    /** Descarta la propuesta actual y vacía la pantalla. */
    private void actionPerformed_botonDescartar(ActionEvent event) {
        vaciar();
    }


    /** Vacía la tabla y los resúmenes de la propuesta y desactiva los botones de confirmar y descartar. */
    private void vaciar() {
        modeloPropuesta.setRowCount(0);
        scrollPropuesta.setVisible(false);
        labelSinPropuesta.setVisible(true);
        labelSinPropuesta.setText(TEXTO_INICIAL);
        labelBeneficio.setText("—");
        labelExcluidas.setText("<html><font color='" + aHex(Estilo.LAVANDA) + "'>Nada todavía.</font></html>");
        activarBoton(botonConfirmar, false, Estilo.ROSA);
        activarBoton(botonDescartar, false, Estilo.MORADO_OSCURO);
    }

    /** Muestra el dinero actual de la caja del Don en la cabecera. */
    private void actualizarCaja() {
        try {
            labelCaja.setText(formatearDinero(iCtrlPresentacion.consultarCaja()));
        } catch (RuntimeException e) {
            labelCaja.setText("");
        }
    }

    /** Habilita o deshabilita un botón y ajusta sus colores según si está activo. */
    private static void activarBoton(JButton boton, boolean activo, Color colorNormal) {
        boton.setEnabled(activo);
        boton.setBackground(activo ? colorNormal : Estilo.AVISO_NEUTRO_FONDO);
        boton.setForeground(activo ? Estilo.BLANCO : Estilo.BORDE_PANEL);
    }

    /** Renderer de la tabla de la propuesta que añade márgenes, alinea los números a la derecha y pinta el beneficio en verde. */
    private class RendererPropuesta extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean seleccionada,
                                                       boolean conFoco, int fila, int columna) {
            super.getTableCellRendererComponent(tabla, valor, false, false, fila, columna);
            setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
            setFont(Estilo.fuenteTexto(Font.PLAIN, 13));
            setForeground(columna == 2 ? Estilo.VERDE : Estilo.TEXTO);
            setHorizontalAlignment(columna == 1 || columna == 2 ? SwingConstants.RIGHT : SwingConstants.LEFT);
            return this;
        }
    }


    /** Convierte el equipo de una misión recibido del dominio en un texto legible con cada rol y sus secuaces. */
    private static String formatearEquipo(String equipo) {
        StringBuilder resultado = new StringBuilder();
        Matcher matcher = PATRON_EQUIPO.matcher(equipo);
        while (matcher.find()) {
            String rol = capitalizar(matcher.group(1));
            StringBuilder nombres = new StringBuilder();
            for (String secuaz : matcher.group(2).split(", ")) {
                int espacio = secuaz.indexOf(' ');
                String nombre = espacio >= 0 ? secuaz.substring(espacio + 1) : secuaz;
                if (nombres.length() > 0) {
                    nombres.append(", ");
                }
                nombres.append(nombre);
            }
            if (resultado.length() > 0) {
                resultado.append(" · ");
            }
            resultado.append(rol).append(": ").append(nombres);
        }
        return resultado.length() > 0 ? resultado.toString() : equipo;
    }

    /** Construye el texto HTML con las misiones que se quedan fuera de la ronda y el motivo de cada una. */
    private static String formatearExcluidas(List<String> excluidas) {
        if (excluidas.isEmpty()) {
            return "<html><font color='" + aHex(Estilo.LAVANDA) + "'>No se queda fuera ninguna misión.</font></html>";
        }
        StringBuilder html = new StringBuilder("<html>");
        for (String linea : excluidas) {
            int separador = linea.indexOf(": ");
            String nombre = separador >= 0 ? linea.substring(0, separador) : linea;
            String motivo = separador >= 0 ? linea.substring(separador + 2) : "";
            html.append(escaparHtml(nombre));
            if (!motivo.isEmpty()) {
                html.append(" <font color='").append(aHex(Estilo.NARANJA)).append("'>· ").append(escaparHtml(motivo)).append("</font>");
            }
            html.append("<br><br>");
        }
        return html.append("</html>").toString();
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

    /** Convierte un color a su código hexadecimal para usarlo en textos HTML. */
    private static String aHex(Color color) {
        return String.format("#%06X", color.getRGB() & 0xFFFFFF);
    }

    /** Escapa los caracteres especiales de HTML de un texto. */
    private static String escaparHtml(String texto) {
        return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    /** Muestra un cuadro de diálogo de error con el título y el mensaje indicados. */
    private void mostrarError(String titulo, String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, titulo, JOptionPane.ERROR_MESSAGE);
    }
}
