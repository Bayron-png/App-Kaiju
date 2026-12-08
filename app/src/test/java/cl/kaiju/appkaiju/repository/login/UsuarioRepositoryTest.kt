package cl.kaiju.appkaiju.repository.login

import cl.kaiju.appkaiju.data.remote.KaijuApi
import cl.kaiju.appkaiju.data.remote.dto.ActualizarUsuarioRequest
import cl.kaiju.appkaiju.data.remote.dto.CrearUsuarioRequest
import cl.kaiju.appkaiju.data.remote.dto.LoginRequest
import cl.kaiju.appkaiju.data.remote.dto.RolDto
import cl.kaiju.appkaiju.data.remote.dto.UsuarioDto
import cl.kaiju.appkaiju.model.usuario.RolUsuario
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class UsuarioRepositoryTest {

    private val api = mockk<KaijuApi>(relaxed = true)
    private val repo = UsuarioRepository(api)

    private val dto = UsuarioDto(
        id = 7,
        nombre = "Camila Rojas",
        correo = "camila@kaiju.cl",
        rolId = 1,
        rol = "Administrador"
    )

    // ---------- autenticar ----------

    @Test
    fun `autenticar devuelve la sesion y recorta el correo`() = runTest {
        coEvery { api.login(any()) } returns mockk {
            every { usuario } returns dto
            every { token } returns "token-abc"
        }

        val sesion = repo.autenticar("  camila@kaiju.cl ", "1234")

        assertEquals("token-abc", sesion.token)
        assertEquals(7, sesion.usuario.id)
        assertEquals("Camila Rojas", sesion.usuario.nombre)
        assertEquals("camila@kaiju.cl", sesion.usuario.correo)
        assertEquals(RolUsuario.desdeBackend("Administrador"), sesion.usuario.rol)
        coVerify(exactly = 1) { api.login(LoginRequest("camila@kaiju.cl", "1234")) }
    }

    @Test
    fun `autenticar con rol desconocido lanza IllegalStateException`() = runTest {
        val dtoRaro = UsuarioDto(
            id = 8,
            nombre = "Alguien",
            correo = "alguien@kaiju.cl",
            rolId = 99,
            rol = "RolQueNoExiste"
        )
        coEvery { api.login(any()) } returns mockk {
            every { usuario } returns dtoRaro
            every { token } returns "t"
        }

        assertFailsWith<IllegalStateException> {
            repo.autenticar("alguien@kaiju.cl", "1234")
        }
    }

    // ---------- CRUD ----------

    @Test
    fun `listarUsuarios devuelve los usuarios del api`() = runTest {
        coEvery { api.listarUsuarios() } returns listOf(dto)

        assertEquals(listOf(dto), repo.listarUsuarios())
    }

    @Test
    fun `listarRoles devuelve los roles del api`() = runTest {
        val rol = RolDto(id = 1, nombre = "Administrador")
        coEvery { api.listarRoles() } returns listOf(rol)

        assertEquals(listOf(rol), repo.listarRoles())
    }

    @Test
    fun `crearUsuario recorta nombre y correo y devuelve el usuario`() = runTest {
        coEvery { api.crearUsuario(any()) } returns mockk {
            every { usuario } returns dto
        }

        val creado = repo.crearUsuario("  Ana Soto ", " ana@kaiju.cl ", "12345678", 1)

        assertEquals(dto, creado)
        coVerify(exactly = 1) {
            api.crearUsuario(CrearUsuarioRequest("Ana Soto", "ana@kaiju.cl", "12345678", 1))
        }
    }

    @Test
    fun `actualizarUsuario envia solo los campos indicados`() = runTest {
        coEvery { api.actualizarUsuario(any(), any()) } returns mockk {
            every { usuario } returns dto
        }

        val actualizado = repo.actualizarUsuario(id = 7, nombre = "Camila R.")

        assertEquals(dto, actualizado)
        coVerify(exactly = 1) {
            api.actualizarUsuario(7, ActualizarUsuarioRequest("Camila R.", null, null, null))
        }
    }

    @Test
    fun `eliminarUsuario llama al api con el id`() = runTest {
        repo.eliminarUsuario(7)

        coVerify(exactly = 1) { api.eliminarUsuario(7) }
    }
}