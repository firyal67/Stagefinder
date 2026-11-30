package com.stagefinder.app.repository

import android.content.Context
import android.content.SharedPreferences
import com.stagefinder.app.data.model.Profil

/**
 * Repository pour le profil étudiant.
 * Utilise SharedPreferences pour persister les données localement.
 */
class ProfilRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("profil_etudiant", Context.MODE_PRIVATE)

    /** Charge le profil depuis SharedPreferences. */
    fun getProfil(): Profil = Profil(
        nom         = prefs.getString(KEY_NOM, "") ?: "",
        formation   = prefs.getString(KEY_FORMATION, "") ?: "",
        ecole       = prefs.getString(KEY_ECOLE, "") ?: "",
        email       = prefs.getString(KEY_EMAIL, "") ?: "",
        telephone   = prefs.getString(KEY_TELEPHONE, "") ?: "",
        lienCv      = prefs.getString(KEY_LIEN_CV, "") ?: "",
        niveauEtude = prefs.getString(KEY_NIVEAU, "") ?: ""
    )

    /** Sauvegarde le profil dans SharedPreferences. */
    fun saveProfil(profil: Profil) {
        prefs.edit()
            .putString(KEY_NOM,        profil.nom)
            .putString(KEY_FORMATION,  profil.formation)
            .putString(KEY_ECOLE,      profil.ecole)
            .putString(KEY_EMAIL,      profil.email)
            .putString(KEY_TELEPHONE,  profil.telephone)
            .putString(KEY_LIEN_CV,    profil.lienCv)
            .putString(KEY_NIVEAU,     profil.niveauEtude)
            .apply()
    }

    companion object {
        private const val KEY_NOM        = "nom"
        private const val KEY_FORMATION  = "formation"
        private const val KEY_ECOLE      = "ecole"
        private const val KEY_EMAIL      = "email"
        private const val KEY_TELEPHONE  = "telephone"
        private const val KEY_LIEN_CV    = "lien_cv"
        private const val KEY_NIVEAU     = "niveau_etude"
    }
}
