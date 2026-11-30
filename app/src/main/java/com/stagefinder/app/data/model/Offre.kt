package com.stagefinder.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entité Room représentant une offre de stage.
 *
 * @param id         Identifiant unique généré automatiquement.
 * @param titre      Intitulé du poste proposé.
 * @param entreprise Nom de l'entreprise qui propose le stage.
 * @param ville      Ville où se déroule le stage.
 * @param domaine    Domaine métier (ex. Informatique, Marketing…).
 * @param duree      Durée du stage (ex. "3 mois", "6 mois").
 * @param description Description complète de la mission.
 * @param estFavori  Indique si l'offre est enregistrée en favori.
 */
@Entity(tableName = "offres")
data class Offre(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val titre: String,
    val entreprise: String,
    val ville: String,
    val domaine: String,
    val duree: String,
    val description: String,
    val estFavori: Boolean = false
)
