package presentacion;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Frame;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

/**
 * Formulario para crear una misión o modificar una existente. Además de los datos básicos de la misión, 
 * permite definir su plantilla de roles, el material que necesita y sus prerrequisitos.
 *
 * @author Adrià
 */
public class VistaFormularioMision extends JDialog {

    private static final String[] ROLES_ENUM = {
            "CONDUCTOR", "ASALTO", "HACKER", "CERRAJERO", "NEGOCIADOR"
    };
    private static final String[] ROLES_TEXTO = {
            "Conductor", "Asalto", "Hacker", "Cerrajero", "Negociador"
    };

    private final CtrlPresentacion iCtrlPresentacion;
    private final String misionEditar; // null si es creación

    //estado original antes de editar
    private final Map<String, Integer> plantillaOriginal = new LinkedHashMap<>();
    private final Set<String> prerrequisitosOriginales = new LinkedHashSet<>();
    private final Map<String, Integer> materialOriginal = new LinkedHashMap<>();

    //cabecera
    private final JLabel labelTitulo = new JLabel();
    private final JLabel labelSubtitulo = new JLabel("Los campos con * son obligatorios");

    //datos
    private final JTextField campoNombre = new JTextField();
    private final JTextField campoUbicacion = new JTextField();
    private final JTextField campoBotin = new JTextField();
    private final JTextField campoProbFallo = new JTextField();
    private final JTextField campoDuracion = new JTextField();

    //plantilla
    private final Map<String, JSpinner> spinnersRoles = new LinkedHashMap<>();
    private final JLabel labelTotalEquipo = new JLabel("Equipo: 0 secuaces");

    //prerrquisitos
    private final Map<String, JCheckBox> checksPrerrequisitos = new LinkedHashMap<>();

    //material
    private final Map<String, JSpinner> spinnersMaterial = new LinkedHashMap<>();

    //botones
    private final JButton botonCancelar = new JButton("CANCELAR");
    private final JButton botonGuardar = new JButton("GUARDAR GOLPE");

    /**
     * Crea el diálogo de formulario para dar de alta una nueva misión o editar una existente, 
     * carga los catálogos disponibles y actualiza el total de la plantilla.
     *
     * @param owner ventana padre del diálogo
     * @param pCtrlPresentacion controlador de la capa de presentación
     * @param nombreClave nombre en clave de la misión que se va a editar, o {@code null} si es una creación
     */
    public VistaFormularioMision(Frame owner, CtrlPresentacion pCtrlPresentacion, String nombreClave) {
        super(owner, true);
        iCtrlPresentacion = pCtrlPresentacion;
        misionEditar = nombreClave;

        inicializarComponentes();
        cargarCatalogos();
        if (misionEditar != null) {
            cargarDatosEdicion();
        }
        actualizarTotalEquipo();
        setLocationRelativeTo(owner);
    }

    /** Configura el tamaño, el diseño visual, las secciones de datos, plantilla, prerrequisitos y material, 
     * los botones y los eventos del diálogo. 
     * */
    private void inicializarComponentes() {
        setUndecorated(true);
        setSize(940, 530);

        JPanel panelRaiz = new JPanel(null);
        panelRaiz.setBackground(Estilo.MORADO_OSCURO);
        panelRaiz.setBorder(BorderFactory.createLineBorder(Estilo.BLANCO, 2));
        setContentPane(panelRaiz);

        boolean esEdicion = (misionEditar != null);
        labelTitulo.setText(esEdicion ? "EDITAR GOLPE" : "NUEVO GOLPE");
        labelTitulo.setFont(Estilo.fuenteTitulos(28f));
        labelTitulo.setForeground(Estilo.BLANCO);
        labelTitulo.setBounds(24, 16, 450, 34);
        panelRaiz.add(labelTitulo);

        labelSubtitulo.setFont(Estilo.fuenteTexto(Font.PLAIN, 13));
        labelSubtitulo.setForeground(Estilo.LAVANDA);
        labelSubtitulo.setBounds(24, 50, 450, 20);
        panelRaiz.add(labelSubtitulo);

        //panel datos
        JPanel panelDatos = crearTarjetaSeccion("DATOS", 24, 82, 222, 374);
        panelRaiz.add(panelDatos);

        agregarCampoTexto(panelDatos, "Nombre en clave *", campoNombre, 42);
        agregarCampoTexto(panelDatos, "Ubicación", campoUbicacion, 102);
        agregarCampoTexto(panelDatos, "Botín ($) *", campoBotin, 162);
        agregarCampoTexto(panelDatos, "Probabilidad de fallo (%) *", campoProbFallo, 222);
        agregarCampoTexto(panelDatos, "Duración (horas)", campoDuracion, 282);

        JLabel notaDuracion = new JLabel("Si se deja vacío: 12 horas");
        notaDuracion.setFont(Estilo.fuenteTexto(Font.PLAIN, 11));
        notaDuracion.setForeground(Estilo.LAVANDA);
        notaDuracion.setBounds(14, 344, 194, 16);
        panelDatos.add(notaDuracion);

        if (esEdicion) {
            campoNombre.setEditable(false);
            campoNombre.setBackground(Estilo.AVISO_NEUTRO_FONDO);
            campoNombre.setForeground(Estilo.LAVANDA);
        }

        //panel plantilla
        JPanel panelPlantilla = crearTarjetaSeccion("PLANTILLA", 258, 82, 202, 374);
        panelRaiz.add(panelPlantilla);

        for (int i = 0; i < ROLES_ENUM.length; i++) {
            int y = 46 + (i * 46);
            JLabel labelRol = new JLabel(ROLES_TEXTO[i]);
            labelRol.setFont(Estilo.fuenteTexto(Font.PLAIN, 13));
            labelRol.setForeground(Estilo.TEXTO);
            labelRol.setBounds(14, y, 106, 28);
            panelPlantilla.add(labelRol);

            JSpinner spinner = crearSpinner(0, 20);
            spinner.setBounds(126, y, 62, 28);
            spinner.addChangeListener(new ChangeListener() {
                @Override
                public void stateChanged(ChangeEvent event) {
                    actualizarTotalEquipo();
                }
            });
            panelPlantilla.add(spinner);
            spinnersRoles.put(ROLES_ENUM[i], spinner);
        }

        labelTotalEquipo.setFont(Estilo.fuenteTexto(Font.PLAIN, 12));
        labelTotalEquipo.setForeground(Estilo.LAVANDA);
        labelTotalEquipo.setBounds(14, 344, 174, 16);
        panelPlantilla.add(labelTotalEquipo);

        //panel prerrequisitos
        JPanel panelPrereqs = crearTarjetaSeccion("DEPENDE DE", 472, 82, 208, 374);
        panelRaiz.add(panelPrereqs);

        JPanel listaPrereqs = new JPanel();
        listaPrereqs.setLayout(new BoxLayout(listaPrereqs, BoxLayout.Y_AXIS));
        listaPrereqs.setBackground(Estilo.PANEL);
        listaPrereqs.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));

        JScrollPane scrollPrereqs = new JScrollPane(listaPrereqs);
        scrollPrereqs.setBorder(BorderFactory.createLineBorder(Estilo.LINEA_TABLA, 1));
        scrollPrereqs.getViewport().setBackground(Estilo.PANEL);
        scrollPrereqs.setBounds(14, 42, 180, 292);
        panelPrereqs.add(scrollPrereqs);
        panelPrereqs.putClientProperty("contenedor", listaPrereqs);

        JLabel notaPrereqs = new JLabel("Solo misiones que ya existen");
        notaPrereqs.setFont(Estilo.fuenteTexto(Font.PLAIN, 11));
        notaPrereqs.setForeground(Estilo.LAVANDA);
        notaPrereqs.setBounds(14, 344, 180, 16);
        panelPrereqs.add(notaPrereqs);

        //panel material
        JPanel panelMaterial = crearTarjetaSeccion("MATERIAL", 692, 82, 224, 374);
        panelRaiz.add(panelMaterial);

        JPanel listaMaterial = new JPanel();
        listaMaterial.setLayout(new BoxLayout(listaMaterial, BoxLayout.Y_AXIS));
        listaMaterial.setBackground(Estilo.PANEL);
        listaMaterial.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));

        JScrollPane scrollMaterial = new JScrollPane(listaMaterial);
        scrollMaterial.setBorder(BorderFactory.createLineBorder(Estilo.LINEA_TABLA, 1));
        scrollMaterial.getViewport().setBackground(Estilo.PANEL);
        scrollMaterial.setBounds(14, 42, 196, 292);
        panelMaterial.add(scrollMaterial);
        panelMaterial.putClientProperty("contenedor", listaMaterial);

        JLabel notaMaterial = new JLabel("Del catálogo, 0 = no hace falta");
        notaMaterial.setFont(Estilo.fuenteTexto(Font.PLAIN, 11));
        notaMaterial.setForeground(Estilo.LAVANDA);
        notaMaterial.setBounds(14, 344, 196, 16);
        panelMaterial.add(notaMaterial);

        //guardar referencias para rellenarlas en cargarCatalogos()
        panelRaiz.putClientProperty("listaPrereqs", listaPrereqs);
        panelRaiz.putClientProperty("listaMaterial", listaMaterial);

        //botones
        Estilo.aplicarEstiloBoton(botonCancelar, Estilo.MORADO_OSCURO, Estilo.ROSA, 15f);
        botonCancelar.setBounds(604, 470, 136, 44);
        panelRaiz.add(botonCancelar);

        Estilo.aplicarEstiloBoton(botonGuardar, Estilo.ROSA, Estilo.ROSA_OSCURO, 15f);
        botonGuardar.setBounds(752, 470, 164, 44);
        panelRaiz.add(botonGuardar);

        //listeners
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

    /** Carga las misiones existentes como casillas de prerrequisitos y los artículos del mercado negro con sus selectores de cantidad. */
    private void cargarCatalogos() {
        JPanel panelRaiz = (JPanel) getContentPane();
        JPanel listaPrereqs = (JPanel) panelRaiz.getClientProperty("listaPrereqs");
        JPanel listaMaterial = (JPanel) panelRaiz.getClientProperty("listaMaterial");

        //cargar misiones existentes 
        try {
            List<String[]> misiones = iCtrlPresentacion.listarMisiones(null);
            int añadidas = 0;
            for (String[] m : misiones) {
                String nombre = m[0];
                if (misionEditar != null && misionEditar.equals(nombre)) {
                    continue;
                }
                JCheckBox check = new JCheckBox(nombre);
                check.setFont(Estilo.fuenteTexto(Font.PLAIN, 12));
                check.setForeground(Estilo.TEXTO);
                check.setBackground(Estilo.PANEL);
                check.setFocusPainted(false);
                check.setBorder(BorderFactory.createEmptyBorder(4, 2, 4, 2));
                listaPrereqs.add(check);
                checksPrerrequisitos.put(nombre, check);
                añadidas++;
            }
            if (añadidas == 0) {
                JLabel vacio = new JLabel("No hay otras misiones");
                vacio.setFont(Estilo.fuenteTexto(Font.PLAIN, 12));
                vacio.setForeground(Estilo.LAVANDA);
                listaPrereqs.add(vacio);
            }
        } catch (RuntimeException e) {
            mostrarError("Error al cargar misiones", e.getMessage());
        }

        //cargar artículos del mercado negro 
        try {
            List<String[]> objetos = iCtrlPresentacion.consultarMercadoNegro(null);
            if (objetos.isEmpty()) {
                JLabel vacio = new JLabel("Sin artículos disponibles");
                vacio.setFont(Estilo.fuenteTexto(Font.PLAIN, 12));
                vacio.setForeground(Estilo.LAVANDA);
                listaMaterial.add(vacio);
            } else {
                for (String[] obj : objetos) {
                    String nombreObj = obj[0];
                    JPanel fila = new JPanel(new BorderLayout(6, 0));
                    fila.setBackground(Estilo.PANEL);
                    fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
                    fila.setBorder(BorderFactory.createEmptyBorder(3, 0, 3, 0));

                    JLabel labelObj = new JLabel(nombreObj);
                    labelObj.setFont(Estilo.fuenteTexto(Font.PLAIN, 12));
                    labelObj.setForeground(Estilo.TEXTO);
                    labelObj.setToolTipText(nombreObj + " ($" + obj[2] + ")");

                    JSpinner spinner = crearSpinner(0, 99);
                    spinner.setPreferredSize(new Dimension(52, 24));

                    fila.add(labelObj, BorderLayout.CENTER);
                    fila.add(spinner, BorderLayout.EAST);

                    listaMaterial.add(fila);
                    listaMaterial.add(Box.createVerticalStrut(2));
                    spinnersMaterial.put(nombreObj, spinner);
                }
            }
        } catch (RuntimeException e) {
            mostrarError("Error al cargar material", e.getMessage());
        }
    }

    /** Rellena los campos del formulario con los datos actuales de la misión que se edita y guarda su plantilla, material y prerrequisitos originales. */
    private void cargarDatosEdicion() {
        try {
            String[] datos = iCtrlPresentacion.consultarMision(misionEditar);
            List<String[]> detalles = iCtrlPresentacion.consultarDetallesMision(misionEditar);

            campoNombre.setText(datos[0]);
            campoUbicacion.setText(datos[1]);
            campoBotin.setText(datos[2]);
            campoProbFallo.setText(formatearNumeroSinCeros(datos[3]));
            campoDuracion.setText(datos[4]);

            //plantilla
            String[] vecPlantilla = detalles.get(0);
            for (int i = 0; i + 1 < vecPlantilla.length; i += 2) {
                String rol = vecPlantilla[i];
                int cant = Integer.parseInt(vecPlantilla[i + 1]);
                plantillaOriginal.put(rol, cant);
                JSpinner sp = spinnersRoles.get(rol);
                if (sp != null) {
                    sp.setValue(cant);
                }
            }

            //material
            String[] vecMaterial = detalles.get(1);
            for (int i = 0; i + 2 < vecMaterial.length; i += 3) {
                String obj = vecMaterial[i];
                int cant = Integer.parseInt(vecMaterial[i + 1]);
                materialOriginal.put(obj, cant);
                JSpinner sp = spinnersMaterial.get(obj);
                if (sp != null) {
                    sp.setValue(cant);
                }
            }

            //prerrequisitos
            String[] vecPrereqs = detalles.get(2);
            for (String prereq : vecPrereqs) {
                prerrequisitosOriginales.add(prereq);
                JCheckBox cb = checksPrerrequisitos.get(prereq);
                if (cb != null) {
                    cb.setSelected(true);
                }
            }
        } catch (RuntimeException e) {
            mostrarError("Error al cargar los datos del golpe", e.getMessage());
        }
    }

    //acciones
    /** Cierra el diálogo al pulsar el botón de cancelar. */
    private void actionPerformed_botonCancelar(ActionEvent event) {
        dispose();
    }

    /** Valida los campos del formulario, recoge la configuración elegida, crea o actualiza la misión y cierra el diálogo. */
    private void actionPerformed_botonGuardar(ActionEvent event) {
        String nombre = campoNombre.getText().trim();
        String ubicacion = campoUbicacion.getText().trim();
        String botinStr = campoBotin.getText().trim();
        String probStr = campoProbFallo.getText().trim().replace(',', '.');
        String duracionStr = campoDuracion.getText().trim();

        if (nombre.isEmpty() || botinStr.isEmpty() || probStr.isEmpty()) {
            mostrarError("Campos obligatorios", "Rellena el nombre en clave, el botín y la probabilidad de fallo.");
            return;
        }

        long botin;
        try {
            botin = Long.parseLong(botinStr);
        } catch (NumberFormatException e) {
            mostrarError("Formato incorrecto", "El botín debe ser un número entero.");
            return;
        }

        double probFracaso;
        try {
            probFracaso = Double.parseDouble(probStr);
        } catch (NumberFormatException e) {
            mostrarError("Formato incorrecto", "La probabilidad de fallo debe ser un número entre 0 y 100.");
            return;
        }

        Integer duracion = null;
        if (!duracionStr.isEmpty()) {
            try {
                duracion = Integer.parseInt(duracionStr);
            } catch (NumberFormatException e) {
                mostrarError("Formato incorrecto", "La duración debe ser un número entero de horas.");
                return;
            }
        }

        Map<String, Integer> nuevaPlantilla = recogerSpinners(spinnersRoles);
        Map<String, Integer> nuevoMaterial = recogerSpinners(spinnersMaterial);
        List<String> nuevosPrereqs = recogerPrerrequisitos();

        try {
            if (misionEditar == null) {
                iCtrlPresentacion.crearMision(
                        nombre, ubicacion, botin, probFracaso, duracion,
                        nuevaPlantilla, nuevosPrereqs, nuevoMaterial);
            } else {
                guardarEdicion(ubicacion, botin, probFracaso, duracion,
                        nuevaPlantilla, nuevosPrereqs, nuevoMaterial);
            }
            dispose();
        } catch (RuntimeException e) {
            mostrarError("No se ha podido guardar el golpe", e.getMessage());
        }
    }

    /** Actualiza los datos básicos de la misión y aplica únicamente las diferencias en plantilla, prerrequisitos y material respecto al estado original. */
    private void guardarEdicion(String ubicacion, long botin, double probFracaso, Integer duracion,
                                Map<String, Integer> nuevaPlantilla,
                                List<String> nuevosPrereqs,
                                Map<String, Integer> nuevoMaterial) {
        //datos
        iCtrlPresentacion.modificarMision(misionEditar, ubicacion, botin, probFracaso, duracion);

        //plantilla (añadir/actualizar primero, eliminar despues)
        for (Map.Entry<String, Integer> entry : nuevaPlantilla.entrySet()) {
            Integer prev = plantillaOriginal.get(entry.getKey());
            if (prev == null || !prev.equals(entry.getValue())) {
                iCtrlPresentacion.definirRolPlantilla(misionEditar, entry.getKey(), entry.getValue());
                plantillaOriginal.put(entry.getKey(), entry.getValue());
            }
        }
        List<String> rolesAEliminar = new ArrayList<>();
        for (String rolPrev : plantillaOriginal.keySet()) {
            if (!nuevaPlantilla.containsKey(rolPrev)) {
                iCtrlPresentacion.eliminarRolPlantilla(misionEditar, rolPrev);
                rolesAEliminar.add(rolPrev);
            }
        }
        for (String r : rolesAEliminar) {
            plantillaOriginal.remove(r);
        }

        //prerrequisitos
        Set<String> setNuevosPrereqs = new LinkedHashSet<>(nuevosPrereqs);
        for (String prereq : setNuevosPrereqs) {
            if (!prerrequisitosOriginales.contains(prereq)) {
                iCtrlPresentacion.añadirPrerrequisito(misionEditar, prereq);
                prerrequisitosOriginales.add(prereq);
            }
        }
        List<String> prereqsAEliminar = new ArrayList<>();
        for (String prereqPrev : prerrequisitosOriginales) {
            if (!setNuevosPrereqs.contains(prereqPrev)) {
                iCtrlPresentacion.eliminarPrerrequisito(misionEditar, prereqPrev);
                prereqsAEliminar.add(prereqPrev);
            }
        }
        prerrequisitosOriginales.removeAll(prereqsAEliminar);

        //material
        for (Map.Entry<String, Integer> entry : nuevoMaterial.entrySet()) {
            Integer prev = materialOriginal.get(entry.getKey());
            if (prev == null || !prev.equals(entry.getValue())) {
                iCtrlPresentacion.definirMaterial(misionEditar, entry.getKey(), entry.getValue());
                materialOriginal.put(entry.getKey(), entry.getValue());
            }
        }
        List<String> matAEliminar = new ArrayList<>();
        for (String objPrev : materialOriginal.keySet()) {
            if (!nuevoMaterial.containsKey(objPrev)) {
                iCtrlPresentacion.eliminarMaterial(misionEditar, objPrev);
                matAEliminar.add(objPrev);
            }
        }
        for (String obj : matAEliminar) {
            materialOriginal.remove(obj);
        }
    }

    //auxiliares
    /** Crea un panel con borde y título para una sección del formulario. */
    private JPanel crearTarjetaSeccion(String titulo, int x, int y, int ancho, int alto) {
        JPanel panel = new JPanel(null);
        panel.setBackground(Estilo.PANEL);
        panel.setBorder(BorderFactory.createLineBorder(Estilo.BORDE_PANEL, 1));
        panel.setBounds(x, y, ancho, alto);

        JLabel label = new JLabel(titulo);
        label.setFont(Estilo.fuenteTitulos(18f));
        label.setForeground(Estilo.BLANCO);
        label.setBounds(14, 12, ancho - 28, 22);
        panel.add(label);

        return panel;
    }

    /** Añade una etiqueta y un campo de texto con estilo al panel en la posición vertical indicada. */
    private void agregarCampoTexto(JPanel panel, String etiqueta, JTextField campo, int y) {
        JLabel label = new JLabel(etiqueta);
        label.setFont(Estilo.fuenteTexto(Font.PLAIN, 12));
        label.setForeground(Estilo.LAVANDA);
        label.setBounds(14, y, 194, 18);
        panel.add(label);

        campo.setFont(Estilo.fuenteTexto(Font.PLAIN, 13));
        campo.setBackground(Estilo.MORADO_OSCURO);
        campo.setForeground(Estilo.TEXTO);
        campo.setCaretColor(Estilo.BLANCO);
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilo.BORDE_PANEL, 1),
                BorderFactory.createEmptyBorder(2, 8, 2, 8)));
        campo.setBounds(14, y + 20, 194, 30);
        panel.add(campo);
    }

    /** Crea un selector numérico entero con estilo propio entre los valores mínimo y máximo indicados. */
    private JSpinner crearSpinner(int min, int max) {
        JSpinner spinner = new JSpinner(new SpinnerNumberModel(0, min, max, 1));
        spinner.setFont(Estilo.fuenteTexto(Font.PLAIN, 13));
        spinner.setBorder(BorderFactory.createLineBorder(Estilo.BORDE_PANEL, 1));
        JTextField editor = ((JSpinner.DefaultEditor) spinner.getEditor()).getTextField();
        editor.setBackground(Estilo.MORADO_OSCURO);
        editor.setForeground(Estilo.TEXTO);
        editor.setCaretColor(Estilo.BLANCO);
        return spinner;
    }

    /** Recalcula y actualiza la etiqueta con el número total de secuaces asignados en la plantilla. */
    private void actualizarTotalEquipo() {
        int total = 0;
        for (JSpinner sp : spinnersRoles.values()) {
            total += (Integer) sp.getValue();
        }
        labelTotalEquipo.setText("Equipo: " + total + (total == 1 ? " secuaz" : " secuaces"));
    }

    /** Recoge en un mapa las claves cuyo selector numérico tiene un valor mayor que cero. */
    private Map<String, Integer> recogerSpinners(Map<String, JSpinner> mapa) {
        Map<String, Integer> resultado = new LinkedHashMap<>();
        for (Map.Entry<String, JSpinner> entry : mapa.entrySet()) {
            int valor = (Integer) entry.getValue().getValue();
            if (valor > 0) {
                resultado.put(entry.getKey(), valor);
            }
        }
        return resultado;
    }

    /** Recoge los nombres en clave de las misiones marcadas como prerrequisitos. */
    private List<String> recogerPrerrequisitos() {
        List<String> resultado = new ArrayList<>();
        for (Map.Entry<String, JCheckBox> entry : checksPrerrequisitos.entrySet()) {
            if (entry.getValue().isSelected()) {
                resultado.add(entry.getKey());
            }
        }
        return resultado;
    }

    /** Formatea un valor numérico omitiendo los decimales si es entero o mostrando un decimal en caso contrario. */
    private static String formatearNumeroSinCeros(String valorStr) {
        try {
            double val = Double.parseDouble(valorStr.trim());
            if (val == Math.floor(val)) {
                return String.valueOf((long) val);
            }
            return String.format(Locale.ROOT, "%.1f", val);
        } catch (NumberFormatException e) {
            return valorStr;
        }
    }

    /** Muestra un cuadro de diálogo de error con el título y el mensaje indicados. */
    private void mostrarError(String titulo, String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, titulo, JOptionPane.ERROR_MESSAGE);
    }
}