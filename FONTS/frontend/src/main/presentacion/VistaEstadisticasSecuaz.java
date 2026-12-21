package presentacion;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Frame;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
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
 * Diálogo de estadísticas de un secuaz: su estado de cuentas, su cómplice
 * habitual y su hoja de servicios con todas las misiones en las que ha participado.
 *
 * @author Pol
 */
public class VistaEstadisticasSecuaz extends JDialog {

    private static final int COLUMNA_RESULTADO = 1;
    private static final int COLUMNA_COBRADO = 3;
    private static final int COLUMNA_CONSECUENCIA = 4;

    private final CtrlPresentacion iCtrlPresentacion;
    private final int idSecuaz;

    private final JLabel labelTitulo = new JLabel("ESTADÍSTICAS");
    private final JLabel labelDetalle = new JLabel();
    private final JButton botonCerrar = new JButton("CERRAR");

    private final JLabel labelGanado = new JLabel("—");
    private final JLabel labelMisiones = new JLabel("—");
    private final JLabel labelComplice = new JLabel("—");

    private final DefaultTableModel modeloHoja =
            Estilo.crearModelo("Misión", "Resultado", "Rol", "Cobrado", "Consecuencia");
    private final JTable tablaHoja = new JTable(modeloHoja);
    private final JScrollPane scrollHoja = new JScrollPane(tablaHoja);
    private final JLabel labelSinServicios = new JLabel("Todavía no ha terminado ningún golpe.");

    /**
     * Crea el diálogo modal y carga las estadísticas del secuaz.
     *
     * @param owner             ventana principal sobre la que se abre
     * @param pCtrlPresentacion controlador de presentación, al que la vista pide todos los datos
     * @param pIdSecuaz         id del secuaz del que se muestran las estadísticas
     */
    public VistaEstadisticasSecuaz(Frame owner, CtrlPresentacion pCtrlPresentacion, int pIdSecuaz) {
        super(owner, true);
        iCtrlPresentacion = pCtrlPresentacion;
        idSecuaz = pIdSecuaz;
        inicializarComponentes();
        cargarDatos();
        setLocationRelativeTo(owner);
    }

    /** Configura el diseño visual del diálogo, las tarjetas de resumen, la tabla de servicios y el botón de cerrar. */
    private void inicializarComponentes() {
        setUndecorated(true);
        setSize(820, 488);

        JPanel panelRaiz = new JPanel(null);
        panelRaiz.setBackground(Estilo.PANEL);
        panelRaiz.setBorder(BorderFactory.createLineBorder(Estilo.BLANCO, 2));
        setContentPane(panelRaiz);

        labelTitulo.setFont(Estilo.fuenteTitulos(28f));
        labelTitulo.setForeground(Estilo.BLANCO);
        labelTitulo.setBounds(22, 18, 640, 36);
        panelRaiz.add(labelTitulo);

        labelDetalle.setFont(Estilo.fuenteTexto(Font.PLAIN, 12));
        labelDetalle.setForeground(Estilo.LAVANDA);
        labelDetalle.setBounds(22, 54, 640, 18);
        panelRaiz.add(labelDetalle);

        Estilo.aplicarEstiloBoton(botonCerrar, Estilo.MORADO_OSCURO, Estilo.ROSA, 15f);
        botonCerrar.setBounds(680, 18, 118, 40);
        panelRaiz.add(botonCerrar);

        panelRaiz.add(crearTarjeta("Ha ganado en total", labelGanado, Estilo.VERDE, 20));
        panelRaiz.add(crearTarjeta("Misiones terminadas", labelMisiones, Estilo.BLANCO, 284));
        panelRaiz.add(crearTarjeta("Cómplice habitual", labelComplice, Estilo.BLANCO, 548));

        JLabel labelHoja = new JLabel("HOJA DE SERVICIOS");
        labelHoja.setFont(Estilo.fuenteTitulos(18f));
        labelHoja.setForeground(Estilo.BLANCO);
        labelHoja.setBounds(20, 152, 400, 24);
        panelRaiz.add(labelHoja);

        Estilo.configurarTabla(tablaHoja, 250, 140, 150, 110, 130);
        tablaHoja.setRowHeight(34);
        tablaHoja.setShowVerticalLines(false);
        tablaHoja.setIntercellSpacing(new Dimension(0, 1));
        tablaHoja.setRowSelectionAllowed(false);
        tablaHoja.setDefaultRenderer(Object.class, new RendererHoja());

        scrollHoja.setBorder(BorderFactory.createLineBorder(Estilo.BORDE_PANEL, 1));
        scrollHoja.getViewport().setBackground(Estilo.PANEL);
        scrollHoja.setBounds(20, 182, 780, 286);
        panelRaiz.add(scrollHoja);

        labelSinServicios.setFont(Estilo.fuenteTexto(Font.PLAIN, 14));
        labelSinServicios.setForeground(Estilo.LAVANDA);
        labelSinServicios.setHorizontalAlignment(SwingConstants.CENTER);
        labelSinServicios.setBorder(BorderFactory.createLineBorder(Estilo.BORDE_PANEL, 1));
        labelSinServicios.setBounds(20, 182, 780, 286);
        panelRaiz.add(labelSinServicios);

        botonCerrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                actionPerformed_botonCerrar(event);
            }
        });
    }

    /** Consulta los datos y el historial del secuaz y rellena las tarjetas de resumen y la tabla de servicios. */
    private void cargarDatos() {
        try {
            String[] s = iCtrlPresentacion.consultarSecuaz(idSecuaz);
            labelTitulo.setText("ESTADÍSTICAS · " + s[1]);
            String apodo = s[2].isEmpty() ? "" : "«" + s[2] + "» · ";
            labelDetalle.setText(apodo + capitalizar(s[3]) + " · " + capitalizar(s[4]));

            labelGanado.setText(formatearDinero(String.valueOf(iCtrlPresentacion.estadoDeCuentas(idSecuaz))));

            String[] complice = iCtrlPresentacion.obtenerCompliceHabitual(idSecuaz);
            if (complice == null) {
                labelComplice.setText("Sin cómplice habitual todavía");
                labelComplice.setFont(Estilo.fuenteTexto(Font.PLAIN, 13));
                labelComplice.setForeground(Estilo.LAVANDA);
            } else {
                labelComplice.setText(complice[1]);
            }

            List<String[]> hoja = iCtrlPresentacion.hojaDeServicios(idSecuaz);
            labelMisiones.setText(String.valueOf(hoja.size()));
            modeloHoja.setRowCount(0);
            for (int i = hoja.size() - 1; i >= 0; i--) {
                String[] p = hoja.get(i);
                modeloHoja.addRow(new Object[] {
                        p[1],
                        textoResultado(p[2]),
                        capitalizar(p[3]),
                        formatearDinero(p[4]),
                        capitalizar(p[5])
                });
            }
            scrollHoja.setVisible(!hoja.isEmpty());
            labelSinServicios.setVisible(hoja.isEmpty());
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "No se han podido cargar las estadísticas", JOptionPane.ERROR_MESSAGE);
        }
    }


    /** Cierra la ventana de estadísticas. */
    private void actionPerformed_botonCerrar(ActionEvent event) {
        dispose();
    }


    /** Crea una tarjeta de resumen con un título y una etiqueta de valor en la posición indicada. */
    private JPanel crearTarjeta(String titulo, JLabel labelValor, Color colorValor, int x) {
        JPanel tarjeta = new JPanel(null);
        tarjeta.setBackground(Estilo.AVISO_NEUTRO_FONDO);
        tarjeta.setBorder(BorderFactory.createLineBorder(Estilo.BORDE_PANEL, 1));
        tarjeta.setBounds(x, 82, 252, 58);

        JLabel labelTituloTarjeta = new JLabel(titulo);
        labelTituloTarjeta.setFont(Estilo.fuenteTexto(Font.PLAIN, 11));
        labelTituloTarjeta.setForeground(Estilo.LAVANDA);
        labelTituloTarjeta.setBounds(12, 6, 228, 16);
        tarjeta.add(labelTituloTarjeta);

        labelValor.setFont(Estilo.fuenteTexto(Font.PLAIN, 19));
        labelValor.setForeground(colorValor);
        labelValor.setBounds(12, 24, 228, 28);
        tarjeta.add(labelValor);
        return tarjeta;
    }

    /** Renderer de la tabla de servicios que añade márgenes, alinea lo cobrado a la derecha y colorea el resultado. */
    private class RendererHoja extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean seleccionada,
                                                       boolean conFoco, int fila, int columna) {
            super.getTableCellRendererComponent(tabla, valor, false, false, fila, columna);
            setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
            setFont(Estilo.fuenteTexto(Font.PLAIN, 13));
            setHorizontalAlignment(columna == COLUMNA_COBRADO ? SwingConstants.RIGHT : SwingConstants.LEFT);

            String texto = String.valueOf(valor);
            if (columna == COLUMNA_RESULTADO) {
                setFont(Estilo.fuenteTexto(Font.BOLD, 13));
                setForeground("Éxito".equals(texto) ? Estilo.VERDE : Estilo.NARANJA);
            } else if (columna == COLUMNA_COBRADO) {
                setForeground(Estilo.VERDE);
            } else if (columna == COLUMNA_CONSECUENCIA) {
                setForeground("Ninguna".equals(texto) ? Estilo.TEXTO : Estilo.NARANJA);
            } else {
                setForeground(Estilo.TEXTO);
            }
            return this;
        }
    }


    /** Devuelve el texto que se muestra para un resultado de ejecución del dominio. */
    private static String textoResultado(String resultado) {
        switch (resultado) {
            case "EXITO":
                return "Éxito";
            case "FRACASO":
                return "Fracaso";
            case "EN_CURSO":
                return "En curso";
            default:
                return capitalizar(resultado);
        }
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
}
