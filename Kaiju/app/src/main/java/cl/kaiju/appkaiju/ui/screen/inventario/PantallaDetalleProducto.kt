package cl.kaiju.appkaiju.ui.screen.inventario

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cl.kaiju.appkaiju.model.movimiento.TipoMovimiento
import cl.kaiju.appkaiju.model.usuario.RolUsuario
import cl.kaiju.appkaiju.util.formatearPrecio
import cl.kaiju.appkaiju.viewmodel.detalle.DetalleProductoViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaDetalleProducto(
    rol: RolUsuario,
    viewModel: DetalleProductoViewModel,
    onVolver: () -> Unit,
    onEditar: (String) -> Unit,
    onIrAMovimiento: (String) -> Unit
) {
    val producto by viewModel.producto.collectAsState()
    val movimientos by viewModel.movimientos.collectAsState()
    val esInvitado = rol == RolUsuario.INVITADO

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(producto?.nombre ?: "Detalle del producto") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val p = producto
            if (p == null) {
                Text(
                    text = "Cargando producto o producto no encontrado.",
                    style = MaterialTheme.typography.bodyLarge
                )
            } else {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(text = p.nombre, style = MaterialTheme.typography.headlineSmall)
                        HorizontalDivider()
                        Text("SKU: ${p.sku}")
                        Text("Categoría: ${p.categoria}")
                        Text("Precio: $${formatearPrecio(p.precio)}")
                        Text("Cantidad disponible: ${p.cantidadDisponible} unidades")
                        if (!esInvitado) {
                            Text("Stock mínimo: ${p.stockMinimo} unidades")
                            Text(
                                text = "Estado: ${p.estadoStock.etiqueta}",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                }

                if (!esInvitado) {
                    Text(
                        text = "Historial de movimientos",
                        style = MaterialTheme.typography.titleMedium
                    )

                    if (movimientos.isEmpty()) {
                        Text("Este producto todavía no tiene movimientos registrados.")
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(movimientos, key = { it.id }) { m ->
                                val signo = when {
                                    m.tipo == TipoMovimiento.ENTRADA.etiqueta -> "+"
                                    m.tipo == TipoMovimiento.SALIDA.etiqueta -> "-"
                                    m.cantidad > 0 -> "+"   // ajuste positivo (el negativo ya trae su signo)
                                    else -> ""
                                }
                                Card(modifier = Modifier.fillMaxWidth()) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = "${m.tipo}: $signo${m.cantidad} unidades",
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                        Text("Motivo: ${m.motivo}")
                                        Text("Registrado por: ${m.usuario}")
                                        Text(
                                            text = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                                                .format(Date(m.fecha)),
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (rol.tiposMovimientoPermitidos.isNotEmpty()) {
                        Button(
                            onClick = { onIrAMovimiento(p.sku) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Registrar movimiento")
                        }
                    }
                    if (rol.puedeGestionarProductos) {
                        OutlinedButton(
                            onClick = { onEditar(p.sku) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Editar producto")
                        }
                    }
                }
            }
        }
    }
}
