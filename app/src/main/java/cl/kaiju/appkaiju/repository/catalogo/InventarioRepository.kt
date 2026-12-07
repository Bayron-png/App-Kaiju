package cl.kaiju.appkaiju.repository.catalogo

import androidx.room.withTransaction
import cl.kaiju.appkaiju.data.dao.MovimientoDao
import cl.kaiju.appkaiju.data.dao.ProductoDao
import cl.kaiju.appkaiju.data.dao.AppDatabase
import cl.kaiju.appkaiju.model.movimiento.Movimiento
import cl.kaiju.appkaiju.model.movimiento.TipoMovimiento
import cl.kaiju.appkaiju.model.producto.Producto
import kotlinx.coroutines.flow.Flow

class StockInsuficienteException(val disponible: Int) : Exception("Stock insuficiente")

class ProductoNoEncontradoException(sku: String) : Exception("No existe el producto $sku")

data class ResultadoMovimiento(val anterior: Producto, val actualizado: Producto)

class InventarioRepository(
    private val database: AppDatabase,
    private val productoDao: ProductoDao,
    private val movimientoDao: MovimientoDao
) {

    val productos: Flow<List<Producto>> = productoDao.obtenerProductos()

    fun observarProducto(sku: String): Flow<Producto?> = productoDao.observarProducto(sku)

    suspend fun buscarProducto(sku: String): Producto? = productoDao.buscarProducto(sku.trim())

    suspend fun existeSku(sku: String): Boolean = productoDao.existeSku(sku.trim())

    // Crea el producto y, si trae cantidad inicial, deja registrado el movimiento (trazabilidad).
    // Las dos escrituras van en una transacción: o se guardan ambas o ninguna.
    suspend fun crearProducto(producto: Producto, usuario: String) {
        database.withTransaction {
            productoDao.insertarProducto(producto)
            if (producto.cantidadDisponible > 0) {
                movimientoDao.insertarMovimiento(
                    Movimiento(
                        skuProducto = producto.sku,
                        tipo = TipoMovimiento.ENTRADA.etiqueta,
                        cantidad = producto.cantidadDisponible,
                        motivo = "Stock inicial",
                        usuario = usuario
                    )
                )
            }
        }
    }

    suspend fun actualizarProducto(producto: Producto) {
        productoDao.actualizarProducto(producto)
    }

    fun obtenerMovimientosPorProducto(sku: String): Flow<List<Movimiento>> =
        movimientoDao.obtenerMovimientosPorProducto(sku)

    // RN-01: la cantidad disponible nunca queda bajo cero (se valida aquí aunque la UI ya lo haga).
    // Entrada suma, salida resta y ajuste suma la cantidad con su signo.
    // La lectura, el cambio de stock y el movimiento van en una sola transacción.
    suspend fun registrarMovimiento(
        sku: String,
        tipo: TipoMovimiento,
        cantidad: Int,
        motivo: String,
        usuario: String
    ): ResultadoMovimiento = database.withTransaction {
        val anterior = productoDao.buscarProducto(sku) ?: throw ProductoNoEncontradoException(sku)

        val delta = when (tipo) {
            TipoMovimiento.ENTRADA -> cantidad
            TipoMovimiento.SALIDA -> -cantidad
            TipoMovimiento.AJUSTE -> cantidad
        }
        val nuevaCantidad = anterior.cantidadDisponible + delta
        if (nuevaCantidad < 0) throw StockInsuficienteException(anterior.cantidadDisponible)

        val actualizado = anterior.copy(cantidadDisponible = nuevaCantidad)
        productoDao.actualizarProducto(actualizado)
        movimientoDao.insertarMovimiento(
            Movimiento(
                skuProducto = sku,
                tipo = tipo.etiqueta,
                cantidad = cantidad,
                motivo = motivo,
                usuario = usuario
            )
        )
        ResultadoMovimiento(anterior, actualizado)
    }
}
