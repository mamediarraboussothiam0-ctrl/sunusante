# SunuSanté

Gestion du parcours **PATIENT → DOSSIER → RENDEZ-VOUS → CONSULTATION → SUIVI** dans les hôpitaux sénégalais :
une application **JavaFX + MySQL** pour l'**accueil**, les **médecins** et l'**administration**. Conçue à partir de deux
enquêtes de terrain à Thiès (Hôpital Saint Jean de Dieu, Hôpital de Base Militaire).

**Le patient n'a pas de compte.** À sa première visite, l'agent d'accueil crée son dossier (pièce d'identité en main)
et lui donne rendez-vous ; ensuite le patient est prévenu **par email, par SMS ou par un appel de l'accueil**, selon
ce qu'il a choisi. Le médecin fixe le rendez-vous de suivi en fin de consultation.

- Dossier d'analyse et de conception : [`docs/00-INDEX.md`](docs/00-INDEX.md)
- Décisions techniques : [`docs/decisions/ADR.md`](docs/decisions/ADR.md) — la version finale est décrite par l'**ADR-010**

## Fonctionnalités

| Rôle | Ce qu'il fait |
|---|---|
| **Agent d'accueil** | Recherche d'un patient (nom, téléphone, n° de dossier) · création du dossier à la première visite (alerte doublon) · coordonnées et préférence de contact · prise de rendez-vous (spécialité → médecin → jour → heure), déplacement, annulation · rendez-vous du jour et arrivées · **suivis à programmer** · **liste d'appels** (rappels de la veille, rendez-vous annulés par l'hôpital) |
| **Médecin** | Disponibilités (plages, créneaux générés sur 8 semaines, absences avec reprogrammation), journée de consultation, dossier médical (accès limité à la relation de soins), consultation (brouillon auto, clôture, addendum), **rendez-vous de suivi** (créneau tout de suite ou délai « dans 3 mois » confié à l'accueil) |
| **Administrateur** | Tableau de bord, médecins, **agents d'accueil**, spécialités et services, comptes, doublons de dossiers, paramètres, journal d'audit + export CSV. Aucun accès au contenu médical. |

Rappels automatiques la veille et le jour même (email / SMS), un appel la veille pour les patients qui le préfèrent ;
rendez-vous non honorés marqués « absent » ; tout est tracé dans le journal d'audit.

## Prérequis (déjà installés sur le PC de développement)

| Outil | Version | Emplacement |
|---|---|---|
| JDK Temurin | 21 | `C:\Program Files\Eclipse Adoptium` |
| Maven | 3.9.9 | `%USERPROFILE%\tools\apache-maven-3.9.9` (dans le PATH utilisateur) |
| XAMPP (MariaDB 10.4 + phpMyAdmin) | 8.2.12 | `C:\xampp` — MySQL n'écoute que sur `127.0.0.1` |

## Installation et lancement

1. Démarrer **MySQL** dans le panneau de contrôle XAMPP (`C:\xampp\xampp-control.exe`).
2. Créer la base, l'utilisateur applicatif et les secrets locaux (à refaire après une mise à jour du schéma) :
   ```powershell
   .\database\installer-base.ps1 -AvecDemo
   ```
   - génère `config/application.local.properties` (mot de passe MySQL applicatif, clé HMAC), **jamais versionné** ;
   - crée `sunusante_app@localhost` avec des droits minimaux (pas de DELETE, audit en ajout seul).
3. Construire puis lancer l'application (ou double-cliquer sur `SunuSante.bat`) :
   ```powershell
   mvn package -DskipTests
   .\SunuSante.bat
   ```
4. Lancer les tests (MySQL démarré ; base `sunusante_test` recréée automatiquement) — 102 tests :
   ```powershell
   mvn test
   ```

### Sur un autre PC (sans Maven)

Décompresser le paquet `SunuSante-installable.zip` (projet + `target\sunusante.jar` déjà construit), installer
Java 21 et XAMPP, démarrer MySQL, puis double-cliquer sur **`INSTALLER.bat`** (une seule fois) et sur
**`SunuSante.bat`**. Pas à pas : [`COMMENT-INSTALLER.txt`](COMMENT-INSTALLER.txt).

## Comptes de démonstration

Personnes fictives. Mot de passe commun : **`Demo-SunuSante-2026`** (données de démo uniquement).

| Rôle | Email |
|---|---|
| Agent d'accueil | `accueil@sunusante.test` |
| Médecin (cardiologie) | `c.diallo@sunusante.test` |
| Administrateur | `admin@sunusante.test` |

Patients de démonstration (sans compte) : Mame Diarra Thiam (prévenue par email), Ibrahima Ndoye (SMS),
Awa Faye (appel de l'accueil).

## Emails et SMS

- **Emails** : `email.mode=console` par défaut (écrits dans le journal). Envoi réel par Gmail :
  `.\config\configurer-email.ps1` puis `.\config\tester-email.ps1 adresse@gmail.com` (mot de passe d'application
  Google, jamais dans le code ni dans Git).
- **SMS** : `sms.mode=console` par défaut — les SMS s'affichent dans `logs\sunusante.log`, idéal pour une
  démonstration. Envoi réel : `sms.mode=orange` et les identifiants de l'API « SMS Sénégal » d'Orange
  (`sms.orange.client_id`, `sms.orange.client_secret`, `sms.orange.expediteur`) dans `config\application.local.properties`.
- **Appels** : rien à configurer ; ils apparaissent dans « Appels à passer » de l'espace Accueil.

## Architecture en bref

```
ui (JavaFX en MVC : Vue FXML ⇄ Contrôleur)   accueil · médecin · admin
        ↓
service (règles métier, autorisations, transactions)  →  repository (JDBC, requêtes préparées)  →  MySQL
        ↘ notification (outbox : email · SMS · appel)  →  worker (SMTP / SMS)   · liste d'appels de l'accueil
```
Interface en **MVC** (ADR-011, [`docs/10-mvc-javafx.md`](docs/10-mvc-javafx.md)) : chaque écran = une Vue FXML + son
contrôleur (`fx:controller`) ; le Modèle, ce sont les services. Aucun SQL ni règle métier dans les écrans. Invariants critiques garantis aussi par la base
(triggers, contraintes : numéro de dossier immuable, consultation clôturée non modifiable, un seul rendez-vous par
créneau, aucune permission médicale pour l'administrateur).

## Historique

- **V1** (sprints 0 à 7) : parcours complet avec comptes patients.
- **V2** (étiquette Git `v2-web`) : serveur HTTP, site web patient, double authentification, personnes à charge, SMS —
  **non retenue** (ADR-010) ; conservée comme perspective.
- **Version finale** : JavaFX seul, parcours organisé par l'accueil, patient prévenu par email, SMS ou appel.

## Avant toute utilisation avec de vrais patients

Ce projet est au stade de **développement / démonstration** (projet de licence). Avant un usage réel :
mettre en place sauvegardes chiffrées et restauration testée (`database\sauvegarder.ps1`, `restaurer.ps1`), retirer
les comptes de démonstration, et vérifier les obligations réglementaires auprès des sources officielles (loi
n° 2008-12 sur les données personnelles, Commission de Protection des Données Personnelles, secret médical).
