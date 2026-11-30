package com.stagefinder.app.repository

import com.stagefinder.app.data.dao.CandidatureDao
import com.stagefinder.app.data.model.Candidature
import com.stagefinder.app.data.model.CandidatureAvecOffre
import kotlinx.coroutines.flow.Flow

/**
 * Repository pour les candidatures.
 *
 * @param candidatureDao DAO injecté depuis [AppDatabase].
 */
class CandidatureRepository(private val candidatureDao: CandidatureDao) {

    // -------------------------------------------------------------------------
    // Lecture
    // -------------------------------------------------------------------------

    /** Toutes les candidatures avec les informations de l'offre associée. */
    fun getAllCandidaturesAvecOffre(): Flow<List<CandidatureAvecOffre>> =
        candidatureDao.getAllCandidaturesAvecOffre()

    /** Candidature unique par son identifiant. */
    suspend fun getCandidatureById(id: Int): Candidature? =
        candidatureDao.getCandidatureById(id)

    /**
     * Vérifie si une candidature existe déjà pour l'offre donnée.
     * @return La candidature existante, ou null si aucune n'est trouvée.
     */
    suspend fun getCandidatureByOffreId(offreId: Int): Candidature? =
        candidatureDao.getCandidatureByOffreId(offreId)

    // -------------------------------------------------------------------------
    // Écriture
    // -------------------------------------------------------------------------

    /**
     * Crée une nouvelle candidature pour une offre, sauf si une candidature
     * existe déjà pour cette offre (contrainte d'unicité).
     *
     * @return true si la candidature a été créée, false si elle existait déjà.
     */
    suspend fun ajouterCandidature(candidature: Candidature): Boolean {
        val existante = candidatureDao.getCandidatureByOffreId(candidature.offreId)
        if (existante != null) return false
        val rowId = candidatureDao.insertCandidature(candidature)
        return rowId != -1L
    }

    /** Met à jour le statut, la date et les notes d'une candidature. */
    suspend fun updateCandidature(candidature: Candidature) {
        candidatureDao.updateCandidature(candidature)
    }

    /** Supprime définitivement une candidature par son identifiant. */
    suspend fun supprimerCandidature(id: Int) {
        candidatureDao.deleteCandidatureById(id)
    }
}
