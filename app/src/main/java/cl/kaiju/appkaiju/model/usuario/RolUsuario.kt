package cl.kaiju.appkaiju.model.usuario

import cl.kaiju.appkaiju.model.movimiento.TipoMovimiento

enum class RolUsuario(val etiqueta: String) {
    ADMINISTRADOR("Administrador"),
    VENDEDOR("Personal de ventas"),
    ENCARGADO_INVENTARIO("Encargado de inventario"),
    INVITADO("Invitado");

    // RF-05: solo el administrador crea y edita productos
    val puedeGestionarProductos: Boolean
        get() = this == ADMINISTRADOR

    val puedeGestionarUsuarios: Boolean
        get() = this == ADMINISTRADOR

    // RF-06, RF-07, RF-08: qué movimientos puede registrar cada perfil
    val tiposMovimientoPermitidos: List<TipoMovimiento>
        get() = when (this) {
            ADMINISTRADOR -> listOf(TipoMovimiento.ENTRADA, TipoMovimiento.AJUSTE)
            ENCARGADO_INVENTARIO -> TipoMovimiento.entries
            VENDEDOR -> listOf(TipoMovimiento.SALIDA)
            INVITADO -> emptyList()
        }

    companion object {
        // Convierte el nombre del rol que entrega el backend al enum de la app
        fun desdeBackend(nombre: String): RolUsuario? = when (nombre) {
            "Administrador" -> ADMINISTRADOR
            "Encargado de inventario" -> ENCARGADO_INVENTARIO
            "Vendedor" -> VENDEDOR
            else -> null
        }
    }
}
