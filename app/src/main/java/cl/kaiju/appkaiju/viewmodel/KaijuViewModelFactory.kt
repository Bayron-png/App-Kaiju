package cl.kaiju.appkaiju.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory

// Atajo para crear ViewModels con parámetros (repositorio, sku, etc.)
inline fun <reified VM : ViewModel> kaijuFactory(
    crossinline crear: () -> VM
): ViewModelProvider.Factory = viewModelFactory {
    initializer { crear() }
}
