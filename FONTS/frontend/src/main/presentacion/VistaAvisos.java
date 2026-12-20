package presentacion;

import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * Diálogo que se abre desde el botón de avisos de VistaPanelInicio, el cual indica cuántos avisos hay pendientes.
 * Muestra todos los golpes ejecutados, del más reciente al más antiguo, con su resultado, botín, parte del Don,
 * muertos, detenidos y material perdido, y marca como nuevos los que han terminado desde la última vez que se abrió.
 * Al abrirlo, todos quedan marcados como leídos.
 *
 * @author Noa
 */
public class VistaAvisos extends JDialog {

    private static final int ANCHO = 898;
    private static final int ALTO = 478;

    //Columnas de la tabla
    private static final int COL_NUEVO = 0;
    private static final int COL_RESULTADO = 3;
    private static final int COL_BOTIN = 4;
    private static final int COL_TU_PARTE = 5;

    private final CtrlPresentacion iCtrlPresentacion;

    //Para saber el numero de avisos
    private final List<Boolean> filasNuevas = new ArrayList<>();

    private final JLabel labelTitulo = new JLabel("AVISOS");
    private final JLabel labelNuevos = new JLabel();
    private final JButton botonCerrar = new JButton("CERRAR");
    private final JLabel labelExplicacion = new JLabel("<html>Todos tus golpes, del más reciente al más antiguo. "
            + "Los marcados como <font color='#E8458B'><b>NUEVO</b></font> han terminado desde la última vez que miraste.</html>");
    private final DefaultTableModel modeloHistorial = Estilo.crearModelo("", "Misión", "Tipo", "Resultado",
            "Botín", "Tu parte", "Muertos", "Detenidos", "Material", "Éxito");
    private final JTable tablaHistorial = new JTable(modeloHistorial);
    private final JScrollPane scrollHistorial = new JScrollPane(tablaHistorial);
    private final JLabel labelVacio = new JLabel("Todavía no has dado ningún golpe");

    /**
     * Crea el diálogo modal de avisos, carga el historial de golpes y lo centra sobre la ventana principal.
     *
     * @param owner ventana sobre la que se abre el diálogo
     * @param pCtrlPresentacion controlador de la capa de presentación
     */
    public VistaAvisos(Frame owner, CtrlPresentacion pCtrlPresentacion) {
        super(owner, true);
        iCtrlPresentacion = pCtrlPresentacion;
        inicializarComponentes();
        cargarHistorial();
        setLocationRelativeTo(owner);
    }


    /** Pide el historial al controlador, que lo marca como leído, rellena la tabla y cuenta los golpes nuevos. */
    private void cargarHistorial() {
        List<String[]> historial = iCtrlPresentacion.abrirNotificaciones();

        int nuevos = 0;
        for (String[] ejecucion : historial) {
            boolean enCurso = "EN_CURSO".equals(ejecucion[6]);
            boolean nuevo = !enCurso && "false".equals(ejecucion[7]);
            if (nuevo) {
                nuevos++;
            }
            filasNuevas.add(nuevo);
            modeloHistorial.addRow(crearFila(ejecucion, enCurso, nuevo));
        }

        if (nuevos > 0) {
            labelNuevos.setText(nuevos + " NUEVOS");
        } else {
            labelNuevos.setVisible(false);
        }

        if (historial.isEmpty()) {
            scrollHistorial.setVisible(false);
        } else {
            labelVacio.setVisible(false);
        }
    }

    /** Convierte una ejecución en una fila de la tabla. Si está en curso, muestra las horas que quedan y guiones
     * en los datos del reparto. */
    private Object[] crearFila(String[] ejecucion, boolean enCurso, boolean nuevo) {
        String textoNuevo = "";
        if (nuevo) {
            textoNuevo = "NUEVO";
        }

        String resultado;
        String botin;
        String tuParte;
        String muertos;
        String detenidos;
        if (enCurso) {
            resultado = "En curso · " + ejecucion[5] + " h";
            botin = "—";
            tuParte = "—";
            muertos = "—";
            detenidos = "—";
        } else {
            resultado = textoResultado(ejecucion[6]);
            botin = Estilo.formatearDinero(botinConseguido(ejecucion));
            tuParte = Estilo.formatearDinero(Long.parseLong(ejecucion[10]));
            muertos = ejecucion[11];
            detenidos = ejecucion[12];
        }

        String material = ejecucion[13];
        if (material == null || material.isEmpty()) {
            material = "—";
        }

        //probExito ya viene en porcentaje
        long exito = Math.round(Double.parseDouble(ejecucion[14]));

        return new Object[]{textoNuevo, ejecucion[1], textoTipo(ejecucion[2]), resultado,
                botin, tuParte, muertos, detenidos, material, exito + "%"};
    }

    /** Configura el diseño visual del diálogo, la cabecera, la tabla del historial y los eventos. */
    private void inicializarComponentes() {
        setUndecorated(true);
        setSize(ANCHO, ALTO);

        JPanel panelRaiz = new JPanel(null);
        panelRaiz.setBackground(Estilo.MORADO_OSCURO);
        panelRaiz.setBorder(BorderFactory.createLineBorder(Estilo.BLANCO, 2));
        setContentPane(panelRaiz);

        //Cabecera
        labelTitulo.setFont(Estilo.fuenteTitulos(30f));
        labelTitulo.setForeground(Estilo.BLANCO);
        labelTitulo.setBounds(20, 18, 120, 40);
        panelRaiz.add(labelTitulo);

        labelNuevos.setFont(Estilo.fuenteTexto(Font.BOLD, 11));
        labelNuevos.setForeground(Estilo.BLANCO);
        labelNuevos.setBackground(Estilo.ROSA);
        labelNuevos.setOpaque(true);
        labelNuevos.setHorizontalAlignment(SwingConstants.CENTER);
        labelNuevos.setBounds(141, 29, 76, 18);
        panelRaiz.add(labelNuevos);

        Estilo.aplicarEstiloBoton(botonCerrar, Estilo.MORADO_OSCURO, Estilo.ROSA, 16f);
        botonCerrar.setBounds(759, 16, 119, 40);
        panelRaiz.add(botonCerrar);

        labelExplicacion.setFont(Estilo.fuenteTexto(Font.PLAIN, 12));
        labelExplicacion.setForeground(Estilo.TEXTO);
        labelExplicacion.setBounds(20, 66, 858, 18);
        panelRaiz.add(labelExplicacion);

        //Tabla
        Estilo.configurarTabla(tablaHistorial, 70, 170, 62, 110, 100, 90, 62, 72, 74, 48);
        tablaHistorial.setRowHeight(41);
        tablaHistorial.setRowSelectionAllowed(false);
        configurarRenderers();

        scrollHistorial.setBorder(BorderFactory.createLineBorder(Estilo.LINEA_TABLA, 1));
        scrollHistorial.getViewport().setBackground(Estilo.PANEL);
        scrollHistorial.setBounds(20, 92, 858, 366);
        panelRaiz.add(scrollHistorial);

        labelVacio.setFont(Estilo.fuenteTexto(Font.PLAIN, 14));
        labelVacio.setForeground(Estilo.LAVANDA);
        labelVacio.setHorizontalAlignment(SwingConstants.CENTER);
        labelVacio.setBounds(20, 92, 858, 366);
        panelRaiz.add(labelVacio);

        //Eventos
        botonCerrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                actionPerformed_botonCerrar(event);
            }
        });
    }

    /** Configura el renderizador de la tabla para resaltar las filas nuevas y colorear el resultado y la parte del Don. */
    private void configurarRenderers() {
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
                setFont(Estilo.fuenteTexto(Font.PLAIN, 13));
                setForeground(Estilo.TEXTO);
                setHorizontalAlignment(SwingConstants.LEFT);
                if (filasNuevas.get(row)) {
                    setBackground(Estilo.AVISO_NEUTRO_FONDO);
                } else {
                    setBackground(Estilo.PANEL);
                }

                if (column == COL_NUEVO && filasNuevas.get(row)) {
                    return crearEtiquetaNuevo(getBackground());
                }
                if (column == COL_RESULTADO) {
                    setFont(Estilo.fuenteTexto(Font.BOLD, 13));
                    setForeground(colorResultado(String.valueOf(value)));
                }
                if (column >= COL_BOTIN) {
                    setHorizontalAlignment(SwingConstants.RIGHT);
                }
                if (column == COL_TU_PARTE) {
                    setForeground(Estilo.VERDE);
                }
                return this;
            }
        };

        for (int i = 0; i < tablaHistorial.getColumnCount(); i++) {
            tablaHistorial.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }
    }

    /** Crea la etiqueta rosa "NUEVO" de la primera columna sobre el fondo indicado. */
    private static JPanel crearEtiquetaNuevo(Color fondo) {
        JLabel etiqueta = new JLabel("NUEVO");
        etiqueta.setFont(Estilo.fuenteTexto(Font.BOLD, 11));
        etiqueta.setForeground(Estilo.BLANCO);
        etiqueta.setBackground(Estilo.ROSA);
        etiqueta.setOpaque(true);
        etiqueta.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));

        JPanel celda = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 11));
        celda.setBackground(fondo);
        celda.add(etiqueta);
        return celda;
    }

    /** Cierra el diálogo de avisos. */
    private void actionPerformed_botonCerrar(ActionEvent event) {
        dispose();
    }

    /** Devuelve el botín de la ejecución si tuvo éxito y 0 si fracasó. */
    private static long botinConseguido(String[] ejecucion) {
        if ("EXITO".equals(ejecucion[6])) {
            return Long.parseLong(ejecucion[8]);
        }
        return 0;
    }

    /** Convierte el resultado de una ejecución terminada en el texto que se muestra en la tabla. */
    private static String textoResultado(String resultado) {
        if ("EXITO".equals(resultado)) {
            return "ÉXITO";
        }
        return "FRACASO";
    }

    /** Devuelve el color del resultado: verde si es éxito, naranja si es fracaso y lavanda si está en curso. */
    private static Color colorResultado(String resultado) {
        if ("ÉXITO".equals(resultado)) {
            return Estilo.VERDE;
        } else if ("FRACASO".equals(resultado)) {
            return Estilo.NARANJA;
        }
        return Estilo.LAVANDA;
    }

    /** Convierte el tipo de ejecución en el texto corto que se muestra en la tabla. */
    private static String textoTipo(String tipo) {
        if ("AUTOMATICA".equals(tipo)) {
            return "Auto";
        }
        return "Manual";
    }
}
