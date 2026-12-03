/**
 * ===================================================================================
 * CLASE MODEL: Usuario
 * ===================================================================================
 * DESCRIPCIÓN Y FUNCIÓN EN EL PROYECTO:
 * Operador de la app. Se envía al backend al crear una cuenta (POST /api/usuarios)
 * y se recibe como respuesta del login (POST /api/usuarios/login).
 * El backend nunca devuelve la contraseña, por eso `password` es opcional.
 * ===================================================================================
 */
package cl.duocuc.rinconsuranalytics.model

data class Usuario(
    val id: Long? = null,
    val nombre: String,
    val email: String,
    val password: String? = null,
    val tipoUsuarioId: Int? = null,     // 1 Admin, 2 Operador, 3 Supervisor
    val fechaRegistro: Long? = null
)

/** Cuerpo del login: { "email": "...", "password": "..." } */
data class LoginRequest(
    val email: String,
    val password: String
)
