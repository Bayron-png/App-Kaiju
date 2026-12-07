package cl.kaiju.appkaiju.model.usuario

import cl.kaiju.appkaiju.data.remote.dto.RolDto
import cl.kaiju.appkaiju.data.remote.dto.UsuarioDto

data class EstadoUsuarios(
    val usuarios: List<UsuarioDto> = emptyList(),
    val roles: List<RolDto> = emptyList(),
    val cargando: Boolean = false,
    val error: String? = null,
    val mensaje: String? = null,
    val formulario: FormularioUsuario? = null,     // null = diálogo cerrado
    val usuarioAEliminar: UsuarioDto? = null
)

data class FormularioUsuario(
    val id: Int? = null,                            // null = creando
    val nombre: String = "",
    val correo: String = "",
    val password: String = "",
    val rolId: Int? = null,
    val errorNombre: String? = null,
    val errorCorreo: String? = null,
    val errorPassword: String? = null,
    val errorRol: String? = null,
    val errorGeneral: String? = null,
    val guardando: Boolean = false
) {
    val esEdicion: Boolean get() = id != null
}
