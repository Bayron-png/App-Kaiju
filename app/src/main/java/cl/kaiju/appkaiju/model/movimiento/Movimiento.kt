package cl.kaiju.appkaiju.model.movimiento

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class TipoMovimiento(val etiqueta: String) {
    ENTRADA("Entrada"),
    SALIDA("Salida"),
    AJUSTE("Ajuste")
}

// RN-05: un movimiento guarda fecha, tipo, cantidad y quién lo registró.
// No existe update ni delete para esta tabla: si hay un error se corrige con un ajuste.
@Entity(tableName = "movimientos")
data class Movimiento(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val skuProducto: String,
    val tipo: String,        // etiqueta de TipoMovimiento
    val cantidad: Int,       // en AJUSTE puede ser negativa
    val motivo: String,
    val usuario: String,
    val fecha: Long = System.currentTimeMillis()
)
