package cl.kaiju.appkaiju.ui.screen.inventario

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import cl.kaiju.appkaiju.model.usuario.RolUsuario
import cl.kaiju.appkaiju.navigation.Rutas
import cl.kaiju.appkaiju.ui.components.catalogo.ContenidoCatalogo
import cl.kaiju.appkaiju.ui.components.navegacion.PlantillaPantallaRol
import cl.kaiju.appkaiju.viewmodel.catalogo.CatalogoViewModel

@Composable
fun PantallaInventario(
    rol: RolUsuario,
    viewModel: CatalogoViewModel,
    onNavegar: (String) -> Unit,
    onCerrarSesion: () -> Unit,
    onIrAFormulario: () -> Unit,
    onIrADetalle: (String) -> Unit,
    onIrAMovimiento: () -> Unit
) {
    PlantillaPantallaRol(
        titulo = "Kaiju - Inventario",
        rol = rol,
        rutaActual = Rutas.Inventario.ruta,
        onNavegar = onNavegar,
        onCerrarSesion = onCerrarSesion,
        floatingActionButton = {
            if (rol.puedeGestionarProductos) {
                FloatingActionButton(onClick = onIrAFormulario) {
                    Icon(Icons.Default.Add, contentDescription = "Agregar producto")
                }
            } else if (rol.tiposMovimientoPermitidos.isNotEmpty()) {
                FloatingActionButton(onClick = onIrAMovimiento) {
                    Icon(Icons.Default.SwapVert, contentDescription = "Registrar movimiento")
                }
            }
        }
    ) { padding ->
        ContenidoCatalogo(
            viewModel = viewModel,
            onIrADetalle = onIrADetalle,
            padding = padding
        )
    }
}
