package cl.duocuc.rinconsuranalytics.data.remote

import cl.duocuc.rinconsuranalytics.model.Acceso
import cl.duocuc.rinconsuranalytics.model.Analitica
import cl.duocuc.rinconsuranalytics.model.Estadisticas
import cl.duocuc.rinconsuranalytics.model.HealthResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/** Endpoints de ms-accesos (puerto 8080). */
interface AccesosApi {

    @GET("api/accesos")
    suspend fun getAccesos(): Response<List<Acceso>>

    @POST("api/accesos")
    suspend fun crearAcceso(@Body acceso: Acceso): Response<Acceso>

    @PUT("api/accesos/{id}")
    suspend fun actualizarAcceso(@Path("id") id: Long, @Body acceso: Acceso): Response<Acceso>

    @DELETE("api/accesos/{id}")
    suspend fun eliminarAcceso(@Path("id") id: Long): Response<Unit>

    @GET("api/accesos/estadisticas")
    suspend fun getEstadisticas(): Response<Estadisticas>

    @GET("api/accesos/analitica")
    suspend fun getAnalitica(@Query("dias") dias: Int, @Query("accesoId") accesoId: Int?): Response<Analitica>

    @GET("api/health")
    suspend fun health(): Response<HealthResponse>
}
