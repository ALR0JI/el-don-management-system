package presentacion;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.Locale;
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
 * Pantalla que muestra la estrategia global calculada por el planificador, es decir, 
 * el orden en que conviene ejecutar las misiones según sus dependencias.
 *
 * @author Adrià
 */
public class VistaPlanificacion extends JPanel {

    private final CtrlPresentacion iCtrlPresentacion;

    //cabecera
    private final JLabel labelTitulo = new JLabel("PLANIFICAR");
    private final JButton botonVolver = new JButton("VOLVER");

    //panel principal
    private final JPanel panelContenido = new JPanel(null);
    private final JLabel labelSubtitulo = new JLabel("ORDEN RECOMENDADO");
    private final JLabel labelDescripcion = new JLabel(
            "Respeta las dependencias, si hay varias posibles va primero la de más botín. Las completadas no salen.");

    private final JLabel labelTituloBotin = new JLabel("Botín pendiente");
    private final JLabel labelBotinPendiente = new JLabel("$0");

    //tabla
    private final DefaultTableModel modeloPlanificacion = Estilo.crearModelo(
            "#", "Misión", "Ubicación", "Estado", "Botín", "Fallo", "Duración");
    private final JTable tablaPlanificacion = new JTable(modeloPlanificacion);

    /**
     * Crea la pantalla de planificación e inicializa sus componentes visuales.
     *
     * @param pCtrlPresentacion controlador de la capa de presentación
     */
    public VistaPlanificacion(CtrlPresentacion pCtrlPresentacion) {
        iCtrlPresentacion = pCtrlPresentacion;
        inicializarComponentes();
    }

    /** Configura el diseño visual, la cabecera interna, el resumen del botín pendiente, la tabla y los eventos de la pantalla. */
    private void inicializarComponentes() {
        setLayout(null);
        setBackground(Estilo.MORADO_OSCURO);

        //cabecera
        labelTitulo.setFont(Estilo.fuenteTitulos(38f));
        labelTitulo.setForeground(Estilo.BLANCO);
        labelTitulo.setBounds(24, 16, 600, 60);
        add(labelTitulo);

        Estilo.aplicarEstiloBoton(botonVolver, Estilo.MORADO_OSCURO, Estilo.ROSA, 16f);
        botonVolver.setBounds(956, 24, 140, 44);
        add(botonVolver);

        //panel contenedor
        panelContenido.setBackground(Estilo.PANEL);
        panelContenido.setBorder(BorderFactory.createLineBorder(Estilo.BORDE_PANEL, 1));
        panelContenido.setBounds(24, 92, 1072, 514);
        add(panelContenido);

        //cabecera interna
        labelSubtitulo.setFont(Estilo.fuenteTitulos(22f));
        labelSubtitulo.setForeground(Estilo.BLANCO);
        labelSubtitulo.setBounds(18, 14, 700, 28);
        panelContenido.add(labelSubtitulo);

        labelDescripcion.setFont(Estilo.fuenteTexto(Font.PLAIN, 13));
        labelDescripcion.setForeground(Estilo.LAVANDA);
        labelDescripcion.setBounds(18, 44, 760, 22);
        panelContenido.add(labelDescripcion);

        labelTituloBotin.setFont(Estilo.fuenteTexto(Font.PLAIN, 12));
        labelTituloBotin.setForeground(Estilo.LAVANDA);
        labelTituloBotin.setHorizontalAlignment(SwingConstants.RIGHT);
        labelTituloBotin.setBounds(814, 14, 240, 18);
        panelContenido.add(labelTituloBotin);

        labelBotinPendiente.setFont(Estilo.fuenteTitulos(26f));
        labelBotinPendiente.setForeground(Estilo.VERDE);
        labelBotinPendiente.setHorizontalAlignment(SwingConstants.RIGHT);
        labelBotinPendiente.setBounds(814, 34, 240, 32);
        panelContenido.add(labelBotinPendiente);

        //tabla orden recomendado
        Estilo.configurarTabla(tablaPlanificacion, 46, 230, 230, 140, 160, 110, 120);
        tablaPlanificacion.setRowHeight(34);
        tablaPlanificacion.setRowSelectionAllowed(false);
        tablaPlanificacion.setFocusable(false);
        configurarRenderersTabla();

        JScrollPane scrollTabla = new JScrollPane(tablaPlanificacion);
        scrollTabla.setBorder(BorderFactory.createLineBorder(Estilo.BORDE_PANEL, 1));
        scrollTabla.getViewport().setBackground(Estilo.PANEL);
        scrollTabla.setBounds(18, 80, 1036, 416);
        panelContenido.add(scrollTabla);

        //listeners
        botonVolver.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                actionPerformed_botonVolver(event);
            }
        });
    }

    /**
     * Recarga la tabla con el orden estratégico global devuelto por el controlador y actualiza el botín pendiente total.
     */
    public void actualizar() {
        List<String[]> plan;
        try {
            plan = iCtrlPresentacion.planificarEstrategiaGlobal();
        } catch (RuntimeException e) {
            mostrarError("Error al calcular la planificación", e.getMessage());
            return;
        }

        modeloPlanificacion.setRowCount(0);
        long botinTotal = 0;

        for (int i = 0; i < plan.size(); i++) {
            String[] m = plan.get(i);
            String nombre = m[0];
            String ubicacion = (m[1] == null || m[1].trim().isEmpty()) ? "-" : m[1];
            String estadoBonito = formatearEstado(m[5]);
            String botin = formatearBotin(m[2]);
            String fallo = formatearPorcentaje(m[3]);
            String duracion = (m[4] == null || m[4].trim().isEmpty()) ? "-" : m[4] + " h";

            try {
                botinTotal += Long.parseLong(m[2].trim());
            } catch (NumberFormatException ignored) {
            }

            modeloPlanificacion.addRow(new Object[] {
                    i + 1, nombre, ubicacion, estadoBonito, botin, fallo, duracion
            });
        }

        labelBotinPendiente.setText(formatearBotin(String.valueOf(botinTotal)));
    }

    //acciones

    /** Vuelve a la pantalla principal al pulsar el botón de volver. */
    private void actionPerformed_botonVolver(ActionEvent event) {
        iCtrlPresentacion.mostrarPantalla(VistaPrincipal.PANTALLA_INICIO);
    }

    //formateo interfaz

    /** Configura los renderizadores de la tabla para alinear las columnas y colorear los estados y el botín. */
    private void configurarRenderersTabla() {
        //columna #
        DefaultTableCellRenderer centroLavanda = new DefaultTableCellRenderer();
        centroLavanda.setHorizontalAlignment(SwingConstants.CENTER);
        centroLavanda.setForeground(Estilo.LAVANDA);
        tablaPlanificacion.getColumnModel().getColumn(0).setCellRenderer(centroLavanda);

        //columna ubicacion
        DefaultTableCellRenderer izquierdaLavanda = new DefaultTableCellRenderer();
        izquierdaLavanda.setHorizontalAlignment(SwingConstants.LEFT);
        izquierdaLavanda.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        izquierdaLavanda.setForeground(Estilo.LAVANDA);
        tablaPlanificacion.getColumnModel().getColumn(2).setCellRenderer(izquierdaLavanda);

        //columna estado
        tablaPlanificacion.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String estado = value != null ? value.toString() : "";
                c.setForeground(colorEstado(estado));
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return c;
            }
        });

        //columna botin en verde 
        DefaultTableCellRenderer derechaVerde = new DefaultTableCellRenderer();
        derechaVerde.setHorizontalAlignment(SwingConstants.RIGHT);
        derechaVerde.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 12));
        derechaVerde.setForeground(Estilo.VERDE);
        tablaPlanificacion.getColumnModel().getColumn(4).setCellRenderer(derechaVerde);

        //columnas fallo y duracion 
        DefaultTableCellRenderer derecha = new DefaultTableCellRenderer();
        derecha.setHorizontalAlignment(SwingConstants.RIGHT);
        derecha.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 12));
        tablaPlanificacion.getColumnModel().getColumn(5).setCellRenderer(derecha);
        tablaPlanificacion.getColumnModel().getColumn(6).setCellRenderer(derecha);
    }

    /** Convierte un estado de misión en texto legible para mostrarlo en la interfaz. */
    private static String formatearEstado(String estadoRaw) {
        if (estadoRaw == null || estadoRaw.isEmpty()) {
            return "";
        }
        if ("EN_CURSO".equals(estadoRaw)) {
            return "En curso";
        }
        return capitalizar(estadoRaw);
    }

    /** Devuelve el color de interfaz asociado al estado formateado de la misión. */
    private static Color colorEstado(String estadoBonito) {
        switch (estadoBonito) {
            case "Disponible":
                return Estilo.VERDE;
            case "Fallida":
                return Estilo.NARANJA;
            case "Completada":
                return Estilo.TEXTO;
            default:
                return Estilo.LAVANDA;
        }
    }

    /** Devuelve el texto con la primera letra en mayúscula y el resto en minúscula. */
    private static String capitalizar(String texto) {
        if (texto == null || texto.isEmpty()) {
            return "";
        }
        return texto.substring(0, 1).toUpperCase(Locale.ROOT) + texto.substring(1).toLowerCase(Locale.ROOT);
    }

    /** Formatea una cantidad monetaria con el símbolo de dólar y separadores de miles. */
    private static String formatearBotin(String botin) {
        try {
            return String.format(Locale.forLanguageTag("es-ES"), "$%,d", Long.parseLong(botin.trim()));
        } catch (NumberFormatException e) {
            return botin;
        }
    }

    /** Formatea un valor numérico como porcentaje con un decimal si no es entero. */
    private static String formatearPorcentaje(String valorStr) {
        try {
            double val = Double.parseDouble(valorStr.trim());
            if (val == Math.floor(val)) {
                return (long) val + "%";
            }
            return String.format(Locale.ROOT, "%.1f%%", val);
        } catch (NumberFormatException e) {
            return valorStr + "%";
        }
    }

    /** Muestra un cuadro de diálogo de error con el título y el mensaje indicados. */
    private void mostrarError(String titulo, String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, titulo, JOptionPane.ERROR_MESSAGE);
    }
}