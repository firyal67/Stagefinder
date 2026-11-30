package com.stagefinder.app.viewmodel

import androidx.lifecycle.*
import com.stagefinder.app.data.model.Offre
import com.stagefinder.app.repository.OffreRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

/**
 * ViewModel de l'écran "Offres".
 *
 * Gère le filtre par domaine et la recherche par mot-clé.
 * Les deux critères sont combinés dans [offres] via [flatMapLatest] :
 * tout changement de filtre ou de mot-clé déclenche une nouvelle requête Room.
 *
 * @param repository Dépôt des offres injecté via [OffresViewModelFactory].
 */
class OffresViewModel(private val repository: OffreRepository) : ViewModel() {

    // -------------------------------------------------------------------------
    // État des filtres (MutableStateFlow pour combiner proprement)
    // -------------------------------------------------------------------------

    /** Domaine actuellement sélectionné. Chaîne vide = « Tous ». */
    private val _domaine = MutableStateFlow("")

    /** Mot-clé de recherche actuel. */
    private val _motCle = MutableStateFlow("")

    // Exposés en lecture seule pour les tests
    val domaine: StateFlow<String> = _domaine.asStateFlow()
    val motCle: StateFlow<String> = _motCle.asStateFlow()

    // -------------------------------------------------------------------------
    // Liste d'offres filtrées (LiveData consommé par le Fragment)
    // -------------------------------------------------------------------------

    /**
     * Combine domaine + motCle et interroge le repository.
     * Converti en LiveData pour une observation simple depuis les Fragments.
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    val offres: LiveData<List<Offre>> = combine(_domaine, _motCle) { domaine, motCle ->
        Pair(domaine, motCle)
    }
        .flatMapLatest { (domaine, motCle) ->
            repository.rechercherOffres(domaine = domaine, motCle = motCle)
        }
        .asLiveData()

    // -------------------------------------------------------------------------
    // Actions publiques
    // -------------------------------------------------------------------------

    /** Met à jour le filtre domaine (passer "" pour "Tous"). */
    fun setDomaine(domaine: String) {
        _domaine.value = domaine
    }

    /** Met à jour le mot-clé de recherche. */
    fun setMotCle(motCle: String) {
        _motCle.value = motCle
    }

    /** Bascule l'état favori d'une offre depuis la liste ou le détail. */
    fun toggleFavori(offre: Offre) {
        viewModelScope.launch {
            repository.toggleFavori(offre)
        }
    }
}

// -----------------------------------------------------------------------------
// Factory
// -----------------------------------------------------------------------------

/**
 * Factory pour instancier [OffresViewModel] avec son repository.
 * Nécessaire car le constructeur prend un paramètre non-trivial.
 */
class OffresViewModelFactory(private val repository: OffreRepository) :
    ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(OffresViewModel::class.java)) {
            return OffresViewModel(repository) as T
        }
        throw IllegalArgumentException("ViewModel inconnu : ${modelClass.name}")
    }
}
