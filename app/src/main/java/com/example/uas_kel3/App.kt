package com.example.uas_kel3

import android.app.Application
import com.example.uas_kel3.data.SessionManager

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        SessionManager.init(this)
    }
}
