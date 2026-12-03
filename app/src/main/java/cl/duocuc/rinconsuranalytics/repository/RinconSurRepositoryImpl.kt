/**
 * ===================================================================================
 * CLASE: RinconSurRepositoryImpl
 * ===================================================================================
 * DESCRIPCIÓN Y FUNCIÓN EN EL PROYECTO:
 * Implementación real del repositorio: llama al backend usando el ApiService de Retrofit.
 *
 * `safeApiCall` centraliza el manejo de respuestas:
 *  - 2xx     -> Result.success(body)
 *  - 4xx/5xx -> lee el JSON de error del backend { "message": "..." } -> Result.failure(ApiException)
 *  - Sin conexión (IOException) -> Result.failure con un mensaje entendible para el usuario
 * ===================================================================================
 */
package cl.duocuc.rinconsuranalytics.repository

import cl.duocuc.rinconsuranalytics.data.remote.ApiService
import cl.duocuc.rinconsuranalytics.model.Acceso
import cl.duocuc.rinconsuranalytics.model.ApiError
import cl.duocuc.rinconsuranalytics.model.Estadisticas
import cl.duocuc.rinconsuranalytics.model.HealthResponse
import cl.duocuc.rinconsuranalytics.model.LoginRequest
import cl.duocuc.rinconsuranalytics.model.Usuario
import com.google.gson.Gson
import retrofit2.Response
import java.io.IOException

class RinconSurRepositoryImpl(
    private val api: ApiService,
    private val gson: Gson = Gson()
) : RinconSurRepository {

    override suspend fun getAccesos(esComprador: Boolean?): Result<List<Acceso>> =
        safeApiCall { api.getAccesos(esComprador) }

    override suspend fun crearAcceso(acceso: Acceso): Result<Acceso> =
        safeApiCall { api.crearAcceso(acceso) }

    override suspend fun actualizarAcceso(acceso: Acceso): Result<Acceso> {
        val id = acceso.id ?: return Result.failure(IllegalArgumentException("El registro no tiene id"))
        return safeApiCall { api.actualizarAcceso(id, acceso) }
    }

    override suspend fun eliminarAcceso(id: Long): Result<Unit> =
        safeApiCall(permitirCuerpoVacio = true) { api.eliminarAcceso(id) }

    override suspend fun getEstadisticas(): Result<Estadisticas> =
        safeApiCall { api.getEstadisticas() }

    override suspend fun login(email: String, password: String): Result<Usuario> =
        safeApiCall { api.login(LoginRequest(email.trim(), password)) }

    override suspend fun registrarUsuario(nombre: String, email: String, password: String): Result<Usuario> =
        safeApiCall {
            api.registrarUsuario(Usuario(nombre = nombre.trim(), email = email.trim(), password = password))
        }

    override suspend fun health(): Result<HealthResponse> =
        safeApiCall { api.health() }

    /**
     * Ejecuta la llamada Retrofit y transforma la respuesta en Result<T>.
     * @param permitirCuerpoVacio true para respuestas 204 (DELETE) que no traen JSON.
     */
    @Suppress("UNCHECKED_CAST")
    private suspend fun <T> safeApiCall(
        permitirCuerpoVacio: Boolean = false,
        call: suspend () -> Response<T>
    ): Result<T> {
        return try {
            val response = call()
            val body = response.body()
            when {
                response.isSuccessful && body != null -> Result.success(body)
                response.isSuccessful && permitirCuerpoVacio -> Result.success(Unit as T)
                response.isSuccessful -> Result.failure(ApiException(response.code(), "Respuesta vacía del servidor"))
                else -> Result.failure(ApiException(response.code(), leerMensajeError(response)))
            }
        } catch (e: IOException) {
            // Servidor apagado, sin internet, URL incorrecta o timeout
            Result.failure(IOException("No se pudo conectar con el servidor. Verifica que el backend esté encendido.", e))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /** Extrae el detalle o el campo "message" del JSON de error del backend; si no hay, usa el código HTTP. */
    private fun leerMensajeError(response: Response<*>): String {
        val texto = response.errorBody()?.string()
        val apiError = try {
            gson.fromJson(texto, ApiError::class.java)
        } catch (e: Exception) {
            null
        }
        val detalle = apiError?.errors?.values?.firstOrNull()
        val mensaje = apiError?.message
        return when {
            detalle != null -> detalle
            !mensaje.isNullOrBlank() -> mensaje
            else -> "Error del servidor (HTTP ${response.code()})"
        }
    }
}
