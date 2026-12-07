package cl.kaiju.appkaiju.viewmodel.catalogo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.kaiju.appkaiju.model.producto.Producto
import cl.kaiju.appkaiju.repository.catalogo.InventarioRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

// RF-02 y RF-03: lista de productos, búsqueda por nombre o código y filtro por categoría.
// Lo usan las pantallas de Catálogo (invitado) e Inventario.
class CatalogoViewModel(
    repository: InventarioRepository
) : ViewModel() {

    private val productos: StateFlow<List<Producto>> = repository.productos
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _busqueda = MutableStateFlow("")
    val busqueda: StateFlow<String> = _busqueda.asStateFlow()

    // null = todas las categorías
    private val _categoriaSeleccionada = MutableStateFlow<String?>(null)
    val categoriaSeleccionada: StateFlow<String?> = _categoriaSeleccionada.asStateFlow()

    val categorias: StateFlow<List<String>> = productos
        .map { lista -> lista.map { it.categoria }.distinct().sorted() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val productosFiltrados: StateFlow<List<Producto>> =
        combine(productos, _busqueda, _categoriaSeleccionada) { lista, texto, categoria ->
            val consulta = texto.trim()
            lista.filter { p ->
                (categoria == null || p.categoria == categoria) &&
                        (consulta.isEmpty() ||
                                p.nombre.contains(consulta, ignoreCase = true) ||
                                p.sku.contains(consulta, ignoreCase = true))
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun onBusquedaChange(texto: String) {
        _busqueda.value = texto.take(40) // largo máximo
    }

    fun onCategoriaChange(categoria: String?) {
        _categoriaSeleccionada.value = categoria
    }
}
