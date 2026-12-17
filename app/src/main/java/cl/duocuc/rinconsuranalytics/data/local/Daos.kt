package cl.duocuc.rinconsuranalytics.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MuestraPendienteDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(muestra: MuestraPendiente)

    @Query("SELECT * FROM muestras_pendientes WHERE usuarioId = :usuarioId ORDER BY timestamp DESC")
    fun observar(usuarioId: Long): Flow<List<MuestraPendiente>>

    @Query("SELECT * FROM muestras_pendientes WHERE usuarioId = :usuarioId ORDER BY timestamp")
    suspend fun listar(usuarioId: Long): List<MuestraPendiente>

    @Update
    suspend fun actualizar(muestra: MuestraPendiente)

    @Delete
    suspend fun eliminar(muestra: MuestraPendiente)
}

@Dao
interface EvidenciaDao {
    @Insert
    suspend fun insertar(evidencia: Evidencia)

    @Query("SELECT * FROM evidencias WHERE accesoId = :accesoId ORDER BY timestamp DESC")
    fun observar(accesoId: Int): Flow<List<Evidencia>>

    @Delete
    suspend fun eliminar(evidencia: Evidencia)
}
