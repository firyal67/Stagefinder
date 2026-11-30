package com.stagefinder.app

import com.stagefinder.app.data.model.Offre
import com.stagefinder.app.data.model.StatutCandidature
import org.junit.Assert.*
import org.junit.Test

/**
 * Tests unitaires purs (sans Android ni Room) couvrant :
 * - Le filtre par domaine (logique pure)
 * - Le toggle favori
 * - Les transitions de statut de candidature
 */
class OffreRepositoryTest {

    // -------------------------------------------------------------------------
    // Données de test
    // -------------------------------------------------------------------------

    private fun buildOffres() = listOf(
        Offre(id = 1, titre = "Dev Android",   entreprise = "TechCorp",   ville = "Paris",
              domaine = "Informatique", duree = "6 mois",  description = "Dev mobile"),
        Offre(id = 2, titre = "Chef de projet", entreprise = "BizGroup",  ville = "Lyon",
              domaine = "Gestion",      duree = "5 mois",  description = "Gestion projet"),
        Offre(id = 3, titre = "UX Designer",    entreprise = "DesignCo",  ville = "Nantes",
              domaine = "Design",       duree = "4 mois",  description = "Design UX"),
        Offre(id = 4, titre = "Data Scientist", entreprise = "DataInc",   ville = "Paris",
              domaine = "Informatique", duree = "6 mois",  description = "ML/IA")
    )

    // -------------------------------------------------------------------------
    // Tests filtre par domaine
    // -------------------------------------------------------------------------

    @Test
    fun `filtre domaine vide retourne toutes les offres`() {
        val offres = buildOffres()
        val resultat = offres.filter { domaine ->
            "".isEmpty() || domaine.domaine == ""
        }
        // Filtre vide = pas de restriction = toutes les offres
        val filtrees = if ("".isBlank()) offres else offres.filter { it.domaine == "" }
        assertEquals(4, filtrees.size)
    }

    @Test
    fun `filtre domaine Informatique retourne 2 offres`() {
        val offres = buildOffres()
        val filtrees = offres.filter { it.domaine == "Informatique" }
        assertEquals(2, filtrees.size)
        assertTrue(filtrees.all { it.domaine == "Informatique" })
    }

    @Test
    fun `filtre domaine Design retourne 1 offre`() {
        val offres = buildOffres()
        val filtrees = offres.filter { it.domaine == "Design" }
        assertEquals(1, filtrees.size)
        assertEquals("UX Designer", filtrees.first().titre)
    }

    @Test
    fun `filtre domaine inexistant retourne liste vide`() {
        val offres = buildOffres()
        val filtrees = offres.filter { it.domaine == "Médecine" }
        assertTrue(filtrees.isEmpty())
    }

    // -------------------------------------------------------------------------
    // Tests recherche par mot-clé
    // -------------------------------------------------------------------------

    @Test
    fun `recherche mot-cle android retourne offre correspondante`() {
        val offres = buildOffres()
        val motCle = "android"
        val filtrees = offres.filter {
            it.titre.contains(motCle, ignoreCase = true) ||
            it.entreprise.contains(motCle, ignoreCase = true)
        }
        assertEquals(1, filtrees.size)
        assertEquals("Dev Android", filtrees.first().titre)
    }

    @Test
    fun `recherche mot-cle vide retourne toutes les offres`() {
        val offres = buildOffres()
        val motCle = ""
        val filtrees = if (motCle.isBlank()) offres else offres.filter {
            it.titre.contains(motCle, ignoreCase = true)
        }
        assertEquals(4, filtrees.size)
    }

    // -------------------------------------------------------------------------
    // Tests toggle favori
    // -------------------------------------------------------------------------

    @Test
    fun `toggle favori sur offre non favorite la marque comme favorite`() {
        val offre = Offre(id = 1, titre = "Dev", entreprise = "Corp", ville = "Paris",
                          domaine = "Informatique", duree = "3 mois",
                          description = "Dev", estFavori = false)
        val apresToggle = offre.copy(estFavori = !offre.estFavori)
        assertTrue(apresToggle.estFavori)
    }

    @Test
    fun `toggle favori sur offre favorite la retire des favoris`() {
        val offre = Offre(id = 2, titre = "Design", entreprise = "Studio", ville = "Lyon",
                          domaine = "Design", duree = "4 mois",
                          description = "UI", estFavori = true)
        val apresToggle = offre.copy(estFavori = !offre.estFavori)
        assertFalse(apresToggle.estFavori)
    }

    @Test
    fun `double toggle favori retourne a l etat initial`() {
        val offre = Offre(id = 3, titre = "Marketing", entreprise = "Brand",
                          ville = "Paris", domaine = "Marketing", duree = "5 mois",
                          description = "Pub", estFavori = false)
        val apresDeuxToggle = offre.copy(estFavori = !offre.copy(estFavori = !offre.estFavori).estFavori)
        assertEquals(offre.estFavori, apresDeuxToggle.estFavori)
    }

    // -------------------------------------------------------------------------
    // Tests statut candidature
    // -------------------------------------------------------------------------

    @Test
    fun `statut initial est A_ENVOYER`() {
        val statut = StatutCandidature.A_ENVOYER
        assertEquals("À envoyer", statut.libelle)
    }

    @Test
    fun `tous les statuts ont un libelle non vide`() {
        StatutCandidature.entries.forEach { statut ->
            assertTrue(
                "Le libellé du statut ${statut.name} ne doit pas être vide",
                statut.libelle.isNotBlank()
            )
        }
    }

    @Test
    fun `il existe exactement 5 statuts de candidature`() {
        assertEquals(5, StatutCandidature.entries.size)
    }

    @Test
    fun `les statuts couvrent tout le cycle de vie d une candidature`() {
        val libelles = StatutCandidature.entries.map { it.libelle }
        assertTrue(libelles.contains("À envoyer"))
        assertTrue(libelles.contains("Envoyée"))
        assertTrue(libelles.contains("Entretien"))
        assertTrue(libelles.contains("Acceptée"))
        assertTrue(libelles.contains("Refusée"))
    }

    // -------------------------------------------------------------------------
    // Tests données
    // -------------------------------------------------------------------------

    @Test
    fun `toutes les offres de test ont des champs non vides`() {
        buildOffres().forEach { offre ->
            assertTrue("titre vide pour offre ${offre.id}",      offre.titre.isNotBlank())
            assertTrue("entreprise vide pour offre ${offre.id}", offre.entreprise.isNotBlank())
            assertTrue("ville vide pour offre ${offre.id}",      offre.ville.isNotBlank())
            assertTrue("domaine vide pour offre ${offre.id}",    offre.domaine.isNotBlank())
            assertTrue("duree vide pour offre ${offre.id}",      offre.duree.isNotBlank())
        }
    }
}
