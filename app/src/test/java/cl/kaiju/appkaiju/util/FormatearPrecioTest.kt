package cl.kaiju.appkaiju.util

import org.junit.Test
import kotlin.test.assertEquals

class FormatearPrecioTest {

    @Test
    fun `formatea miles con punto`() {
        assertEquals("1.500", formatearPrecio(1500.0))
    }

    @Test
    fun `formatea millones con puntos`() {
        assertEquals("1.234.567", formatearPrecio(1234567.0))
    }

    @Test
    fun `cero se muestra como 0`() {
        assertEquals("0", formatearPrecio(0.0))
    }

    @Test
    fun `numero menor a mil no lleva separador`() {
        assertEquals("990", formatearPrecio(990.0))
    }

    @Test
    fun `redondea los decimales`() {
        assertEquals("1.000", formatearPrecio(999.6))
    }
}