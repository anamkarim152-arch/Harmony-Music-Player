package com.example.data

import android.content.Context
import com.example.data.db.HarmonyDatabase

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    val database: HarmonyDatabase = HarmonyDatabase.getInstance(appContext)
    val mediaStoreScanner: MediaStoreScanner = MediaStoreScanner(appContext)
    val musicRepository: MusicRepository = MusicRepository(database.harmonyDao(), mediaStoreScanner)
    val preferencesRepository: PreferencesRepository = PreferencesRepository(appContext)
}
