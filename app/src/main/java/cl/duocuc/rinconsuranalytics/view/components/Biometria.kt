package cl.duocuc.rinconsuranalytics.view.components

import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_WEAK
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity

/** Pide huella o rostro. Solo desbloquea una sesión ya iniciada, no reemplaza a la contraseña. */
fun pedirBiometria(activity: FragmentActivity, onExito: () -> Unit, onError: (String) -> Unit) {
    when (BiometricManager.from(activity).canAuthenticate(BIOMETRIC_WEAK)) {
        BiometricManager.BIOMETRIC_SUCCESS -> Unit
        BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED ->
            return onError("No hay huella ni rostro registrado en los ajustes del teléfono")
        else -> return onError("Este teléfono no tiene biometría disponible")
    }

    val callback = object : BiometricPrompt.AuthenticationCallback() {
        override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) = onExito()

        override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
            val cancelado = errorCode == BiometricPrompt.ERROR_NEGATIVE_BUTTON ||
                errorCode == BiometricPrompt.ERROR_USER_CANCELED
            if (!cancelado) onError(errString.toString())
        }
    }
    val info = BiometricPrompt.PromptInfo.Builder()
        .setTitle("Rincón Sur Analytics")
        .setSubtitle("Confirma tu identidad para continuar")
        .setAllowedAuthenticators(BIOMETRIC_WEAK)
        .setNegativeButtonText("Usar contraseña")
        .build()
    BiometricPrompt(activity, ContextCompat.getMainExecutor(activity), callback).authenticate(info)
}
