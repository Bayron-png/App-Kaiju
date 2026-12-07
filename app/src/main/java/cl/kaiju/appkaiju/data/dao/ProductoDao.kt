package cl.kaiju.appkaiju.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import cl.kaiju.appkaiju.model.producto.Producto
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductoDao {

    @Query("SELECT * FROM productos ORDER BY nombre")
    fun obtenerProductos(): Flow<List<Producto>>

    @Query("SELECT * FROM productos WHERE sku = :sku")
    fun observarProducto(sku: String): Flow<Producto?>

    @Query("SELECT * FROM productos WHERE sku = :sku")
    suspend fun buscarProducto(sku: String): Producto?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertarProducto(producto: Producto)

    @Update
    suspend fun actualizarProducto(producto: Producto)

    @Query("SELECT EXISTS(SELECT 1 FROM productos WHERE UPPER(sku) = UPPER(:sku))")
    suspend fun existeSku(sku: String): Boolean
}
