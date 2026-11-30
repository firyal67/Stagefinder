package com.stagefinder.app.ui

import android.os.Bundle
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.stagefinder.app.R
import com.stagefinder.app.StageFinderApplication
import com.stagefinder.app.databinding.ActivityDetailOffreBinding
import com.stagefinder.app.repository.CandidatureRepository
import com.stagefinder.app.repository.OffreRepository
import com.stagefinder.app.viewmodel.CandidaturesViewModel
import com.stagefinder.app.viewmodel.CandidaturesViewModelFactory
import com.stagefinder.app.viewmodel.DetailOffreViewModel
import com.stagefinder.app.viewmodel.DetailOffreViewModelFactory

/**
 * Activité de détail d'une offre de stage.
 *
 * Reçoit l'ID de l'offre via [EXTRA_OFFRE_ID], charge les données depuis la base
 * et affiche toutes les informations. Permet d'ajouter/retirer des favoris et de postuler.
 */
class DetailOffreActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_OFFRE_ID = "extra_offre_id"
    }

    private lateinit var binding: ActivityDetailOffreBinding

    private val offreViewModel: DetailOffreViewModel by viewModels {
        val db = (application as StageFinderApplication).database
        DetailOffreViewModelFactory(OffreRepository(db.offreDao()))
    }

    private val candidaturesViewModel: CandidaturesViewModel by viewModels {
        val db = (application as StageFinderApplication).database
        CandidaturesViewModelFactory(CandidatureRepository(db.candidatureDao()))
    }

    private var offreId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailOffreBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Configuration de la toolbar avec bouton retour
        setSupportActionBar(binding.toolbarDetail)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        // Récupère l'ID de l'offre passé dans l'intent
        offreId = intent.getIntExtra(EXTRA_OFFRE_ID, -1)
        if (offreId == -1) {
            finish()
            return
        }

        // Charge l'offre depuis la base
        offreViewModel.chargerOffre(offreId)

        observerOffre()
        observerResultatCandidature()
        configurerBoutonPostuler()
    }

    // -------------------------------------------------------------------------
    // Observation
    // -------------------------------------------------------------------------

    private fun observerOffre() {
        offreViewModel.offre.observe(this) { offre ->
            if (offre == null) return@observe

            // Remplissage des champs
            binding.textDetailTitre.text       = offre.titre
            binding.textDetailEntreprise.text  = offre.entreprise
            binding.chipDetailVille.text       = offre.ville
            binding.chipDetailDomaine.text     = offre.domaine
            binding.chipDetailDuree.text       = offre.duree
            binding.textDetailDescription.text = offre.description

            // Mise à jour de l'icône favori dans le menu
            binding.toolbarDetail.menu.findItem(R.id.action_favori)?.setIcon(
                if (offre.estFavori) R.drawable.ic_heart_filled
                else R.drawable.ic_heart_outline
            )
        }
    }

    private fun observerResultatCandidature() {
        candidaturesViewModel.ajoutResultat.observe(this) { resultat ->
            when (resultat) {
                CandidaturesViewModel.AjoutResultat.SUCCES -> {
                    Toast.makeText(this, R.string.candidature_ajoutee, Toast.LENGTH_SHORT).show()
                    candidaturesViewModel.resetAjoutResultat()
                }
                CandidaturesViewModel.AjoutResultat.DEJA_EXISTANTE -> {
                    Toast.makeText(this, R.string.candidature_existante, Toast.LENGTH_SHORT).show()
                    candidaturesViewModel.resetAjoutResultat()
                }
                else -> Unit
            }
        }
    }

    // -------------------------------------------------------------------------
    // Actions
    // -------------------------------------------------------------------------

    private fun configurerBoutonPostuler() {
        binding.fabPostuler.setOnClickListener {
            candidaturesViewModel.ajouterCandidature(offreId)
        }
    }

    // Gestion des items du menu toolbar (favori + retour)
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressedDispatcher.onBackPressed()
                true
            }
            R.id.action_favori -> {
                offreViewModel.toggleFavori()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
