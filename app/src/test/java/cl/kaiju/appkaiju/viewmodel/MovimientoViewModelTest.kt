package cl.kaiju.appkaiju.viewmodel

import cl.kaiju.appkaiju.model.movimiento.TipoMovimiento
import cl.kaiju.appkaiju.model.producto.Producto
import cl.kaiju.appkaiju.model.usuario.RolUsuario
import cl.kaiju.appkaiju.repository.catalogo.InventarioRepository
import cl.kaiju.appkaiju.repository.catalogo.ProductoNoEncontradoException
import cl.kaiju.appkaiju.repository.catalogo.ResultadoMovimiento
import cl.kaiju.appkaiju.repository.catalogo.StockInsuficienteException
import cl.kaiju.appkaiju.util.MainDispatcherRule
import cl.kaiju.appkaiju.viewmodel.movimiento.MovimientoViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class MovimientoViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val repository = mockk<InventarioRepository>(relaxed = true)

    private fun crearViewModel(
        skuInicial: String = "",
        rol: RolUsuario = RolUsuario.ENCARGADO_INVENTARIO
    ) = MovimientoViewModel(
        skuInicial = skuInicial,
        repository = repository,
        rol = { rol },
        usuarioActual = { "Tester Admin" },
        puedeNotificar = { true }
    )

    private fun productoGenerico(sku: String = "SKU-100", stock: Int = 10, min: Int = 2) = Producto(
        sku = sku,
        nombre = "Producto Test",
        categoria = "General",
        precio = 5000.0,
        cantidadDisponible = stock,
        stockMinimo = min
    )

    @Test
    fun `movimiento valido de entrada registra correctamente y reinicia el estado`() {
        val prodAnterior = productoGenerico(stock = 10)
        val prodNuevo = productoGenerico(stock = 15)
        coEvery {
            repository.registrarMovimiento(
                sku = "SKU-100",
                tipo = TipoMovimiento.ENTRADA,
                cantidad = 5,
                motivo = "Reabastecimiento",
                usuario = "Tester Admin"
            )
        } returns ResultadoMovimiento(anterior = prodAnterior, actualizado = prodNuevo)

        val vm = crearViewModel()
        vm.onSkuChange("SKU-100")
        vm.onCantidadChange("5")

        var llamadoRegistrado = false
        vm.registrar {
            llamadoRegistrado = true
        }

        assertTrue(llamadoRegistrado)
        coVerify(exactly = 1) {
            repository.registrarMovimiento("SKU-100", TipoMovimiento.ENTRADA, 5, "Reabastecimiento", "Tester Admin")
        }
        assertEquals("", vm.estado.value.sku)
    }

    @Test
    fun `sku vacio muestra error de validacion`() {
        val vm = crearViewModel()
        vm.onCantidadChange("5")

        var llamadoRegistrado = false
        vm.registrar { llamadoRegistrado = true }

        assertEquals("Ingresa un SKU válido.", vm.estado.value.errorSku)
        assertTrue(!llamadoRegistrado)
        coVerify(exactly = 0) { repository.registrarMovimiento(any(), any(), any(), any(), any()) }
    }

    @Test
    fun `cantidad invalida o menor a cero en entrada muestra error`() {
        val vm = crearViewModel()
        vm.onSkuChange("SKU-100")
        vm.onCantidadChange("0")

        vm.registrar {}

        assertEquals("Ingresa una cantidad mayor a 0.", vm.estado.value.errorCantidad)
        coVerify(exactly = 0) { repository.registrarMovimiento(any(), any(), any(), any(), any()) }
    }

    @Test
    fun `ajuste sin motivo muestra error de motivo RN-04`() {
        val vm = crearViewModel(rol = RolUsuario.ADMINISTRADOR)
        vm.onTipoChange(TipoMovimiento.AJUSTE)
        vm.onSkuChange("SKU-100")
        vm.onCantidadChange("3")
        vm.onMotivoChange("") // Motivo en blanco

        vm.registrar {}

        assertEquals("Todo ajuste debe tener un motivo.", vm.estado.value.errorMotivo)
        coVerify(exactly = 0) { repository.registrarMovimiento(any(), any(), any(), any(), any()) }
    }

    @Test
    fun `producto no encontrado muestra mensaje de error correspondiente`() {
        coEvery {
            repository.registrarMovimiento(any(), any(), any(), any(), any())
        } throws ProductoNoEncontradoException("SKU-INEXISTENTE")

        val vm = crearViewModel()
        vm.onSkuChange("SKU-INEXISTENTE")
        vm.onCantidadChange("2")

        vm.registrar {}

        assertEquals("No existe un producto con el SKU ingresado.", vm.estado.value.errorSku)
    }

    @Test
    fun `stock insuficiente en salida muestra mensaje de error de stock disponible`() {
        coEvery {
            repository.registrarMovimiento(any(), any(), any(), any(), any())
        } throws StockInsuficienteException(disponible = 3)

        val vm = crearViewModel(rol = RolUsuario.VENDEDOR)
        vm.onTipoChange(TipoMovimiento.SALIDA)
        vm.onSkuChange("SKU-100")
        vm.onCantidadChange("10")

        vm.registrar {}

        assertEquals("Stock insuficiente: solo hay 3 unidades disponibles.", vm.estado.value.errorCantidad)
    }
}
