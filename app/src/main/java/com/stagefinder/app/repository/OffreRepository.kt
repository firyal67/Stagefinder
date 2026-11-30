package com.stagefinder.app.repository

import com.stagefinder.app.data.dao.OffreDao
import com.stagefinder.app.data.model.Offre
import kotlinx.coroutines.flow.Flow

/**
 * Repository pour les offres de stage.
 *
 * Couche intermédiaire entre les ViewModels et le DAO Room.
 * Centralise la logique d'accès aux données et facilite les tests unitaires.
 *
 * @param offreDao DAO injecté depuis [AppDatabase].
 */
class OffreRepository(private val offreDao: OffreDao) {

    // -------------------------------------------------------------------------
    // Lecture
    // -------------------------------------------------------------------------

    /** Toutes les offres sans filtre. */
    fun getAllOffres(): Flow<List<Offre>> = offreDao.getAllOffres()

    /**
     * Offres filtrées par domaine et/ou mot-clé.
     *
     * @param domaine Domaine sélectionné, ou chaîne vide pour « Tous ».
     * @param motCle  Texte de recherche, ou chaîne vide pour aucun filtre.
     */
    fun rechercherOffres(domaine: String, motCle: String): Flow<List<Offre>> =
        offreDao.rechercherOffres(domaine = domaine, motCle = motCle)

    /** Offres marquées comme favoris. */
    fun getFavoris(): Flow<List<Offre>> = offreDao.getFavoris()

    /** Offre unique par son identifiant (suspend car appelé ponctuellement). */
    suspend fun getOffreById(id: Int): Offre? = offreDao.getOffreById(id)

    // -------------------------------------------------------------------------
    // Écriture
    // -------------------------------------------------------------------------

    /**
     * Bascule l'état favori d'une offre.
     * @param offre Offre dont on veut inverser [Offre.estFavori].
     */
    suspend fun toggleFavori(offre: Offre) {
        offreDao.updateFavori(id = offre.id, estFavori = !offre.estFavori)
    }
}
