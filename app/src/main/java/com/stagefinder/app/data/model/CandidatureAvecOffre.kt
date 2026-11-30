package com.stagefinder.app.data.model

import androidx.room.Embedded
import androidx.room.Relation

/**
 * Objet de jointure Room : une candidature enrichie avec les informations
 * de l'offre associée. Utilisé dans les listes de candidatures pour afficher
 * le titre et l'entreprise sans requête supplémentaire.
 */
data class CandidatureAvecOffre(
    @Embedded val candidature: Candidature,
    @Relation(
        parentColumn = "offreId",
        entityColumn = "id"
    )
    val offre: Offre
)
