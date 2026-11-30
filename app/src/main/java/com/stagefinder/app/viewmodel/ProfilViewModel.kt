package com.stagefinder.app.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.stagefinder.app.data.model.Profil
import com.stagefinder.app.repository.ProfilRepository

/**
 * ViewModel pour le profil étudiant.
 */
class ProfilViewModel(private val repository: ProfilRepository) : ViewModel() {

    private val _profil = MutableLiveData<Profil>()
    val profil: LiveData<Profil> = _profil

    private val _sauvegarde = MutableLiveData<Boolean>()
    val sauvegarde: LiveData<Boolean> = _sauvegarde

    init {
        chargerProfil()
    }

    /** Charge le profil depuis SharedPreferences. */
    fun chargerProfil() {
        _profil.value = repository.getProfil()
    }

    /** Sauvegarde le profil et notifie l'UI. */
    fun sauvegarderProfil(profil: Profil) {
        repository.saveProfil(profil)
        _profil.value = profil
        _sauvegarde.value = true
    }

    fun resetSauvegarde() {
        _sauvegarde.value = false
    }
}

class ProfilViewModelFactory(private val repository: ProfilRepository) :
    ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProfilViewModel::class.java)) {
            return ProfilViewModel(repository) as T
        }
        throw IllegalArgumentException("ViewModel inconnu : ${modelClass.name}")
    }
}
