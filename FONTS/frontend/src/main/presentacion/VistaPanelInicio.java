package presentacion;

import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Panel principal: la pantalla a la que vuelven todos los VOLVER.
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

    public VistaPanelInicio(CtrlPresentacion pCtrlPresentacion) {
        super(RUTA_DIA);
        iCtrlPresentacion = pCtrlPresentacion;
        inicializarComponentes();
    }

    /**
     * Vuelve a pedir los datos al dominio y rellena la pantalla.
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

    //Elige imagen y frase de Don según el tramo del día
    private void actualizarFondo(int hora) {
        int horaDelDia = hora % 24;
        if (horaDelDia >= 6 && horaDelDia <= 8) {
            cambiarFondo(imagenAmanecer);
            labelDon.setText(textoBocadillo("Frase de amanecer."));
        } else if (horaDelDia >= 9 && horaDelDia <= 18) {
            cambiarFondo(imagenDia);
            labelDon.setText(textoBocadillo("Frase de dia."));
        } else if (horaDelDia >= 19 && horaDelDia <= 20) {
            cambiarFondo(imagenAtardecer);
            labelDon.setText(textoBocadillo("Frase de atardecer."));
        } else {
            cambiarFondo(imagenNoche);
            labelDon.setText(textoBocadillo("Frase de noche."));
        }
    }

    //Una fila por golpe.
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
        labelDon.setFont(Estilo.fuenteTexto(Font.BOLD, 15));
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

    private void actionPerformed_botonAvanzar(ActionEvent event) {
        List<String[]> terminadas = iCtrlPresentacion.avanzarHora();
        if (!terminadas.isEmpty()) {
            StringBuilder mensaje = new StringBuilder();
            for (String[] ejecucion : terminadas) {
                mensaje.append(ejecucion[1]).append(": ").append(textoResultado(ejecucion[2])).append("\n");
            }
            JOptionPane.showMessageDialog(this, mensaje.toString(),
                    "Golpes terminados", JOptionPane.INFORMATION_MESSAGE);
        }
        actualizar();
    }

    private void actionPerformed_botonAvisos(ActionEvent event) {
        iCtrlPresentacion.abrirAvisos();
        actualizar();
    }

    private void actionPerformed_botonMenu(ActionEvent event) {
        iCtrlPresentacion.abrirMenu();
    }

    private void actionPerformed_botonSeccion(String pantalla) {
        iCtrlPresentacion.mostrarPantalla(pantalla);
    }

    //Cuántas filas tienen el valor indicado en la columna indicada
    private static int contar(List<String[]> filas, int columna, String valor) {
        int total = 0;
        for (String[] fila : filas) {
            if (valor.equals(fila[columna])) {
                total++;
            }
        }
        return total;
    }

    private static String formatearHora(int hora) {
        int dia = hora / 24 + 1;
        int horaDelDia = hora % 24;
        return "DÍA " + dia + " · " + String.format("%02d:00", horaDelDia);
    }

    private static String textoResultado(String resultado) {
        if ("EXITO".equals(resultado)) {
            return "Éxito";
        } else if ("FRACASO".equals(resultado)) {
            return "Fracaso";
        }
        return "En curso";
    }

    //html para que el texto salte de línea y quede centrado dentro del bocadillo
    private static String textoBocadillo(String frase) {
        return "<html><div style='text-align:center'>" + frase + "</div></html>";
    }

    //html para que el detalle de las tarjetas salte de línea
    private static String textoTarjeta(String texto) {
        return "<html>" + texto + "</html>";
    }
}
