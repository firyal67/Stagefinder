package com.stagefinder.app.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.stagefinder.app.StageFinderApplication
import com.stagefinder.app.data.model.CandidatureAvecOffre
import com.stagefinder.app.databinding.FragmentCandidaturesBinding
import com.stagefinder.app.repository.CandidatureRepository
import com.stagefinder.app.ui.adapter.CandidatureAdapter
import com.stagefinder.app.viewmodel.CandidaturesViewModel
import com.stagefinder.app.viewmodel.CandidaturesViewModelFactory

/**
 * Fragment de l'onglet "Candidatures".
 * Affiche la liste des candidatures avec statut, date et notes.
 * Permet de modifier ou supprimer une candidature.
 */
class CandidaturesFragment : Fragment() {

    private var _binding: FragmentCandidaturesBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CandidaturesViewModel by viewModels {
        val db = (requireActivity().application as StageFinderApplication).database
        CandidaturesViewModelFactory(CandidatureRepository(db.candidatureDao()))
    }

    private lateinit var adapter: CandidatureAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCandidaturesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = CandidatureAdapter(
            onCandidatureClick = { item -> ouvrirModification(item) },
            onSupprimerClick   = { item -> confirmerSuppression(item) }
        )
        binding.recyclerCandidatures.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerCandidatures.adapter = adapter

        viewModel.candidatures.observe(viewLifecycleOwner) { liste ->
            adapter.submitList(liste)
            binding.textVideCandidatures.isVisible = liste.isEmpty()
            binding.recyclerCandidatures.isVisible = liste.isNotEmpty()
        }
    }

    /** Ouvre l'écran de modification pour la candidature sélectionnée. */
    private fun ouvrirModification(item: CandidatureAvecOffre) {
        val intent = Intent(requireContext(), ModifierCandidatureActivity::class.java).apply {
            putExtra(ModifierCandidatureActivity.EXTRA_CANDIDATURE_ID, item.candidature.id)
        }
        startActivity(intent)
    }

    /** Affiche un dialog de confirmation avant suppression. */
    private fun confirmerSuppression(item: CandidatureAvecOffre) {
        AlertDialog.Builder(requireContext())
            .setTitle(getString(com.stagefinder.app.R.string.supprimer_titre))
            .setMessage(
                getString(
                    com.stagefinder.app.R.string.supprimer_message,
                    item.offre.titre
                )
            )
            .setPositiveButton(getString(com.stagefinder.app.R.string.supprimer_confirmer)) { _, _ ->
                viewModel.supprimerCandidature(item.candidature.id)
            }
            .setNegativeButton(getString(com.stagefinder.app.R.string.annuler), null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
