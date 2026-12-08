package cl.kaiju.appkaiju.util

import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import kotlin.test.assertEquals

class ErroresRedTest {

    private fun httpError(codigo: Int, cuerpo: String = "{}") =
        HttpException(Response.error<Any>(codigo, cuerpo.toResponseBody(null)))

    // ---------- 400: mensaje del backend ----------

    @Test
    fun `400 con mensaje del backend lo devuelve`() {
        val error = httpError(400, """{"error": "El correo ya está registrado"}""")

        assertEquals("El correo ya está registrado", error.mensajeDeRed())
    }

    @Test
    fun `400 con cuerpo vacio devuelve mensaje generico`() {
        val error = httpError(400, "")

        assertEquals("Los datos enviados no son válidos.", error.mensajeDeRed())
    }

    @Test
    fun `400 con cuerpo que no es json devuelve mensaje generico`() {
        val error = httpError(400, "esto no es json")

        assertEquals("Los datos enviados no son válidos.", error.mensajeDeRed())
    }

    @Test
    fun `400 con json sin campo error devuelve mensaje generico`() {
        val error = httpError(400, """{"otro": "dato"}""")

        assertEquals("Los datos enviados no son válidos.", error.mensajeDeRed())
    }

    // ---------- otros códigos HTTP ----------

    @Test
    fun `401 indica falta de permiso`() {
        assertEquals(
            "No tienes permiso para esta acción (401).",
            httpError(401).mensajeDeRed()
        )
    }

    @Test
    fun `403 indica falta de permiso`() {
        assertEquals(
            "No tienes permiso para esta acción (403).",
            httpError(403).mensajeDeRed()
        )
    }

    @Test
    fun `404 indica recurso no encontrado`() {
        assertEquals(
            "No se encontró el recurso en el servidor.",
            httpError(404).mensajeDeRed()
        )
    }

    @Test
    fun `409 indica usuario duplicado`() {
        assertEquals(
            "Ya existe un usuario con ese correo.",
            httpError(409).mensajeDeRed()
        )
    }

    @Test
    fun `500 indica error del servidor con el codigo`() {
        assertEquals(
            "Error del servidor (500). Inténtalo nuevamente.",
            httpError(500).mensajeDeRed()
        )
    }

    // ---------- errores que no son HTTP ----------

    @Test
    fun `IOException indica que no hay conexion`() {
        assertEquals(
            "No se pudo conectar con el servidor.",
            IOException("sin red").mensajeDeRed()
        )
    }

    @Test
    fun `cualquier otra excepcion indica error inesperado`() {
        assertEquals(
            "Ocurrió un error inesperado.",
            IllegalStateException("algo").mensajeDeRed()
        )
    }
}