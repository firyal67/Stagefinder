package com.stagefinder.app.data.model

/**
 * Profil de l'étudiant.
 * Stocké dans SharedPreferences (pas besoin de Room pour un seul objet).
 *
 * @param nom         Nom complet de l'étudiant.
 * @param formation   Intitulé de la formation (ex. "Master Informatique").
 * @param ecole       Nom de l'école ou université.
 * @param email       Adresse e-mail de contact.
 * @param telephone   Numéro de téléphone (optionnel).
 * @param lienCv      URL du CV en ligne (Google Drive, LinkedIn, etc.).
 * @param niveauEtude Niveau d'études (ex. "Bac+3", "Bac+5").
 */
data class Profil(
    val nom: String = "",
    val formation: String = "",
    val ecole: String = "",
    val email: String = "",
    val telephone: String = "",
    val lienCv: String = "",
    val niveauEtude: String = ""
)
