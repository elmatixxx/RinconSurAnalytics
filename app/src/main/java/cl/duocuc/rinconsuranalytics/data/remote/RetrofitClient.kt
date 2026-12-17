package cl.duocuc.rinconsuranalytics.data.remote

import cl.duocuc.rinconsuranalytics.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Arma los clientes Retrofit. Los microservicios propios llevan el token de sesión;
 * la API externa (Open-Meteo) usa un cliente aparte para que nunca lo reciba.
 */
class RetrofitClient(private val tokenActual: () -> String?) {

    private val clienteBase = OkHttpClient.Builder()
        .addInterceptor(HttpLoggingInterceptor().apply {
            // BASIC registra método, URL y código. No se usa BODY porque dejaría contraseñas en Logcat.
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.NONE
        })
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    private val clienteConSesion = clienteBase.newBuilder()
        .addInterceptor { chain ->
            val token = tokenActual()
            val request = if (token == null) chain.request()
            else chain.request().newBuilder().header("Authorization", "Bearer $token").build()
            chain.proceed(request)
        }
        .build()

    val accesos: AccesosApi by lazy { crear(BuildConfig.ACCESOS_URL, clienteConSesion) }
    val usuarios: UsuariosApi by lazy { crear(BuildConfig.USUARIOS_URL, clienteConSesion) }
    val clima: OpenMeteoApi by lazy { crear(OpenMeteoApi.BASE_URL, clienteBase) }

    private inline fun <reified T> crear(url: String, cliente: OkHttpClient): T =
        Retrofit.Builder()
            .baseUrl(url)
            .client(cliente)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(T::class.java)
}
