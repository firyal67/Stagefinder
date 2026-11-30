package com.stagefinder.app.viewmodel

import androidx.lifecycle.*
import com.stagefinder.app.data.model.Offre
import com.stagefinder.app.repository.OffreRepository
import kotlinx.coroutines.launch

/**
 * ViewModel de l'écran détail d'une offre.
 *
 * Charge l'offre par son identifiant et expose son état favori en temps réel.
 *
 * @param repository Dépôt des offres.
 */
class DetailOffreViewModel(private val repository: OffreRepository) : ViewModel() {

    private val _offre = MutableLiveData<Offre?>()
    /** Offre chargée depuis la base, observée par [DetailOffreActivity]. */
    val offre: LiveData<Offre?> = _offre

    /**
     * Charge l'offre correspondant à [offreId] depuis la base.
     * Appelé à la création de l'activité.
     */
    fun chargerOffre(offreId: Int) {
        viewModelScope.launch {
            _offre.value = repository.getOffreById(offreId)
        }
    }

    /** Bascule l'état favori de l'offre actuellement affichée. */
    fun toggleFavori() {
        val current = _offre.value ?: return
        viewModelScope.launch {
            repository.toggleFavori(current)
            // Recharge l'offre pour refléter le nouveau statut favori dans l'UI
            _offre.value = repository.getOffreById(current.id)
        }
    }
}

// -----------------------------------------------------------------------------
// Factory
// -----------------------------------------------------------------------------

class DetailOffreViewModelFactory(private val repository: OffreRepository) :
    ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DetailOffreViewModel::class.java)) {
            return DetailOffreViewModel(repository) as T
        }
        throw IllegalArgumentException("ViewModel inconnu : ${modelClass.name}")
    }
}
