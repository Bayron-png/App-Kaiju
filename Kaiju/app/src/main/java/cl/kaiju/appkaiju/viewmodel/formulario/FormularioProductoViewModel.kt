package cl.kaiju.appkaiju.viewmodel.formulario

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.kaiju.appkaiju.model.login.SesionActual
import cl.kaiju.appkaiju.model.producto.EstadoFormularioProducto
import cl.kaiju.appkaiju.model.producto.Producto
import cl.kaiju.appkaiju.repository.catalogo.InventarioRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// RF-05, RN-02, RN-03: crear y editar productos con formulario validado.
// Las validaciones viven aquí (reemplaza a la antigua clase ValidadorProducto).
class FormularioProductoViewModel(
    private val skuEditar: String? = null,
    private val repository: InventarioRepository,
    private val usuarioActual: () -> String = { SesionActual.usuario?.nombre ?: "Desconocido" }
) : ViewModel() {

    private val _estado = MutableStateFlow(
        EstadoFormularioProducto(esEdicion = skuEditar != null)
    )
    val estado: StateFlow<EstadoFormularioProducto> = _estado.asStateFlow()

    private var productoOriginal: Producto? = null

    init {
        if (skuEditar != null) {
            viewModelScope.launch {
                repository.buscarProducto(skuEditar)?.let { p ->
                    productoOriginal = p
                    _estado.value = _estado.value.copy(
                        sku = p.sku,
                        nombre = p.nombre,
                        categoria = p.categoria,
                        precio = p.precio.toString().removeSuffix(".0"),
                        stock = p.cantidadDisponible.toString(),
                        stockMinimo = p.stockMinimo.toString()
                    )
                }
            }
        }
    }

    fun onSkuChange(valor: String) {
        // El SKU viaja en la ruta de navegación: solo letras, números, guion y guion bajo
        if (_estado.value.esEdicion) return
        _estado.value = _estado.value.copy(
            sku = valor.filter { it.isLetterOrDigit() || it == '-' || it == '_' }.take(20),
            errorSku = null
        )
    }

    fun onNombreChange(valor: String) {
        _estado.value = _estado.value.copy(nombre = valor.take(60), errorNombre = null)
    }

    fun onCategoriaChange(valor: String) {
        _estado.value = _estado.value.copy(categoria = valor.take(30), errorCategoria = null)
    }

    fun onPrecioChange(valor: String) {
        _estado.value = _estado.value.copy(
            precio = valor.filter { it.isDigit() || it == '.' }.take(12),
            errorPrecio = null
        )
    }

    fun onStockChange(valor: String) {
        if (valor.all { it.isDigit() }) {
            _estado.value = _estado.value.copy(stock = valor.take(7), errorStock = null)
        }
    }

    fun onStockMinimoChange(valor: String) {
        if (valor.all { it.isDigit() }) {
            _estado.value = _estado.value.copy(stockMinimo = valor.take(7), errorStockMinimo = null)
        }
    }

    // Valida, comprueba que el SKU no exista (RN-03) y guarda. onExito se llama solo si se guardó.
    fun guardar(onExito: () -> Unit) {
        val actual = _estado.value
        if (actual.guardando) return

        val sku = actual.sku.trim().uppercase()
        val precio = actual.precio.toDoubleOrNull()
        val stock = actual.stock.toIntOrNull()
        val stockMinimo = actual.stockMinimo.toIntOrNull()

        val errSku = if (sku.isBlank() || sku == "SKU-") "Ingresa un SKU válido." else null
        val errNombre = if (actual.nombre.isBlank()) "Ingresa el nombre del producto." else null
        val errCategoria = if (actual.categoria.isBlank()) "Ingresa la categoría." else null
        val errPrecio = when {
            precio == null || !precio.isFinite() -> "Ingresa un precio válido."
            precio <= 0 -> "El precio debe ser mayor a 0."   // RN-02
            else -> null
        }
        val errStock = if (!actual.esEdicion && (stock == null || stock < 0)) {
            "Ingresa un stock inicial válido."
        } else null
        val errStockMinimo = if (stockMinimo == null || stockMinimo < 0) {   // RN-02
            "Ingresa un stock mínimo válido."
        } else null

        if (listOf(errSku, errNombre, errCategoria, errPrecio, errStock, errStockMinimo).any { it != null }) {
            _estado.value = actual.copy(
                errorSku = errSku,
                errorNombre = errNombre,
                errorCategoria = errCategoria,
                errorPrecio = errPrecio,
                errorStock = errStock,
                errorStockMinimo = errStockMinimo
            )
            return
        }

        _estado.value = actual.copy(
            guardando = true,
            errorSku = null, errorNombre = null, errorCategoria = null,
            errorPrecio = null, errorStock = null, errorStockMinimo = null
        )

        viewModelScope.launch {
            try {
                if (actual.esEdicion) {
                    val base = productoOriginal ?: repository.buscarProducto(sku)
                    ?: throw IllegalStateException("Producto no encontrado")
                    repository.actualizarProducto(
                        base.copy(
                            nombre = actual.nombre.trim(),
                            categoria = actual.categoria.trim(),
                            precio = precio!!,
                            stockMinimo = stockMinimo!!
                        )
                    )
                } else {
                    if (repository.existeSku(sku)) {   // RN-03
                        _estado.value = _estado.value.copy(
                            guardando = false,
                            errorSku = "Ya existe un producto con ese SKU."
                        )
                        return@launch
                    }
                    repository.crearProducto(
                        Producto(
                            sku = sku,
                            nombre = actual.nombre.trim(),
                            categoria = actual.categoria.trim(),
                            precio = precio!!,
                            cantidadDisponible = stock!!,
                            stockMinimo = stockMinimo!!
                        ),
                        usuario = usuarioActual()
                    )
                }
                _estado.value = _estado.value.copy(guardando = false)
                onExito()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _estado.value = _estado.value.copy(
                    guardando = false,
                    errorSku = "No se pudo guardar el producto. Inténtalo nuevamente."
                )
            }
        }
    }
}
