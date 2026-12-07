package cl.kaiju.appkaiju.ui.screen.inventario

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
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
    val context = LocalContext.current

    // 🔔 Solicitar permiso de notificaciones automáticamente al entrar a la pantalla principal
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val launcherNotificaciones = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission(),
            onResult = { /* Opcional: manejar si el usuario aceptó o rechazó */ }
        )

        LaunchedEffect(Unit) {
            val yaTienePermiso = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

            if (!yaTienePermiso) {
                launcherNotificaciones.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    PlantillaPantallaRol(
        titulo = "Kaiju - Inventario",
        rol = rol,
        rutaActual = Rutas.Inventario.ruta,
        onNavegar = onNavegar,
        onCerrarSesion = onCerrarSesion,
        onIrADetalleConCodigo = onIrADetalle,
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