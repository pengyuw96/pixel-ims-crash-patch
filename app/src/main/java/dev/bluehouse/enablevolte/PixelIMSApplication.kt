package dev.bluehouse.enablevolte

import android.app.Application

class PixelIMSApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        ConfigReapplier.install(this)
    }
}
