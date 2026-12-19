package test.persistencia;

import main.persistencia.CtrlPersistencia;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * @author Alejandro
 */
public class CtrlPersistenciaTest {
    @Rule
    public TemporaryFolder carpeta = new TemporaryFolder();   // se borra sola al acabar cada test

    private Path ruta;
    private CtrlPersistencia ctrl;

    @Before
    public void setUp() {
        ruta = carpeta.getRoot().toPath().resolve("datos").resolve("partida.txt");
        ctrl = new CtrlPersistencia(ruta.toString());
    }

    @Test
    public void testExistePartida() throws IOException {
        assertFalse(ctrl.existePartida());
        ctrl.guardarPartida(datosEjemplo());
        assertTrue(ctrl.existePartida());
    }

    @Test
    public void testGuardarYCargarDevuelveLosMismosDatos() throws IOException {
        Map<String, List<String[]>> datos = datosEjemplo();
        ctrl.guardarPartida(datos);
        assertDatosIguales(datos, ctrl.cargarPartida());
    }

    @Test
    public void testGuardarSobrescribeYNoDejaTemporal() throws IOException {
        ctrl.guardarPartida(datosEjemplo());

        Map<String, List<String[]>> datos = datosEjemplo();
        datos.put(CtrlPersistencia.PARTIDA, List.<String[]>of(new String[] {"Don", "500", "40"}));
        ctrl.guardarPartida(datos);

        assertDatosIguales(datos, ctrl.cargarPartida());
        assertFalse(Files.exists(ruta.resolveSibling("partida.tmp")));
    }

    @Test
    public void testGuardarConDatosIncompletosNoTocaLaPartidaAnterior() throws IOException {
        ctrl.guardarPartida(datosEjemplo());

        Map<String, List<String[]>> incompletos = datosEjemplo();
        incompletos.remove(CtrlPersistencia.MISIONES);

        assertThrows(IllegalArgumentException.class, () -> ctrl.guardarPartida(incompletos));
        assertDatosIguales(datosEjemplo(), ctrl.cargarPartida());
    }

    @Test
    public void testCargarSinFichero() {
        assertThrows(IOException.class, () -> ctrl.cargarPartida());
    }

    @Test
    public void testCargarFicheroQueNoEsTexto() throws IOException {
        Files.createDirectories(ruta.getParent());
        Files.write(ruta, new byte[] {(byte) 0xFF, (byte) 0xFE, (byte) 0xC3});

        assertThrows(IOException.class, () -> ctrl.cargarPartida());
    }

    @Test
    public void testCargarFicheroVacio() throws IOException {
        Files.createDirectories(ruta.getParent());
        Files.createFile(ruta);

        assertThrows(IllegalArgumentException.class, () -> ctrl.cargarPartida());
    }

    @Test
    public void testCargarSinUnaSeccion() throws IOException {
        ctrl.guardarPartida(datosEjemplo());
        List<String> lineas = new ArrayList<>(Files.readAllLines(ruta));
        lineas.remove("[PARTICIPACIONES]");
        lineas.remove("# ejecucion|secuaz|rol|cobrado|consecuencia");
        Files.write(ruta, lineas);

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> ctrl.cargarPartida());
        assertTrue(e.getMessage().contains("PARTICIPACIONES"));
    }

    @Test
    public void testCargarSeccionRepetida() throws IOException {
        ctrl.guardarPartida(datosEjemplo());
        List<String> lineas = new ArrayList<>(Files.readAllLines(ruta));
        lineas.add("[SECUACES]");
        Files.write(ruta, lineas);

        assertThrows(IllegalArgumentException.class, () -> ctrl.cargarPartida());
    }

    @Test
    public void testCargarDatosAntesDeLaPrimeraSeccion() throws IOException {
        ctrl.guardarPartida(datosEjemplo());
        List<String> lineas = new ArrayList<>(Files.readAllLines(ruta));
        lineas.add(1, "Don|34000|36");
        Files.write(ruta, lineas);

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> ctrl.cargarPartida());
        assertTrue(e.getMessage().contains("Linea 2"));
    }

    @Test
    public void testErrorDeFormatoIndicaLaLineaDelFichero() throws IOException {
        ctrl.guardarPartida(datosEjemplo());
        List<String> lineas = new ArrayList<>(Files.readAllLines(ruta));
        int posicion = lineas.indexOf("Katana|3");
        lineas.set(posicion, "Katana");
        Files.write(ruta, lineas);

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> ctrl.cargarPartida());
        assertTrue(e.getMessage().contains("OBJETOS"));
        assertTrue(e.getMessage().contains("linea " + (posicion + 1) + ":"));
    }

    private Map<String, List<String[]>> datosEjemplo() {
        Map<String, List<String[]>> datos = new LinkedHashMap<>();
        datos.put(CtrlPersistencia.PARTIDA, List.<String[]>of(new String[] {"Don", "34000", "36"}));
        datos.put(CtrlPersistencia.MOVIMIENTOS, List.<String[]>of(
                new String[] {"1", "24", "COMISION", "34000", "Comisión Golpe_Banco"}));
        datos.put(CtrlPersistencia.SECUACES, List.of(
                new String[] {"1", "Tommy", "", "CONDUCTOR", "LIBRE", "6000", "0", "0"},
                new String[] {"2", "Lester", "El | Cerebro", "HACKER", "DETENIDO", "0", "400", "96"}));
        datos.put(CtrlPersistencia.CANDIDATOS, List.<String[]>of(new String[] {"Tito Manolo", "true", "false"}));
        datos.put(CtrlPersistencia.OBJETOS, List.<String[]>of(new String[] {"Katana", "3"}));
        datos.put(CtrlPersistencia.MISIONES, List.of(
                new String[] {"Golpe_Banco", "Centro", "40000", "20.0", "12", "COMPLETADA"},
                new String[] {"Golpe_Puerto", "", "9000", "5.5", "8", "DISPONIBLE"}));
        datos.put(CtrlPersistencia.PLANTILLAS, List.of(
                new String[] {"Golpe_Banco", "CONDUCTOR", "1"},
                new String[] {"Golpe_Puerto", "CONDUCTOR", "1"}));
        datos.put(CtrlPersistencia.PRERREQUISITOS, List.<String[]>of(new String[] {"Golpe_Puerto", "Golpe_Banco"}));
        datos.put(CtrlPersistencia.MATERIAL, List.<String[]>of(new String[] {"Golpe_Banco", "Katana", "1"}));
        datos.put(CtrlPersistencia.EJECUCIONES, List.<String[]>of(
                new String[] {"1", "Golpe_Banco", "MANUAL", "12", "24", "80.0", "EXITO", "true", ""}));
        datos.put(CtrlPersistencia.PARTICIPACIONES, List.<String[]>of(
                new String[] {"1", "1", "CONDUCTOR", "6000", "NINGUNA"}));
        return datos;
    }

    private void assertDatosIguales(Map<String, List<String[]>> esperados, Map<String, List<String[]>> obtenidos) {
        assertEquals(esperados.keySet(), obtenidos.keySet());
        for (String seccion : esperados.keySet()) {
            assertEquals(seccion, esperados.get(seccion).size(), obtenidos.get(seccion).size());
            for (int i = 0; i < esperados.get(seccion).size(); i++) {
                assertArrayEquals(seccion, esperados.get(seccion).get(i), obtenidos.get(seccion).get(i));
            }
        }
    }
}
