package cl.kaiju.appkaiju.viewmodel.catalogo

import cl.kaiju.appkaiju.model.producto.Producto
import cl.kaiju.appkaiju.repository.catalogo.InventarioRepository
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class CatalogoViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()

    private val roja = Producto(
        sku = "101", nombre = "Polera Roja Kaiju", categoria = "Polera",
        precio = 15000.0, cantidadDisponible = 10, stockMinimo = 2
    )
    private val azul = Producto(
        sku = "102", nombre = "Polera Azul Kaiju", categoria = "Polera",
        precio = 15000.0, cantidadDisponible = 5, stockMinimo = 1
    )
    private val blanca = Producto(
        sku = "103", nombre = "Polera Blanca Kaiju", categoria = "Figuras",
        precio = 15000.0, cantidadDisponible = 0, stockMinimo = 2
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // Crea el ViewModel y se suscribe a los flujos (usan WhileSubscribed, así que
    // sin un colector no emiten valores).
    private fun TestScope.crearVm(
        lista: List<Producto> = listOf(roja, azul, blanca)
    ): CatalogoViewModel {
        val repo = mockk<InventarioRepository>()
        every { repo.productos } returns flowOf(lista)
        val vm = CatalogoViewModel(repo)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.productosFiltrados.collect { }
        }
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.categorias.collect { }
        }
        runCurrent()
        return vm
    }

    // ---------- estado inicial ----------

    @Test
    fun `sin filtros muestra todos los productos`() = runTest {
        val vm = crearVm()

        assertEquals(3, vm.productosFiltrados.value.size)
        assertEquals("", vm.busqueda.value)
        assertNull(vm.categoriaSeleccionada.value)
    }

    @Test
    fun `categorias son distintas y estan ordenadas`() = runTest {
        val vm = crearVm()

        assertEquals(listOf("Figuras", "Polera"), vm.categorias.value)
    }

    @Test
    fun `sin productos las listas quedan vacias`() = runTest {
        val vm = crearVm(lista = emptyList())

        assertTrue(vm.productosFiltrados.value.isEmpty())
        assertTrue(vm.categorias.value.isEmpty())
    }

    // ---------- búsqueda ----------

    @Test
    fun `busca por nombre sin distinguir mayusculas`() = runTest {
        val vm = crearVm()

        vm.onBusquedaChange("ROJA")
        runCurrent()

        assertEquals(listOf(roja), vm.productosFiltrados.value)
    }

    @Test
    fun `busca por sku`() = runTest {
        val vm = crearVm()

        vm.onBusquedaChange("102")
        runCurrent()

        assertEquals(listOf(azul), vm.productosFiltrados.value)
    }

    @Test
    fun `la busqueda recorta espacios`() = runTest {
        val vm = crearVm()

        vm.onBusquedaChange("  blanca  ")
        runCurrent()

        assertEquals(listOf(blanca), vm.productosFiltrados.value)
    }

    @Test
    fun `una busqueda de solo espacios muestra todos`() = runTest {
        val vm = crearVm()

        vm.onBusquedaChange("    ")
        runCurrent()

        assertEquals(3, vm.productosFiltrados.value.size)
    }

    @Test
    fun `una busqueda sin coincidencias devuelve lista vacia`() = runTest {
        val vm = crearVm()

        vm.onBusquedaChange("zzz")
        runCurrent()

        assertTrue(vm.productosFiltrados.value.isEmpty())
    }

    @Test
    fun `la busqueda se corta a 40 caracteres`() = runTest {
        val vm = crearVm()

        vm.onBusquedaChange("a".repeat(100))

        assertEquals(40, vm.busqueda.value.length)
    }

    // ---------- categoría ----------

    @Test
    fun `filtra por categoria`() = runTest {
        val vm = crearVm()

        vm.onCategoriaChange("Polera")
        runCurrent()

        assertEquals("Polera", vm.categoriaSeleccionada.value)
        assertEquals(listOf(roja, azul), vm.productosFiltrados.value)
    }

    @Test
    fun `categoria null vuelve a mostrar todas`() = runTest {
        val vm = crearVm()
        vm.onCategoriaChange("Polera")
        runCurrent()

        vm.onCategoriaChange(null)
        runCurrent()

        assertNull(vm.categoriaSeleccionada.value)
        assertEquals(3, vm.productosFiltrados.value.size)
    }

    @Test
    fun `categoria y busqueda se combinan`() = runTest {
        val vm = crearVm()

        vm.onCategoriaChange("Polera")
        vm.onBusquedaChange("azul")
        runCurrent()

        assertEquals(listOf(azul), vm.productosFiltrados.value)
    }

    @Test
    fun `categoria y busqueda sin interseccion devuelven vacio`() = runTest {
        val vm = crearVm()

        vm.onCategoriaChange("Figuras")
        vm.onBusquedaChange("roja")
        runCurrent()

        assertTrue(vm.productosFiltrados.value.isEmpty())
    }
}