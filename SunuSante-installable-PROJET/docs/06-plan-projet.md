# 06 — Roadmap, structure, tests, dépendances, organisation

## 1. Roadmap (développement fonctionnalité par fonctionnalité)

Chaque sprint se termine par : tests verts → vérification d'intégration → documentation mise à jour.

| Sprint | Contenu | Critère de fin |
|---|---|---|
| **0 — Fondations** | Analyse (ce dossier), XAMPP/MySQL, Maven, schéma + données de référence, utilisateur MySQL restreint, squelette JavaFX, configuration, pool, transactions, audit | `mvn test` vert ; l'application s'ouvre et se connecte à MySQL |
| **1 — Comptes & dossier** | Inscription patient (compte + patient + dossier en 1 transaction), anti-doublon, numéro de dossier, vérification email par code, connexion, verrouillage, déconnexion, inactivité | Un patient s'inscrit avec une vraie adresse Gmail, reçoit son code, se connecte, voit son numéro de dossier |
| **2 — Agenda médecin** | Plages, génération de créneaux, blocage/déblocage, créneau exceptionnel, indisponibilité | Un médecin configure « lundi 08h–12h / 30 min » et voit 8 créneaux par lundi sur 8 semaines |
| **3 — Réservation patient** | Recherche spécialité → médecin → jour → heure → confirmation ; toutes les règles R-RDV ; tableau de bord patient ; annulation, report | Test de concurrence : 2 réservations simultanées du même créneau → 1 seule réussit |
| **4 — Notifications** | Outbox, worker, Gmail SMTP, gabarits, rappels J-1 / H-3, notifications in-app | Email de confirmation et rappel reçus sur une vraie boîte Gmail |
| **5 — Consultation & suivi** | Journée du médecin, arrivée/absence, dossier médical, consultation, clôture, addendum, suivi | Parcours complet PATIENT → DOSSIER → RDV → CONSULTATION → SUIVI démontré |
| **6 — Administration** | Médecins, spécialités, services, comptes, paramètres, statistiques, audit, fusion de doublons | Un admin crée un médecin qui peut se connecter et ouvrir son agenda |
| **7 — Finition** | Sauvegarde/restauration, JAR exécutable, guide utilisateur, tests d'utilisabilité (5 patients, 2 médecins) | Livrable installable sur un autre PC |
| **V2** (étiquette `v2-web`) | Serveur HTTP (3-tiers), site web patient, 2FA, personnes à charge, SMS | Réalisée, testée par le porteur, **non retenue** (ADR-010) |
| **Version finale** | Retrait de l'espace patient et de la 2FA ; espace **accueil** (dossier à la première visite, RDV, arrivées, suivis à programmer, liste d'appels) ; préférence de contact email / SMS / appel ; suivi par créneau **ou** délai ; comptes d'agents d'accueil | Parcours ACCUEIL → DOSSIER → RDV → CONSULTATION → SUIVI démontré ; 82 tests verts |
| **Interface MVC** (ADR-011) | Les 26 écrans en MVC : Vues FXML, contrôleurs `fx:controller`, Modèle = services ; composants FXML ; tests des contrôleurs sur les vrais écrans | 102 tests verts ; chaque FXML se charge (test automatique) |
| **Perspectives** | Site web / borne patient (reprise de `v2-web`), 2FA du personnel, appels vocaux automatiques, mode quota, wolof | — |

## 2. Structure du projet

```
SunuSante/
├── pom.xml
├── README.md
├── .gitignore                      # exclut config/application.local.properties, target/, sauvegardes
├── config/
│   ├── application.properties       # valeurs par défaut NON sensibles (versionné)
│   └── application.local.properties.exemple
├── database/                        # scripts SQL numérotés + installation + sauvegarde
├── docs/                            # ce dossier d'analyse + decisions/ (ADR)
└── src/
    ├── main/java/sn/sunusante/
    │   ├── App.java, Lanceur.java, Contexte.java
    │   ├── config/        Configuration
    │   ├── db/            BaseDeDonnees (HikariCP), TransactionManager, ScriptSql
    │   ├── domain/        entités, énumérations, objets valeur, exceptions métier
    │   ├── repository/    repositories JDBC
    │   ├── service/       cas d'utilisation
    │   ├── security/      PasswordHasher, Session, ControleAcces, Validation
    │   ├── notification/  canaux, gabarits, worker
    │   └── ui/            MVC (ADR-011) : mvc/, composants/, auth/, accueil/, medecin/, admin/ (contrôleurs FXML)
    ├── main/resources/
    │   ├── sn/sunusante/ui/**/*.fxml (28 vues FXML), sn/sunusante/ui/app.css, sn/sunusante/mots-de-passe-interdits.txt
    │   └── logback.xml
    └── test/java/sn/sunusante/      tests unitaires + tests d'intégration MySQL
```

## 3. Plan de tests

| Niveau | Outil | Portée | Exemples |
|---|---|---|---|
| Unitaire | JUnit 5 | Domaine, validation, sécurité, calculs | numéro de dossier (Luhn), téléphone sénégalais, politique de mot de passe, génération des créneaux (08h–12h / 30 min → 8), machine à états du RDV |
| Intégration | JUnit 5 + MySQL local (`sunusante_test` recréée) | Services + repositories + contraintes | création du dossier par l'accueil (homonymes, NIN en double, préférence email sans adresse), double réservation concurrente (2 threads), déplacement / annulation qui libèrent le créneau, indisponibilité → à reprogrammer, canal choisi par le patient (email, SMS, appel), liste d'appels (joint, 3 essais), suivi par créneau et **suivi par délai programmé par l'accueil**, dédoublonnage des rappels, permissions (admin et accueil refusés sur le dossier médical) |
| Notification | `ConsoleEmailSender` en test ; Gmail réel en recette manuelle | Gabarits, absence de contenu clinique | aucun champ `diagnostic` dans le corps ; spécialité sensible masquée |
| Sécurité | Tests dédiés + revue | Injection, énumération, verrouillage | saisie `' OR 1=1 --` ; message identique email inconnu/connu ; 6e tentative refusée |
| Interface | Recette manuelle guidée (checklist) | Parcours des 3 rôles (accueil, médecin, admin) | scénario de bout en bout, écran 1366×768 |
| Utilisabilité | Test avec des agents d'accueil | Parcours accueil | nouveau patient + RDV < 3 min sans aide |
| Sauvegarde | Script | Restauration | sauvegarde → base vidée → restauration → comptes identiques |

Les tests d'intégration sont **ignorés automatiquement** (et non en échec) si MySQL n'est pas démarré.

## 4. Dépendances

| Composant | Version | Rôle | État sur le PC |
|---|---|---|---|
| JDK Temurin | 21 LTS | Compilation / exécution | ✅ présent (21.0.12) |
| Maven | 3.9.9 | Build | ✅ installé dans `%USERPROFILE%\tools`, ajouté au PATH |
| XAMPP | 8.2.12 (MariaDB 10.4, phpMyAdmin) | Base de développement | installé via winget |
| OpenJFX | 21.0.x | Interface | via Maven |
| MySQL Connector/J | 9.x | Pilote JDBC | via Maven |
| HikariCP | 6.x | Pool de connexions | via Maven |
| at.favre.lib bcrypt | 0.10.x | Hachage des mots de passe | via Maven |
| Eclipse Angus Mail (Jakarta Mail) | 2.x | SMTP Gmail | via Maven |
| Jackson Databind | 2.x | Lecture des réponses JSON de l'API SMS d'Orange | via Maven |
| AtlantaFX | 2.x | Thème moderne | via Maven |
| Ikonli (Material 2) | 12.x | Icônes | via Maven |
| SLF4J + Logback | 2.x / 1.5.x | Journaux techniques | via Maven |
| JUnit Jupiter | 5.11.x | Tests | via Maven |

## 5. Organisation en agents spécialisés

| Agent | Mission | Vérifie avant de livrer |
|---|---|---|
| Architecture | Garde les couches et les dépendances, arbitre les ADR | Aucun SQL dans `ui`, aucun JavaFX dans `service` |
| MySQL | Schéma, scripts, index, privilèges, sauvegarde | Scripts rejouables sur base vide ; tests d'intégration verts |
| Logique métier | Services, règles R-*, machine à états | Chaque règle a au moins un test |
| Sécurité | Authentification, autorisations, audit, revue | Aucun secret dans Git ; aucune permission médicale pour ADMIN ni ACCUEIL |
| JavaFX | Écrans, navigation, tâches asynchrones | Pas d'appel base sur le thread UI |
| UI/UX | Parcours, CSS, textes, accessibilité | Checklist UX du §4 de `04-ux-ui.md` |
| Notifications | Outbox, worker, canaux (email, SMS, appel), gabarits | Pas de contenu clinique ; dédoublonnage ; SMS ≤ 160 caractères |
| Tests | Plan, tests unitaires et d'intégration, recette | `mvn test` vert |
| Documentation | README, ADR, guide d'installation et d'utilisation | Documentation à jour à chaque sprint |

**Règle de décision (conseil de 3)** : toute décision technique ou métier importante est présentée à au moins trois
agents concernés, avec plusieurs options ; la décision, ses risques et son impact sont consignés dans
`docs/decisions/`.
