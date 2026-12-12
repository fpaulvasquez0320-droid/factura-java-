package factura;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class FacturaTest {

    private ServicioPrecios precios;
    private Factura factura;

    @BeforeEach
    void preparar() {
        precios = mock(ServicioPrecios.class);
        when(precios.precioDe("CUADERNO")).thenReturn(2.50);
        when(precios.precioDe("LAPICERO")).thenReturn(1.20);
        when(precios.precioDe("REGLA")).thenReturn(3.00);
        factura = new Factura(precios);
    }

    @Test
    void subtotalMultiplicaCantidadPorPrecio() {
        factura.agregar("CUADERNO", 4);
        assertEquals(10.00, factura.subtotal(), 0.001);
    }

    @Test
    void rechazaCantidadMenorQueUnoAlAgregar() {
        assertThrows(IllegalArgumentException.class, () -> factura.agregar("LAPICERO", 0));
        assertThrows(IllegalArgumentException.class, () -> factura.agregar("LAPICERO", -3));
    }

    @Test
    void rechazaPorcentajeDeDescuentoInvalido() {
        assertThrows(IllegalArgumentException.class, () -> factura.aplicarDescuento(-5));
        assertThrows(IllegalArgumentException.class, () -> factura.aplicarDescuento(150));
    }

    @Test
    void acumulaSubtotalDeVariosArticulos() {
        factura.agregar("LAPICERO", 5);
        factura.agregar("REGLA", 2);
        assertEquals(12.00, factura.subtotal(), 0.001);
    }

    @Test
    void calculaQuincePorCientoDeIvaSobreSubtotal() {
        factura.agregar("REGLA", 2);
        assertEquals(0.90, factura.iva(), 0.001);
    }

    @Test
    void aplicaDescuentoAntesDeCalcularTotalConIva() {
        factura.agregar("LAPICERO", 5);
        factura.agregar("REGLA", 2);
        factura.aplicarDescuento(25);
        assertEquals(10.35, factura.total(), 0.001);
    }

    @Test
    void totalEsCeroCuandoDescuentoEsTotal() {
        factura.agregar("REGLA", 1);
        factura.aplicarDescuento(100);
        assertEquals(0.00, factura.total(), 0.001);
    }

    @Test
    void totalSinArticulosAgregadosEsCero() {
        assertEquals(0.00, factura.total(), 0.001);
    }

    @Test
    void solicitaPrecioDelArticuloUna solaVez() {
        factura.agregar("REGLA", 3);
        verify(precios, times(1)).precioDe("REGLA");
    }
}