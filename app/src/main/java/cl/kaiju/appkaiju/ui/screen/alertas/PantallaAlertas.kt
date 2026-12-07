package cl.kaiju.appkaiju.ui.screen.alertas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cl.kaiju.appkaiju.model.usuario.RolUsuario
import cl.kaiju.appkaiju.navigation.Rutas
import cl.kaiju.appkaiju.ui.components.catalogo.TarjetaProducto
import cl.kaiju.appkaiju.ui.components.navegacion.PlantillaPantallaRol
import cl.kaiju.appkaiju.viewmodel.alertas.AlertasViewModel

@Composable
fun PantallaAlertas(
    rol: RolUsuario,
    viewModel: AlertasViewModel,
    onNavegar: (String) -> Unit,
    onCerrarSesion: () -> Unit,
    onSeleccionarAlerta: (String) -> Unit
) {
    val alertas by viewModel.alertas.collectAsState()

    PlantillaPantallaRol(
        titulo = "Alertas de stock",
        rol = rol,
        rutaActual = Rutas.Alertas.ruta,
        onNavegar = onNavegar,
        onCerrarSesion = onCerrarSesion,
        onIrADetalleConCodigo = onSeleccionarAlerta,
    ) { padding ->
        if (alertas.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("No hay alertas de stock por el momento.")
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(alertas, key = { it.sku }) { producto ->
                    TarjetaProducto(
                        producto = producto,
                        onClick = { onSeleccionarAlerta(producto.sku) }
                    )
                }
            }
        }
    }
}
