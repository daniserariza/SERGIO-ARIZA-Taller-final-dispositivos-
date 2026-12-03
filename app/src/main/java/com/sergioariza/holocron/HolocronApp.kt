package com.sergioariza.holocron

import android.app.Application
import com.sergioariza.holocron.di.AppContainer

// se crea una sola vez cuando arranca la app y guarda el contenedor de dependencias
// esta registrada en el manifest con android:name=".HolocronApp"
class HolocronApp : Application() {
    val container = AppContainer()
}
