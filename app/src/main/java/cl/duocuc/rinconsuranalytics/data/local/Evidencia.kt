package cl.duocuc.rinconsuranalytics.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Foto de un acceso. Se guarda solo en el teléfono porque puede mostrar personas. */
@Entity(tableName = "evidencias")
data class Evidencia(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val accesoId: Int,
    val ruta: String,
    val timestamp: Long
)
