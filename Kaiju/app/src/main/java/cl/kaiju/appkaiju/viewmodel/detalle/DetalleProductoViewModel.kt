package cl.kaiju.appkaiju.viewmodel.detalle

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.kaiju.appkaiju.model.movimiento.Movimiento
import cl.kaiju.appkaiju.model.producto.Producto
import cl.kaiju.appkaiju.repository.catalogo.InventarioRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

// RF-04: detalle de un producto con su historial (del más reciente al más antiguo).
class DetalleProductoViewModel(
    sku: String,
    repository: InventarioRepository
) : ViewModel() {

    val producto: StateFlow<Producto?> = repository.observarProducto(sku)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val movimientos: StateFlow<List<Movimiento>> = repository.obtenerMovimientosPorProducto(sku)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}
