package cl.duocuc.rinconsuranalytics

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.fragment.app.FragmentActivity
import cl.duocuc.rinconsuranalytics.navigations.NavGraph
import cl.duocuc.rinconsuranalytics.theme.RinconSurAnalyticsTheme
import cl.duocuc.rinconsuranalytics.viewmodel.AnaliticaViewModel
import cl.duocuc.rinconsuranalytics.viewmodel.AuthViewModel
import cl.duocuc.rinconsuranalytics.viewmodel.ClimaViewModel
import cl.duocuc.rinconsuranalytics.viewmodel.ConexionViewModel
import cl.duocuc.rinconsuranalytics.viewmodel.EvidenciasViewModel
import cl.duocuc.rinconsuranalytics.viewmodel.RegisterViewModel
import cl.duocuc.rinconsuranalytics.viewmodel.UsuariosViewModel

/** FragmentActivity y no ComponentActivity porque BiometricPrompt lo exige. */
class MainActivity : FragmentActivity() {

    private val factory by lazy { (application as RinconSurApp).container.viewModelFactory }

    // viewModels conserva el estado cuando se gira la pantalla
    private val authViewModel: AuthViewModel by viewModels { factory }
    private val registerViewModel: RegisterViewModel by viewModels { factory }
    private val analiticaViewModel: AnaliticaViewModel by viewModels { factory }
    private val climaViewModel: ClimaViewModel by viewModels { factory }
    private val usuariosViewModel: UsuariosViewModel by viewModels { factory }
    private val conexionViewModel: ConexionViewModel by viewModels { factory }
    private val evidenciasViewModel: EvidenciasViewModel by viewModels { factory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RinconSurAnalyticsTheme {
                NavGraph(
                    authViewModel, registerViewModel, analiticaViewModel, climaViewModel,
                    usuariosViewModel, conexionViewModel, evidenciasViewModel
                )
            }
        }
    }
}
