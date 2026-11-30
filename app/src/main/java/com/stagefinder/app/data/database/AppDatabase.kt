package com.stagefinder.app.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.stagefinder.app.data.dao.CandidatureDao
import com.stagefinder.app.data.dao.OffreDao
import com.stagefinder.app.data.model.Candidature
import com.stagefinder.app.data.model.Offre
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Base de données Room de l'application StageFinder.
 *
 * Version 1 — entités : [Offre], [Candidature].
 * Au premier lancement, [PrepopulateCallback] insère 22 offres de test réalistes.
 */
@Database(
    entities = [Offre::class, Candidature::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun offreDao(): OffreDao
    abstract fun candidatureDao(): CandidatureDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "stagefinder.db"
                )
                    .addCallback(PrepopulateCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    // -------------------------------------------------------------------------
    // Callback de pré-remplissage
    // -------------------------------------------------------------------------

    /**
     * Insère les offres de test lors de la toute première création de la base.
     * Exécuté sur [Dispatchers.IO] pour ne pas bloquer le thread principal.
     */
    private class PrepopulateCallback : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                CoroutineScope(Dispatchers.IO).launch {
                    database.offreDao().insertOffres(*offresDeTest())
                }
            }
        }
    }
}

// =============================================================================
// Données de test — 22 offres réparties sur 7 domaines
// =============================================================================

/**
 * Génère 22 offres de stage réalistes en français.
 * Domaines couverts : Informatique, Gestion, Marketing, Électronique, Design,
 * Finance, et Ressources Humaines (bonus).
 */
private fun offresDeTest(): Array<Offre> = arrayOf(

    // ---- Informatique (5) ---------------------------------------------------
    Offre(
        titre = "Développeur Android Kotlin",
        entreprise = "Thales Digital",
        ville = "Paris",
        domaine = "Informatique",
        duree = "6 mois",
        description = "Au sein de l'équipe mobile, vous participerez au développement " +
            "de nouvelles fonctionnalités pour l'application Android interne. " +
            "Vous travaillerez en Kotlin avec l'architecture MVVM, Room et Jetpack Compose. " +
            "Une bonne maîtrise de Git et des tests unitaires est appréciée."
    ),
    Offre(
        titre = "Développeur Web Full-Stack",
        entreprise = "Capgemini",
        ville = "Lyon",
        domaine = "Informatique",
        duree = "5 mois",
        description = "Vous rejoindrez une équipe Agile pour développer des APIs REST " +
            "en Spring Boot (Java/Kotlin) et une interface en React. " +
            "Vous participerez aux sprints, aux revues de code et à la rédaction " +
            "de la documentation technique."
    ),
    Offre(
        titre = "Ingénieur DevOps",
        entreprise = "OVHcloud",
        ville = "Roubaix",
        domaine = "Informatique",
        duree = "6 mois",
        description = "Mission : automatisation des pipelines CI/CD (GitLab CI), " +
            "containerisation des services (Docker, Kubernetes) et supervision " +
            "de l'infrastructure cloud. Connaissances en Terraform et Ansible bienvenues."
    ),
    Offre(
        titre = "Data Scientist Junior",
        entreprise = "BNP Paribas",
        ville = "Paris",
        domaine = "Informatique",
        duree = "6 mois",
        description = "Analyse de grands volumes de données bancaires à l'aide de Python " +
            "(Pandas, Scikit-learn). Création de modèles prédictifs et de tableaux de bord " +
            "Power BI. Une expérience avec SQL Server et Jupyter Notebooks est attendue."
    ),
    Offre(
        titre = "Testeur Logiciel QA",
        entreprise = "Sopra Steria",
        ville = "Nantes",
        domaine = "Informatique",
        duree = "4 mois",
        description = "Rédaction et exécution de plans de tests fonctionnels et automatisés " +
            "(Selenium, JUnit). Participation aux phases de recette et remontée de bugs " +
            "dans Jira. Collaboration étroite avec les équipes de développement."
    ),

    // ---- Gestion (4) --------------------------------------------------------
    Offre(
        titre = "Assistant Contrôleur de Gestion",
        entreprise = "Renault Group",
        ville = "Boulogne-Billancourt",
        domaine = "Gestion",
        duree = "6 mois",
        description = "Participation à l'élaboration du budget annuel, au suivi des " +
            "indicateurs de performance et à la préparation des reportings mensuels. " +
            "Maîtrise d'Excel (tableaux croisés dynamiques, macros VBA) requise. " +
            "Connaissance de SAP appréciée."
    ),
    Offre(
        titre = "Chargé de Projet Organisationnel",
        entreprise = "Société Générale",
        ville = "La Défense",
        domaine = "Gestion",
        duree = "5 mois",
        description = "Appui à la conduite de projets de transformation interne : " +
            "cadrage, planification, suivi des livrables et reporting à la direction. " +
            "Excellentes capacités rédactionnelles et aisance relationnelle requises."
    ),
    Offre(
        titre = "Assistant Supply Chain",
        entreprise = "Decathlon",
        ville = "Villeneuve-d'Ascq",
        domaine = "Gestion",
        duree = "4 mois",
        description = "Suivi des flux logistiques, optimisation des stocks et coordination " +
            "avec les fournisseurs européens. Utilisation quotidienne d'Excel et de l'ERP " +
            "interne. Stage idéal pour découvrir la chaîne d'approvisionnement dans le " +
            "secteur sportif."
    ),
    Offre(
        titre = "Gestionnaire Ressources Humaines",
        entreprise = "Air France",
        ville = "Roissy-en-France",
        domaine = "Gestion",
        duree = "6 mois",
        description = "Participation au recrutement, à l'administration du personnel et " +
            "à la mise en place du plan de formation. Vous contribuerez à l'amélioration " +
            "des processus RH et à la digitalisation des outils de gestion des talents."
    ),

    // ---- Marketing (4) ------------------------------------------------------
    Offre(
        titre = "Assistant Marketing Digital",
        entreprise = "L'Oréal",
        ville = "Paris",
        domaine = "Marketing",
        duree = "6 mois",
        description = "Gestion des campagnes sur les réseaux sociaux (Instagram, TikTok), " +
            "analyse des KPIs, rédaction de contenus et coordination avec l'agence créative. " +
            "Maîtrise de Google Analytics et des outils Adobe (Photoshop, Premiere Pro) " +
            "appréciée."
    ),
    Offre(
        titre = "Chargé d'Études Marketing",
        entreprise = "Danone",
        ville = "Paris",
        domaine = "Marketing",
        duree = "5 mois",
        description = "Réalisation d'études consommateurs (questionnaires, focus groups), " +
            "analyse des tendances du marché et présentation des résultats aux équipes " +
            "produit. Rigueur analytique et aisance avec PowerPoint indispensables."
    ),
    Offre(
        titre = "Assistant Chef de Produit",
        entreprise = "Yoplait",
        ville = "Lyon",
        domaine = "Marketing",
        duree = "6 mois",
        description = "Support au lancement de nouveaux produits : brief packaging, " +
            "suivi des panels de distribution, analyse des ventes et veille concurrentielle. " +
            "Première expérience en grande distribution souhaitée."
    ),
    Offre(
        titre = "Community Manager",
        entreprise = "Club Med",
        ville = "Paris",
        domaine = "Marketing",
        duree = "4 mois",
        description = "Animation des comptes LinkedIn, Facebook et Twitter de la marque. " +
            "Création de contenus engageants, modération des commentaires et reporting " +
            "hebdomadaire des performances. Plume créative et réactivité indispensables."
    ),

    // ---- Électronique (3) ---------------------------------------------------
    Offre(
        titre = "Ingénieur Électronique Embarqué",
        entreprise = "STMicroelectronics",
        ville = "Grenoble",
        domaine = "Électronique",
        duree = "6 mois",
        description = "Conception et validation de cartes électroniques (schémas sous " +
            "Altium Designer, routage PCB). Tests et mesures en laboratoire. " +
            "Programmation microcontrôleurs STM32 en langage C. " +
            "Connaissances en électronique analogique et numérique requises."
    ),
    Offre(
        titre = "Technicien Systèmes Embarqués",
        entreprise = "Safran Electronics",
        ville = "Massy",
        domaine = "Électronique",
        duree = "5 mois",
        description = "Participation au développement de systèmes avioniques embarqués. " +
            "Développement de drivers bas-niveau en C/C++, tests unitaires sur cible " +
            "matérielle et validation selon les normes DO-178C. Profil rigoureux et " +
            "méthodique attendu."
    ),
    Offre(
        titre = "Assistant Ingénieur RF",
        entreprise = "Orange Innovation",
        ville = "Châtillon",
        domaine = "Électronique",
        duree = "4 mois",
        description = "Participation aux campagnes de mesures radio (4G/5G), analyse " +
            "des résultats et rédaction de rapports techniques. Utilisation de Matlab " +
            "et d'équipements de mesure (analyseurs de spectre, VNA). " +
            "Profil école d'ingénieurs spécialité télécoms."
    ),

    // ---- Design (3) ---------------------------------------------------------
    Offre(
        titre = "Designer UX/UI Mobile",
        entreprise = "BlaBlaCar",
        ville = "Paris",
        domaine = "Design",
        duree = "6 mois",
        description = "Conception d'interfaces mobiles pour l'application iOS et Android : " +
            "wireframes, prototypes Figma, tests utilisateurs et itérations. " +
            "Collaboration avec les Product Managers et les développeurs. " +
            "Portfolio de projets UX requis pour postuler."
    ),
    Offre(
        titre = "Graphiste Motion Design",
        entreprise = "Canal+",
        ville = "Paris",
        domaine = "Design",
        duree = "5 mois",
        description = "Création de génériques, habillages antenne et contenus animés " +
            "pour les chaînes du groupe. Maîtrise d'After Effects, Cinema 4D et " +
            "de la suite Adobe Creative Cloud indispensable. " +
            "Sensibilité artistique et sens du détail requis."
    ),
    Offre(
        titre = "Designer Produit Industriel",
        entreprise = "Seb Group",
        ville = "Écully",
        domaine = "Design",
        duree = "4 mois",
        description = "Participation à la conception de nouveaux appareils électroménagers : " +
            "recherche formelle, modélisation 3D (SolidWorks / Keyshot) et préparation " +
            "des dossiers de validation design. Esprit créatif et maîtrise des outils " +
            "de CAO attendus."
    ),

    // ---- Finance (3) --------------------------------------------------------
    Offre(
        titre = "Analyste Financier Junior",
        entreprise = "AXA Investment Managers",
        ville = "Paris",
        domaine = "Finance",
        duree = "6 mois",
        description = "Participation à l'analyse fondamentale d'entreprises cotées, " +
            "construction de modèles financiers (DCF, comparables) et rédaction de notes " +
            "de recherche. Solides bases en comptabilité et en finance de marché requises. " +
            "Maîtrise d'Excel et de Bloomberg appréciée."
    ),
    Offre(
        titre = "Assistant Trésorerie",
        entreprise = "TotalEnergies",
        ville = "La Défense",
        domaine = "Finance",
        duree = "5 mois",
        description = "Suivi des flux de trésorerie quotidiens, rapprochements bancaires, " +
            "gestion des placements court terme et reporting à la direction financière. " +
            "Rigueur, discrétion et maîtrise d'Excel sont indispensables pour ce poste."
    ),
    Offre(
        titre = "Chargé d'Audit Interne",
        entreprise = "Crédit Agricole",
        ville = "Montrouge",
        domaine = "Finance",
        duree = "6 mois",
        description = "Participation aux missions d'audit : revue des processus opérationnels, " +
            "identification des risques, rédaction de rapports de recommandations. " +
            "Bonne connaissance des normes comptables IFRS et capacité d'analyse critique " +
            "attendues. Stage de fin d'études Master 2 finance ou audit."
    )
)
