# 05 — Conseil d'experts (simulation intellectuelle)

> **Avertissement.** Aucune de ces personnes ne travaille sur ce projet ni ne l'a relu. Il s'agit d'une
> **simulation** : on raisonne « à la manière de » chacune, à partir de ses travaux et positions publiques connus.
> Aucune phrase ci-dessous n'est une citation ; ce sont des reformulations appliquées à notre cas.

## 1. Composition du conseil et raison du choix

| Domaine | Personne | Pourquoi elle, pour **ce** problème (pas pour sa célébrité) |
|---|---|---|
| Architecture / qualité | **Martin Fowler** | Ses travaux sur les architectures d'applications d'entreprise (couches, Unit of Work, patterns de persistance) et l'architecture évolutive sont exactement la question : une appli bureau JavaFX aujourd'hui, qui devra passer demain à un serveur distant sans tout réécrire. |
| Modélisation du domaine | **Eric Evans** | Le point le plus risqué du cahier des charges est conceptuel : *compte ≠ patient ≠ dossier*, *plage ≠ créneau ≠ rendez-vous*. Le Domain-Driven Design (langage omniprésent, contextes délimités, invariants dans les agrégats) sert à ne pas les confondre. |
| UX / UI | **Don Norman** | Conception centrée sur l'humain, affordances, erreurs « de conception » plutôt que « d'utilisateur ». Pertinent pour un patient peu à l'aise avec le numérique et un médecin pressé entre deux patients. |
| Sécurité des comptes | **Troy Hunt** | Pratique concrète de l'authentification : fuites de mots de passe, stockage des hachés, réinitialisation, vérification par email, recommandations proches du NIST 800-63B. Nos risques principaux sont *là*, pas dans la cryptographie exotique. |
| Systèmes d'information de santé | **Hamish Fraser** | Co-fondateur d'OpenMRS, travaux sur les dossiers médicaux électroniques en contexte à ressources limitées (Afrique de l'Est, Haïti…). Il apporte la réalité du terrain : connectivité, formation, identification des patients, adoption par les soignants. |

## 2. Analyse du problème par chacun (tour 1)

**Evans (domaine).** Avant toute table, il faut écouter le vocabulaire des enquêtes : « dossier », « numéro de
dossier », « carnet », « heures de consultance », « donner un autre rendez-vous ». Il remarque que le cahier des
charges mélange trois choses sous le mot « patient » : la **personne**, son **accès** (compte) et son **dossier**. Il
propose trois contextes :
*Identité & Accès* (comptes, rôles), *Dossier patient* (personne, dossier, contenu médical), *Agenda* (plages,
créneaux, rendez-vous), plus un contexte *Notification* en aval. Invariant clé de l'Agenda : « un créneau ne porte
qu'un rendez-vous actif ».

**Fowler (architecture).** Il voit d'abord un monolithe en couches (présentation JavaFX / services / accès aux
données) et insiste : la frontière importante est **l'interface des services**. Si les écrans n'appellent que des
services, on pourra plus tard remplacer l'implémentation locale par un client HTTP. Il met en garde contre l'excès de
cadres (Spring, Hibernate) pour une équipe qui doit comprendre chaque requête SQL.

**Norman (UX).** Il demande « qui échoue et pourquoi ? ». Le patient échouera sur : le mot de passe, la validation de
l'email, le choix du bon spécialiste (« j'ai mal au cœur, c'est quoi ? »), l'heure réelle de passage. Le médecin
échouera si l'appli ajoute des clics pendant la consultation. Il veut des parcours **en entonnoir**, une seule
décision par écran, et un **écran de succès** qui dit exactement quoi faire le jour J.

**Hunt (sécurité).** Il identifie le maillon faible : les comptes. Hachage lent (bcrypt/argon2), pas de limite
absurde de complexité mais une longueur minimale et une liste noire, verrouillage progressif, réinitialisation par
code à usage unique, messages d'erreur qui ne révèlent pas si un email existe. Et **aucun secret dans le code**, y
compris le mot de passe d'application Gmail.

**Fraser (SIS santé).** Il rappelle trois réalités qu'on oublie en Europe : (1) **l'identification des patients** est
le problème n°1 des DME en Afrique — homonymes, dates de naissance approximatives (« vers 1960 »), orthographes
multiples ; (2) le **SMS** atteint plus de patients que l'email ; (3) le médecin n'adoptera l'outil que s'il lui
fait gagner du temps **le jour de consultation**. Il ajoute : une personne sans smartphone ou âgée passera par un
proche ou par l'accueil — il faut prévoir un chemin assisté.

## 3. Propositions (tour 2)

| Expert | Proposition |
|---|---|
| Fowler | Client JavaFX **→ API REST** (serveur Java) **→ MySQL**. Les clients n'ont jamais d'accès direct à la base. |
| Evans | Créneaux **calculés à la volée** à partir des plages et des RDV existants (pas de table créneau) : une seule source de vérité. |
| Norman | Pas de mot de passe : connexion par **code à usage unique** envoyé à chaque fois. |
| Hunt | Vérification **à deux facteurs** obligatoire pour tous (email + SMS). Chiffrement des colonnes médicales. |
| Fraser | Canal principal **SMS** ; email secondaire. Identifiant patient basé sur **téléphone + date de naissance**. Mode « file d'attente avec quota » comme à Saint Jean de Dieu. |

## 4. Critiques croisées et débat (tour 3)

### Débat A — Client lourd connecté directement à MySQL ?
- **Hunt → Fowler (en accord)** : si chaque poste JavaFX contient les identifiants MySQL, n'importe qui peut ouvrir la
  base avec phpMyAdmin et lire les dossiers. Les contrôles d'accès de l'appli deviennent décoratifs.
- **Fraser → Fowler** : un serveur d'API impose un hébergement, un certificat, une équipe d'exploitation — l'hôpital
  n'en a pas aujourd'hui, et le projet doit d'abord **tourner sur un PC avec XAMPP** (exigence du cahier des charges).
- **Fowler (révise)** : alors séparons l'*architecture logique* de l'*architecture de déploiement*. V1 : 2-tiers,
  mais **toute** la logique et l'autorisation vivent dans la couche service, les écrans n'appellent que des
  interfaces de service ; l'accès base passe par des *repositories* JDBC. V2 : on déplace services + repositories
  derrière une API, les écrans changent d'implémentation, pas de code.
- **Hunt (compromis)** : acceptable en V1 à condition de (1) un utilisateur MySQL dédié **sans** droits DDL,
  sans `DELETE` sur l'audit et les consultations ; (2) jamais `root` ; (3) la configuration hors du code ;
  (4) le risque **documenté** comme bloquant pour une mise en production réelle.
- **Décision → ADR-001.**

### Débat B — Créneaux calculés ou matérialisés ?
- **Fowler → Evans** : calculer les créneaux à la volée rend la concurrence difficile : deux patients voient
  « 09h00 libre » et réservent ; il faut un verrou sur quelque chose. Sans ligne en base, on verrouille quoi ?
- **Norman** : le médecin veut **voir et toucher** un créneau (« bloquer 10h30 ») ; un créneau calculé n'a pas
  d'identité à bloquer.
- **Fraser** : le « carnet » papier est une liste de lignes horaires par jour — un créneau matérialisé est la
  transposition fidèle, les agents comprendront.
- **Evans (révise)** : d'accord pour matérialiser, à condition que la **plage reste la règle** et le créneau un
  *produit* de la règle, régénérable, et que l'invariant « un seul RDV actif par créneau » soit garanti par la base,
  pas seulement par le code.
- **Décision → ADR-002** : modèle hybride plage (règle) + créneau (instance) + RDV ; mise à jour conditionnelle
  `LIBRE→RÉSERVÉ` + colonne `creneau_actif_id` unique (index unique « partiel » émulé, compatible MySQL et MariaDB).

### Débat C — Mot de passe, OTP, 2FA ?
- **Hunt → Norman** : un OTP par email à chaque connexion rend l'email seul facteur ; si la boîte Gmail est
  compromise, tout l'est. Et sans réseau au moment de se connecter, le patient est bloqué.
- **Norman → Hunt** : le 2FA obligatoire email + SMS pour un patient qui réserve un RDV est un mur. La sécurité
  qui empêche de prendre rendez-vous pousse les gens à revenir au guichet — échec du projet.
- **Fraser** : le risque n'est pas le même selon le rôle. Un compte patient compromis expose **un** dossier (résumés
  seulement) ; un compte médecin expose **des centaines** de dossiers complets.
- **Compromis (tous)** : sécurité **proportionnée au rôle**.
  Patient : mot de passe (≥ 10, liste noire) + **vérification de l'email à l'inscription** + réinitialisation par
  code. Médecin/Admin : mot de passe fort + changement au 1er login + **verrouillage d'inactivité** (15 min) ;
  2FA par code email **prévu en V1.1** pour médecins/admin. SMS : interface prête, fournisseur plus tard.
  Identité réelle : validée **sur pièce** à la première visite (dossier PROVISOIRE → VALIDÉ).
- **Décision → ADR-003.**

### Débat D — Identifiant patient et doublons
- **Evans → Fraser** : « téléphone + date de naissance » comme identifiant n'est pas stable (changement de puce,
  téléphone familial partagé). Un identifiant ne doit porter aucune signification.
- **Fraser (accepte)** : alors un numéro de dossier **opaque** avec chiffre de contrôle (on le dicte au téléphone,
  on le recopie sur le carnet de santé), et une **détection de doublons** sur nom/prénom normalisés + date de
  naissance, avec fusion par un administrateur. Le NIN de la CNI est optionnel et unique.
- **Hunt** : la détection de doublon ne doit pas permettre de sonder si une personne est patiente (fuite
  d'information). Réponse générique + trace pour l'admin.
- **Décision → ADR-004.**

### Débat E — Canal de notification
- **Fraser → équipe** : l'email seul exclut une partie des patients. **Norman** l'appuie : le rappel doit arriver là
  où la personne regarde.
- **Fowler** : le cahier des charges impose des emails Gmail réels pour les tests ; on ne peut pas tout faire en V1.
  La bonne réponse est une **abstraction de canal** et une **table outbox** : l'événement métier écrit une
  notification dans la transaction ; un *worker* l'envoie, réessaie, journalise.
- **Hunt** : l'email n'est pas un canal confidentiel → **aucun contenu clinique** ; spécialité masquée si sensible.
- **Fraser** : qui envoie les rappels si aucun poste n'est allumé la nuit ? → le worker doit pouvoir tourner **en
  processus autonome** (poste de l'accueil ou serveur), et aussi dans l'appli en dev.
- **Décision → ADR-005.**

### Débat F — File d'attente (Saint Jean de Dieu) ou heure fixe (Hôpital militaire) ?
- **Fraser** : beaucoup de spécialistes consultent « par ordre d'arrivée avec un quota ». Imposer l'heure fixe peut
  être rejeté.
- **Norman** : le patient qui a fait 60 km veut une heure. L'heure est aussi la promesse qui justifie l'application.
- **Evans** : les deux sont des *politiques* de la plage, pas des modèles différents : un créneau peut valoir
  « 08h30 » ou « matinée, place n°7 ».
- **Compromis** : V1 = créneaux horaires (heure **indicative de présentation**, message « se présenter 15 min
  avant ») ; le modèle garde la `duree_creneau` par plage, ce qui permet de simuler un quota (plage 08h–12h, 12
  places). Mode « quota pur » en V2 si le terrain le demande.
- **Décision → ADR-006.**

### Débat G — Qui voit quoi dans le dossier ?
- **Norman** : la transparence rassure et responsabilise ; le patient doit voir ce qu'on lui a dit.
- **Fraser** : le médecin écrit différemment s'il sait que le patient lit tout ; en pratique au Sénégal le compte
  rendu reste souvent oral. Il faut deux niveaux.
- **Hunt** : et l'administrateur informatique ne doit rien voir de médical — c'est lui qu'on hameçonne.
- **Evans** : `Consultation` porte donc deux sous-ensembles explicites, *notes cliniques* et *résumé patient* ; le
  partage du diagnostic est un choix explicite du médecin.
- **Décision → ADR-007** (et R-ACC-1…4). Droit d'accès légal du patient à son dossier complet : à confirmer avec
  la réglementation (voir `03-architecture.md` §Sécurité).

### Débat H — Frameworks
- **Fowler** : JDBC + petites classes Repository, pas d'ORM : requêtes visibles, verrous maîtrisés.
- **Norman** : l'apparence compte pour l'adoption → thème moderne (AtlantaFX) plutôt qu'un Modena par défaut.
- **Hunt** : chaque dépendance est une surface d'attaque → peu de bibliothèques, maintenues, versions figées.
- **Décision → ADR-008** : JavaFX 21 LTS + FXML + AtlantaFX + Ikonli, JDBC + HikariCP, bcrypt, Jakarta Mail,
  scripts SQL versionnés, JUnit 5.

### Débat I — Recentrage après les tests de la V2 (tour 5)
Le porteur du projet a testé la V2 (site web patient, serveur, double authentification). Constat : le patient réel
passe au guichet, n'a souvent ni smartphone ni email, et l'hôpital n'a pas de serveur exposé sur Internet.
- **Fraser** : c'est ce qu'il annonçait au tour 1 (« chemin assisté ») : à l'hôpital enquêté (Saint Jean de Dieu), l'**agent
  d'accueil** est le point de passage réel. Il faut en faire l'utilisateur principal, pas un acteur secondaire.
- **Norman** : l'utilisateur à ne pas faire échouer n'est plus le patient devant un écran, mais l'**agent** devant une
  file : un seul champ de recherche, création du dossier en une page, prise de RDV en entonnoir menée **avec** le
  patient, et une consigne à lui dire.
- **Hunt** : sans compte patient, la surface d'attaque tombe (plus de mots de passe patients, plus de port ouvert).
  Le risque se déplace vers l'**identité** : pièce vérifiée au guichet, homonymes montrés, tout tracé. L'accueil ne
  reçoit **aucune** permission médicale.
- **Fraser → Hunt** : et comment prévenir le patient ? Chacun choisit : **email**, **SMS** ou **appel de l'accueil**
  (une liste d'appels quotidienne, ce que les agents font déjà à la main).
- **Fowler** : on revient à l'ADR-001 initiale (2-tiers en couches) ; la file de messages (outbox) accueille un
  troisième canal, l'appel, qui n'est jamais envoyé par le worker. Le code V2 est conservé sous une étiquette Git :
  c'est la preuve que la migration 3-tiers était faisable, présentée en perspective.
- **Evans** : le suivi fixé par le médecin doit rester un invariant du domaine. Si son agenda n'est pas encore ouvert
  (« revenir dans 3 mois »), l'application l'ouvre jusqu'à cette date et réserve aussitôt le premier créneau libre :
  le suivi ne peut pas être oublié et l'accueil n'a rien à programmer.
- **Décision → ADR-010.**

## 5. Propositions révisées (tour 4)

| Expert | Ce qu'il a abandonné | Ce qu'il garde |
|---|---|---|
| Fowler | API REST dès la V1 | Frontière de services stricte, logique hors UI, migration V2 préparée |
| Evans | Créneaux calculés | Invariants en base, contextes et vocabulaire, compte ≠ patient ≠ dossier |
| Norman | Connexion sans mot de passe | Parcours en entonnoir, écran de succès actionnable, erreurs prévenues |
| Hunt | 2FA pour tous en V1 | Hachage bcrypt, verrouillage, secrets hors code, moindre privilège, audit, rien de clinique par email |
| Fraser | SMS obligatoire en V1 | Dossier provisoire/validé, anti-doublon, chemin assisté, canal SMS prévu, adoption par le médecin |

Après le tour 5 (ADR-010) : tous abandonnent l'espace patient ; Hunt abandonne la double authentification (choix du
porteur, démonstration plus simple, gardée en perspective) ; Fraser obtient l'accueil au centre et l'appel comme canal.

## 6. Apport concret de chacun, par dimension

| Dimension | Apport principal | Qui |
|---|---|---|
| Application | Couches + services derrière interfaces, migration 3-tiers sans réécriture | Fowler |
| Travail de l'accueil | Recherche unique, dossier en une page, alerte homonymes, prise de RDV en entonnoir avec le patient, consigne « à dire au patient », liste d'appels | Norman, Fraser |
| Travail du médecin | Liste du jour ordonnée, dossier et formulaire côte à côte, suivi en un geste (créneau ou délai), allergies en rouge | Fraser, Norman, Evans |
| Sécurité | bcrypt, verrouillage, codes hachés à durée courte, secrets en variables d'environnement, moindre privilège MySQL, audit append-only | Hunt |
| Base de données | Personne / dossier séparés (le compte est réservé au personnel), invariant « un RDV actif par créneau » garanti en base, pas de suppression physique | Evans |
| Gestion des RDV | Machine à états, report = annulation + création liée, reprogrammation prioritaire | Evans, Fraser |
| Dossier numérique | Provisoire → validé, addendum au lieu de modification, deux niveaux de lecture | Fraser, Evans |
| Notifications | Outbox + worker autonome, canal choisi par le patient (email, SMS, appel), contenu non clinique | Fowler, Hunt, Fraser |

## 7. Synthèse des décisions

| ADR | Décision | Statut |
|---|---|---|
| 001 | 2-tiers (JavaFX → MySQL) avec couche service stricte ; utilisateur MySQL à privilèges réduits | Acceptée (cible 3-tiers réalisée puis abandonnée, ADR-010) |
| 002 | Plage (règle) → Créneau (matérialisé) → RDV ; réservation atomique + unicité du créneau actif | Acceptée |
| 003 | Sécurité proportionnée au rôle ; bcrypt ; verrouillage ; comptes du personnel seulement | Révisée par ADR-010 (plus de comptes patients ; 2FA retirée) |
| 004 | Numéro de dossier opaque avec chiffre de contrôle ; anti-doublon ; dossier provisoire → validé | Acceptée (dossier créé par l'accueil, ADR-010) |
| 005 | Notifications par outbox + worker ; email (Gmail SMTP), SMS (démonstration / Orange), appel (liste de l'accueil) | Acceptée, étendue par ADR-010 |
| 006 | Créneaux horaires indicatifs en V1 ; quota en V2 | Acceptée |
| 007 | Consultation : notes cliniques / « Pour le patient » ; clôture + addendum ; admin et accueil sans accès médical | Acceptée |
| 008 | Pile technique minimale et figée | Acceptée |
| 009 | Une seule horloge pour toute l'application | Acceptée |
| 010 | Version finale : JavaFX seul, parcours organisé par l'accueil, suivi par créneau ou délai | Acceptée |

Le détail (contexte, options, avantages, inconvénients, risques, impact) est dans `docs/decisions/ADR.md`.
