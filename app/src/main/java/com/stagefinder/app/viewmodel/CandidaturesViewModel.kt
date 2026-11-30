package com.stagefinder.app.viewmodel

import androidx.lifecycle.*
import com.stagefinder.app.data.model.Candidature
import com.stagefinder.app.data.model.CandidatureAvecOffre
import com.stagefinder.app.repository.CandidatureRepository
import kotlinx.coroutines.launch

/**
 * ViewModel de l'onglet "Candidatures".
 *
 * Gère la liste des candidatures et les opérations CRUD déléguées au repository.
 *
 * @param repository Dépôt des candidatures injecté via [CandidaturesViewModelFactory].
 */
class CandidaturesViewModel(private val repository: CandidatureRepository) : ViewModel() {

    /** Liste réactive des candidatures avec leur offre associée. */
    val candidatures: LiveData<List<CandidatureAvecOffre>> =
        repository.getAllCandidaturesAvecOffre().asLiveData()

    // -------------------------------------------------------------------------
    // Résultat de la dernière tentative d'ajout (pour feedback UI)
    // -------------------------------------------------------------------------

    private val _ajoutResultat = MutableLiveData<AjoutResultat>()
    /** Résultat observé par [DetailOffreActivity] après tentative de candidature. */
    val ajoutResultat: LiveData<AjoutResultat> = _ajoutResultat

    // -------------------------------------------------------------------------
    // Actions publiques
    // -------------------------------------------------------------------------

    /**
     * Tente d'ajouter une candidature pour une offre.
     * Émet [AjoutResultat.SUCCES] ou [AjoutResultat.DEJA_EXISTANTE].
     */
    fun ajouterCandidature(offreId: Int) {
        viewModelScope.launch {
            val candidature = Candidature(offreId = offreId)
            val succes = repository.ajouterCandidature(candidature)
            _ajoutResultat.value =
                if (succes) AjoutResultat.SUCCES else AjoutResultat.DEJA_EXISTANTE
        }
    }

    /** Met à jour les champs modifiables d'une candidature existante. */
    fun updateCandidature(candidature: Candidature) {
        viewModelScope.launch {
            repository.updateCandidature(candidature)
        }
    }

    /** Supprime définitivement une candidature. */
    fun supprimerCandidature(id: Int) {
        viewModelScope.launch {
            repository.supprimerCandidature(id)
        }
    }

    /** Réinitialise le résultat d'ajout pour éviter de le rejouer après rotation. */
    fun resetAjoutResultat() {
        _ajoutResultat.value = AjoutResultat.AUCUN
    }

    // -------------------------------------------------------------------------
    // Enum résultat
    // -------------------------------------------------------------------------

    enum class AjoutResultat { AUCUN, SUCCES, DEJA_EXISTANTE }
}

// -----------------------------------------------------------------------------
// Factory
// -----------------------------------------------------------------------------

class CandidaturesViewModelFactory(private val repository: CandidatureRepository) :
    ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CandidaturesViewModel::class.java)) {
            return CandidaturesViewModel(repository) as T
        }
        throw IllegalArgumentException("ViewModel inconnu : ${modelClass.name}")
    }
}
