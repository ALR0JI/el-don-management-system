package presentacion;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author Noa
 */
public class VistaImportar extends PanelFondo {

    private static final String SIN_FICHERO = "Sin fichero";
    private static final String TEXTO_INICIAL_AVISOS = "Todavía no has importado ningún fichero.";

    private final CtrlPresentacion iCtrlPresentacion;

    //Filas leídas de los ficheros, pendientes de confirmar
    private List<String[]> filasSecuaces = new ArrayList<>();
    private List<String[]> filasMisiones = new ArrayList<>();

    private final JLabel labelTitulo = new JLabel("PREPARA EL GOLPE");
    private final JLabel labelDon = new JLabel(
            "<html><div style='text-align:center'>Tráeme la lista de la banda y los golpes. Sin errores.</div></html>");

    //Apartado de Secuaces
    private final JLabel labelFicheroBanda = new JLabel(SIN_FICHERO);
    private final JButton botonImportarBanda = new JButton("IMPORTAR");
    private final DefaultTableModel modeloBanda = crearModelo("Nombre", "Rol");
    private final JTable tablaBanda = new JTable(modeloBanda);
    private final JTextArea textoAvisosBanda = new JTextArea();

    //Apartado de Misiones
    private final JLabel labelFicheroGolpes = new JLabel(SIN_FICHERO);
    private final JButton botonImportarGolpes = new JButton("IMPORTAR");
    private final DefaultTableModel modeloGolpes = crearModelo("Misión", "Botín", "Plantilla", "Fallo", "Depende de");
    private final JTable tablaGolpes = new JTable(modeloGolpes);
    private final JTextArea textoAvisosGolpes = new JTextArea();

    private final JButton botonSinDatos = new JButton("EMPEZAR SIN DATOS");
    private final JButton botonConfirmar = new JButton("CONFIRMAR Y EMPEZAR");

    private final JFileChooser selectorFichero = new JFileChooser(new File("."));

    public VistaImportar(CtrlPresentacion pCtrlPresentacion) {
        super("/imagenes/importar.jpg");
        iCtrlPresentacion = pCtrlPresentacion;
        inicializarComponentes();
    }

    private void inicializarComponentes() {
        //Titulo y texto de Don
        labelTitulo.setFont(Estilo.fuenteTitulos(38f));
        labelTitulo.setForeground(Estilo.BLANCO);
        labelTitulo.setBounds(24, 16, 832, 60);
        add(labelTitulo);

        labelDon.setFont(Estilo.fuenteTexto(java.awt.Font.BOLD, 15));
        labelDon.setForeground(Estilo.MORADO_OSCURO);
        labelDon.setHorizontalAlignment(SwingConstants.CENTER);
        labelDon.setBounds(896, 26, 192, 92);
        add(labelDon);

        //Panel Secuaces
        configurarTabla(tablaBanda, 170, 118);
        JPanel panelBanda = crearPanel("LA BANDA", labelFicheroBanda, botonImportarBanda,
                tablaConNota(tablaBanda,
                        "El apodo no sale aquí,<br>pero se verá en la partida."),
                textoAvisosBanda);
        panelBanda.setBounds(24, 92, 320, 440);
        add(panelBanda);

        //Panel Misiones
        configurarTabla(tablaGolpes, 140, 100, 100, 44, 82);
        JPanel panelGolpes = crearPanel("LOS GOLPES", labelFicheroGolpes, botonImportarGolpes,
                tablaConNota(tablaGolpes,
                        "C conductor · A asalto · H hacker · Ce cerrajero · N negociador<br>"
                        + "La duración y la ubicación no salen aquí, pero se verán en la partida."),
                textoAvisosGolpes);
        panelGolpes.setBounds(360, 92, 496, 440);
        add(panelGolpes);

        //Botones de abajo
        Estilo.aplicarEstiloBoton(botonSinDatos, Estilo.MORADO_OSCURO, Estilo.ROSA, 18f);
        botonSinDatos.setBounds(24, 552, 220, 56);
        add(botonSinDatos);

        Estilo.aplicarEstiloBoton(botonConfirmar, Estilo.ROSA, Estilo.ROSA_OSCURO, 17f);
        botonConfirmar.setBounds(656, 552, 200, 56);
        add(botonConfirmar);

        //Selector de ficheros, solo .txt
        selectorFichero.setFileFilter(new FileNameExtensionFilter("Ficheros de texto (.txt)", "txt"));

        //Listeners
        botonImportarBanda.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                actionPerformed_botonImportarBanda(event);
            }
        });
        botonImportarGolpes.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                actionPerformed_botonImportarGolpes(event);
            }
        });
        botonSinDatos.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                actionPerformed_botonSinDatos(event);
            }
        });
        botonConfirmar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                actionPerformed_botonConfirmar(event);
            }
        });
    }


    //Acciones

    private void actionPerformed_botonImportarBanda(ActionEvent event) {
        File fichero = elegirFichero();
        if (fichero == null) {
            return;
        }
        List<String> avisos = new ArrayList<>();
        try {
            filasSecuaces = iCtrlPresentacion.leerSecuaces(fichero.getAbsolutePath(), avisos);
        } catch (IllegalArgumentException | UncheckedIOException e) {
            mostrarError("No se ha podido leer el fichero", e.getMessage());
            return;
        }

        modeloBanda.setRowCount(0);
        for (String[] fila : filasSecuaces) {
            modeloBanda.addRow(new Object[] {fila[0], capitalizar(fila[1])});
        }
        labelFicheroBanda.setText(fichero.getName());
        mostrarAvisos(textoAvisosBanda, avisos, filasSecuaces.size() + " secuaces leídos sin errores");
    }

    private void actionPerformed_botonImportarGolpes(ActionEvent event) {
        File fichero = elegirFichero();
        if (fichero == null) {
            return;
        }
        List<String> avisos = new ArrayList<>();
        try {
            filasMisiones = iCtrlPresentacion.leerMisiones(fichero.getAbsolutePath(), avisos);
        } catch (IllegalArgumentException | UncheckedIOException e) {
            mostrarError("No se ha podido leer el fichero", e.getMessage());
            return;
        }

        modeloGolpes.setRowCount(0);
        for (String[] fila : filasMisiones) {
            modeloGolpes.addRow(new Object[] {
                    fila[0],
                    formatearBotin(fila[1]),
                    abreviarPlantilla(fila[2]),
                    fila[3] + "%",
                    formatearDependencias(fila[4])
            });
        }
        labelFicheroGolpes.setText(fichero.getName());
        mostrarAvisos(textoAvisosGolpes, avisos, filasMisiones.size() + " misiones leídas sin errores");
    }

    private void actionPerformed_botonSinDatos(ActionEvent event) {
        empezarPartida();
    }

    private void actionPerformed_botonConfirmar(ActionEvent event) {
        if (filasSecuaces.isEmpty() && filasMisiones.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Importa al menos un fichero, o pulsa «Empezar sin datos».",
                    "No hay nada que confirmar", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            iCtrlPresentacion.confirmarMisiones(filasMisiones);
            iCtrlPresentacion.confirmarSecuaces(filasSecuaces);
        } catch (IllegalArgumentException e) {
            mostrarError("No se han podido guardar los datos", e.getMessage());
            return;
        }
        empezarPartida();
    }

    //Se cambiara cuando se haga empezar partida del dominio
    private void empezarPartida() {
        try {
            iCtrlPresentacion.empezarPartida();
        } catch (UnsupportedOperationException e) {
            JOptionPane.showMessageDialog(this,
                    "Los datos se han guardado, pero la partida todavía no se puede empezar.",
                    "Pendiente", JOptionPane.INFORMATION_MESSAGE);
        }
    }


    //Construir la interfaz

    private JPanel crearPanel(String titulo, JLabel labelFichero, JButton botonImportar,
                              Component contenido, JTextArea textoAvisos) {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(Estilo.PANEL);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilo.BORDE_PANEL, 1),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));

        //Cabecera
        JLabel labelTituloPanel = new JLabel(titulo);
        labelTituloPanel.setFont(Estilo.fuenteTitulos(22f));
        labelTituloPanel.setForeground(Estilo.BLANCO);
        labelFichero.setFont(Estilo.fuenteTexto(java.awt.Font.PLAIN, 12));
        labelFichero.setForeground(Estilo.LAVANDA);

        JPanel textosCabecera = new JPanel();
        textosCabecera.setLayout(new BoxLayout(textosCabecera, BoxLayout.Y_AXIS));
        textosCabecera.setOpaque(false);
        textosCabecera.add(labelTituloPanel);
        textosCabecera.add(labelFichero);

        Estilo.aplicarEstiloBoton(botonImportar, Estilo.MORADO_OSCURO, Estilo.ROSA, 15f);
        botonImportar.setPreferredSize(new Dimension(110, 36));

        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setOpaque(false);
        cabecera.add(textosCabecera, BorderLayout.CENTER);
        cabecera.add(botonImportar, BorderLayout.EAST);

        //Avisos
        textoAvisos.setEditable(false);
        textoAvisos.setLineWrap(true);
        textoAvisos.setWrapStyleWord(true);
        textoAvisos.setFont(Estilo.fuenteTexto(java.awt.Font.PLAIN, 12));
        textoAvisos.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        textoAvisos.setText(TEXTO_INICIAL_AVISOS);
        textoAvisos.setBackground(Estilo.AVISO_NEUTRO_FONDO);
        textoAvisos.setForeground(Estilo.LAVANDA);
        JScrollPane scrollAvisos = new JScrollPane(textoAvisos);
        scrollAvisos.setBorder(BorderFactory.createEmptyBorder());
        scrollAvisos.setPreferredSize(new Dimension(0, 56));

        panel.add(cabecera, BorderLayout.NORTH);
        panel.add(contenido, BorderLayout.CENTER);
        panel.add(scrollAvisos, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel tablaConNota(JTable tabla, String nota) {
        JLabel labelNota = new JLabel("<html>" + nota + "</html>");
        labelNota.setFont(Estilo.fuenteTexto(java.awt.Font.PLAIN, 11));
        labelNota.setForeground(Estilo.LAVANDA);
        labelNota.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));

        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.add(new JScrollPane(tabla), BorderLayout.CENTER);
        panel.add(labelNota, BorderLayout.SOUTH);
        return panel;
    }

    private static DefaultTableModel crearModelo(String... columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
    }

    private void configurarTabla(JTable tabla, int... anchos) {
        tabla.setFont(Estilo.fuenteTexto(java.awt.Font.PLAIN, 13));
        tabla.setRowHeight(26);
        tabla.setBackground(Estilo.PANEL);
        tabla.setForeground(Estilo.TEXTO);
        tabla.setGridColor(Estilo.LINEA_TABLA);
        tabla.setSelectionBackground(Estilo.SELECCION);
        tabla.setSelectionForeground(Estilo.BLANCO);
        tabla.setFillsViewportHeight(true);
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.getTableHeader().setFont(Estilo.fuenteTexto(java.awt.Font.BOLD, 12));
        tabla.getTableHeader().setBackground(Estilo.PANEL);
        tabla.getTableHeader().setForeground(Estilo.LAVANDA);
        for (int i = 0; i < anchos.length; i++) {
            tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }
    }


    private File elegirFichero() {
        int resultado = selectorFichero.showOpenDialog(this);
        if (resultado == JFileChooser.APPROVE_OPTION) {
            return selectorFichero.getSelectedFile();
        }
        return null;
    }

    private void mostrarAvisos(JTextArea textoAvisos, List<String> avisos, String textoSinAvisos) {
        if (avisos.isEmpty()) {
            textoAvisos.setText(textoSinAvisos);
            textoAvisos.setBackground(Estilo.AVISO_OK_FONDO);
            textoAvisos.setForeground(Estilo.AVISO_OK_TEXTO);
        } else {
            textoAvisos.setText(avisos.size() + " avisos (estas líneas no se importan):\n" + String.join("\n", avisos));
            textoAvisos.setBackground(Estilo.AVISO_FONDO);
            textoAvisos.setForeground(Estilo.AVISO_TEXTO);
        }
        textoAvisos.setCaretPosition(0);
    }

    private void mostrarError(String titulo, String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, titulo, JOptionPane.ERROR_MESSAGE);
    }

    private static String capitalizar(String texto) {
        if (texto.isEmpty()) {
            return texto;
        }
        return texto.substring(0, 1).toUpperCase(Locale.ROOT) + texto.substring(1).toLowerCase(Locale.ROOT);
    }

    private static String formatearBotin(String botin) {
        try {
            return String.format(Locale.forLanguageTag("es-ES"), "$%,d", Long.parseLong(botin.trim()));
        } catch (NumberFormatException e) {
            return botin;
        }
    }

    private static String abreviarPlantilla(String plantilla) {
        String[] palabras = plantilla.trim().split("\\s+");
        StringBuilder resultado = new StringBuilder();
        for (int i = 0; i + 1 < palabras.length; i += 2) {
            String rol = palabras[i].toUpperCase(Locale.ROOT);
            String abreviatura = rol.substring(0, 1);
            if (rol.startsWith("CE")) {
                abreviatura = "Ce";
            }
            if (resultado.length() > 0) {
                resultado.append(' ');
            }
            resultado.append(palabras[i + 1]).append(abreviatura);
        }
        return resultado.toString();
    }
    
    private static String formatearDependencias(String dependencias) {
        String limpio = dependencias.trim();
        if (limpio.isEmpty()) {
            return "—";
        }
        return String.join(", ", limpio.split("\\s+"));
    }
}
