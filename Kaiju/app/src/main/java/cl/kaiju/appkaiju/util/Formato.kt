package cl.kaiju.appkaiju.util

import java.text.NumberFormat
import java.util.Locale

fun formatearPrecio(precio: Double): String {
    val formato = NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CL"))
    return formato.format(precio)
}
