package com.stagefinder.app.data.dao

import androidx.room.*
import com.stagefinder.app.data.model.Candidature
import com.stagefinder.app.data.model.CandidatureAvecOffre
import kotlinx.coroutines.flow.Flow

/**
 * DAO pour la table [candidatures].
 * Les lectures retournent des [Flow] pour l'observation réactive depuis les ViewModels.
 */
@Dao
interface CandidatureDao {

    // -------------------------------------------------------------------------
    // Lecture
    // -------------------------------------------------------------------------

    /**
     * Retourne toutes les candidatures avec les informations de l'offre associée,
     * triées par date décroissante (les plus récentes en premier).
     */
    @Transaction
    @Query("SELECT * FROM candidatures ORDER BY date DESC")
    fun getAllCandidaturesAvecOffre(): Flow<List<CandidatureAvecOffre>>

    /** Retourne une candidature précise par son id (sans jointure). */
    @Query("SELECT * FROM candidatures WHERE id = :id LIMIT 1")
    suspend fun getCandidatureById(id: Int): Candidature?

    /**
     * Vérifie si une candidature existe déjà pour l'offre donnée.
     * Retourne null si aucune candidature n'existe pour cet [offreId].
     */
    @Query("SELECT * FROM candidatures WHERE offreId = :offreId LIMIT 1")
    suspend fun getCandidatureByOffreId(offreId: Int): Candidature?

    // -------------------------------------------------------------------------
    // Écriture
    // -------------------------------------------------------------------------

    /**
     * Insère une nouvelle candidature.
     * [OnConflictStrategy.IGNORE] protège contre les doublons
     * (index UNIQUE sur offreId dans la table).
     * Retourne l'id de la ligne insérée, ou -1 en cas de conflit.
     */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCandidature(candidature: Candidature): Long

    /** Met à jour une candidature existante (statut, date, notes). */
    @Update
    suspend fun updateCandidature(candidature: Candidature)

    /** Supprime une candidature par son objet entier. */
    @Delete
    suspend fun deleteCandidature(candidature: Candidature)

    /** Supprime une candidature directement par son identifiant. */
    @Query("DELETE FROM candidatures WHERE id = :id")
    suspend fun deleteCandidatureById(id: Int)
}
