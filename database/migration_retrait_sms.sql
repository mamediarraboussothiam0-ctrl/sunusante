-- Retrait de l'envoi de SMS : le patient est prévenu par email ou par un appel de l'accueil.
-- À exécuter une seule fois sur une base existante (une base neuve créée par 01_schema.sql est déjà à jour).
-- Les patients qui avaient choisi le SMS passent à l'email s'ils ont une adresse, sinon à l'appel de l'accueil.

UPDATE patient
   SET preference_contact = IF(email IS NULL OR email = '', 'APPEL', 'EMAIL')
 WHERE preference_contact = 'SMS';

-- Historique des SMS de démonstration (jamais envoyés pour de vrai : mode console)
DELETE FROM notification WHERE canal = 'SMS';
DELETE FROM code_verification WHERE canal = 'SMS';
DELETE FROM parametre WHERE cle = 'sms.max_par_jour';

ALTER TABLE patient MODIFY preference_contact ENUM('APPEL','EMAIL') NOT NULL DEFAULT 'APPEL' COMMENT 'Comment prévenir le patient';
ALTER TABLE notification MODIFY canal ENUM('EMAIL','APPEL') NOT NULL COMMENT 'APPEL : à faire par téléphone par l''accueil (liste d''appels)';
ALTER TABLE code_verification MODIFY canal ENUM('EMAIL') NOT NULL;
