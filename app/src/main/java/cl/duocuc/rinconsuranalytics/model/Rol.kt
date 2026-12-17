package cl.duocuc.rinconsuranalytics.model

/**
 * Permisos de cada tipo de usuario. La app pregunta al rol qué puede hacer
 * (polimorfismo) en vez de comparar ids en cada pantalla.
 * El backend vuelve a validar lo mismo: aquí solo se decide qué mostrar.
 */
sealed class Rol(val id: Int, val nombre: String, val descripcion: String) {

    open val puedeRegistrar: Boolean = false
    open val puedeEliminar: Boolean = false
    open val puedeGestionarUsuarios: Boolean = false

    abstract fun puedeEditar(acceso: Acceso, usuarioId: Long?, ahora: Long = System.currentTimeMillis()): Boolean

    companion object {
        val todos: List<Rol> get() = listOf(Administrador, Operador, Supervisor, Analista)

        /** Un id desconocido recibe el rol con menos permisos. */
        fun desdeId(id: Int): Rol = todos.firstOrNull { it.id == id } ?: Analista
    }
}

/** Consulta indicadores e historial, no modifica nada. */
object Analista : Rol(4, "Analista Comercial", "Consulta indicadores e historial") {
    override fun puedeEditar(acceso: Acceso, usuarioId: Long?, ahora: Long) = false
}

/** Registra muestras y corrige las suyas durante 24 horas. */
object Operador : Rol(2, "Operador Conteo y Muestreo", "Registra muestras y corrige las propias por 24 horas") {
    private const val PLAZO_EDICION_MS = 24 * 60 * 60 * 1000L

    override val puedeRegistrar = true

    override fun puedeEditar(acceso: Acceso, usuarioId: Long?, ahora: Long): Boolean {
        val esPropia = usuarioId != null && acceso.usuarioId == usuarioId
        return esPropia && ahora - (acceso.timestamp ?: 0L) <= PLAZO_EDICION_MS
    }
}

/** Comportamiento común de los roles que mandan sobre todas las muestras. */
sealed class RolConControlTotal(id: Int, nombre: String, descripcion: String) : Rol(id, nombre, descripcion) {
    override val puedeRegistrar = true
    override val puedeEliminar = true
    override fun puedeEditar(acceso: Acceso, usuarioId: Long?, ahora: Long) = true
}

object Supervisor : RolConControlTotal(3, "Supervisor", "Corrige y elimina cualquier muestra")

object Administrador : RolConControlTotal(1, "Administrador", "Control total y gestión de usuarios") {
    override val puedeGestionarUsuarios = true
}
