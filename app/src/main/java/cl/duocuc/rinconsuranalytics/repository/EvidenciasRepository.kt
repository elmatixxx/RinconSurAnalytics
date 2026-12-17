package cl.duocuc.rinconsuranalytics.repository

import cl.duocuc.rinconsuranalytics.data.local.Evidencia
import cl.duocuc.rinconsuranalytics.data.local.EvidenciaDao
import kotlinx.coroutines.flow.Flow
import java.io.File

/** Fotos de evidencia: el archivo va en el almacenamiento privado y su registro en Room. */
interface EvidenciasRepository {
    fun observar(accesoId: Int): Flow<List<Evidencia>>
    suspend fun agregar(accesoId: Int, ruta: String)
    suspend fun eliminar(evidencia: Evidencia)
}

class EvidenciasRepositoryImpl(private val dao: EvidenciaDao) : EvidenciasRepository {

    override fun observar(accesoId: Int) = dao.observar(accesoId)

    override suspend fun agregar(accesoId: Int, ruta: String) =
        dao.insertar(Evidencia(accesoId = accesoId, ruta = ruta, timestamp = System.currentTimeMillis()))

    override suspend fun eliminar(evidencia: Evidencia) {
        File(evidencia.ruta).delete()
        dao.eliminar(evidencia)
    }
}
