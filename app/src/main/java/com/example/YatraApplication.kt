package com.example

import android.app.Application
import android.content.Context
import com.example.core.CrashGuard

/**
 * Installs global crash protection before any Activity, Compose tree, or Firebase
 * component runs so unexpected device-specific failures present a calm recovery screen.
 */
class YatraApplication : Application() {
    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(base)
        CrashGuard.install(this)
    }

    override fun onCreate() {
        super.onCreate()
        CrashGuard.install(this)
    }
}
