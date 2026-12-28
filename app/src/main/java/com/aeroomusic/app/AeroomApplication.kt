package com.aeroomusic.app

import android.app.Application
import com.aeroomusic.provider.ytmusic.YtEngineBootstrap
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class AeroomApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        YtEngineBootstrap.install(this)
    }
}
