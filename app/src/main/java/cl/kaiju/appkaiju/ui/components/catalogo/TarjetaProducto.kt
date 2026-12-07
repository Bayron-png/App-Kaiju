package cl.kaiju.appkaiju.ui.components.catalogo

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.kaiju.appkaiju.model.producto.EstadoStock
import cl.kaiju.appkaiju.model.producto.Producto
import cl.kaiju.appkaiju.ui.theme.StockAgotado
import cl.kaiju.appkaiju.ui.theme.StockConPocasUnidades
import cl.kaiju.appkaiju.ui.theme.StockDisponible
import cl.kaiju.appkaiju.util.formatearPrecio

// RF-02: nombre, categoría, precio y cantidad disponible, con el stock bajo marcado.
@Composable
fun TarjetaProducto(
    producto: Producto,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorEstado = when (producto.estadoStock) {
        EstadoStock.DISPONIBLE -> StockDisponible
        EstadoStock.STOCK_BAJO -> StockConPocasUnidades
        EstadoStock.AGOTADO -> StockAgotado
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = producto.nombre,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "SKU: ${producto.sku} | Categoría: ${producto.categoria}",
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                text = "Precio: $${formatearPrecio(producto.precio)}",
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = "${producto.estadoStock.etiqueta}: ${producto.cantidadDisponible} disponibles",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = colorEstado
            )
        }
    }
}
