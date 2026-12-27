package com.northfield.podmark

import android.app.Application
import com.google.firebase.FirebaseApp

class PodMarkApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        runCatching {
            if (FirebaseApp.getApps(this).isEmpty()) {
                FirebaseApp.initializeApp(this)
            }
        }
    }
}
