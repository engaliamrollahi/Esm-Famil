package com.example

import android.app.Application
import com.google.android.gms.games.PlayGamesSdk

class EsmFamilApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        runCatching {
            PlayGamesSdk.initialize(this)
        }
    }
}
