package dev.section.perde

import android.app.Application
import android.content.pm.ApplicationInfo
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import timber.log.Timber

class PerdeApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        val debuggable = applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0
        if (debuggable) Timber.plant(Timber.DebugTree())
        startKoin {
            androidContext(this@PerdeApplication)
            modules(phoneEntry)
        }
    }
}
