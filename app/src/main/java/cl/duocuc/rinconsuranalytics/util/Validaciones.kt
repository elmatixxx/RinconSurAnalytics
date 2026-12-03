/**
 * ===================================================================================
 * OBJETO: Validaciones
 * ===================================================================================
 * DESCRIPCIÓN Y FUNCIÓN EN EL PROYECTO:
 * Reglas de validación de formularios (login y crear cuenta) en funciones puras:
 * reciben texto y devuelven un mensaje de error o null si todo está bien.
 * Al no depender de Android, se prueban fácilmente con JUnit (ValidacionesTest).
 * ===================================================================================
 */
package cl.duocuc.rinconsuranalytics.util

object Validaciones {

    const val MIN_PASSWORD = 6

    private val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun validarEmail(email: String): String? = when {
        email.isBlank() -> "El email es obligatorio"
        !EMAIL_REGEX.matches(email.trim()) -> "El email no tiene un formato válido"
        else -> null
    }

    fun validarPassword(password: String): String? = when {
        password.isBlank() -> "La contraseña es obligatoria"
        password.length < MIN_PASSWORD -> "La contraseña debe tener al menos $MIN_PASSWORD caracteres"
        else -> null
    }

    fun validarNombre(nombre: String): String? = when {
        nombre.isBlank() -> "El nombre es obligatorio"
        nombre.trim().length < 3 -> "El nombre debe tener al menos 3 caracteres"
        else -> null
    }

    /** Devuelve el PRIMER error del login, o null si es válido. */
    fun validarLogin(email: String, password: String): String? =
        validarEmail(email) ?: if (password.isBlank()) "La contraseña es obligatoria" else null

    /** Devuelve el PRIMER error del registro, o null si es válido. */
    fun validarRegistro(nombre: String, email: String, password: String): String? =
        validarNombre(nombre) ?: validarEmail(email) ?: validarPassword(password)
}
