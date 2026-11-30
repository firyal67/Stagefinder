package com.stagefinder.app.ui

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.chip.Chip
import com.stagefinder.app.StageFinderApplication
import com.stagefinder.app.data.model.Offre
import com.stagefinder.app.databinding.FragmentOffresBinding
import com.stagefinder.app.repository.OffreRepository
import com.stagefinder.app.ui.adapter.OffreAdapter
import com.stagefinder.app.viewmodel.OffresViewModel
import com.stagefinder.app.viewmodel.OffresViewModelFactory

/**
 * Fragment de l'onglet "Offres".
 *
 * Affiche la liste des offres avec barre de recherche et chips de filtre par domaine.
 * Délègue toute la logique à [OffresViewModel].
 */
class OffresFragment : Fragment() {

    private var _binding: FragmentOffresBinding? = null
    private val binding get() = _binding!!

    // ViewModel injecté avec sa factory
    private val viewModel: OffresViewModel by viewModels {
        val db = (requireActivity().application as StageFinderApplication).database
        OffresViewModelFactory(OffreRepository(db.offreDao()))
    }

    private lateinit var adapter: OffreAdapter

    // Domaines disponibles (correspondant aux données de test)
    private val domaines = listOf(
        "Tous",
        "Informatique",
        "Gestion",
        "Marketing",
        "Électronique",
        "Design",
        "Finance"
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOffresBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        configurerRecyclerView()
        configurerChips()
        configurerSearchBar()
        observerOffres()
    }

    // -------------------------------------------------------------------------
    // Configuration
    // -------------------------------------------------------------------------

    private fun configurerRecyclerView() {
        adapter = OffreAdapter(
            onOffreClick  = { offre -> ouvrirDetail(offre) },
            onFavoriClick = { offre -> viewModel.toggleFavori(offre) }
        )
        binding.recyclerOffres.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerOffres.adapter = adapter
    }

    private fun configurerChips() {
        val chipGroup = binding.chipGroupDomaines
        chipGroup.removeAllViews()

        domaines.forEach { domaine ->
            val chip = Chip(requireContext()).apply {
                text             = domaine
                isCheckable      = true
                isCheckedIconVisible = false
                // Sélectionner "Tous" par défaut
                isChecked = (domaine == "Tous")
            }
            chip.setOnCheckedChangeListener { _, isChecked ->
                if (isChecked) {
                    // "Tous" → filtre vide ; sinon filtre sur le domaine
                    viewModel.setDomaine(if (domaine == "Tous") "" else domaine)
                }
            }
            chipGroup.addView(chip)
        }
    }

    private fun configurerSearchBar() {
        // Écoute les saisies dans le TextInputEditText de recherche
        binding.searchBar.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                viewModel.setMotCle(s?.toString()?.trim() ?: "")
            }
            override fun afterTextChanged(s: Editable?) = Unit
        })
    }

    private fun observerOffres() {
        viewModel.offres.observe(viewLifecycleOwner) { offres ->
            adapter.submitList(offres)
            binding.textVide.isVisible    = offres.isEmpty()
            binding.recyclerOffres.isVisible = offres.isNotEmpty()
        }
    }

    // -------------------------------------------------------------------------
    // Navigation
    // -------------------------------------------------------------------------

    private fun ouvrirDetail(offre: Offre) {
        val intent = Intent(requireContext(), DetailOffreActivity::class.java).apply {
            putExtra(DetailOffreActivity.EXTRA_OFFRE_ID, offre.id)
        }
        startActivity(intent)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
