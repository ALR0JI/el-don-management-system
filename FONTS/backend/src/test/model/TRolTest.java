package test.model;

import org.junit.*;
import static org.junit.Assert.*;

import main.model.TConsecuencia;
import main.model.TRol;

/**
 * @author Noa
 */
public class TRolTest {

    //Comprueba que existen los 5 roles.
    @Test
    public void testNumeroDeRoles() {
        assertEquals(5, TRol.values().length);
    }

    //Comprueba que los valores del conductor son correctos
    @Test
    public void testValoresConductor() {
        assertEquals(15, TRol.CONDUCTOR.getComision(), 0);
        assertEquals(1500L, TRol.CONDUCTOR.getFianzaBase());
        assertEquals(10, TRol.CONDUCTOR.getProbMuerte(), 0);
    }

    //Comprueba que los valores del asalto son correctos
    @Test
    public void testValoresAsalto() {
        assertEquals(20, TRol.ASALTO.getComision(), 0);
        assertEquals(2000L, TRol.ASALTO.getFianzaBase());
        assertEquals(30, TRol.ASALTO.getProbMuerte(), 0);
    }

    //Comprueba que los valores del hacker son correctos
    @Test
    public void testValoresHacker() {
        assertEquals(3, TRol.HACKER.getComision(), 0);
        assertEquals(300L, TRol.HACKER.getFianzaBase());
        assertEquals(5, TRol.HACKER.getProbMuerte(), 0);
    }

    //Comprueba que los valores del cerrajero son correctos
    @Test
    public void testValoresCerrajero() {
        assertEquals(5, TRol.CERRAJERO.getComision(), 0);
        assertEquals(500L, TRol.CERRAJERO.getFianzaBase());
        assertEquals(15, TRol.CERRAJERO.getProbMuerte(), 0);
    }

    //Comprueba que los valores del negociador son correctos
    @Test
    public void testValoresNegociador() {
        assertEquals(10, TRol.NEGOCIADOR.getComision(), 0);
        assertEquals(1000L, TRol.NEGOCIADOR.getFianzaBase());
        assertEquals(10, TRol.NEGOCIADOR.getProbMuerte(), 0);
    }

    //Comprueba que en todos los roles muerte y detención suman 100.
    @Test
    public void testProbMuerteMasDetencionSuman100() {
        for (TRol rol : TRol.values()) {
            assertEquals("Rol " + rol, 100, rol.getProbMuerte() + rol.getProbDetencion(), 0);
        }
    }

    //Comprueba que el conductor es conductor.
    @Test
    public void testEsConductor() {
        assertTrue(TRol.CONDUCTOR.esConductor());
    }

    //Comprueba que ningún otro rol es conductor.
    @Test
    public void testNoEsConductor() {
        assertFalse(TRol.ASALTO.esConductor());
        assertFalse(TRol.HACKER.esConductor());
        assertFalse(TRol.CERRAJERO.esConductor());
        assertFalse(TRol.NEGOCIADOR.esConductor());
    }

    //Comprueba que una tirada por debajo de la probabilidad de muerte mata al secuaz.
    //Asalto: probabilidad de muerte 30
    @Test
    public void testDecidirConsecuenciaMuerto() {
        assertEquals(TConsecuencia.MUERTO, TRol.ASALTO.decidirConsecuencia(0));
        assertEquals(TConsecuencia.MUERTO, TRol.ASALTO.decidirConsecuencia(29.9));
    }

    //Comprueba que una tirada por encima de la probabilidad de muerte lo detiene.
    @Test
    public void testDecidirConsecuenciaDetenido() {
        assertEquals(TConsecuencia.DETENIDO, TRol.ASALTO.decidirConsecuencia(30.1));
        assertEquals(TConsecuencia.DETENIDO, TRol.ASALTO.decidirConsecuencia(99.9));
    }

    //Comprueba que el límite hace que sea detenido
    @Test
    public void testDecidirConsecuenciaLimite() {
        assertEquals(TConsecuencia.DETENIDO, TRol.ASALTO.decidirConsecuencia(30));
    }

    //Comprueba que decidirConsecuencia usa la probabilidad de muerte de cada rol,
    //con tirada 10 se mata al cerrajero (15%) pero no al hacker (5%)
    @Test
    public void testDecidirConsecuenciaDependeDelRol() {
        assertEquals(TConsecuencia.DETENIDO, TRol.HACKER.decidirConsecuencia(10));
        assertEquals(TConsecuencia.MUERTO, TRol.CERRAJERO.decidirConsecuencia(10));
    }

    //Comprueba que valueOf devuelve el rol correspondiente a cada nombre.
    @Test
    public void testValueOfValido() {
        assertSame(TRol.CONDUCTOR, TRol.valueOf("CONDUCTOR"));
        assertSame(TRol.ASALTO, TRol.valueOf("ASALTO"));
        assertSame(TRol.HACKER, TRol.valueOf("HACKER"));
        assertSame(TRol.CERRAJERO, TRol.valueOf("CERRAJERO"));
        assertSame(TRol.NEGOCIADOR, TRol.valueOf("NEGOCIADOR"));
    }

    //Comprueba que valueOf con un nombre nulo lanza una excepción.
    @Test(expected = IllegalArgumentException.class)
    public void testValueOfNulo() {
        TRol.valueOf(null);
    }

    //Comprueba que valueOf con un nombre que no existe lanza una excepción.
    @Test(expected = IllegalArgumentException.class)
    public void testValueOfInexistente() {
        TRol.valueOf("ESPIA");
    }

    //Comprueba que cada rol devuelve su nombre.
    @Test
    public void testName() {
        assertEquals("CONDUCTOR", TRol.CONDUCTOR.name());
        assertEquals("ASALTO", TRol.ASALTO.name());
        assertEquals("HACKER", TRol.HACKER.name());
        assertEquals("CERRAJERO", TRol.CERRAJERO.name());
        assertEquals("NEGOCIADOR", TRol.NEGOCIADOR.name());
    }

    //Comprueba que toString devuelve el nombre del rol.
    @Test
    public void testToString() {
        assertEquals("CONDUCTOR", TRol.CONDUCTOR.toString());
    }

    //Comprueba que values devuelve los roles en el orden esperado.
    @Test
    public void testValuesOrden() {
        TRol[] esperado = {TRol.CONDUCTOR, TRol.ASALTO, TRol.HACKER, TRol.CERRAJERO, TRol.NEGOCIADOR};
        assertArrayEquals(esperado, TRol.values());
    }

    //Comprueba que compareTo ordena los roles según su orden.
    @Test
    public void testCompareTo() {
        assertTrue(TRol.CONDUCTOR.compareTo(TRol.ASALTO) < 0);
        assertTrue(TRol.NEGOCIADOR.compareTo(TRol.HACKER) > 0);
        assertEquals(0, TRol.CERRAJERO.compareTo(TRol.CERRAJERO));
    }

    //Comprueba que un rol solo es igual a sí mismo.
    @Test
    public void testEquals() {
        assertTrue(TRol.HACKER.equals(TRol.HACKER));
        assertFalse(TRol.HACKER.equals(TRol.CERRAJERO));
        assertFalse(TRol.HACKER.equals(null));
    }

    //Comprueba que hashCode devuelve el orden del rol.
    //Hacker: orden 2
    @Test
    public void testHashCode() {
        assertEquals(2, TRol.HACKER.hashCode());
    }
}
