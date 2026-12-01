package com.aetheraudio.player

import android.app.Application
import com.aetheraudio.player.data.local.AetherDatabase
import com.aetheraudio.player.data.local.PreferencesRepository
import com.aetheraudio.player.data.scanner.AudioScanner

class AetherApp : Application() {

    lateinit var database: AetherDatabase
        private set

    lateinit var preferencesRepository: PreferencesRepository
        private set

    lateinit var audioScanner: AudioScanner
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this
        database = AetherDatabase.getInstance(this)
        preferencesRepository = PreferencesRepository(this)
        audioScanner = AudioScanner(this)
    }

    companion object {
        lateinit var instance: AetherApp
            private set
    }
}
