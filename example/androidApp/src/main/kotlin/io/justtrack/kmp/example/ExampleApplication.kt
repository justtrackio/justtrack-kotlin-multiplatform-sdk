package io.justtrack.kmp.example

import android.app.Application
import android.os.StrictMode

internal class ExampleApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Logs disk and network access on the main thread, also the SDK's.
        StrictMode.setThreadPolicy(StrictMode.ThreadPolicy.Builder().detectAll().penaltyLog().build())
        StrictMode.setVmPolicy(StrictMode.VmPolicy.Builder().detectAll().penaltyLog().build())
        initializeSdk(this)
    }
}
