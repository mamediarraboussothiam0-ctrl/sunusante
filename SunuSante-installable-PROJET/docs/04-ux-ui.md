# 04 — Proposition UX / UI

## 1. Principes (issus du débat, `05-conseil-experts.md`)
1. **Une décision par écran** dans la prise de rendez-vous (entonnoir), retour arrière toujours possible : l'agent
   la mène **avec le patient** devant lui ou au téléphone.
2. **Prévenir l'erreur plutôt que l'expliquer** : jours sans disponibilité grisés, heures déjà prises invisibles,
   bouton « Confirmer » désactivé tant que le formulaire est incomplet, formats pré-remplis (`+221`).
3. **Langage du guichet** : « Nouveau patient », « Prendre un rendez-vous », « Suivis à programmer », « Appels à
   passer » ; chaque spécialité est décrite avec des mots simples (« Cœur, tension ») et l'agent peut taper un
   symptôme.
4. **L'écran de succès est une consigne à dire au patient** : date, heure, lieu (bâtiment/porte), référence,
   « présentez-vous 15 min avant avec votre pièce d'identité et votre carnet de santé ».
5. **Le médecin ne clique pas pour rien** : la journée s'ouvre sur la liste du jour ; consultation = dossier à gauche,
   formulaire à droite ; suivi en un bloc intégré, pas un autre écran.
6. **Lisibilité** : police 14 px minimum, contrastes AA, icônes toujours accompagnées d'un
   libellé, couleurs de statut doublées d'un texte (daltonisme).
7. **Fonctionne sur un petit écran de portable** (1366 × 768) sans défilement horizontal.

## 2. Identité visuelle
| Élément | Choix |
|---|---|
| Thème | AtlantaFX *Primer Light* (moderne, sobre), surcharge CSS `app.css` |
| Couleur primaire | Vert santé `#0F7B5F` (confiance, renvoie au vert du drapeau sans le copier) |
| Accent | Jaune doux `#F2B705` pour les éléments « à faire » |
| Alerte | Rouge `#C62828` (allergies, annulations) |
| Statuts RDV | Confirmé = vert, Arrivé = bleu, Terminé = gris, Annulé = rouge, À reprogrammer = orange |
| Icônes | Ikonli (Material Design 2) |
| Typographie | Police système (Segoe UI sous Windows) : aucune police à télécharger |

## 3. Écrans

### Communs
- **Connexion** (personnel uniquement) : panneau gauche vert (le parcours du patient, de l'accueil à la consultation
  de suivi), panneau droit : email, mot de passe, « Se connecter », « Mot de passe oublié ou premier accès ? ».
  Une phrase rappelle que les patients n'ont pas de compte.

### Agent d'accueil (barre latérale : Aujourd'hui · Patients · Nouveau patient · Suivis à programmer · Appels à passer)
- **Aujourd'hui** : compteurs (attendus / arrivés / vus) et RDV du jour de tous les médecins (heure, patient,
  médecin, statut) ; bouton **Arrivé**.
- **Patients** : un seul champ de recherche (nom, téléphone ou n° de dossier) ; résultats en cartes ; bouton
  « Nouveau patient (première visite) ».
- **Nouveau patient** : identité (date de naissance ou seulement l'année), pièce d'identité, couverture ; contact :
  téléphone (+221), email facultatif, **« Prévenir le patient par » Email / SMS / Appel** ; case « J'ai vérifié la
  pièce d'identité ». Si des homonymes existent : panneau qui les montre (« Ouvrir ce dossier » / « Personne
  différente : créer quand même »). Succès : **numéro de dossier en grand** + « Prendre un rendez-vous ».
- **Fiche patient** : coordonnées et préférence de contact (bouton Modifier), badge identité, RDV à venir
  (**Déplacer**, **Annuler**, « Nouvelle date (prioritaire) » si annulé par l'hôpital), suivis à programmer.
- **Prendre un rendez-vous** : étape 1 tuiles de spécialités + recherche par symptôme ; étape 2 cartes médecins (nom,
  lieu, « prochaine disponibilité ») ; étape 3 bande de jours + grille d'heures ; étape 4 « Vérifiez le rendez-vous
  avec le patient » + motif facultatif → Confirmer ; succès : référence + « À dire au patient : … ».
- **Suivis à programmer** : patient, médecin, « à partir du … » ; bouton « Prendre le rendez-vous » qui ouvre
  directement l'agenda de ce médecin.
- **Appels à passer** : patient, téléphone, motif (rappel, RDV annulé, suivi programmé), message à dire, essais
  restants ; boutons **Patient joint**, **Pas de réponse**, **Ouvrir la fiche**.

### Médecin (barre latérale : Aujourd'hui · Agenda · Disponibilités · Mes patients)
- **Aujourd'hui** : compteurs (attendus / arrivés / terminés / absents) + liste chronologique ; actions : « Arrivé »,
  « Absent », « Consulter ».
- **Agenda** : vue semaine (colonnes jours × lignes horaires, RDV en blocs colorés) et vue mois (nombre de RDV par
  jour) ; clic sur un créneau libre → bloquer ; clic sur un RDV → détail.
- **Disponibilités** : liste des plages (« Lundi 08:00–12:00 · 30 min · Cardiologie bât. B ») + formulaire d'ajout ;
  bouton « Déclarer une absence » (période, type) avec aperçu des RDV impactés avant validation ;
  bouton « Ouvrir un créneau exceptionnel ».
- **Consultation** : bandeau patient (nom, âge, sexe, n° dossier, badge identité, **allergies en rouge**) ;
  gauche : antécédents + consultations précédentes ; droite : motif, observations, diagnostic, traitement /
  ordonnance, « Pour le patient », conclusion ; bloc **« Suivi nécessaire »** : soit un créneau libre de son agenda,
  soit « Dans … » (2 semaines à 1 an ; les deux choix s'excluent) ; brouillon enregistré automatiquement ; bouton
  « Clôturer ».

### Administrateur (Tableau de bord · Médecins · Spécialités & services · Comptes · Doublons · Paramètres · Audit)
- **Tableau de bord** : RDV du jour / semaine, taux d'absence, délai moyen d'obtention d'un RDV par spécialité,
  comptes en attente, notifications en échec.
- Tableaux avec recherche et filtres ; formulaires en panneau latéral (on ne quitte pas la liste).
- **Comptes** : formulaire « Créer un agent d'accueil » ; suspendre, réactiver, réinitialiser l'accès.
- **Audit** : filtres par date, utilisateur, action, résultat ; export CSV.

## 4. États et messages
| Situation | Message (ton simple, actionnable) |
|---|---|
| Créneau pris entre-temps | « Ce créneau vient d'être réservé par quelqu'un d'autre. Voici les heures encore libres ce jour-là. » (la grille se rafraîchit) |
| Homonyme | « Un patient du même nom, né à la même date, existe déjà. » + les dossiers trouvés, pour vérifier avant de créer |
| Préférence Email sans adresse | « Une adresse email est nécessaire pour prévenir le patient par email. » (sous le champ) |
| Médecin absent | RDV « À reprogrammer » sur la fiche avec le bouton « Nouvelle date (prioritaire) » ; patient prévenu (email, SMS ou liste d'appels) |
| Chargement | Indicateur dans le bouton, jamais d'écran figé (tous les appels base en arrière-plan) |

## 5. Évolutions UX identifiées
Wolof (libellés et messages vocaux), appels vocaux automatiques, personnes à charge, borne ou site web patient
(réalisés en V2, étiquette Git `v2-web`, non retenus pour la version finale — ADR-010).
