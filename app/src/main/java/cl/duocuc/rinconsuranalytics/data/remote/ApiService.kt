/**
 * ===================================================================================
 * INTERFAZ: ApiService (Retrofit)
 * ===================================================================================
 * DESCRIPCIÓN Y FUNCIÓN EN EL PROYECTO:
 * Declara los endpoints del backend Spring Boot. Retrofit lee las anotaciones
 * (@GET, @POST, @PUT, @DELETE, @Path, @Query, @Body) y GENERA la implementación
 * en tiempo de ejecución: nosotros solo escribimos la interfaz.
 *
 * - `suspend`: la llamada se ejecuta en segundo plano sin bloquear la UI (corrutinas).
 * - `Response<T>`: permite revisar el código HTTP (200, 201, 404...) y el cuerpo de error.
 * - Las rutas son relativas a la BASE_URL definida en RetrofitClient.
 * ===================================================================================
 */
package cl.duocuc.rinconsuranalytics.data.remote

import cl.duocuc.rinconsuranalytics.model.Acceso
import cl.duocuc.rinconsuranalytics.model.Estadisticas
import cl.duocuc.rinconsuranalytics.model.HealthResponse
import cl.duocuc.rinconsuranalytics.model.LoginRequest
import cl.duocuc.rinconsuranalytics.model.Usuario
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    // ---------------------------- ACCESOS (muestras) ----------------------------

    /** GET /api/accesos  ó  /api/accesos?esComprador=true */
    @GET("api/accesos")
    suspend fun getAccesos(@Query("esComprador") esComprador: Boolean? = null): Response<List<Acceso>>

    /** GET /api/accesos/{id} */
    @GET("api/accesos/{id}")
    suspend fun getAcceso(@Path("id") id: Long): Response<Acceso>

    /** POST /api/accesos -> el objeto se envía como JSON en el cuerpo (@Body) */
    @POST("api/accesos")
    suspend fun crearAcceso(@Body acceso: Acceso): Response<Acceso>

    /** PUT /api/accesos/{id} */
    @PUT("api/accesos/{id}")
    suspend fun actualizarAcceso(@Path("id") id: Long, @Body acceso: Acceso): Response<Acceso>

    /** DELETE /api/accesos/{id} -> 204 sin cuerpo, por eso Response<Unit> */
    @DELETE("api/accesos/{id}")
    suspend fun eliminarAcceso(@Path("id") id: Long): Response<Unit>

    /** GET /api/accesos/estadisticas */
    @GET("api/accesos/estadisticas")
    suspend fun getEstadisticas(): Response<Estadisticas>

    // -------------------------------- USUARIOS ---------------------------------

    /** POST /api/usuarios/login */
    @POST("api/usuarios/login")
    suspend fun login(@Body request: LoginRequest): Response<Usuario>

    /** POST /api/usuarios (Crear Cuenta) */
    @POST("api/usuarios")
    suspend fun registrarUsuario(@Body usuario: Usuario): Response<Usuario>

    // --------------------------------- SALUD -----------------------------------

    /** GET /api/health -> verifica backend + conexión a Supabase */
    @GET("api/health")
    suspend fun health(): Response<HealthResponse>
}
