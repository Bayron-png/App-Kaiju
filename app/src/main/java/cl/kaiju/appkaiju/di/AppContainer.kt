package cl.kaiju.appkaiju.di

import android.content.Context
import cl.kaiju.appkaiju.data.dao.AppDatabase
import cl.kaiju.appkaiju.repository.catalogo.InventarioRepository
import cl.kaiju.appkaiju.repository.login.UsuarioRepository
import cl.kaiju.appkaiju.repository.pokedex.PokemonRepository

// Crea una sola vez los repositorios y los entrega a los ViewModels (inyección manual).
class AppContainer(context: Context) {
    private val database = AppDatabase.obtenerInstancia(context.applicationContext)

    val inventarioRepository = InventarioRepository(
        database = database,
        productoDao = database.productoDao(),
        movimientoDao = database.movimientoDao()
    )
    val usuarioRepository = UsuarioRepository()
    val pokemonRepository = PokemonRepository()
}
