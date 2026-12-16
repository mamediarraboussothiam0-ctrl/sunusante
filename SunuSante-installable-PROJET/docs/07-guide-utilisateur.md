# 07 — Guide d'utilisation

Le patient n'utilise pas l'application : tout passe par l'**accueil**, les **médecins** et l'**administration**.

## Agent d'accueil

### Première visite d'un patient : créer son dossier
1. **Nouveau patient** (ou « Nouveau patient (première visite) » depuis **Patients**).
2. Remplissez la fiche avec la **pièce d'identité** : prénom, nom, date de naissance (ou seulement l'année), sexe,
   n° de la pièce, prise en charge (IPM, mutuelle…).
3. **Contact** : téléphone (celui d'un proche si le patient n'en a pas), email facultatif, et **« Prévenir le patient
   par »** : *Email*, *SMS* ou *Appel téléphonique de l'accueil*.
4. Laissez cochée « J'ai vérifié la pièce d'identité » (sinon le dossier reste provisoire jusqu'à sa présentation).
5. **Créer le dossier** : le numéro (ex. `SS-000123-4`) s'affiche ; notez-le sur le carnet de santé.

Si un patient du même nom, né à la même date, existe déjà, l'application vous le montre : ouvrez son dossier si c'est
la même personne, sinon « Personne différente : créer quand même » (l'administrateur vérifiera).

### Retrouver un patient
**Patients** : tapez son nom, son téléphone ou son numéro de dossier. La fiche montre ses coordonnées (bouton
**Modifier**, par exemple pour changer sa préférence de contact), ses rendez-vous et ses suivis à programmer.

### Prendre, déplacer, annuler un rendez-vous (au guichet ou au téléphone)
- Fiche du patient → **Prendre un rendez-vous** → spécialité (vous pouvez taper un symptôme : « cœur », « diabète ») →
  médecin → jour → heure → **Confirmer**. Donnez au patient la **référence** (8 caractères) et la consigne du jour J.
- Sur un rendez-vous à venir : **Déplacer** (autre date chez le même médecin) ou **Annuler** (le créneau est libéré).
- Rendez-vous annulé par l'hôpital (absence du médecin) : bouton **Nouvelle date (prioritaire)**.

Règles : au moins 2 h à l'avance, au plus 60 jours ; un seul rendez-vous à venir par médecin ; 3 au maximum.

### Aujourd'hui
Tous les rendez-vous du jour ; quand le patient se présente, **Arrivé** : le médecin le voit arrivé dans sa journée.

### Suivis à programmer
Suivis demandés par un médecin « dans 3 mois », « dans 6 mois »… quand son agenda n'est pas encore ouvert à cette
date. **Prendre le rendez-vous** ouvre directement l'agenda de ce médecin ; le rendez-vous devient le suivi de la
consultation et le patient est prévenu (pour « appel », il apparaît dans la liste d'appels).

### Appels à passer
Patients qui ont choisi d'être prévenus par téléphone : rappel du rendez-vous du lendemain, rendez-vous annulé par
l'hôpital, suivi qui vient d'être programmé. Appelez, puis **Patient joint** ou **Pas de réponse** (l'appel revient
une heure plus tard, 3 essais au plus). **Ouvrir la fiche** pour déplacer ou annuler pendant l'appel.

## Médecin

### Première connexion
L'administration crée votre compte ; vous recevez un email. Cliquez **Mot de passe oublié ou premier accès ?**,
saisissez votre adresse, puis le code reçu et votre mot de passe. Personne d'autre ne le connaît.

### Disponibilités
**Disponibilités** → **Nouvelle plage** : jour, heures, durée d'une consultation, lieu → **Ajouter la plage**. Les
créneaux sont générés automatiquement sur 8 semaines et proposés à l'accueil.
- **Désactiver** une plage : les créneaux libres disparaissent, les rendez-vous déjà pris sont conservés.
- **Absence** (congé, mission…) : l'application montre l'impact avant validation ; les patients sont prévenus
  (email, SMS, ou appel par l'accueil) et sont prioritaires pour une nouvelle date. Le motif reste interne.
- **Créneau exceptionnel** : pour recevoir un patient hors de vos plages.
- Dans **Agenda** (semaine/mois), cliquez sur un créneau pour le **bloquer** ou le **rouvrir**.

### Journée de consultation
**Aujourd'hui** : patients du jour dans l'ordre. **Arrivé**, **Absent**, ou directement **Consulter**.

Écran de consultation : dossier à gauche (allergies en rouge, antécédents, consultations précédentes), saisie à droite.
- *Notes cliniques* (motif, observations, diagnostic, traitement, conclusion) : réservées aux médecins.
- *Ordonnance* et *Pour le patient* (conseils à lui remettre).
- La saisie est **enregistrée automatiquement** toutes les 30 secondes.
- **Suivi nécessaire** : soit **un créneau de votre agenda** (rendez-vous confirmé tout de suite, patient prévenu),
  soit **un délai** (2 semaines à 1 an) : l'accueil programmera le rendez-vous et préviendra le patient.
- **Clôturer la consultation** : elle ne peut plus être modifiée ; pour compléter, ajoutez un **addendum** daté.

**Mes patients** : dossiers des patients que vous suivez (accès limité aux patients venus chez vous ou attendus dans
les 48 heures ; chaque ouverture de dossier est tracée).

## Administrateur
- **Tableau de bord** : activité, taux d'absence, délai moyen pour obtenir un rendez-vous par spécialité.
- **Médecins** : créer un compte (le médecin choisit lui-même son mot de passe), désactiver/réactiver.
- **Comptes** : **créer un agent d'accueil**, rechercher, suspendre, réactiver, réinitialiser l'accès.
- **Spécialités et services** : ajouter, activer, marquer une spécialité comme *sensible* (ni médecin ni spécialité
  dans les emails et SMS).
- **Doublons de dossiers** : comparer, puis « Personnes différentes » ou « Même personne : fusionner ».
- **Paramètres** : délais, rappels, nombre de SMS par jour, sécurité, consigne du jour J (valeurs bornées).
- **Journal d'audit** : filtrer par date, action, compte ; **Exporter en CSV**.

L'administrateur n'a **aucun accès** au contenu médical des dossiers.

## Exploitation (service informatique)
| Tâche | Commande |
|---|---|
| Installer / réinitialiser la base | `.\database\installer-base.ps1 -AvecDemo` |
| Construire l'application | `mvn package -DskipTests` → `target\sunusante.jar` |
| Lancer l'application | double-clic sur `SunuSante.bat` |
| Activer l'envoi Gmail | `.\config\configurer-email.ps1` puis `.\config\tester-email.ps1 adresse@gmail.com` |
| Activer les SMS réels | `sms.mode=orange` + identifiants Orange dans `config\application.local.properties` |
| Sauvegarder | `.\database\sauvegarder.ps1` (à planifier chaque jour ; 14 sauvegardes conservées) |
| Vérifier une sauvegarde | `.\database\restaurer.ps1 -Fichier .\sauvegardes\<fichier>.sql.zip` (base de vérification) |
| Restaurer la production | `.\database\restaurer.ps1 -Fichier ... -Base sunusante -Confirmer` |
| Rappels sans poste allumé | `java -cp target\sunusante.jar sn.sunusante.notification.WorkerAutonome` (tâche planifiée au démarrage) |
