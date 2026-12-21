package presentacion;

import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Pantalla principal de la partida, a la que se vuelve desde todas las demás. Hereda de PanelFondo y cambia la
 * imagen de fondo según la hora del juego. Muestra la caja del Don, la hora actual y la tabla de golpes en marcha
 * con el tiempo que les queda. Desde ella se avanza una hora, se abren los avisos, el menú, y se accede a cada sección.
 *
 * @author Noa
 */
public class VistaPanelInicio extends PanelFondo {

    private static final String RUTA_AMANECER = "/imagenes/principal_amanecer.jpg";
    private static final String RUTA_DIA = "/imagenes/principal_dia.jpg";
    private static final String RUTA_ATARDECER = "/imagenes/principal_atardecer.jpg";
    private static final String RUTA_NOCHE = "/imagenes/principal_noche.jpg";

    private static final int ANCHO_FILA = 543;
    private static final int ALTO_FILA = 63;
    private static final int ANCHO_BARRA = 150;

    private final CtrlPresentacion iCtrlPresentacion;

    private final BufferedImage imagenAmanecer = Estilo.imagen(RUTA_AMANECER);
    private final BufferedImage imagenDia = Estilo.imagen(RUTA_DIA);
    private final BufferedImage imagenAtardecer = Estilo.imagen(RUTA_ATARDECER);
    private final BufferedImage imagenNoche = Estilo.imagen(RUTA_NOCHE);

    private final JLabel labelCaja = new JLabel();
    private final JLabel labelDia = new JLabel();
    private final JLabel labelHoraJuego = new JLabel();
    private final JButton botonAvisos = new JButton("AVISOS");
    private final JButton botonAvanzar = new JButton("AVANZAR 1 HORA");
    private final JButton botonMenu = new JButton("MENÚ");
    private final JLabel labelDon = new JLabel();

    //Golpes en marcha
    private final JPanel panelGolpes = new JPanel(null);
    private final JLabel labelEnCurso = new JLabel();
    private final JPanel listaGolpes = new JPanel(null);
    private final JLabel labelSinGolpes = new JLabel("Ningún golpe en marcha. Ve a GOLPES para dar uno.");

    //Tarjetas de resumen
    private final JLabel labelBandaTotal = new JLabel();
    private final JLabel labelBandaDetalle = new JLabel();
    private final JLabel labelGolpesTotal = new JLabel();
    private final JLabel labelGolpesDetalle = new JLabel();
    private final JLabel labelWantedTotal = new JLabel();
    private final JLabel labelWantedDetalle = new JLabel();

    /**
     * Crea el panel principal con el fondo de día e inicializa sus componentes visuales.
     *
     * @param pCtrlPresentacion controlador de la capa de presentación
     */
    public VistaPanelInicio(CtrlPresentacion pCtrlPresentacion) {
        super(RUTA_DIA);
        iCtrlPresentacion = pCtrlPresentacion;
        inicializarComponentes();
    }

    /**
     * Vuelve a pedir los datos al dominio y rellena la pantalla: caja, hora, fondo, número de avisos,
     * golpes en marcha y tarjetas de resumen.
     */
    public void actualizar() {
        int hora = iCtrlPresentacion.horaActual();
        labelCaja.setText(Estilo.formatearDinero(iCtrlPresentacion.consultarCaja()));
        labelDia.setText(formatearHora(hora));
        labelHoraJuego.setText("Hora de juego " + hora);
        actualizarFondo(hora);

        int noLeidas = iCtrlPresentacion.numeroNoLeidas();
        if (noLeidas > 0) {
            botonAvisos.setText(noLeidas + " AVISOS");
        } else {
            botonAvisos.setText("AVISOS");
        }

        actualizarGolpesEnMarcha(hora);
        actualizarResumen(hora);
    }

    /** Elige la imagen de fondo y la frase del Don según el tramo del día: amanecer, día, atardecer o noche. */
    private void actualizarFondo(int hora) {
        int horaDelDia = hora % 24;
        if (horaDelDia >= 6 && horaDelDia <= 8) {
            cambiarFondo(imagenAmanecer);
            labelDon.setText(textoBocadillo("Tienes los guantes? La máscara? El plan B? Porque si volvemos a repetir lo del martes, nos van a caer cinco estrellas antes de pisar la acera."));
        } else if (horaDelDia >= 9 && horaDelDia <= 18) {
            cambiarFondo(imagenDia);
            labelDon.setText(textoBocadillo("Otra vez despertándote a estas horas? Ah, shit, here we go again. El café no se va a pagar solo y ese banco no se va a vaciar mirando el techo."));
        } else if (horaDelDia >= 19 && horaDelDia <= 20) {
            cambiarFondo(imagenAtardecer);
            labelDon.setText(textoBocadillo("Mira qué cielo más bonito... lástima que en dos horas vaya a estar iluminado por luces azules y rojas."));
        } else {
            cambiarFondo(imagenNoche);
            labelDon.setText(textoBocadillo("A estas horas en la ciudad solo quedan los polis, los locos y nosotros. Y sinceramente, no sé de quién me fío menos para conducir el coche de huida."));
        }
    }

    /** Rellena la lista de golpes en marcha con una fila por ejecución en curso, o un texto si no hay ninguna. */
    private void actualizarGolpesEnMarcha(int hora) {
        List<String[]> enCurso = iCtrlPresentacion.listarEjecucionesEnCurso();
        labelEnCurso.setText(enCurso.size() + " en curso");

        listaGolpes.removeAll();
        if (enCurso.isEmpty()) {
            labelSinGolpes.setBounds(16, 16, ANCHO_FILA - 32, 24);
            listaGolpes.add(labelSinGolpes);
        }
        for (int i = 0; i < enCurso.size(); i++) {
            JPanel fila = crearFilaGolpe(enCurso.get(i));
            fila.setBounds(0, i * ALTO_FILA, ANCHO_FILA, ALTO_FILA);
            listaGolpes.add(fila);
        }
        listaGolpes.revalidate();
        listaGolpes.repaint();
    }

    /** Actualiza las tarjetas de resumen de la banda, las misiones y los candidatos de WantedIn. */
    private void actualizarResumen(int hora) {
        List<String[]> banda = iCtrlPresentacion.listarSecuaces(null, "LIBRE", "OCUPADO", "DETENIDO");
        int libres = contar(banda, 4, "LIBRE");
        int ocupados = contar(banda, 4, "OCUPADO");
        int detenidos = contar(banda, 4, "DETENIDO");
        labelBandaTotal.setText(banda.size() + " secuaces");
        labelBandaDetalle.setText(textoTarjeta(libres + " libres · " + ocupados + " en golpe · "
                + detenidos + " detenidos"));

        List<String[]> misiones = iCtrlPresentacion.listarMisiones(null);
        int hechas = contar(misiones, 5, "COMPLETADA");
        int enMarcha = contar(misiones, 5, "EN_CURSO");
        int bloqueadas = contar(misiones, 5, "BLOQUEADA");
        labelGolpesTotal.setText(misiones.size() + " misiones");
        labelGolpesDetalle.setText(textoTarjeta(hechas + " hecha · " + enMarcha + " en marcha · "
                + bloqueadas + " bloqueadas"));

        int candidatos = iCtrlPresentacion.listarEnOferta().size();
        labelWantedTotal.setText(candidatos + " candidatos");
        labelWantedDetalle.setText(textoTarjeta("nuevos en " + (24 - hora % 24) + " h"));
    }

    /** Configura la caja, la hora, los botones superiores, el bocadillo del Don, los botones de sección,
     * el panel de golpes y los eventos. */
    private void inicializarComponentes() {
        //Caja, día y hora de juego
        labelCaja.setFont(Estilo.fuenteTitulos(44f));
        labelCaja.setForeground(Estilo.VERDE);
        labelCaja.setBounds(24, 18, 240, 56);
        add(labelCaja);

        labelDia.setFont(Estilo.fuenteTitulos(22f));
        labelDia.setForeground(Estilo.BLANCO);
        labelDia.setBounds(272, 24, 190, 28);
        add(labelDia);

        labelHoraJuego.setFont(Estilo.fuenteTexto(Font.PLAIN, 12));
        labelHoraJuego.setForeground(Estilo.BLANCO);
        labelHoraJuego.setBounds(272, 50, 190, 16);
        add(labelHoraJuego);

        //Avisos, avanzar y menú
        Estilo.aplicarEstiloBoton(botonAvisos, Estilo.ROSA, Estilo.ROSA_OSCURO, 16f);
        botonAvisos.setBounds(466, 26, 109, 42);
        add(botonAvisos);

        Estilo.aplicarEstiloBoton(botonAvanzar, Estilo.MORADO_OSCURO, Estilo.ROSA, 16f);
        botonAvanzar.setBounds(585, 26, 165, 42);
        add(botonAvanzar);

        Estilo.aplicarEstiloBoton(botonMenu, Estilo.MORADO_OSCURO, Estilo.ROSA, 16f);
        botonMenu.setBounds(759, 26, 81, 42);
        add(botonMenu);

        //Bocadillo de Don
        labelDon.setFont(Estilo.fuenteTexto(Font.BOLD, 12));
        labelDon.setForeground(Estilo.MORADO_OSCURO);
        labelDon.setHorizontalAlignment(SwingConstants.CENTER);
        labelDon.setBounds(892, 22, 196, 96);
        add(labelDon);

        //Botones de la columna a la izquierda
        String[] textos = {"GOLPES", "LA BANDA", "WANTEDIN", "MERCADO NEGRO",
                "PLANIFICAR", "RONDA AUTOMÁTICA", "ESTADÍSTICAS"};
        String[] pantallas = {VistaPrincipal.PANTALLA_MISIONES, VistaPrincipal.PANTALLA_SECUACES,
                VistaPrincipal.PANTALLA_WANTEDIN, VistaPrincipal.PANTALLA_MERCADO,
                VistaPrincipal.PANTALLA_PLANIFICACION, VistaPrincipal.PANTALLA_RONDA,
                VistaPrincipal.PANTALLA_ESTADISTICAS};
        for (int i = 0; i < textos.length; i++) {
            JButton botonSeccion = crearBotonSeccion(textos[i], pantallas[i]);
            botonSeccion.setBounds(24, 101 + i * 64, 218, 54);
            add(botonSeccion);
        }

        add(crearPanelGolpes());

        //Eventos
        botonAvanzar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                actionPerformed_botonAvanzar(event);
            }
        });

        botonAvisos.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                actionPerformed_botonAvisos(event);
            }
        });

        botonMenu.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                actionPerformed_botonMenu(event);
            }
        });
    }

    /** Crea el panel de golpes en marcha con su lista y las tres tarjetas de resumen. */
    private JPanel crearPanelGolpes() {
        panelGolpes.setBackground(Estilo.PANEL);
        panelGolpes.setBorder(BorderFactory.createLineBorder(Estilo.BORDE_PANEL, 1));
        panelGolpes.setBounds(265, 101, 575, 502);

        JLabel labelTituloPanel = new JLabel("GOLPES EN MARCHA");
        labelTituloPanel.setFont(Estilo.fuenteTitulos(22f));
        labelTituloPanel.setForeground(Estilo.BLANCO);
        labelTituloPanel.setBounds(16, 12, 300, 32);
        panelGolpes.add(labelTituloPanel);

        labelEnCurso.setFont(Estilo.fuenteTexto(Font.PLAIN, 12));
        labelEnCurso.setForeground(Estilo.LAVANDA);
        labelEnCurso.setHorizontalAlignment(SwingConstants.RIGHT);
        labelEnCurso.setBounds(400, 20, 159, 18);
        panelGolpes.add(labelEnCurso);

        listaGolpes.setBackground(Estilo.PANEL);
        listaGolpes.setBorder(BorderFactory.createLineBorder(Estilo.LINEA_TABLA, 1));
        listaGolpes.setBounds(16, 52, ANCHO_FILA, 330);
        panelGolpes.add(listaGolpes);

        labelSinGolpes.setFont(Estilo.fuenteTexto(Font.PLAIN, 13));
        labelSinGolpes.setForeground(Estilo.LAVANDA);

        //Tres tarjetas de resumen abajo
        panelGolpes.add(crearTarjeta("Banda", labelBandaTotal, labelBandaDetalle, 16));
        panelGolpes.add(crearTarjeta("Golpes", labelGolpesTotal, labelGolpesDetalle, 200));
        panelGolpes.add(crearTarjeta("WantedIn", labelWantedTotal, labelWantedDetalle, 384));
        return panelGolpes;
    }

    /** Crea la fila de un golpe en marcha con su misión, la hora de fin, una barra de progreso y las horas que quedan. */
    private JPanel crearFilaGolpe(String[] ejecucion) {
        int inicio = Integer.parseInt(ejecucion[3]);
        int fin = Integer.parseInt(ejecucion[4]);
        int restante = Integer.parseInt(ejecucion[5]);

        JPanel fila = new JPanel(null);
        fila.setBackground(Estilo.PANEL);
        fila.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Estilo.LINEA_TABLA));

        JLabel labelMision = new JLabel(ejecucion[1]);
        labelMision.setFont(Estilo.fuenteTitulos(16f));
        labelMision.setForeground(Estilo.BLANCO);
        labelMision.setBounds(16, 12, 270, 20);
        fila.add(labelMision);

        JLabel labelFin = new JLabel("Acaba el " + formatearHora(fin));
        labelFin.setFont(Estilo.fuenteTexto(Font.PLAIN, 12));
        labelFin.setForeground(Estilo.LAVANDA);
        labelFin.setBounds(16, 32, 270, 16);
        fila.add(labelFin);

        //Barra de progreso
        int duracion = fin - inicio;
        int anchoHecho = ANCHO_BARRA;
        if (duracion > 0) {
            anchoHecho = ANCHO_BARRA * (duracion - restante) / duracion;
        }
        JPanel barraHecha = new JPanel();
        barraHecha.setBackground(Estilo.ROSA);
        barraHecha.setBounds(0, 0, anchoHecho, 14);

        JPanel barra = new JPanel(null);
        barra.setBackground(Estilo.MORADO_OSCURO);
        barra.setBorder(BorderFactory.createLineBorder(Estilo.BORDE_PANEL, 1));
        barra.setBounds(292, 25, ANCHO_BARRA, 14);
        barra.add(barraHecha);
        fila.add(barra);

        JLabel labelQuedan = new JLabel("quedan " + restante + " h");
        labelQuedan.setFont(Estilo.fuenteTexto(Font.PLAIN, 13));
        labelQuedan.setForeground(Estilo.NARANJA);
        labelQuedan.setHorizontalAlignment(SwingConstants.RIGHT);
        labelQuedan.setBounds(447, 23, 80, 18);
        fila.add(labelQuedan);
        return fila;
    }

    /** Crea una tarjeta de resumen con su título, su total y su detalle en la posición horizontal indicada. */
    private JPanel crearTarjeta(String titulo, JLabel labelTotal, JLabel labelDetalle, int x) {
        JPanel tarjeta = new JPanel(null);
        tarjeta.setBackground(Estilo.AVISO_NEUTRO_FONDO);
        tarjeta.setBorder(BorderFactory.createLineBorder(Estilo.BORDE_PANEL, 1));
        tarjeta.setBounds(x, 396, 175, 94);

        JLabel labelTitulo = new JLabel(titulo);
        labelTitulo.setFont(Estilo.fuenteTexto(Font.PLAIN, 12));
        labelTitulo.setForeground(Estilo.LAVANDA);
        labelTitulo.setBounds(12, 10, 150, 16);
        tarjeta.add(labelTitulo);

        labelTotal.setFont(Estilo.fuenteTitulos(18f));
        labelTotal.setForeground(Estilo.BLANCO);
        labelTotal.setBounds(12, 28, 155, 24);
        tarjeta.add(labelTotal);

        labelDetalle.setFont(Estilo.fuenteTexto(Font.PLAIN, 11));
        labelDetalle.setForeground(Estilo.TEXTO);
        labelDetalle.setBounds(12, 52, 155, 34);
        tarjeta.add(labelDetalle);
        return tarjeta;
    }

    /** Crea un botón de la columna izquierda que lleva a la pantalla indicada. */
    private JButton crearBotonSeccion(String texto, String pantalla) {
        JButton boton = new JButton(texto);
        Estilo.aplicarEstiloBoton(boton, Estilo.MORADO_OSCURO, Estilo.ROSA, 17f);
        boton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                actionPerformed_botonSeccion(pantalla);
            }
        });
        return boton;
    }

    /** Avanza una hora de juego. El reloj ya avanza solo, el botón sirve para saltar una hora sin esperar. */
    private void actionPerformed_botonAvanzar(ActionEvent event) {
        iCtrlPresentacion.avanzarHora();
    }

    /** Abre los avisos y, al cerrarlos, actualiza la pantalla para quitar el número de avisos sin leer. */
    private void actionPerformed_botonAvisos(ActionEvent event) {
        iCtrlPresentacion.abrirAvisos();
        actualizar();
    }

    /** Abre el menú de pausa. */
    private void actionPerformed_botonMenu(ActionEvent event) {
        iCtrlPresentacion.abrirMenu();
    }

    /** Cambia a la pantalla de la sección pulsada. */
    private void actionPerformed_botonSeccion(String pantalla) {
        iCtrlPresentacion.mostrarPantalla(pantalla);
    }

    /** Cuenta cuántas filas tienen el valor indicado en la columna indicada. */
    private static int contar(List<String[]> filas, int columna, String valor) {
        int total = 0;
        for (String[] fila : filas) {
            if (valor.equals(fila[columna])) {
                total++;
            }
        }
        return total;
    }

    /** Convierte una hora de juego en el texto "DÍA n · hh:00". */
    private static String formatearHora(int hora) {
        int dia = hora / 24 + 1;
        int horaDelDia = hora % 24;
        return "DÍA " + dia + " · " + String.format("%02d:00", horaDelDia);
    }

    /** Envuelve la frase en html para que salte de línea y quede centrada dentro del bocadillo. */
    private static String textoBocadillo(String frase) {
        return "<html><div style='text-align:center'>" + frase + "</div></html>";
    }

    /** Envuelve el texto en html para que el detalle de las tarjetas salte de línea. */
    private static String textoTarjeta(String texto) {
        return "<html>" + texto + "</html>";
    }
}
