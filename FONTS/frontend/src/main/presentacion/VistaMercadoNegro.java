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
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * Pantalla "Mercado negro": catálogo de artículos con su precio y stock.
 * A la derecha, la ficha del artículo elegido con un selector de cantidad,
 * el coste total previsto y el botón COMPRAR, que paga con la caja del Don.
 *
 * @author Pol
 */
public class VistaMercadoNegro extends JPanel {

    private static final String[] CATEGORIAS_TEXTO = {
            "Todas", "Vehículo", "Arma", "Herramienta", "Disfraz", "Electrónica"
    };
    private static final String[] CATEGORIAS_DOMINIO = {
            null, "VEHICULO", "ARMA", "HERRAMIENTA", "DISFRAZ", "ELECTRONICA"
    };
    private static final int COLUMNA_PRECIO = 3;
    private static final int COLUMNA_STOCK = 4;

    private final CtrlPresentacion iCtrlPresentacion;

    private final List<String> nombresArticulos = new ArrayList<>();
    private String articuloSeleccionado = null;

    private final JLabel labelTitulo = new JLabel("MERCADO NEGRO");
    private final JLabel labelCaja = new JLabel();
    private final JButton botonVolver = new JButton("VOLVER");

    private final JPanel panelContenido = new JPanel(null);
    private final JComboBox<String> comboCategoria = new JComboBox<>(CATEGORIAS_TEXTO);
    private final JLabel labelNumArticulos = new JLabel("0 artículos");
    private final DefaultTableModel modeloArticulos =
            Estilo.crearModelo("Artículo", "Categoría", "Uso", "Precio", "Stock");
    private final JTable tablaArticulos = new JTable(modeloArticulos);

    private final JPanel panelFicha = new JPanel(null);
    private final JLabel labelNombre = new JLabel();
    private final JLabel labelCategoriaUso = new JLabel();
    private final JLabel labelDescripcion = new JLabel();
    private final JLabel labelPrecio = new JLabel();
    private final JLabel labelStock = new JLabel();
    private final JPanel tarjetaPrecio;
    private final JPanel tarjetaStock;
    private final JSpinner spinnerCantidad = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
    private final JLabel labelTotal = new JLabel("—");
    private final JButton botonComprar = new JButton("COMPRAR");

    /**
     * Crea la pantalla y coloca todos sus componentes.
     *
     * @param pCtrlPresentacion controlador de presentación, al que la vista pide todos los datos
     */
    public VistaMercadoNegro(CtrlPresentacion pCtrlPresentacion) {
        iCtrlPresentacion = pCtrlPresentacion;
        tarjetaPrecio = crearTarjeta("Precio / unidad", labelPrecio, Estilo.VERDE, 18);
        tarjetaStock = crearTarjeta("Tienes", labelStock, Estilo.BLANCO, 176);
        inicializarComponentes();
    }

    /** Configura el diseño visual, el filtro de categoría, la tabla de artículos, la ficha de compra, los botones y los eventos de la pantalla. */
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

        JLabel labelCategoria = new JLabel("Categoría");
        labelCategoria.setFont(Estilo.fuenteTexto(Font.PLAIN, 14));
        labelCategoria.setForeground(Estilo.LAVANDA);
        labelCategoria.setBounds(16, 18, 76, 28);
        panelContenido.add(labelCategoria);

        comboCategoria.setFont(Estilo.fuenteTexto(Font.PLAIN, 13));
        Estilo.aplicarColoresSelector(comboCategoria, Estilo.PANEL);
        comboCategoria.setBounds(96, 16, 140, 32);
        panelContenido.add(comboCategoria);

        labelNumArticulos.setFont(Estilo.fuenteTexto(Font.PLAIN, 13));
        labelNumArticulos.setForeground(Estilo.LAVANDA);
        labelNumArticulos.setHorizontalAlignment(SwingConstants.RIGHT);
        labelNumArticulos.setBounds(500, 18, 200, 28);
        panelContenido.add(labelNumArticulos);

        Estilo.configurarTabla(tablaArticulos, 220, 120, 120, 120, 104);
        tablaArticulos.setRowHeight(36);
        tablaArticulos.setShowVerticalLines(false);
        tablaArticulos.setIntercellSpacing(new Dimension(0, 1));
        tablaArticulos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaArticulos.setDefaultRenderer(Object.class, new RendererArticulos());

        JScrollPane scrollTabla = new JScrollPane(tablaArticulos);
        scrollTabla.setBorder(BorderFactory.createLineBorder(Estilo.BORDE_PANEL, 1));
        scrollTabla.getViewport().setBackground(Estilo.PANEL);
        scrollTabla.setBounds(16, 60, 684, 438);
        panelContenido.add(scrollTabla);

        panelFicha.setBackground(Estilo.AVISO_NEUTRO_FONDO);
        panelFicha.setBorder(BorderFactory.createLineBorder(Estilo.BORDE_PANEL, 1));
        panelFicha.setBounds(716, 16, 340, 482);
        panelContenido.add(panelFicha);

        JLabel labelSubtituloFicha = new JLabel("ARTÍCULO");
        labelSubtituloFicha.setFont(Estilo.fuenteTexto(Font.PLAIN, 11));
        labelSubtituloFicha.setForeground(Estilo.LAVANDA);
        labelSubtituloFicha.setBounds(18, 14, 304, 16);
        panelFicha.add(labelSubtituloFicha);

        labelNombre.setFont(Estilo.fuenteTitulos(22f));
        labelNombre.setForeground(Estilo.BLANCO);
        labelNombre.setBounds(18, 32, 304, 30);
        panelFicha.add(labelNombre);

        labelCategoriaUso.setFont(Estilo.fuenteTexto(Font.PLAIN, 12));
        labelCategoriaUso.setForeground(Estilo.LAVANDA);
        labelCategoriaUso.setBounds(18, 62, 304, 18);
        panelFicha.add(labelCategoriaUso);

        labelDescripcion.setFont(Estilo.fuenteTexto(Font.PLAIN, 13));
        labelDescripcion.setForeground(Estilo.TEXTO);
        labelDescripcion.setVerticalAlignment(SwingConstants.TOP);
        labelDescripcion.setBounds(18, 88, 304, 60);
        panelFicha.add(labelDescripcion);

        panelFicha.add(tarjetaPrecio);
        panelFicha.add(tarjetaStock);

        JLabel labelCantidad = new JLabel("Cantidad");
        labelCantidad.setFont(Estilo.fuenteTexto(Font.PLAIN, 14));
        labelCantidad.setForeground(Estilo.LAVANDA);
        labelCantidad.setBounds(18, 330, 120, 34);
        panelFicha.add(labelCantidad);

        spinnerCantidad.setFont(Estilo.fuenteTexto(Font.PLAIN, 14));
        spinnerCantidad.setBorder(BorderFactory.createLineBorder(Estilo.BORDE_PANEL, 1));
        JTextField editorCantidad = ((JSpinner.DefaultEditor) spinnerCantidad.getEditor()).getTextField();
        editorCantidad.setBackground(Estilo.PANEL);
        editorCantidad.setForeground(Estilo.TEXTO);
        editorCantidad.setCaretColor(Estilo.BLANCO);
        spinnerCantidad.setBounds(222, 330, 100, 34);
        panelFicha.add(spinnerCantidad);

        JPanel separador = new JPanel();
        separador.setBackground(Estilo.BORDE_PANEL);
        separador.setBounds(18, 374, 304, 1);
        panelFicha.add(separador);

        JLabel labelTituloTotal = new JLabel("Total");
        labelTituloTotal.setFont(Estilo.fuenteTexto(Font.PLAIN, 14));
        labelTituloTotal.setForeground(Estilo.LAVANDA);
        labelTituloTotal.setBounds(18, 382, 120, 34);
        panelFicha.add(labelTituloTotal);

        labelTotal.setFont(Estilo.fuenteTitulos(28f));
        labelTotal.setForeground(Estilo.VERDE);
        labelTotal.setHorizontalAlignment(SwingConstants.RIGHT);
        labelTotal.setBounds(122, 378, 200, 40);
        panelFicha.add(labelTotal);

        Estilo.aplicarEstiloBoton(botonComprar, Estilo.ROSA, Estilo.ROSA_OSCURO, 18f);
        botonComprar.setBounds(18, 424, 304, 46);
        panelFicha.add(botonComprar);

        limpiarFicha();

        botonVolver.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                actionPerformed_botonVolver(event);
            }
        });
        comboCategoria.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                actionPerformed_comboCategoria(event);
            }
        });
        tablaArticulos.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent event) {
                valueChanged_tablaArticulos(event);
            }
        });
        spinnerCantidad.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent event) {
                stateChanged_spinnerCantidad(event);
            }
        });
        botonComprar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                actionPerformed_botonComprar(event);
            }
        });
    }

    /**
     * Vuelve a pedir el catálogo y la caja del Don y refresca la tabla y la ficha.
     */
    public void actualizar() {
        actualizarCaja();
        String seleccionPrevia = articuloSeleccionado;

        List<String[]> articulos;
        try {
            articulos = iCtrlPresentacion.consultarMercadoNegro(
                    CATEGORIAS_DOMINIO[comboCategoria.getSelectedIndex()]);
        } catch (RuntimeException e) {
            mostrarError("No se ha podido cargar el mercado", e.getMessage());
            return;
        }

        modeloArticulos.setRowCount(0);
        nombresArticulos.clear();
        int filaPrevia = -1;
        for (String[] a : articulos) {
            if (a[0].equals(seleccionPrevia)) {
                filaPrevia = nombresArticulos.size();
            }
            nombresArticulos.add(a[0]);
            modeloArticulos.addRow(new Object[] {
                    a[0],
                    textoCategoria(a[4]),
                    textoUso(a[3]),
                    formatearDinero(Long.parseLong(a[2])),
                    a[5]
            });
        }

        int total = articulos.size();
        labelNumArticulos.setText(total + (total == 1 ? " artículo" : " artículos"));

        if (filaPrevia >= 0) {
            tablaArticulos.setRowSelectionInterval(filaPrevia, filaPrevia);
            tablaArticulos.scrollRectToVisible(tablaArticulos.getCellRect(filaPrevia, 0, true));
        } else {
            limpiarFicha();
        }
    }


    /** Vuelve a la pantalla principal al pulsar el botón de volver. */
    private void actionPerformed_botonVolver(ActionEvent event) {
        iCtrlPresentacion.mostrarPantalla(VistaPrincipal.PANTALLA_INICIO);
    }

    /** Recarga la tabla al cambiar el filtro de categoría. */
    private void actionPerformed_comboCategoria(ActionEvent event) {
        actualizar();
    }

    /** Muestra la ficha del artículo de la fila seleccionada o la vacía si no hay ninguna fila seleccionada. */
    private void valueChanged_tablaArticulos(ListSelectionEvent event) {
        if (event.getValueIsAdjusting()) {
            return;
        }
        int fila = tablaArticulos.getSelectedRow();
        if (fila >= 0 && fila < nombresArticulos.size()) {
            mostrarArticulo(nombresArticulos.get(fila));
        } else {
            limpiarFicha();
        }
    }

    /** Recalcula el total de la compra al cambiar la cantidad. */
    private void stateChanged_spinnerCantidad(ChangeEvent event) {
        actualizarTotal();
    }

    /** Pide confirmación y compra la cantidad elegida del artículo seleccionado con la caja del Don; avisa si no se puede. */
    private void actionPerformed_botonComprar(ActionEvent event) {
        if (articuloSeleccionado == null) {
            return;
        }
        int cantidad = (Integer) spinnerCantidad.getValue();
        int opcion = JOptionPane.showConfirmDialog(this,
                "¿Comprar " + cantidad + " × " + articuloSeleccionado + " por " + labelTotal.getText() + "?",
                "Comprar", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (!iCtrlPresentacion.pagarArticulo(articuloSeleccionado, cantidad)) {
                JOptionPane.showMessageDialog(this,
                        "No hay dinero suficiente. En la caja hay " + formatearDinero(iCtrlPresentacion.consultarCaja()) + ".",
                        "No hay dinero suficiente", JOptionPane.WARNING_MESSAGE);
            }
        } catch (RuntimeException e) {
            mostrarError("No se ha podido comprar", e.getMessage());
        }
        actualizar();
    }


    /** Consulta los datos del artículo indicado, rellena su ficha y activa el botón de comprar. */
    private void mostrarArticulo(String nombreObjeto) {
        String[] a;
        try {
            a = iCtrlPresentacion.consultarArticulo(nombreObjeto);
        } catch (RuntimeException e) {
            mostrarError("No se ha podido consultar el artículo", e.getMessage());
            limpiarFicha();
            return;
        }
        boolean cambiaArticulo = !nombreObjeto.equals(articuloSeleccionado);
        articuloSeleccionado = nombreObjeto;

        labelNombre.setText(a[0]);
        labelCategoriaUso.setText(textoCategoria(a[4]) + " · " + textoUso(a[3]));
        labelDescripcion.setText("<html>" + escaparHtml(a[1]) + "</html>");
        labelPrecio.setText(formatearDinero(Long.parseLong(a[2])));
        labelStock.setText(a[5]);
        tarjetaPrecio.setVisible(true);
        tarjetaStock.setVisible(true);

        spinnerCantidad.setEnabled(true);
        if (cambiaArticulo) {
            spinnerCantidad.setValue(1);
        }
        actualizarTotal();
        activarBoton(botonComprar, true);
    }

    /** Restablece la ficha a su estado vacío y desactiva el botón de comprar. */
    private void limpiarFicha() {
        articuloSeleccionado = null;
        labelNombre.setText("Elige un artículo");
        labelCategoriaUso.setText("Selecciona una fila para ver los detalles.");
        labelDescripcion.setText("");
        tarjetaPrecio.setVisible(false);
        tarjetaStock.setVisible(false);
        spinnerCantidad.setValue(1);
        spinnerCantidad.setEnabled(false);
        labelTotal.setText("—");
        activarBoton(botonComprar, false);
    }

    /** Calcula y muestra el coste total de la cantidad elegida del artículo seleccionado. */
    private void actualizarTotal() {
        if (articuloSeleccionado == null) {
            labelTotal.setText("—");
            return;
        }
        int cantidad = (Integer) spinnerCantidad.getValue();
        try {
            labelTotal.setText(formatearDinero(iCtrlPresentacion.previsualizarCoste(articuloSeleccionado, cantidad)));
        } catch (RuntimeException e) {
            labelTotal.setText("—");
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

    /** Habilita o deshabilita un botón y ajusta sus colores según si está activo. */
    private static void activarBoton(JButton boton, boolean activo) {
        boton.setEnabled(activo);
        boton.setBackground(activo ? Estilo.ROSA : Estilo.AVISO_NEUTRO_FONDO);
        boton.setForeground(activo ? Estilo.BLANCO : Estilo.BORDE_PANEL);
    }


    /** Crea una tarjeta de la ficha con un título y una etiqueta de valor en la posición indicada. */
    private JPanel crearTarjeta(String titulo, JLabel labelValor, Color colorValor, int x) {
        JPanel tarjeta = new JPanel(null);
        tarjeta.setBackground(Estilo.PANEL);
        tarjeta.setBorder(BorderFactory.createLineBorder(Estilo.BORDE_PANEL, 1));
        tarjeta.setBounds(x, 158, 146, 58);

        JLabel labelTituloTarjeta = new JLabel(titulo);
        labelTituloTarjeta.setFont(Estilo.fuenteTexto(Font.PLAIN, 11));
        labelTituloTarjeta.setForeground(Estilo.LAVANDA);
        labelTituloTarjeta.setBounds(10, 6, 126, 16);
        tarjeta.add(labelTituloTarjeta);

        labelValor.setFont(Estilo.fuenteTexto(Font.BOLD, 16));
        labelValor.setForeground(colorValor);
        labelValor.setBounds(10, 24, 126, 26);
        tarjeta.add(labelValor);
        return tarjeta;
    }

    /** Renderer de la tabla de artículos que añade márgenes y alinea a la derecha las columnas de precio y stock. */
    private class RendererArticulos extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean seleccionada,
                                                       boolean conFoco, int fila, int columna) {
            super.getTableCellRendererComponent(tabla, valor, seleccionada, false, fila, columna);
            setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
            setFont(Estilo.fuenteTexto(Font.PLAIN, 13));
            boolean derecha = columna == COLUMNA_PRECIO || columna == COLUMNA_STOCK;
            setHorizontalAlignment(derecha ? SwingConstants.RIGHT : SwingConstants.LEFT);
            if (columna == COLUMNA_PRECIO) {
                setForeground(Estilo.VERDE);
            } else {
                setForeground(seleccionada ? Estilo.BLANCO : Estilo.TEXTO);
            }
            return this;
        }
    }


    /** Devuelve el texto que se muestra para una categoría de objeto del dominio. */
    private static String textoCategoria(String categoria) {
        for (int i = 1; i < CATEGORIAS_DOMINIO.length; i++) {
            if (CATEGORIAS_DOMINIO[i].equals(categoria)) {
                return CATEGORIAS_TEXTO[i];
            }
        }
        return categoria;
    }

    /** Devuelve el texto que se muestra para un tipo de uso de objeto del dominio. */
    private static String textoUso(String uso) {
        if ("SE_GASTA".equals(uso)) {
            return "Se gasta";
        }
        if ("REUTILIZABLE".equals(uso)) {
            return "Reutilizable";
        }
        return uso;
    }

    /** Da formato de dinero a una cantidad. */
    private static String formatearDinero(long cantidad) {
        return String.format(Locale.forLanguageTag("es-ES"), "$%,d", cantidad);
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
