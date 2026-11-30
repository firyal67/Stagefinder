package com.stagefinder.app.ui

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.MenuItem
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.stagefinder.app.R
import com.stagefinder.app.StageFinderApplication
import com.stagefinder.app.data.model.Candidature
import com.stagefinder.app.data.model.StatutCandidature
import com.stagefinder.app.databinding.ActivityModifierCandidatureBinding
import com.stagefinder.app.repository.CandidatureRepository
import com.stagefinder.app.viewmodel.CandidaturesViewModel
import com.stagefinder.app.viewmodel.CandidaturesViewModelFactory
import java.util.Calendar

/**
 * Activité de modification d'une candidature.
 *
 * Reçoit l'ID de la candidature via [EXTRA_CANDIDATURE_ID].
 * Permet de modifier le statut, la date et les notes, puis d'enregistrer.
 */
class ModifierCandidatureActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_CANDIDATURE_ID = "extra_candidature_id"
    }

    private lateinit var binding: ActivityModifierCandidatureBinding

    private val viewModel: CandidaturesViewModel by viewModels {
        val db = (application as StageFinderApplication).database
        CandidaturesViewModelFactory(CandidatureRepository(db.candidatureDao()))
    }

    /** Candidature chargée depuis la base, conservée pour la sauvegarde. */
    private var candidatureActuelle: Candidature? = null

    private var offreTitre: String = ""
    private var offreEntreprise: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityModifierCandidatureBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbarModifier)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val candidatureId = intent.getIntExtra(EXTRA_CANDIDATURE_ID, -1)
        if (candidatureId == -1) { finish(); return }

        configurerDropdownStatut()
        configurerDatePicker()
        observerCandidatures(candidatureId)
        configurerBoutonEnregistrer()
    }

    // -------------------------------------------------------------------------
    // Configuration des widgets
    // -------------------------------------------------------------------------

    private fun configurerDropdownStatut() {
        val statuts = StatutCandidature.entries.map { it.libelle }
        val adapterStatut = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, statuts)
        binding.dropdownStatut.setAdapter(adapterStatut)
    }

    private fun configurerDatePicker() {
        // Ouvre un DatePickerDialog au clic sur le champ ou l'icône
        val ouvrirPicker = {
            val cal = Calendar.getInstance()

            // Pré-remplit avec la date existante si disponible
            val dateActuelle = binding.editDate.text?.toString()
            if (!dateActuelle.isNullOrBlank()) {
                runCatching {
                    val parts = dateActuelle.split("-")
                    cal.set(parts[0].toInt(), parts[1].toInt() - 1, parts[2].toInt())
                }
            }

            DatePickerDialog(
                this,
                { _, year, month, day ->
                    // Stocke en ISO pour la base, affiche en ISO aussi (lisible)
                    val dateIso = "%04d-%02d-%02d".format(year, month + 1, day)
                    binding.editDate.setText(dateIso)
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        binding.editDate.setOnClickListener { ouvrirPicker() }
        binding.inputLayoutDate.setEndIconOnClickListener { ouvrirPicker() }
    }

    // -------------------------------------------------------------------------
    // Observation + remplissage du formulaire
    // -------------------------------------------------------------------------

    private fun observerCandidatures(candidatureId: Int) {
        viewModel.candidatures.observe(this) { liste ->
            val item = liste.find { it.candidature.id == candidatureId } ?: return@observe

            // Remplissage une seule fois (évite d'écraser les saisies après rotation)
            if (candidatureActuelle == null) {
                candidatureActuelle = item.candidature
                offreTitre      = item.offre.titre
                offreEntreprise = item.offre.entreprise

                binding.textTitreOffreModifier.text   = offreTitre
                binding.textEntrepriseModifier.text   = offreEntreprise
                binding.dropdownStatut.setText(item.candidature.statut.libelle, false)
                binding.editDate.setText(item.candidature.date)
                binding.editNotes.setText(item.candidature.notes)
            }
        }
    }

    // -------------------------------------------------------------------------
    // Sauvegarde
    // -------------------------------------------------------------------------

    private fun configurerBoutonEnregistrer() {
        binding.btnEnregistrer.setOnClickListener {
            val current = candidatureActuelle ?: return@setOnClickListener

            // Résoudre le statut depuis le texte affiché dans le dropdown
            val libelleChoisi = binding.dropdownStatut.text.toString()
            val nouveauStatut = StatutCandidature.entries.firstOrNull {
                it.libelle == libelleChoisi
            } ?: current.statut

            val candidatureMaj = current.copy(
                statut = nouveauStatut,
                date   = binding.editDate.text?.toString()?.trim() ?: "",
                notes  = binding.editNotes.text?.toString()?.trim() ?: ""
            )

            viewModel.updateCandidature(candidatureMaj)
            Toast.makeText(this, R.string.candidature_enregistree, Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            onBackPressedDispatcher.onBackPressed()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}
