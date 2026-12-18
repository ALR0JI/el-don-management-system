package presentacion;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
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
 * Pantalla de gestión de las misiones. Lista las misiones según su estado y muestra el detalle de la seleccionada. 
 * Desde aquí se crean y modifican misiones, se eliminan, se consulta el análisis de impacto de la seleccionada, con su cadena de 
 * prerrequisitos y las misiones que desbloquearía al completarse, y se abre la ejecución manual de una misión.
 *
 * @author Adrià
 */
public class VistaMisiones extends JPanel {

    private final CtrlPresentacion iCtrlPresentacion;
    private String misionSeleccionada = null;

    //cabecera
    private final JLabel labelTitulo = new JLabel("GOLPES");
    private final JButton botonNuevoGolpe = new JButton("+ NUEVO GOLPE");
    private final JButton botonVolver = new JButton("VOLVER");

    //panel principal
    private final JPanel panelContenido = new JPanel(null);

    //panel izquierdo
    private final JLabel labelMostrar = new JLabel("Mostrar");
    private final JComboBox<String> comboEstado = new JComboBox<>(new String[] {
            "Todas", "Disponible", "En curso", "Completada", "Fallida", "Bloqueada"
    });
    private final JLabel labelContador = new JLabel("0 misiones  ordenadas por botín");
    private final DefaultTableModel modeloMisiones = Estilo.crearModelo("Misión", "Estado", "Botín", "Fallo", "Duración");
    private final JTable tablaMisiones = new JTable(modeloMisiones);

    // panel derecho
    private final JPanel panelExpediente = new JPanel(null);
    private final JLabel labelExpSubtitulo = new JLabel("EXPEDIENTE");
    private final JLabel labelExpNombre = new JLabel("Selecciona una misión");
    private final JLabel labelExpEstadoUbicacion = new JLabel("-");

    private final JLabel labelExpBotin = new JLabel("-");
    private final JLabel labelExpFallo = new JLabel("-");
    private final JLabel labelExpDuracion = new JLabel("-");

    private final JLabel labelExpPlantilla = new JLabel();
    private final JLabel labelExpMaterial = new JLabel();
    private final JLabel labelExpPrerrequisitos = new JLabel();
    private final JLabel labelExpDesbloquea = new JLabel();

    private final JButton botonEjecutar = new JButton("EJECUTAR");
    private final JButton botonEditar = new JButton("EDITAR");
    private final JButton botonImpacto = new JButton("IMPACTO");
    private final JButton botonEliminar = new JButton("ELIMINAR");

    /**
     * Crea la pantalla de gestión de misiones e inicializa sus componentes visuales.
     *
     * @param pCtrlPresentacion controlador de la capa de presentación
     */
    public VistaMisiones(CtrlPresentacion pCtrlPresentacion) {
        iCtrlPresentacion = pCtrlPresentacion;
        inicializarComponentes();
    }

    /** Configura el diseño visual, los filtros, la tabla de misiones, el panel de expediente, los botones y los eventos de la pantalla. */
    private void inicializarComponentes() {
        setLayout(null);
        setBackground(Estilo.MORADO_OSCURO);

        //cabecera
        labelTitulo.setFont(Estilo.fuenteTitulos(38f));
        labelTitulo.setForeground(Estilo.BLANCO);
        labelTitulo.setBounds(24, 16, 600, 60);
        add(labelTitulo);

        Estilo.aplicarEstiloBoton(botonNuevoGolpe, Estilo.ROSA, Estilo.ROSA_OSCURO, 16f);
        botonNuevoGolpe.setBounds(740, 24, 200, 44);
        add(botonNuevoGolpe);

        Estilo.aplicarEstiloBoton(botonVolver, Estilo.MORADO_OSCURO, Estilo.ROSA, 16f);
        botonVolver.setBounds(956, 24, 140, 44);
        add(botonVolver);

        //panel contenedor
        panelContenido.setBackground(Estilo.PANEL);
        panelContenido.setBorder(BorderFactory.createLineBorder(Estilo.BORDE_PANEL, 1));
        panelContenido.setBounds(24, 92, 1072, 514);
        add(panelContenido);

        //filtro y contador 
        labelMostrar.setFont(Estilo.fuenteTexto(Font.PLAIN, 14));
        labelMostrar.setForeground(Estilo.LAVANDA);
        labelMostrar.setBounds(16, 18, 62, 28);
        panelContenido.add(labelMostrar);

        comboEstado.setFont(Estilo.fuenteTexto(Font.PLAIN, 13));
        comboEstado.setBackground(Estilo.PANEL);
        comboEstado.setForeground(Estilo.TEXTO);
        comboEstado.setBounds(82, 16, 150, 32);
        panelContenido.add(comboEstado);

        labelContador.setFont(Estilo.fuenteTexto(Font.PLAIN, 13));
        labelContador.setForeground(Estilo.LAVANDA);
        labelContador.setHorizontalAlignment(SwingConstants.RIGHT);
        labelContador.setBounds(336, 18, 340, 28);
        panelContenido.add(labelContador);

        //tabla misiones
        Estilo.configurarTabla(tablaMisiones, 200, 120, 130, 75, 95);
        tablaMisiones.setRowHeight(32);
        tablaMisiones.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        configurarRenderersTabla();

        JScrollPane scrollTabla = new JScrollPane(tablaMisiones);
        scrollTabla.setBorder(BorderFactory.createLineBorder(Estilo.BORDE_PANEL, 1));
        scrollTabla.getViewport().setBackground(Estilo.PANEL);
        scrollTabla.setBounds(16, 60, 660, 438);
        panelContenido.add(scrollTabla);

        //panel derecho
        panelExpediente.setBackground(Estilo.PANEL);
        panelExpediente.setBorder(BorderFactory.createLineBorder(Estilo.BORDE_PANEL, 1));
        panelExpediente.setBounds(692, 16, 364, 482);
        panelContenido.add(panelExpediente);

        labelExpSubtitulo.setFont(Estilo.fuenteTexto(Font.PLAIN, 11));
        labelExpSubtitulo.setForeground(Estilo.LAVANDA);
        labelExpSubtitulo.setBounds(18, 14, 328, 16);
        panelExpediente.add(labelExpSubtitulo);

        labelExpNombre.setFont(Estilo.fuenteTitulos(24f));
        labelExpNombre.setForeground(Estilo.BLANCO);
        labelExpNombre.setBounds(18, 32, 328, 32);
        panelExpediente.add(labelExpNombre);

        labelExpEstadoUbicacion.setFont(Estilo.fuenteTexto(Font.BOLD, 13));
        labelExpEstadoUbicacion.setForeground(Estilo.LAVANDA);
        labelExpEstadoUbicacion.setBounds(18, 66, 328, 22);
        panelExpediente.add(labelExpEstadoUbicacion);

        //tarjetas métricas
        panelExpediente.add(crearTarjetaMetrica("Botín", labelExpBotin, Estilo.VERDE, 18, 100, 104, 64));
        panelExpediente.add(crearTarjetaMetrica("Fallo", labelExpFallo, Estilo.BLANCO, 130, 100, 104, 64));
        panelExpediente.add(crearTarjetaMetrica("Duración", labelExpDuracion, Estilo.BLANCO, 242, 100, 104, 64));

        //detalles
        JPanel panelDetalles = new JPanel();
        panelDetalles.setLayout(new BoxLayout(panelDetalles, BoxLayout.Y_AXIS));
        panelDetalles.setBackground(Estilo.PANEL);

        configurarLabelDetalle(labelExpPlantilla);
        configurarLabelDetalle(labelExpMaterial);
        configurarLabelDetalle(labelExpPrerrequisitos);
        configurarLabelDetalle(labelExpDesbloquea);

        panelDetalles.add(labelExpPlantilla);
        panelDetalles.add(Box.createVerticalStrut(8));
        panelDetalles.add(labelExpMaterial);
        panelDetalles.add(Box.createVerticalStrut(8));
        panelDetalles.add(labelExpPrerrequisitos);
        panelDetalles.add(Box.createVerticalStrut(8));
        panelDetalles.add(labelExpDesbloquea);

        JScrollPane scrollDetalles = new JScrollPane(panelDetalles);
        scrollDetalles.setBorder(BorderFactory.createEmptyBorder());
        scrollDetalles.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollDetalles.getViewport().setBackground(Estilo.PANEL);
        scrollDetalles.setBounds(18, 174, 328, 180);
        panelExpediente.add(scrollDetalles);

        //botones
        Estilo.aplicarEstiloBoton(botonEjecutar, Estilo.ROSA, Estilo.ROSA_OSCURO, 18f);
        botonEjecutar.setBounds(18, 366, 328, 46);
        panelExpediente.add(botonEjecutar);

        Estilo.aplicarEstiloBoton(botonEditar, Estilo.MORADO_OSCURO, Estilo.ROSA, 14f);
        botonEditar.setBounds(18, 424, 104, 40);
        panelExpediente.add(botonEditar);

        Estilo.aplicarEstiloBoton(botonImpacto, Estilo.MORADO_OSCURO, Estilo.ROSA, 14f);
        botonImpacto.setBounds(130, 424, 104, 40);
        panelExpediente.add(botonImpacto);

        Estilo.aplicarEstiloBoton(botonEliminar, Estilo.MORADO_OSCURO, Estilo.ROSA, 14f);
        botonEliminar.setBounds(242, 424, 104, 40);
        panelExpediente.add(botonEliminar);

        limpiarExpediente();

        //listeners
        botonVolver.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                actionPerformed_botonVolver(event);
            }
        });

        botonNuevoGolpe.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                actionPerformed_botonNuevoGolpe(event);
            }
        });

        comboEstado.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                actionPerformed_comboEstado(event);
            }
        });

        tablaMisiones.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent event) {
                if (!event.getValueIsAdjusting()) {
                    seleccionarFilaTabla();
                }
            }
        });

        botonEjecutar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                actionPerformed_botonEjecutar(event);
            }
        });

        botonEditar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                actionPerformed_botonEditar(event);
            }
        });

        botonImpacto.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                actionPerformed_botonImpacto(event);
            }
        });

        botonEliminar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                actionPerformed_botonEliminar(event);
            }
        });
    }

    /**
     * Recarga la tabla de misiones según el filtro de estado activo, actualiza el contador y mantiene o actualiza el expediente seleccionado.
     */
    public void actualizar() {
        String seleccionPrevia = misionSeleccionada;
        String filtroDominio = convertirFiltroEstado((String) comboEstado.getSelectedItem());

        List<String[]> misiones;
        try {
            misiones = iCtrlPresentacion.listarMisiones(filtroDominio);
        } catch (RuntimeException e) {
            mostrarError("Error al cargar las misiones", e.getMessage());
            return;
        }

        modeloMisiones.setRowCount(0);
        int filaASeleccionar = -1;

        for (int i = 0; i < misiones.size(); i++) {
            String[] m = misiones.get(i);
            String nombre = m[0];
            String estadoRaw = m[5];
            String estadoBonito = formatearEstado(estadoRaw);
            String botin = formatearBotin(m[2]);
            String fallo = formatearPorcentaje(m[3]);
            String duracion = "BLOQUEADA".equals(estadoRaw) ? "" : m[4] + " h";

            modeloMisiones.addRow(new Object[] {nombre, estadoBonito, botin, fallo, duracion});

            if (nombre.equals(seleccionPrevia)) {
                filaASeleccionar = i;
            }
        }

        int total = misiones.size();
        labelContador.setText(total + (total == 1 ? " misión" : " misiones") + ", ordenadas por botín");

        if (total == 0) {
            limpiarExpediente();
        } else {
            if (filaASeleccionar == -1) {
                filaASeleccionar = 0;
            }
            tablaMisiones.setRowSelectionInterval(filaASeleccionar, filaASeleccionar);
            cargarExpediente((String) modeloMisiones.getValueAt(filaASeleccionar, 0));
        }
    }

    //acciones
    /** Vuelve a la pantalla principal al pulsar el botón de volver. */
    private void actionPerformed_botonVolver(ActionEvent event) {
        iCtrlPresentacion.mostrarPantalla(VistaPrincipal.PANTALLA_INICIO);
    }

    /** Abre el formulario de creación de una nueva misión y recarga la lista al cerrarlo. */
    private void actionPerformed_botonNuevoGolpe(ActionEvent event) {
        iCtrlPresentacion.abrirFormularioMision(null);
        actualizar();
    }

    /** Recarga la tabla al cambiar el filtro de estado seleccionado. */
    private void actionPerformed_comboEstado(ActionEvent event) {
        actualizar();
    }

    /** Carga en el panel de expediente la misión correspondiente a la fila seleccionada en la tabla. */
    private void seleccionarFilaTabla() {
        int fila = tablaMisiones.getSelectedRow();
        if (fila >= 0) {
            String nombreClave = (String) modeloMisiones.getValueAt(fila, 0);
            cargarExpediente(nombreClave);
        }
    }

    /** Abre el diálogo de ejecución manual para la misión seleccionada y recarga la lista al cerrarlo. */
    private void actionPerformed_botonEjecutar(ActionEvent event) {
        if (misionSeleccionada == null) {
            return;
        }
        iCtrlPresentacion.abrirEjecutar(misionSeleccionada);
        actualizar();
    }

    /** Abre el formulario de edición para la misión seleccionada y recarga la lista al cerrarlo. */
    private void actionPerformed_botonEditar(ActionEvent event) {
        if (misionSeleccionada == null) {
            return;
        }
        iCtrlPresentacion.abrirFormularioMision(misionSeleccionada);
        actualizar();
    }

    /** Muestra un cuadro de diálogo con la cadena de prerrequisitos y los desbloqueos potenciales de la misión seleccionada. */
    private void actionPerformed_botonImpacto(ActionEvent event) {
        if (misionSeleccionada == null) {
            return;
        }
        try {
            List<String[]> cadena = iCtrlPresentacion.cadenaPrerrequisitos(misionSeleccionada);
            List<String[]> desbloqueos = iCtrlPresentacion.desbloqueosPotenciales(misionSeleccionada);

            StringBuilder mensaje = new StringBuilder();
            mensaje.append("CADENA DE PRERREQUISITOS (qué hay que completar antes):\n");
            if (cadena.isEmpty()) {
                mensaje.append("Ninguno (no depende de otras misiones)\n");
            } else {
                for (String[] m : cadena) {
                    mensaje.append("- ").append(m[0]).append("\n");
                }
            }

            mensaje.append("\nDESBLOQUEOS POTENCIALES (se abren si sale bien):\n");
            if (desbloqueos.isEmpty()) {
                mensaje.append("Ninguna misión nueva se desbloquea directamente\n");
            } else {
                for (String[] m : desbloqueos) {
                    mensaje.append("- ").append(m[0]).append("\n");
                }
            }

            JOptionPane.showMessageDialog(this, mensaje.toString(),
                    "Impacto de " + misionSeleccionada, JOptionPane.INFORMATION_MESSAGE);
        } catch (RuntimeException e) {
            mostrarError("Error al calcular impacto", e.getMessage());
        }
    }

    /** Pide confirmación, elimina la misión seleccionada y actualiza la pantalla. */
    private void actionPerformed_botonEliminar(ActionEvent event) {
        if (misionSeleccionada == null) {
            return;
        }
        int opcion = JOptionPane.showConfirmDialog(this,
                "¿Seguro que quieres eliminar el golpe «" + misionSeleccionada + "»?",
                "Eliminar golpe", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            iCtrlPresentacion.eliminarMision(misionSeleccionada);
            misionSeleccionada = null;
            actualizar();
        } catch (RuntimeException e) {
            mostrarError("No se puede eliminar el golpe", e.getMessage());
        }
    }

    //cargar el panel derecho
    /** Consulta los datos y detalles de la misión indicada, rellena el panel de expediente y actualiza el estado de sus botones. */
    private void cargarExpediente(String nombreClave) {
        try {
            String[] datos = iCtrlPresentacion.consultarMision(nombreClave);
            List<String[]> detalles = iCtrlPresentacion.consultarDetallesMision(nombreClave);

            misionSeleccionada = datos[0];
            String ubicacion = datos[1].isEmpty() ? "Sin ubicación" : datos[1];
            String estadoRaw = datos[5];
            String estadoBonito = formatearEstado(estadoRaw);
            String hexEstado = colorHexEstado(estadoBonito);

            labelExpNombre.setText(datos[0]);
            labelExpEstadoUbicacion.setText("<html><font color='" + hexEstado + "'>" + estadoBonito
                    + "</font><font color='#B9A3E3'>  " + ubicacion + "</font></html>");

            labelExpBotin.setText(formatearBotin(datos[2]));
            labelExpFallo.setText(formatearPorcentaje(datos[3]));
            labelExpDuracion.setText(datos[4] + " h");

            String[] vecPlantilla = detalles.get(0);
            String[] vecMaterial = detalles.get(1);
            String[] vecPrereqs = detalles.get(2);
            String[] vecDeps = detalles.get(3);

            labelExpPlantilla.setText(formatearLineaDetalle("Plantilla", formatearPlantillaHTML(vecPlantilla)));
            labelExpMaterial.setText(formatearLineaDetalle("Material", formatearMaterialHTML(vecMaterial)));
            labelExpPrerrequisitos.setText(formatearLineaDetalle("Depende de", formatearListaHTML(vecPrereqs)));
            labelExpDesbloquea.setText(formatearLineaDetalle("Desbloquea", formatearListaHTML(vecDeps)));

            boolean ejecutable = "DISPONIBLE".equals(estadoRaw) || "FALLIDA".equals(estadoRaw);
            actualizarEstadoBotonesExpediente(true, ejecutable);

        } catch (RuntimeException e) {
            mostrarError("Error al consultar la misión", e.getMessage());
            limpiarExpediente();
        }
    }

    /** Restablece el panel de expediente a su estado vacío y desactiva sus botones de acción. */
    private void limpiarExpediente() {
        misionSeleccionada = null;
        labelExpNombre.setText("Sin selección");
        labelExpEstadoUbicacion.setText("Elige un golpe de la lista");
        labelExpBotin.setText("-");
        labelExpFallo.setText("-");
        labelExpDuracion.setText("-");
        labelExpPlantilla.setText(formatearLineaDetalle("Plantilla", "-"));
        labelExpMaterial.setText(formatearLineaDetalle("Material", "-"));
        labelExpPrerrequisitos.setText(formatearLineaDetalle("Depende de", "-"));
        labelExpDesbloquea.setText(formatearLineaDetalle("Desbloquea", "-"));
        actualizarEstadoBotonesExpediente(false, false);
    }

    /** Habilita o deshabilita los botones del expediente y ajusta el estilo del botón de ejecutar según si hay selección y si es ejecutable. */
    private void actualizarEstadoBotonesExpediente(boolean haySeleccion, boolean ejecutable) {
        botonEjecutar.setEnabled(haySeleccion && ejecutable);
        botonEjecutar.setBackground(haySeleccion && ejecutable ? Estilo.ROSA : Estilo.AVISO_NEUTRO_FONDO);
        botonEjecutar.setForeground(haySeleccion && ejecutable ? Estilo.BLANCO : Estilo.BORDE_PANEL);

        botonEditar.setEnabled(haySeleccion);
        botonImpacto.setEnabled(haySeleccion);
        botonEliminar.setEnabled(haySeleccion);
    }

    //formateo interfaz
    /** Crea una tarjeta de métrica con título y etiqueta de valor posicionada en el panel. */
    private JPanel crearTarjetaMetrica(String titulo, JLabel labelValor, Color colorValor,
                                       int x, int y, int ancho, int alto) {
        JPanel tarjeta = new JPanel(null);
        tarjeta.setBackground(Estilo.PANEL);
        tarjeta.setBorder(BorderFactory.createLineBorder(Estilo.BORDE_PANEL, 1));
        tarjeta.setBounds(x, y, ancho, alto);

        JLabel labelTituloTarjeta = new JLabel(titulo);
        labelTituloTarjeta.setFont(Estilo.fuenteTexto(Font.PLAIN, 11));
        labelTituloTarjeta.setForeground(Estilo.LAVANDA);
        labelTituloTarjeta.setBounds(10, 8, ancho - 20, 16);
        tarjeta.add(labelTituloTarjeta);

        labelValor.setFont(Estilo.fuenteTexto(Font.BOLD, 16));
        labelValor.setForeground(colorValor);
        labelValor.setBounds(10, 28, ancho - 20, 26);
        tarjeta.add(labelValor);

        return tarjeta;
    }

    /** Aplica la fuente, el color y la alineación comunes a una etiqueta de detalle del expediente. */
    private void configurarLabelDetalle(JLabel label) {
        label.setFont(Estilo.fuenteTexto(Font.PLAIN, 13));
        label.setForeground(Estilo.TEXTO);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    /** Configura los renderizadores de la tabla de misiones para colorear el estado y alinear a la derecha las columnas numéricas. */
    private void configurarRenderersTabla() {
        //columna estado
        tablaMisiones.getColumnModel().getColumn(1).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String estado = value != null ? value.toString() : "";
                if (!isSelected) {
                    c.setForeground(colorEstado(estado));
                }
                return c;
            }
        });

        //columnas metricas
        DefaultTableCellRenderer derecha = new DefaultTableCellRenderer();
        derecha.setHorizontalAlignment(SwingConstants.RIGHT);
        derecha.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));
        tablaMisiones.getColumnModel().getColumn(2).setCellRenderer(derecha);
        tablaMisiones.getColumnModel().getColumn(3).setCellRenderer(derecha);
        tablaMisiones.getColumnModel().getColumn(4).setCellRenderer(derecha);
    }

    /** Envuelve una etiqueta y su contenido HTML en un bloque formateado para el panel de expediente. */
    private static String formatearLineaDetalle(String etiqueta, String contenidoHtml) {
        return "<html><div style='width: 235px;'><font color='#B9A3E3'>" + etiqueta + "  </font>"
                + contenidoHtml + "</div></html>";
    }

    /** Formatea el vector de plantilla de roles como texto HTML legible separado por comas. */
    private static String formatearPlantillaHTML(String[] vecPlantilla) {
        if (vecPlantilla == null || vecPlantilla.length == 0) {
            return "<font color='#ECE6F5'>-</font>";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i + 1 < vecPlantilla.length; i += 2) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(vecPlantilla[i + 1]).append(" ").append(capitalizar(vecPlantilla[i]));
        }
        return "<font color='#ECE6F5'>" + sb + "</font>";
    }

    /** Formatea el vector de material requerido en HTML destacando en naranja los objetos con stock insuficiente. */
    private static String formatearMaterialHTML(String[] vecMaterial) {
        if (vecMaterial == null || vecMaterial.length == 0) {
            return "<font color='#ECE6F5'>-</font>";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i + 2 < vecMaterial.length; i += 3) {
            sb.append("<br>- ");
            String objeto = vecMaterial[i];
            int necesario = Integer.parseInt(vecMaterial[i + 1]);
            int enStock = Integer.parseInt(vecMaterial[i + 2]);
            if (enStock < necesario) {
                sb.append("<font color='#F2B37E'>")
                  .append(objeto).append(" x").append(necesario)
                  .append(" (stock: ").append(enStock).append(")</font>");
            } else {
                sb.append("<font color='#ECE6F5'>")
                  .append(objeto).append(" x").append(necesario)
                  .append("</font>");
            }
        }
        return sb.toString();
    }

    /** Formatea un vector de nombres de misiones como texto HTML separado por comas. */
    private static String formatearListaHTML(String[] nombres) {
        if (nombres == null || nombres.length == 0) {
            return "<font color='#ECE6F5'>-</font>";
        }
        return "<font color='#ECE6F5'>" + String.join(", ", nombres) + "</font>";
    }

    /** Convierte la opción seleccionada en el filtro de estado al valor esperado por el dominio, o {@code null} si son todas. */
    private static String convertirFiltroEstado(String seleccion) {
        if (seleccion == null || "Todas".equals(seleccion)) {
            return null;
        }
        if ("En curso".equals(seleccion)) {
            return "EN_CURSO";
        }
        return seleccion.toUpperCase(Locale.ROOT);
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

    /** Devuelve el código de color hexadecimal asociado al estado formateado de la misión. */
    private static String colorHexEstado(String estadoBonito) {
        switch (estadoBonito) {
            case "Disponible":
                return "#7CDB8A";
            case "Fallida":
                return "#F2B37E";
            case "Completada":
                return "#ECE6F5";
            default:
                return "#B9A3E3";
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