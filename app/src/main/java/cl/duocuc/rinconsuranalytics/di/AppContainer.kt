package cl.duocuc.rinconsuranalytics.di

import android.content.Context
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.room.Room
import cl.duocuc.rinconsuranalytics.data.datastore.SesionDataStore
import cl.duocuc.rinconsuranalytics.data.local.AppDatabase
import cl.duocuc.rinconsuranalytics.data.remote.RetrofitClient
import cl.duocuc.rinconsuranalytics.repository.AccesosRepositoryImpl
import cl.duocuc.rinconsuranalytics.repository.ClimaRepositoryImpl
import cl.duocuc.rinconsuranalytics.repository.EvidenciasRepositoryImpl
import cl.duocuc.rinconsuranalytics.repository.UsuariosRepositoryImpl
import cl.duocuc.rinconsuranalytics.viewmodel.AnaliticaViewModel
import cl.duocuc.rinconsuranalytics.viewmodel.AuthViewModel
import cl.duocuc.rinconsuranalytics.viewmodel.ClimaViewModel
import cl.duocuc.rinconsuranalytics.viewmodel.ConexionViewModel
import cl.duocuc.rinconsuranalytics.viewmodel.EvidenciasViewModel
import cl.duocuc.rinconsuranalytics.viewmodel.RegisterViewModel
import cl.duocuc.rinconsuranalytics.viewmodel.UsuariosViewModel

/** Crea una sola vez las dependencias y las entrega a los ViewModel. */
class AppContainer(context: Context) {

    private val sesionStore = SesionDataStore(context)
    private val retrofit = RetrofitClient { sesionStore.token }
    private val db = Room.databaseBuilder(context, AppDatabase::class.java, "rinconsur.db").build()

    private val usuariosRepository = UsuariosRepositoryImpl(retrofit.usuarios)
    private val accesosRepository = AccesosRepositoryImpl(retrofit.accesos, db.muestraPendienteDao())
    private val climaRepository = ClimaRepositoryImpl(retrofit.clima)
    private val evidenciasRepository = EvidenciasRepositoryImpl(db.evidenciaDao())

    val viewModelFactory = viewModelFactory {
        initializer { AuthViewModel(usuariosRepository, sesionStore) }
        initializer { RegisterViewModel(accesosRepository) }
        initializer { AnaliticaViewModel(accesosRepository) }
        initializer { UsuariosViewModel(usuariosRepository) }
        initializer { ConexionViewModel(accesosRepository, usuariosRepository) }
        initializer { EvidenciasViewModel(evidenciasRepository) }
        initializer { ClimaViewModel(climaRepository) }
    }
}
