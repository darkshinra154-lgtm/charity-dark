package com.example.whatsapp

import android.app.Application
import com.example.whatsapp.util.CrashReporter
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class WhatsAppCloneApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        CrashReporter.install(this)
    }
}