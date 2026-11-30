package com.stagefinder.app.data.database

import androidx.room.TypeConverter
import com.stagefinder.app.data.model.StatutCandidature

/**
 * Convertisseurs Room pour les types non primitifs.
 * Room stocke l'enum [StatutCandidature] sous forme de chaîne (nom de la constante).
 */
class Converters {

    /** Convertit un [StatutCandidature] en String pour le stockage SQLite. */
    @TypeConverter
    fun fromStatut(statut: StatutCandidature): String = statut.name

    /** Reconstruit un [StatutCandidature] depuis la valeur String stockée en base. */
    @TypeConverter
    fun toStatut(value: String): StatutCandidature =
        StatutCandidature.valueOf(value)
}
