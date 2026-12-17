package cl.duocuc.rinconsuranalytics.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [MuestraPendiente::class, Evidencia::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun muestraPendienteDao(): MuestraPendienteDao
    abstract fun evidenciaDao(): EvidenciaDao
}
