package cl.kaiju.appkaiju.util

import com.google.gson.JsonParser
import retrofit2.HttpException
import java.io.IOException

// Convierte un error de Retrofit en un mensaje legible para la pantalla.
fun Throwable.mensajeDeRed(): String = when (this) {
    is HttpException -> when (code()) {
        400 -> mensajeDelBackend() ?: "Los datos enviados no son válidos."
        401, 403 -> "No tienes permiso para esta acción (${code()})."
        404 -> "No se encontró el recurso en el servidor."
        409 -> "Ya existe un usuario con ese correo."
        else -> "Error del servidor (${code()}). Inténtalo nuevamente."
    }
    is IOException -> "No se pudo conectar con el servidor."
    else -> "Ocurrió un error inesperado."
}

// El backend responde los errores como {"error": "mensaje"}.
// Devuelve ese texto, o null si el cuerpo viene vacío o no se puede leer.
private fun HttpException.mensajeDelBackend(): String? = try {
    val cuerpo = response()?.errorBody()?.string()
    if (cuerpo.isNullOrBlank()) {
        null
    } else {
        JsonParser.parseString(cuerpo).asJsonObject.get("error")?.asString
    }
} catch (_: Exception) {
    null
}