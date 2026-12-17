package cl.duocuc.rinconsuranalytics.repository

import cl.duocuc.rinconsuranalytics.data.remote.UsuariosApi
import cl.duocuc.rinconsuranalytics.model.HealthResponse
import cl.duocuc.rinconsuranalytics.model.LoginRequest
import cl.duocuc.rinconsuranalytics.model.PerfilRequest
import cl.duocuc.rinconsuranalytics.model.RecuperarRequest
import cl.duocuc.rinconsuranalytics.model.RegistroRequest
import cl.duocuc.rinconsuranalytics.model.RestablecerRequest
import cl.duocuc.rinconsuranalytics.model.Sesion
import cl.duocuc.rinconsuranalytics.model.Usuario
import cl.duocuc.rinconsuranalytics.model.UsuarioAdminRequest

interface UsuariosRepository {
    suspend fun login(email: String, password: String): Result<Sesion>
    suspend fun registrar(nombre: String, email: String, password: String): Result<Sesion>
    suspend fun pedirCodigo(email: String): Result<Unit>
    suspend fun restablecer(email: String, codigo: String, passwordNueva: String): Result<Unit>
    suspend fun miPerfil(): Result<Usuario>
    suspend fun actualizarPerfil(request: PerfilRequest): Result<Usuario>
    suspend fun listar(): Result<List<Usuario>>
    /** Crea si [id] es null, edita en caso contrario. */
    suspend fun guardar(id: Long?, request: UsuarioAdminRequest): Result<Usuario>
    suspend fun eliminar(id: Long): Result<Unit>
    suspend fun health(): Result<HealthResponse>
}

class UsuariosRepositoryImpl(private val api: UsuariosApi) : BaseRepository(), UsuariosRepository {

    override suspend fun login(email: String, password: String) =
        llamar { api.login(LoginRequest(email.trim(), password)) }.map { Sesion(it.token, it.usuario) }

    override suspend fun registrar(nombre: String, email: String, password: String) =
        llamar { api.registrar(RegistroRequest(nombre.trim(), email.trim(), password)) }
            .map { Sesion(it.token, it.usuario) }

    override suspend fun pedirCodigo(email: String) =
        llamarSinRespuesta { api.recuperar(RecuperarRequest(email.trim())) }

    override suspend fun restablecer(email: String, codigo: String, passwordNueva: String) =
        llamarSinRespuesta { api.restablecer(RestablecerRequest(email.trim(), codigo.trim(), passwordNueva)) }

    override suspend fun miPerfil() = llamar { api.miPerfil() }

    override suspend fun actualizarPerfil(request: PerfilRequest) = llamar { api.actualizarPerfil(request) }

    override suspend fun listar() = llamar { api.listar() }

    override suspend fun guardar(id: Long?, request: UsuarioAdminRequest) =
        llamar { if (id == null) api.crear(request) else api.editar(id, request) }

    override suspend fun eliminar(id: Long) = llamarSinRespuesta { api.eliminar(id) }

    override suspend fun health() = llamar { api.health() }
}
