# 03 — Architecture

## 1. Vue d'ensemble

```
┌────────────────────────── Poste (Windows) ──────────────────────────┐
│  JavaFX 21 — MVC : vues FXML + CSS (thème AtlantaFX)                │
│   ├─ fxml/ + css/  VUES : un fichier .fxml par écran                │
│   ├─ controller.*  CONTRÔLEURS : un par vue (aucune règle métier)   │
│   ├─ model.*       MODÈLE : entités, énumérations, exceptions       │
│   ├─ service.*     règles métier, autorisations, transactions       │
│   ├─ dao.*         accès JDBC (requêtes préparées uniquement)       │
│   ├─ notification.*  outbox → worker → email / SMS ; liste d'appels │
│   └─ util.*        configuration, connexion, sécurité, session      │
└───────────────┬─────────────────────────────────────┬───────────────┘
                │ JDBC (HikariCP)                     │ SMTP 587 STARTTLS
        ┌───────▼────────┐                     ┌──────▼──────┐
        │ MySQL/MariaDB  │                     │ Gmail SMTP  │
        │ (XAMPP en dev) │                     └─────────────┘
        └────────────────┘
```

**Style** : application **2-tiers en couches** (postes JavaFX du réseau de l'hôpital → MySQL), dont l'interface suit le
patron **MVC** (Modèle – Vue FXML – Contrôleur, ADR-011). Pas de Spring ni d'ORM : l'équipe doit pouvoir lire chaque requête et chaque transaction (ADR-008). Trois
rôles se connectent : **accueil**, **médecin**, **administrateur** ; le patient n'utilise pas l'application
(ADR-010). La cible 3-tiers (serveur + site web patient) a été réalisée puis abandonnée : étiquette Git `v2-web`.

## 2. Architecture JavaFX

### Couches et règles de dépendance
| Couche | Contenu | Peut dépendre de |
|---|---|---|
| Vues (`resources/sn/sunusante/fxml`, `css`) | Un fichier `.fxml` par écran ou par page (structure, textes, boutons) et la feuille de style `app.css` | `controller` (déclaré par `fx:controller`) |
| `controller` | Un contrôleur par vue (`XxxController`), composants réutilisables (`Champ`, `Bandeau`, `Jauge`, `CaseACocher`, `Composants`), `Vues` (chargement des FXML), `Navigateur`, `Async` (tâches de fond) | `service`, `model` |
| `service` | Cas d'utilisation : `AuthService`, `PatientService` (dossier à l'accueil), `ReservationService`, `AppelsService`, `AgendaService`, `ConsultationService`, `RappelService`, `AdminService`, `AuditService`, `ParametreService` | `dao`, `model`, `util`, `notification` |
| `dao` | Accès JDBC (`XxxRepository`), un par agrégat | `model`, `util` |
| `model` | Entités, énumérations, exceptions métier, objets valeur (`NumeroDossier`, `Telephone`, `Email`) | rien |
| `util` | Configuration (`Configuration`), base de données (`BaseDeDonnees`, `TransactionManager`, `Sql`), sécurité (`PasswordHasher`, `Session`, `ControleAcces`, `PolitiqueMotDePasse`) | `model` |
| `notification` | `NotificationService` (choix du canal selon la préférence du patient), `CanalEmail`, `CanalSms`, `Gabarits`, `NotificationWorker` | `dao`, `model` |

Règle d'or : **un contrôleur n'exécute jamais de SQL et ne décide jamais d'une règle métier.** Il appelle un
service dans une `Task` (thread de fond) et met à jour l'écran sur le thread JavaFX.

### Transactions
`TransactionManager.executer(() -> …)` ouvre une connexion, `autoCommit=false`, la place dans un `ThreadLocal` que
les repositories réutilisent, puis `commit` ou `rollback`. Les cas d'utilisation critiques (nouveau patient =
patient + dossier + audit ; réservation = créneau + RDV + notification ; clôture = consultation + RDV de suivi ou
suivi à programmer + notification) sont **une seule transaction**.

### Navigation et écrans (MVC)
- `App` (JavaFX `Application`) + `Lanceur` (classe `main` séparée, nécessaire pour le JAR exécutable).
- `Contexte` assemble tous les objets (injection de dépendances manuelle).
- **Vue + contrôleur** : chaque écran est un fichier `fxml/Xxx.fxml` qui déclare son contrôleur
  (`fx:controller="sn.sunusante.controller.XxxController"`). `Vues.charger("Xxx", …)` lit le FXML et crée le
  contrôleur en lui passant ce qu'il demande dans son constructeur (contexte, navigateur, session, espace parent).
  La structure fixe (titres, champs, boutons) est dans le FXML ; les listes qui dépendent des données (rendez-vous,
  créneaux, résultats de recherche) sont remplies par le contrôleur.
- `Navigateur` affiche la connexion, le mot de passe oublié, puis l'**espace du rôle** : `EspaceAccueil.fxml`,
  `EspaceMedecin.fxml`, `EspaceAdmin.fxml` (barre latérale + zone de contenu ; base commune
  `EspaceBaseController`). Chaque entrée du menu charge une page FXML dans la zone de contenu.
- Déconnexion automatique après inactivité (filtre d'événements souris/clavier sur la scène).

## 3. Architecture MySQL

- **Base** `sunusante` (dev) et `sunusante_test` (tests d'intégration, recréée à chaque exécution).
- **Utilisateur applicatif** `sunusante_app@localhost` : `SELECT, INSERT, UPDATE` table par table ; **`SELECT,
  INSERT` seulement** sur `journal_audit` et `consultation_addendum` ; **aucun** `DELETE`, `DROP`, `ALTER`, `GRANT`.
  `root` n'est utilisé que par le script d'installation.
- **Connexion** : `jdbc:mysql://hôte:3306/sunusante` avec pilote MySQL Connector/J, pool HikariCP (10 connexions),
  `serverTimezone=Africa/Dakar`, `characterEncoding=UTF-8`. Passer à une base distante = changer l'URL
  (+ `sslMode=VERIFY_IDENTITY` pour une base distante, obligatoire).
- **Scripts versionnés** dans `database/` (numérotés) ; toute évolution = nouveau script `0N_*.sql`.
- **Sauvegarde** : `database/sauvegarder.ps1` (mysqldump quotidien horodaté, rotation 14 jours) ; **restauration**
  documentée et testée (`restaurer.ps1`). En production : sauvegarde chiffrée hors site.

## 4. Architecture des notifications (ADR-005)

```
Cas d'utilisation (transaction)                    Worker (toutes les 30 s, thread planifié ou processus autonome)
  réserver ─► INSERT rendez_vous                     1. Planifie les rappels : RDV CONFIRMÉS dont le début est dans
          ─► INSERT notification (EN_ATTENTE,           24 h / 3 h → INSERT notification avec clé RAPPEL_24H:<id>:<canal>
             canal = préférence du patient)              (unicité = pas de doublon, même avec plusieurs postes)
  COMMIT
                                                      2. Réserve un lot : UPDATE … SET statut='EN_COURS', verrou=<uuid>
                                                         WHERE statut='EN_ATTENTE' AND canal<>'APPEL'
                                                         AND prochaine_tentative_le<=NOW() LIMIT 20
                                                      3. Envoie via le canal (email ou SMS)
                                                      4. ENVOYEE, ou ECHEC avec nouvel essai (1 min, 5 min, 30 min, 2 h, 6 h)
                                                      5. Libère les verrous « EN_COURS » bloqués depuis > 10 min
```

- **Pourquoi l'outbox** : si Gmail est indisponible ou le réseau coupé (fréquent), la réservation réussit quand même
  et l'email part plus tard. Aucune notification n'est perdue, aucune n'est envoyée pour un RDV annulé (le worker
  revérifie le statut du RDV avant d'envoyer un rappel).
- **Choix du canal** : `NotificationService.prevenirPatient(...)` lit `patient.preference_contact` : EMAIL → un
  email ; SMS → un SMS de 160 caractères au plus (3 par numéro et par jour) ; APPEL → une ligne `canal='APPEL'` que
  le worker **ne prend jamais** : elle apparaît dans la **liste d'appels** de l'accueil (`AppelsService`), qui note
  « joint » (ENVOYEE, `traite_par` = l'agent) ou « pas de réponse » (nouvel essai 1 h plus tard, 3 essais).
- **Canaux techniques** :
  - `SmtpEmailSender` (Jakarta Mail) : `smtp.gmail.com:587`, STARTTLS obligatoire, authentification par
    **mot de passe d'application Google** (nécessite la validation en 2 étapes sur le compte Gmail expéditeur).
    Changer de fournisseur (Brevo, Mailjet, SES, serveur SMTP de l'hôpital) = changer 4 variables de configuration.
  - `ConsoleEmailSender` : mode développement sans identifiants (écrit l'email dans le journal).
  - `CanalSms` : `ConsoleSmsSender` (par défaut, démonstration : SMS écrit dans le journal) ou `OrangeSmsSender`
    (API « SMS Sénégal » d'Orange, `sms.mode=orange`, identifiants hors Git).
- **Contenu** : gabarits texte + HTML simple, en français ; jamais de diagnostic ; spécialité masquée si
  `specialite.sensible` ; toujours la référence du RDV, le lieu (service + localisation) et la consigne du jour J.
- **Où tourne le worker ?** En dev : dans l'application (thread démon). En exploitation : `java -cp sunusante.jar
  sn.sunusante.notification.WorkerAutonome` lancé comme tâche planifiée Windows sur le poste de l'accueil, pour que
  les rappels partent même si personne n'est connecté.

## 5. Architecture de sécurité

### Authentification
| Mesure | Détail |
|---|---|
| Hachage | **bcrypt**, coût 12 (≈ 250 ms) ; migration de coût possible (le coût est stocké dans le haché) |
| Politique | ≥ 10 caractères, ≤ 72 octets (limite bcrypt), liste noire (mots de passe courants, nom, téléphone) |
| Réinitialisation (mot de passe oublié) | Code à 6 chiffres, 15 min, 5 essais, 3 codes/heure, stocké en HMAC-SHA256 (clé hors base), usage unique, corps de l'email effacé après envoi ; message identique que l'email existe ou non (pas d'énumération de comptes) |
| Verrouillage | Progressif dès 5 échecs (1, 2, 4… min, max 15) ; bcrypt factice si email inconnu ; journalisé |
| Comptes | Uniquement le personnel, créés par l'admin **sans mot de passe** : le titulaire reçoit un code et choisit le sien. Double authentification : réalisée en V2 puis retirée (ADR-010), en perspective |
| Session | Objet `Session` en mémoire (compte, rôle, permissions) ; expiration après 15 min d'inactivité ; déconnexion efface la session et revient à l'écran de connexion |

### Autorisation (moindre privilège)
- Chaque méthode de service commence par `controleAcces.exiger(Permission.X)` puis, pour les données d'un patient,
  une **vérification de relation** : le médecin ne voit que les dossiers des patients ayant (eu) un RDV avec lui
  (R-ACC-1) ; l'accueil (`PATIENT_GERER`, `RDV_RESERVER_POUR_AUTRUI`, `APPELS_GERER`…) et l'administrateur n'ont
  **aucune** permission `donnee_medicale` (vérifié au démarrage et en base).
- Les requêtes des repositories « côté admin » ne sélectionnent **pas** les colonnes médicales.

### Protection des données
- **Injection SQL** : exclusivement `PreparedStatement` ; aucun SQL construit par concaténation de saisie.
- **Validation** : côté service (source de vérité) *et* côté UI (confort) : longueurs, formats (email, téléphone
  sénégalais, dates plausibles), listes fermées (ENUM).
- **Secrets** : jamais dans le code ni dans Git. Ordre de résolution : variable d'environnement
  (`SUNU_DB_PASSWORD`, `SUNU_SMTP_USER`, `SUNU_SMTP_PASSWORD`…) → fichier `config/application.local.properties`
  (ignoré par Git) → valeurs par défaut non sensibles de `application.properties`.
- **Journalisation** : `journal_audit` pour les actions métier (connexion, échec, lecture de dossier médical,
  réservation, annulation, clôture, modification de paramètre, changement de statut de compte) ; logs techniques
  (Logback) **sans** donnée médicale ni mot de passe ni code.
- **Chiffrement** : V1 en local sans TLS base (même poste). Toute base distante : TLS obligatoire. Chiffrement du
  disque (BitLocker) recommandé sur les postes. Chiffrement applicatif de colonnes : évalué, reporté (gestion de
  clés hors de portée de la V1 ; ADR-001 documente le risque).

### Menaces principales et réponses (STRIDE résumé)
| Menace | Réponse V1 | Reste à faire avant production |
|---|---|---|
| Compte du personnel compromis | bcrypt, verrouillage, inactivité, audit des lectures | 2FA, alertes sur lectures massives |
| Usurpation d'identité d'un patient | Pièce vérifiée à l'accueil, homonymes signalés, dossier provisoire visible | — |
| Accès direct à la base depuis un poste | Utilisateur MySQL restreint, pas de `root`, base non exposée hors réseau | Serveur d'application (cf. `v2-web`) : aucun identifiant base sur les postes |
| Curiosité interne (admin) | Pas de permission médicale, audit | Revue périodique du journal |
| Fuite par email / SMS | Aucun contenu clinique, spécialité et médecin masqués si sensible | — |
| Perte de données | Sauvegarde quotidienne + restauration testée | Sauvegarde hors site chiffrée |
| Répudiation d'un acte médical | Clôture + addendum + audit horodaté | Signature électronique (hors périmètre) |

### Cadre réglementaire (à confirmer avant tout usage réel)
À vérifier **auprès de sources officielles** (textes au Journal officiel, site de la CDP) — ce document n'est pas
un avis juridique :
- **Loi n° 2008-12 du 25 janvier 2008** sur la protection des données à caractère personnel : les données de santé
  sont des données sensibles ; formalités préalables auprès de la **Commission de Protection des Données
  Personnelles (CDP)** ; droits d'accès, de rectification et d'opposition des patients. Vérifier si un texte plus
  récent la remplace ou la complète.
- **Secret médical** : Code pénal (article relatif au secret professionnel) et **Code de déontologie médicale**.
- Règles de conservation des dossiers médicaux applicables aux établissements publics de santé (réforme
  hospitalière, textes du ministère de la Santé).
- Hébergement des données de santé : exigences éventuelles de localisation / d'agrément.
- Droit du patient d'accéder à son dossier complet : sans espace patient, il s'exerce par une demande auprès de
  l'établissement (procédure à définir avec le service des archives médicales).
