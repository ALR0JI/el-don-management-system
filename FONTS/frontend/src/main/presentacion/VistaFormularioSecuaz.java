package presentacion;

import java.awt.Font;
import java.awt.Frame;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * Diálogo para crear o editar un secuaz. Si recibe un id nulo es
 * "NUEVO SECUAZ"; si recibe un id, es "EDITAR SECUAZ" con los campos ya
 * rellenos y la especialidad bloqueada, porque no se puede cambiar.
 * Solo comprueba que los campos obligatorios no estén vacíos; el resto de
 * validaciones las hace el dominio y sus errores se muestran en un aviso.
 *
 * @author Pol
 */
public class VistaFormularioSecuaz extends JDialog {

    private static final String[] ESPECIALIDADES = {
            "Conductor", "Asalto", "Hacker", "Cerrajero", "Negociador"
    };

    private final CtrlPresentacion iCtrlPresentacion;
    private final Integer idSecuaz;

    private final JLabel labelTitulo = new JLabel();
    private final JLabel labelSubtitulo = new JLabel("Los campos con * son obligatorios");
    private final JTextField campoNombre = new JTextField();
    private final JTextField campoApodo = new JTextField();
    private final JComboBox<String> comboEspecialidad = new JComboBox<>(ESPECIALIDADES);
    private final JLabel labelNotaEspecialidad = new JLabel("Al editar, la especialidad no se puede cambiar.");

    private final JButton botonCancelar = new JButton("CANCELAR");
    private final JButton botonGuardar = new JButton("GUARDAR");

    /**
     * Crea el diálogo modal sobre la ventana principal.
     *
     * @param owner             ventana principal sobre la que se abre
     * @param pCtrlPresentacion controlador de presentación, al que la vista pide todos los datos
     * @param pIdSecuaz         id del secuaz a editar, o {@code null} para crear uno nuevo
     */
    public VistaFormularioSecuaz(Frame owner, CtrlPresentacion pCtrlPresentacion, Integer pIdSecuaz) {
        super(owner, true);
        iCtrlPresentacion = pCtrlPresentacion;
        idSecuaz = pIdSecuaz;
        inicializarComponentes();
        if (idSecuaz != null) {
            cargarSecuaz();
        }
        setLocationRelativeTo(owner);
    }

    /** Configura el diseño visual del diálogo, los campos del formulario, los botones y sus eventos. */
    private void inicializarComponentes() {
        setUndecorated(true);
        setSize(440, 412);

        JPanel panelRaiz = new JPanel(null);
        panelRaiz.setBackground(Estilo.PANEL);
        panelRaiz.setBorder(BorderFactory.createLineBorder(Estilo.BLANCO, 2));
        setContentPane(panelRaiz);

        boolean editando = idSecuaz != null;

        labelTitulo.setText(editando ? "EDITAR SECUAZ" : "NUEVO SECUAZ");
        labelTitulo.setFont(Estilo.fuenteTitulos(28f));
        labelTitulo.setForeground(Estilo.BLANCO);
        labelTitulo.setBounds(24, 20, 392, 34);
        panelRaiz.add(labelTitulo);

        labelSubtitulo.setFont(Estilo.fuenteTexto(Font.PLAIN, 12));
        labelSubtitulo.setForeground(Estilo.LAVANDA);
        labelSubtitulo.setBounds(24, 54, 392, 18);
        panelRaiz.add(labelSubtitulo);

        anadirEtiqueta(panelRaiz, "Nombre *", 92);
        configurarCampo(campoNombre, 112);
        panelRaiz.add(campoNombre);

        anadirEtiqueta(panelRaiz, "Apodo", 160);
        configurarCampo(campoApodo, 180);
        panelRaiz.add(campoApodo);

        anadirEtiqueta(panelRaiz, "Especialidad *", 228);
        comboEspecialidad.setFont(Estilo.fuenteTexto(Font.PLAIN, 14));
        Estilo.aplicarColoresSelector(comboEspecialidad, Estilo.AVISO_NEUTRO_FONDO);
        comboEspecialidad.setBounds(24, 248, 392, 36);
        comboEspecialidad.setEnabled(!editando);
        panelRaiz.add(comboEspecialidad);

        labelNotaEspecialidad.setFont(Estilo.fuenteTexto(Font.PLAIN, 11));
        labelNotaEspecialidad.setForeground(Estilo.LAVANDA);
        labelNotaEspecialidad.setBounds(24, 288, 392, 16);
        labelNotaEspecialidad.setVisible(editando);
        panelRaiz.add(labelNotaEspecialidad);

        Estilo.aplicarEstiloBoton(botonCancelar, Estilo.MORADO_OSCURO, Estilo.ROSA, 16f);
        botonCancelar.setBounds(24, 340, 188, 48);
        panelRaiz.add(botonCancelar);

        Estilo.aplicarEstiloBoton(botonGuardar, Estilo.ROSA, Estilo.ROSA_OSCURO, 16f);
        botonGuardar.setBounds(228, 340, 188, 48);
        panelRaiz.add(botonGuardar);

        getRootPane().setDefaultButton(botonGuardar);

        botonCancelar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                actionPerformed_botonCancelar(event);
            }
        });
        botonGuardar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                actionPerformed_botonGuardar(event);
            }
        });
    }

    /** Rellena el formulario con los datos actuales del secuaz que se está editando. */
    private void cargarSecuaz() {
        try {
            String[] s = iCtrlPresentacion.consultarSecuaz(idSecuaz);
            campoNombre.setText(s[1]);
            campoApodo.setText(s[2]);
            comboEspecialidad.setSelectedItem(capitalizar(s[3]));
        } catch (RuntimeException e) {
            mostrarError("No se ha podido cargar el secuaz", e.getMessage());
        }
    }


    /** Cierra el formulario sin guardar cambios. */
    private void actionPerformed_botonCancelar(ActionEvent event) {
        dispose();
    }

    /** Valida los campos y da de alta el secuaz nuevo o guarda los cambios del secuaz editado; si todo va bien, cierra el formulario. */
    private void actionPerformed_botonGuardar(ActionEvent event) {
        String nombre = campoNombre.getText().trim();
        String apodo = campoApodo.getText().trim();
        if (apodo.isEmpty()) {
            apodo = null;
        }
        String especialidad = (String) comboEspecialidad.getSelectedItem();

        if (nombre.isEmpty() || especialidad == null) {
            JOptionPane.showMessageDialog(this, "Rellena el nombre y la especialidad.",
                    "Faltan datos", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            if (idSecuaz == null) {
                iCtrlPresentacion.añadirSecuaz(nombre, apodo, especialidad.toUpperCase(Locale.ROOT));
            } else {
                iCtrlPresentacion.modificarSecuaz(idSecuaz, nombre, apodo);
            }
            dispose();
        } catch (RuntimeException e) {
            mostrarError("No se ha podido guardar", e.getMessage());
        }
    }


    /** Añade al panel una etiqueta de campo con el estilo común en la altura indicada. */
    private void anadirEtiqueta(JPanel panel, String texto, int y) {
        JLabel label = new JLabel(texto);
        label.setFont(Estilo.fuenteTexto(Font.PLAIN, 13));
        label.setForeground(Estilo.LAVANDA);
        label.setBounds(24, y, 392, 18);
        panel.add(label);
    }

    /** Aplica el estilo común a un campo de texto y lo coloca en la altura indicada. */
    private void configurarCampo(JTextField campo, int y) {
        campo.setFont(Estilo.fuenteTexto(Font.PLAIN, 14));
        campo.setBackground(Estilo.AVISO_NEUTRO_FONDO);
        campo.setForeground(Estilo.TEXTO);
        campo.setCaretColor(Estilo.BLANCO);
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilo.BORDE_PANEL, 1),
                BorderFactory.createEmptyBorder(2, 10, 2, 10)));
        campo.setBounds(24, y, 392, 36);
    }

    /** Devuelve el texto con la primera letra en mayúscula y el resto en minúscula. */
    private static String capitalizar(String texto) {
        if (texto == null || texto.isEmpty()) {
            return "";
        }
        return texto.substring(0, 1).toUpperCase(Locale.ROOT) + texto.substring(1).toLowerCase(Locale.ROOT);
    }

    /** Muestra un cuadro de diálogo de error con el título y el mensaje indicados. */
    private void mostrarError(String titulo, String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, titulo, JOptionPane.ERROR_MESSAGE);
    }
}
