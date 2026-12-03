/**
 * ===================================================================================
 * OBJETO: RetrofitClient (Singleton)
 * ===================================================================================
 * DESCRIPCIÓN Y FUNCIÓN EN EL PROYECTO:
 * Construye UNA sola instancia de Retrofit para toda la app (patrón Singleton con `object`).
 *
 * Piezas:
 * 1. OkHttpClient  -> motor HTTP. Se configuran timeouts y un HttpLoggingInterceptor
 *                     que imprime en Logcat cada petición/respuesta (solo en Debug).
 * 2. Retrofit      -> une la BASE_URL + OkHttp + GsonConverterFactory (JSON <-> Kotlin).
 * 3. ApiService    -> `retrofit.create(ApiService::class.java)` genera la implementación.
 *
 * BASE_URL viene de BuildConfig.API_BASE_URL (gradle.properties):
 *   Emulador -> http://10.0.2.2:8080/  (10.0.2.2 es el "localhost" del PC visto desde el emulador)
 * La URL SIEMPRE debe terminar en "/".
 * ===================================================================================
 */
package cl.duocuc.rinconsuranalytics.data.remote

import cl.duocuc.rinconsuranalytics.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    val BASE_URL: String = BuildConfig.API_BASE_URL

    /** Muestra en Logcat (filtro "okhttp") el JSON enviado y recibido. En Release no registra nada. */
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY
                else HttpLoggingInterceptor.Level.NONE
    }

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .build()

    /** `by lazy`: Retrofit se crea la primera vez que se usa, no al abrir la app. */
    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    /** Instancia lista para usar: RetrofitClient.apiService.getAccesos() */
    val apiService: ApiService by lazy {
        retrofit.create(ApiService::class.java)
    }
}
