package cl.kaiju.appkaiju.viewmodel

import cl.kaiju.appkaiju.data.remote.dto.RolDto
import cl.kaiju.appkaiju.data.remote.dto.UsuarioDto
import cl.kaiju.appkaiju.repository.login.UsuarioRepository
import cl.kaiju.appkaiju.util.MainDispatcherRule
import cl.kaiju.appkaiju.viewmodel.usuarios.UsuariosViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.io.IOException

class UsuariosViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val repository = mockk<UsuarioRepository>(relaxed = true)

    private val rolPrueba = RolDto(id = 1, nombre = "Administrador")
    private val usuarioPrueba = UsuarioDto(id = 10, nombre = "Juan Perez", correo = "juan@kaiju.cl", rolId = 1, rol = "Administrador")

    @Before
    fun stubsBase() {
        coEvery { repository.listarUsuarios() } returns listOf(usuarioPrueba)
        coEvery { repository.listarRoles() } returns listOf(rolPrueba)
    }

    private fun crearViewModel(idUsuarioActual: Int? = 99) = UsuariosViewModel(
        repository = repository,
        idUsuarioActual = { idUsuarioActual }
    )

    private fun llenarFormularioNuevo(
        vm: UsuariosViewModel,
        nombre: String = "Ana Soto",
        correo: String = "ana@kaiju.cl",
        password: String = "12345678"
    ) {
        vm.abrirNuevo()
        vm.onNombreChange(nombre)
        vm.onCorreoChange(correo)
        vm.onPasswordChange(password)
    }

    // ---------- cargar ----------

    @Test
    fun `cargar obtiene lista de usuarios y roles correctamente`() {
        val vm = crearViewModel()

        assertEquals(1, vm.estado.value.usuarios.size)
        assertEquals(usuarioPrueba, vm.estado.value.usuarios.first())
        assertEquals(1, vm.estado.value.roles.size)
        assertEquals(rolPrueba, vm.estado.value.roles.first())
    }

    @Test
    fun `cargar con error de red muestra el error y deja de cargar`() {
        coEvery { repository.listarUsuarios() } throws IOException("sin red")

        val vm = crearViewModel()

        assertNotNull(vm.estado.value.error)
        assertFalse(vm.estado.value.cargando)
    }

    @Test
    fun `mensajeMostrado limpia el mensaje`() {
        val vm = crearViewModel(idUsuarioActual = 99)
        vm.pedirEliminar(usuarioPrueba)
        vm.confirmarEliminar()
        assertNotNull(vm.estado.value.mensaje)

        vm.mensajeMostrado()

        assertNull(vm.estado.value.mensaje)
    }

    // ---------- abrir y cerrar formulario ----------

    @Test
    fun `abrirNuevo inicializa un formulario vacio`() {
        val vm = crearViewModel()

        vm.abrirNuevo()

        val form = vm.estado.value.formulario
        assertNotNull(form)
        assertEquals("", form?.nombre)
        assertEquals(rolPrueba.id, form?.rolId)
    }

    @Test
    fun `abrirEdicion carga los datos del usuario a editar`() {
        val vm = crearViewModel()

        vm.abrirEdicion(usuarioPrueba)

        val form = vm.estado.value.formulario
        assertNotNull(form)
        assertEquals(usuarioPrueba.id, form?.id)
        assertEquals("Juan Perez", form?.nombre)
        assertEquals("juan@kaiju.cl", form?.correo)
    }

    @Test
    fun `cerrarFormulario limpia el estado del formulario`() {
        val vm = crearViewModel()
        vm.abrirEdicion(usuarioPrueba)

        vm.cerrarFormulario()

        assertNull(vm.estado.value.formulario)
    }

    // ---------- campos del formulario ----------

    @Test
    fun `onNombreChange corta a 60 caracteres`() {
        val vm = crearViewModel()
        vm.abrirNuevo()

        vm.onNombreChange("a".repeat(100))

        assertEquals(60, vm.estado.value.formulario?.nombre?.length)
    }

    @Test
    fun `onCorreoChange quita espacios y corta a 60`() {
        val vm = crearViewModel()
        vm.abrirNuevo()

        vm.onCorreoChange(" a b@kaiju.cl ")
        assertEquals("ab@kaiju.cl", vm.estado.value.formulario?.correo)

        vm.onCorreoChange("x".repeat(100))
        assertEquals(60, vm.estado.value.formulario?.correo?.length)
    }

    @Test
    fun `onPasswordChange corta a 40 caracteres`() {
        val vm = crearViewModel()
        vm.abrirNuevo()

        vm.onPasswordChange("p".repeat(80))

        assertEquals(40, vm.estado.value.formulario?.password?.length)
    }

    @Test
    fun `onRolChange cambia el rol seleccionado`() {
        val vm = crearViewModel()
        vm.abrirNuevo()

        vm.onRolChange(5)

        assertEquals(5, vm.estado.value.formulario?.rolId)
        assertNull(vm.estado.value.formulario?.errorRol)
    }

    @Test
    fun `cambiar un campo sin formulario abierto no hace nada`() {
        val vm = crearViewModel()

        vm.onNombreChange("Hola")

        assertNull(vm.estado.value.formulario)
    }

    // ---------- guardar: validaciones ----------

    @Test
    fun `guardar sin formulario abierto no hace nada`() {
        val vm = crearViewModel()

        vm.guardar()

        coVerify(exactly = 0) { repository.crearUsuario(any(), any(), any(), any()) }
    }

    @Test
    fun `guardar con campos vacios muestra errores de validacion`() {
        val vm = crearViewModel()
        vm.abrirNuevo()

        vm.guardar()

        val form = vm.estado.value.formulario
        assertNotNull(form)
        assertEquals("Ingresa el nombre del usuario.", form?.errorNombre)
        assertEquals("Ingresa el correo.", form?.errorCorreo)
        assertEquals("Ingresa una contraseña.", form?.errorPassword)
        coVerify(exactly = 0) { repository.crearUsuario(any(), any(), any(), any()) }
    }

    @Test
    fun `guardar con correo invalido muestra error de formato`() {
        val vm = crearViewModel()
        llenarFormularioNuevo(vm, correo = "correo-malo")

        vm.guardar()

        assertEquals("Ingresa un correo válido.", vm.estado.value.formulario?.errorCorreo)
        coVerify(exactly = 0) { repository.crearUsuario(any(), any(), any(), any()) }
    }

    @Test
    fun `guardar con password corta muestra error`() {
        val vm = crearViewModel()
        llenarFormularioNuevo(vm, password = "123")

        vm.guardar()

        assertEquals("Mínimo 8 caracteres.", vm.estado.value.formulario?.errorPassword)
    }

    @Test
    fun `guardar sin rol seleccionado muestra error de perfil`() {
        coEvery { repository.listarRoles() } returns emptyList()
        val vm = crearViewModel()
        llenarFormularioNuevo(vm)

        vm.guardar()

        assertEquals("Selecciona un perfil.", vm.estado.value.formulario?.errorRol)
    }

    // ---------- guardar: crear y editar ----------

    @Test
    fun `guardar crea el usuario, cierra el formulario y muestra mensaje`() {
        val vm = crearViewModel()
        llenarFormularioNuevo(vm)

        vm.guardar()

        coVerify(exactly = 1) {
            repository.crearUsuario("Ana Soto", "ana@kaiju.cl", "12345678", 1)
        }
        assertNull(vm.estado.value.formulario)
        assertEquals("Usuario creado.", vm.estado.value.mensaje)
    }

    @Test
    fun `guardar en edicion sin password no la cambia`() {
        val vm = crearViewModel()
        vm.abrirEdicion(usuarioPrueba)

        vm.guardar()

        coVerify(exactly = 1) {
            repository.actualizarUsuario(
                id = 10,
                nombre = "Juan Perez",
                correo = "juan@kaiju.cl",
                rolId = 1,
                password = null
            )
        }
        assertNull(vm.estado.value.formulario)
        assertEquals("Usuario actualizado.", vm.estado.value.mensaje)
    }

    @Test
    fun `guardar en edicion con password nueva la envia`() {
        val vm = crearViewModel()
        vm.abrirEdicion(usuarioPrueba)
        vm.onPasswordChange("nueva12345")

        vm.guardar()

        coVerify(exactly = 1) {
            repository.actualizarUsuario(
                id = 10,
                nombre = "Juan Perez",
                correo = "juan@kaiju.cl",
                rolId = 1,
                password = "nueva12345"
            )
        }
    }

    @Test
    fun `guardar con error del repositorio deja el formulario abierto con error`() {
        coEvery {
            repository.crearUsuario(any(), any(), any(), any())
        } throws IOException("sin red")
        val vm = crearViewModel()
        llenarFormularioNuevo(vm)

        vm.guardar()

        val form = vm.estado.value.formulario
        assertNotNull(form)
        assertNotNull(form?.errorGeneral)
        assertFalse(form?.guardando ?: true)
    }

    // ---------- eliminar ----------

    @Test
    fun `pedirEliminar y cancelarEliminar actualizan el usuario a eliminar`() {
        val vm = crearViewModel()

        vm.pedirEliminar(usuarioPrueba)
        assertEquals(usuarioPrueba, vm.estado.value.usuarioAEliminar)

        vm.cancelarEliminar()
        assertNull(vm.estado.value.usuarioAEliminar)
    }

    @Test
    fun `confirmarEliminar sin usuario seleccionado no hace nada`() {
        val vm = crearViewModel()

        vm.confirmarEliminar()

        coVerify(exactly = 0) { repository.eliminarUsuario(any()) }
    }

    @Test
    fun `confirmarEliminar elimina el usuario seleccionado`() {
        val vm = crearViewModel(idUsuarioActual = 99)
        vm.pedirEliminar(usuarioPrueba)

        vm.confirmarEliminar()

        coVerify(exactly = 1) { repository.eliminarUsuario(10) }
        assertNull(vm.estado.value.usuarioAEliminar)
        assertEquals("Usuario eliminado.", vm.estado.value.mensaje)
    }

    @Test
    fun `confirmarEliminar propio usuario muestra mensaje de error y no elimina`() {
        val vm = crearViewModel(idUsuarioActual = 10)
        vm.pedirEliminar(usuarioPrueba)

        vm.confirmarEliminar()

        assertEquals("No puedes eliminar tu propio usuario.", vm.estado.value.error)
        coVerify(exactly = 0) { repository.eliminarUsuario(10) }
    }

    @Test
    fun `confirmarEliminar con error del repositorio muestra el error`() {
        coEvery { repository.eliminarUsuario(any()) } throws IOException("sin red")
        val vm = crearViewModel(idUsuarioActual = 99)
        vm.pedirEliminar(usuarioPrueba)

        vm.confirmarEliminar()

        assertNotNull(vm.estado.value.error)
        assertNull(vm.estado.value.usuarioAEliminar)
    }
}
