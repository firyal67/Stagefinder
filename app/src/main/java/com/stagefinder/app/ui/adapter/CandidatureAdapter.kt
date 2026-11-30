package com.stagefinder.app.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.stagefinder.app.data.model.CandidatureAvecOffre
import com.stagefinder.app.data.model.StatutCandidature
import com.stagefinder.app.databinding.ItemCandidatureBinding
/**
 * Adapter pour la liste des candidatures.
 *
 * @param onCandidatureClick  Callback pour ouvrir l'écran de modification.
 * @param onSupprimerClick    Callback pour supprimer la candidature.
 */
class CandidatureAdapter(
    private val onCandidatureClick: (CandidatureAvecOffre) -> Unit,
    private val onSupprimerClick: (CandidatureAvecOffre) -> Unit
) : ListAdapter<CandidatureAvecOffre, CandidatureAdapter.CandidatureViewHolder>(
    CandidatureDiffCallback()
) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CandidatureViewHolder {
        val binding = ItemCandidatureBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return CandidatureViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CandidatureViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    // -------------------------------------------------------------------------
    // ViewHolder
    // -------------------------------------------------------------------------

    inner class CandidatureViewHolder(
        private val binding: ItemCandidatureBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: CandidatureAvecOffre) {
            val candidature = item.candidature
            val offre       = item.offre

            binding.textTitreOffre.text      = offre.titre
            binding.textEntrepriseCand.text  = offre.entreprise
            binding.chipStatut.text          = candidature.statut.libelle

            // Couleur de fond + texte du badge statut
            val (bgColor, txtColor) = couleurStatut(candidature.statut)
            binding.chipStatut.setBackgroundColor(
                binding.root.context.getColor(bgColor)
            )
            binding.chipStatut.setTextColor(
                binding.root.context.getColor(txtColor)
            )

            // Date (formatée DD/MM/YYYY si renseignée)
            if (candidature.date.isNotBlank()) {
                binding.textDate.text = formaterDate(candidature.date)
                binding.textDate.isVisible = true
            } else {
                binding.textDate.isVisible = false
            }

            // Notes
            if (candidature.notes.isNotBlank()) {
                binding.textNotes.text = candidature.notes
                binding.textNotes.isVisible = true
            } else {
                binding.textNotes.isVisible = false
            }

            binding.cardCandidature.setOnClickListener { onCandidatureClick(item) }
            binding.btnSupprimer.setOnClickListener    { onSupprimerClick(item) }
        }

        /** Convertit une date ISO "YYYY-MM-DD" en "DD/MM/YYYY" pour l'affichage. */
        private fun formaterDate(isoDate: String): String {
            return try {
                val parts = isoDate.split("-")
                if (parts.size == 3) "${parts[2]}/${parts[1]}/${parts[0]}" else isoDate
            } catch (e: Exception) {
                isoDate
            }
        }

        /** Retourne la paire (couleur fond, couleur texte) selon le statut. */
        private fun couleurStatut(statut: StatutCandidature): Pair<Int, Int> = when (statut) {
            StatutCandidature.A_ENVOYER -> Pair(com.stagefinder.app.R.color.statut_a_envoyer, com.stagefinder.app.R.color.statut_a_envoyer_text)
            StatutCandidature.ENVOYEE   -> Pair(com.stagefinder.app.R.color.statut_envoyee,   com.stagefinder.app.R.color.statut_envoyee_text)
            StatutCandidature.ENTRETIEN -> Pair(com.stagefinder.app.R.color.statut_entretien, com.stagefinder.app.R.color.statut_entretien_text)
            StatutCandidature.ACCEPTEE  -> Pair(com.stagefinder.app.R.color.statut_acceptee,  com.stagefinder.app.R.color.statut_acceptee_text)
            StatutCandidature.REFUSEE   -> Pair(com.stagefinder.app.R.color.statut_refusee,   com.stagefinder.app.R.color.statut_refusee_text)
        }
    }

    // -------------------------------------------------------------------------
    // DiffCallback
    // -------------------------------------------------------------------------

    class CandidatureDiffCallback : DiffUtil.ItemCallback<CandidatureAvecOffre>() {
        override fun areItemsTheSame(
            oldItem: CandidatureAvecOffre,
            newItem: CandidatureAvecOffre
        ) = oldItem.candidature.id == newItem.candidature.id

        override fun areContentsTheSame(
            oldItem: CandidatureAvecOffre,
            newItem: CandidatureAvecOffre
        ) = oldItem == newItem
    }
}
