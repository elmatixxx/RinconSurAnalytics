package cl.duocuc.rinconsuranalytics.data.remote

import cl.duocuc.rinconsuranalytics.model.HealthResponse
import cl.duocuc.rinconsuranalytics.model.LoginRequest
import cl.duocuc.rinconsuranalytics.model.LoginResponse
import cl.duocuc.rinconsuranalytics.model.PerfilRequest
import cl.duocuc.rinconsuranalytics.model.RecuperarRequest
import cl.duocuc.rinconsuranalytics.model.RegistroRequest
import cl.duocuc.rinconsuranalytics.model.RestablecerRequest
import cl.duocuc.rinconsuranalytics.model.Usuario
import cl.duocuc.rinconsuranalytics.model.UsuarioAdminRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/** Endpoints de ms-usuarios (puerto 8081). */
interface UsuariosApi {

    @POST("api/usuarios/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("api/usuarios")
    suspend fun registrar(@Body request: RegistroRequest): Response<LoginResponse>

    @POST("api/usuarios/recuperar")
    suspend fun recuperar(@Body request: RecuperarRequest): Response<Unit>

    @POST("api/usuarios/restablecer")
    suspend fun restablecer(@Body request: RestablecerRequest): Response<Unit>

    @GET("api/usuarios/me")
    suspend fun miPerfil(): Response<Usuario>

    @PUT("api/usuarios/me")
    suspend fun actualizarPerfil(@Body request: PerfilRequest): Response<Usuario>

    // Solo administrador
    @GET("api/admin/usuarios")
    suspend fun listar(): Response<List<Usuario>>

    @POST("api/admin/usuarios")
    suspend fun crear(@Body request: UsuarioAdminRequest): Response<Usuario>

    @PUT("api/admin/usuarios/{id}")
    suspend fun editar(@Path("id") id: Long, @Body request: UsuarioAdminRequest): Response<Usuario>

    @DELETE("api/admin/usuarios/{id}")
    suspend fun eliminar(@Path("id") id: Long): Response<Unit>

    @GET("api/health")
    suspend fun health(): Response<HealthResponse>
}
