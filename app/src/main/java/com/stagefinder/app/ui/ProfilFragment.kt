package com.stagefinder.app.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.stagefinder.app.R
import com.stagefinder.app.data.model.Profil
import com.stagefinder.app.databinding.FragmentProfilBinding
import com.stagefinder.app.repository.ProfilRepository
import com.stagefinder.app.viewmodel.ProfilViewModel
import com.stagefinder.app.viewmodel.ProfilViewModelFactory

/**
 * Fragment de l'onglet "Profil".
 * Permet à l'étudiant de renseigner ses informations personnelles,
 * sa formation et le lien vers son CV en ligne.
 */
class ProfilFragment : Fragment() {

    private var _binding: FragmentProfilBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ProfilViewModel by viewModels {
        ProfilViewModelFactory(ProfilRepository(requireContext()))
    }

    private val niveaux = listOf("Bac+1", "Bac+2", "Bac+3", "Bac+4", "Bac+5", "Doctorat")

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfilBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        configurerDropdownNiveau()
        observerProfil()
        configurerBoutons()
    }

    private fun configurerDropdownNiveau() {
        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_dropdown_item_1line,
            niveaux
        )
        binding.dropdownNiveau.setAdapter(adapter)
    }

    private fun observerProfil() {
        viewModel.profil.observe(viewLifecycleOwner) { profil ->
            // Remplir les champs seulement si l'utilisateur ne saisit pas
            if (binding.editNom.text.isNullOrBlank()) {
                binding.editNom.setText(profil.nom)
                binding.editEmail.setText(profil.email)
                binding.editTelephone.setText(profil.telephone)
                binding.editEcole.setText(profil.ecole)
                binding.editFormation.setText(profil.formation)
                binding.dropdownNiveau.setText(profil.niveauEtude, false)
                binding.editLienCv.setText(profil.lienCv)
            }

            // Mise à jour du sous-titre du header
            if (profil.nom.isNotBlank()) {
                binding.textHeaderNom.text = profil.nom
            }
        }

        viewModel.sauvegarde.observe(viewLifecycleOwner) { sauvegarde ->
            if (sauvegarde == true) {
                Toast.makeText(requireContext(), "Profil enregistré ✓", Toast.LENGTH_SHORT).show()
                viewModel.resetSauvegarde()
            }
        }
    }

    private fun configurerBoutons() {
        // Bouton Enregistrer
        binding.btnSauvegarderProfil.setOnClickListener {
            val profil = Profil(
                nom         = binding.editNom.text?.toString()?.trim() ?: "",
                email       = binding.editEmail.text?.toString()?.trim() ?: "",
                telephone   = binding.editTelephone.text?.toString()?.trim() ?: "",
                ecole       = binding.editEcole.text?.toString()?.trim() ?: "",
                formation   = binding.editFormation.text?.toString()?.trim() ?: "",
                niveauEtude = binding.dropdownNiveau.text?.toString()?.trim() ?: "",
                lienCv      = binding.editLienCv.text?.toString()?.trim() ?: ""
            )
            viewModel.sauvegarderProfil(profil)
            binding.textHeaderNom.text = profil.nom.ifBlank { "Complétez votre profil étudiant" }
        }

        // Bouton Ouvrir CV dans le navigateur
        binding.btnOuvrirCv.setOnClickListener {
            val lien = binding.editLienCv.text?.toString()?.trim() ?: ""
            if (lien.isBlank()) {
                Toast.makeText(requireContext(), "Ajoutez d'abord un lien vers votre CV", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            try {
                val url = if (lien.startsWith("http")) lien else "https://$lien"
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Lien invalide", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
