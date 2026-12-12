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
        when(precios.precioDe("MOCHILA")).thenReturn(30.00);
        factura = new Factura(precios);
    }

    // --- PRUEBA DE EJEMPLO (BASE) ---
    @Test
    void subtotalMultiplicaCantidadPorPrecio() {
        factura.agregar("CUADERNO", 4);
        assertEquals(10.00, factura.subtotal(), 0.001);
    }

    // --- EJEMPLO RESUELTO (PASO 3) ---
    @Test
    void ivaEsQuincePorCientoSinDescuento() {
        // Preparar: 2 mochilas de 30 dólares = 60 de subtotal
        factura.agregar("MOCHILA", 2);

        // Actuar y comprobar: 15 % de 60 = 9
        assertEquals(9.00, factura.iva(), 0.001);
    }

    // =========================================================================
    // NUEVAS PRUEBAS (REGLAS R1 A R7)
    // =========================================================================

    // --- REGLA R1: Cantidad debe ser 1 o más ---
    @Test
    void agregarCantidadCeroLanzaExcepcion() {
        // Actuar y Comprobar
        assertThrows(IllegalArgumentException.class, () -> {
            factura.agregar("CUADERNO", 0);
        });
    }

    @Test
    void agregarCantidadNegativaLanzaExcepcion() {
        // Actuar y Comprobar
        assertThrows(IllegalArgumentException.class, () -> {
            factura.agregar("CUADERNO", -2);
        });
    }

    // --- REGLA R2: Subtotal es suma de cantidad x precio unitario ---
    @Test
    void subtotalSumaVariosProductosCorrectamente() {
        // Preparar: 4 cuadernos (10.00) + 3 mochilas (90.00)
        factura.agregar("CUADERNO", 4);
        factura.agregar("MOCHILA", 3);

        // Actuar
        double resultado = factura.subtotal();

        // Comprobar
        assertEquals(100.00, resultado, 0.001);
    }

    // --- REGLA R3: Descuento debe estar entre 0 y 100 ---
    @Test
    void descuentoMayorACienLanzaExcepcion() {
        // Actuar y Comprobar
        assertThrows(IllegalArgumentException.class, () -> {
            factura.aplicarDescuento(101);
        });
    }

    @Test
    void descuentoNegativoLanzaExcepcion() {
        // Actuar y Comprobar
        assertThrows(IllegalArgumentException.class, () -> {
            factura.aplicarDescuento(-1);
        });
    }

    @Test
    void descuentoEnLimitesCeroYCienSonValidos() {
        // Preparar
        factura.agregar("CUADERNO", 4); // Subtotal 10.00

        // Actuar y Comprobar límite 0%
        factura.aplicarDescuento(0);
        assertEquals(11.50, factura.total(), 0.001);

        // Actuar y Comprobar límite 100%
        factura.aplicarDescuento(100);
        assertEquals(0.00, factura.total(), 0.001);
    }

    // --- REGLA R4 y R5: Descuento antes del IVA e IVA es 15% de (subtotal - descuento) ---
    @Test
    void ivaSeCalculaDespuesDeAplicarDescuento() {
        // Preparar: Subtotal 100.00, descuento 10% (10.00) -> Base imponible 90.00
        factura.agregar("CUADERNO", 4);
        factura.agregar("MOCHILA", 3);
        factura.aplicarDescuento(10);

        // Actuar: 15% de 90.00 = 13.50
        double ivaCalculado = factura.iva();

        // Comprobar
        assertEquals(13.50, ivaCalculado, 0.001);
    }

    // --- REGLA R4, R5 y R6: Total = subtotal - descuento + IVA (redondeado a 2 decimales) ---
    @Test
    void totalConDescuentoCalculaCorrectamente() {
        // Preparar: Subtotal 100.00, descuento 10% -> 100 - 10 + 13.50 = 103.50
        factura.agregar("CUADERNO", 4);
        factura.agregar("MOCHILA", 3);
        factura.aplicarDescuento(10);

        // Actuar
        double totalCalculado = factura.total();

        // Comprobar
        assertEquals(103.50, totalCalculado, 0.001);
    }

    @Test
    void facturaVaciaTieneTotalCero() {
        // Actuar
        double total = factura.total();

        // Comprobar
        assertEquals(0.00, total, 0.001);
    }

    @Test
    void totalRedondeaADosDecimales() {
        // Preparar: Precio con 3 decimales -> 1 * 10.333 = 10.333. IVA 15% = 1.54995. Total = 11.88295 -> 11.88
        when(precios.precioDe("LAPIZ")).thenReturn(10.333);
        factura.agregar("LAPIZ", 1);

        // Actuar
        double total = factura.total();

        // Comprobar
        assertEquals(11.88, total, 0.001);
    }

    // --- REGLA R7: Cada producto agregado consulta su precio una sola vez ---
    @Test
    void consultaElPrecioUnaSolaVezPorProducto() {
        // Preparar y Actuar
        factura.agregar("CUADERNO", 4);
        factura.subtotal();
        factura.iva();
        factura.total();

        // Comprobar: Aunque se llamen varios métodos, precioDe se invocó 1 sola vez
        verify(precios, times(1)).precioDe("CUADERNO");
    }
}
