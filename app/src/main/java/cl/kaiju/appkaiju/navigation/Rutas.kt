package cl.kaiju.appkaiju.navigation

sealed class Rutas(val ruta: String) {
    object Login : Rutas("login")

    // Catálogo para el modo invitado
    object Catalogo : Rutas("catalogo")
    object Inventario : Rutas("inventario")

    // sku opcional: sin sku crea un producto, con sku lo edita
    object FormularioProducto : Rutas("formulario_producto?sku={sku}") {
        fun crearRuta(sku: String? = null) =
            if (sku == null) "formulario_producto" else "formulario_producto?sku=$sku"
    }

    object DetalleProducto : Rutas("detalle_producto/{sku}") {
        fun crearRuta(sku: String) = "detalle_producto/$sku"
    }

    // sku opcional: si viene, el formulario lo trae precargado
    object Movimiento : Rutas("movimiento?sku={sku}") {
        fun crearRuta(sku: String = "") =
            if (sku.isBlank()) "movimiento" else "movimiento?sku=$sku"
    }

    object GestionUsuarios : Rutas("gestion_usuarios")
    object Alertas : Rutas("alertas")

    // 🥚 Easter Egg
    object Pokedex : Rutas("pokedex")
}
