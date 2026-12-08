package cl.kaiju.appkaiju.repository.pokedex

import cl.kaiju.appkaiju.data.model.PokemonDto
import cl.kaiju.appkaiju.data.remote.PokeApi
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test
import java.io.IOException
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class PokemonRepositoryTest {

    private val api = mockk<PokeApi>()
    private val repo = PokemonRepository(api)

    private fun pokemon(nombrePokemon: String, numero: Int) = mockk<PokemonDto> {
        every { name } returns nombrePokemon
        every { id } returns numero
    }

    @Test
    fun `primera busqueda consulta la red y devuelve el pokemon`() = runTest {
        val pikachu = pokemon("pikachu", 25)
        coEvery { api.obtenerPokemon("pikachu") } returns pikachu

        val resultado = repo.buscarPokemon("pikachu")

        assertEquals(pikachu, resultado)
        coVerify(exactly = 1) { api.obtenerPokemon("pikachu") }
    }

    @Test
    fun `la busqueda se normaliza a minusculas y sin espacios`() = runTest {
        val pikachu = pokemon("pikachu", 25)
        coEvery { api.obtenerPokemon("pikachu") } returns pikachu

        repo.buscarPokemon("  PIKACHU ")

        coVerify(exactly = 1) { api.obtenerPokemon("pikachu") }
    }

    @Test
    fun `segunda busqueda por nombre usa la cache`() = runTest {
        coEvery { api.obtenerPokemon("pikachu") } returns pokemon("pikachu", 25)

        repo.buscarPokemon("pikachu")
        repo.buscarPokemon("Pikachu")

        coVerify(exactly = 1) { api.obtenerPokemon(any()) }
    }

    @Test
    fun `buscar por id despues de buscar por nombre usa la cache`() = runTest {
        coEvery { api.obtenerPokemon("pikachu") } returns pokemon("pikachu", 25)

        repo.buscarPokemon("pikachu")
        val porId = repo.buscarPokemon("25")

        assertEquals(25, porId.id)
        coVerify(exactly = 1) { api.obtenerPokemon(any()) }
    }

    @Test
    fun `una busqueda distinta consulta la red otra vez`() = runTest {
        coEvery { api.obtenerPokemon("pikachu") } returns pokemon("pikachu", 25)
        coEvery { api.obtenerPokemon("ditto") } returns pokemon("ditto", 132)

        repo.buscarPokemon("pikachu")
        repo.buscarPokemon("ditto")

        coVerify(exactly = 2) { api.obtenerPokemon(any()) }
    }

    @Test
    fun `si la red falla propaga el error`() = runTest {
        coEvery { api.obtenerPokemon("mew") } throws IOException("sin red")

        assertFailsWith<IOException> { repo.buscarPokemon("mew") }
    }
}