package test.model;

import main.model.Don;
import main.model.MercadoNegro;
import main.model.Objeto;
import main.model.TMovimiento;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * @author Adrià
 */
@RunWith(MockitoJUnitRunner.class)
public class MercadoNegroTest {

    @Mock
    private Don donMock;

    @Mock
    private Objeto objetoMock;

    // test de calcularCoste
    @Test
    public void testCalcularCosteValido() {
        when(objetoMock.getPrecio()).thenReturn(500L);

        assertEquals(500L, MercadoNegro.calcularCoste(objetoMock, 1));
        assertEquals(2000L, MercadoNegro.calcularCoste(objetoMock, 4));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCalcularCosteObjetoNulo() {
        MercadoNegro.calcularCoste(null, 2);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCalcularCosteCantidadCero() {
        MercadoNegro.calcularCoste(objetoMock, 0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCalcularCosteCantidadNegativa() {
        MercadoNegro.calcularCoste(objetoMock, -3);
    }

    // test de comprar
    @Test
    public void testComprarExitoActualizaStockYRegistraPago() {
        when(objetoMock.getPrecio()).thenReturn(500L);
        when(objetoMock.getNombre()).thenReturn("Carga Explosiva C4");
        when(donMock.pagar(TMovimiento.COMPRA, 1500L, "Compra de 3x Carga Explosiva C4")).thenReturn(true);

        boolean resultado = MercadoNegro.comprar(donMock, objetoMock, 3);

        assertTrue(resultado);
        verify(donMock).pagar(TMovimiento.COMPRA, 1500L, "Compra de 3x Carga Explosiva C4");
        verify(objetoMock).añadir(3);
    }

    @Test
    public void testComprarSinSaldoSuficienteNoAnadeStock() {
        when(objetoMock.getPrecio()).thenReturn(500L);
        when(objetoMock.getNombre()).thenReturn("Carga Explosiva C4");
        when(donMock.pagar(TMovimiento.COMPRA, 1000L, "Compra de 2x Carga Explosiva C4")).thenReturn(false);

        boolean resultado = MercadoNegro.comprar(donMock, objetoMock, 2);

        assertFalse(resultado);
        verify(donMock).pagar(TMovimiento.COMPRA, 1000L, "Compra de 2x Carga Explosiva C4");
        verify(objetoMock, never()).añadir(anyInt());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testComprarDonNulo() {
        MercadoNegro.comprar(null, objetoMock, 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testComprarObjetoNulo() {
        MercadoNegro.comprar(donMock, null, 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testComprarCantidadInvalida() {
        MercadoNegro.comprar(donMock, objetoMock, 0);
    }
}