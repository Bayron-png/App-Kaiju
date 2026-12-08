package cl.kaiju.appkaiju.viewmodel.login

import cl.kaiju.appkaiju.model.login.SesionActual
import cl.kaiju.appkaiju.model.usuario.RolUsuario
import cl.kaiju.appkaiju.model.usuario.Usuario
import cl.kaiju.appkaiju.repository.login.UsuarioRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()
    private lateinit var repo: UsuarioRepository
    private lateinit var vm: LoginViewModel

    private val usuarioPrueba = Usuario(
        nombre = "Camila Rojas",
        correo = "camila@kaiju.cl",
        rol = RolUsuario.INVITADO
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        repo = mockk()
        vm = LoginViewModel(repo)
    }

    @After
    fun tearDown() {
        SesionActual.cerrarSesion()
        Dispatchers.resetMain()
    }

    private fun httpError(codigo: Int) =
        HttpException(Response.error<Any>(codigo, "{}".toResponseBody(null)))

    private fun llenar(correo: String, contrasena: String) {
        vm.onCorreoChange(correo)
        vm.onContrasenaChange(contrasena)
    }

    // ---------- invitado y cierre de sesión ----------

    @Test
    fun `ingresarComoInvitado deja un usuario invitado autenticado`() {
        vm.ingresarComoInvitado()

        val usuario = vm.estado.value.usuarioAutenticado
        assertNotNull(usuario)
        assertEquals("Invitado", usuario.nombre)
        assertEquals(RolUsuario.INVITADO, usuario.rol)
    }

    @Test
    fun `cerrarSesion reinicia el estado`() {
        llenar("a@b.cl", "1234")
        vm.ingresarComoInvitado()

        vm.cerrarSesion()

        val estado = vm.estado.value
        assertEquals("", estado.correo)
        assertEquals("", estado.contrasena)
        assertNull(estado.usuarioAutenticado)
    }

    // ---------- cambios de campos ----------

    @Test
    fun `onCorreoChange quita espacios y saltos de linea`() {
        vm.onCorreoChange(" a b\tc\n@kaiju.cl ")
        assertEquals("abc@kaiju.cl", vm.estado.value.correo)
    }

    @Test
    fun `onCorreoChange corta a 60 caracteres`() {
        vm.onCorreoChange("a".repeat(100))
        assertEquals(60, vm.estado.value.correo.length)
    }

    @Test
    fun `onCorreoChange limpia errores`() {
        vm.iniciarSesion {}
        vm.onCorreoChange("x")

        assertNull(vm.estado.value.errorCorreo)
        assertNull(vm.estado.value.errorCredenciales)
    }

    @Test
    fun `onContrasenaChange conserva espacios pero quita saltos de linea`() {
        vm.onContrasenaChange("ab c\r\nd")
        assertEquals("ab cd", vm.estado.value.contrasena)
    }

    @Test
    fun `onContrasenaChange corta a 40 caracteres`() {
        vm.onContrasenaChange("x".repeat(80))
        assertEquals(40, vm.estado.value.contrasena.length)
    }

    @Test
    fun `onContrasenaChange limpia errores`() {
        vm.iniciarSesion {}
        vm.onContrasenaChange("123")

        assertNull(vm.estado.value.errorContrasena)
        assertNull(vm.estado.value.errorCredenciales)
    }

    // ---------- validación ----------

    @Test
    fun `iniciarSesion con campos vacios muestra errores y no llama al repositorio`() {
        var exito = false

        vm.iniciarSesion { exito = true }

        assertEquals("Ingrese su correo", vm.estado.value.errorCorreo)
        assertEquals("Ingrese su contraseña", vm.estado.value.errorContrasena)
        assertFalse(exito)
        coVerify(exactly = 0) { repo.autenticar(any(), any()) }
    }

    @Test
    fun `iniciarSesion con correo invalido muestra error de formato`() {
        llenar("correo-malo", "1234")

        vm.iniciarSesion {}

        assertEquals("Ingrese un correo válido", vm.estado.value.errorCorreo)
        assertNull(vm.estado.value.errorContrasena)
        coVerify(exactly = 0) { repo.autenticar(any(), any()) }
    }

    // ---------- login contra el backend ----------

    @Test
    fun `iniciarSesion exitoso guarda usuario y llama onExito`() {
        coEvery { repo.autenticar(any(), any()) } returns mockk {
            every { usuario } returns usuarioPrueba
            every { token } returns "token123"
        }
        llenar("camila@kaiju.cl", "1234")
        var exito = false

        vm.iniciarSesion { exito = true }

        assertTrue(exito)
        assertEquals(usuarioPrueba, vm.estado.value.usuarioAutenticado)
        assertFalse(vm.estado.value.cargando)
        assertNull(vm.estado.value.errorCredenciales)
    }

    @Test
    fun `iniciarSesion con 401 muestra credenciales incorrectas`() {
        coEvery { repo.autenticar(any(), any()) } throws httpError(401)
        llenar("camila@kaiju.cl", "mala")

        vm.iniciarSesion {}

        assertEquals("Correo o contraseña incorrectos", vm.estado.value.errorCredenciales)
        assertFalse(vm.estado.value.cargando)
    }

    @Test
    fun `iniciarSesion con 500 muestra error del servidor`() {
        coEvery { repo.autenticar(any(), any()) } throws httpError(500)
        llenar("camila@kaiju.cl", "1234")

        vm.iniciarSesion {}

        assertEquals(
            "Error del servidor (500). Inténtalo nuevamente",
            vm.estado.value.errorCredenciales
        )
    }

    @Test
    fun `iniciarSesion sin conexion muestra error de red`() {
        coEvery { repo.autenticar(any(), any()) } throws IOException()
        llenar("camila@kaiju.cl", "1234")

        vm.iniciarSesion {}

        assertEquals("No se pudo conectar con el servidor", vm.estado.value.errorCredenciales)
        assertFalse(vm.estado.value.cargando)
    }

    @Test
    fun `iniciarSesion con excepcion desconocida muestra error inesperado`() {
        coEvery { repo.autenticar(any(), any()) } throws IllegalStateException()
        llenar("camila@kaiju.cl", "1234")

        vm.iniciarSesion {}

        assertEquals("Ocurrió un error inesperado", vm.estado.value.errorCredenciales)
    }

    @Test
    fun `iniciarSesion no se ejecuta dos veces mientras esta cargando`() {
        coEvery { repo.autenticar(any(), any()) } coAnswers {
            delay(1000)
            mockk {
                every { usuario } returns usuarioPrueba
                every { token } returns "t"
            }
        }
        llenar("camila@kaiju.cl", "1234")

        vm.iniciarSesion {}
        assertTrue(vm.estado.value.cargando)
        vm.iniciarSesion {}

        coVerify(exactly = 1) { repo.autenticar(any(), any()) }
        dispatcher.scheduler.advanceUntilIdle()
        assertFalse(vm.estado.value.cargando)
    }
}