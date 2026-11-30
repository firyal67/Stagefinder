# StageFinder

Application Android de recherche et de suivi de stages, développée en Kotlin avec Android Studio.

---

## Prérequis

| Outil | Version recommandée |
|---|---|
| Android Studio | Hedgehog (2023.1.1) ou supérieur |
| JDK | 17 (livré avec Android Studio) |
| Android SDK | API 26 minimum, API 34 compileSdk |
| Gradle | 8.6 (téléchargé automatiquement via le wrapper) |

Aucune connexion à un service externe n'est nécessaire : l'application fonctionne **100 % hors ligne**.

---

## Ouvrir le projet

1. Cloner ou décompresser le projet dans un dossier local.
2. Ouvrir **Android Studio**.
3. Choisir **File → Open** et sélectionner le dossier racine `stagefinder/`.
4. Laisser Gradle synchroniser le projet (première ouverture : quelques minutes).

---

## Lancer l'application

### Sur émulateur

1. Dans Android Studio, ouvrir **Device Manager** (icône téléphone en haut à droite).
2. Créer un émulateur **API 26+** (ex. Pixel 6, API 34) si aucun n'existe.
3. Cliquer sur **Run ▶** (ou `Shift+F10`).

### Sur téléphone physique

1. Activer **Options développeur** → **Débogage USB** sur le téléphone.
2. Connecter le téléphone en USB.
3. Sélectionner le téléphone dans la liste des appareils Android Studio.
4. Cliquer sur **Run ▶**.

---

## Compiler un APK de débogage

```bash
./gradlew assembleDebug
```

Le fichier APK est généré dans :
```
app/build/outputs/apk/debug/app-debug.apk
```

---

## Lancer les tests unitaires

```bash
./gradlew test
```

Les rapports HTML sont dans :
```
app/build/reports/tests/testDebugUnitTest/index.html
```

---

## Structure du code

```
app/src/main/java/com/stagefinder/app/
│
├── StageFinderApplication.kt          # Application — initialise Room
│
├── data/
│   ├── model/
│   │   ├── Offre.kt                   # Entité Room : offre de stage
│   │   ├── Candidature.kt             # Entité Room : suivi candidature + enum StatutCandidature
│   │   └── CandidatureAvecOffre.kt    # Objet de jointure Room (@Relation)
│   ├── dao/
│   │   ├── OffreDao.kt                # DAO offres (Flow)
│   │   └── CandidatureDao.kt          # DAO candidatures (Flow)
│   └── database/
│       ├── AppDatabase.kt             # Singleton Room — callback pré-remplissage (22 offres)
│       └── Converters.kt              # TypeConverter : StatutCandidature ↔ String
│
├── repository/
│   ├── OffreRepository.kt             # Abstraction données offres
│   └── CandidatureRepository.kt       # Abstraction données candidatures
│
├── viewmodel/
│   ├── OffresViewModel.kt             # Filtre domaine + mot-clé (StateFlow → flatMapLatest)
│   ├── FavorisViewModel.kt            # Liste des favoris
│   ├── CandidaturesViewModel.kt       # CRUD candidatures + résultat ajout
│   └── DetailOffreViewModel.kt        # Chargement offre + toggle favori
│
└── ui/
    ├── MainActivity.kt                # NavHostFragment + BottomNavigationView
    ├── DetailOffreActivity.kt         # Détail offre + postuler + favori
    ├── ModifierCandidatureActivity.kt # Modifier statut / date / notes
    ├── OffresFragment.kt              # Onglet Offres
    ├── FavorisFragment.kt             # Onglet Favoris
    ├── CandidaturesFragment.kt        # Onglet Candidatures
    └── adapter/
        ├── OffreAdapter.kt            # RecyclerView offres (ListAdapter + DiffUtil)
        └── CandidatureAdapter.kt      # RecyclerView candidatures

app/src/test/java/com/stagefinder/app/
└── OffreRepositoryTest.kt             # Tests unitaires (filtre, favori, statuts)
```

---

## Fonctionnalités implémentées

| Code | Besoin | Statut |
|---|---|---|
| F1 | Afficher la liste des offres | ✅ |
| F2 | Afficher le détail d'une offre | ✅ |
| F3 | Filtrer les offres par domaine | ✅ |
| F4 | Rechercher par mot-clé (titre/entreprise) | ✅ |
| F5 | Ajouter / retirer des favoris | ✅ |
| F6 | Consulter la liste des favoris | ✅ |
| F7 | Ajouter une candidature depuis une offre | ✅ |
| F8 | Modifier le statut d'une candidature | ✅ |
| F9 | Ajouter date et notes à une candidature | ✅ |
| F10 | Consulter et supprimer les candidatures | ✅ |

---

## Choix techniques

- **MVVM** : séparation stricte UI ↔ ViewModel ↔ Repository ↔ Room.
- **Flow + LiveData** : les requêtes Room retournent des `Flow`, convertis en `LiveData` dans les ViewModels pour une observation simple depuis les Fragments.
- **ListAdapter + DiffUtil** : mises à jour animées et efficaces des listes.
- **Données hors ligne** : Room (SQLite) persiste favoris et candidatures après fermeture.
- **Pas de doublon** : index UNIQUE sur `offreId` dans la table `candidatures`.
- **Pré-remplissage** : 22 offres réalistes insérées au premier lancement via `RoomDatabase.Callback`.
