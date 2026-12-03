/**
 * ===================================================================================
 * INTERFAZ: RinconSurRepository
 * ===================================================================================
 * DESCRIPCIÓN Y FUNCIÓN EN EL PROYECTO:
 * Contrato de la capa de datos (Repository Pattern). Los ViewModels dependen de esta
 * INTERFAZ y no de Retrofit directamente. Ventajas:
 *  - En la app se usa RinconSurRepositoryImpl (Retrofit -> backend).
 *  - En las pruebas unitarias se usa un repositorio FALSO, sin red.
 *
 * Todas las funciones devuelven `Result<T>`: éxito con el dato, o falla con el error,
 * así la UI nunca se cae por una excepción de red.
 * ===================================================================================
 */
package cl.duocuc.rinconsuranalytics.repository

import cl.duocuc.rinconsuranalytics.model.Acceso
import cl.duocuc.rinconsuranalytics.model.Estadisticas
import cl.duocuc.rinconsuranalytics.model.HealthResponse
import cl.duocuc.rinconsuranalytics.model.Usuario

interface RinconSurRepository {
    suspend fun getAccesos(esComprador: Boolean? = null): Result<List<Acceso>>
    suspend fun crearAcceso(acceso: Acceso): Result<Acceso>
    suspend fun actualizarAcceso(acceso: Acceso): Result<Acceso>
    suspend fun eliminarAcceso(id: Long): Result<Unit>
    suspend fun getEstadisticas(): Result<Estadisticas>
    suspend fun login(email: String, password: String): Result<Usuario>
    suspend fun registrarUsuario(nombre: String, email: String, password: String): Result<Usuario>
    suspend fun health(): Result<HealthResponse>
}

/** Error HTTP con el mensaje que envió el backend (ej. 401 "Email o contraseña incorrectos"). */
class ApiException(val code: Int, message: String) : Exception(message)
