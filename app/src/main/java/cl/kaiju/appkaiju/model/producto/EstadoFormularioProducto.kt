package cl.kaiju.appkaiju.model.producto

data class EstadoFormularioProducto(
    val esEdicion: Boolean = false,
    val sku: String = "SKU-",
    val nombre: String = "",
    val categoria: String = "",
    val precio: String = "",
    val stock: String = "",          // cantidad inicial (solo al crear)
    val stockMinimo: String = "1",
    val errorSku: String? = null,
    val errorNombre: String? = null,
    val errorCategoria: String? = null,
    val errorPrecio: String? = null,
    val errorStock: String? = null,
    val errorStockMinimo: String? = null,
    val guardando: Boolean = false
)
