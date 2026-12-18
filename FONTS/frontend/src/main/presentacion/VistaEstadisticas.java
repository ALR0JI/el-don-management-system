package presentacion;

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
 * Pantalla de estadísticas de la partida. Muestra la caja del Don y la lista de los últimos movimientos. 
 * También muestra los tres secuaces que han hecho más misiones, las tres misiones con mayor botín y 
 * los tres puntos calientes, es decir, las misiones en las que más veces se ha fracasado.
 *
 * @author Adrià
 */
public class VistaEstadisticas extends JPanel {

    private final CtrlPresentacion iCtrlPresentacion;

    //cabecera
    private final JLabel labelTitulo = new JLabel("ESTADÍSTICAS");
    private final JButton botonVolver = new JButton("VOLVER");

    //panel principal
    private final JPanel panelContenido = new JPanel(null);

    //tarjetas top 3
    private final JLabel[] labelsTopOperativos = new JLabel[3];
    private final JLabel[] labelsTopGolpes = new JLabel[3];
    private final JLabel[] labelsTopCalientes = new JLabel[3];

    //panel movimientos de caja
    private final JPanel panelCaja = new JPanel(null);
    private final JLabel labelTituloCaja = new JLabel("MOVIMIENTOS DE CAJA");
    private final JLabel labelSubtituloCaja = new JLabel("Registro cronológico de ingresos y gastos de la banda");
    private final JLabel labelTituloSaldo = new JLabel("Saldo actual en caja");
    private final JLabel labelSaldoCaja = new JLabel("$0");

    private final DefaultTableModel modeloMovimientos = Estilo.crearModelo(
            "ID", "Hora", "Tipo", "Concepto", "Importe");
    private final JTable tablaMovimientos = new JTable(modeloMovimientos);

    /**
     * Crea la pantalla de estadísticas e inicializa sus componentes visuales.
     *
     * @param pCtrlPresentacion controlador de la capa de presentación
     */
    public VistaEstadisticas(CtrlPresentacion pCtrlPresentacion) {
        iCtrlPresentacion = pCtrlPresentacion;
        inicializarComponentes();
    }

    /** Configura el diseño visual, las tarjetas de rankings, el panel de movimientos de caja, la tabla y los eventos de la pantalla. */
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

        //tres tarjetas superiores de rankings
        panelContenido.add(crearTarjetaTop(
                "TOP 3 OPERATIVOS", "Más golpes realizados",
                labelsTopOperativos, 18, 16, 336, 202));

        panelContenido.add(crearTarjetaTop(
                "TOP 3 GOLPES", "Mayor botín objetivo",
                labelsTopGolpes, 368, 16, 336, 202));

        panelContenido.add(crearTarjetaTop(
                "PUNTOS CALIENTES", "Más intentos fallidos",
                labelsTopCalientes, 718, 16, 336, 202));

        //panel inferior: movimientos de caja
        panelCaja.setBackground(Estilo.PANEL);
        panelCaja.setBorder(BorderFactory.createLineBorder(Estilo.BORDE_PANEL, 1));
        panelCaja.setBounds(18, 230, 1036, 268);
        panelContenido.add(panelCaja);

        labelTituloCaja.setFont(Estilo.fuenteTitulos(20f));
        labelTituloCaja.setForeground(Estilo.BLANCO);
        labelTituloCaja.setBounds(16, 12, 520, 24);
        panelCaja.add(labelTituloCaja);

        labelSubtituloCaja.setFont(Estilo.fuenteTexto(Font.PLAIN, 12));
        labelSubtituloCaja.setForeground(Estilo.LAVANDA);
        labelSubtituloCaja.setBounds(16, 36, 560, 18);
        panelCaja.add(labelSubtituloCaja);

        labelTituloSaldo.setFont(Estilo.fuenteTexto(Font.PLAIN, 12));
        labelTituloSaldo.setForeground(Estilo.LAVANDA);
        labelTituloSaldo.setHorizontalAlignment(SwingConstants.RIGHT);
        labelTituloSaldo.setBounds(760, 10, 260, 16);
        panelCaja.add(labelTituloSaldo);

        labelSaldoCaja.setFont(Estilo.fuenteTitulos(26f));
        labelSaldoCaja.setForeground(Estilo.VERDE);
        labelSaldoCaja.setHorizontalAlignment(SwingConstants.RIGHT);
        labelSaldoCaja.setBounds(760, 26, 260, 30);
        panelCaja.add(labelSaldoCaja);

        //tabla movimientos
        Estilo.configurarTabla(tablaMovimientos, 64, 96, 120, 564, 160);
        tablaMovimientos.setRowHeight(30);
        tablaMovimientos.setRowSelectionAllowed(false);
        tablaMovimientos.setFocusable(false);
        configurarRenderersTabla();

        JScrollPane scrollMovimientos = new JScrollPane(tablaMovimientos);
        scrollMovimientos.setBorder(BorderFactory.createLineBorder(Estilo.BORDE_PANEL, 1));
        scrollMovimientos.getViewport().setBackground(Estilo.PANEL);
        scrollMovimientos.setBounds(16, 62, 1004, 190);
        panelCaja.add(scrollMovimientos);

        //listeners
        botonVolver.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                actionPerformed_botonVolver(event);
            }
        });
    }

    //recarga los tres rankings, el saldo en caja y el historial de movimientos
    /**
     * Recarga desde el controlador los tres rankings, el saldo actual de la caja del Don y el historial de movimientos mostrado del más reciente al más antiguo.
     */
    public void actualizar() {
        List<String[]> operativos;
        List<String[]> golpes;
        List<String[]> calientes;
        List<String[]> movimientos;
        long saldo;

        try {
            operativos = iCtrlPresentacion.top3Operativos();
            golpes = iCtrlPresentacion.top3GolpesHistoricos();
            calientes = iCtrlPresentacion.top3PuntosCalientes();
            saldo = iCtrlPresentacion.consultarCaja();
            movimientos = iCtrlPresentacion.consultarMovimientos();
        } catch (RuntimeException e) {
            mostrarError("Error al cargar estadísticas", e.getMessage());
            return;
        }

        actualizarTopOperativos(operativos);
        actualizarTopGolpes(golpes);
        actualizarTopCalientes(calientes);

        labelSaldoCaja.setText(formatearDinero(saldo));
        labelSaldoCaja.setForeground(saldo >= 0 ? Estilo.VERDE : Estilo.NARANJA);

        modeloMovimientos.setRowCount(0);
        for (int i = movimientos.size() - 1; i >= 0; i--) {
            String[] mov = movimientos.get(i);
            String id = "#" + mov[0];
            String hora = "Hora " + mov[1];
            String tipoRaw = mov[2];
            String tipoBonito = capitalizar(tipoRaw);
            String concepto = mov[3];
            String importe = formatearImporteMovimiento(mov[4], tipoRaw);

            modeloMovimientos.addRow(new Object[] {id, hora, tipoBonito, concepto, importe});
        }
    }

    /** Actualiza las tres posiciones de la tarjeta del ranking de operativos con más golpes realizados. */
    private void actualizarTopOperativos(List<String[]> operativos) {
        for (int i = 0; i < 3; i++) {
            if (i < operativos.size()) {
                String[] s = operativos.get(i);
                String nombre = s[1];
                String apodo = s[2];
                String esp = capitalizar(s[3]);
                int misiones = Integer.parseInt(s[5]);

                String titulo = apodo.isEmpty() ? nombre : nombre + " («" + apodo + "»)";
                String dato = misiones + (misiones == 1 ? " golpe" : " golpes");
                labelsTopOperativos[i].setText(formatearFilaRanking(
                        i + 1, titulo, esp, dato, "#7CDB8A"));
            } else {
                labelsTopOperativos[i].setText(formatearFilaVacia(
                        i + 1, i == 0 ? "Sin secuaces registrados" : "-"));
            }
        }
    }

    /** Actualiza las tres posiciones de la tarjeta del ranking de golpes con mayor botín objetivo. */
    private void actualizarTopGolpes(List<String[]> golpes) {
        for (int i = 0; i < 3; i++) {
            if (i < golpes.size()) {
                String[] m = golpes.get(i);
                String nombre = m[0];
                String ubicacion = m[1].isEmpty() ? formatearEstado(m[3]) : m[1];
                String botin = formatearDineroStr(m[2]);

                labelsTopGolpes[i].setText(formatearFilaRanking(
                        i + 1, nombre, ubicacion, botin, "#7CDB8A"));
            } else {
                labelsTopGolpes[i].setText(formatearFilaVacia(
                        i + 1, i == 0 ? "Sin golpes registrados" : "-"));
            }
        }
    }

    /** Actualiza las tres posiciones de la tarjeta de puntos calientes con más intentos fallidos. */
    private void actualizarTopCalientes(List<String[]> calientes) {
        for (int i = 0; i < 3; i++) {
            if (i < calientes.size()) {
                String[] m = calientes.get(i);
                String nombre = m[0];
                int intentos = Integer.parseInt(m[4]);
                int fracasos = Integer.parseInt(m[5]);

                String sub = intentos + (intentos == 1 ? " intento" : " intentos");
                String dato = fracasos + (fracasos == 1 ? " fallo" : " fallos");
                labelsTopCalientes[i].setText(formatearFilaRanking(
                        i + 1, nombre, sub, dato, "#F2B37E"));
            } else {
                labelsTopCalientes[i].setText(formatearFilaVacia(
                        i + 1, i == 0 ? "Ningún golpe ha fallado" : "-"));
            }
        }
    }

    //acciones

    /** Vuelve a la pantalla principal al pulsar el botón de volver. */
    private void actionPerformed_botonVolver(ActionEvent event) {
        iCtrlPresentacion.mostrarPantalla(VistaPrincipal.PANTALLA_INICIO);
    }

    //formateo interfaz

    /** Crea una tarjeta de ranking con título, subtítulo y tres etiquetas de fila posicionadas en el panel. */
    private JPanel crearTarjetaTop(String titulo, String subtitulo, JLabel[] filas,
                                   int x, int y, int ancho, int alto) {
        JPanel tarjeta = new JPanel(null);
        tarjeta.setBackground(Estilo.PANEL);
        tarjeta.setBorder(BorderFactory.createLineBorder(Estilo.BORDE_PANEL, 1));
        tarjeta.setBounds(x, y, ancho, alto);

        JLabel labelTit = new JLabel(titulo);
        labelTit.setFont(Estilo.fuenteTitulos(18f));
        labelTit.setForeground(Estilo.BLANCO);
        labelTit.setBounds(14, 10, ancho - 28, 22);
        tarjeta.add(labelTit);

        JLabel labelSub = new JLabel(subtitulo);
        labelSub.setFont(Estilo.fuenteTexto(Font.PLAIN, 11));
        labelSub.setForeground(Estilo.LAVANDA);
        labelSub.setBounds(14, 32, ancho - 28, 16);
        tarjeta.add(labelSub);

        for (int i = 0; i < 3; i++) {
            JLabel fila = new JLabel();
            fila.setFont(Estilo.fuenteTexto(Font.PLAIN, 12));
            fila.setForeground(Estilo.TEXTO);
            fila.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Estilo.LINEA_TABLA, 1),
                    BorderFactory.createEmptyBorder(3, 8, 3, 8)));
            fila.setBounds(14, 54 + (i * 46), ancho - 28, 40);
            tarjeta.add(fila);
            filas[i] = fila;
        }

        return tarjeta;
    }

    /** Genera el HTML formateado de una fila de ranking con puesto, texto principal, subtítulo y métrica destacada. */
    private static String formatearFilaRanking(int puesto, String principal, String secundario,
                                               String metrica, String colorMetricaHex) {
        return "<html><table width='288' cellpadding='0' cellspacing='0'><tr>"
                + "<td width='24' valign='middle'><font color='#B9A3E3'><b>#" + puesto + "</b></font></td>"
                + "<td valign='middle'><font color='#ECE6F5'><b>" + principal + "</b></font><br>"
                + "<font color='#B9A3E3'>" + secundario + "</font></td>"
                + "<td align='right' valign='middle' nowrap><font color='" + colorMetricaHex + "'><b>"
                + metrica + "</b></font></td>"
                + "</tr></table></html>";
    }

    /** Genera el HTML formateado de una posición vacía de ranking con el puesto y el texto indicados. */
    private static String formatearFilaVacia(int puesto, String texto) {
        return "<html><font color='#B9A3E3'>#" + puesto + "  " + texto + "</font></html>";
    }

    /** Configura los renderizadores de la tabla de movimientos para alinear columnas y colorear tipos e importes. */
    private void configurarRenderersTabla() {
        //columna id (0) y hora (1)
        DefaultTableCellRenderer centroLavanda = new DefaultTableCellRenderer();
        centroLavanda.setHorizontalAlignment(SwingConstants.CENTER);
        centroLavanda.setForeground(Estilo.LAVANDA);
        tablaMovimientos.getColumnModel().getColumn(0).setCellRenderer(centroLavanda);
        tablaMovimientos.getColumnModel().getColumn(1).setCellRenderer(centroLavanda);

        //columna tipo (2)
        tablaMovimientos.getColumnModel().getColumn(2).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String tipo = value != null ? value.toString() : "";
                c.setForeground("Ingreso".equalsIgnoreCase(tipo) ? Estilo.VERDE : Estilo.NARANJA);
                setHorizontalAlignment(SwingConstants.CENTER);
                return c;
            }
        });

        //columna concepto (3)
        DefaultTableCellRenderer izquierdaTexto = new DefaultTableCellRenderer();
        izquierdaTexto.setHorizontalAlignment(SwingConstants.LEFT);
        izquierdaTexto.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        izquierdaTexto.setForeground(Estilo.TEXTO);
        tablaMovimientos.getColumnModel().getColumn(3).setCellRenderer(izquierdaTexto);

        //columna importe (4)
        tablaMovimientos.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String importe = value != null ? value.toString() : "";
                c.setForeground(importe.startsWith("-") ? Estilo.NARANJA : Estilo.VERDE);
                setHorizontalAlignment(SwingConstants.RIGHT);
                setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 12));
                return c;
            }
        });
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

    /** Devuelve el texto con la primera letra en mayúscula y el resto en minúscula. */
    private static String capitalizar(String texto) {
        if (texto == null || texto.isEmpty()) {
            return "";
        }
        return texto.substring(0, 1).toUpperCase(Locale.ROOT) + texto.substring(1).toLowerCase(Locale.ROOT);
    }

    /** Formatea una cantidad monetaria con el símbolo de dólar y separadores de miles. */
    private static String formatearDinero(long cantidad) {
        return String.format(Locale.forLanguageTag("es-ES"), "$%,d", cantidad);
    }

    /** Convierte una cantidad monetaria en texto al formato con símbolo de dólar y separadores de miles. */
    private static String formatearDineroStr(String cantidadStr) {
        try {
            return formatearDinero(Long.parseLong(cantidadStr.trim()));
        } catch (NumberFormatException e) {
            return cantidadStr;
        }
    }

    /** Formatea el importe de un movimiento anteponiendo el signo menos si es un gasto o negativo y el signo más en caso contrario. */
    private static String formatearImporteMovimiento(String importeStr, String tipoRaw) {
        try {
            long valor = Long.parseLong(importeStr.trim());
            boolean esGasto = "GASTO".equalsIgnoreCase(tipoRaw) || valor < 0;
            String formateado = formatearDinero(Math.abs(valor));
            return (esGasto ? "-" : "+") + formateado;
        } catch (NumberFormatException e) {
            return importeStr;
        }
    }

    /** Muestra un cuadro de diálogo de error con el título y el mensaje indicados. */
    private void mostrarError(String titulo, String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, titulo, JOptionPane.ERROR_MESSAGE);
    }
}