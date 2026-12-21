package presentacion;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * Pantalla "La banda": lista de secuaces y ficha del seleccionado.
 * A la izquierda, la tabla de secuaces con filtros por especialidad y estado
 * (el estado va en color). A la derecha, la ficha del secuaz elegido con los
 * botones para pagar su fianza, editarlo, ver sus estadísticas o expulsarlo.
 * Desde la cabecera se abre el formulario para añadir un secuaz nuevo.
 *
 * @author Pol
 */
public class VistaSecuaces extends JPanel {

    private static final Color GRIS = new Color(0x8C7FA0);
    private static final int COLUMNA_ESTADO = 3;

    private static final String[] ESPECIALIDADES = {
            "Todas", "Conductor", "Asalto", "Hacker", "Cerrajero", "Negociador"
    };
    private static final String[] ESTADOS = {
            "Todos", "Libre", "Ocupado", "Detenido", "Muerto", "Expulsado"
    };

    private final CtrlPresentacion iCtrlPresentacion;

    private final List<Integer> idsSecuaces = new ArrayList<>();
    private Integer idSeleccionado = null;

    private final JLabel labelTitulo = new JLabel("LA BANDA");
    private final JButton botonAnadir = new JButton("+ AÑADIR SECUAZ");
    private final JButton botonVolver = new JButton("VOLVER");

    private final JPanel panelContenido = new JPanel(null);

    private final JLabel labelEspecialidad = new JLabel("Especialidad");
    private final JComboBox<String> comboEspecialidad = new JComboBox<>(ESPECIALIDADES);
    private final JLabel labelEstadoFiltro = new JLabel("Estado");
    private final JComboBox<String> comboEstado = new JComboBox<>(ESTADOS);
    private final JLabel labelNumSecuaces = new JLabel("0 secuaces");
    private final DefaultTableModel modeloSecuaces = Estilo.crearModelo("Nombre", "Apodo", "Especialidad", "Estado");
    private final JTable tablaSecuaces = new JTable(modeloSecuaces);

    private final JPanel panelFicha = new JPanel(null);
    private final JLabel labelSubtituloFicha = new JLabel("FICHA");
    private final JLabel labelNombre = new JLabel();
    private final JLabel labelDetalle = new JLabel();
    private final JLabel labelDinero = new JLabel();
    private final JLabel labelFianza = new JLabel();
    private final JLabel labelSaleEn = new JLabel();
    private final JPanel tarjetaFianza;
    private final JPanel tarjetaSaleEn;
    private final JPanel tarjetaDinero;
    private final JLabel labelNota = new JLabel();

    private final JButton botonPagarFianza = new JButton("PAGAR FIANZA");
    private final JButton botonEditar = new JButton("EDITAR");
    private final JButton botonEstadisticas = new JButton("ESTADÍSTICAS");
    private final JButton botonExpulsar = new JButton("EXPULSAR");

    /**
     * Crea la pantalla y coloca todos sus componentes.
     *
     * @param pCtrlPresentacion controlador de presentación, al que la vista pide todos los datos
     */
    public VistaSecuaces(CtrlPresentacion pCtrlPresentacion) {
        iCtrlPresentacion = pCtrlPresentacion;
        tarjetaDinero = crearTarjeta("Ha ganado", labelDinero, Estilo.VERDE, 18);
        tarjetaFianza = crearTarjeta("Fianza", labelFianza, Estilo.NARANJA, 137);
        tarjetaSaleEn = crearTarjeta("Sale en", labelSaleEn, Estilo.BLANCO, 256);
        inicializarComponentes();
    }

    /** Configura el diseño visual, los filtros, la tabla de secuaces, la ficha, los botones y los eventos de la pantalla. */
    private void inicializarComponentes() {
        setLayout(null);
        setBackground(Estilo.MORADO_OSCURO);

        labelTitulo.setFont(Estilo.fuenteTitulos(38f));
        labelTitulo.setForeground(Estilo.BLANCO);
        labelTitulo.setBounds(24, 16, 600, 60);
        add(labelTitulo);

        Estilo.aplicarEstiloBoton(botonAnadir, Estilo.ROSA, Estilo.ROSA_OSCURO, 16f);
        botonAnadir.setBounds(740, 24, 200, 44);
        add(botonAnadir);

        Estilo.aplicarEstiloBoton(botonVolver, Estilo.MORADO_OSCURO, Estilo.ROSA, 16f);
        botonVolver.setBounds(956, 24, 140, 44);
        add(botonVolver);

        panelContenido.setBackground(Estilo.PANEL);
        panelContenido.setBorder(BorderFactory.createLineBorder(Estilo.BORDE_PANEL, 1));
        panelContenido.setBounds(24, 92, 1072, 514);
        add(panelContenido);

        configurarLabelFiltro(labelEspecialidad, 16, 84);
        configurarCombo(comboEspecialidad, 106);
        configurarLabelFiltro(labelEstadoFiltro, 256, 52);
        configurarCombo(comboEstado, 312);

        labelNumSecuaces.setFont(Estilo.fuenteTexto(Font.PLAIN, 13));
        labelNumSecuaces.setForeground(Estilo.LAVANDA);
        labelNumSecuaces.setHorizontalAlignment(SwingConstants.RIGHT);
        labelNumSecuaces.setBounds(456, 18, 200, 28);
        panelContenido.add(labelNumSecuaces);

        Estilo.configurarTabla(tablaSecuaces, 210, 170, 140, 120);
        tablaSecuaces.setRowHeight(36);
        tablaSecuaces.setShowVerticalLines(false);
        tablaSecuaces.setIntercellSpacing(new Dimension(0, 1));
        tablaSecuaces.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaSecuaces.setDefaultRenderer(Object.class, new RendererSecuaces());

        JScrollPane scrollTabla = new JScrollPane(tablaSecuaces);
        scrollTabla.setBorder(BorderFactory.createLineBorder(Estilo.BORDE_PANEL, 1));
        scrollTabla.getViewport().setBackground(Estilo.PANEL);
        scrollTabla.setBounds(16, 60, 640, 438);
        panelContenido.add(scrollTabla);

        panelFicha.setBackground(Estilo.AVISO_NEUTRO_FONDO);
        panelFicha.setBorder(BorderFactory.createLineBorder(Estilo.BORDE_PANEL, 1));
        panelFicha.setBounds(672, 16, 384, 482);
        panelContenido.add(panelFicha);

        labelSubtituloFicha.setFont(Estilo.fuenteTexto(Font.PLAIN, 11));
        labelSubtituloFicha.setForeground(Estilo.LAVANDA);
        labelSubtituloFicha.setBounds(18, 14, 348, 16);
        panelFicha.add(labelSubtituloFicha);

        labelNombre.setFont(Estilo.fuenteTitulos(24f));
        labelNombre.setForeground(Estilo.BLANCO);
        labelNombre.setBounds(18, 32, 348, 32);
        panelFicha.add(labelNombre);

        labelDetalle.setFont(Estilo.fuenteTexto(Font.BOLD, 13));
        labelDetalle.setForeground(Estilo.LAVANDA);
        labelDetalle.setBounds(18, 64, 348, 22);
        panelFicha.add(labelDetalle);

        panelFicha.add(tarjetaDinero);
        panelFicha.add(tarjetaFianza);
        panelFicha.add(tarjetaSaleEn);

        labelNota.setFont(Estilo.fuenteTexto(Font.PLAIN, 13));
        labelNota.setForeground(Estilo.LAVANDA);
        labelNota.setVerticalAlignment(SwingConstants.TOP);
        labelNota.setBounds(18, 176, 348, 60);
        panelFicha.add(labelNota);

        Estilo.aplicarEstiloBoton(botonPagarFianza, Estilo.ROSA, Estilo.ROSA_OSCURO, 18f);
        botonPagarFianza.setBounds(18, 370, 348, 46);
        panelFicha.add(botonPagarFianza);

        Estilo.aplicarEstiloBoton(botonEditar, Estilo.MORADO_OSCURO, Estilo.ROSA, 14f);
        botonEditar.setBounds(18, 424, 110, 40);
        panelFicha.add(botonEditar);

        Estilo.aplicarEstiloBoton(botonEstadisticas, Estilo.MORADO_OSCURO, Estilo.ROSA, 14f);
        botonEstadisticas.setBounds(137, 424, 110, 40);
        panelFicha.add(botonEstadisticas);

        Estilo.aplicarEstiloBoton(botonExpulsar, Estilo.MORADO_OSCURO, Estilo.ROSA, 14f);
        botonExpulsar.setBounds(256, 424, 110, 40);
        panelFicha.add(botonExpulsar);

        limpiarFicha();

        botonAnadir.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                actionPerformed_botonAnadir(event);
            }
        });
        botonVolver.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                actionPerformed_botonVolver(event);
            }
        });
        comboEspecialidad.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                actionPerformed_filtro(event);
            }
        });
        comboEstado.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                actionPerformed_filtro(event);
            }
        });
        tablaSecuaces.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent event) {
                valueChanged_tablaSecuaces(event);
            }
        });
        botonPagarFianza.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                actionPerformed_botonPagarFianza(event);
            }
        });
        botonEditar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                actionPerformed_botonEditar(event);
            }
        });
        botonEstadisticas.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                actionPerformed_botonEstadisticas(event);
            }
        });
        botonExpulsar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                actionPerformed_botonExpulsar(event);
            }
        });
    }

    /**
     * Vuelve a pedir la lista de secuaces con los filtros actuales y refresca la
     * tabla y la ficha. Se llama cada vez que se muestra la pantalla o cambia algún secuaz.
     */
    public void actualizar() {
        Integer idPrevio = idSeleccionado;

        List<String[]> secuaces;
        try {
            secuaces = pedirSecuaces();
        } catch (RuntimeException e) {
            mostrarError("No se ha podido cargar la banda", e.getMessage());
            return;
        }

        modeloSecuaces.setRowCount(0);
        idsSecuaces.clear();
        int filaPrevia = -1;
        for (String[] s : secuaces) {
            int id = Integer.parseInt(s[0]);
            if (idPrevio != null && id == idPrevio) {
                filaPrevia = idsSecuaces.size();
            }
            idsSecuaces.add(id);
            modeloSecuaces.addRow(new Object[] {
                    s[1],
                    s[2].isEmpty() ? "—" : s[2],
                    capitalizar(s[3]),
                    capitalizar(s[4])
            });
        }

        int total = secuaces.size();
        labelNumSecuaces.setText(total + (total == 1 ? " secuaz" : " secuaces"));

        if (filaPrevia >= 0) {
            tablaSecuaces.setRowSelectionInterval(filaPrevia, filaPrevia);
            tablaSecuaces.scrollRectToVisible(tablaSecuaces.getCellRect(filaPrevia, 0, true));
        } else {
            limpiarFicha();
        }
    }

    /** Pide al controlador la lista de secuaces que cumplen los filtros de especialidad y estado seleccionados. */
    private List<String[]> pedirSecuaces() {
        String especialidad = aDominio((String) comboEspecialidad.getSelectedItem());
        String estado = aDominio((String) comboEstado.getSelectedItem());
        if (estado == null) {
            return iCtrlPresentacion.listarSecuaces(especialidad);
        }
        return iCtrlPresentacion.listarSecuaces(especialidad, estado);
    }


    /** Vuelve a la pantalla principal al pulsar el botón de volver. */
    private void actionPerformed_botonVolver(ActionEvent event) {
        iCtrlPresentacion.mostrarPantalla(VistaPrincipal.PANTALLA_INICIO);
    }

    /** Abre el formulario de alta de un secuaz nuevo y recarga la lista al cerrarlo. */
    private void actionPerformed_botonAnadir(ActionEvent event) {
        iCtrlPresentacion.abrirFormularioSecuaz(null);
        actualizar();
    }

    /** Recarga la tabla al cambiar el filtro de especialidad o de estado. */
    private void actionPerformed_filtro(ActionEvent event) {
        actualizar();
    }

    /** Muestra la ficha del secuaz de la fila seleccionada o la vacía si no hay ninguna fila seleccionada. */
    private void valueChanged_tablaSecuaces(ListSelectionEvent event) {
        if (event.getValueIsAdjusting()) {
            return;
        }
        int fila = tablaSecuaces.getSelectedRow();
        if (fila >= 0 && fila < idsSecuaces.size()) {
            mostrarFicha(idsSecuaces.get(fila));
        } else {
            limpiarFicha();
        }
    }

    /** Pide confirmación, paga la fianza del secuaz seleccionado con la caja del Don y avisa si no hay dinero suficiente. */
    private void actionPerformed_botonPagarFianza(ActionEvent event) {
        if (idSeleccionado == null) {
            return;
        }
        String nombre = labelNombre.getText();
        int opcion = JOptionPane.showConfirmDialog(this,
                "¿Pagar " + labelFianza.getText() + " de fianza para sacar a " + nombre + "?",
                "Pagar fianza", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (iCtrlPresentacion.pagarFianza(idSeleccionado)) {
                actualizar();
            } else {
                JOptionPane.showMessageDialog(this, "No hay dinero suficiente en la caja.",
                        "No hay dinero suficiente", JOptionPane.WARNING_MESSAGE);
            }
        } catch (RuntimeException e) {
            mostrarError("No se ha podido pagar la fianza", e.getMessage());
        }
    }

    /** Abre el formulario de edición del secuaz seleccionado y recarga la lista al cerrarlo. */
    private void actionPerformed_botonEditar(ActionEvent event) {
        if (idSeleccionado == null) {
            return;
        }
        iCtrlPresentacion.abrirFormularioSecuaz(idSeleccionado);
        actualizar();
    }

    /** Abre la ventana de estadísticas del secuaz seleccionado. */
    private void actionPerformed_botonEstadisticas(ActionEvent event) {
        if (idSeleccionado == null) {
            return;
        }
        iCtrlPresentacion.abrirEstadisticasSecuaz(idSeleccionado);
    }

    /** Pide confirmación y expulsa al secuaz seleccionado; avisa si no se puede porque no está libre. */
    private void actionPerformed_botonExpulsar(ActionEvent event) {
        if (idSeleccionado == null) {
            return;
        }
        String nombre = labelNombre.getText();
        int opcion = JOptionPane.showConfirmDialog(this,
                "¿Seguro que quieres echar a " + nombre + "?",
                "Expulsar", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (iCtrlPresentacion.expulsar(idSeleccionado)) {
                actualizar();
            } else {
                JOptionPane.showMessageDialog(this, "Solo puedes echar a alguien que esté libre.",
                        "No se puede expulsar", JOptionPane.WARNING_MESSAGE);
            }
        } catch (RuntimeException e) {
            mostrarError("No se ha podido expulsar", e.getMessage());
        }
    }


    /** Consulta los datos del secuaz indicado, rellena su ficha y activa los botones que se pueden usar según su estado. */
    private void mostrarFicha(int idSecuaz) {
        String[] s;
        try {
            s = iCtrlPresentacion.consultarSecuaz(idSecuaz);
        } catch (RuntimeException e) {
            mostrarError("No se ha podido consultar el secuaz", e.getMessage());
            limpiarFicha();
            return;
        }
        idSeleccionado = idSecuaz;

        String estado = s[4];
        boolean detenido = "DETENIDO".equals(estado);

        labelNombre.setText(s[1]);
        String apodo = s[2].isEmpty() ? "" : "«" + escaparHtml(s[2]) + "» · ";
        labelDetalle.setText("<html>" + apodo + capitalizar(s[3]) + " · <font color='"
                + aHex(colorEstado(estado)) + "'>" + capitalizar(estado) + "</font></html>");

        labelDinero.setText(formatearDinero(s[5]));
        labelFianza.setText(formatearDinero(s[6]));
        labelSaleEn.setText(formatearHoras(s[7]));
        tarjetaDinero.setVisible(true);
        tarjetaFianza.setVisible(detenido);
        tarjetaSaleEn.setVisible(detenido);
        labelNota.setText("<html>" + notaEstado(estado) + "</html>");

        botonPagarFianza.setText(detenido ? "PAGAR FIANZA · " + formatearDinero(s[6]) : "PAGAR FIANZA");
        activarBoton(botonPagarFianza, detenido, Estilo.ROSA);
        activarBoton(botonEditar, true, Estilo.MORADO_OSCURO);
        activarBoton(botonEstadisticas, true, Estilo.MORADO_OSCURO);
        activarBoton(botonExpulsar, true, Estilo.MORADO_OSCURO);
    }

    /** Restablece la ficha a su estado vacío y desactiva sus botones de acción. */
    private void limpiarFicha() {
        idSeleccionado = null;
        labelNombre.setText("Elige a alguien de la banda");
        labelDetalle.setText("Selecciona una fila para ver su ficha.");
        tarjetaDinero.setVisible(false);
        tarjetaFianza.setVisible(false);
        tarjetaSaleEn.setVisible(false);
        labelNota.setText("");

        botonPagarFianza.setText("PAGAR FIANZA");
        activarBoton(botonPagarFianza, false, Estilo.ROSA);
        activarBoton(botonEditar, false, Estilo.MORADO_OSCURO);
        activarBoton(botonEstadisticas, false, Estilo.MORADO_OSCURO);
        activarBoton(botonExpulsar, false, Estilo.MORADO_OSCURO);
    }

    /** Habilita o deshabilita un botón y ajusta sus colores según si está activo. */
    private static void activarBoton(JButton boton, boolean activo, Color colorNormal) {
        boton.setEnabled(activo);
        boton.setBackground(activo ? colorNormal : Estilo.AVISO_NEUTRO_FONDO);
        boton.setForeground(activo ? Estilo.BLANCO : Estilo.BORDE_PANEL);
    }


    /** Crea una tarjeta de la ficha con un título y una etiqueta de valor en la posición indicada. */
    private JPanel crearTarjeta(String titulo, JLabel labelValor, Color colorValor, int x) {
        JPanel tarjeta = new JPanel(null);
        tarjeta.setBackground(Estilo.PANEL);
        tarjeta.setBorder(BorderFactory.createLineBorder(Estilo.BORDE_PANEL, 1));
        tarjeta.setBounds(x, 98, 110, 64);

        JLabel labelTituloTarjeta = new JLabel(titulo);
        labelTituloTarjeta.setFont(Estilo.fuenteTexto(Font.PLAIN, 11));
        labelTituloTarjeta.setForeground(Estilo.LAVANDA);
        labelTituloTarjeta.setBounds(10, 8, 90, 16);
        tarjeta.add(labelTituloTarjeta);

        labelValor.setFont(Estilo.fuenteTexto(Font.BOLD, 16));
        labelValor.setForeground(colorValor);
        labelValor.setBounds(10, 28, 92, 26);
        tarjeta.add(labelValor);
        return tarjeta;
    }

    /** Aplica el estilo común a una etiqueta de los filtros y la añade al panel de contenido. */
    private void configurarLabelFiltro(JLabel label, int x, int ancho) {
        label.setFont(Estilo.fuenteTexto(Font.PLAIN, 14));
        label.setForeground(Estilo.LAVANDA);
        label.setBounds(x, 18, ancho, 28);
        panelContenido.add(label);
    }

    /** Aplica el estilo común a un selector de los filtros y lo añade al panel de contenido. */
    private void configurarCombo(JComboBox<String> combo, int x) {
        combo.setFont(Estilo.fuenteTexto(Font.PLAIN, 13));
        Estilo.aplicarColoresSelector(combo, Estilo.PANEL);
        combo.setBounds(x, 16, 132, 32);
        panelContenido.add(combo);
    }

    /** Renderer de la tabla de secuaces que añade márgenes y pinta la columna de estado con el color de cada estado. */
    private class RendererSecuaces extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean seleccionada,
                                                       boolean conFoco, int fila, int columna) {
            super.getTableCellRendererComponent(tabla, valor, seleccionada, false, fila, columna);
            setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 8));
            if (columna == COLUMNA_ESTADO) {
                setFont(Estilo.fuenteTexto(Font.BOLD, 13));
                setForeground(colorEstado(aDominio(String.valueOf(valor))));
            } else {
                setFont(Estilo.fuenteTexto(Font.PLAIN, 13));
                setForeground(seleccionada ? Estilo.BLANCO : Estilo.TEXTO);
            }
            return this;
        }
    }


    /** Devuelve el color con el que se muestra cada estado de secuaz. */
    private static Color colorEstado(String estado) {
        if (estado == null) {
            return Estilo.TEXTO;
        }
        switch (estado) {
            case "LIBRE":
                return Estilo.VERDE;
            case "OCUPADO":
                return Estilo.LAVANDA;
            case "DETENIDO":
                return Estilo.NARANJA;
            case "MUERTO":
            case "EXPULSADO":
                return GRIS;
            default:
                return Estilo.TEXTO;
        }
    }

    /** Devuelve el texto explicativo que se muestra en la ficha según el estado del secuaz. */
    private static String notaEstado(String estado) {
        switch (estado) {
            case "LIBRE":
                return "Está libre: lo puedes meter en el próximo golpe.";
            case "OCUPADO":
                return "Está en pleno golpe. Hasta que no acabe no puedes tocarlo.";
            case "DETENIDO":
                return "Lo han pillado. Si pagas la fianza sale ahora; si no, saldrá solo cuando acabe la condena.";
            case "MUERTO":
                return "Ya no está con nosotros. Su hoja de servicios sigue en Estadísticas.";
            case "EXPULSADO":
                return "Ya no forma parte de la banda.";
            default:
                return "";
        }
    }

    /** Convierte el texto de un selector al valor del dominio, o null si es la opción de mostrar todos. */
    private static String aDominio(String textoCombo) {
        if (textoCombo == null || "Todas".equals(textoCombo) || "Todos".equals(textoCombo)) {
            return null;
        }
        return textoCombo.toUpperCase(Locale.ROOT);
    }

    /** Devuelve el texto con la primera letra en mayúscula y el resto en minúscula. */
    private static String capitalizar(String texto) {
        if (texto == null || texto.isEmpty()) {
            return "";
        }
        return texto.substring(0, 1).toUpperCase(Locale.ROOT) + texto.substring(1).toLowerCase(Locale.ROOT);
    }

    /** Da formato de dinero a una cantidad recibida como texto; si no es un número la devuelve tal cual. */
    private static String formatearDinero(String cantidad) {
        try {
            return String.format(Locale.forLanguageTag("es-ES"), "$%,d", Long.parseLong(cantidad.trim()));
        } catch (NumberFormatException e) {
            return cantidad;
        }
    }

    /** Da formato a las horas que faltan para salir de prisión, o devuelve "Ya" si ya puede salir. */
    private static String formatearHoras(String horas) {
        if ("-1".equals(horas)) {
            return "Ya";
        }
        return horas + " h";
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
