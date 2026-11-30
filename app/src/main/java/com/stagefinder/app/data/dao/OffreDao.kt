package com.stagefinder.app.data.dao

import androidx.room.*
import com.stagefinder.app.data.model.Offre
import kotlinx.coroutines.flow.Flow

/**
 * DAO pour la table [offres].
 * Toutes les requêtes de lecture retournent un [Flow] afin que les
 * ViewModels observent automatiquement les changements via LiveData.
 */
@Dao
interface OffreDao {

    // -------------------------------------------------------------------------
    // Lecture
    // -------------------------------------------------------------------------

    /** Retourne toutes les offres triées par titre croissant. */
    @Query("SELECT * FROM offres ORDER BY titre ASC")
    fun getAllOffres(): Flow<List<Offre>>

    /**
     * Retourne les offres dont le domaine correspond exactement au filtre.
     * Si [domaine] est vide ou null, retourne toutes les offres.
     */
    @Query(
        """
        SELECT * FROM offres
        WHERE (:domaine = '' OR domaine = :domaine)
        ORDER BY titre ASC
        """
    )
    fun getOffresByDomaine(domaine: String): Flow<List<Offre>>

    /**
     * Recherche par mot-clé dans le titre ou le nom de l'entreprise,
     * en combinant éventuellement avec un filtre de domaine.
     */
    @Query(
        """
        SELECT * FROM offres
        WHERE (:domaine = '' OR domaine = :domaine)
          AND (titre LIKE '%' || :motCle || '%'
               OR entreprise LIKE '%' || :motCle || '%')
        ORDER BY titre ASC
        """
    )
    fun rechercherOffres(domaine: String, motCle: String): Flow<List<Offre>>

    /** Retourne uniquement les offres marquées comme favoris. */
    @Query("SELECT * FROM offres WHERE estFavori = 1 ORDER BY titre ASC")
    fun getFavoris(): Flow<List<Offre>>

    /** Retourne une offre précise par son identifiant. */
    @Query("SELECT * FROM offres WHERE id = :id LIMIT 1")
    suspend fun getOffreById(id: Int): Offre?

    // -------------------------------------------------------------------------
    // Écriture
    // -------------------------------------------------------------------------

    /**
     * Insère une ou plusieurs offres.
     * [OnConflictStrategy.IGNORE] évite les doublons lors du pré-remplissage.
     */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertOffres(vararg offres: Offre)

    /** Met à jour une offre existante (utilisé pour basculer estFavori). */
    @Update
    suspend fun updateOffre(offre: Offre)

    /** Bascule l'état favori d'une offre directement par son id. */
    @Query("UPDATE offres SET estFavori = :estFavori WHERE id = :id")
    suspend fun updateFavori(id: Int, estFavori: Boolean)

    /** Supprime une offre (cascade sur les candidatures associées). */
    @Delete
    suspend fun deleteOffre(offre: Offre)
}
