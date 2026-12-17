package cl.duocuc.rinconsuranalytics.util

/** Campos que pueden mostrar un error en los formularios. */
enum class Campo { NOMBRE, EMAIL, PASSWORD, CONFIRMACION, PASSWORD_ACTUAL, CODIGO }

/**
 * Reglas de los formularios, separadas de la interfaz para poder probarlas.
 * Cada función devuelve el mensaje de error, o null si el dato es válido.
 */
object Validaciones {

    const val MIN_PASSWORD = 6
    const val MAX_PASSWORD = 72
    const val MAX_ACOMPANANTES = 20
    const val MAX_OBSERVACIONES = 500

    private val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private val CODIGO_REGEX = Regex("^[0-9]{6}$")

    fun validarEmail(email: String): String? = when {
        email.isBlank() -> "El email es obligatorio"
        !EMAIL_REGEX.matches(email.trim()) -> "El email no tiene un formato válido"
        else -> null
    }

    fun validarPassword(password: String): String? = when {
        password.isBlank() -> "La contraseña es obligatoria"
        password.length < MIN_PASSWORD -> "La contraseña debe tener al menos $MIN_PASSWORD caracteres"
        password.length > MAX_PASSWORD -> "La contraseña no puede superar $MAX_PASSWORD caracteres"
        else -> null
    }

    fun validarNombre(nombre: String): String? = when {
        nombre.isBlank() -> "El nombre es obligatorio"
        nombre.trim().length < 3 -> "El nombre debe tener al menos 3 caracteres"
        nombre.trim().length > 100 -> "El nombre no puede superar 100 caracteres"
        else -> null
    }

    fun validarConfirmacion(password: String, confirmacion: String): String? =
        if (password != confirmacion) "Las contraseñas no coinciden" else null

    fun validarObservaciones(texto: String): String? =
        if (texto.length > MAX_OBSERVACIONES) "Máximo $MAX_OBSERVACIONES caracteres" else null

    fun login(email: String, password: String): Map<Campo, String> = errores(
        Campo.EMAIL to validarEmail(email),
        Campo.PASSWORD to obligatorio(password, "La contraseña es obligatoria")
    )

    fun registro(nombre: String, email: String, password: String, confirmacion: String) = errores(
        Campo.NOMBRE to validarNombre(nombre),
        Campo.EMAIL to validarEmail(email),
        Campo.PASSWORD to validarPassword(password),
        Campo.CONFIRMACION to validarConfirmacion(password, confirmacion)
    )

    fun restablecer(codigo: String, password: String, confirmacion: String) = errores(
        Campo.CODIGO to if (CODIGO_REGEX.matches(codigo.trim())) null else "El código tiene 6 números",
        Campo.PASSWORD to validarPassword(password),
        Campo.CONFIRMACION to validarConfirmacion(password, confirmacion)
    )

    /** La contraseña nueva es opcional: en blanco significa mantener la actual. */
    fun perfil(nombre: String, email: String, actual: String, nueva: String, confirmacion: String) = errores(
        Campo.NOMBRE to validarNombre(nombre),
        Campo.EMAIL to validarEmail(email),
        Campo.PASSWORD_ACTUAL to obligatorio(actual, "Ingresa tu contraseña actual"),
        Campo.PASSWORD to if (nueva.isEmpty()) null else validarPassword(nueva),
        Campo.CONFIRMACION to validarConfirmacion(nueva, confirmacion)
    )

    /** Al editar un usuario la contraseña puede ir vacía; al crearlo no. */
    fun usuarioAdmin(nombre: String, email: String, password: String, esNuevo: Boolean) = errores(
        Campo.NOMBRE to validarNombre(nombre),
        Campo.EMAIL to validarEmail(email),
        Campo.PASSWORD to if (!esNuevo && password.isEmpty()) null else validarPassword(password)
    )

    private fun obligatorio(valor: String, mensaje: String): String? = if (valor.isBlank()) mensaje else null

    private fun errores(vararg campos: Pair<Campo, String?>): Map<Campo, String> =
        campos.mapNotNull { (campo, error) -> error?.let { campo to it } }.toMap()
}
