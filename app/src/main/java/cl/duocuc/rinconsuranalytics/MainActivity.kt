/**
 * ===================================================================================
 * CLASE: MainActivity
 * ===================================================================================
 * DESCRIPCIÓN Y FUNCIÓN EN EL PROYECTO:
 * Es el punto de entrada (Entry Point) principal de la aplicación Android.
 * Su rol es inicializar los componentes estructurales de la arquitectura MVVM:
 * 1. Habilita el diseño Edge-to-Edge para las barras del sistema (Material 3).
 * 2. Obtiene el cliente Retrofit (RetrofitClient.apiService) que habla con el backend Spring Boot.
 * 3. Crea el repositorio (RinconSurRepositoryImpl) y el DataStore de preferencias (UserPreferencesManager).
 * 4. Instancia los ViewModels (AuthViewModel, RegisterViewModel, ClimaViewModel) y carga el NavGraph.
 *    ClimaViewModel usa un segundo cliente Retrofit para la API externa Open-Meteo.
 * ===================================================================================
 */
package cl.duocuc.rinconsuranalytics

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.fragment.app.FragmentActivity
import cl.duocuc.rinconsuranalytics.data.datastore.UserPreferencesManager
import cl.duocuc.rinconsuranalytics.data.remote.ClimaRetrofitClient
import cl.duocuc.rinconsuranalytics.data.remote.RetrofitClient
import cl.duocuc.rinconsuranalytics.navigations.NavGraph
import cl.duocuc.rinconsuranalytics.repository.ClimaRepositoryImpl
import cl.duocuc.rinconsuranalytics.repository.RinconSurRepositoryImpl
import cl.duocuc.rinconsuranalytics.theme.RinconSurAnalyticsTheme
import cl.duocuc.rinconsuranalytics.viewmodel.AuthViewModel
import cl.duocuc.rinconsuranalytics.viewmodel.ClimaViewModel
import cl.duocuc.rinconsuranalytics.viewmodel.RegisterViewModel

// FragmentActivity (hereda de ComponentActivity) es requisito de BiometricPrompt en LoginScreen
class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Retrofit (API REST) -> Repositorio -> ViewModels (MVVM)
        val repository = RinconSurRepositoryImpl(RetrofitClient.apiService)
        val preferencesManager = UserPreferencesManager(this)
        val authViewModel = AuthViewModel(repository)
        val registerViewModel = RegisterViewModel(repository, preferencesManager)

        // API externa (Open-Meteo): cliente Retrofit y repositorio independientes del backend
        val climaViewModel = ClimaViewModel(ClimaRepositoryImpl(ClimaRetrofitClient.api))

        setContent {
            RinconSurAnalyticsTheme {
                NavGraph(authViewModel = authViewModel, registerViewModel = registerViewModel, climaViewModel = climaViewModel)
            }
        }
    }
}
