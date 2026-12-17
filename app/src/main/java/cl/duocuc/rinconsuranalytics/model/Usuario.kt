package cl.duocuc.rinconsuranalytics.model

/** Usuario tal como lo devuelve ms-usuarios (nunca incluye la contraseña). */
data class Usuario(
    val id: Long? = null,
    val nombre: String,
    val email: String,
    val tipoUsuarioId: Int = 2,
    val fechaRegistro: Long? = null
) {
    val rol: Rol get() = Rol.desdeId(tipoUsuarioId)
}

/** Lo que se guarda en el dispositivo para no pedir la contraseña cada vez. */
data class Sesion(val token: String, val usuario: Usuario)

data class LoginRequest(val email: String, val password: String)

data class LoginResponse(val token: String, val usuario: Usuario)

data class RegistroRequest(val nombre: String, val email: String, val password: String)

data class PerfilRequest(
    val nombre: String,
    val email: String,
    val passwordActual: String,
    val passwordNueva: String? = null
)

data class RecuperarRequest(val email: String)

data class RestablecerRequest(val email: String, val codigo: String, val passwordNueva: String)

data class UsuarioAdminRequest(
    val nombre: String,
    val email: String,
    val password: String?,
    val tipoUsuarioId: Int
)
