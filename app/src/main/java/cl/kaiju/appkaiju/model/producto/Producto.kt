package cl.kaiju.appkaiju.model.producto

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class EstadoStock(val etiqueta: String) {
    AGOTADO("Agotado"),
    STOCK_BAJO("Stock bajo"),
    DISPONIBLE("Disponible")
}

@Entity(tableName = "productos")
data class Producto(
    @PrimaryKey val sku: String,
    val nombre: String,
    val categoria: String,
    val precio: Double,
    val cantidadDisponible: Int,
    val stockMinimo: Int
) {
    // RN-06: alerta cuando la cantidad disponible es igual o menor al stock mínimo
    val enAlerta: Boolean
        get() = cantidadDisponible <= stockMinimo

    val estadoStock: EstadoStock
        get() = when {
            cantidadDisponible <= 0 -> EstadoStock.AGOTADO
            enAlerta -> EstadoStock.STOCK_BAJO
            else -> EstadoStock.DISPONIBLE
        }
}
