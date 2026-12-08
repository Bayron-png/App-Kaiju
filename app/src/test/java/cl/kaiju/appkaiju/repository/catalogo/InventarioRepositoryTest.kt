package cl.kaiju.appkaiju.repository.catalogo

import androidx.room.withTransaction
import cl.kaiju.appkaiju.data.dao.AppDatabase
import cl.kaiju.appkaiju.data.dao.MovimientoDao
import cl.kaiju.appkaiju.data.dao.ProductoDao
import cl.kaiju.appkaiju.model.movimiento.TipoMovimiento
import cl.kaiju.appkaiju.model.producto.Producto
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class InventarioRepositoryTest {

    private val database = mockk<AppDatabase>(relaxed = true)
    private val productoDao = mockk<ProductoDao>(relaxed = true)
    private val movimientoDao = mockk<MovimientoDao>(relaxed = true)
    private lateinit var repo: InventarioRepository

    // Si Producto exige más campos, agrégalos aquí (es el único lugar donde se crea).
    private fun producto(sku: String = "A1", cantidad: Int = 10) = Producto(
        sku = sku,
        nombre = "Polera Roja Kaiju",
        categoria = "Polera",
        precio = 15000.0,
        cantidadDisponible = cantidad,
        stockMinimo = 2
    )

    @Before
    fun setUp() {
        // withTransaction es una función de extensión: se ejecuta el bloque directamente.
        mockkStatic("androidx.room.RoomDatabaseKt")
        coEvery { database.withTransaction(any<suspend () -> Any?>()) } coAnswers {
            secondArg<suspend () -> Any?>().invoke()
        }
        every { productoDao.obtenerProductos() } returns flowOf(listOf(producto()))
        repo = InventarioRepository(database, productoDao, movimientoDao)
    }

    @After
    fun tearDown() {
        unmockkStatic("androidx.room.RoomDatabaseKt")
    }

    // ---------- lecturas ----------

    @Test
    fun `productos expone los productos del dao`() = runTest {
        val lista = repo.productos.first()

        assertEquals(1, lista.size)
        assertEquals("A1", lista.first().sku)
    }

    @Test
    fun `observarProducto delega en el dao`() = runTest {
        every { productoDao.observarProducto("A1") } returns flowOf(producto())

        assertEquals("A1", repo.observarProducto("A1").first()?.sku)
    }

    @Test
    fun `buscarProducto recorta espacios del sku`() = runTest {
        coEvery { productoDao.buscarProducto("A1") } returns producto()

        val encontrado = repo.buscarProducto("  A1 ")

        assertEquals("A1", encontrado?.sku)
        coVerify(exactly = 1) { productoDao.buscarProducto("A1") }
    }

    @Test
    fun `existeSku recorta espacios del sku`() = runTest {
        coEvery { productoDao.existeSku("A1") } returns true

        assertTrue(repo.existeSku(" A1 "))
    }

    @Test
    fun `obtenerMovimientosPorProducto delega en el dao`() = runTest {
        every { movimientoDao.obtenerMovimientosPorProducto("A1") } returns flowOf(emptyList())

        assertEquals(0, repo.obtenerMovimientosPorProducto("A1").first().size)
    }

    // ---------- crear y actualizar ----------

    @Test
    fun `crearProducto con stock inicial registra el movimiento`() = runTest {
        val nuevo = producto(sku = "B2", cantidad = 5)

        repo.crearProducto(nuevo, usuario = "Camila")

        coVerify(exactly = 1) { productoDao.insertarProducto(nuevo) }
        coVerify(exactly = 1) {
            movimientoDao.insertarMovimiento(match {
                it.skuProducto == "B2" &&
                        it.cantidad == 5 &&
                        it.motivo == "Stock inicial" &&
                        it.usuario == "Camila" &&
                        it.tipo == TipoMovimiento.ENTRADA.etiqueta
            })
        }
    }

    @Test
    fun `crearProducto sin stock inicial no registra movimiento`() = runTest {
        val nuevo = producto(sku = "C3", cantidad = 0)

        repo.crearProducto(nuevo, usuario = "Camila")

        coVerify(exactly = 1) { productoDao.insertarProducto(nuevo) }
        coVerify(exactly = 0) { movimientoDao.insertarMovimiento(any()) }
    }

    @Test
    fun `actualizarProducto delega en el dao`() = runTest {
        val p = producto()

        repo.actualizarProducto(p)

        coVerify(exactly = 1) { productoDao.actualizarProducto(p) }
    }

    // ---------- registrarMovimiento ----------

    @Test
    fun `entrada suma al stock y guarda el movimiento`() = runTest {
        coEvery { productoDao.buscarProducto("A1") } returns producto(cantidad = 10)

        val resultado = repo.registrarMovimiento("A1", TipoMovimiento.ENTRADA, 5, "Compra", "Camila")

        assertEquals(10, resultado.anterior.cantidadDisponible)
        assertEquals(15, resultado.actualizado.cantidadDisponible)
        coVerify(exactly = 1) { productoDao.actualizarProducto(resultado.actualizado) }
        coVerify(exactly = 1) {
            movimientoDao.insertarMovimiento(match {
                it.skuProducto == "A1" &&
                        it.cantidad == 5 &&
                        it.motivo == "Compra" &&
                        it.usuario == "Camila" &&
                        it.tipo == TipoMovimiento.ENTRADA.etiqueta
            })
        }
    }

    @Test
    fun `salida resta del stock`() = runTest {
        coEvery { productoDao.buscarProducto("A1") } returns producto(cantidad = 10)

        val resultado = repo.registrarMovimiento("A1", TipoMovimiento.SALIDA, 4, "Venta", "Camila")

        assertEquals(6, resultado.actualizado.cantidadDisponible)
    }

    @Test
    fun `ajuste positivo suma al stock`() = runTest {
        coEvery { productoDao.buscarProducto("A1") } returns producto(cantidad = 10)

        val resultado = repo.registrarMovimiento("A1", TipoMovimiento.AJUSTE, 3, "Conteo", "Camila")

        assertEquals(13, resultado.actualizado.cantidadDisponible)
    }

    @Test
    fun `ajuste negativo resta del stock`() = runTest {
        coEvery { productoDao.buscarProducto("A1") } returns producto(cantidad = 10)

        val resultado = repo.registrarMovimiento("A1", TipoMovimiento.AJUSTE, -3, "Merma", "Camila")

        assertEquals(7, resultado.actualizado.cantidadDisponible)
    }

    @Test
    fun `salida mayor al stock lanza StockInsuficienteException y no guarda nada`() = runTest {
        coEvery { productoDao.buscarProducto("A1") } returns producto(cantidad = 3)

        val error = assertFailsWith<StockInsuficienteException> {
            repo.registrarMovimiento("A1", TipoMovimiento.SALIDA, 10, "Venta", "Camila")
        }

        assertEquals(3, error.disponible)
        coVerify(exactly = 0) { productoDao.actualizarProducto(any()) }
        coVerify(exactly = 0) { movimientoDao.insertarMovimiento(any()) }
    }

    @Test
    fun `producto inexistente lanza ProductoNoEncontradoException`() = runTest {
        coEvery { productoDao.buscarProducto("X9") } returns null

        assertFailsWith<ProductoNoEncontradoException> {
            repo.registrarMovimiento("X9", TipoMovimiento.ENTRADA, 1, "Compra", "Camila")
        }

        coVerify(exactly = 0) { movimientoDao.insertarMovimiento(any()) }
    }
}