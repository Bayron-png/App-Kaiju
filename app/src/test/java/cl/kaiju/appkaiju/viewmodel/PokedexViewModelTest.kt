package cl.kaiju.appkaiju.viewmodel

import cl.kaiju.appkaiju.data.model.PokemonDto
import cl.kaiju.appkaiju.data.model.SpritesDto
import cl.kaiju.appkaiju.repository.pokedex.PokemonRepository
import cl.kaiju.appkaiju.util.MainDispatcherRule
import cl.kaiju.appkaiju.viewmodel.pokedex.PokedexUiState
import cl.kaiju.appkaiju.viewmodel.pokedex.PokedexViewModel
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class PokedexViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val repository = mockk<PokemonRepository>(relaxed = true)

    @Test
    fun `buscarPokemon con consulta vacia muestra error`() = runTest {
        val vm = PokedexViewModel(repository)
        vm.actualizarTextoBusqueda("")
        vm.buscarPokemon()

        val state = vm.uiState.value
        assert(state is PokedexUiState.Error)
        assertEquals("Por favor ingresa un nombre o número de Pokémon.", (state as PokedexUiState.Error).mensaje)
    }

    @Test
    fun `buscarPokemon exitoso actualiza estado a Exito`() = runTest {
        val pokemonMock = PokemonDto(
            id = 25,
            name = "pikachu",
            height = 4,
            weight = 60,
            sprites = SpritesDto(frontDefault = null),
            types = emptyList()
        )
        coEvery { repository.buscarPokemon("pikachu") } returns pokemonMock

        val vm = PokedexViewModel(repository)
        vm.actualizarTextoBusqueda("pikachu")
        vm.buscarPokemon()

        val state = vm.uiState.value
        assert(state is PokedexUiState.Exito)
        assertEquals("pikachu", (state as PokedexUiState.Exito).pokemon.name)
    }
}
