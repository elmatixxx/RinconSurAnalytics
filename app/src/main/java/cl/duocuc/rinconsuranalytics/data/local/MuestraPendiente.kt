package cl.duocuc.rinconsuranalytics.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import cl.duocuc.rinconsuranalytics.model.Acceso

/** Muestra tomada sin conexión. Vive en el teléfono hasta que el servidor la confirma. */
@Entity(tableName = "muestras_pendientes")
data class MuestraPendiente(
    @PrimaryKey val codigoCliente: String,
    val usuarioId: Long,
    val accesoId: Int,
    val esIngreso: Boolean,
    val esComprador: Boolean,
    val rangoEtario: String?,
    val genero: String?,
    val numeroAcompanantes: Int,
    val observaciones: String?,
    val timestamp: Long,
    val ultimoError: String? = null
) {
    fun aAcceso() = Acceso(
        accesoId = accesoId,
        esIngreso = esIngreso,
        esComprador = esComprador,
        rangoEtario = rangoEtario,
        genero = genero,
        numeroAcompanantes = numeroAcompanantes,
        observaciones = observaciones,
        timestamp = timestamp,
        codigoCliente = codigoCliente
    )
}
