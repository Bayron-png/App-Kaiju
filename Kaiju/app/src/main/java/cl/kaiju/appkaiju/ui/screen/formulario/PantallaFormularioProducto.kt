package cl.kaiju.appkaiju.ui.screen.formulario

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import cl.kaiju.appkaiju.viewmodel.formulario.FormularioProductoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaFormularioProducto(
    viewModel: FormularioProductoViewModel,
    onVolver: () -> Unit,
    onGuardarExitoso: () -> Unit
) {
    val estado by viewModel.estado.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (estado.esEdicion) "Editar producto" else "Nuevo producto") },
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Campo(
                valor = estado.sku,
                onChange = viewModel::onSkuChange,
                etiqueta = "SKU (código)",
                error = estado.errorSku,
                soloLectura = estado.esEdicion
            )
            Campo(
                valor = estado.nombre,
                onChange = viewModel::onNombreChange,
                etiqueta = "Nombre del producto",
                error = estado.errorNombre
            )
            Campo(
                valor = estado.categoria,
                onChange = viewModel::onCategoriaChange,
                etiqueta = "Categoría",
                error = estado.errorCategoria
            )
            Campo(
                valor = estado.precio,
                onChange = viewModel::onPrecioChange,
                etiqueta = "Precio",
                error = estado.errorPrecio,
                teclado = KeyboardType.Decimal
            )
            // La cantidad solo se define al crear; después cambia con movimientos (trazabilidad)
            if (!estado.esEdicion) {
                Campo(
                    valor = estado.stock,
                    onChange = viewModel::onStockChange,
                    etiqueta = "Cantidad inicial",
                    error = estado.errorStock,
                    teclado = KeyboardType.Number
                )
            }
            Campo(
                valor = estado.stockMinimo,
                onChange = viewModel::onStockMinimoChange,
                etiqueta = "Stock mínimo",
                error = estado.errorStockMinimo,
                ayuda = "Generará una alerta cuando la cantidad llegue a este nivel o menos.",
                teclado = KeyboardType.Number,
                ime = ImeAction.Done
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = { viewModel.guardar(onGuardarExitoso) },
                modifier = Modifier.fillMaxWidth(),
                enabled = !estado.guardando
            ) {
                if (estado.guardando) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Guardando...")
                } else {
                    Text(if (estado.esEdicion) "Guardar cambios" else "Guardar producto")
                }
            }
        }
    }
}

@Composable
private fun Campo(
    valor: String,
    onChange: (String) -> Unit,
    etiqueta: String,
    error: String?,
    teclado: KeyboardType = KeyboardType.Text,
    ime: ImeAction = ImeAction.Next,
    soloLectura: Boolean = false,
    ayuda: String? = null
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onChange,
        label = { Text(etiqueta) },
        isError = error != null,
        readOnly = soloLectura,
        enabled = !soloLectura,
        supportingText = {
            val texto = error ?: ayuda
            if (texto != null) Text(texto)
        },
        trailingIcon = {
            if (error != null) {
                Icon(Icons.Default.Warning, contentDescription = "Error", tint = MaterialTheme.colorScheme.error)
            }
        },
        keyboardOptions = KeyboardOptions(keyboardType = teclado, imeAction = ime),
        modifier = Modifier.fillMaxWidth(),
        singleLine = true
    )
}
