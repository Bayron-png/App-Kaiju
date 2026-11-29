package cl.kaiju.appkaiju.ui.screen.catalogo

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.kaiju.appkaiju.R
import cl.kaiju.appkaiju.ui.components.catalogo.ContenidoCatalogo
import cl.kaiju.appkaiju.ui.theme.Blanco
import cl.kaiju.appkaiju.ui.theme.Header
import cl.kaiju.appkaiju.ui.theme.Primario
import cl.kaiju.appkaiju.ui.theme.TextoHeader
import cl.kaiju.appkaiju.util.escanearCodigoBarras
import cl.kaiju.appkaiju.viewmodel.catalogo.CatalogoViewModel

// Catálogo para el modo invitado
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaCatalogo(
    viewModel: CatalogoViewModel,
    onVolver: () -> Unit,
    onIrADetalle: (String) -> Unit
) {
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.icono_kaiju),
                            contentDescription = "Logo de Kaiju Store",
                            modifier = Modifier
                                .size(40.dp)
                                .padding(end = 10.dp)
                        )
                        Text(
                            text = "Kaiju - Nuestro catálogo",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.3.sp
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Header,
                    titleContentColor = TextoHeader
                )
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = false,
                    onClick = onVolver,
                    icon = { Icon(Icons.Default.ArrowBackIosNew, contentDescription = "Salir") },
                    label = { Text("Salir") }
                )

                // 📷 Botón circular azul al centro para escanear en modo Invitado
                IconButton(
                    onClick = {
                        escanearCodigoBarras(context) { codigoEscaneado ->
                            onIrADetalle(codigoEscaneado)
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

                NavigationBarItem(
                    selected = true,
                    onClick = {},
                    icon = { Icon(Icons.Default.Home, contentDescription = "Catálogo") },
                    label = { Text("Catálogo") }
                )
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
