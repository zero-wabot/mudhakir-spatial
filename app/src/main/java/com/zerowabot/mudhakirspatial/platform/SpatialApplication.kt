package com.zerowabot.mudhakirspatial.platform

import android.app.Application
import com.pico.spatial.ui.foundation.dsl.launch
import com.zerowabot.mudhakirspatial.mainApp

class SpatialApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        launch(::mainApp)
    }
}
