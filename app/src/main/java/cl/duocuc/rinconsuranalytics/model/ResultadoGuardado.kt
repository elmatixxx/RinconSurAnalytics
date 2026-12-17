package cl.duocuc.rinconsuranalytics.model

/** Una muestra puede quedar en el servidor o, si no hay conexión, esperando en el teléfono. */
sealed interface ResultadoGuardado {
    data class EnServidor(val acceso: Acceso) : ResultadoGuardado
    object EnDispositivo : ResultadoGuardado
}
