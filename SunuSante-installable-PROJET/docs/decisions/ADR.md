# Registre des décisions (ADR)

Chaque décision importante suit la règle du projet : **problème → options → revue par au moins 3 agents → choix →
risques → impact**. Revue du 27/09/2026 : agents **Sécurité**, **MySQL / logique métier**, **UI/UX + architecture
JavaFX** (rapports résumés en fin de document). Les corrections qu'ils ont demandées sont intégrées ci-dessous.

---

## ADR-001 — Architecture 2-tiers en V1, 3-tiers en V2
- **Problème** : l'application doit tourner sur un PC avec XAMPP, mais des postes clients connectés directement à
  MySQL détiennent des identifiants de base.
- **Options** : (a) JavaFX → API REST → MySQL dès la V1 ; (b) JavaFX → MySQL avec couche service stricte ;
  (c) application web.
- **Décision** : (b) en V1, (a) en V2. Les écrans n'appellent que des services ; les services ne renvoient ni
  `Connection`, ni `ResultSet`, ni objet JavaFX (migration HTTP possible sans toucher aux écrans).
- **Conditions de la revue (acceptées)** :
  - utilisateur MySQL `sunusante_app` à **privilèges table par table**, sans DELETE/DROP/ALTER/GRANT, audit en
    INSERT seul (`database/installer-base.ps1`, **vérifié** par test manuel : DELETE/UPDATE sur l'audit refusés) ;
  - MySQL n'écoute que sur `127.0.0.1` (`my.ini` : `bind-address`) ;
  - V1 déployée **uniquement sur des postes maîtrisés** (hôpital, démonstration). Un patient ne doit jamais installer
    le client lourd chez lui : **la prise de RDV depuis le domicile nécessite la V2** (API + client web/mobile) ;
  - multi-postes : TLS obligatoire vers MySQL ; **aucun usage avec des données réelles avant la V2**.
- **Risque résiduel** : un poste compromis donne accès aux données. Documenté comme bloquant pour la production.

## ADR-002 — Plage (règle) → Créneau (matérialisé) → Rendez-vous
- **Options** : créneaux calculés à la volée ; créneaux matérialisés ; hybride.
- **Décision** : hybride. La plage est la règle, le créneau une ligne régénérable, le RDV réserve un créneau.
- **Corrections issues de la revue** :
  - `creneau.debut_actif` (NULL si SUPPRIME) + `UNIQUE(medecin_id, debut_actif)` : un créneau supprimé ne bloque
    plus une régénération à la même heure (**testé**) ;
  - chevauchements de durées différentes : toute écriture d'agenda commence par `SELECT … FROM medecin … FOR UPDATE`
    puis contrôle `debut < :fin AND fin > :debut` (Sprint 2) ;
  - `CHECK` liant le statut du RDV à `creneau_actif_id` : un RDV annulé/à reprogrammer libère forcément le créneau
    (**testé**) ;
  - clé étrangère composite `(creneau_id, medecin_id)` : un RDV ne peut pas pointer le créneau d'un autre médecin ;
  - réservation : verrou `FOR UPDATE` sur le dossier du patient (règles « 1 RDV actif par médecin », « pas de
    chevauchement ») ; interblocages rejoués automatiquement (3 essais) par `TransactionManager` ;
  - `creneau.indisponibilite_id`, `rendez_vous.prioritaire_jusqua` : reprogrammation prioritaire traçable.

## ADR-003 — Sécurité proportionnée au rôle
- **Décision** : bcrypt (coût 12) ; mot de passe ≥ 10 caractères + liste noire + refus du nom/email/téléphone
  (NIST 800-63B) ; vérification de l'email par code ; 2FA médecins/admin en V1.1 (**avant toute donnée réelle**).
- **Corrections issues de la revue** :
  - **anti-énumération** : réponses identiques (inscription, mot de passe oublié, échec de connexion), bcrypt factice
    pour un email inconnu, alerte au vrai titulaire en cas d'inscription avec son adresse (1 par jour maximum) ;
  - **codes** : HMAC-SHA256 avec clé serveur hors base (`securite.cle_hmac`), 5 essais, 15 min, 3 codes/heure,
    un nouveau code invalide les précédents ; **les essais ratés sont validés en base avant l'erreur** (sinon un
    rollback les effaçait : défaut réel trouvé et corrigé, **testé**) ;
  - **verrouillage progressif** (1, 2, 4, 8… min plafonné à 15) au lieu d'un verrou dur qu'un tiers pourrait
    déclencher exprès sur le compte d'un médecin en consultation ;
  - comptes médecins créés par l'admin **sans mot de passe** : le médecin reçoit un code et choisit lui-même son
    mot de passe (l'admin ne peut pas se faire passer pour lui).

## ADR-004 — Identité, numéro de dossier et doublons
- **Décision** : numéro opaque `SS-000123-0` (clé de Luhn, détecte toute faute sur un chiffre — **testé sur 2 000
  numéros**), immuable (**trigger**). Dossier PROVISOIRE → VALIDE après vérification de la pièce d'identité
  (`CHECK` : VALIDE exige une date de vérification).
- **Corrections issues de la revue** :
  - le **téléphone n'est plus unique** (souvent partagé en famille) ;
  - refus en ligne seulement si même identité **et** même téléphone, ou même NIN ; un simple homonyme crée le
    dossier et un **signalement** (`doublon_suspect`) pour l'administrateur (**testé**) ;
  - dates approximatives (« né vers 1960 ») : `precision_naissance = ANNEE`, rapprochement par année (**testé**) ;
  - normalisation des noms : N'Diaye = Ndiaye = NDIAYE (**testé**) ; `nom_naissance` pour le nom de jeune fille.
- **Limite V1** : un patient sans email passe par l'accueil (personne + dossier sans compte, prévu par le modèle).

## ADR-005 — Notifications : outbox + worker, Gmail SMTP
- **Décision** : table `notification` alimentée dans la transaction métier ; worker (thread de l'appli ou
  `WorkerAutonome`) ; Jakarta Mail, STARTTLS obligatoire, mot de passe d'application Google ; SMS en interface (V2).
- **Corrections issues de la revue** : envoi **immédiat** pour les codes (réveil du worker, **vérifié** : < 1 s) ;
  **corps effacé après envoi** pour les codes (**testé**), code absent de l'objet de l'email ; mode console refusé
  en production ; `INSERT IGNORE` proscrit (il masquait aussi les violations de clé étrangère) ; seul le poste du
  worker détient le secret SMTP ; spécialité sensible → email anonymisé (médecin et service masqués aussi).

## ADR-006 — Créneaux horaires indicatifs en V1 (quota en V2)
- **Décision** : heure indicative de présentation + consigne « 15 min avant ». Le mode quota (V2) utilisera un rang
  dans l'unicité : `UNIQUE(medecin_id, debut_actif, rang)`.

## ADR-007 — Deux niveaux de lecture de la consultation, clôture immuable
- **Décision** : notes cliniques (médecins autorisés) / résumé patient ; partage explicite du diagnostic et des
  prescriptions ; clôture puis addendum.
- **Révision (ADR-010)** : sans espace patient, le « partage » n'a plus d'objet et est retiré ; le bloc « Pour le
  patient » et l'ordonnance sont remis au patient en fin de consultation.
- **Corrections issues de la revue** : l'immutabilité est garantie **par la base** (triggers sur `consultation` et
  `prescription`, **testés**) ; aucune permission médicale attribuable au rôle ADMIN (**trigger, testé**) ;
  accès médecin limité aux RDV ARRIVÉ / EN_CONSULTATION / TERMINÉ (ou CONFIRMÉ dans les 48 h) ; un RDV de suivi ne
  se crée que depuis une consultation (Sprint 5) ; brouillon enregistré automatiquement toutes les 30 s.

## ADR-008 — Pile technique (révisée)
- **Décision** : Java 21, JavaFX 21 + AtlantaFX + Ikonli, JDBC + HikariCP (délai de connexion 5 s), bcrypt,
  Jakarta Mail (Angus), SLF4J/Logback, JUnit 5, scripts SQL versionnés. Pas de Spring, pas d'ORM.
- **Révision** : vues écrites **en Java** plutôt qu'en FXML. Raisons : écrans dynamiques (assistant, cartes,
  grilles de créneaux), vérification à la compilation, pas de réflexion à configurer pour le JAR. SceneBuilder
  n'est pas utilisé.
- **Révision 2 (ADR-011)** : vues en **FXML** avec le modèle MVC ; SceneBuilder peut ouvrir tous les écrans.
- **Vérifié** : MySQL Connector/J 9.1 fonctionne avec MariaDB 10.4.32 (XAMPP) ; pièges JavaFX rencontrés et
  corrigés (focus initial, libellé de case tronqué, barres de progression peu lisibles → jauge à segments, fenêtre
  plus haute que l'écran avec mise à l'échelle 150 %).

## ADR-009 — Une seule horloge
- **Problème** (trouvé par les tests) : les dates calculées en Java et les `CURRENT_TIMESTAMP` de MySQL divergeaient.
- **Décision** : toute date utilisée par une règle métier est fournie par l'horloge applicative (`Clock`, fuseau
  `Africa/Dakar`) ; la connexion MySQL est en `time_zone = '+00:00'` (Dakar = UTC+0 sans heure d'été).

## ADR-010 — Version finale : application JavaFX seule, parcours organisé par l'accueil (28/09/2026)
- **Contexte** : la V2 (serveur HTTP, site web patient, double authentification TOTP, personnes à charge, SMS
  en libre-service) fonctionnait, mais le porteur du projet l'a testée et juge qu'elle ne correspond ni au terrain
  ni au niveau attendu (licence 3). Dans les deux hôpitaux enquêtés, la plupart des patients passent au guichet ;
  beaucoup n'ont pas de smartphone ni d'adresse email, et l'hôpital n'a pas de serveur exposé sur Internet.
- **Décision** : une **seule application JavaFX** sur le réseau de l'hôpital, trois rôles : **agent d'accueil**,
  **médecin**, **administrateur**. **Le patient n'a pas de compte.**
  - À la **première visite**, l'agent crée le dossier, pièce d'identité en main (dossier VALIDE d'emblée, numéro
    SS-000123-4) ; homonymes montrés avant création (anti-doublon), confirmés puis signalés à l'administrateur.
  - L'agent **prend, déplace, annule** les rendez-vous (au guichet ou au téléphone), note les **arrivées**.
  - Le médecin programme le **suivi** en clôturant la consultation : un créneau de son agenda (rendez-vous créé
    tout de suite) ou un délai (« dans 3 mois ») que l'accueil programmera dès que l'agenda sera ouvert.
  - Le patient est prévenu selon **sa préférence** notée sur sa fiche : **email** (confirmation, rappel la veille
    et le jour même), **SMS** (mode démonstration par défaut, Orange Sénégal en option) ou **appel** : l'agent a
    chaque jour une **liste d'appels** (rappel de la veille, rendez-vous annulé par l'hôpital, suivi programmé),
    note « joint » ou « pas de réponse » (3 essais).
- **Conseil (3 agents)** :
  - *Architecture* : retour au 2-tiers en couches (écrans → services → dépôts JDBC → MySQL) ; une seule classe par
    service (plus d'interfaces « locale / distante » sans utilité) ; la file de messages (outbox) gère les trois
    canaux, dont l'appel, qui n'est jamais envoyé automatiquement.
  - *Métier / UX* : l'accueil est au centre du parcours réel ; un seul écran « Aujourd'hui » pour le guichet ;
    la fiche patient regroupe coordonnées, préférence de contact, rendez-vous et suivis à programmer.
  - *Sécurité* : surface d'attaque réduite (aucun port ouvert hors MySQL local, plus de mots de passe patients à
    protéger) ; l'accueil n'a **aucune** permission médicale ; toutes les actions sont tracées (qui a créé le
    dossier, vu la pièce, réservé, passé l'appel). La double authentification est retirée (choix du porteur :
    démonstration plus simple) ; elle reste citée en perspective.
- **Conséquences** : ADR-001 (cible 3-tiers) et les ADR-V2 sont **abandonnés** ; le code V2 reste consultable sous
  l'étiquette Git `v2-web` (perspectives du mémoire). Schéma : `patient` sans compte + `preference_contact` ;
  canal `APPEL` dans `notification` ; table `suivi_a_programmer`.

## ADR-011 — Interface en MVC avec des vues FXML (30/09/2026)
- **Contexte** : le projet sert aussi à évaluer la maîtrise de JavaFX (cours de Java), en particulier le modèle
  **MVC**. Les écrans étaient des classes Java qui mélangeaient mise en page et logique d'écran.
- **Options** : (a) garder les vues en Java ; (b) **MVC JavaFX** : Vue = FXML, Contrôleur = classe `fx:controller`,
  Modèle = services ; (c) MVP (Vue passive + Presenter), essayé puis écarté : ce n'est pas le modèle demandé.
- **Décision** : (b), sur **tous** les écrans (26).
  - Chaque écran : `Xxx.fxml` (Vue) + `XxxController` (Contrôleur : champs `@FXML`, gestionnaires `onAction`).
  - Le Modèle est inchangé : services métier, domaine, repositories. Le contrôleur l'appelle en arrière-plan
    (`Taches` → `Task`) et met à jour la Vue ; il ne contient ni SQL ni règle métier.
  - Le contrôleur est construit par le code avec ses services, puis charge sa Vue (fabrique de contrôleurs du
    `FXMLLoader`, `ui/mvc/ControleurFx`).
- **Conseil (3 agents)** :
  - *Architecture* : séparation nette Vue / Contrôleur / Modèle ; les règles restent dans le Modèle, testé sans écran.
  - *Tests* : les contrôleurs clés (connexion, nouveau patient, prise de RDV, consultation et suivi) sont testés avec
    leur vraie Vue FXML ; les boîtes de dialogue passent par l'interface `Dialogues` (remplaçable en test) ; un test
    crée les 26 contrôleurs pour attraper les erreurs de FXML qui n'apparaissent qu'à l'exécution.
  - *UI/UX* : l'apparence est inchangée (mêmes styles CSS) ; les composants maison (`Champ`, `Bandeau`, `Jauge`)
    sont utilisables dans le FXML.
- **Conséquences** : ADR-008 révisée (vues FXML) ; 102 tests ; présentation détaillée dans `docs/10-mvc-javafx.md`.

---

### Résumé des rapports de revue
| Agent | Points bloquants remontés | Statut |
|---|---|---|
| Sécurité | identifiants base sur les postes ; droits MySQL non écrits ; consultation clôturée modifiable en base ; codes lisibles dans l'outbox ; admin pouvant usurper un médecin | Tous traités (ADR-001, 003, 005, 007) |
| MySQL / métier | créneau SUPPRIMÉ bloquant ; chevauchements ; concurrence d'un même patient ; statut RDV ↔ créneau non lié | Traités en base (ADR-002) ; chevauchement et verrou patient implémentés au Sprint 2/3 |
| UI/UX + JavaFX | client patient hors hôpital ; patient sans email ; perte de saisie à l'inactivité ; code lent à arriver | ADR-001 (V2), ADR-004 (accueil), ADR-007 (brouillon auto), ADR-005 (envoi immédiat) |
