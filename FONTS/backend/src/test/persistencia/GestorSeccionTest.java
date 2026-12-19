package test.persistencia;

import main.persistencia.*;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Answers;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * @author Alejandro
 */

@RunWith(MockitoJUnitRunner.class)
public class GestorSeccionTest {
    private static final String[] COLUMNAS = {"nombre", "cantidad"};

    // GestorSeccion es abstracta
    @Mock(answer = Answers.CALLS_REAL_METHODS) private GestorSeccion gestor;

    @Before
    public void setUp() { // los lenient son para que Mockito no de error si un when no se usa (para cuando no se use getNombreSeccion)
        lenient().when(gestor.getNombreSeccion()).thenReturn("PRUEBA");
        lenient().when(gestor.getColumnas()).thenReturn(COLUMNAS);
    }

    private String[] fila(String... campos) {
        return campos;
    }

    // Escribe y vuelve a leer una fila, y comprueba que no ha cambiado
    private void assertSeRecuperaIgual(String[] fila) {
        List<String> lineas = gestor.escribirSeccion(List.<String[]>of(fila));
        List<String[]> leidas = gestor.leerSeccion(lineas.subList(1, lineas.size()), 2);

        assertEquals(1, leidas.size());
        assertArrayEquals(fila, leidas.get(0));
    }

    // Comprueba que la seccion empieza con su cabecera, sigue con el comentario de las columnas
    // y tiene una linea por fila, usando el nombre y las columnas que da la subclase
    @Test
    public void testEscribirSeccion() {
        List<String> lineas = gestor.escribirSeccion(List.of(fila("Katana", "3"), fila("Lancha", "1")));

        assertEquals(List.of("[PRUEBA]", "# nombre|cantidad", "Katana|3", "Lancha|1"), lineas);
        verify(gestor, atLeastOnce()).getNombreSeccion();
        verify(gestor, atLeastOnce()).getColumnas();
    }

    // Comprueba que una seccion sin filas solo tiene la cabecera y el comentario
    @Test
    public void testEscribirSeccionVacia() {
        assertEquals(List.of("[PRUEBA]", "# nombre|cantidad"), gestor.escribirSeccion(List.of()));
    }

    // Comprueba que el separador y el caracter de escape se escriben precedidos del escape
    @Test
    public void testEscribirEscapaSeparadorYEscape() {
        List<String> lineas = gestor.escribirSeccion(List.<String[]>of(fila("a|b\\c", "1")));

        assertEquals("a\\|b\\\\c|1", lineas.get(2));
    }

    // Comprueba que los textos con caracteres especiales se recuperan exactamente iguales
    @Test
    public void testCamposEspecialesSeRecuperanIguales() {
        String[] textos = {"a|b", "a\\b", "\\", "|", "\\|", "acaba en \\", "Camión ñ 100 %", " espacios "};

        for (String texto : textos) {
            assertSeRecuperaIgual(fila(texto, "1"));
        }
    }

    // Comprueba que un campo null se escribe vacio y se lee como texto vacio
    @Test
    public void testNullSeGuardaComoCampoVacio() {
        String linea = gestor.escribirSeccion(List.<String[]>of(fila("Katana", null))).get(2);

        assertEquals("Katana|", linea);
        assertArrayEquals(fila("Katana", ""), gestor.leerSeccion(List.of(linea), 1).get(0));
    }

    // Comprueba que los campos vacios al principio y al final no se pierden
    @Test
    public void testCamposVaciosEnLosExtremos() {
        assertSeRecuperaIgual(fila("", ""));
        assertSeRecuperaIgual(fila("", "1"));
        assertSeRecuperaIgual(fila("Katana", ""));
    }

    // Comprueba que al leer se ignoran los comentarios y las lineas vacias
    @Test
    public void testLeerIgnoraComentariosYLineasVacias() {
        List<String[]> filas = gestor.leerSeccion(List.of("# nombre|cantidad", "", "   ", "Katana|3", "# otro"), 1);

        assertEquals(1, filas.size());
        assertArrayEquals(fila("Katana", "3"), filas.get(0));
    }

    // Comprueba que una seccion sin filas se lee como una lista vacia
    @Test
    public void testLeerSeccionVacia() {
        assertTrue(gestor.leerSeccion(List.of("# nombre|cantidad"), 1).isEmpty());
    }

    // Comprueba que una fila con menos campos que columnas se rechaza indicando la seccion y la linea
    @Test
    public void testLeerFaltanCamposIndicaSeccionYLinea() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> gestor.leerSeccion(List.of("# nombre|cantidad", "Katana|3", "Lancha"), 10));

        assertTrue(e.getMessage().contains("PRUEBA"));
        assertTrue(e.getMessage().contains("linea 12"));
    }

    // Comprueba que una fila con mas campos que columnas tambien se rechaza
    @Test(expected = IllegalArgumentException.class)
    public void testLeerSobranCamposLanzaExcepcion() {
        gestor.leerSeccion(List.of("Katana|3|extra"), 1);
    }

    // Comprueba que una linea que acaba con el caracter de escape se rechaza
    @Test(expected = IllegalArgumentException.class)
    public void testLeerEscapeSinTerminarLanzaExcepcion() {
        gestor.leerSeccion(List.of("Katana|3\\"), 1);
    }

    // Comprueba que no se puede escribir una fila con un numero de campos distinto al de columnas
    @Test(expected = IllegalArgumentException.class)
    public void testEscribirColumnasIncorrectasLanzaExcepcion() {
        gestor.escribirSeccion(List.<String[]>of(fila("Katana")));
    }

    // Comprueba que leer depende solo de las columnas de la subclase: con tres columnas se aceptan tres campos
    @Test
    public void testLeerUsaLasColumnasDeLaSubclase() {
        when(gestor.getColumnas()).thenReturn(new String[] {"a", "b", "c"});

        assertArrayEquals(fila("1", "2", "3"), gestor.leerSeccion(List.of("1|2|3"), 1).get(0));
        verify(gestor, atLeastOnce()).getColumnas();
    }
}
