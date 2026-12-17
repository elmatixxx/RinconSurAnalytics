package cl.duocuc.rinconsuranalytics.repository

import com.google.gson.Gson
import cl.duocuc.rinconsuranalytics.model.ApiError
import kotlinx.coroutines.CancellationException
import retrofit2.Response
import java.io.IOException

/** El servidor respondió, pero con un error. [code] es el código HTTP. */
class ApiException(val code: Int, message: String) : Exception(message)

/**
 * Comportamiento común de los repositorios remotos: llama a Retrofit y convierte
 * cualquier falla en Result.failure con un mensaje que se puede mostrar al usuario.
 * Cada repositorio puede cambiar los mensajes sobrescribiendo los miembros open.
 */
abstract class BaseRepository(private val gson: Gson = Gson()) {

    protected open val mensajeSinConexion = "No se pudo conectar con el servidor. Revisa tu conexión."

    protected open fun mensajeHttp(response: Response<*>): String {
        val error = try {
            gson.fromJson(response.errorBody()?.string(), ApiError::class.java)
        } catch (e: Exception) {
            null // el cuerpo no era el JSON de error del backend
        }
        return error?.errors?.values?.firstOrNull()
            ?: error?.message?.takeIf { it.isNotBlank() }
            ?: "Error del servidor (HTTP ${response.code()})"
    }

    protected suspend fun <T : Any> llamar(call: suspend () -> Response<T>): Result<T> = ejecutar {
        val response = call()
        if (!response.isSuccessful) throw ApiException(response.code(), mensajeHttp(response))
        response.body() ?: throw ApiException(response.code(), "Respuesta vacía del servidor")
    }

    /** Para endpoints que responden 204 sin cuerpo. */
    protected suspend fun llamarSinRespuesta(call: suspend () -> Response<Unit>): Result<Unit> = ejecutar {
        val response = call()
        if (!response.isSuccessful) throw ApiException(response.code(), mensajeHttp(response))
    }

    private suspend fun <T> ejecutar(bloque: suspend () -> T): Result<T> = try {
        Result.success(bloque())
    } catch (e: CancellationException) {
        throw e // la pantalla se cerró, no es un error
    } catch (e: IOException) {
        Result.failure(IOException(mensajeSinConexion, e))
    } catch (e: Exception) {
        Result.failure(e)
    }
}
