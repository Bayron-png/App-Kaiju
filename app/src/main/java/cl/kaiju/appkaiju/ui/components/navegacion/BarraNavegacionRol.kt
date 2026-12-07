package cl.kaiju.appkaiju.ui.components.navegacion

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import cl.kaiju.appkaiju.model.usuario.RolUsuario
import cl.kaiju.appkaiju.navigation.Destinos
import cl.kaiju.appkaiju.ui.theme.Blanco
import cl.kaiju.appkaiju.ui.theme.Primario
import cl.kaiju.appkaiju.util.escanearCodigoBarras

@Composable
fun BarraNavegacionRol(
    rol: RolUsuario,
    rutaActual: String,
    onNavegar: (String) -> Unit,
    onCerrarSesion: () -> Unit,
    onIrADetalleConCodigo: (String) -> Unit = {} // <-- Recibe el código escaneado
) {
    val context = LocalContext.current

    NavigationBar {
        // Ítems normales del rol (Inventario, Alertas, etc.)
        Destinos.paraRol(rol).forEach { destino ->
            NavigationBarItem(
                selected = destino.ruta == rutaActual,
                onClick = { onNavegar(destino.ruta) },
                icon = {
                    Icon(
                        destino.icono,
                        contentDescription = destino.etiqueta
                    )
                },
                label = { Text(destino.etiqueta) }
            )
        }

        // BOTÓN CIRCULAR AZUL DISTINTIVO EN EL CENTRO
        IconButton(
            onClick = {
                escanearCodigoBarras(context) { codigoEscaneado ->
                    onIrADetalleConCodigo(codigoEscaneado)
                }
            },
            modifier = Modifier
                .padding(vertical = 4.dp)
                .size(48.dp)
                .background(color = Primario, shape = CircleShape)
        ) {
            Icon(
                imageVector = Icons.Default.QrCodeScanner,
                contentDescription = "Escanear Código de Barras",
                tint = Blanco,
                modifier = Modifier.size(28.dp)
            )
        }

        // Ítem Salir
        NavigationBarItem(
            selected = false,
            onClick = onCerrarSesion,
            icon = {
                Icon(
                    Icons.AutoMirrored.Filled.ExitToApp,
                    contentDescription = "Salir"
                )
            },
            label = { Text("Salir") }
        )
    }
}