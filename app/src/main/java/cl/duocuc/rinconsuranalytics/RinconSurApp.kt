package cl.duocuc.rinconsuranalytics

import android.app.Application
import cl.duocuc.rinconsuranalytics.di.AppContainer

class RinconSurApp : Application() {
    val container by lazy { AppContainer(this) }
}
