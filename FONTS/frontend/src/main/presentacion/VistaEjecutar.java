package presentacion;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Frame;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * Diálogo que se abre desde VistaMisiones para ejecutar una misión de forma manual. 
 * Muestra el resumen de la misión y permite elegir un secuaz libre para cada puesto de la plantilla, incluso fuera de su especialidad. 
 * Con el equipo elegido muestra la probabilidad de éxito y compara el material que necesita la misión con el que se tiene,
 * si falta, indica cuánto cuesta, y ese material se compra automáticamente al ejecutar la misión. 
 *
 * @author Adrià
 */
public class VistaEjecutar extends JDialog {

    private final CtrlPresentacion iCtrlPresentacion;
    private final String misionNombre;

    private long costeMaterialFaltante = 0;

    //cabecera
    private final JLabel labelTitulo = new JLabel();
    private final JLabel labelResumen = new JLabel();

    //panel equipo
    private final JPanel listaPuestos = new JPanel();
    private final Map<String, List<JComboBox<OpcionSecuaz>>> combosPorRol = new LinkedHashMap<>();
    private final JLabel labelAvisoEspecialidad = new JLabel();

    //panel probabilidad
    private final JLabel labelProbabilidad = new JLabel("--");
    private final JLabel labelEstadoEquipo = new JLabel();

    //panel material
    private final DefaultTableModel modeloMaterial = Estilo.crearModelo("Material", "Necesita", "Tienes");
    private final JTable tablaMaterial = new JTable(modeloMaterial);
    private final List<Boolean> filasMaterialFaltante = new ArrayList<>();
    private final JLabel labelAvisoMaterial = new JLabel();

    //botones
    private final JButton botonCancelar = new JButton("CANCELAR");
    private final JButton botonEjecutar = new JButton("¡A POR ELLOS!");

    /**
     * Crea el diálogo de ejecución manual para la misión indicada, carga sus datos y calcula el estado inicial del equipo.
     *
     * @param owner ventana padre del diálogo
     * @param pCtrlPresentacion controlador de la capa de presentación
     * @param nombreClave nombre en clave de la misión que se va a ejecutar
     */
    public VistaEjecutar(Frame owner, CtrlPresentacion pCtrlPresentacion, String nombreClave) {
        super(owner, true);
        iCtrlPresentacion = pCtrlPresentacion;
        misionNombre = nombreClave;

        inicializarComponentes();
        cargarDatosMision();
        recalcularEstado();
        setLocationRelativeTo(owner);
    }

    /** Configura el tamaño, el diseño visual, los paneles, los controles y los eventos del diálogo. */
    private void inicializarComponentes() {
        setUndecorated(true);
        setSize(940, 540);

        JPanel panelRaiz = new JPanel(null);
        panelRaiz.setBackground(Estilo.MORADO_OSCURO);
        panelRaiz.setBorder(BorderFactory.createLineBorder(Estilo.BLANCO, 2));
        setContentPane(panelRaiz);

        //cabecera
        labelTitulo.setText("EJECUTAR - " + misionNombre);
        labelTitulo.setFont(Estilo.fuenteTitulos(26f));
        labelTitulo.setForeground(Estilo.BLANCO);
        labelTitulo.setBounds(24, 14, 892, 32);
        panelRaiz.add(labelTitulo);

        labelResumen.setFont(Estilo.fuenteTexto(Font.PLAIN, 13));
        labelResumen.setForeground(Estilo.LAVANDA);
        labelResumen.setBounds(24, 48, 892, 22);
        panelRaiz.add(labelResumen);

        //panel equipo
        JPanel panelEquipo = crearTarjetaSeccion("EQUIPO", 24, 82, 468, 384);
        panelRaiz.add(panelEquipo);

        JLabel labelSubEquipo = new JLabel(
                "Elige un secuaz libre para cada puesto.");
        labelSubEquipo.setFont(Estilo.fuenteTexto(Font.PLAIN, 11));
        labelSubEquipo.setForeground(Estilo.LAVANDA);
        labelSubEquipo.setBounds(16, 36, 436, 18);
        panelEquipo.add(labelSubEquipo);

        listaPuestos.setLayout(new BoxLayout(listaPuestos, BoxLayout.Y_AXIS));
        listaPuestos.setBackground(Estilo.PANEL);
        listaPuestos.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));

        JScrollPane scrollPuestos = new JScrollPane(listaPuestos);
        scrollPuestos.setBorder(BorderFactory.createLineBorder(Estilo.LINEA_TABLA, 1));
        scrollPuestos.getViewport().setBackground(Estilo.PANEL);
        scrollPuestos.setBounds(16, 62, 436, 268);
        panelEquipo.add(scrollPuestos);

        labelAvisoEspecialidad.setFont(Estilo.fuenteTexto(Font.PLAIN, 12));
        labelAvisoEspecialidad.setForeground(Estilo.NARANJA);
        labelAvisoEspecialidad.setVerticalAlignment(SwingConstants.TOP);
        labelAvisoEspecialidad.setBounds(16, 338, 436, 36);
        panelEquipo.add(labelAvisoEspecialidad);

        //panel probabilidad exito
        JPanel panelProb = crearTarjetaSeccion("PROBABILIDAD DE ÉXITO", 508, 82, 408, 126);
        panelRaiz.add(panelProb);

        labelProbabilidad.setFont(Estilo.fuenteTitulos(42f));
        labelProbabilidad.setForeground(Estilo.VERDE);
        labelProbabilidad.setBounds(16, 40, 126, 54);
        panelProb.add(labelProbabilidad);

        labelEstadoEquipo.setFont(Estilo.fuenteTexto(Font.PLAIN, 13));
        labelEstadoEquipo.setForeground(Estilo.LAVANDA);
        labelEstadoEquipo.setVerticalAlignment(SwingConstants.CENTER);
        labelEstadoEquipo.setBounds(146, 40, 246, 58);
        panelProb.add(labelEstadoEquipo);

        //panel material
        JPanel panelMaterial = crearTarjetaSeccion("MATERIAL", 508, 220, 408, 246);
        panelRaiz.add(panelMaterial);

        Estilo.configurarTabla(tablaMaterial, 226, 72, 72);
        tablaMaterial.setFont(Estilo.fuenteTexto(Font.PLAIN, 12));
        tablaMaterial.setRowSelectionAllowed(false);
        configurarRenderersMaterial();

        JScrollPane scrollMaterial = new JScrollPane(tablaMaterial);
        scrollMaterial.setBorder(BorderFactory.createLineBorder(Estilo.LINEA_TABLA, 1));
        scrollMaterial.getViewport().setBackground(Estilo.PANEL);
        scrollMaterial.setBounds(16, 38, 376, 124);
        panelMaterial.add(scrollMaterial);

        labelAvisoMaterial.setFont(Estilo.fuenteTexto(Font.PLAIN, 12));
        labelAvisoMaterial.setForeground(Estilo.LAVANDA);
        labelAvisoMaterial.setVerticalAlignment(SwingConstants.TOP);

        JScrollPane scrollAvisoMaterial = new JScrollPane(labelAvisoMaterial);
        scrollAvisoMaterial.setBorder(BorderFactory.createEmptyBorder());
        scrollAvisoMaterial.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollAvisoMaterial.getViewport().setBackground(Estilo.PANEL);
        scrollAvisoMaterial.setBounds(16, 168, 376, 70);
        panelMaterial.add(scrollAvisoMaterial);

        //botones inferiores
        Estilo.aplicarEstiloBoton(botonCancelar, Estilo.MORADO_OSCURO, Estilo.ROSA, 15f);
        botonCancelar.setBounds(604, 480, 136, 44);
        panelRaiz.add(botonCancelar);

        Estilo.aplicarEstiloBoton(botonEjecutar, Estilo.ROSA, Estilo.ROSA_OSCURO, 15f);
        botonEjecutar.setBounds(752, 480, 164, 44);
        panelRaiz.add(botonEjecutar);

        //listeners
        botonCancelar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                actionPerformed_botonCancelar(event);
            }
        });

        botonEjecutar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                actionPerformed_botonEjecutar(event);
            }
        });
    }

    /** Carga el resumen de la misión, crea los desplegables de cada puesto y rellena la tabla de material requerido. */
    private void cargarDatosMision() {
        try {
            String[] datos = iCtrlPresentacion.consultarMision(misionNombre);
            List<String[]> detalles = iCtrlPresentacion.consultarDetallesMision(misionNombre);
            List<String[]> secuacesLibres = iCtrlPresentacion.listarSecuaces(null, "LIBRE");

            String[] vecPlantilla = detalles.get(0);
            String[] vecMaterial = detalles.get(1);

            //resumen superior
            String botin = formatearBotin(datos[2]);
            String fallo = formatearPorcentaje(datos[3]);
            String duracion = datos[4] + " h";
            String plantillaTxt = formatearPlantillaTexto(vecPlantilla);

            labelResumen.setText("<html>Botín <font color='#7CDB8A'>" + botin
                    + "</font>  ·  Fallo base <font color='#ECE6F5'>" + fallo
                    + "</font>  ·  Dura <font color='#ECE6F5'>" + duracion
                    + "</font>  ·  Plantilla: <font color='#ECE6F5'>" + plantillaTxt + "</font></html>");

            //puestos de equipo
            for (int i = 0; i + 1 < vecPlantilla.length; i += 2) {
                String rol = vecPlantilla[i];
                int cantidad = Integer.parseInt(vecPlantilla[i + 1]);
                List<JComboBox<OpcionSecuaz>> listaCombos = new ArrayList<>();

                for (int puesto = 1; puesto <= cantidad; puesto++) {
                    String etiquetaPuesto = capitalizar(rol) + (cantidad > 1 ? " " + puesto : "");
                    JComboBox<OpcionSecuaz> combo = crearComboPuesto(rol, secuacesLibres);
                    listaCombos.add(combo);

                    JPanel fila = new JPanel(new BorderLayout(10, 0));
                    fila.setBackground(Estilo.PANEL);
                    fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
                    fila.setBorder(BorderFactory.createEmptyBorder(3, 0, 3, 0));

                    JLabel labelPuesto = new JLabel(etiquetaPuesto);
                    labelPuesto.setFont(Estilo.fuenteTexto(Font.BOLD, 13));
                    labelPuesto.setForeground(Estilo.TEXTO);
                    labelPuesto.setPreferredSize(new Dimension(126, 28));

                    fila.add(labelPuesto, BorderLayout.WEST);
                    fila.add(combo, BorderLayout.CENTER);

                    listaPuestos.add(fila);
                    listaPuestos.add(Box.createVerticalStrut(4));
                }
                combosPorRol.put(rol, listaCombos);
            }

            //material necesario
            modeloMaterial.setRowCount(0);
            filasMaterialFaltante.clear();
            List<String> faltantesTexto = new ArrayList<>();

            for (int i = 0; i + 2 < vecMaterial.length; i += 3) {
                String objeto = vecMaterial[i];
                int necesario = Integer.parseInt(vecMaterial[i + 1]);
                int enStock = Integer.parseInt(vecMaterial[i + 2]);
                boolean falta = enStock < necesario;

                modeloMaterial.addRow(new Object[] {objeto, necesario, enStock});
                filasMaterialFaltante.add(falta);

                if (falta) {
                    int diff = necesario - enStock;
                    faltantesTexto.add(diff + " " + objeto);
                }
            }

            costeMaterialFaltante = iCtrlPresentacion.consultarCosteMaterialFaltante(misionNombre);

            if (vecMaterial.length == 0) {
                labelAvisoMaterial.setForeground(Estilo.LAVANDA);
                labelAvisoMaterial.setText("Este golpe no requiere material especial.");
            } else if (costeMaterialFaltante > 0) {
                labelAvisoMaterial.setForeground(Estilo.NARANJA);
                labelAvisoMaterial.setText("<html><div style='width: 270px;'>Faltan:<br>- "
                        + String.join("<br>- ", faltantesTexto)
                        + "<br>Al ejecutar se comprarán por <b>" + formatearBotin(String.valueOf(costeMaterialFaltante))
                        + "</b>.</div></html>");
            } else {
                labelAvisoMaterial.setForeground(Estilo.VERDE);
                labelAvisoMaterial.setText("Tienes todo el material necesario en el almacén.");
            }

        } catch (RuntimeException e) {
            mostrarError("Error al cargar el golpe", e.getMessage());
        }
    }

    /** Crea el desplegable de un puesto colocando primero a los secuaces libres cuya especialidad coincide con el rol. */
    private JComboBox<OpcionSecuaz> crearComboPuesto(String rolPuesto, List<String[]> secuacesLibres) {
        JComboBox<OpcionSecuaz> combo = new JComboBox<>();
        combo.setFont(Estilo.fuenteTexto(Font.PLAIN, 12));
        combo.setBackground(Estilo.MORADO_OSCURO);
        combo.setForeground(Estilo.TEXTO);

        combo.addItem(new OpcionSecuaz(-1, "", ""));

        //primero los secuaces libres de la especialidad del puesto
        for (String[] s : secuacesLibres) {
            if (rolPuesto.equalsIgnoreCase(s[3])) {
                combo.addItem(new OpcionSecuaz(Integer.parseInt(s[0]), s[1], s[3]));
            }
        }
        //despues el resto de secuaces libres
        for (String[] s : secuacesLibres) {
            if (!rolPuesto.equalsIgnoreCase(s[3])) {
                combo.addItem(new OpcionSecuaz(Integer.parseInt(s[0]), s[1], s[3]));
            }
        }

        combo.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                recalcularEstado();
            }
        });

        return combo;
    }

    /** Recalcula la probabilidad de éxito, actualiza los avisos y habilita o deshabilita el botón de ejecutar según la asignación actual. */
    private void recalcularEstado() {
        Map<String, List<Integer>> asignacion = new LinkedHashMap<>();
        boolean incompleto = false;
        String avisoFueraRol = null;

        for (Map.Entry<String, List<JComboBox<OpcionSecuaz>>> entry : combosPorRol.entrySet()) {
            String rolPuesto = entry.getKey();
            List<Integer> ids = new ArrayList<>();

            for (JComboBox<OpcionSecuaz> combo : entry.getValue()) {
                OpcionSecuaz sel = (OpcionSecuaz) combo.getSelectedItem();
                if (sel == null || sel.id < 0) {
                    incompleto = true;
                } else {
                    ids.add(sel.id);
                    if (avisoFueraRol == null && !rolPuesto.equalsIgnoreCase(sel.especialidad)) {
                        avisoFueraRol = sel.nombre + " es " + capitalizar(sel.especialidad)
                                + ": en un puesto de " + capitalizar(rolPuesto) + " baja la probabilidad.";
                    }
                }
            }
            asignacion.put(rolPuesto, ids);
        }

        labelAvisoEspecialidad.setText(avisoFueraRol != null ? "<html>" + avisoFueraRol + "</html>" : "");

        if (incompleto) {
            labelProbabilidad.setText("-");
            labelProbabilidad.setForeground(Estilo.LAVANDA);
            labelEstadoEquipo.setForeground(Estilo.LAVANDA);
            labelEstadoEquipo.setText("<html>Asigna un secuaz a todos los puestos para calcular el éxito.</html>");
            actualizarBotonEjecutar(false);
            return;
        }

        try {
            double prob = iCtrlPresentacion.previsualizarProbabilidad(misionNombre, asignacion);
            double porcentaje = (prob <= 1.0) ? prob * 100.0 : prob;

            labelProbabilidad.setText(Math.round(porcentaje) + "%");
            labelProbabilidad.setForeground(porcentaje >= 50.0 ? Estilo.VERDE : Estilo.NARANJA);
            labelEstadoEquipo.setForeground(Estilo.LAVANDA);
            labelEstadoEquipo.setText("con este equipo");
            actualizarBotonEjecutar(true);
        } catch (RuntimeException e) {
            labelProbabilidad.setText("--");
            labelProbabilidad.setForeground(Estilo.NARANJA);
            labelEstadoEquipo.setForeground(Estilo.NARANJA);
            labelEstadoEquipo.setText("<html>" + e.getMessage() + "</html>");
            actualizarBotonEjecutar(false);
        }
    }

    //acciones
    /** Cierra el diálogo al pulsar el botón de cancelar. */
    private void actionPerformed_botonCancelar(ActionEvent event) {
        dispose();
    }

    /** Compra el material faltante si procede, inicia la ejecución de la misión y cierra el diálogo. */
    private void actionPerformed_botonEjecutar(ActionEvent event) {
        Map<String, List<Integer>> asignacion = recogerAsignacion();

        try {
            if (costeMaterialFaltante > 0) {
                String costeTxt = formatearBotin(String.valueOf(costeMaterialFaltante));
                int resp = JOptionPane.showConfirmDialog(this,
                        "Faltan " + costeTxt + " de material. ¿Lo compro y lanzo el golpe?",
                        "Comprar material faltante", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
                if (resp != JOptionPane.YES_OPTION) {
                    return;
                }
                if (!iCtrlPresentacion.comprarMaterialFaltante(misionNombre)) {
                    mostrarError("Sin fondos suficientes",
                            "No tienes dinero suficiente en la caja para comprar el material que falta (" + costeTxt + ").");
                    return;
                }
            }

            iCtrlPresentacion.ejecutarMision(misionNombre, asignacion);
            JOptionPane.showMessageDialog(this,
                    "¡Golpe en marcha! La banda ya está operando en «" + misionNombre + "».",
                    "Golpe iniciado", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (RuntimeException e) {
            mostrarError("No se ha podido iniciar el golpe", e.getMessage());
        }
    }

    /** Recoge los identificadores de los secuaces seleccionados en los desplegables agrupados por rol. */
    private Map<String, List<Integer>> recogerAsignacion() {
        Map<String, List<Integer>> asignacion = new LinkedHashMap<>();
        for (Map.Entry<String, List<JComboBox<OpcionSecuaz>>> entry : combosPorRol.entrySet()) {
            List<Integer> ids = new ArrayList<>();
            for (JComboBox<OpcionSecuaz> combo : entry.getValue()) {
                OpcionSecuaz sel = (OpcionSecuaz) combo.getSelectedItem();
                if (sel != null && sel.id >= 0) {
                    ids.add(sel.id);
                }
            }
            asignacion.put(entry.getKey(), ids);
        }
        return asignacion;
    }

    //auxiliares
    /** Habilita o deshabilita el botón de ejecutar y ajusta sus colores. */
    private void actualizarBotonEjecutar(boolean activo) {
        botonEjecutar.setEnabled(activo);
        botonEjecutar.setBackground(activo ? Estilo.ROSA : Estilo.AVISO_NEUTRO_FONDO);
        botonEjecutar.setForeground(activo ? Estilo.BLANCO : Estilo.BORDE_PANEL);
    }

    /** Crea un panel con borde y título para una sección del diálogo. */
    private JPanel crearTarjetaSeccion(String titulo, int x, int y, int ancho, int alto) {
        JPanel panel = new JPanel(null);
        panel.setBackground(Estilo.PANEL);
        panel.setBorder(BorderFactory.createLineBorder(Estilo.BORDE_PANEL, 1));
        panel.setBounds(x, y, ancho, alto);

        JLabel label = new JLabel(titulo);
        label.setFont(Estilo.fuenteTitulos(18f));
        label.setForeground(Estilo.BLANCO);
        label.setBounds(16, 12, ancho - 32, 22);
        panel.add(label);

        return panel;
    }

    /** Configura el renderizador de la tabla de material para alinear columnas y resaltar en naranja los objetos que faltan. */
    private void configurarRenderersMaterial() {
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(column == 0 ? SwingConstants.LEFT : SwingConstants.RIGHT);
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                if (!isSelected) {
                    boolean falta = row < filasMaterialFaltante.size() && filasMaterialFaltante.get(row);
                    c.setForeground(falta ? Estilo.NARANJA : Estilo.TEXTO);
                }
                return c;
            }
        };

        for (int col = 0; col < 3; col++) {
            tablaMaterial.getColumnModel().getColumn(col).setCellRenderer(renderer);
        }
    }

    /** Formatea el vector de plantilla de roles en un texto legible separado por comas. */
    private static String formatearPlantillaTexto(String[] vecPlantilla) {
        if (vecPlantilla == null || vecPlantilla.length == 0) {
            return "-";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i + 1 < vecPlantilla.length; i += 2) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(vecPlantilla[i + 1]).append(" ").append(capitalizar(vecPlantilla[i]));
        }
        return sb.toString();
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

    /** Elemento auxiliar de los desplegables de equipo que guarda el identificador, nombre y especialidad de un secuaz. */
    private static class OpcionSecuaz {
        final int id;
        final String nombre;
        final String especialidad;

        /** Crea una opción de secuaz para los desplegables de asignación. */
        OpcionSecuaz(int id, String nombre, String especialidad) {
            this.id = id;
            this.nombre = nombre;
            this.especialidad = especialidad;
        }

        /** Devuelve el texto visible del secuaz en el desplegable, o un marcador si no hay selección. */
        @Override
        public String toString() {
            if (id < 0) {
                return "- Selecciona secuaz -";
            }
            return nombre + " · " + capitalizar(especialidad);
        }
    }
}