package cl.kaiju.appkaiju.viewmodel

import cl.kaiju.appkaiju.model.producto.Producto
import cl.kaiju.appkaiju.repository.catalogo.InventarioRepository
import cl.kaiju.appkaiju.util.MainDispatcherRule
import cl.kaiju.appkaiju.viewmodel.formulario.FormularioProductoViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class FormularioProductoViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val repository = mockk<InventarioRepository>(relaxed = true)

    private fun crearViewModel() = FormularioProductoViewModel(
        skuEditar = null,
        repository = repository,
        usuarioActual = { "Admin Test" }
    )

    private fun FormularioProductoViewModel.llenar(
        sku: String = "SKU-200",
        nombre: String = "Polera Negra Kaiju",
        categoria: String = "Ropa",
        precio: String = "15000",
        stock: String = "10",
        stockMinimo: String = "2"
    ) {
        onSkuChange(sku)
        onNombreChange(nombre)
        onCategoriaChange(categoria)
        onPrecioChange(precio)
        onStockChange(stock)
        onStockMinimoChange(stockMinimo)
    }

    @Test
    fun `datos validos guardan el producto y llaman onExito`() {
        coEvery { repository.existeSku("SKU-200") } returns false
        val vm = crearViewModel().apply { llenar() }
        var exito = false

        vm.guardar { exito = true }

        assertTrue(exito)
        coVerify(exactly = 1) {
            repository.crearProducto(
                match<Producto> { it.sku == "SKU-200" && it.cantidadDisponible == 10 && it.stockMinimo == 2 },
                "Admin Test"
            )
        }
        assertNull(vm.estado.value.errorSku)
    }

    @Test
    fun `sku vacio o por defecto muestra error en el campo sku`() {
        val vm = crearViewModel().apply { llenar(sku = "SKU-") }

        vm.guardar {}

        assertEquals("Ingresa un SKU válido.", vm.estado.value.errorSku)
        coVerify(exactly = 0) { repository.crearProducto(any(), any()) }
    }

    @Test
    fun `sku repetido se rechaza RN-03`() {
        coEvery { repository.existeSku("SKU-101") } returns true
        val vm = crearViewModel().apply { llenar(sku = "SKU-101") }
        var exito = false

        vm.guardar { exito = true }

        assertEquals("Ya existe un producto con ese SKU.", vm.estado.value.errorSku)
        assertTrue(!exito)
        coVerify(exactly = 0) { repository.crearProducto(any(), any()) }
    }

    @Test
    fun `precio en cero o no numerico se rechaza RN-02`() {
        val enCero = crearViewModel().apply { llenar(precio = "0") }
        enCero.guardar {}
        assertEquals("El precio debe ser mayor a 0.", enCero.estado.value.errorPrecio)

        val vacio = crearViewModel().apply { llenar(precio = "") }
        vacio.guardar {}
        assertEquals("Ingresa un precio válido.", vacio.estado.value.errorPrecio)
    }

    @Test
    fun `nombre en blanco y stock inicial vacio muestran sus errores`() {
        val vm = crearViewModel().apply { llenar(nombre = "   ", stock = "") }

        vm.guardar {}

        assertEquals("Ingresa el nombre del producto.", vm.estado.value.errorNombre)
        assertEquals("Ingresa un stock inicial válido.", vm.estado.value.errorStock)
    }

    @Test
    fun `stock minimo ignora caracteres no numericos como el signo menos`() {
        val vm = crearViewModel()

        vm.onStockMinimoChange("5")
        vm.onStockMinimoChange("-3")

        assertEquals("5", vm.estado.value.stockMinimo)
    }
}
