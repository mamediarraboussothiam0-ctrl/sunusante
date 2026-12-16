# 01 — Analyse métier

> Projet **SunuSanté** (« notre santé » en wolof) : gestion du parcours
> **PATIENT → DOSSIER → RENDEZ-VOUS → CONSULTATION → SUIVI** dans les hôpitaux sénégalais.

---

## 1. Compréhension du problème

Aujourd'hui, pour voir un spécialiste dans un hôpital public sénégalais, le patient doit **se déplacer au moins une fois
uniquement pour obtenir l'accès** au spécialiste : soit pour ouvrir son dossier et attendre le jour même (Saint Jean de
Dieu), soit pour obtenir une date dans un carnet papier (Hôpital militaire). Ce déplacement coûte du temps, de l'argent
(transport interurbain, journée de travail perdue) et crée des files d'attente dès l'aube.

Le problème n'est donc **pas « réserver une heure »**. C'est :

1. **l'identification** du patient (qui est-il, a-t-il déjà un dossier ?) ;
2. **l'accès à l'agenda** du spécialiste, qui n'existe aujourd'hui que dans la tête des agents ou dans un carnet ;
3. **la continuité** entre la consultation et le suivi : le prochain rendez-vous et ce qui s'est dit doivent être
   retrouvés sans dépendre d'un papier que le patient peut perdre ;
4. **l'information** du patient (confirmation, rappel, changement) alors que le médecin peut être absent (mission,
   congrès, garde, grève).

## 2. Synthèse de l'enquête terrain

L'application est destinée à **un seul établissement : l'Hôpital Saint Jean de Dieu de Thiès**.

| | Hôpital Saint Jean de Dieu (Thiès) |
|---|---|
| Modèle d'accès | **File d'attente le jour même**, pendant les heures de consultation du spécialiste ; pour certains spécialistes, rendez-vous noté par un agent |
| Création du dossier | Par l'agent d'accueil, au premier passage |
| Numéro de dossier | Remis au patient par l'agent |
| Agenda du médecin | Horaires de consultation connus ; **carnet papier** des rendez-vous |
| Preuve donnée au patient | Numéro de dossier ; **papier** avec date et heure |
| Déplacements du patient pour une 1re consultation | 1 à 2 (attente longue, sans garantie de passer) |
| Suivi | Le médecin peut donner un autre RDV |

**Constats** : l'agent d'accueil est le point de passage obligé ; l'information vit sur papier ; le médecin décide
du suivi ; le patient n'est pas prévenu si quelque chose change.

**Ce que l'enquête nous apprend pour la conception**

- Les médecins raisonnent en **jours et plages de consultation** (« le cardiologue consulte le lundi matin »), pas en
  agenda continu → le modèle de disponibilité doit partir de **plages hebdomadaires récurrentes**.
- Le **numéro de dossier** est un repère fort pour le patient et l'hôpital → il doit être court, lisible, dictable au
  téléphone et protégé contre les fautes de frappe (chiffre de contrôle).
- L'agent vérifie l'identité « en face », pièce d'identité en main : c'est le moment le plus fiable pour créer le
  dossier → **le dossier est créé par l'accueil à la première visite** (voir règles R-DOS).
- Beaucoup de patients n'ont ni smartphone ni adresse email, et l'hôpital n'a pas de serveur exposé sur Internet →
  **le patient n'a pas de compte** ; il est prévenu selon **sa préférence** : email, SMS ou **appel de l'accueil**.
- Le **carnet papier** des rendez-vous est la vérité unique : le numérique doit le remplacer **entièrement** pour
  un médecin donné, sinon double réservation (carnet + appli). L'agent d'accueil, qui tenait le carnet, devient
  l'utilisateur principal de l'agenda numérique (au guichet ou au téléphone).

## 3. Problèmes du système actuel

| # | Problème | Conséquence | Réponse de SunuSanté |
|---|---|---|---|
| P1 | Déplacement obligatoire pour obtenir un RDV | Coût, fatigue, patients éloignés découragés | Premier RDV au guichet ; les suivants aussi **par téléphone** avec l'accueil |
| P2 | Dossier papier créé à la main à chaque premier passage | Doublons, erreurs d'orthographe, perte de temps | Dossier numérique créé une fois par l'accueil + alerte homonymes |
| P3 | Carnet papier unique | Illisible, perdable, impossible à consulter à distance | Agenda numérique partagé (accueil, médecin) |
| P4 | Pas de visibilité des disponibilités | L'agent ne peut pas proposer de choix | Créneaux libres affichés par jour, choisis avec le patient |
| P5 | Aucun rappel | Absences, créneaux perdus | Confirmation + rappels J-1 et H-3 par email/SMS, appel de l'accueil la veille |
| P6 | Absence imprévue du médecin non communiquée | Déplacement inutile | Indisponibilité → notification + reprogrammation prioritaire |
| P7 | Compte rendu de consultation sur papier/carnet de santé | Historique perdu, suivi difficile | Dossier numérique, consultation clôturée et tracée |
| P8 | Suivi dépendant d'un papier | RDV de suivi oubliés | Suivi fixé par le médecin à la clôture (créneau, ou délai programmé ensuite par l'accueil), rappelé au patient |
| P9 | Aucune trace de qui a consulté quoi | Risque pour le secret médical | Journal d'audit |

## 4. Objectifs de l'application

1. **Un seul déplacement** pour ouvrir le dossier et obtenir un rendez-vous ; ensuite, plus de déplacement inutile
   (RDV par téléphone, patient prévenu de tout changement).
2. **Un patient = un dossier** unique, identifié par un numéro stable.
3. **Aucune double réservation**, garantie par la base de données (pas seulement par l'interface).
4. **Le médecin maîtrise son agenda** : il ouvre, ferme, bloque, et ses patients sont prévenus automatiquement.
5. **La consultation alimente le dossier** et déclenche le suivi en un geste.
6. **Le secret médical est protégé** : moindre privilège, traçabilité, pas de données médicales dans les emails.
7. **Simplicité** : un agent d'accueil doit créer un dossier et donner un rendez-vous en moins de 3 minutes.

**Hors périmètre** (volontairement) : espace patient en ligne et application mobile (étudiés en V2, étiquette Git
`v2-web`, présentés comme perspective — ADR-010), paiement du ticket (reste à la caisse), télé-consultation,
imagerie, laboratoire, facturation IPM, interopérabilité HL7/FHIR (préparée par le modèle).

## 5. Acteurs

| Acteur | Type | Rôle |
|---|---|---|
| **Agent d'accueil** | Principal | Crée le dossier à la première visite (pièce d'identité), tient les coordonnées et la préférence de contact, prend / déplace / annule les RDV (guichet ou téléphone), note les arrivées, programme les suivis demandés par un délai, passe les appels de rappel |
| **Médecin spécialiste** | Principal | Gère ses disponibilités, voit son agenda, consulte les dossiers de ses patients, rédige les consultations, **fixe le suivi** |
| **Administrateur** | Principal (gestion) | Gère comptes (médecins, agents d'accueil), spécialités, services, paramètres, statistiques, doublons, audit. **Aucun accès au contenu médical** |
| **Patient** | Bénéficiaire (sans compte) | Se présente au guichet ou appelle ; reçoit confirmations et rappels par **email, SMS ou appel**, selon son choix |
| **Système (planificateur)** | Technique | Génère les créneaux, envoie les emails et SMS, prépare la liste d'appels, marque les absences |
| **Service email (Gmail SMTP)** | Externe | Transporte les emails |
| **Fournisseur SMS (Orange Sénégal)** | Externe (optionnel) | Transporte les SMS ; mode démonstration par défaut (SMS écrits dans le journal) |

## 6. Fonctionnalités (priorisées MoSCoW)

### Agent d'accueil
| Id | Fonctionnalité | Priorité |
|---|---|---|
| F-AC1 | Rechercher un patient (nom, téléphone, n° de dossier) | Must |
| F-AC2 | Créer le dossier à la première visite (identité, contact, adresse, couverture, personne à prévenir) + numéro de dossier | Must |
| F-AC3 | Alerte homonymes avant création (même nom et même date de naissance) | Must |
| F-AC4 | Noter la **préférence de contact** du patient : email, SMS ou appel | Must |
| F-AC5 | Prendre un RDV : spécialité (ou symptôme) → médecin → jour → heure → confirmation + référence | Must |
| F-AC6 | Déplacer / annuler un RDV ; nouvelle date prioritaire pour un RDV annulé par l'hôpital | Must |
| F-AC7 | RDV du jour et **arrivées** | Must |
| F-AC8 | ~~Suivis à programmer~~ : retiré, le médecin fixe lui-même la date du suivi (R-CON-5) | — |
| F-AC9 | **Appels à passer** (rappels, RDV annulés par l'hôpital, suivis programmés) : joint / pas de réponse | Must |
| F-AC10 | Modifier les coordonnées ; valider plus tard une identité non vérifiée | Should |
| F-AC11 | Connexion / déconnexion / mot de passe oublié | Must |

### Médecin
| Id | Fonctionnalité | Priorité |
|---|---|---|
| F-M1 | Tableau de bord du jour : patients attendus, arrivés, terminés | Must |
| F-M2 | Agenda semaine / mois | Must |
| F-M3 | Plages de disponibilité hebdomadaires (jour, heures, durée, lieu) | Must |
| F-M4 | Génération automatique des créneaux | Must |
| F-M5 | Bloquer / débloquer un créneau, ouvrir un créneau exceptionnel | Must |
| F-M6 | Déclarer une indisponibilité (congé, mission) → RDV impactés « à reprogrammer » + notification | Must |
| F-M7 | Marquer l'arrivée / l'absence du patient | Must |
| F-M8 | Ouvrir le dossier (administratif + médical) d'un patient ayant un RDV avec lui | Must |
| F-M9 | Saisir la consultation, la clôturer | Must |
| F-M10 | Fixer le suivi à la clôture : créneau de son agenda, **ou** délai (2 semaines à 1 an) confié à l'accueil | Must |
| F-M11 | Antécédents et allergies | Should |
| F-M12 | Prescription simple (médicament, posologie, durée) | Should |
| F-M13 | Addendum à une consultation clôturée | Should |
| F-M14 | Accès exceptionnel (« bris de glace ») avec justification tracée | Could |

### Administrateur
| Id | Fonctionnalité | Priorité |
|---|---|---|
| F-A1 | Gestion des comptes (activer, suspendre, réinitialiser) | Must |
| F-A2 | Création des comptes médecins et **agents d'accueil** (personne ne s'inscrit soi-même) | Must |
| F-A3 | Spécialités et services (lieu, bâtiment) | Must |
| F-A4 | Paramètres (délai minimal, rappels, horizon de réservation, SMS par jour…) | Must |
| F-A5 | Statistiques agrégées (RDV par spécialité, taux d'absence, délai moyen d'obtention) | Should |
| F-A6 | Journal d'audit (consultation, filtres) | Must |
| F-A7 | Traitement des doublons potentiels de dossiers (fusion) | Should |
| F-A8 | Rôles et permissions (les permissions médicales ne sont pas attribuables au rôle ADMIN) | Should |

## 7. Règles métier

### Comptes et identité (R-CPT)
- **R-CPT-1** Seul le **personnel** a un compte (accueil, médecin, administrateur) : une adresse email unique par
  compte. **Le patient n'a pas de compte.** Son téléphone **n'est pas unique** (souvent partagé en famille).
- **R-CPT-2** Mot de passe oublié : code à 6 chiffres envoyé par email (validité 15 min,
  5 essais maximum, stocké haché).
- **R-CPT-3** Mot de passe : 10 caractères minimum, refus des mots de passe triviaux (liste noire), pas de règle
  de composition absurde (recommandations NIST SP 800-63B).
- **R-CPT-4** À partir de 5 échecs de connexion consécutifs → verrouillage **progressif** (1, 2, 4, 8… min, plafonné
  à 15 min) ; message d'erreur identique dans tous les cas ; tout est journalisé.
- **R-CPT-5** Les comptes sont **créés par un administrateur** avec un **mot de passe provisoire** remis en main propre
  (jamais envoyé par email). À la première connexion, l'écran « Première connexion » oblige la personne à le remplacer
  par son propre mot de passe, différent du provisoire : personne d'autre ne le connaît, pas même l'administrateur.
- **R-CPT-6** Téléphone au format sénégalais : `+221` optionnel puis `70|75|76|77|78` + 7 chiffres (mobile)
  ou `33` + 7 chiffres (fixe). Stocké normalisé `+221XXXXXXXXX`.

### Dossier (R-DOS)
- **R-DOS-1** L'agent d'accueil crée, **dans la même transaction**, la personne (`patient`) et son dossier, à la
  première visite. Si une étape échoue, rien n'est créé. Le dossier est tracé (qui l'a créé, qui a vu la pièce).
- **R-DOS-2** Numéro de dossier : `SS-` + identifiant sur 6 chiffres minimum + `-` + chiffre de contrôle (Luhn),
  ex. `SS-000123-4`. Il est **immuable** (garanti par un trigger).
- **R-DOS-3** Anti-doublon : même NIN (numéro de pièce) → refus (« recherchez le patient »). Même nom + prénom
  normalisés (N'Diaye = Ndiaye) et même date de naissance (ou même année si approximative) → l'agent **voit les
  homonymes** avant de créer ; s'il confirme qu'il s'agit d'une autre personne, le dossier est créé et
  **signalé** à l'administrateur (`doublon_suspect`) qui compare puis fusionne ou non.
- **R-DOS-4** Un dossier est **VALIDÉ** quand l'agent a vérifié la pièce d'identité ; sinon il reste
  **PROVISOIRE** (patient venu sans pièce) jusqu'à sa présentation. Un dossier provisoire peut avoir des RDV, mais
  le badge « identité non vérifiée » est visible du médecin.
- **R-DOS-5** Aucune suppression physique de données médicales (obligation de conservation) ; une fusion garde
  l'historique des deux dossiers.
- **R-DOS-6** Préférence de contact du patient : **EMAIL** (exige une adresse), **SMS** ou **APPEL** (par défaut
  pour un patient sans téléphone personnel : numéro d'un proche).

### Disponibilités et créneaux (R-DIS)
- **R-DIS-1** Une plage = jour de semaine + heure début + heure fin + durée de créneau (10–120 min) + lieu (service)
  + période de validité. Deux plages actives d'un même médecin ne peuvent pas se chevaucher.
- **R-DIS-2** Les créneaux sont générés à partir des plages sur un horizon paramétrable (8 semaines par défaut),
  chaque nuit et à chaque modification de plage. Un créneau qui ne tient pas entièrement dans la plage n'est pas généré
  (08h00–12h00 par 30 min → 08h00 … 11h30).
- **R-DIS-3** Deux créneaux d'un même médecin ne peuvent pas se chevaucher (contrôle applicatif + unicité
  `(medecin, début)` en base).
- **R-DIS-4** Modifier/supprimer une plage ne touche **jamais** un créneau déjà réservé : les créneaux libres
  concernés sont retirés, les créneaux réservés restent et sont signalés au médecin.
- **R-DIS-5** Créneau exceptionnel : le médecin peut ouvrir un créneau hors plage (sans chevauchement).
- **R-DIS-6** Indisponibilité (congé, mission…) : créneaux libres → BLOQUÉS ; RDV confirmés → **À REPROGRAMMER**,
  patient prévenu immédiatement (email, SMS, ou liste d'appels de l'accueil) ; il a une **priorité** pour une
  nouvelle date.

### Réservation (R-RDV)
- **R-RDV-1** Réservable seulement si : créneau LIBRE, début ≥ maintenant + délai minimal (2 h par défaut),
  début ≤ horizon (60 jours), médecin actif, dossier actif (non fusionné).
- **R-RDV-2** Atomicité : le passage LIBRE → RÉSERVÉ se fait par une mise à jour conditionnelle
  (`WHERE statut='LIBRE'`) dans la même transaction que la création du RDV ; une contrainte d'unicité sur le créneau
  actif rend la double réservation **impossible même en cas de concurrence**.
- **R-RDV-3** Un patient ne peut avoir qu'**un seul RDV actif par médecin** et **3 RDV actifs** au total
  (paramétrable) → évite l'accaparement de créneaux.
- **R-RDV-4** Un patient ne peut pas avoir deux RDV qui se chevauchent.
- **R-RDV-5** L'accueil peut déplacer ou annuler un RDV confirmé (à la demande du patient, au guichet ou par
  téléphone) **tant qu'il n'a pas commencé**. Le créneau redevient LIBRE ; les rappels et appels prévus sont annulés.
- **R-RDV-6** Report = annulation de l'ancien (statut REPORTÉ) + création du nouveau lié (`remplace_rdv_id`),
  en une transaction ; l'historique est conservé.
- **R-RDV-7** Absence : si le patient n'est pas marqué « arrivé » à la fin de la journée de consultation, le RDV
  passe ABSENT (par le médecin ou automatiquement). Les absences sont comptées (statistiques), **sans sanction
  automatique** en V1.
- **R-RDV-8** Cycle de vie :
  `CONFIRMÉ → ARRIVÉ → EN_CONSULTATION → TERMINÉ` ; sorties possibles : `ANNULÉ_PATIENT`, `ANNULÉ_MÉDECIN`,
  `REPORTÉ`, `À_REPROGRAMMER`, `ABSENT`. Toute transition est vérifiée par le service (machine à états).

### Consultation et suivi (R-CON)
- **R-CON-1** Une consultation est rattachée à un RDV (sauf consultation non programmée, V1.1) et au dossier.
- **R-CON-2** Seul le médecin du RDV peut la rédiger. À la **clôture** elle devient non modifiable ; toute correction
  passe par un **addendum** daté et signé (intégrité médico-légale).
- **R-CON-3** Deux niveaux de contenu : **notes cliniques internes** (observations, diagnostic, traitement) visibles
  des médecins autorisés ; **« Pour le patient »** (recommandations, conduite à tenir) et ordonnance, remis au
  patient à la fin de la consultation.
- **R-CON-4** Suivi : en clôturant la consultation, le médecin coche « suivi nécessaire » et choisit **soit** un
  créneau de **son** agenda (RDV de type SUIVI, origine MÉDECIN, lié à la consultation, patient prévenu tout de
  suite), **soit** un **délai** (2 semaines à 1 an) quand son agenda n'est pas encore ouvert si loin.
- **R-CON-5** Seul le médecin fixe la date du suivi. Un suivi par délai (« dans 15 jours », « dans 1 mois »,
  « dans 3 mois »…) est **réservé tout de suite** : l'application ouvre l'agenda du médecin jusqu'à cette date et
  prend le premier créneau libre à partir d'aujourd'hui + délai (dans les 4 semaines qui suivent, sans conflit avec
  les autres rendez-vous du patient). Le RDV de SUIVI est lié à la consultation, la date s'affiche au médecin pour
  qu'il la donne au patient, et le patient est prévenu selon sa préférence. L'accueil n'a rien à programmer.

### Accès aux données (R-ACC)
- **R-ACC-1** Un médecin accède au dossier médical d'un patient **s'il a (eu) un RDV avec lui** ; sinon, accès
  exceptionnel avec justification obligatoire, journalisé et signalé (V1.1).
- **R-ACC-2** L'administrateur voit les données administratives nécessaires à la gestion (identité, contact,
  statut du dossier) mais **jamais** le contenu médical.
- **R-ACC-3** L'agent d'accueil voit l'identité, les coordonnées et les RDV (données administratives) ; il n'a
  **aucune** permission médicale (ni notes, ni diagnostic, ni ordonnance).
- **R-ACC-4** Tout accès à un dossier médical (lecture ou écriture) est journalisé.

### Notifications (R-NOT)
- **R-NOT-1** Tout événement métier (réservation, report, annulation, suivi, reprogrammation) crée une
  notification **dans la même transaction** (outbox), sur le canal choisi par le patient ; l'envoi est asynchrone et
  réessayé.
- **R-NOT-2** Email et SMS : confirmation, rappels à J-1 et H-3 (paramétrables), jamais en double (clé de
  dédoublonnage), jamais pour un RDV annulé. SMS : 160 caractères, 3 SMS au plus par numéro et par jour.
- **R-NOT-3** Appel : jamais « envoyé » automatiquement ; il apparaît dans la **liste d'appels** de l'accueil
  (rappel de la veille, RDV annulé par l'hôpital, suivi programmé). « Pas de réponse » → nouvel essai une heure plus
  tard, 3 essais au plus ; chaque appel est tracé.
- **R-NOT-4** Un email ou un SMS ne contient **jamais** de diagnostic ni d'information clinique. Pour une spécialité
  marquée « sensible » (ex. psychiatrie, infectiologie), il affiche « consultation spécialisée » au lieu du nom de la
  spécialité et du médecin.

## 8. Parcours utilisateurs

### Patient — première consultation (vue par l'agent d'accueil)
```
Patient au guichet, pièce d'identité en main
   ─► « Patients » : recherche (nom, téléphone) ─► introuvable ─► « Nouveau patient »
   ─► fiche : identité, contact, « Prévenir le patient par » Email / SMS / Appel ─► homonymes ? (vérifier)
   ─► « Créer le dossier » ─► numéro SS-000123-4 affiché, noté sur le carnet de santé
   ─► « Prendre un rendez-vous » ─► Spécialité (tuiles ou symptôme) ─► Médecin (lieu, prochaine dispo)
   ─► Jour (jours sans dispo grisés) ─► Heure ─► Récapitulatif lu avec le patient ─► Confirmer
   ─► référence (8 caractères) + consigne du jour J donnée au patient ; email/SMS de confirmation
   ─► J-1 : rappel email/SMS, ou appel de l'accueil ─► H-3 : rappel email/SMS
   ─► jour J : l'accueil marque « Arrivé » ─► consultation
```

### Patient — suivi
```
Consultation ─► le médecin clôture avec « Suivi nécessaire »
   ├─► créneau de son agenda ─► RDV de SUIVI confirmé, patient prévenu (email / SMS / liste d'appels)
   └─► délai « dans 3 mois » ─► premier créneau libre à partir du 29/12 réservé tout de suite
          ─► RDV de SUIVI confirmé, date donnée au patient par le médecin, patient prévenu
```

### Médecin — journée de consultation
```
Connexion ─► « Aujourd'hui » : liste ordonnée (heure, patient, n° dossier, type 1re/suivi, statut)
   ─► patient arrivé (bouton) ─► « Démarrer la consultation »
   ─► écran consultation : à gauche le dossier (identité, allergies en rouge, antécédents, consultations précédentes),
      à droite le formulaire (motif, observations, diagnostic, traitement, recommandations, conclusion)
   ─► « Suivi nécessaire ? » ─► un créneau de son agenda, ou un délai ─► « Clôturer »
   ─► retour à la liste, patient suivant
```

### Administrateur
```
Connexion ─► Tableau de bord (indicateurs) ─► Médecins (créer compte, spécialité, service)
   ─► Comptes (créer un agent d'accueil, suspendre, réinitialiser) ─► Spécialités / Services
   ─► Doublons de dossiers ─► Paramètres ─► Audit (filtres, export CSV)
```
