package cl.duocuc.rinconsuranalytics.viewmodel

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.rules.TestWatcher
import org.junit.runner.Description

/**
 * Regla JUnit: reemplaza Dispatchers.Main (que solo existe en un celular) por un
 * dispatcher de prueba. Sin esto, viewModelScope.launch falla en la JVM.
 * UnconfinedTestDispatcher ejecuta las corrutinas de inmediato, así el estado
 * del ViewModel ya está actualizado cuando el test hace sus asserts.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    private val dispatcher: TestDispatcher = UnconfinedTestDispatcher()
) : TestWatcher() {

    override fun starting(description: Description) {
        Dispatchers.setMain(dispatcher)
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}
