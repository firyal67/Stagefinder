package com.stagefinder.app.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.stagefinder.app.R
import com.stagefinder.app.data.model.Offre
import com.stagefinder.app.databinding.ItemOffreBinding

/**
 * Adapter pour la liste des offres de stage.
 *
 * Utilise [ListAdapter] + [DiffUtil] pour des mises à jour efficaces et animées.
 *
 * @param onOffreClick     Callback déclenché quand l'utilisateur clique sur une carte.
 * @param onFavoriClick    Callback déclenché quand l'utilisateur clique sur le bouton cœur.
 */
class OffreAdapter(
    private val onOffreClick: (Offre) -> Unit,
    private val onFavoriClick: (Offre) -> Unit
) : ListAdapter<Offre, OffreAdapter.OffreViewHolder>(OffreDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OffreViewHolder {
        val binding = ItemOffreBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return OffreViewHolder(binding)
    }

    override fun onBindViewHolder(holder: OffreViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    // -------------------------------------------------------------------------
    // ViewHolder
    // -------------------------------------------------------------------------

    inner class OffreViewHolder(
        private val binding: ItemOffreBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(offre: Offre) {
            binding.textTitre.text      = offre.titre
            binding.textEntreprise.text = offre.entreprise
            binding.chipVille.text      = offre.ville
            binding.chipDomaine.text    = offre.domaine
            binding.chipDuree.text      = offre.duree

            // Icône cœur : plein si favori, contour sinon
            binding.btnFavori.setImageResource(
                if (offre.estFavori) R.drawable.ic_heart_filled
                else R.drawable.ic_heart_outline
            )

            // Clic sur la carte → détail
            binding.cardOffre.setOnClickListener { onOffreClick(offre) }

            // Clic sur le cœur → toggle favori
            binding.btnFavori.setOnClickListener { onFavoriClick(offre) }
        }
    }

    // -------------------------------------------------------------------------
    // DiffCallback
    // -------------------------------------------------------------------------

    class OffreDiffCallback : DiffUtil.ItemCallback<Offre>() {
        override fun areItemsTheSame(oldItem: Offre, newItem: Offre) =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: Offre, newItem: Offre) =
            oldItem == newItem
    }
}
