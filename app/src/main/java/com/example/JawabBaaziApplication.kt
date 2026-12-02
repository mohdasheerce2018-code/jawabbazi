package com.example

import android.app.Application
import com.example.audio.SoundEngine
import com.example.audio.VoiceAnnouncer
import com.example.data.local.AppPreferences
import com.example.data.local.JawabBaaziDatabase
import com.example.data.repository.JawabBaaziRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AppContainer(application: Application) {
    private val database: JawabBaaziDatabase = JawabBaaziDatabase.getInstance(application)
    private val preferences: AppPreferences = AppPreferences(application)
    val repository: JawabBaaziRepository = JawabBaaziRepository(database.dao(), preferences)
    val soundEngine: SoundEngine = SoundEngine()
    val voiceAnnouncer: VoiceAnnouncer = VoiceAnnouncer(application)

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    init {
        appScope.launch {
            repository.ensureSeeded()
        }
        appScope.launch {
            repository.userSettings.collect { settings ->
                soundEngine.isMuted = settings.isMuted
                voiceAnnouncer.isEnabled = settings.isVoiceAnnouncerEnabled
            }
        }
    }

    fun release() {
        soundEngine.release()
        voiceAnnouncer.shutdown()
    }
}

class JawabBaaziApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }

    override fun onTerminate() {
        super.onTerminate()
        container.release()
    }
}
