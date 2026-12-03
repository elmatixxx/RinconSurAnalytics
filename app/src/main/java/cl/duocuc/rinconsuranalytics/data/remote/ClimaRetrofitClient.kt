/**
 * ===================================================================================
 * OBJETO: ClimaRetrofitClient (Singleton - API EXTERNA)
 * ===================================================================================
 * DESCRIPCIÓN Y FUNCIÓN EN EL PROYECTO:
 * Segundo cliente Retrofit, exclusivo para la API externa Open-Meteo.
 * Se separa de RetrofitClient (backend propio) porque cada Retrofit tiene UNA sola
 * URL base: http://10.0.2.2:8080/ para el backend y https://api.open-meteo.com/ para el clima.
 * Usa HTTPS, por lo que no depende de usesCleartextTraffic.
 * ===================================================================================
 */
package cl.duocuc.rinconsuranalytics.data.remote

import cl.duocuc.rinconsuranalytics.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ClimaRetrofitClient {

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC
                    else HttpLoggingInterceptor.Level.NONE
        })
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    val api: OpenMeteoApi by lazy {
        Retrofit.Builder()
            .baseUrl(OpenMeteoApi.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(OpenMeteoApi::class.java)
    }
}
