package cl.kaiju.appkaiju.ui.screen.movimientos

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import cl.kaiju.appkaiju.model.movimiento.TipoMovimiento
import cl.kaiju.appkaiju.util.NotificacionStock
import cl.kaiju.appkaiju.viewmodel.movimiento.MovimientoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaMovimiento(
    viewModel: MovimientoViewModel,
    onVolver: () -> Unit,
    onMovimientoRegistrado: () -> Unit
) {
    val estado by viewModel.estado.collectAsState()
    val context = LocalContext.current

    val permisoNotificaciones = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        // Si se deniega, el movimiento igualmente queda registrado.
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Registrar movimiento") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = estado.sku,
                onValueChange = viewModel::onSkuChange,
                label = { Text("SKU del producto") },
                isError = estado.errorSku != null,
                supportingText = { estado.errorSku?.let { Text(it) } },
                trailingIcon = {
                    if (estado.errorSku != null) {
                        Icon(Icons.Default.Warning, contentDescription = "Error", tint = MaterialTheme.colorScheme.error)
                    }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                estado.tiposPermitidos.forEach { tipo ->
                    FilterChip(
                        selected = estado.tipo == tipo,
                        onClick = { viewModel.onTipoChange(tipo) },
                        label = {
                            Text(
                                when (tipo) {
                                    TipoMovimiento.ENTRADA -> "Entrada (+)"
                                    TipoMovimiento.SALIDA -> "Salida (-)"
                                    TipoMovimiento.AJUSTE -> "Ajuste (±)"
                                }
                            )
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            OutlinedTextField(
                value = estado.cantidad,
                onValueChange = viewModel::onCantidadChange,
                label = {
                    Text(if (estado.tipo == TipoMovimiento.AJUSTE) "Cantidad (use - para restar)" else "Cantidad")
                },
                isError = estado.errorCantidad != null,
                supportingText = { estado.errorCantidad?.let { Text(it) } },
                trailingIcon = {
                    if (estado.errorCantidad != null) {
                        Icon(Icons.Default.Warning, contentDescription = "Error", tint = MaterialTheme.colorScheme.error)
                    }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = if (estado.tipo == TipoMovimiento.AJUSTE) KeyboardType.Text else KeyboardType.Number,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = estado.motivo,
                onValueChange = viewModel::onMotivoChange,
                label = {
                    Text(if (estado.tipo == TipoMovimiento.AJUSTE) "Motivo (obligatorio)" else "Motivo (opcional)")
                },
                isError = estado.errorMotivo != null,
                supportingText = { estado.errorMotivo?.let { Text(it) } },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Button(
                onClick = {
                    viewModel.registrar { productoAlerta ->
                        if (productoAlerta != null) {
                            val permisoConcedido =
                                Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                                        ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.POST_NOTIFICATIONS
                                        ) == PackageManager.PERMISSION_GRANTED

                            if (permisoConcedido) {
                                NotificacionStock.mostrar(context, productoAlerta)
                            } else {
                                permisoNotificaciones.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        }
                        onMovimientoRegistrado()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !estado.guardando && estado.tiposPermitidos.isNotEmpty()
            ) {
                if (estado.guardando) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Registrando...")
                } else {
                    Text("Registrar movimiento")
                }
            }
        }
    }
}
