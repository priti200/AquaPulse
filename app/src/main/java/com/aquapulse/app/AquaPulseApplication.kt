package com.aquapulse.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class AquaPulseApplication : Application() {
    override fun onCreate() {
        super.onCreate()
    }
}

