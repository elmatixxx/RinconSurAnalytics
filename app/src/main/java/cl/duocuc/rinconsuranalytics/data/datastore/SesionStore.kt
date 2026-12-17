package cl.duocuc.rinconsuranalytics.data.datastore

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import cl.duocuc.rinconsuranalytics.model.Sesion
import cl.duocuc.rinconsuranalytics.model.Usuario
import kotlinx.coroutines.flow.first

/** Sesión del usuario. Es interfaz para poder probar los ViewModel sin Android. */
interface SesionStore {
    /** Token en uso. Es null hasta que el usuario entra con contraseña o huella. */
    val token: String?

    suspend fun leerGuardada(): Sesion?
    suspend fun abrir(sesion: Sesion)
    suspend fun cerrar()
}

private val Context.dataStore by preferencesDataStore(name = "sesion")

class SesionDataStore(private val context: Context) : SesionStore {

    @Volatile
    override var token: String? = null
        private set

    override suspend fun leerGuardada(): Sesion? {
        val p = context.dataStore.data.first()
        val token = p[TOKEN] ?: return null
        val usuario = Usuario(
            id = p[ID],
            nombre = p[NOMBRE].orEmpty(),
            email = p[EMAIL].orEmpty(),
            tipoUsuarioId = p[ROL] ?: return null
        )
        return Sesion(token, usuario)
    }

    override suspend fun abrir(sesion: Sesion) {
        token = sesion.token
        context.dataStore.edit { p ->
            p[TOKEN] = sesion.token
            sesion.usuario.id?.let { p[ID] = it }
            p[NOMBRE] = sesion.usuario.nombre
            p[EMAIL] = sesion.usuario.email
            p[ROL] = sesion.usuario.tipoUsuarioId
        }
    }

    override suspend fun cerrar() {
        token = null
        context.dataStore.edit { it.clear() }
    }

    private companion object {
        val TOKEN = stringPreferencesKey("token")
        val ID = longPreferencesKey("id")
        val NOMBRE = stringPreferencesKey("nombre")
        val EMAIL = stringPreferencesKey("email")
        val ROL = intPreferencesKey("rol")
    }
}
