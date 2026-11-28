package cl.kaiju.appkaiju.viewmodel.movimiento

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.kaiju.appkaiju.model.login.SesionActual
import cl.kaiju.appkaiju.model.movimiento.EstadoFormularioMovimiento
import cl.kaiju.appkaiju.model.movimiento.TipoMovimiento
import cl.kaiju.appkaiju.model.producto.Producto
import cl.kaiju.appkaiju.model.usuario.RolUsuario
import cl.kaiju.appkaiju.repository.catalogo.InventarioRepository
import cl.kaiju.appkaiju.repository.catalogo.ProductoNoEncontradoException
import cl.kaiju.appkaiju.repository.catalogo.StockInsuficienteException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// RF-06 (entrada), RF-07 (salida), RF-08 (ajuste con motivo), RN-01, RN-04, RN-05.
class MovimientoViewModel(
    skuInicial: String = "",
    private val repository: InventarioRepository,
    private val rol: () -> RolUsuario? = { SesionActual.rol },
    private val usuarioActual: () -> String = { SesionActual.usuario?.nombre ?: "Desconocido" },
    private val puedeNotificar: () -> Boolean = { SesionActual.puedeRecibirNotificacionStock }
) : ViewModel() {

    private val _estado = MutableStateFlow(crearEstadoInicial(skuInicial))
    val estado: StateFlow<EstadoFormularioMovimiento> = _estado.asStateFlow()

    private fun crearEstadoInicial(sku: String): EstadoFormularioMovimiento {
        val permitidos = rol()?.tiposMovimientoPermitidos ?: emptyList()
        return EstadoFormularioMovimiento(
            sku = sku,
            tipo = permitidos.firstOrNull() ?: TipoMovimiento.ENTRADA,
            tiposPermitidos = permitidos
        )
    }

    fun onSkuChange(sku: String) {
        _estado.value = _estado.value.copy(
            sku = sku.filter { it.isLetterOrDigit() || it == '-' || it == '_' }.take(20),
            errorSku = null
        )
    }

    fun onTipoChange(tipo: TipoMovimiento) {
        val actual = _estado.value
        if (tipo !in actual.tiposPermitidos) return
        // Al salir de ajuste se descarta un posible signo negativo
        val cantidad = if (tipo == TipoMovimiento.AJUSTE) actual.cantidad else actual.cantidad.removePrefix("-")
        _estado.value = actual.copy(tipo = tipo, cantidad = cantidad, errorCantidad = null, errorMotivo = null)
    }

    fun onCantidadChange(texto: String) {
        val permiteNegativo = _estado.value.tipo == TipoMovimiento.AJUSTE
        val valido = texto.isEmpty() || texto.all { it.isDigit() } ||
                (permiteNegativo && texto.startsWith("-") && texto.drop(1).all { it.isDigit() })
        if (valido) {
            _estado.value = _estado.value.copy(cantidad = texto.take(7), errorCantidad = null)
        }
    }

    fun onMotivoChange(texto: String) {
        _estado.value = _estado.value.copy(motivo = texto.take(80), errorMotivo = null)
    }

    // Si se registra bien, llama onRegistrado con el producto que debe generar notificación
    // de stock bajo (o null si no corresponde notificar).
    fun registrar(onRegistrado: (Producto?) -> Unit) {
        val actual = _estado.value
        if (actual.guardando) return

        val sku = actual.sku.trim().uppercase()
        val cantidad = actual.cantidad.toIntOrNull()
        val motivo = actual.motivo.trim()

        val errSku = if (sku.isBlank()) "Ingresa un SKU válido." else null
        val errCantidad = when {
            cantidad == null -> "Ingresa una cantidad válida."
            actual.tipo == TipoMovimiento.AJUSTE && cantidad == 0 -> "El ajuste no puede ser 0."
            actual.tipo != TipoMovimiento.AJUSTE && cantidad <= 0 -> "Ingresa una cantidad mayor a 0."
            else -> null
        }
        // RN-04: todo ajuste exige motivo
        val errMotivo = if (actual.tipo == TipoMovimiento.AJUSTE && motivo.isBlank()) {
            "Todo ajuste debe tener un motivo."
        } else null

        if (errSku != null || errCantidad != null || errMotivo != null) {
            _estado.value = actual.copy(errorSku = errSku, errorCantidad = errCantidad, errorMotivo = errMotivo)
            return
        }

        _estado.value = actual.copy(guardando = true, errorSku = null, errorCantidad = null, errorMotivo = null)

        viewModelScope.launch {
            try {
                val motivoFinal = motivo.ifBlank {
                    if (actual.tipo == TipoMovimiento.ENTRADA) "Reabastecimiento" else "Venta"
                }
                val resultado = repository.registrarMovimiento(
                    sku = sku,
                    tipo = actual.tipo,
                    cantidad = cantidad!!,
                    motivo = motivoFinal,
                    usuario = usuarioActual()
                )
                val anterior = resultado.anterior
                val nuevo = resultado.actualizado
                val pasoAAlerta = (!anterior.enAlerta && nuevo.enAlerta) ||
                        (anterior.cantidadDisponible > 0 && nuevo.cantidadDisponible == 0)

                _estado.value = crearEstadoInicial("")
                onRegistrado(if (pasoAAlerta && puedeNotificar()) nuevo else null)
            } catch (e: CancellationException) {
                throw e
            } catch (e: ProductoNoEncontradoException) {
                _estado.value = _estado.value.copy(
                    guardando = false,
                    errorSku = "No existe un producto con el SKU ingresado."
                )
            } catch (e: StockInsuficienteException) {
                // RN-01
                _estado.value = _estado.value.copy(
                    guardando = false,
                    errorCantidad = "Stock insuficiente: solo hay ${e.disponible} unidades disponibles."
                )
            } catch (e: Exception) {
                _estado.value = _estado.value.copy(
                    guardando = false,
                    errorCantidad = "No se pudo registrar el movimiento. Inténtalo nuevamente."
                )
            }
        }
    }
}
