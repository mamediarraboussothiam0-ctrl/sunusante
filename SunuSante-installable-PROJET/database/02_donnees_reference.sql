-- =====================================================================
-- SunuSanté — Données de référence (nécessaires au fonctionnement)
-- À exécuter après 01_schema.sql
-- =====================================================================

INSERT INTO role (id, code, libelle) VALUES
 (2, 'MEDECIN', 'Médecin spécialiste'),
 (3, 'ADMIN',   'Administrateur'),
 (4, 'ACCUEIL', 'Agent d''accueil');

INSERT INTO permission (code, libelle, donnee_medicale) VALUES
 ('PATIENT_GERER',           'Créer un dossier patient et modifier ses coordonnées',     FALSE),
 ('APPELS_GERER',            'Passer les appels de rappel aux patients',                 FALSE),
 ('AGENDA_GERER',            'Gérer ses disponibilités et créneaux',                     FALSE),
 ('RDV_VOIR_MEDECIN',        'Voir les rendez-vous de son agenda',                       FALSE),
 ('RDV_CREER_SUIVI',         'Programmer un rendez-vous de suivi',                       FALSE),
 ('RDV_MARQUER_PRESENCE',    'Marquer l''arrivée ou l''absence d''un patient',           FALSE),
 ('RDV_RESERVER_POUR_AUTRUI','Prendre, déplacer ou annuler le rendez-vous d''un patient', FALSE),
 ('DOSSIER_ADMIN_LIRE',      'Lire les données administratives d''un dossier',          FALSE),
 ('IDENTITE_VERIFIER',       'Valider l''identité d''un patient sur pièce',             FALSE),
 ('DOSSIER_FUSIONNER',       'Fusionner deux dossiers en doublon',                       FALSE),
 ('DOSSIER_MEDICAL_LIRE',    'Lire le contenu médical d''un dossier',                   TRUE),
 ('DOSSIER_MEDICAL_ECRIRE',  'Ajouter antécédents, allergies',                           TRUE),
 ('CONSULTATION_ECRIRE',     'Rédiger et clôturer une consultation',                     TRUE),
 ('COMPTE_GERER',            'Gérer les comptes utilisateurs',                           FALSE),
 ('MEDECIN_GERER',           'Créer et modifier les médecins',                           FALSE),
 ('REFERENTIEL_GERER',       'Gérer spécialités, services, établissements',             FALSE),
 ('PARAMETRE_GERER',         'Modifier les paramètres du système',                       FALSE),
 ('STATS_VOIR',              'Voir les statistiques agrégées',                           FALSE),
 ('AUDIT_VOIR',              'Consulter le journal d''audit',                           FALSE);

INSERT INTO role_permission (role_id, permission_code) VALUES
 (2,'AGENDA_GERER'),(2,'RDV_VOIR_MEDECIN'),(2,'RDV_CREER_SUIVI'),(2,'RDV_MARQUER_PRESENCE'),
 (2,'DOSSIER_ADMIN_LIRE'),(2,'IDENTITE_VERIFIER'),(2,'DOSSIER_MEDICAL_LIRE'),
 (2,'DOSSIER_MEDICAL_ECRIRE'),(2,'CONSULTATION_ECRIRE'),
 (3,'COMPTE_GERER'),(3,'MEDECIN_GERER'),(3,'REFERENTIEL_GERER'),(3,'PARAMETRE_GERER'),
 (3,'STATS_VOIR'),(3,'AUDIT_VOIR'),(3,'DOSSIER_ADMIN_LIRE'),(3,'DOSSIER_FUSIONNER'),
 (4,'PATIENT_GERER'),(4,'RDV_RESERVER_POUR_AUTRUI'),(4,'RDV_MARQUER_PRESENCE'),(4,'DOSSIER_ADMIN_LIRE'),
 (4,'IDENTITE_VERIFIER'),(4,'APPELS_GERER');

INSERT INTO parametre (cle, valeur, description) VALUES
 ('rdv.delai_min_reservation_heures', '2',  'Délai minimal entre la réservation et le début du RDV'),
 ('rdv.horizon_reservation_jours',    '60', 'Pas de rendez-vous au-delà de ce nombre de jours'),
 ('rdv.max_actifs_par_patient',       '3',  'Nombre maximal de RDV à venir par patient'),
 ('agenda.horizon_generation_jours',  '56', 'Horizon de génération automatique des créneaux'),
 ('rappel.premier_heures',            '24', 'Premier rappel avant le RDV (heures)'),
 ('rappel.second_heures',             '3',  'Second rappel avant le RDV (heures, 0 = désactivé)'),
 ('securite.max_tentatives',          '5',  'Échecs de connexion avant verrouillage'),
 ('securite.verrouillage_minutes',    '15', 'Durée du verrouillage après trop d''échecs'),
 ('securite.inactivite_minutes',      '15', 'Déconnexion automatique après inactivité'),
 ('code.validite_minutes',            '15', 'Validité d''un code de vérification'),
 ('sms.max_par_jour',                 '3',  'Nombre maximal de SMS par patient et par jour'),
 ('message.jour_j', 'Présentez-vous 15 minutes avant l''heure avec votre pièce d''identité, votre carnet de santé et vos anciens examens.',
                    'Consigne donnée au patient et envoyée dans les emails');

INSERT INTO specialite (code, libelle, description, sensible) VALUES
 ('CARDIO',   'Cardiologie',                 'Cœur, tension artérielle, douleurs thoraciques, essoufflement', FALSE),
 ('PEDIA',    'Pédiatrie',                   'Santé des enfants de 0 à 15 ans', FALSE),
 ('GYNECO',   'Gynécologie-Obstétrique',     'Suivi de grossesse, santé de la femme', FALSE),
 ('MEDINT',   'Médecine interne',            'Maladies générales, bilans, diagnostic difficile', FALSE),
 ('ENDOC',    'Endocrinologie-Diabétologie', 'Diabète, thyroïde, hormones', FALSE),
 ('OPHTA',    'Ophtalmologie',               'Yeux, vue, lunettes', FALSE),
 ('ORL',      'ORL',                         'Oreilles, nez, gorge', FALSE),
 ('DERMATO',  'Dermatologie',                'Peau, cheveux, ongles', FALSE),
 ('NEURO',    'Neurologie',                  'Maux de tête, AVC, épilepsie, nerfs', FALSE),
 ('PNEUMO',   'Pneumologie',                 'Poumons, asthme, toux persistante', FALSE),
 ('GASTRO',   'Gastro-entérologie',          'Estomac, intestins, foie', FALSE),
 ('RHUMATO',  'Rhumatologie',                'Articulations, dos, os', FALSE),
 ('TRAUMA',   'Traumatologie-Orthopédie',    'Fractures, entorses, chirurgie des os', FALSE),
 ('UROLOGIE', 'Urologie',                    'Reins, vessie, prostate', FALSE),
 ('NEPHRO',   'Néphrologie',                 'Maladies des reins, dialyse', FALSE),
 ('PSY',      'Psychiatrie',                 'Santé mentale', TRUE),
 ('INFECTIO', 'Maladies infectieuses',       'Infections, maladies tropicales', TRUE);

-- Mots du quotidien pour la recherche par symptôme (« j'ai mal au cœur, c'est quel spécialiste ? »)
UPDATE specialite SET mots_cles = CASE code
  WHEN 'CARDIO'   THEN 'coeur cœur tension hypertension palpitations essoufflement douleur poitrine thorax malaise'
  WHEN 'PEDIA'    THEN 'enfant bébé nourrisson vaccin croissance fièvre enfant'
  WHEN 'GYNECO'   THEN 'grossesse enceinte accouchement règles femme prénatal contraception'
  WHEN 'MEDINT'   THEN 'bilan fatigue fièvre amaigrissement maladie chronique généraliste'
  WHEN 'ENDOC'    THEN 'diabète sucre glycémie thyroïde goitre hormones poids obésité'
  WHEN 'OPHTA'    THEN 'yeux œil oeil vue lunettes vision cataracte glaucome'
  WHEN 'ORL'      THEN 'oreille nez gorge sinus angine audition surdité ronflement'
  WHEN 'DERMATO'  THEN 'peau bouton démangeaison eczéma cheveux ongles tache'
  WHEN 'NEURO'    THEN 'tête migraine maux de tête avc paralysie épilepsie convulsions vertige'
  WHEN 'PNEUMO'   THEN 'poumon toux asthme respiration essoufflement tuberculose'
  WHEN 'GASTRO'   THEN 'ventre estomac intestin foie digestion diarrhée constipation hépatite ulcère'
  WHEN 'RHUMATO'  THEN 'articulation genou dos rhumatisme arthrose os douleurs'
  WHEN 'TRAUMA'   THEN 'fracture entorse os accident chute genou épaule'
  WHEN 'UROLOGIE' THEN 'urine prostate vessie rein calcul'
  WHEN 'NEPHRO'   THEN 'rein reins insuffisance rénale dialyse'
  WHEN 'PSY'      THEN 'stress angoisse dépression sommeil santé mentale'
  WHEN 'INFECTIO' THEN 'infection paludisme palu fièvre typhoïde'
  ELSE mots_cles END;
