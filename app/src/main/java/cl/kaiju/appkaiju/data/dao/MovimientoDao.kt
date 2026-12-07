package cl.kaiju.appkaiju.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import cl.kaiju.appkaiju.model.movimiento.Movimiento
import kotlinx.coroutines.flow.Flow

// RN-05: a propósito NO hay @Update ni @Delete. Un movimiento no se edita ni se borra.
@Dao
interface MovimientoDao {

    @Insert
    suspend fun insertarMovimiento(movimiento: Movimiento)

    @Query("SELECT * FROM movimientos WHERE skuProducto = :sku ORDER BY fecha DESC, id DESC")
    fun obtenerMovimientosPorProducto(sku: String): Flow<List<Movimiento>>
}
