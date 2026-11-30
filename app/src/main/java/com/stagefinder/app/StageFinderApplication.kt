package com.stagefinder.app

import android.app.Application
import com.stagefinder.app.data.database.AppDatabase

/**
 * Classe Application : point d'entrée global.
 * Instancie la base de données Room en singleton au démarrage.
 */
class StageFinderApplication : Application() {

    /** Instance unique de la base de données Room, accessible depuis toute l'appli. */
    val database: AppDatabase by lazy {
        AppDatabase.getInstance(this)
    }
}
