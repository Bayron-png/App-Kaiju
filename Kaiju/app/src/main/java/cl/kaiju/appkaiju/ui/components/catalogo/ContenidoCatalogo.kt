package cl.kaiju.appkaiju.ui.components.catalogo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cl.kaiju.appkaiju.viewmodel.catalogo.CatalogoViewModel

// Buscador + filtro por categoría + lista de productos (RF-02 y RF-03).
// Lo comparten la pantalla de Catálogo (invitado) y la de Inventario.
@Composable
fun ContenidoCatalogo(
    viewModel: CatalogoViewModel,
    onIrADetalle: (String) -> Unit,
    padding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val busqueda by viewModel.busqueda.collectAsState()
    val categorias by viewModel.categorias.collectAsState()
    val categoriaSeleccionada by viewModel.categoriaSeleccionada.collectAsState()
    val productos by viewModel.productosFiltrados.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(padding)
            .padding(16.dp)
    ) {
        OutlinedTextField(
            value = busqueda,
            onValueChange = viewModel::onBusquedaChange,
            label = { Text("Buscar por nombre o código (SKU)") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (busqueda.isNotEmpty()) {
                    IconButton(onClick = { viewModel.onBusquedaChange("") }) {
                        Icon(Icons.Default.Close, contentDescription = "Limpiar búsqueda")
                    }
                }
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    selected = categoriaSeleccionada == null,
                    onClick = { viewModel.onCategoriaChange(null) },
                    label = { Text("Todas") }
                )
            }
            items(categorias) { categoria ->
                FilterChip(
                    selected = categoriaSeleccionada == categoria,
                    onClick = { viewModel.onCategoriaChange(categoria) },
                    label = { Text(categoria) }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (productos.isEmpty()) {
            Text("No se encontraron productos")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(productos, key = { it.sku }) { producto ->
                    TarjetaProducto(
                        producto = producto,
                        onClick = { onIrADetalle(producto.sku) }
                    )
                }
            }
        }
    }
}
