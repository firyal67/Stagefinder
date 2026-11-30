package com.stagefinder.app.viewmodel

import androidx.lifecycle.*
import com.stagefinder.app.data.model.Offre
import com.stagefinder.app.repository.OffreRepository
import kotlinx.coroutines.launch

/**
 * ViewModel de l'onglet "Favoris".
 *
 * Expose la liste des offres marquées comme favoris et permet de les retirer.
 *
 * @param repository Dépôt des offres injecté via [FavorisViewModelFactory].
 */
class FavorisViewModel(private val repository: OffreRepository) : ViewModel() {

    /** Liste réactive des offres favorites, observée par [FavorisFragment]. */
    val favoris: LiveData<List<Offre>> = repository.getFavoris().asLiveData()

    /**
     * Retire une offre des favoris.
     * Délègue à [OffreRepository.toggleFavori] qui inverse le booléen [Offre.estFavori].
     */
    fun retirerDesFavoris(offre: Offre) {
        viewModelScope.launch {
            repository.toggleFavori(offre)
        }
    }
}

// -----------------------------------------------------------------------------
// Factory
// -----------------------------------------------------------------------------

class FavorisViewModelFactory(private val repository: OffreRepository) :
    ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FavorisViewModel::class.java)) {
            return FavorisViewModel(repository) as T
        }
        throw IllegalArgumentException("ViewModel inconnu : ${modelClass.name}")
    }
}
