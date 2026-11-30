package com.stagefinder.app.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.stagefinder.app.StageFinderApplication
import com.stagefinder.app.data.model.Offre
import com.stagefinder.app.databinding.FragmentFavorisBinding
import com.stagefinder.app.repository.OffreRepository
import com.stagefinder.app.ui.adapter.OffreAdapter
import com.stagefinder.app.viewmodel.FavorisViewModel
import com.stagefinder.app.viewmodel.FavorisViewModelFactory

/**
 * Fragment de l'onglet "Favoris".
 * Affiche les offres marquées comme favorites et permet de les retirer.
 */
class FavorisFragment : Fragment() {

    private var _binding: FragmentFavorisBinding? = null
    private val binding get() = _binding!!

    private val viewModel: FavorisViewModel by viewModels {
        val db = (requireActivity().application as StageFinderApplication).database
        FavorisViewModelFactory(OffreRepository(db.offreDao()))
    }

    private lateinit var adapter: OffreAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFavorisBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = OffreAdapter(
            onOffreClick  = { offre -> ouvrirDetail(offre) },
            onFavoriClick = { offre -> viewModel.retirerDesFavoris(offre) }
        )
        binding.recyclerFavoris.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerFavoris.adapter = adapter

        viewModel.favoris.observe(viewLifecycleOwner) { favoris ->
            adapter.submitList(favoris)
            binding.textVideFavoris.isVisible  = favoris.isEmpty()
            binding.recyclerFavoris.isVisible  = favoris.isNotEmpty()
        }
    }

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
