package cl.kaiju.appkaiju.model.movimiento

data class EstadoFormularioMovimiento(
    val sku: String = "",
    val tipo: TipoMovimiento = TipoMovimiento.ENTRADA,
    val tiposPermitidos: List<TipoMovimiento> = TipoMovimiento.entries,
    val cantidad: String = "",
    val motivo: String = "",
    val errorSku: String? = null,
    val errorCantidad: String? = null,
    val errorMotivo: String? = null,
    val guardando: Boolean = false
)
