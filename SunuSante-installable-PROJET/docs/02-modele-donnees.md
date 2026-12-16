# 02 — Modèle de données

Source de vérité exécutable : [`database/01_schema.sql`](../database/01_schema.sql).

## 1. Démarche

On n'a pas repris la liste d'entités du cahier des charges telle quelle. On est partis des **invariants métier**
(voir `01-analyse-metier.md`, §7) et du vocabulaire des enquêtes. Résultat :

| Entité suggérée | Décision | Raison |
|---|---|---|
| utilisateur | **`compte_utilisateur`** | Sert *uniquement* à s'authentifier. Aucune donnée d'identité civile ni médicale. |
| patient | **`patient`** (la personne) **+ `dossier_patient`** (le dossier) | Le patient **n'a pas de compte** : l'accueil enregistre la personne et ses coordonnées, avec sa **préférence de contact** (email, SMS, appel). Le dossier a son propre cycle de vie (provisoire, validé, fusionné, archivé). |
| médecin / administrateur / accueil | `medecin`, `administrateur` | Profils reliés 1–1 à un compte du personnel ; l'agent d'accueil a un profil `administrateur` (nom, service) avec le rôle ACCUEIL. |
| spécialité / service | `specialite`, `service`, **`etablissement`** | Un médecin consulte parfois dans plusieurs lieux → le **lieu est porté par la plage**, pas seulement par le médecin. |
| disponibilité | **`plage_disponibilite`** + **`indisponibilite`** | La plage est la *règle* hebdomadaire ; l'indisponibilité est l'exception (congé, mission). |
| créneau | **`creneau`** matérialisé | Transposition du carnet papier ; support du verrouillage (ADR-002). |
| rendez-vous | `rendez_vous` | Rattaché au **dossier** (pas au compte) ; garde une copie de l'heure pour l'historique. |
| consultation | `consultation` + `prescription` + `consultation_addendum` | Clôture et addendum pour l'intégrité médico-légale. |
| suivi | RDV de type SUIVI **ou** **`suivi_a_programmer`** | Le médecin fixe le suivi : un créneau (RDV lié à la consultation) ou un délai ; dans ce cas la ligne attend que l'accueil prenne le RDV. |
| — | `antecedent`, `allergie` | Informations médicales structurées utiles au spécialiste. |
| notification | `notification` (outbox) | File d'envoi (email, SMS) + **liste d'appels** de l'accueil (canal APPEL) + trace. |
| historique/audit | `journal_audit` | Append-only. L'« historique médical » n'est pas une table : il se reconstruit à partir des consultations et RDV. |
| — | `role`, `permission`, `role_permission`, `code_verification`, `parametre` | Sécurité et paramétrage. |

## 2. Modèle conceptuel (entités et associations)

```mermaid
erDiagram
    ETABLISSEMENT ||--o{ SERVICE : "comprend"
    SPECIALITE ||--o{ MEDECIN : "exercée par"
    SERVICE ||--o{ MEDECIN : "rattache"
    ROLE ||--o{ COMPTE_UTILISATEUR : "attribué à"
    ROLE }o--o{ PERMISSION : "accorde"
    COMPTE_UTILISATEUR ||--o| MEDECIN : "se connecte"
    COMPTE_UTILISATEUR ||--o| ADMINISTRATEUR : "se connecte (admin, accueil)"
    COMPTE_UTILISATEUR ||--o{ CODE_VERIFICATION : "reçoit"
    PATIENT ||--|| DOSSIER_PATIENT : "possède"
    DOSSIER_PATIENT ||--o{ ANTECEDENT : "contient"
    DOSSIER_PATIENT ||--o{ ALLERGIE : "contient"
    DOSSIER_PATIENT ||--o{ RENDEZ_VOUS : "concerne"
    DOSSIER_PATIENT ||--o{ CONSULTATION : "contient"
    MEDECIN ||--o{ PLAGE_DISPONIBILITE : "définit"
    MEDECIN ||--o{ INDISPONIBILITE : "déclare"
    SERVICE ||--o{ PLAGE_DISPONIBILITE : "lieu de"
    PLAGE_DISPONIBILITE |o--o{ CRENEAU : "génère"
    MEDECIN ||--o{ CRENEAU : "possède"
    CRENEAU ||--o{ RENDEZ_VOUS : "porte (1 seul actif)"
    RENDEZ_VOUS |o--o| CONSULTATION : "donne lieu à"
    CONSULTATION |o--o{ RENDEZ_VOUS : "programme (suivi)"
    CONSULTATION ||--o| SUIVI_A_PROGRAMMER : "suivi par délai"
    SUIVI_A_PROGRAMMER |o--o| RENDEZ_VOUS : "programmé par l'accueil"
    RENDEZ_VOUS |o--o| RENDEZ_VOUS : "remplace (report)"
    CONSULTATION ||--o{ PRESCRIPTION : "contient"
    CONSULTATION ||--o{ CONSULTATION_ADDENDUM : "complétée par"
    COMPTE_UTILISATEUR |o--o{ NOTIFICATION : "personnel destinataire / appel passé par"
    RENDEZ_VOUS |o--o{ NOTIFICATION : "concerne"
```

## 3. Cardinalités clés (et pourquoi)

| Association | Cardinalité | Justification |
|---|---|---|
| Compte — Patient | aucune | Le patient n'a pas de compte (ADR-010) ; il est joint à ses coordonnées selon `preference_contact`. |
| Patient — Dossier | 1 — 1 | « Un patient = un dossier » (unicité `dossier_patient.patient_id`). |
| Médecin — Spécialité | n — 1 | Réalité majoritaire ; passage à n–n possible sans casser le reste. |
| Plage — Créneau | 0..1 — n | Un créneau exceptionnel n'a pas de plage. |
| Créneau — RDV | 1 — n, **dont 1 seul actif** | L'historique garde les RDV annulés sur ce créneau ; `creneau_actif_id UNIQUE`. |
| RDV — Consultation | 0..1 — 0..1 | Une consultation non programmée (V1.1) n'a pas de RDV. |
| Consultation — RDV de suivi | 1 — n | Le médecin peut programmer plusieurs suivis. |
| Consultation — Suivi à programmer | 1 — 0..1 | Au plus un suivi par délai par consultation (`consultation_id` unique). |

## 4. Modèle logique (tables, clés, contraintes)

Les clés primaires sont des entiers auto-incrémentés **techniques** ; les identifiants **métier** sont séparés
et uniques (`numero_dossier`, `reference` du RDV, `email`, `code` de spécialité).

| Table | PK | Clés étrangères | Contraintes métier en base |
|---|---|---|---|
| compte_utilisateur | id | role_id | email unique (téléphone NON unique : partagé en famille), ACTIF ⇒ mot de passe défini |
| patient | id | — | NIN unique, index (nom_norm, prénom_norm, date_naiss), précision de naissance JOUR/ANNÉE, **préférence EMAIL ⇒ email renseigné** (CHECK) |
| dossier_patient | id | patient_id, identite_verifiee_par, fusionne_vers_id | numero_dossier unique **et immuable (trigger)**, VALIDE ⇒ identité vérifiée, FUSIONNE ⇔ cible renseignée |
| doublon_suspect | id | dossier_id, dossier_similaire_id, traite_par | paire unique ; traité par l'administrateur |
| medecin | id | compte_id, specialite_id, service_id | compte unique, n° Ordre unique, durée 10–120 |
| plage_disponibilite | id | medecin_id, service_id | jour 1–7, fin > début, durée 10–120, dates cohérentes |
| creneau | id | medecin_id, service_id, plage_id, indisponibilite_id | **(medecin_id, debut_actif) unique** (NULL si SUPPRIMÉ), fin > début |
| rendez_vous | id | dossier, **(creneau, medecin)** composite, consultation_origine, remplace_rdv, cree_par, annule_par | **creneau_actif_id unique**, `creneau_actif_id ∈ {NULL, creneau_id}`, **statut actif ⇔ créneau occupé** (CHECK), référence unique |
| consultation | id | rendez_vous, dossier, medecin | rendez_vous_id unique, CLÔTURÉE ⇔ date de clôture, **non modifiable une fois clôturée (trigger)** ; idem prescriptions |
| role_permission | (role, permission) | role, permission | **trigger : aucune permission médicale pour ADMIN** |
| suivi_a_programmer | id | consultation, dossier, medecin, rendez_vous | consultation unique ; `rendez_vous_id` NULL tant que l'accueil n'a pas programmé |
| notification | id | compte, rendez_vous, traite_par | canal EMAIL / SMS / APPEL, **cle_dedoublonnage unique** (pas de rappel ni d'appel en double) |
| journal_audit | id | — (volontairement sans FK : l'audit survit à tout) | append-only par privilèges |

### Garantie « pas de double réservation » (défense en profondeur)
1. **Service** : vérifie statut, délais, horaires, quotas (message clair à l'utilisateur).
2. **Mise à jour conditionnelle** : `UPDATE creneau SET statut='RESERVE', version=version+1 WHERE id=? AND statut='LIBRE' AND version=?` → si 0 ligne, quelqu'un est passé avant.
3. **Contrainte unique** `rendez_vous.creneau_actif_id` : même un bug applicatif ne peut pas créer deux RDV actifs
   sur un créneau. (MySQL/MariaDB n'ont pas d'index unique partiel ; plusieurs `NULL` sont autorisés dans un index
   unique, ce qui émule exactement « unique parmi les RDV actifs ».)
4. **Unicité (médecin, début)** sur `creneau` et contrôle de chevauchement à la génération → pas de collision entre
   deux créneaux.

## 5. Index (et requêtes qu'ils servent)

| Index | Requête servie |
|---|---|
| `creneau (medecin_id, statut, debut)` | « créneaux libres du Dr X entre J et J+14 » (écran de réservation) |
| `rendez_vous (medecin_id, debut)` | agenda du jour / semaine / mois du médecin |
| `rendez_vous (dossier_id, debut)` | rendez-vous d'un patient (fiche de l'accueil) |
| `rendez_vous (statut, debut)` | rappels à envoyer, marquage automatique des absences |
| `notification (statut, canal, prochaine_tentative_le)` | file d'envoi du worker (email, SMS) et liste d'appels de l'accueil |
| `suivi_a_programmer (rendez_vous_id, a_partir_du)` | « Suivis à programmer » de l'accueil |
| `patient (nom_normalise, prenom_normalise, date_naissance)` | détection des homonymes, recherche par nom |
| `patient (telephone)` | recherche par téléphone au guichet |
| `medecin (specialite_id, actif)` | liste des médecins d'une spécialité |
| `journal_audit (horodatage)`, `(compte_id, horodatage)`, `(entite, entite_id)` | filtres de l'écran d'audit |

## 6. Conventions
- Noms en français, `snake_case`, singulier ; dates `DATETIME` en heure de Dakar (UTC+0, sans heure d'été) ;
  la JVM est forcée en `Africa/Dakar`.
- Aucune suppression physique de données métier : statuts (`DESACTIVE`, `ANNULE_*`, `SUPPRIME`, `ARCHIVE`).
- Pas de `ON DELETE CASCADE` : une suppression accidentelle ne doit jamais emporter un dossier médical.
- Compatibilité **MySQL 8** et **MariaDB 10.4** (celle fournie par XAMPP) : pas de `SKIP LOCKED`, pas de colonnes
  JSON, pas d'index partiel.

## 7. Scripts
| Fichier | Rôle |
|---|---|
| `database/00_creer_base.sql` | Supprime et recrée la base `sunusante` (dev uniquement) |
| `database/01_schema.sql` | Tables, contraintes, index |
| `database/02_donnees_reference.sql` | Rôles, permissions, paramètres, spécialités |
| `database/03_donnees_demo.sql` | Établissements, services, médecins, agent d'accueil, patients (email / SMS / appel), plages de démonstration |
| `database/installer-base.ps1` | Enchaîne les scripts et crée l'utilisateur MySQL applicatif à privilèges réduits |
