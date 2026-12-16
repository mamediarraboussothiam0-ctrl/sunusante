-- =====================================================================
-- SunuSanté — Données de DÉMONSTRATION (jamais en production)
-- Personnes fictives. Adresses en .test (domaine réservé : aucun email réel n'est envoyé).
-- Mot de passe de tous les comptes de démonstration : voir README.md, section « Comptes de démonstration ».
-- =====================================================================

INSERT INTO etablissement (code, nom, ville, adresse, telephone) VALUES
 ('HSJD', 'Hôpital Saint Jean de Dieu', 'Thiès', 'Route de Dakar, Thiès', '+221339511234'),
 ('HMT',  'Hôpital de Base Militaire de Thiès', 'Thiès', 'Camp militaire, Thiès', '+221339521234');

INSERT INTO service (etablissement_id, nom, localisation) VALUES
 (1, 'Cardiologie',            'Bâtiment B, rez-de-chaussée, porte 4'),
 (1, 'Pédiatrie',              'Bâtiment A, 1er étage'),
 (1, 'Gynécologie-Obstétrique','Pavillon Mère-Enfant'),
 (1, 'Endocrinologie',         'Bâtiment B, 1er étage, porte 12'),
 (2, 'Ophtalmologie',          'Aile Est, consultation externe'),
 (2, 'Médecine interne',       'Aile Ouest, porte 2');

-- Mot de passe de démonstration haché avec bcrypt (coût 12)
SET @mdp_demo = '$2a$12$pYwMgcPoVlN9FLDOop0kLueW52Q7Pp/TSAeozDhdz2Gwhp4J3NDL.';

INSERT INTO compte_utilisateur (email, telephone, mot_de_passe_hash, role_id, statut, email_verifie_le) VALUES
 ('admin@sunusante.test',     NULL,            @mdp_demo, 3, 'ACTIF', NOW()),
 ('c.diallo@sunusante.test',  '+221770000101', @mdp_demo, 2, 'ACTIF', NOW()),
 ('a.sy@sunusante.test',      '+221770000102', @mdp_demo, 2, 'ACTIF', NOW()),
 ('m.ba@sunusante.test',      '+221770000103', @mdp_demo, 2, 'ACTIF', NOW()),
 ('f.ndiaye@sunusante.test',  '+221770000104', @mdp_demo, 2, 'ACTIF', NOW()),
 ('o.sarr@sunusante.test',    '+221770000105', @mdp_demo, 2, 'ACTIF', NOW()),
 ('n.faye@sunusante.test',    '+221770000106', @mdp_demo, 2, 'ACTIF', NOW()),
 ('accueil@sunusante.test',   '+221770000301', @mdp_demo, 4, 'ACTIF', NOW());

INSERT INTO administrateur (compte_id, nom, prenom, fonction) VALUES
 ((SELECT id FROM compte_utilisateur WHERE email = 'admin@sunusante.test'), 'Diop', 'Abdou', 'Responsable informatique'),
 ((SELECT id FROM compte_utilisateur WHERE email = 'accueil@sunusante.test'), 'Sow', 'Khady', 'Agent d''accueil');

INSERT INTO medecin (compte_id, titre, nom, prenom, numero_ordre, specialite_id, service_id, duree_consultation_min, presentation)
SELECT c.id, v.titre, v.nom, v.prenom, v.ordre, s.id, v.service_id, v.duree, v.presentation
FROM (
    SELECT 'c.diallo@sunusante.test' AS email, 'Dr' AS titre, 'Diallo' AS nom, 'Cheikh Tidiane' AS prenom, 'DEMO-0101' AS ordre,
           'CARDIO' AS spec, 1 AS service_id, 30 AS duree, 'Hypertension, insuffisance cardiaque, bilans cardiaques.' AS presentation
    UNION ALL SELECT 'a.sy@sunusante.test', 'Pr', 'Sy', 'Aïssatou', 'DEMO-0102', 'PEDIA', 2, 20, 'Suivi de l''enfant, vaccinations, asthme de l''enfant.'
    UNION ALL SELECT 'm.ba@sunusante.test', 'Dr', 'Ba', 'Mamadou', 'DEMO-0103', 'ENDOC', 4, 30, 'Diabète de type 1 et 2, thyroïde.'
    UNION ALL SELECT 'f.ndiaye@sunusante.test', 'Dr', 'Ndiaye', 'Fatou Bintou', 'DEMO-0104', 'GYNECO', 3, 30, 'Suivi de grossesse, consultations prénatales.'
    UNION ALL SELECT 'o.sarr@sunusante.test', 'Dr', 'Sarr', 'Ousmane', 'DEMO-0105', 'OPHTA', 5, 20, 'Troubles de la vue, glaucome, cataracte.'
    UNION ALL SELECT 'n.faye@sunusante.test', 'Dr', 'Faye', 'Ndèye Coumba', 'DEMO-0106', 'MEDINT', 6, 30, 'Bilans, maladies chroniques, orientation.'
) v
JOIN compte_utilisateur c ON c.email = v.email
JOIN specialite s ON s.code = v.spec;

-- Plages hebdomadaires (les créneaux sont générés par l'application, Sprint 2)
INSERT INTO plage_disponibilite (medecin_id, service_id, jour_semaine, heure_debut, heure_fin, duree_creneau_min, valide_du)
SELECT m.id, v.service_id, v.jour, v.debut, v.fin, v.duree, CURDATE()
FROM (
    SELECT 'DEMO-0101' AS ordre, 1 AS service_id, 1 AS jour, '08:00:00' AS debut, '12:00:00' AS fin, 30 AS duree
    UNION ALL SELECT 'DEMO-0101', 1, 3, '08:00:00', '12:00:00', 30
    UNION ALL SELECT 'DEMO-0102', 2, 2, '08:30:00', '12:30:00', 20
    UNION ALL SELECT 'DEMO-0102', 2, 4, '14:00:00', '17:00:00', 20
    UNION ALL SELECT 'DEMO-0103', 4, 2, '14:00:00', '18:00:00', 30
    UNION ALL SELECT 'DEMO-0104', 3, 1, '09:00:00', '13:00:00', 30
    UNION ALL SELECT 'DEMO-0104', 3, 5, '09:00:00', '12:00:00', 30
    UNION ALL SELECT 'DEMO-0105', 5, 3, '08:00:00', '11:00:00', 20
    UNION ALL SELECT 'DEMO-0106', 6, 4, '08:00:00', '12:00:00', 30
) v
JOIN medecin m ON m.numero_ordre = v.ordre;

-- Patients de démonstration, dossiers créés à l'accueil (un par préférence de contact)
INSERT INTO patient (nom, prenom, nom_normalise, prenom_normalise, date_naissance, sexe, telephone, email,
                     preference_contact, adresse, commune, couverture_type, couverture_organisme) VALUES
 ('Thiam', 'Mame Diarra', 'THIAM', 'MAMEDIARRA', '1985-04-12', 'F', '+221770000201', 'patient@sunusante.test',
  'EMAIL', 'Cité Lamy', 'Thiès', 'IPM', 'IPM de démonstration'),
 ('Ndoye', 'Ibrahima', 'NDOYE', 'IBRAHIMA', '1962-09-03', 'M', '+221770000202', NULL,
  'SMS', 'Randoulène', 'Thiès', 'AUCUNE', NULL),
 ('Faye', 'Awa', 'FAYE', 'AWA', '1950-01-01', 'F', '+221770000203', NULL,
  'APPEL', 'Keur Mame El Hadji', 'Thiès', 'AUCUNE', NULL);
UPDATE patient SET precision_naissance = 'ANNEE' WHERE nom_normalise = 'FAYE';

INSERT INTO dossier_patient (patient_id, statut, origine, identite_verifiee_le, identite_verifiee_par)
SELECT p.id, 'VALIDE', 'ACCUEIL', NOW(), (SELECT id FROM compte_utilisateur WHERE email = 'accueil@sunusante.test')
FROM patient p ORDER BY p.id;
-- Numéros avec clé de Luhn, identiques à NumeroDossier.depuisIdentifiant(id) (calculés par l'application pour les
-- nouveaux dossiers).
UPDATE dossier_patient SET numero_dossier = 'SS-000001-8' WHERE id = 1;
UPDATE dossier_patient SET numero_dossier = 'SS-000002-6' WHERE id = 2;
UPDATE dossier_patient SET numero_dossier = 'SS-000003-4' WHERE id = 3;
