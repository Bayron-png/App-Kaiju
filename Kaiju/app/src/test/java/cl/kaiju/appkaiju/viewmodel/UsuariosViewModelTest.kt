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
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class UsuariosViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val repository = mockk<UsuarioRepository>(relaxed = true)

    private val rolPrueba = RolDto(id = 1, nombre = "Administrador")
    private val usuarioPrueba = UsuarioDto(id = 10, nombre = "Juan Perez", correo = "juan@kaiju.cl", rolId = 1, rol = "Administrador")

    private fun crearViewModel(idUsuarioActual: Int? = 99) = UsuariosViewModel(
        repository = repository,
        idUsuarioActual = { idUsuarioActual }
    )

    @Test
    fun `cargar obtiene lista de usuarios y roles correctamente`() {
        coEvery { repository.listarUsuarios() } returns listOf(usuarioPrueba)
        coEvery { repository.listarRoles() } returns listOf(rolPrueba)

        val vm = crearViewModel()

        assertEquals(1, vm.estado.value.usuarios.size)
        assertEquals(usuarioPrueba, vm.estado.value.usuarios.first())
        assertEquals(1, vm.estado.value.roles.size)
        assertEquals(rolPrueba, vm.estado.value.roles.first())
    }

    @Test
    fun `abrirNuevo inicializa un formulario vacio`() {
        coEvery { repository.listarRoles() } returns listOf(rolPrueba)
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

    @Test
    fun `guardar con campos vacios muestra errores de validacion`() {
        coEvery { repository.listarRoles() } returns listOf(rolPrueba)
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
}
