-- =====================================================================
-- SunuSanté — Schéma de la base de données (v2, après revue du conseil)
-- Compatible MySQL 8.0.16+ et MariaDB 10.4+ (XAMPP)
-- Encodage : utf8mb4 / moteur : InnoDB / fuseau métier : Africa/Dakar (UTC+0)
-- S'exécute dans la base courante (créée par 00_creer_base.sql ou par les tests).
-- Les triggers utilisent la syntaxe DELIMITER (client mysql, phpMyAdmin et ScriptSql.java).
-- =====================================================================

-- ---------------------------------------------------------------------
-- Contexte « Organisation »
-- ---------------------------------------------------------------------
CREATE TABLE etablissement (
    id            INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    code          VARCHAR(20)  NOT NULL,
    nom           VARCHAR(150) NOT NULL,
    ville         VARCHAR(80)  NOT NULL,
    adresse       VARCHAR(255) NULL,
    telephone     VARCHAR(20)  NULL,
    actif         BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT uk_etablissement_code UNIQUE (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE service (
    id               INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    etablissement_id INT UNSIGNED NOT NULL,
    nom              VARCHAR(120) NOT NULL,
    localisation     VARCHAR(150) NULL COMMENT 'Bâtiment, étage, porte : affiché au patient',
    telephone        VARCHAR(20)  NULL,
    actif            BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT uk_service UNIQUE (etablissement_id, nom),
    CONSTRAINT fk_service_etab FOREIGN KEY (etablissement_id) REFERENCES etablissement(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE specialite (
    id           INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    code         VARCHAR(30)  NOT NULL,
    libelle      VARCHAR(100) NOT NULL,
    description  VARCHAR(255) NULL COMMENT 'Aide au patient en mots simples',
    mots_cles    VARCHAR(500) NULL COMMENT 'Symptômes courants pour la recherche : « cœur, tension, essoufflement »',
    sensible     BOOLEAN      NOT NULL DEFAULT FALSE COMMENT 'Emails anonymisés (R-NOT-3)',
    active       BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT uk_specialite_code UNIQUE (code),
    CONSTRAINT uk_specialite_libelle UNIQUE (libelle)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- Contexte « Identité & Accès »
-- ---------------------------------------------------------------------
CREATE TABLE role (
    id       TINYINT UNSIGNED PRIMARY KEY,
    code     VARCHAR(20) NOT NULL,
    libelle  VARCHAR(60) NOT NULL,
    CONSTRAINT uk_role_code UNIQUE (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE permission (
    code               VARCHAR(50)  PRIMARY KEY,
    libelle            VARCHAR(150) NOT NULL,
    donnee_medicale    BOOLEAN      NOT NULL DEFAULT FALSE COMMENT 'Jamais attribuable au rôle ADMIN (trigger)'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE role_permission (
    role_id          TINYINT UNSIGNED NOT NULL,
    permission_code  VARCHAR(50) NOT NULL,
    PRIMARY KEY (role_id, permission_code),
    CONSTRAINT fk_rp_role FOREIGN KEY (role_id) REFERENCES role(id),
    CONSTRAINT fk_rp_perm FOREIGN KEY (permission_code) REFERENCES permission(code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Le compte sert UNIQUEMENT à se connecter. Aucune donnée médicale ni d'état civil.
-- Le téléphone n'est pas unique : un même numéro est souvent partagé en famille.
CREATE TABLE compte_utilisateur (
    id                   INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    email                VARCHAR(190) NOT NULL COMMENT 'Stocké en minuscules ; canal de vérification en V1',
    telephone            VARCHAR(16)  NULL COMMENT 'Format normalisé +221XXXXXXXXX',
    mot_de_passe_hash    VARCHAR(100) NULL COMMENT 'bcrypt ; NULL tant qu''un compte créé par l''admin n''est pas activé',
    role_id              TINYINT UNSIGNED NOT NULL,
    statut               ENUM('EN_ATTENTE_VERIFICATION','ACTIF','SUSPENDU','DESACTIVE') NOT NULL DEFAULT 'EN_ATTENTE_VERIFICATION',
    email_verifie_le     DATETIME NULL,
    telephone_verifie_le DATETIME NULL,
    tentatives_echouees  TINYINT UNSIGNED NOT NULL DEFAULT 0,
    verrouille_jusqua    DATETIME NULL,
    dernier_login_le     DATETIME NULL,
    cree_le              DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    maj_le               DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_compte_email UNIQUE (email),
    CONSTRAINT ck_compte_actif CHECK (statut <> 'ACTIF' OR mot_de_passe_hash IS NOT NULL),
    CONSTRAINT fk_compte_role  FOREIGN KEY (role_id) REFERENCES role(id),
    INDEX idx_compte_tel (telephone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Codes à usage unique. Seule l'empreinte HMAC-SHA256 (clé serveur) est stockée.
CREATE TABLE code_verification (
    id          INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    compte_id   INT UNSIGNED NOT NULL,
    canal       ENUM('EMAIL','SMS') NOT NULL,
    objet       ENUM('REINITIALISATION_MDP') NOT NULL COMMENT 'Choix du mot de passe (compte créé par l''admin, oubli)',
    code_hmac   CHAR(64)  NOT NULL,
    expire_le   DATETIME  NOT NULL,
    tentatives  TINYINT UNSIGNED NOT NULL DEFAULT 0,
    utilise_le  DATETIME  NULL,
    invalide_le DATETIME  NULL COMMENT 'Remplacé par un code plus récent',
    cree_le     DATETIME  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_code_compte (compte_id, objet, cree_le),
    CONSTRAINT fk_code_compte FOREIGN KEY (compte_id) REFERENCES compte_utilisateur(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE administrateur (
    id         INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    compte_id  INT UNSIGNED NOT NULL,
    nom        VARCHAR(80)  NOT NULL,
    prenom     VARCHAR(80)  NOT NULL,
    fonction   VARCHAR(100) NULL,
    CONSTRAINT uk_admin_compte UNIQUE (compte_id),
    CONSTRAINT fk_admin_compte FOREIGN KEY (compte_id) REFERENCES compte_utilisateur(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE medecin (
    id                      INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    compte_id               INT UNSIGNED NOT NULL,
    titre                   ENUM('Dr','Pr') NOT NULL DEFAULT 'Dr',
    nom                     VARCHAR(80)  NOT NULL,
    prenom                  VARCHAR(80)  NOT NULL,
    numero_ordre            VARCHAR(30)  NULL COMMENT 'N° d''inscription à l''Ordre des médecins',
    specialite_id           INT UNSIGNED NOT NULL,
    service_id              INT UNSIGNED NOT NULL COMMENT 'Service principal',
    telephone_pro           VARCHAR(16)  NULL,
    presentation            VARCHAR(500) NULL,
    duree_consultation_min  SMALLINT UNSIGNED NOT NULL DEFAULT 30,
    actif                   BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT uk_medecin_compte UNIQUE (compte_id),
    CONSTRAINT uk_medecin_ordre  UNIQUE (numero_ordre),
    CONSTRAINT ck_medecin_duree  CHECK (duree_consultation_min BETWEEN 10 AND 120),
    CONSTRAINT fk_medecin_compte FOREIGN KEY (compte_id) REFERENCES compte_utilisateur(id),
    CONSTRAINT fk_medecin_spec   FOREIGN KEY (specialite_id) REFERENCES specialite(id),
    CONSTRAINT fk_medecin_serv   FOREIGN KEY (service_id) REFERENCES service(id),
    INDEX idx_medecin_spec (specialite_id, actif)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- Contexte « Dossier patient »
-- ---------------------------------------------------------------------
-- La PERSONNE, enregistrée par l'agent d'accueil à sa première visite (pièce d'identité en main).
-- Le patient n'a pas de compte : il est prévenu de ses rendez-vous selon sa préférence (email, SMS ou appel).
CREATE TABLE patient (
    id                    INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    nom                   VARCHAR(80)  NOT NULL,
    prenom                VARCHAR(80)  NOT NULL,
    nom_naissance         VARCHAR(80)  NULL COMMENT 'Nom de jeune fille',
    nom_normalise         VARCHAR(80)  NOT NULL COMMENT 'Majuscules, sans accents, espaces, apostrophes ni tirets (N''DIAYE = NDIAYE)',
    prenom_normalise      VARCHAR(80)  NOT NULL,
    date_naissance        DATE         NOT NULL,
    precision_naissance   ENUM('JOUR','ANNEE') NOT NULL DEFAULT 'JOUR' COMMENT 'ANNEE = « né vers 1960 »',
    sexe                  ENUM('M','F') NOT NULL,
    telephone             VARCHAR(16)  NOT NULL,
    email                 VARCHAR(190) NULL,
    preference_contact    ENUM('APPEL','SMS','EMAIL') NOT NULL DEFAULT 'APPEL' COMMENT 'Comment prévenir le patient',
    adresse               VARCHAR(255) NULL,
    commune               VARCHAR(80)  NOT NULL,
    nin                   VARCHAR(20)  NULL COMMENT 'N° d''identification nationale (CNI), optionnel',
    profession            VARCHAR(100) NULL,
    contact_urgence_nom   VARCHAR(120) NULL,
    contact_urgence_tel   VARCHAR(16)  NULL,
    contact_urgence_lien  VARCHAR(40)  NULL,
    couverture_type       ENUM('AUCUNE','IPM','ASSURANCE','MUTUELLE','CMU','SESAME','AUTRE') NOT NULL DEFAULT 'AUCUNE',
    couverture_organisme  VARCHAR(120) NULL,
    couverture_numero     VARCHAR(60)  NULL,
    cree_le               DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    maj_le                DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_patient_nin    UNIQUE (nin),
    CONSTRAINT ck_patient_email  CHECK (preference_contact <> 'EMAIL' OR email IS NOT NULL),
    INDEX idx_patient_identite (nom_normalise, prenom_normalise, date_naissance),
    INDEX idx_patient_tel (telephone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Le DOSSIER : numéro unique et immuable, statut, cycle de vie. 1 patient = 1 dossier.
CREATE TABLE dossier_patient (
    id                     INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    numero_dossier         VARCHAR(20)  NULL COMMENT 'SS-000123-6, attribué juste après insertion, puis immuable (trigger)',
    patient_id             INT UNSIGNED NOT NULL,
    statut                 ENUM('PROVISOIRE','VALIDE','FUSIONNE','ARCHIVE') NOT NULL DEFAULT 'PROVISOIRE',
    origine                ENUM('ACCUEIL','MEDECIN') NOT NULL DEFAULT 'ACCUEIL',
    identite_verifiee_le   DATETIME NULL,
    identite_verifiee_par  INT UNSIGNED NULL COMMENT 'Compte ayant vu la pièce d''identité',
    fusionne_vers_id       INT UNSIGNED NULL,
    cree_le                DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_dossier_numero  UNIQUE (numero_dossier),
    CONSTRAINT uk_dossier_patient UNIQUE (patient_id),
    CONSTRAINT ck_dossier_valide  CHECK (statut <> 'VALIDE' OR identite_verifiee_le IS NOT NULL),
    CONSTRAINT ck_dossier_fusion  CHECK ((statut = 'FUSIONNE') = (fusionne_vers_id IS NOT NULL)),
    CONSTRAINT fk_dossier_patient FOREIGN KEY (patient_id) REFERENCES patient(id),
    CONSTRAINT fk_dossier_verif   FOREIGN KEY (identite_verifiee_par) REFERENCES compte_utilisateur(id),
    CONSTRAINT fk_dossier_fusion  FOREIGN KEY (fusionne_vers_id) REFERENCES dossier_patient(id),
    INDEX idx_dossier_statut (statut)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Doublons potentiels détectés à l'inscription (homonymes, dates approximatives) : traités par l'administrateur.
CREATE TABLE doublon_suspect (
    id                   INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    dossier_id           INT UNSIGNED NOT NULL COMMENT 'Dossier récent',
    dossier_similaire_id INT UNSIGNED NOT NULL COMMENT 'Dossier existant qui lui ressemble',
    critere              VARCHAR(100) NOT NULL COMMENT 'Ex. NOM+PRENOM+DATE_NAISSANCE',
    statut               ENUM('A_TRAITER','FUSIONNE','ECARTE') NOT NULL DEFAULT 'A_TRAITER',
    traite_par           INT UNSIGNED NULL,
    traite_le            DATETIME NULL,
    cree_le              DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_doublon UNIQUE (dossier_id, dossier_similaire_id),
    CONSTRAINT fk_doublon_d1 FOREIGN KEY (dossier_id) REFERENCES dossier_patient(id),
    CONSTRAINT fk_doublon_d2 FOREIGN KEY (dossier_similaire_id) REFERENCES dossier_patient(id),
    CONSTRAINT fk_doublon_par FOREIGN KEY (traite_par) REFERENCES compte_utilisateur(id),
    INDEX idx_doublon_statut (statut)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Contenu médical (jamais lu par le rôle ADMIN)
CREATE TABLE antecedent (
    id           INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    dossier_id   INT UNSIGNED NOT NULL,
    type         ENUM('MEDICAL','CHIRURGICAL','FAMILIAL','GYNECO_OBSTETRICAL','MODE_DE_VIE') NOT NULL,
    libelle      VARCHAR(200) NOT NULL,
    details      TEXT NULL,
    annee        SMALLINT UNSIGNED NULL,
    medecin_id   INT UNSIGNED NOT NULL,
    cree_le      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_ant_dossier FOREIGN KEY (dossier_id) REFERENCES dossier_patient(id),
    CONSTRAINT fk_ant_medecin FOREIGN KEY (medecin_id) REFERENCES medecin(id),
    INDEX idx_ant_dossier (dossier_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE allergie (
    id           INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    dossier_id   INT UNSIGNED NOT NULL,
    substance    VARCHAR(150) NOT NULL,
    reaction     VARCHAR(255) NULL,
    severite     ENUM('LEGERE','MODEREE','SEVERE') NOT NULL DEFAULT 'MODEREE',
    medecin_id   INT UNSIGNED NOT NULL,
    cree_le      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_allergie UNIQUE (dossier_id, substance),
    CONSTRAINT fk_all_dossier FOREIGN KEY (dossier_id) REFERENCES dossier_patient(id),
    CONSTRAINT fk_all_medecin FOREIGN KEY (medecin_id) REFERENCES medecin(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- Contexte « Agenda »
-- Toute écriture dans l'agenda d'un médecin commence par SELECT … FROM medecin WHERE id=? FOR UPDATE
-- (sérialise génération, créneaux exceptionnels et indisponibilités ; contrôle de chevauchement fiable).
-- ---------------------------------------------------------------------
CREATE TABLE plage_disponibilite (
    id                  INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    medecin_id          INT UNSIGNED NOT NULL,
    service_id          INT UNSIGNED NOT NULL COMMENT 'Lieu de consultation',
    jour_semaine        TINYINT UNSIGNED NOT NULL COMMENT '1 = lundi … 7 = dimanche (ISO-8601)',
    heure_debut         TIME NOT NULL,
    heure_fin           TIME NOT NULL,
    duree_creneau_min   SMALLINT UNSIGNED NOT NULL,
    valide_du           DATE NOT NULL,
    valide_au           DATE NULL,
    active              BOOLEAN NOT NULL DEFAULT TRUE,
    cree_le             DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ck_plage_jour   CHECK (jour_semaine BETWEEN 1 AND 7),
    CONSTRAINT ck_plage_heures CHECK (heure_fin > heure_debut),
    CONSTRAINT ck_plage_duree  CHECK (duree_creneau_min BETWEEN 10 AND 120),
    CONSTRAINT ck_plage_dates  CHECK (valide_au IS NULL OR valide_au >= valide_du),
    CONSTRAINT fk_plage_medecin FOREIGN KEY (medecin_id) REFERENCES medecin(id),
    CONSTRAINT fk_plage_service FOREIGN KEY (service_id) REFERENCES service(id),
    INDEX idx_plage_medecin (medecin_id, active, jour_semaine)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Congés, missions, formations : ferme les créneaux sur une période
CREATE TABLE indisponibilite (
    id          INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    medecin_id  INT UNSIGNED NOT NULL,
    debut       DATETIME NOT NULL,
    fin         DATETIME NOT NULL,
    type        ENUM('CONGE','MISSION','FORMATION','MALADIE','URGENCE','AUTRE') NOT NULL,
    motif       VARCHAR(255) NULL COMMENT 'Interne, jamais envoyé au patient',
    annulee_le  DATETIME NULL,
    cree_par    INT UNSIGNED NOT NULL,
    cree_le     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ck_indispo CHECK (fin > debut),
    CONSTRAINT fk_indispo_medecin FOREIGN KEY (medecin_id) REFERENCES medecin(id),
    CONSTRAINT fk_indispo_compte  FOREIGN KEY (cree_par) REFERENCES compte_utilisateur(id),
    INDEX idx_indispo (medecin_id, debut, fin)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- L'INSTANCE : une ligne du « carnet ». Générée depuis une plage ou ouverte exceptionnellement.
-- debut_actif = debut sauf si SUPPRIME (NULL) : un créneau supprimé ne bloque pas une régénération à la même heure.
CREATE TABLE creneau (
    id                 INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    medecin_id         INT UNSIGNED NOT NULL,
    service_id         INT UNSIGNED NOT NULL,
    plage_id           INT UNSIGNED NULL COMMENT 'NULL = créneau exceptionnel',
    indisponibilite_id INT UNSIGNED NULL COMMENT 'Bloqué par cette indisponibilité',
    debut              DATETIME NOT NULL,
    fin                DATETIME NOT NULL,
    debut_actif        DATETIME NULL,
    statut             ENUM('LIBRE','RESERVE','BLOQUE','SUPPRIME') NOT NULL DEFAULT 'LIBRE',
    motif_blocage      VARCHAR(255) NULL,
    cree_le            DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ck_creneau CHECK (fin > debut),
    CONSTRAINT ck_creneau_actif CHECK ((statut = 'SUPPRIME' AND debut_actif IS NULL) OR (statut <> 'SUPPRIME' AND debut_actif = debut)),
    CONSTRAINT uk_creneau_medecin_debut UNIQUE (medecin_id, debut_actif),
    CONSTRAINT uk_creneau_id_medecin    UNIQUE (id, medecin_id),
    CONSTRAINT fk_creneau_medecin FOREIGN KEY (medecin_id) REFERENCES medecin(id),
    CONSTRAINT fk_creneau_service FOREIGN KEY (service_id) REFERENCES service(id),
    CONSTRAINT fk_creneau_plage   FOREIGN KEY (plage_id) REFERENCES plage_disponibilite(id),
    CONSTRAINT fk_creneau_indispo FOREIGN KEY (indisponibilite_id) REFERENCES indisponibilite(id),
    INDEX idx_creneau_recherche (medecin_id, statut, debut),
    INDEX idx_creneau_periode (medecin_id, debut, fin)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- creneau_actif_id = creneau_id pour un RDV qui occupe son créneau, NULL sinon (CHECK lié au statut).
-- L'index unique sur creneau_actif_id rend la double réservation impossible (plusieurs NULL autorisés).
CREATE TABLE rendez_vous (
    id                       INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    reference                CHAR(8) NOT NULL COMMENT 'Code court à dicter : K7M2QX9A',
    dossier_id               INT UNSIGNED NOT NULL,
    medecin_id               INT UNSIGNED NOT NULL,
    creneau_id               INT UNSIGNED NOT NULL,
    creneau_actif_id         INT UNSIGNED NULL,
    debut                    DATETIME NOT NULL COMMENT 'Copie du créneau (historique)',
    fin                      DATETIME NOT NULL,
    type                     ENUM('PREMIERE_CONSULTATION','SUIVI','CONTROLE') NOT NULL DEFAULT 'PREMIERE_CONSULTATION',
    origine                  ENUM('ACCUEIL','MEDECIN') NOT NULL COMMENT 'Pris au guichet / par téléphone, ou suivi programmé par le médecin',
    statut                   ENUM('CONFIRME','ARRIVE','EN_CONSULTATION','TERMINE','ANNULE_PATIENT','ANNULE_MEDECIN','REPORTE','A_REPROGRAMMER','ABSENT') NOT NULL DEFAULT 'CONFIRME',
    motif_patient            VARCHAR(255) NULL COMMENT 'Donnée potentiellement clinique : jamais dans les emails ni côté admin',
    consultation_origine_id  INT UNSIGNED NULL COMMENT 'Pour un RDV de suivi',
    remplace_rdv_id          INT UNSIGNED NULL COMMENT 'Pour un report ou une reprogrammation',
    prioritaire_jusqua       DATETIME NULL COMMENT 'RDV à reprogrammer : priorité de choix jusqu''à cette date',
    cree_par                 INT UNSIGNED NOT NULL,
    arrive_le                DATETIME NULL,
    annule_le                DATETIME NULL,
    annule_par               INT UNSIGNED NULL,
    motif_annulation         VARCHAR(255) NULL,
    cree_le                  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    maj_le                   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_rdv_reference     UNIQUE (reference),
    CONSTRAINT uk_rdv_creneau_actif UNIQUE (creneau_actif_id),
    CONSTRAINT uk_rdv_remplace      UNIQUE (remplace_rdv_id),
    CONSTRAINT ck_rdv_actif CHECK (creneau_actif_id IS NULL OR creneau_actif_id = creneau_id),
    CONSTRAINT ck_rdv_statut_creneau CHECK (
        (statut IN ('CONFIRME','ARRIVE','EN_CONSULTATION','TERMINE','ABSENT')) = (creneau_actif_id IS NOT NULL)),
    CONSTRAINT fk_rdv_dossier  FOREIGN KEY (dossier_id) REFERENCES dossier_patient(id),
    CONSTRAINT fk_rdv_medecin  FOREIGN KEY (medecin_id) REFERENCES medecin(id),
    CONSTRAINT fk_rdv_creneau  FOREIGN KEY (creneau_id, medecin_id) REFERENCES creneau(id, medecin_id),
    CONSTRAINT fk_rdv_remplace FOREIGN KEY (remplace_rdv_id) REFERENCES rendez_vous(id),
    CONSTRAINT fk_rdv_cree_par FOREIGN KEY (cree_par) REFERENCES compte_utilisateur(id),
    CONSTRAINT fk_rdv_annule_par FOREIGN KEY (annule_par) REFERENCES compte_utilisateur(id),
    INDEX idx_rdv_medecin_debut (medecin_id, debut),
    INDEX idx_rdv_dossier_statut (dossier_id, statut, debut),
    INDEX idx_rdv_statut_debut  (statut, debut)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- Contexte « Consultation »
-- ---------------------------------------------------------------------
CREATE TABLE consultation (
    id                    INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    rendez_vous_id        INT UNSIGNED NULL,
    dossier_id            INT UNSIGNED NOT NULL,
    medecin_id            INT UNSIGNED NOT NULL,
    debut                 DATETIME NOT NULL,
    fin                   DATETIME NULL,
    -- Notes cliniques (médecins autorisés uniquement)
    motif                 VARCHAR(255) NOT NULL,
    observations          TEXT NULL,
    diagnostic            TEXT NULL,
    traitement            TEXT NULL,
    conclusion            TEXT NULL,
    -- « Pour le patient » : conseils remis au patient en fin de consultation
    recommandations       TEXT NULL,
    suivi_necessaire      BOOLEAN NOT NULL DEFAULT FALSE,
    statut                ENUM('EN_COURS','CLOTUREE') NOT NULL DEFAULT 'EN_COURS',
    cloturee_le           DATETIME NULL,
    brouillon_maj_le      DATETIME NULL COMMENT 'Dernier enregistrement automatique',
    cree_le               DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_consult_rdv UNIQUE (rendez_vous_id),
    CONSTRAINT ck_consult_cloture CHECK ((statut = 'CLOTUREE') = (cloturee_le IS NOT NULL)),
    CONSTRAINT fk_consult_rdv     FOREIGN KEY (rendez_vous_id) REFERENCES rendez_vous(id),
    CONSTRAINT fk_consult_dossier FOREIGN KEY (dossier_id) REFERENCES dossier_patient(id),
    CONSTRAINT fk_consult_medecin FOREIGN KEY (medecin_id) REFERENCES medecin(id),
    INDEX idx_consult_dossier (dossier_id, debut),
    INDEX idx_consult_medecin (medecin_id, debut)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

ALTER TABLE rendez_vous
    ADD CONSTRAINT fk_rdv_consult_origine FOREIGN KEY (consultation_origine_id) REFERENCES consultation(id);

CREATE TABLE prescription (
    id               INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    consultation_id  INT UNSIGNED NOT NULL,
    medicament       VARCHAR(150) NOT NULL,
    posologie        VARCHAR(255) NOT NULL,
    duree            VARCHAR(60)  NULL,
    remarques        VARCHAR(255) NULL,
    CONSTRAINT fk_presc_consult FOREIGN KEY (consultation_id) REFERENCES consultation(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Correction d'une consultation clôturée : on n'écrase jamais, on ajoute.
CREATE TABLE consultation_addendum (
    id               INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    consultation_id  INT UNSIGNED NOT NULL,
    medecin_id       INT UNSIGNED NOT NULL,
    texte            TEXT NOT NULL,
    cree_le          DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_add_consult FOREIGN KEY (consultation_id) REFERENCES consultation(id),
    CONSTRAINT fk_add_medecin FOREIGN KEY (medecin_id) REFERENCES medecin(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- Contexte « Notification » (outbox)
-- ---------------------------------------------------------------------
-- Suivi demandé par le médecin trop loin pour l'agenda déjà ouvert (ex. « contrôle dans 3 mois ») :
-- l'accueil le programme dès que possible ; le rendez-vous créé est alors rattaché à la consultation.
CREATE TABLE suivi_a_programmer (
    id                INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    consultation_id   INT UNSIGNED NOT NULL,
    dossier_id        INT UNSIGNED NOT NULL,
    medecin_id        INT UNSIGNED NOT NULL,
    a_partir_du       DATE NOT NULL COMMENT 'Date souhaitée par le médecin',
    rendez_vous_id    INT UNSIGNED NULL COMMENT 'Rendez-vous pris par l''accueil',
    programme_le      DATETIME NULL,
    cree_le           DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_suivi_consultation UNIQUE (consultation_id),
    CONSTRAINT fk_suivi_consultation FOREIGN KEY (consultation_id) REFERENCES consultation(id),
    CONSTRAINT fk_suivi_dossier      FOREIGN KEY (dossier_id) REFERENCES dossier_patient(id),
    CONSTRAINT fk_suivi_medecin      FOREIGN KEY (medecin_id) REFERENCES medecin(id),
    CONSTRAINT fk_suivi_rdv          FOREIGN KEY (rendez_vous_id) REFERENCES rendez_vous(id),
    INDEX idx_suivi_en_attente (rendez_vous_id, a_partir_du)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE notification (
    id                     BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    compte_id              INT UNSIGNED NULL COMMENT 'Compte du personnel destinataire (ex. création de compte) ; NULL pour un patient',
    rendez_vous_id         INT UNSIGNED NULL,
    canal                  ENUM('EMAIL','SMS','APPEL') NOT NULL COMMENT 'APPEL : à faire par téléphone par l''accueil (liste d''appels)',
    type                   VARCHAR(40)  NOT NULL COMMENT 'BIENVENUE, CODE_ACTIVATION, CONFIRMATION_RDV, RAPPEL_24H…',
    destinataire           VARCHAR(190) NULL COMMENT 'Adresse email / numéro au moment de l''envoi',
    sujet                  VARCHAR(200) NOT NULL,
    corps                  TEXT NOT NULL COMMENT 'Aucun contenu clinique ; codes effacés après envoi',
    cle_dedoublonnage      VARCHAR(100) NULL COMMENT 'Ex. RAPPEL_24H:42:EMAIL',
    statut                 ENUM('EN_ATTENTE','EN_COURS','ENVOYEE','ECHEC','ANNULEE') NOT NULL DEFAULT 'EN_ATTENTE',
    tentatives             TINYINT UNSIGNED NOT NULL DEFAULT 0,
    prochaine_tentative_le DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    verrou                 CHAR(36) NULL COMMENT 'Jeton du worker qui traite la ligne',
    verrouille_le          DATETIME NULL,
    envoyee_le             DATETIME NULL,
    derniere_erreur        VARCHAR(500) NULL,
    traite_par             INT UNSIGNED NULL COMMENT 'Agent qui a passé l''appel',
    cree_le                DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_notif_dedup UNIQUE (cle_dedoublonnage),
    CONSTRAINT fk_notif_compte FOREIGN KEY (compte_id) REFERENCES compte_utilisateur(id),
    CONSTRAINT fk_notif_rdv    FOREIGN KEY (rendez_vous_id) REFERENCES rendez_vous(id),
    CONSTRAINT fk_notif_traite FOREIGN KEY (traite_par) REFERENCES compte_utilisateur(id),
    INDEX idx_notif_file   (statut, canal, prochaine_tentative_le),
    INDEX idx_notif_rdv    (rendez_vous_id, statut)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- Transverse : paramètres et audit
-- ---------------------------------------------------------------------
CREATE TABLE parametre (
    cle          VARCHAR(60)  PRIMARY KEY,
    valeur       VARCHAR(255) NOT NULL,
    description  VARCHAR(255) NOT NULL,
    modifie_le   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    modifie_par  INT UNSIGNED NULL,
    CONSTRAINT fk_param_compte FOREIGN KEY (modifie_par) REFERENCES compte_utilisateur(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Journal append-only : l'utilisateur applicatif n'a ni UPDATE ni DELETE dessus (voir installer-base.ps1).
CREATE TABLE journal_audit (
    id           BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    horodatage   DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    compte_id    INT UNSIGNED NULL,
    role_code    VARCHAR(20)  NULL,
    action       VARCHAR(60)  NOT NULL COMMENT 'CONNEXION, LECTURE_DOSSIER_MEDICAL, RESERVATION…',
    entite       VARCHAR(40)  NULL,
    entite_id    VARCHAR(40)  NULL,
    resultat     ENUM('SUCCES','REFUS','ECHEC') NOT NULL,
    details      VARCHAR(500) NULL COMMENT 'Jamais de donnée médicale ni de secret',
    poste        VARCHAR(100) NULL,
    INDEX idx_audit_date   (horodatage),
    INDEX idx_audit_compte (compte_id, horodatage),
    INDEX idx_audit_entite (entite, entite_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- Triggers : invariants qui doivent tenir même en dehors de l'application
-- ---------------------------------------------------------------------
DELIMITER $$

-- R-DOS-2 : le numéro de dossier, une fois attribué, ne change plus
CREATE TRIGGER trg_dossier_numero_immuable BEFORE UPDATE ON dossier_patient
FOR EACH ROW
BEGIN
    IF OLD.numero_dossier IS NOT NULL AND NOT (NEW.numero_dossier <=> OLD.numero_dossier) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Le numero de dossier est immuable';
    END IF;
END$$

-- R-CON-2 : une consultation clôturée ne se modifie plus (addendum uniquement)
CREATE TRIGGER trg_consultation_cloturee BEFORE UPDATE ON consultation
FOR EACH ROW
BEGIN
    IF OLD.statut = 'CLOTUREE' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Consultation cloturee : utiliser un addendum';
    END IF;
END$$

CREATE TRIGGER trg_prescription_ins BEFORE INSERT ON prescription
FOR EACH ROW
BEGIN
    IF (SELECT statut FROM consultation WHERE id = NEW.consultation_id) = 'CLOTUREE' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Consultation cloturee : prescription non modifiable';
    END IF;
END$$

CREATE TRIGGER trg_prescription_upd BEFORE UPDATE ON prescription
FOR EACH ROW
BEGIN
    IF (SELECT statut FROM consultation WHERE id = OLD.consultation_id) = 'CLOTUREE' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Consultation cloturee : prescription non modifiable';
    END IF;
END$$

CREATE TRIGGER trg_prescription_del BEFORE DELETE ON prescription
FOR EACH ROW
BEGIN
    IF (SELECT statut FROM consultation WHERE id = OLD.consultation_id) = 'CLOTUREE' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Consultation cloturee : prescription non modifiable';
    END IF;
END$$

-- Moindre privilège : aucune permission médicale pour le rôle ADMIN, même par erreur de paramétrage
CREATE TRIGGER trg_role_permission_admin BEFORE INSERT ON role_permission
FOR EACH ROW
BEGIN
    IF (SELECT code FROM role WHERE id = NEW.role_id) = 'ADMIN'
       AND (SELECT donnee_medicale FROM permission WHERE code = NEW.permission_code) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Permission medicale interdite au role ADMIN';
    END IF;
END$$

CREATE TRIGGER trg_role_permission_admin_upd BEFORE UPDATE ON role_permission
FOR EACH ROW
BEGIN
    IF (SELECT code FROM role WHERE id = NEW.role_id) = 'ADMIN'
       AND (SELECT donnee_medicale FROM permission WHERE code = NEW.permission_code) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Permission medicale interdite au role ADMIN';
    END IF;
END$$

DELIMITER ;
