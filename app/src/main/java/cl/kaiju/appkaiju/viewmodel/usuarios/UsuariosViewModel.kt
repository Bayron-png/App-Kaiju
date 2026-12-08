package cl.kaiju.appkaiju.viewmodel.usuarios


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.kaiju.appkaiju.data.remote.dto.UsuarioDto
import cl.kaiju.appkaiju.model.login.SesionActual
import cl.kaiju.appkaiju.model.usuario.EstadoUsuarios
import cl.kaiju.appkaiju.model.usuario.FormularioUsuario
import cl.kaiju.appkaiju.repository.login.UsuarioRepository
import cl.kaiju.appkaiju.util.mensajeDeRed
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

// CRUD de usuarios conectado al backend (solo Administrador).
class UsuariosViewModel(
    private val repository: UsuarioRepository,
    private val idUsuarioActual: () -> Int? = { SesionActual.usuario?.id }

) : ViewModel() {


    private val _estado = MutableStateFlow(EstadoUsuarios())
    val estado: StateFlow<EstadoUsuarios> = _estado.asStateFlow()

    init {
        cargar()
    }

    // READ
    fun cargar() {
        _estado.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            try {
                val usuarios = repository.listarUsuarios()
                val roles = repository.listarRoles()
                _estado.update { it.copy(usuarios = usuarios, roles = roles, cargando = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _estado.update { it.copy(cargando = false, error = e.mensajeDeRed()) }
            }
        }
    }

    fun mensajeMostrado() {
        _estado.update { it.copy(mensaje = null) }
    }

    // ---- Formulario (crear / editar) ----
    fun abrirNuevo() {
        _estado.update { it.copy(formulario = FormularioUsuario(rolId = it.roles.firstOrNull()?.id)) }
    }

    fun abrirEdicion(usuario: UsuarioDto) {
        _estado.update {
            it.copy(
                formulario = FormularioUsuario(
                    id = usuario.id,
                    nombre = usuario.nombre,
                    correo = usuario.correo,
                    rolId = usuario.rolId
                )
            )
        }
    }

    fun cerrarFormulario() {
        _estado.update { it.copy(formulario = null) }
    }

    private fun editarFormulario(cambio: (FormularioUsuario) -> FormularioUsuario) {
        _estado.update { s -> s.formulario?.let { s.copy(formulario = cambio(it)) } ?: s }
    }

    fun onNombreChange(v: String) = editarFormulario { it.copy(nombre = v.take(60), errorNombre = null, errorGeneral = null) }
    fun onCorreoChange(v: String) = editarFormulario {
        it.copy(correo = v.filterNot { c -> c.isWhitespace() }.take(60), errorCorreo = null, errorGeneral = null)
    }
    fun onPasswordChange(v: String) = editarFormulario { it.copy(password = v.take(40), errorPassword = null, errorGeneral = null) }
    fun onRolChange(rolId: Int) = editarFormulario { it.copy(rolId = rolId, errorRol = null) }

    // CREATE / UPDATE
    fun guardar() {
        val form = _estado.value.formulario ?: return
        if (form.guardando) return

        val errNombre = if (form.nombre.isBlank()) "Ingresa el nombre del usuario." else null
        val errCorreo = when {
            form.correo.isBlank() -> "Ingresa el correo."
            !EMAIL_REGEX.matches(form.correo) -> "Ingresa un correo válido."
            else -> null
        }
        // En edición la contraseña es opcional: si queda vacía no se cambia
        val errPassword = when {
            !form.esEdicion && form.password.isBlank() -> "Ingresa una contraseña."
            form.password.isNotEmpty() && form.password.length < 8 -> "Mínimo 8 caracteres."
            else -> null
        }
        val errRol = if (form.rolId == null) "Selecciona un perfil." else null

        if (listOf(errNombre, errCorreo, errPassword, errRol).any { it != null }) {
            editarFormulario {
                it.copy(errorNombre = errNombre, errorCorreo = errCorreo, errorPassword = errPassword, errorRol = errRol)
            }
            return
        }

        editarFormulario { it.copy(guardando = true, errorGeneral = null) }

        viewModelScope.launch {
            try {
                if (form.esEdicion) {
                    repository.actualizarUsuario(
                        id = form.id!!,
                        nombre = form.nombre,
                        correo = form.correo,
                        rolId = form.rolId,
                        password = form.password.ifBlank { null }
                    )
                } else {
                    repository.crearUsuario(form.nombre, form.correo, form.password, form.rolId!!)
                }
                val usuarios = repository.listarUsuarios()
                _estado.update {
                    it.copy(
                        usuarios = usuarios,
                        formulario = null,
                        mensaje = if (form.esEdicion) "Usuario actualizado." else "Usuario creado."
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                editarFormulario { it.copy(guardando = false, errorGeneral = e.mensajeDeRed()) }
            }
        }
    }

    // ---- DELETE ----
    fun pedirEliminar(usuario: UsuarioDto) {
        _estado.update { it.copy(usuarioAEliminar = usuario) }
    }

    fun cancelarEliminar() {
        _estado.update { it.copy(usuarioAEliminar = null) }
    }

    fun confirmarEliminar() {
        val usuario = _estado.value.usuarioAEliminar ?: return
        if (usuario.id == idUsuarioActual()) {
            _estado.update { it.copy(usuarioAEliminar = null, error = "No puedes eliminar tu propio usuario.") }
            return
        }
        viewModelScope.launch {
            try {
                repository.eliminarUsuario(usuario.id)
                val usuarios = repository.listarUsuarios()
                _estado.update {
                    it.copy(usuarios = usuarios, usuarioAEliminar = null, error = null, mensaje = "Usuario eliminado.")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _estado.update { it.copy(usuarioAEliminar = null, error = e.mensajeDeRed()) }
            }
        }
    }
}
