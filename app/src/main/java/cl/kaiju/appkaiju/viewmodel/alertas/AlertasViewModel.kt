package cl.kaiju.appkaiju.viewmodel.alertas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.kaiju.appkaiju.model.producto.Producto
import cl.kaiju.appkaiju.repository.catalogo.InventarioRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

// RF-09 y RN-06: productos con cantidad disponible <= stock mínimo, los más críticos primero.
class AlertasViewModel(
    repository: InventarioRepository
) : ViewModel() {

    val alertas: StateFlow<List<Producto>> = repository.productos
        .map { lista -> lista.filter { it.enAlerta }.sortedBy { it.cantidadDisponible } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}
