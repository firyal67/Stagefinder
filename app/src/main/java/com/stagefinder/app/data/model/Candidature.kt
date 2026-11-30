package com.stagefinder.app.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Statuts possibles d'une candidature.
 * L'ordre de déclaration correspond à la progression logique.
 */
enum class StatutCandidature(val libelle: String) {
    A_ENVOYER("À envoyer"),
    ENVOYEE("Envoyée"),
    ENTRETIEN("Entretien"),
    ACCEPTEE("Acceptée"),
    REFUSEE("Refusée")
}

/**
 * Entité Room représentant le suivi d'une candidature.
 *
 * La contrainte UNIQUE sur [offreId] empêche de créer deux candidatures
 * pour la même offre (exigence fonctionnelle F7).
 *
 * @param id      Identifiant unique généré automatiquement.
 * @param offreId Clé étrangère vers l'offre concernée.
 * @param statut  Statut courant de la candidature.
 * @param date    Date associée à la candidature (format ISO 8601 : "YYYY-MM-DD").
 * @param notes   Notes libres de l'étudiant.
 */
@Entity(
    tableName = "candidatures",
    foreignKeys = [
        ForeignKey(
            entity = Offre::class,
            parentColumns = ["id"],
            childColumns = ["offreId"],
            onDelete = ForeignKey.CASCADE   // Suppression en cascade si l'offre est retirée
        )
    ],
    indices = [
        Index(value = ["offreId"], unique = true)   // Une seule candidature par offre
    ]
)
data class Candidature(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val offreId: Int,
    val statut: StatutCandidature = StatutCandidature.A_ENVOYER,
    val date: String = "",      // "YYYY-MM-DD" ou vide si non renseigné
    val notes: String = ""
)
