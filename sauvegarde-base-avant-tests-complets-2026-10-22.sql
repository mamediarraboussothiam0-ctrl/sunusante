-- MariaDB dump 10.19  Distrib 10.4.32-MariaDB, for Win64 (AMD64)
--
-- Host: localhost    Database: sunusante
-- ------------------------------------------------------
-- Server version	10.4.32-MariaDB

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `administrateur`
--

DROP TABLE IF EXISTS `administrateur`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `administrateur` (
  `id` int(10) unsigned NOT NULL AUTO_INCREMENT,
  `compte_id` int(10) unsigned NOT NULL,
  `nom` varchar(80) NOT NULL,
  `prenom` varchar(80) NOT NULL,
  `fonction` varchar(100) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_admin_compte` (`compte_id`),
  CONSTRAINT `fk_admin_compte` FOREIGN KEY (`compte_id`) REFERENCES `compte_utilisateur` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `administrateur`
--

LOCK TABLES `administrateur` WRITE;
/*!40000 ALTER TABLE `administrateur` DISABLE KEYS */;
INSERT INTO `administrateur` VALUES (1,1,'Diop','Abdou','Responsable informatique'),(2,8,'Sow','Khady','Agent d\'accueil'),(3,9,'Thiam','Mame Diarra Bousso','Agent d\'accueil');
/*!40000 ALTER TABLE `administrateur` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `allergie`
--

DROP TABLE IF EXISTS `allergie`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `allergie` (
  `id` int(10) unsigned NOT NULL AUTO_INCREMENT,
  `dossier_id` int(10) unsigned NOT NULL,
  `substance` varchar(150) NOT NULL,
  `reaction` varchar(255) DEFAULT NULL,
  `severite` enum('LEGERE','MODEREE','SEVERE') NOT NULL DEFAULT 'MODEREE',
  `medecin_id` int(10) unsigned NOT NULL,
  `cree_le` datetime NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_allergie` (`dossier_id`,`substance`),
  KEY `fk_all_medecin` (`medecin_id`),
  CONSTRAINT `fk_all_dossier` FOREIGN KEY (`dossier_id`) REFERENCES `dossier_patient` (`id`),
  CONSTRAINT `fk_all_medecin` FOREIGN KEY (`medecin_id`) REFERENCES `medecin` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `allergie`
--

LOCK TABLES `allergie` WRITE;
/*!40000 ALTER TABLE `allergie` DISABLE KEYS */;
/*!40000 ALTER TABLE `allergie` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `antecedent`
--

DROP TABLE IF EXISTS `antecedent`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `antecedent` (
  `id` int(10) unsigned NOT NULL AUTO_INCREMENT,
  `dossier_id` int(10) unsigned NOT NULL,
  `type` enum('MEDICAL','CHIRURGICAL','FAMILIAL','GYNECO_OBSTETRICAL','MODE_DE_VIE') NOT NULL,
  `libelle` varchar(200) NOT NULL,
  `details` text DEFAULT NULL,
  `annee` smallint(5) unsigned DEFAULT NULL,
  `medecin_id` int(10) unsigned NOT NULL,
  `cree_le` datetime NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  KEY `fk_ant_medecin` (`medecin_id`),
  KEY `idx_ant_dossier` (`dossier_id`),
  CONSTRAINT `fk_ant_dossier` FOREIGN KEY (`dossier_id`) REFERENCES `dossier_patient` (`id`),
  CONSTRAINT `fk_ant_medecin` FOREIGN KEY (`medecin_id`) REFERENCES `medecin` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `antecedent`
--

LOCK TABLES `antecedent` WRITE;
/*!40000 ALTER TABLE `antecedent` DISABLE KEYS */;
/*!40000 ALTER TABLE `antecedent` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `code_verification`
--

DROP TABLE IF EXISTS `code_verification`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `code_verification` (
  `id` int(10) unsigned NOT NULL AUTO_INCREMENT,
  `compte_id` int(10) unsigned NOT NULL,
  `canal` enum('EMAIL') NOT NULL,
  `objet` enum('REINITIALISATION_MDP') NOT NULL COMMENT 'Choix du mot de passe (compte créé par l''admin, oubli)',
  `code_hmac` char(64) NOT NULL,
  `expire_le` datetime NOT NULL,
  `tentatives` tinyint(3) unsigned NOT NULL DEFAULT 0,
  `utilise_le` datetime DEFAULT NULL,
  `invalide_le` datetime DEFAULT NULL COMMENT 'Remplacé par un code plus récent',
  `cree_le` datetime NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  KEY `idx_code_compte` (`compte_id`,`objet`,`cree_le`),
  CONSTRAINT `fk_code_compte` FOREIGN KEY (`compte_id`) REFERENCES `compte_utilisateur` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `code_verification`
--

LOCK TABLES `code_verification` WRITE;
/*!40000 ALTER TABLE `code_verification` DISABLE KEYS */;
INSERT INTO `code_verification` VALUES (1,9,'EMAIL','REINITIALISATION_MDP','91acf44c4c5824958793a0daadf7d845f45325cac8ba7ba77fd9ea432c1171bb','2026-10-18 11:00:36',1,'2026-10-18 10:50:40',NULL,'2026-10-18 10:45:36'),(2,9,'EMAIL','REINITIALISATION_MDP','2cd8ca4e80462536905b655e7d9fe39573f53def21681299136d71dec82b4f83','2026-10-18 11:34:01',0,NULL,'2026-10-18 11:34:09','2026-10-18 11:19:01'),(3,9,'EMAIL','REINITIALISATION_MDP','1b1f6a6205c0cdfdc9e68630af16976f02a1e6bfe0f5a16b4d47145fbf9a4dcf','2026-10-18 11:49:09',2,'2026-10-18 11:36:19',NULL,'2026-10-18 11:34:09'),(4,10,'EMAIL','REINITIALISATION_MDP','51cd47ab6d3c767831f0afa43d9dcf89b2d9f532b310fee5d4c3174e04b262ac','2026-10-22 09:01:07',0,NULL,NULL,'2026-10-22 08:46:07');
/*!40000 ALTER TABLE `code_verification` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `compte_utilisateur`
--

DROP TABLE IF EXISTS `compte_utilisateur`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `compte_utilisateur` (
  `id` int(10) unsigned NOT NULL AUTO_INCREMENT,
  `email` varchar(190) NOT NULL COMMENT 'Stocké en minuscules ; canal de vérification en V1',
  `telephone` varchar(16) DEFAULT NULL COMMENT 'Format normalisé +221XXXXXXXXX',
  `mot_de_passe_hash` varchar(100) DEFAULT NULL COMMENT 'bcrypt ; NULL tant qu''un compte créé par l''admin n''est pas activé',
  `role_id` tinyint(3) unsigned NOT NULL,
  `statut` enum('EN_ATTENTE_VERIFICATION','ACTIF','SUSPENDU','DESACTIVE') NOT NULL DEFAULT 'EN_ATTENTE_VERIFICATION',
  `email_verifie_le` datetime DEFAULT NULL,
  `telephone_verifie_le` datetime DEFAULT NULL,
  `tentatives_echouees` tinyint(3) unsigned NOT NULL DEFAULT 0,
  `verrouille_jusqua` datetime DEFAULT NULL,
  `dernier_login_le` datetime DEFAULT NULL,
  `cree_le` datetime NOT NULL DEFAULT current_timestamp(),
  `maj_le` datetime NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_compte_email` (`email`),
  KEY `fk_compte_role` (`role_id`),
  KEY `idx_compte_tel` (`telephone`),
  CONSTRAINT `fk_compte_role` FOREIGN KEY (`role_id`) REFERENCES `role` (`id`),
  CONSTRAINT `ck_compte_actif` CHECK (`statut` <> 'ACTIF' or `mot_de_passe_hash` is not null)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `compte_utilisateur`
--

LOCK TABLES `compte_utilisateur` WRITE;
/*!40000 ALTER TABLE `compte_utilisateur` DISABLE KEYS */;
INSERT INTO `compte_utilisateur` VALUES (1,'admin@sunusante.test',NULL,'$2a$12$pYwMgcPoVlN9FLDOop0kLueW52Q7Pp/TSAeozDhdz2Gwhp4J3NDL.',3,'ACTIF','2026-10-15 13:06:13',NULL,0,NULL,'2026-10-20 19:59:49','2026-10-15 13:06:13','2026-10-20 19:59:50'),(2,'c.diallo@sunusante.test','+221770000101','$2a$12$pYwMgcPoVlN9FLDOop0kLueW52Q7Pp/TSAeozDhdz2Gwhp4J3NDL.',2,'ACTIF','2026-10-15 13:06:13',NULL,0,NULL,'2026-10-21 22:06:12','2026-10-15 13:06:13','2026-10-21 22:06:13'),(3,'a.sy@sunusante.test','+221770000102','$2a$12$pYwMgcPoVlN9FLDOop0kLueW52Q7Pp/TSAeozDhdz2Gwhp4J3NDL.',2,'ACTIF','2026-10-15 13:06:13',NULL,0,NULL,'2026-10-20 20:27:43','2026-10-15 13:06:13','2026-10-20 20:27:44'),(4,'m.ba@sunusante.test','+221770000103','$2a$12$pYwMgcPoVlN9FLDOop0kLueW52Q7Pp/TSAeozDhdz2Gwhp4J3NDL.',2,'ACTIF','2026-10-15 13:06:13',NULL,0,NULL,NULL,'2026-10-15 13:06:13','2026-10-15 13:06:13'),(5,'f.ndiaye@sunusante.test','+221770000104','$2a$12$pYwMgcPoVlN9FLDOop0kLueW52Q7Pp/TSAeozDhdz2Gwhp4J3NDL.',2,'ACTIF','2026-10-15 13:06:13',NULL,0,NULL,NULL,'2026-10-15 13:06:13','2026-10-15 13:06:13'),(6,'o.sarr@sunusante.test','+221770000105','$2a$12$pYwMgcPoVlN9FLDOop0kLueW52Q7Pp/TSAeozDhdz2Gwhp4J3NDL.',2,'ACTIF','2026-10-15 13:06:13',NULL,0,NULL,NULL,'2026-10-15 13:06:13','2026-10-15 13:06:13'),(7,'n.faye@sunusante.test','+221770000106','$2a$12$pYwMgcPoVlN9FLDOop0kLueW52Q7Pp/TSAeozDhdz2Gwhp4J3NDL.',2,'ACTIF','2026-10-15 13:06:13',NULL,0,NULL,NULL,'2026-10-15 13:06:13','2026-10-15 13:06:13'),(8,'accueil@sunusante.test','+221770000301','$2a$12$pYwMgcPoVlN9FLDOop0kLueW52Q7Pp/TSAeozDhdz2Gwhp4J3NDL.',4,'ACTIF','2026-10-15 13:06:13',NULL,0,NULL,'2026-10-21 13:47:30','2026-10-15 13:06:13','2026-10-21 13:47:32'),(9,'mamediarraboussothiam0@gmail.com','+221778896079','$2a$12$TQLUKmbPKmFZiTY4RWLb7e3ANGwsZt/VyOXZTq8CFlQHVgACwtTJK',4,'ACTIF','2026-10-18 10:50:40',NULL,0,NULL,'2026-10-18 11:36:44','2026-10-18 10:43:26','2026-10-18 11:36:44'),(10,'a.diagne@sunusante.test','+221770000107','$2a$12$pYwMgcPoVlN9FLDOop0kLueW52Q7Pp/TSAeozDhdz2Gwhp4J3NDL.',2,'ACTIF','2026-10-22 08:46:25',NULL,0,NULL,NULL,'2026-10-22 08:45:41','2026-10-22 08:46:25');
/*!40000 ALTER TABLE `compte_utilisateur` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `consultation`
--

DROP TABLE IF EXISTS `consultation`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `consultation` (
  `id` int(10) unsigned NOT NULL AUTO_INCREMENT,
  `rendez_vous_id` int(10) unsigned DEFAULT NULL,
  `dossier_id` int(10) unsigned NOT NULL,
  `medecin_id` int(10) unsigned NOT NULL,
  `debut` datetime NOT NULL,
  `fin` datetime DEFAULT NULL,
  `motif` varchar(255) NOT NULL,
  `observations` text DEFAULT NULL,
  `diagnostic` text DEFAULT NULL,
  `traitement` text DEFAULT NULL,
  `conclusion` text DEFAULT NULL,
  `recommandations` text DEFAULT NULL,
  `suivi_necessaire` tinyint(1) NOT NULL DEFAULT 0,
  `statut` enum('EN_COURS','CLOTUREE') NOT NULL DEFAULT 'EN_COURS',
  `cloturee_le` datetime DEFAULT NULL,
  `brouillon_maj_le` datetime DEFAULT NULL COMMENT 'Dernier enregistrement automatique',
  `cree_le` datetime NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_consult_rdv` (`rendez_vous_id`),
  KEY `idx_consult_dossier` (`dossier_id`,`debut`),
  KEY `idx_consult_medecin` (`medecin_id`,`debut`),
  CONSTRAINT `fk_consult_dossier` FOREIGN KEY (`dossier_id`) REFERENCES `dossier_patient` (`id`),
  CONSTRAINT `fk_consult_medecin` FOREIGN KEY (`medecin_id`) REFERENCES `medecin` (`id`),
  CONSTRAINT `fk_consult_rdv` FOREIGN KEY (`rendez_vous_id`) REFERENCES `rendez_vous` (`id`),
  CONSTRAINT `ck_consult_cloture` CHECK (`statut` = 'CLOTUREE' = (`cloturee_le` is not null))
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `consultation`
--

LOCK TABLES `consultation` WRITE;
/*!40000 ALTER TABLE `consultation` DISABLE KEYS */;
INSERT INTO `consultation` VALUES (1,2,5,2,'2026-10-20 08:46:48','2026-10-20 18:12:57','Fièvre et fatigue depuis 5 jours','TA 12/8, poids 68 kg, T° 38,5 °C. Gorge rouge, pas de difficulté à respirer.','Angine bactérienne probable','Antibiotique 7 jours, paracétamol si fièvre. NFS à faire.','Angine traitée, contrôle à prévoir.','Buvez beaucoup d\'eau, reposez-vous. Prenez l\'antibiotique jusqu\'au bout.',1,'CLOTUREE','2026-10-20 18:12:57','2026-10-20 18:12:57','2026-10-20 08:46:48'),(2,3,6,2,'2026-10-20 18:12:57','2026-10-20 18:12:57','Contrôle de la tension artérielle','TA 15/9 au repos, poids 82 kg.','Hypertension artérielle mal équilibrée','Augmentation du traitement, bilan sanguin.','Revoir dans un mois avec le bilan.','Mangez moins salé, marchez 30 minutes par jour.',1,'CLOTUREE','2026-10-20 18:12:57','2026-10-20 18:12:57','2026-10-20 18:12:57'),(3,4,7,2,'2026-10-20 18:12:57','2026-10-20 18:12:57','Toux sèche','Auscultation normale.','Toux irritative','Sirop antitussif.','Pas de signe de gravité.','Revenez si la toux dure plus de 2 semaines.',0,'CLOTUREE','2026-10-20 18:12:57','2026-10-20 18:12:57','2026-10-20 18:12:57'),(4,6,9,3,'2026-10-20 18:12:57','2026-10-20 18:12:57','Suivi du diabète','Glycémie à jeun 1,45 g/L, poids 75 kg.','Diabète de type 2 déséquilibré','Ajustement du traitement.','Bilan dans 3 mois.','Réduisez le sucre et le riz blanc, marchez chaque jour.',0,'CLOTUREE','2026-10-20 18:12:57','2026-10-20 18:12:57','2026-10-20 18:12:57'),(5,7,10,3,'2026-10-20 18:12:57','2026-10-20 18:12:57','Bilan annuel','Examen normal.','Bonne santé',NULL,'RAS.',NULL,0,'CLOTUREE','2026-10-20 18:12:57','2026-10-20 18:12:57','2026-10-20 18:12:57'),(6,1,4,1,'2026-10-21 22:06:16',NULL,'Douleurs thoraciques depuis 2 semaines',NULL,NULL,NULL,NULL,NULL,0,'EN_COURS',NULL,'2026-10-21 22:06:47','2026-10-21 22:06:16'),(7,22,20,7,'2026-10-22 08:46:39','2026-10-22 08:46:40','Eczéma des mains','Plaques rouges et sèches sur le dos des mains, fissures.','Eczéma de contact (produits ménagers)','Dermocorticoïde, crème hydratante, port de gants.','Contrôle dans 15 jours.','Portez des gants pour la vaisselle et le ménage. Hydratez vos mains matin et soir.',1,'CLOTUREE','2026-10-22 08:46:40','2026-10-22 08:46:40','2026-10-22 08:46:39'),(8,23,21,7,'2026-10-22 08:46:40','2026-10-22 08:46:40','Acné sévère','Nombreux boutons inflammatoires sur le visage et le dos.','Acné inflammatoire modérée à sévère','Traitement local et antibiotique par voie orale.','Réévaluation dans 3 mois.','Lavez le visage avec un savon doux, ne percez pas les boutons, évitez le soleil.',1,'CLOTUREE','2026-10-22 08:46:40','2026-10-22 08:46:40','2026-10-22 08:46:40'),(9,24,22,7,'2026-10-22 08:46:40','2026-10-22 08:46:40','Plaques de psoriasis','Plaques épaisses et squameuses aux coudes et aux genoux.','Psoriasis en plaques','Traitement local, bilan sanguin.','Revoir dans 15 jours avec le bilan.','Hydratez la peau chaque jour, évitez de gratter. Le psoriasis n\'est pas contagieux.',1,'CLOTUREE','2026-10-22 08:46:40','2026-10-22 08:46:40','2026-10-22 08:46:40'),(10,25,23,7,'2026-10-22 08:46:40','2026-10-22 08:46:40','Mycose du pied','Desquamation entre les orteils, odeur.','Intertrigo mycosique (pied d\'athlète)','Antifongique local.','Contrôle dans 6 mois si récidive.','Séchez bien entre les orteils, changez de chaussettes chaque jour.',1,'CLOTUREE','2026-10-22 08:46:40','2026-10-22 08:46:40','2026-10-22 08:46:40'),(11,26,24,7,'2026-10-22 08:46:40','2026-10-22 08:46:40','Grain de beauté qui change','Naevus de 4 mm, bords réguliers, couleur homogène.','Grain de beauté bénin','Aucun traitement.','Rassurer le patient.','Surveillez vos grains de beauté une fois par mois et protégez-vous du soleil.',0,'CLOTUREE','2026-10-22 08:46:40','2026-10-22 08:46:40','2026-10-22 08:46:40');
/*!40000 ALTER TABLE `consultation` ENABLE KEYS */;
UNLOCK TABLES;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_general_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'NO_ZERO_IN_DATE,NO_ZERO_DATE,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
/*!50003 CREATE*/ /*!50017 DEFINER=`root`@`localhost`*/ /*!50003 TRIGGER trg_consultation_cloturee BEFORE UPDATE ON consultation
FOR EACH ROW
BEGIN
    IF OLD.statut = 'CLOTUREE' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Consultation cloturee : utiliser un addendum';
    END IF;
END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;

--
-- Table structure for table `consultation_addendum`
--

DROP TABLE IF EXISTS `consultation_addendum`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `consultation_addendum` (
  `id` int(10) unsigned NOT NULL AUTO_INCREMENT,
  `consultation_id` int(10) unsigned NOT NULL,
  `medecin_id` int(10) unsigned NOT NULL,
  `texte` text NOT NULL,
  `cree_le` datetime NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  KEY `fk_add_consult` (`consultation_id`),
  KEY `fk_add_medecin` (`medecin_id`),
  CONSTRAINT `fk_add_consult` FOREIGN KEY (`consultation_id`) REFERENCES `consultation` (`id`),
  CONSTRAINT `fk_add_medecin` FOREIGN KEY (`medecin_id`) REFERENCES `medecin` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `consultation_addendum`
--

LOCK TABLES `consultation_addendum` WRITE;
/*!40000 ALTER TABLE `consultation_addendum` DISABLE KEYS */;
INSERT INTO `consultation_addendum` VALUES (1,1,2,'Résultat NFS reçu : normal.','2026-10-20 18:12:57');
/*!40000 ALTER TABLE `consultation_addendum` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `creneau`
--

DROP TABLE IF EXISTS `creneau`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `creneau` (
  `id` int(10) unsigned NOT NULL AUTO_INCREMENT,
  `medecin_id` int(10) unsigned NOT NULL,
  `service_id` int(10) unsigned NOT NULL,
  `plage_id` int(10) unsigned DEFAULT NULL COMMENT 'NULL = créneau exceptionnel',
  `indisponibilite_id` int(10) unsigned DEFAULT NULL COMMENT 'Bloqué par cette indisponibilité',
  `debut` datetime NOT NULL,
  `fin` datetime NOT NULL,
  `debut_actif` datetime DEFAULT NULL,
  `statut` enum('LIBRE','RESERVE','BLOQUE','SUPPRIME') NOT NULL DEFAULT 'LIBRE',
  `motif_blocage` varchar(255) DEFAULT NULL,
  `cree_le` datetime NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_creneau_id_medecin` (`id`,`medecin_id`),
  UNIQUE KEY `uk_creneau_medecin_debut` (`medecin_id`,`debut_actif`),
  KEY `fk_creneau_service` (`service_id`),
  KEY `fk_creneau_plage` (`plage_id`),
  KEY `fk_creneau_indispo` (`indisponibilite_id`),
  KEY `idx_creneau_recherche` (`medecin_id`,`statut`,`debut`),
  KEY `idx_creneau_periode` (`medecin_id`,`debut`,`fin`),
  CONSTRAINT `fk_creneau_indispo` FOREIGN KEY (`indisponibilite_id`) REFERENCES `indisponibilite` (`id`),
  CONSTRAINT `fk_creneau_medecin` FOREIGN KEY (`medecin_id`) REFERENCES `medecin` (`id`),
  CONSTRAINT `fk_creneau_plage` FOREIGN KEY (`plage_id`) REFERENCES `plage_disponibilite` (`id`),
  CONSTRAINT `fk_creneau_service` FOREIGN KEY (`service_id`) REFERENCES `service` (`id`),
  CONSTRAINT `ck_creneau` CHECK (`fin` > `debut`),
  CONSTRAINT `ck_creneau_actif` CHECK (`statut` = 'SUPPRIME' and `debut_actif` is null or `statut` <> 'SUPPRIME' and `debut_actif` = `debut`)
) ENGINE=InnoDB AUTO_INCREMENT=913 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `creneau`
--

LOCK TABLES `creneau` WRITE;
/*!40000 ALTER TABLE `creneau` DISABLE KEYS */;
INSERT INTO `creneau` VALUES (1,1,1,1,NULL,'2026-10-19 08:00:00','2026-10-19 08:30:00','2026-10-19 08:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(2,1,1,1,NULL,'2026-10-19 08:30:00','2026-10-19 09:00:00','2026-10-19 08:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(3,1,1,1,NULL,'2026-10-19 09:00:00','2026-10-19 09:30:00','2026-10-19 09:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(4,1,1,1,NULL,'2026-10-19 09:30:00','2026-10-19 10:00:00','2026-10-19 09:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(5,1,1,1,NULL,'2026-10-19 10:00:00','2026-10-19 10:30:00','2026-10-19 10:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(6,1,1,1,NULL,'2026-10-19 10:30:00','2026-10-19 11:00:00','2026-10-19 10:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(7,1,1,1,NULL,'2026-10-19 11:00:00','2026-10-19 11:30:00','2026-10-19 11:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(8,1,1,1,NULL,'2026-10-19 11:30:00','2026-10-19 12:00:00','2026-10-19 11:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(9,1,1,2,NULL,'2026-10-21 08:00:00','2026-10-21 08:30:00','2026-10-21 08:00:00','RESERVE',NULL,'2026-10-15 15:05:14'),(10,1,1,2,NULL,'2026-10-21 08:30:00','2026-10-21 09:00:00','2026-10-21 08:30:00','RESERVE',NULL,'2026-10-15 15:05:14'),(11,1,1,2,NULL,'2026-10-21 09:00:00','2026-10-21 09:30:00','2026-10-21 09:00:00','RESERVE',NULL,'2026-10-15 15:05:14'),(12,1,1,2,NULL,'2026-10-21 09:30:00','2026-10-21 10:00:00','2026-10-21 09:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(13,1,1,2,NULL,'2026-10-21 10:00:00','2026-10-21 10:30:00','2026-10-21 10:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(14,1,1,2,NULL,'2026-10-21 10:30:00','2026-10-21 11:00:00','2026-10-21 10:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(15,1,1,2,NULL,'2026-10-21 11:00:00','2026-10-21 11:30:00','2026-10-21 11:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(16,1,1,2,NULL,'2026-10-21 11:30:00','2026-10-21 12:00:00','2026-10-21 11:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(17,1,1,1,NULL,'2026-10-26 08:00:00','2026-10-26 08:30:00','2026-10-26 08:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(18,1,1,1,NULL,'2026-10-26 08:30:00','2026-10-26 09:00:00','2026-10-26 08:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(19,1,1,1,NULL,'2026-10-26 09:00:00','2026-10-26 09:30:00','2026-10-26 09:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(20,1,1,1,NULL,'2026-10-26 09:30:00','2026-10-26 10:00:00','2026-10-26 09:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(21,1,1,1,NULL,'2026-10-26 10:00:00','2026-10-26 10:30:00','2026-10-26 10:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(22,1,1,1,NULL,'2026-10-26 10:30:00','2026-10-26 11:00:00','2026-10-26 10:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(23,1,1,1,NULL,'2026-10-26 11:00:00','2026-10-26 11:30:00','2026-10-26 11:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(24,1,1,1,NULL,'2026-10-26 11:30:00','2026-10-26 12:00:00','2026-10-26 11:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(25,1,1,2,NULL,'2026-10-28 08:00:00','2026-10-28 08:30:00','2026-10-28 08:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(26,1,1,2,NULL,'2026-10-28 08:30:00','2026-10-28 09:00:00','2026-10-28 08:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(27,1,1,2,NULL,'2026-10-28 09:00:00','2026-10-28 09:30:00','2026-10-28 09:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(28,1,1,2,NULL,'2026-10-28 09:30:00','2026-10-28 10:00:00','2026-10-28 09:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(29,1,1,2,NULL,'2026-10-28 10:00:00','2026-10-28 10:30:00','2026-10-28 10:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(30,1,1,2,NULL,'2026-10-28 10:30:00','2026-10-28 11:00:00','2026-10-28 10:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(31,1,1,2,NULL,'2026-10-28 11:00:00','2026-10-28 11:30:00','2026-10-28 11:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(32,1,1,2,NULL,'2026-10-28 11:30:00','2026-10-28 12:00:00','2026-10-28 11:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(33,1,1,1,NULL,'2026-11-02 08:00:00','2026-11-02 08:30:00','2026-11-02 08:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(34,1,1,1,NULL,'2026-11-02 08:30:00','2026-11-02 09:00:00','2026-11-02 08:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(35,1,1,1,NULL,'2026-11-02 09:00:00','2026-11-02 09:30:00','2026-11-02 09:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(36,1,1,1,NULL,'2026-11-02 09:30:00','2026-11-02 10:00:00','2026-11-02 09:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(37,1,1,1,NULL,'2026-11-02 10:00:00','2026-11-02 10:30:00','2026-11-02 10:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(38,1,1,1,NULL,'2026-11-02 10:30:00','2026-11-02 11:00:00','2026-11-02 10:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(39,1,1,1,NULL,'2026-11-02 11:00:00','2026-11-02 11:30:00','2026-11-02 11:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(40,1,1,1,NULL,'2026-11-02 11:30:00','2026-11-02 12:00:00','2026-11-02 11:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(41,1,1,2,NULL,'2026-11-04 08:00:00','2026-11-04 08:30:00','2026-11-04 08:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(42,1,1,2,NULL,'2026-11-04 08:30:00','2026-11-04 09:00:00','2026-11-04 08:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(43,1,1,2,NULL,'2026-11-04 09:00:00','2026-11-04 09:30:00','2026-11-04 09:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(44,1,1,2,NULL,'2026-11-04 09:30:00','2026-11-04 10:00:00','2026-11-04 09:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(45,1,1,2,NULL,'2026-11-04 10:00:00','2026-11-04 10:30:00','2026-11-04 10:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(46,1,1,2,NULL,'2026-11-04 10:30:00','2026-11-04 11:00:00','2026-11-04 10:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(47,1,1,2,NULL,'2026-11-04 11:00:00','2026-11-04 11:30:00','2026-11-04 11:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(48,1,1,2,NULL,'2026-11-04 11:30:00','2026-11-04 12:00:00','2026-11-04 11:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(49,1,1,1,NULL,'2026-11-09 08:00:00','2026-11-09 08:30:00','2026-11-09 08:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(50,1,1,1,NULL,'2026-11-09 08:30:00','2026-11-09 09:00:00','2026-11-09 08:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(51,1,1,1,NULL,'2026-11-09 09:00:00','2026-11-09 09:30:00','2026-11-09 09:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(52,1,1,1,NULL,'2026-11-09 09:30:00','2026-11-09 10:00:00','2026-11-09 09:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(53,1,1,1,NULL,'2026-11-09 10:00:00','2026-11-09 10:30:00','2026-11-09 10:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(54,1,1,1,NULL,'2026-11-09 10:30:00','2026-11-09 11:00:00','2026-11-09 10:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(55,1,1,1,NULL,'2026-11-09 11:00:00','2026-11-09 11:30:00','2026-11-09 11:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(56,1,1,1,NULL,'2026-11-09 11:30:00','2026-11-09 12:00:00','2026-11-09 11:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(57,1,1,2,NULL,'2026-11-11 08:00:00','2026-11-11 08:30:00','2026-11-11 08:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(58,1,1,2,NULL,'2026-11-11 08:30:00','2026-11-11 09:00:00','2026-11-11 08:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(59,1,1,2,NULL,'2026-11-11 09:00:00','2026-11-11 09:30:00','2026-11-11 09:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(60,1,1,2,NULL,'2026-11-11 09:30:00','2026-11-11 10:00:00','2026-11-11 09:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(61,1,1,2,NULL,'2026-11-11 10:00:00','2026-11-11 10:30:00','2026-11-11 10:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(62,1,1,2,NULL,'2026-11-11 10:30:00','2026-11-11 11:00:00','2026-11-11 10:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(63,1,1,2,NULL,'2026-11-11 11:00:00','2026-11-11 11:30:00','2026-11-11 11:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(64,1,1,2,NULL,'2026-11-11 11:30:00','2026-11-11 12:00:00','2026-11-11 11:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(65,1,1,1,NULL,'2026-11-16 08:00:00','2026-11-16 08:30:00','2026-11-16 08:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(66,1,1,1,NULL,'2026-11-16 08:30:00','2026-11-16 09:00:00','2026-11-16 08:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(67,1,1,1,NULL,'2026-11-16 09:00:00','2026-11-16 09:30:00','2026-11-16 09:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(68,1,1,1,NULL,'2026-11-16 09:30:00','2026-11-16 10:00:00','2026-11-16 09:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(69,1,1,1,NULL,'2026-11-16 10:00:00','2026-11-16 10:30:00','2026-11-16 10:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(70,1,1,1,NULL,'2026-11-16 10:30:00','2026-11-16 11:00:00','2026-11-16 10:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(71,1,1,1,NULL,'2026-11-16 11:00:00','2026-11-16 11:30:00','2026-11-16 11:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(72,1,1,1,NULL,'2026-11-16 11:30:00','2026-11-16 12:00:00','2026-11-16 11:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(73,1,1,2,NULL,'2026-11-18 08:00:00','2026-11-18 08:30:00','2026-11-18 08:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(74,1,1,2,NULL,'2026-11-18 08:30:00','2026-11-18 09:00:00','2026-11-18 08:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(75,1,1,2,NULL,'2026-11-18 09:00:00','2026-11-18 09:30:00','2026-11-18 09:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(76,1,1,2,NULL,'2026-11-18 09:30:00','2026-11-18 10:00:00','2026-11-18 09:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(77,1,1,2,NULL,'2026-11-18 10:00:00','2026-11-18 10:30:00','2026-11-18 10:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(78,1,1,2,NULL,'2026-11-18 10:30:00','2026-11-18 11:00:00','2026-11-18 10:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(79,1,1,2,NULL,'2026-11-18 11:00:00','2026-11-18 11:30:00','2026-11-18 11:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(80,1,1,2,NULL,'2026-11-18 11:30:00','2026-11-18 12:00:00','2026-11-18 11:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(81,1,1,1,NULL,'2026-11-23 08:00:00','2026-11-23 08:30:00','2026-11-23 08:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(82,1,1,1,NULL,'2026-11-23 08:30:00','2026-11-23 09:00:00','2026-11-23 08:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(83,1,1,1,NULL,'2026-11-23 09:00:00','2026-11-23 09:30:00','2026-11-23 09:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(84,1,1,1,NULL,'2026-11-23 09:30:00','2026-11-23 10:00:00','2026-11-23 09:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(85,1,1,1,NULL,'2026-11-23 10:00:00','2026-11-23 10:30:00','2026-11-23 10:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(86,1,1,1,NULL,'2026-11-23 10:30:00','2026-11-23 11:00:00','2026-11-23 10:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(87,1,1,1,NULL,'2026-11-23 11:00:00','2026-11-23 11:30:00','2026-11-23 11:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(88,1,1,1,NULL,'2026-11-23 11:30:00','2026-11-23 12:00:00','2026-11-23 11:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(89,1,1,2,NULL,'2026-11-25 08:00:00','2026-11-25 08:30:00','2026-11-25 08:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(90,1,1,2,NULL,'2026-11-25 08:30:00','2026-11-25 09:00:00','2026-11-25 08:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(91,1,1,2,NULL,'2026-11-25 09:00:00','2026-11-25 09:30:00','2026-11-25 09:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(92,1,1,2,NULL,'2026-11-25 09:30:00','2026-11-25 10:00:00','2026-11-25 09:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(93,1,1,2,NULL,'2026-11-25 10:00:00','2026-11-25 10:30:00','2026-11-25 10:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(94,1,1,2,NULL,'2026-11-25 10:30:00','2026-11-25 11:00:00','2026-11-25 10:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(95,1,1,2,NULL,'2026-11-25 11:00:00','2026-11-25 11:30:00','2026-11-25 11:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(96,1,1,2,NULL,'2026-11-25 11:30:00','2026-11-25 12:00:00','2026-11-25 11:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(97,1,1,1,NULL,'2026-11-30 08:00:00','2026-11-30 08:30:00','2026-11-30 08:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(98,1,1,1,NULL,'2026-11-30 08:30:00','2026-11-30 09:00:00','2026-11-30 08:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(99,1,1,1,NULL,'2026-11-30 09:00:00','2026-11-30 09:30:00','2026-11-30 09:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(100,1,1,1,NULL,'2026-11-30 09:30:00','2026-11-30 10:00:00','2026-11-30 09:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(101,1,1,1,NULL,'2026-11-30 10:00:00','2026-11-30 10:30:00','2026-11-30 10:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(102,1,1,1,NULL,'2026-11-30 10:30:00','2026-11-30 11:00:00','2026-11-30 10:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(103,1,1,1,NULL,'2026-11-30 11:00:00','2026-11-30 11:30:00','2026-11-30 11:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(104,1,1,1,NULL,'2026-11-30 11:30:00','2026-11-30 12:00:00','2026-11-30 11:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(105,1,1,2,NULL,'2026-12-02 08:00:00','2026-12-02 08:30:00','2026-12-02 08:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(106,1,1,2,NULL,'2026-12-02 08:30:00','2026-12-02 09:00:00','2026-12-02 08:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(107,1,1,2,NULL,'2026-12-02 09:00:00','2026-12-02 09:30:00','2026-12-02 09:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(108,1,1,2,NULL,'2026-12-02 09:30:00','2026-12-02 10:00:00','2026-12-02 09:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(109,1,1,2,NULL,'2026-12-02 10:00:00','2026-12-02 10:30:00','2026-12-02 10:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(110,1,1,2,NULL,'2026-12-02 10:30:00','2026-12-02 11:00:00','2026-12-02 10:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(111,1,1,2,NULL,'2026-12-02 11:00:00','2026-12-02 11:30:00','2026-12-02 11:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(112,1,1,2,NULL,'2026-12-02 11:30:00','2026-12-02 12:00:00','2026-12-02 11:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(113,1,1,1,NULL,'2026-12-07 08:00:00','2026-12-07 08:30:00','2026-12-07 08:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(114,1,1,1,NULL,'2026-12-07 08:30:00','2026-12-07 09:00:00','2026-12-07 08:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(115,1,1,1,NULL,'2026-12-07 09:00:00','2026-12-07 09:30:00','2026-12-07 09:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(116,1,1,1,NULL,'2026-12-07 09:30:00','2026-12-07 10:00:00','2026-12-07 09:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(117,1,1,1,NULL,'2026-12-07 10:00:00','2026-12-07 10:30:00','2026-12-07 10:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(118,1,1,1,NULL,'2026-12-07 10:30:00','2026-12-07 11:00:00','2026-12-07 10:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(119,1,1,1,NULL,'2026-12-07 11:00:00','2026-12-07 11:30:00','2026-12-07 11:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(120,1,1,1,NULL,'2026-12-07 11:30:00','2026-12-07 12:00:00','2026-12-07 11:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(121,1,1,2,NULL,'2026-12-09 08:00:00','2026-12-09 08:30:00','2026-12-09 08:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(122,1,1,2,NULL,'2026-12-09 08:30:00','2026-12-09 09:00:00','2026-12-09 08:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(123,1,1,2,NULL,'2026-12-09 09:00:00','2026-12-09 09:30:00','2026-12-09 09:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(124,1,1,2,NULL,'2026-12-09 09:30:00','2026-12-09 10:00:00','2026-12-09 09:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(125,1,1,2,NULL,'2026-12-09 10:00:00','2026-12-09 10:30:00','2026-12-09 10:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(126,1,1,2,NULL,'2026-12-09 10:30:00','2026-12-09 11:00:00','2026-12-09 10:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(127,1,1,2,NULL,'2026-12-09 11:00:00','2026-12-09 11:30:00','2026-12-09 11:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(128,1,1,2,NULL,'2026-12-09 11:30:00','2026-12-09 12:00:00','2026-12-09 11:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(129,2,2,4,NULL,'2026-10-15 15:20:00','2026-10-15 15:40:00','2026-10-15 15:20:00','LIBRE',NULL,'2026-10-15 15:05:14'),(130,2,2,4,NULL,'2026-10-15 15:40:00','2026-10-15 16:00:00','2026-10-15 15:40:00','LIBRE',NULL,'2026-10-15 15:05:14'),(131,2,2,4,NULL,'2026-10-15 16:00:00','2026-10-15 16:20:00','2026-10-15 16:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(132,2,2,4,NULL,'2026-10-15 16:20:00','2026-10-15 16:40:00','2026-10-15 16:20:00','LIBRE',NULL,'2026-10-15 15:05:14'),(133,2,2,4,NULL,'2026-10-15 16:40:00','2026-10-15 17:00:00','2026-10-15 16:40:00','LIBRE',NULL,'2026-10-15 15:05:14'),(134,2,2,3,NULL,'2026-10-20 08:30:00','2026-10-20 08:50:00','2026-10-20 08:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(135,2,2,3,NULL,'2026-10-20 08:50:00','2026-10-20 09:10:00','2026-10-20 08:50:00','LIBRE',NULL,'2026-10-15 15:05:14'),(136,2,2,3,NULL,'2026-10-20 09:10:00','2026-10-20 09:30:00','2026-10-20 09:10:00','LIBRE',NULL,'2026-10-15 15:05:14'),(137,2,2,3,NULL,'2026-10-20 09:30:00','2026-10-20 09:50:00','2026-10-20 09:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(138,2,2,3,NULL,'2026-10-20 09:50:00','2026-10-20 10:10:00','2026-10-20 09:50:00','LIBRE',NULL,'2026-10-15 15:05:14'),(139,2,2,3,NULL,'2026-10-20 10:10:00','2026-10-20 10:30:00','2026-10-20 10:10:00','LIBRE',NULL,'2026-10-15 15:05:14'),(140,2,2,3,NULL,'2026-10-20 10:30:00','2026-10-20 10:50:00','2026-10-20 10:30:00','RESERVE',NULL,'2026-10-15 15:05:14'),(141,2,2,3,NULL,'2026-10-20 10:50:00','2026-10-20 11:10:00','2026-10-20 10:50:00','RESERVE',NULL,'2026-10-15 15:05:14'),(142,2,2,3,NULL,'2026-10-20 11:10:00','2026-10-20 11:30:00','2026-10-20 11:10:00','RESERVE',NULL,'2026-10-15 15:05:14'),(143,2,2,3,NULL,'2026-10-20 11:30:00','2026-10-20 11:50:00','2026-10-20 11:30:00','RESERVE',NULL,'2026-10-15 15:05:14'),(144,2,2,3,NULL,'2026-10-20 11:50:00','2026-10-20 12:10:00','2026-10-20 11:50:00','LIBRE',NULL,'2026-10-15 15:05:14'),(145,2,2,3,NULL,'2026-10-20 12:10:00','2026-10-20 12:30:00','2026-10-20 12:10:00','LIBRE',NULL,'2026-10-15 15:05:14'),(146,2,2,4,NULL,'2026-10-22 14:00:00','2026-10-22 14:20:00','2026-10-22 14:00:00','RESERVE',NULL,'2026-10-15 15:05:14'),(147,2,2,4,NULL,'2026-10-22 14:20:00','2026-10-22 14:40:00','2026-10-22 14:20:00','RESERVE',NULL,'2026-10-15 15:05:14'),(148,2,2,4,NULL,'2026-10-22 14:40:00','2026-10-22 15:00:00','2026-10-22 14:40:00','LIBRE',NULL,'2026-10-15 15:05:14'),(149,2,2,4,NULL,'2026-10-22 15:00:00','2026-10-22 15:20:00','2026-10-22 15:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(150,2,2,4,NULL,'2026-10-22 15:20:00','2026-10-22 15:40:00','2026-10-22 15:20:00','LIBRE',NULL,'2026-10-15 15:05:14'),(151,2,2,4,NULL,'2026-10-22 15:40:00','2026-10-22 16:00:00','2026-10-22 15:40:00','RESERVE',NULL,'2026-10-15 15:05:14'),(152,2,2,4,NULL,'2026-10-22 16:00:00','2026-10-22 16:20:00','2026-10-22 16:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(153,2,2,4,NULL,'2026-10-22 16:20:00','2026-10-22 16:40:00','2026-10-22 16:20:00','LIBRE',NULL,'2026-10-15 15:05:14'),(154,2,2,4,NULL,'2026-10-22 16:40:00','2026-10-22 17:00:00','2026-10-22 16:40:00','LIBRE',NULL,'2026-10-15 15:05:14'),(155,2,2,3,NULL,'2026-10-27 08:30:00','2026-10-27 08:50:00','2026-10-27 08:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(156,2,2,3,NULL,'2026-10-27 08:50:00','2026-10-27 09:10:00','2026-10-27 08:50:00','LIBRE',NULL,'2026-10-15 15:05:14'),(157,2,2,3,NULL,'2026-10-27 09:10:00','2026-10-27 09:30:00','2026-10-27 09:10:00','LIBRE',NULL,'2026-10-15 15:05:14'),(158,2,2,3,NULL,'2026-10-27 09:30:00','2026-10-27 09:50:00','2026-10-27 09:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(159,2,2,3,NULL,'2026-10-27 09:50:00','2026-10-27 10:10:00','2026-10-27 09:50:00','LIBRE',NULL,'2026-10-15 15:05:14'),(160,2,2,3,NULL,'2026-10-27 10:10:00','2026-10-27 10:30:00','2026-10-27 10:10:00','LIBRE',NULL,'2026-10-15 15:05:14'),(161,2,2,3,NULL,'2026-10-27 10:30:00','2026-10-27 10:50:00','2026-10-27 10:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(162,2,2,3,NULL,'2026-10-27 10:50:00','2026-10-27 11:10:00','2026-10-27 10:50:00','LIBRE',NULL,'2026-10-15 15:05:14'),(163,2,2,3,NULL,'2026-10-27 11:10:00','2026-10-27 11:30:00','2026-10-27 11:10:00','LIBRE',NULL,'2026-10-15 15:05:14'),(164,2,2,3,NULL,'2026-10-27 11:30:00','2026-10-27 11:50:00','2026-10-27 11:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(165,2,2,3,NULL,'2026-10-27 11:50:00','2026-10-27 12:10:00','2026-10-27 11:50:00','LIBRE',NULL,'2026-10-15 15:05:14'),(166,2,2,3,NULL,'2026-10-27 12:10:00','2026-10-27 12:30:00','2026-10-27 12:10:00','LIBRE',NULL,'2026-10-15 15:05:14'),(167,2,2,4,NULL,'2026-10-29 14:00:00','2026-10-29 14:20:00','2026-10-29 14:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(168,2,2,4,NULL,'2026-10-29 14:20:00','2026-10-29 14:40:00','2026-10-29 14:20:00','LIBRE',NULL,'2026-10-15 15:05:14'),(169,2,2,4,NULL,'2026-10-29 14:40:00','2026-10-29 15:00:00','2026-10-29 14:40:00','LIBRE',NULL,'2026-10-15 15:05:14'),(170,2,2,4,NULL,'2026-10-29 15:00:00','2026-10-29 15:20:00','2026-10-29 15:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(171,2,2,4,NULL,'2026-10-29 15:20:00','2026-10-29 15:40:00','2026-10-29 15:20:00','LIBRE',NULL,'2026-10-15 15:05:14'),(172,2,2,4,NULL,'2026-10-29 15:40:00','2026-10-29 16:00:00','2026-10-29 15:40:00','LIBRE',NULL,'2026-10-15 15:05:14'),(173,2,2,4,NULL,'2026-10-29 16:00:00','2026-10-29 16:20:00','2026-10-29 16:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(174,2,2,4,NULL,'2026-10-29 16:20:00','2026-10-29 16:40:00','2026-10-29 16:20:00','LIBRE',NULL,'2026-10-15 15:05:14'),(175,2,2,4,NULL,'2026-10-29 16:40:00','2026-10-29 17:00:00','2026-10-29 16:40:00','LIBRE',NULL,'2026-10-15 15:05:14'),(176,2,2,3,NULL,'2026-11-03 08:30:00','2026-11-03 08:50:00','2026-11-03 08:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(177,2,2,3,NULL,'2026-11-03 08:50:00','2026-11-03 09:10:00','2026-11-03 08:50:00','LIBRE',NULL,'2026-10-15 15:05:14'),(178,2,2,3,NULL,'2026-11-03 09:10:00','2026-11-03 09:30:00','2026-11-03 09:10:00','LIBRE',NULL,'2026-10-15 15:05:14'),(179,2,2,3,NULL,'2026-11-03 09:30:00','2026-11-03 09:50:00','2026-11-03 09:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(180,2,2,3,NULL,'2026-11-03 09:50:00','2026-11-03 10:10:00','2026-11-03 09:50:00','LIBRE',NULL,'2026-10-15 15:05:14'),(181,2,2,3,NULL,'2026-11-03 10:10:00','2026-11-03 10:30:00','2026-11-03 10:10:00','LIBRE',NULL,'2026-10-15 15:05:14'),(182,2,2,3,NULL,'2026-11-03 10:30:00','2026-11-03 10:50:00','2026-11-03 10:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(183,2,2,3,NULL,'2026-11-03 10:50:00','2026-11-03 11:10:00','2026-11-03 10:50:00','LIBRE',NULL,'2026-10-15 15:05:14'),(184,2,2,3,NULL,'2026-11-03 11:10:00','2026-11-03 11:30:00','2026-11-03 11:10:00','LIBRE',NULL,'2026-10-15 15:05:14'),(185,2,2,3,NULL,'2026-11-03 11:30:00','2026-11-03 11:50:00','2026-11-03 11:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(186,2,2,3,NULL,'2026-11-03 11:50:00','2026-11-03 12:10:00','2026-11-03 11:50:00','LIBRE',NULL,'2026-10-15 15:05:14'),(187,2,2,3,NULL,'2026-11-03 12:10:00','2026-11-03 12:30:00','2026-11-03 12:10:00','LIBRE',NULL,'2026-10-15 15:05:14'),(188,2,2,4,NULL,'2026-11-05 14:00:00','2026-11-05 14:20:00','2026-11-05 14:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(189,2,2,4,NULL,'2026-11-05 14:20:00','2026-11-05 14:40:00','2026-11-05 14:20:00','LIBRE',NULL,'2026-10-15 15:05:14'),(190,2,2,4,NULL,'2026-11-05 14:40:00','2026-11-05 15:00:00','2026-11-05 14:40:00','LIBRE',NULL,'2026-10-15 15:05:14'),(191,2,2,4,NULL,'2026-11-05 15:00:00','2026-11-05 15:20:00','2026-11-05 15:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(192,2,2,4,NULL,'2026-11-05 15:20:00','2026-11-05 15:40:00','2026-11-05 15:20:00','LIBRE',NULL,'2026-10-15 15:05:14'),(193,2,2,4,NULL,'2026-11-05 15:40:00','2026-11-05 16:00:00','2026-11-05 15:40:00','LIBRE',NULL,'2026-10-15 15:05:14'),(194,2,2,4,NULL,'2026-11-05 16:00:00','2026-11-05 16:20:00','2026-11-05 16:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(195,2,2,4,NULL,'2026-11-05 16:20:00','2026-11-05 16:40:00','2026-11-05 16:20:00','LIBRE',NULL,'2026-10-15 15:05:14'),(196,2,2,4,NULL,'2026-11-05 16:40:00','2026-11-05 17:00:00','2026-11-05 16:40:00','LIBRE',NULL,'2026-10-15 15:05:14'),(197,2,2,3,NULL,'2026-11-10 08:30:00','2026-11-10 08:50:00','2026-11-10 08:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(198,2,2,3,NULL,'2026-11-10 08:50:00','2026-11-10 09:10:00','2026-11-10 08:50:00','LIBRE',NULL,'2026-10-15 15:05:14'),(199,2,2,3,NULL,'2026-11-10 09:10:00','2026-11-10 09:30:00','2026-11-10 09:10:00','LIBRE',NULL,'2026-10-15 15:05:14'),(200,2,2,3,NULL,'2026-11-10 09:30:00','2026-11-10 09:50:00','2026-11-10 09:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(201,2,2,3,NULL,'2026-11-10 09:50:00','2026-11-10 10:10:00','2026-11-10 09:50:00','LIBRE',NULL,'2026-10-15 15:05:14'),(202,2,2,3,NULL,'2026-11-10 10:10:00','2026-11-10 10:30:00','2026-11-10 10:10:00','LIBRE',NULL,'2026-10-15 15:05:14'),(203,2,2,3,NULL,'2026-11-10 10:30:00','2026-11-10 10:50:00','2026-11-10 10:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(204,2,2,3,NULL,'2026-11-10 10:50:00','2026-11-10 11:10:00','2026-11-10 10:50:00','LIBRE',NULL,'2026-10-15 15:05:14'),(205,2,2,3,NULL,'2026-11-10 11:10:00','2026-11-10 11:30:00','2026-11-10 11:10:00','LIBRE',NULL,'2026-10-15 15:05:14'),(206,2,2,3,NULL,'2026-11-10 11:30:00','2026-11-10 11:50:00','2026-11-10 11:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(207,2,2,3,NULL,'2026-11-10 11:50:00','2026-11-10 12:10:00','2026-11-10 11:50:00','LIBRE',NULL,'2026-10-15 15:05:14'),(208,2,2,3,NULL,'2026-11-10 12:10:00','2026-11-10 12:30:00','2026-11-10 12:10:00','LIBRE',NULL,'2026-10-15 15:05:14'),(209,2,2,4,NULL,'2026-11-12 14:00:00','2026-11-12 14:20:00','2026-11-12 14:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(210,2,2,4,NULL,'2026-11-12 14:20:00','2026-11-12 14:40:00','2026-11-12 14:20:00','LIBRE',NULL,'2026-10-15 15:05:14'),(211,2,2,4,NULL,'2026-11-12 14:40:00','2026-11-12 15:00:00','2026-11-12 14:40:00','LIBRE',NULL,'2026-10-15 15:05:14'),(212,2,2,4,NULL,'2026-11-12 15:00:00','2026-11-12 15:20:00','2026-11-12 15:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(213,2,2,4,NULL,'2026-11-12 15:20:00','2026-11-12 15:40:00','2026-11-12 15:20:00','LIBRE',NULL,'2026-10-15 15:05:14'),(214,2,2,4,NULL,'2026-11-12 15:40:00','2026-11-12 16:00:00','2026-11-12 15:40:00','LIBRE',NULL,'2026-10-15 15:05:14'),(215,2,2,4,NULL,'2026-11-12 16:00:00','2026-11-12 16:20:00','2026-11-12 16:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(216,2,2,4,NULL,'2026-11-12 16:20:00','2026-11-12 16:40:00','2026-11-12 16:20:00','LIBRE',NULL,'2026-10-15 15:05:14'),(217,2,2,4,NULL,'2026-11-12 16:40:00','2026-11-12 17:00:00','2026-11-12 16:40:00','LIBRE',NULL,'2026-10-15 15:05:14'),(218,2,2,3,NULL,'2026-11-17 08:30:00','2026-11-17 08:50:00','2026-11-17 08:30:00','RESERVE',NULL,'2026-10-15 15:05:14'),(219,2,2,3,NULL,'2026-11-17 08:50:00','2026-11-17 09:10:00','2026-11-17 08:50:00','LIBRE',NULL,'2026-10-15 15:05:14'),(220,2,2,3,NULL,'2026-11-17 09:10:00','2026-11-17 09:30:00','2026-11-17 09:10:00','LIBRE',NULL,'2026-10-15 15:05:14'),(221,2,2,3,NULL,'2026-11-17 09:30:00','2026-11-17 09:50:00','2026-11-17 09:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(222,2,2,3,NULL,'2026-11-17 09:50:00','2026-11-17 10:10:00','2026-11-17 09:50:00','LIBRE',NULL,'2026-10-15 15:05:14'),(223,2,2,3,NULL,'2026-11-17 10:10:00','2026-11-17 10:30:00','2026-11-17 10:10:00','LIBRE',NULL,'2026-10-15 15:05:14'),(224,2,2,3,NULL,'2026-11-17 10:30:00','2026-11-17 10:50:00','2026-11-17 10:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(225,2,2,3,NULL,'2026-11-17 10:50:00','2026-11-17 11:10:00','2026-11-17 10:50:00','LIBRE',NULL,'2026-10-15 15:05:14'),(226,2,2,3,NULL,'2026-11-17 11:10:00','2026-11-17 11:30:00','2026-11-17 11:10:00','LIBRE',NULL,'2026-10-15 15:05:14'),(227,2,2,3,NULL,'2026-11-17 11:30:00','2026-11-17 11:50:00','2026-11-17 11:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(228,2,2,3,NULL,'2026-11-17 11:50:00','2026-11-17 12:10:00','2026-11-17 11:50:00','LIBRE',NULL,'2026-10-15 15:05:14'),(229,2,2,3,NULL,'2026-11-17 12:10:00','2026-11-17 12:30:00','2026-11-17 12:10:00','LIBRE',NULL,'2026-10-15 15:05:14'),(230,2,2,4,NULL,'2026-11-19 14:00:00','2026-11-19 14:20:00','2026-11-19 14:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(231,2,2,4,NULL,'2026-11-19 14:20:00','2026-11-19 14:40:00','2026-11-19 14:20:00','LIBRE',NULL,'2026-10-15 15:05:14'),(232,2,2,4,NULL,'2026-11-19 14:40:00','2026-11-19 15:00:00','2026-11-19 14:40:00','LIBRE',NULL,'2026-10-15 15:05:14'),(233,2,2,4,NULL,'2026-11-19 15:00:00','2026-11-19 15:20:00','2026-11-19 15:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(234,2,2,4,NULL,'2026-11-19 15:20:00','2026-11-19 15:40:00','2026-11-19 15:20:00','LIBRE',NULL,'2026-10-15 15:05:14'),(235,2,2,4,NULL,'2026-11-19 15:40:00','2026-11-19 16:00:00','2026-11-19 15:40:00','LIBRE',NULL,'2026-10-15 15:05:14'),(236,2,2,4,NULL,'2026-11-19 16:00:00','2026-11-19 16:20:00','2026-11-19 16:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(237,2,2,4,NULL,'2026-11-19 16:20:00','2026-11-19 16:40:00','2026-11-19 16:20:00','LIBRE',NULL,'2026-10-15 15:05:14'),(238,2,2,4,NULL,'2026-11-19 16:40:00','2026-11-19 17:00:00','2026-11-19 16:40:00','LIBRE',NULL,'2026-10-15 15:05:14'),(239,2,2,3,NULL,'2026-11-24 08:30:00','2026-11-24 08:50:00','2026-11-24 08:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(240,2,2,3,NULL,'2026-11-24 08:50:00','2026-11-24 09:10:00','2026-11-24 08:50:00','LIBRE',NULL,'2026-10-15 15:05:14'),(241,2,2,3,NULL,'2026-11-24 09:10:00','2026-11-24 09:30:00','2026-11-24 09:10:00','LIBRE',NULL,'2026-10-15 15:05:14'),(242,2,2,3,NULL,'2026-11-24 09:30:00','2026-11-24 09:50:00','2026-11-24 09:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(243,2,2,3,NULL,'2026-11-24 09:50:00','2026-11-24 10:10:00','2026-11-24 09:50:00','LIBRE',NULL,'2026-10-15 15:05:14'),(244,2,2,3,NULL,'2026-11-24 10:10:00','2026-11-24 10:30:00','2026-11-24 10:10:00','LIBRE',NULL,'2026-10-15 15:05:14'),(245,2,2,3,NULL,'2026-11-24 10:30:00','2026-11-24 10:50:00','2026-11-24 10:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(246,2,2,3,NULL,'2026-11-24 10:50:00','2026-11-24 11:10:00','2026-11-24 10:50:00','LIBRE',NULL,'2026-10-15 15:05:14'),(247,2,2,3,NULL,'2026-11-24 11:10:00','2026-11-24 11:30:00','2026-11-24 11:10:00','LIBRE',NULL,'2026-10-15 15:05:14'),(248,2,2,3,NULL,'2026-11-24 11:30:00','2026-11-24 11:50:00','2026-11-24 11:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(249,2,2,3,NULL,'2026-11-24 11:50:00','2026-11-24 12:10:00','2026-11-24 11:50:00','LIBRE',NULL,'2026-10-15 15:05:14'),(250,2,2,3,NULL,'2026-11-24 12:10:00','2026-11-24 12:30:00','2026-11-24 12:10:00','LIBRE',NULL,'2026-10-15 15:05:14'),(251,2,2,4,NULL,'2026-11-26 14:00:00','2026-11-26 14:20:00','2026-11-26 14:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(252,2,2,4,NULL,'2026-11-26 14:20:00','2026-11-26 14:40:00','2026-11-26 14:20:00','LIBRE',NULL,'2026-10-15 15:05:14'),(253,2,2,4,NULL,'2026-11-26 14:40:00','2026-11-26 15:00:00','2026-11-26 14:40:00','LIBRE',NULL,'2026-10-15 15:05:14'),(254,2,2,4,NULL,'2026-11-26 15:00:00','2026-11-26 15:20:00','2026-11-26 15:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(255,2,2,4,NULL,'2026-11-26 15:20:00','2026-11-26 15:40:00','2026-11-26 15:20:00','LIBRE',NULL,'2026-10-15 15:05:14'),(256,2,2,4,NULL,'2026-11-26 15:40:00','2026-11-26 16:00:00','2026-11-26 15:40:00','LIBRE',NULL,'2026-10-15 15:05:14'),(257,2,2,4,NULL,'2026-11-26 16:00:00','2026-11-26 16:20:00','2026-11-26 16:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(258,2,2,4,NULL,'2026-11-26 16:20:00','2026-11-26 16:40:00','2026-11-26 16:20:00','LIBRE',NULL,'2026-10-15 15:05:14'),(259,2,2,4,NULL,'2026-11-26 16:40:00','2026-11-26 17:00:00','2026-11-26 16:40:00','LIBRE',NULL,'2026-10-15 15:05:14'),(260,2,2,3,NULL,'2026-12-01 08:30:00','2026-12-01 08:50:00','2026-12-01 08:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(261,2,2,3,NULL,'2026-12-01 08:50:00','2026-12-01 09:10:00','2026-12-01 08:50:00','LIBRE',NULL,'2026-10-15 15:05:14'),(262,2,2,3,NULL,'2026-12-01 09:10:00','2026-12-01 09:30:00','2026-12-01 09:10:00','LIBRE',NULL,'2026-10-15 15:05:14'),(263,2,2,3,NULL,'2026-12-01 09:30:00','2026-12-01 09:50:00','2026-12-01 09:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(264,2,2,3,NULL,'2026-12-01 09:50:00','2026-12-01 10:10:00','2026-12-01 09:50:00','LIBRE',NULL,'2026-10-15 15:05:14'),(265,2,2,3,NULL,'2026-12-01 10:10:00','2026-12-01 10:30:00','2026-12-01 10:10:00','LIBRE',NULL,'2026-10-15 15:05:14'),(266,2,2,3,NULL,'2026-12-01 10:30:00','2026-12-01 10:50:00','2026-12-01 10:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(267,2,2,3,NULL,'2026-12-01 10:50:00','2026-12-01 11:10:00','2026-12-01 10:50:00','LIBRE',NULL,'2026-10-15 15:05:14'),(268,2,2,3,NULL,'2026-12-01 11:10:00','2026-12-01 11:30:00','2026-12-01 11:10:00','LIBRE',NULL,'2026-10-15 15:05:14'),(269,2,2,3,NULL,'2026-12-01 11:30:00','2026-12-01 11:50:00','2026-12-01 11:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(270,2,2,3,NULL,'2026-12-01 11:50:00','2026-12-01 12:10:00','2026-12-01 11:50:00','LIBRE',NULL,'2026-10-15 15:05:14'),(271,2,2,3,NULL,'2026-12-01 12:10:00','2026-12-01 12:30:00','2026-12-01 12:10:00','LIBRE',NULL,'2026-10-15 15:05:14'),(272,2,2,4,NULL,'2026-12-03 14:00:00','2026-12-03 14:20:00','2026-12-03 14:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(273,2,2,4,NULL,'2026-12-03 14:20:00','2026-12-03 14:40:00','2026-12-03 14:20:00','LIBRE',NULL,'2026-10-15 15:05:14'),(274,2,2,4,NULL,'2026-12-03 14:40:00','2026-12-03 15:00:00','2026-12-03 14:40:00','LIBRE',NULL,'2026-10-15 15:05:14'),(275,2,2,4,NULL,'2026-12-03 15:00:00','2026-12-03 15:20:00','2026-12-03 15:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(276,2,2,4,NULL,'2026-12-03 15:20:00','2026-12-03 15:40:00','2026-12-03 15:20:00','LIBRE',NULL,'2026-10-15 15:05:14'),(277,2,2,4,NULL,'2026-12-03 15:40:00','2026-12-03 16:00:00','2026-12-03 15:40:00','LIBRE',NULL,'2026-10-15 15:05:14'),(278,2,2,4,NULL,'2026-12-03 16:00:00','2026-12-03 16:20:00','2026-12-03 16:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(279,2,2,4,NULL,'2026-12-03 16:20:00','2026-12-03 16:40:00','2026-12-03 16:20:00','LIBRE',NULL,'2026-10-15 15:05:14'),(280,2,2,4,NULL,'2026-12-03 16:40:00','2026-12-03 17:00:00','2026-12-03 16:40:00','LIBRE',NULL,'2026-10-15 15:05:14'),(281,2,2,3,NULL,'2026-12-08 08:30:00','2026-12-08 08:50:00','2026-12-08 08:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(282,2,2,3,NULL,'2026-12-08 08:50:00','2026-12-08 09:10:00','2026-12-08 08:50:00','LIBRE',NULL,'2026-10-15 15:05:14'),(283,2,2,3,NULL,'2026-12-08 09:10:00','2026-12-08 09:30:00','2026-12-08 09:10:00','LIBRE',NULL,'2026-10-15 15:05:14'),(284,2,2,3,NULL,'2026-12-08 09:30:00','2026-12-08 09:50:00','2026-12-08 09:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(285,2,2,3,NULL,'2026-12-08 09:50:00','2026-12-08 10:10:00','2026-12-08 09:50:00','LIBRE',NULL,'2026-10-15 15:05:14'),(286,2,2,3,NULL,'2026-12-08 10:10:00','2026-12-08 10:30:00','2026-12-08 10:10:00','LIBRE',NULL,'2026-10-15 15:05:14'),(287,2,2,3,NULL,'2026-12-08 10:30:00','2026-12-08 10:50:00','2026-12-08 10:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(288,2,2,3,NULL,'2026-12-08 10:50:00','2026-12-08 11:10:00','2026-12-08 10:50:00','LIBRE',NULL,'2026-10-15 15:05:14'),(289,2,2,3,NULL,'2026-12-08 11:10:00','2026-12-08 11:30:00','2026-12-08 11:10:00','LIBRE',NULL,'2026-10-15 15:05:14'),(290,2,2,3,NULL,'2026-12-08 11:30:00','2026-12-08 11:50:00','2026-12-08 11:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(291,2,2,3,NULL,'2026-12-08 11:50:00','2026-12-08 12:10:00','2026-12-08 11:50:00','LIBRE',NULL,'2026-10-15 15:05:14'),(292,2,2,3,NULL,'2026-12-08 12:10:00','2026-12-08 12:30:00','2026-12-08 12:10:00','LIBRE',NULL,'2026-10-15 15:05:14'),(293,3,4,5,NULL,'2026-10-20 14:00:00','2026-10-20 14:30:00','2026-10-20 14:00:00','RESERVE',NULL,'2026-10-15 15:05:14'),(294,3,4,5,NULL,'2026-10-20 14:30:00','2026-10-20 15:00:00','2026-10-20 14:30:00','RESERVE',NULL,'2026-10-15 15:05:14'),(295,3,4,5,NULL,'2026-10-20 15:00:00','2026-10-20 15:30:00','2026-10-20 15:00:00','RESERVE',NULL,'2026-10-15 15:05:14'),(296,3,4,5,NULL,'2026-10-20 15:30:00','2026-10-20 16:00:00','2026-10-20 15:30:00','RESERVE',NULL,'2026-10-15 15:05:14'),(297,3,4,5,NULL,'2026-10-20 16:00:00','2026-10-20 16:30:00','2026-10-20 16:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(298,3,4,5,NULL,'2026-10-20 16:30:00','2026-10-20 17:00:00','2026-10-20 16:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(299,3,4,5,NULL,'2026-10-20 17:00:00','2026-10-20 17:30:00','2026-10-20 17:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(300,3,4,5,NULL,'2026-10-20 17:30:00','2026-10-20 18:00:00','2026-10-20 17:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(301,3,4,5,NULL,'2026-10-27 14:00:00','2026-10-27 14:30:00','2026-10-27 14:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(302,3,4,5,NULL,'2026-10-27 14:30:00','2026-10-27 15:00:00','2026-10-27 14:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(303,3,4,5,NULL,'2026-10-27 15:00:00','2026-10-27 15:30:00','2026-10-27 15:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(304,3,4,5,NULL,'2026-10-27 15:30:00','2026-10-27 16:00:00','2026-10-27 15:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(305,3,4,5,NULL,'2026-10-27 16:00:00','2026-10-27 16:30:00','2026-10-27 16:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(306,3,4,5,NULL,'2026-10-27 16:30:00','2026-10-27 17:00:00','2026-10-27 16:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(307,3,4,5,NULL,'2026-10-27 17:00:00','2026-10-27 17:30:00','2026-10-27 17:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(308,3,4,5,NULL,'2026-10-27 17:30:00','2026-10-27 18:00:00','2026-10-27 17:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(309,3,4,5,NULL,'2026-11-03 14:00:00','2026-11-03 14:30:00','2026-11-03 14:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(310,3,4,5,NULL,'2026-11-03 14:30:00','2026-11-03 15:00:00','2026-11-03 14:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(311,3,4,5,NULL,'2026-11-03 15:00:00','2026-11-03 15:30:00','2026-11-03 15:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(312,3,4,5,NULL,'2026-11-03 15:30:00','2026-11-03 16:00:00','2026-11-03 15:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(313,3,4,5,NULL,'2026-11-03 16:00:00','2026-11-03 16:30:00','2026-11-03 16:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(314,3,4,5,NULL,'2026-11-03 16:30:00','2026-11-03 17:00:00','2026-11-03 16:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(315,3,4,5,NULL,'2026-11-03 17:00:00','2026-11-03 17:30:00','2026-11-03 17:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(316,3,4,5,NULL,'2026-11-03 17:30:00','2026-11-03 18:00:00','2026-11-03 17:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(317,3,4,5,NULL,'2026-11-10 14:00:00','2026-11-10 14:30:00','2026-11-10 14:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(318,3,4,5,NULL,'2026-11-10 14:30:00','2026-11-10 15:00:00','2026-11-10 14:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(319,3,4,5,NULL,'2026-11-10 15:00:00','2026-11-10 15:30:00','2026-11-10 15:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(320,3,4,5,NULL,'2026-11-10 15:30:00','2026-11-10 16:00:00','2026-11-10 15:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(321,3,4,5,NULL,'2026-11-10 16:00:00','2026-11-10 16:30:00','2026-11-10 16:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(322,3,4,5,NULL,'2026-11-10 16:30:00','2026-11-10 17:00:00','2026-11-10 16:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(323,3,4,5,NULL,'2026-11-10 17:00:00','2026-11-10 17:30:00','2026-11-10 17:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(324,3,4,5,NULL,'2026-11-10 17:30:00','2026-11-10 18:00:00','2026-11-10 17:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(325,3,4,5,NULL,'2026-11-17 14:00:00','2026-11-17 14:30:00','2026-11-17 14:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(326,3,4,5,NULL,'2026-11-17 14:30:00','2026-11-17 15:00:00','2026-11-17 14:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(327,3,4,5,NULL,'2026-11-17 15:00:00','2026-11-17 15:30:00','2026-11-17 15:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(328,3,4,5,NULL,'2026-11-17 15:30:00','2026-11-17 16:00:00','2026-11-17 15:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(329,3,4,5,NULL,'2026-11-17 16:00:00','2026-11-17 16:30:00','2026-11-17 16:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(330,3,4,5,NULL,'2026-11-17 16:30:00','2026-11-17 17:00:00','2026-11-17 16:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(331,3,4,5,NULL,'2026-11-17 17:00:00','2026-11-17 17:30:00','2026-11-17 17:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(332,3,4,5,NULL,'2026-11-17 17:30:00','2026-11-17 18:00:00','2026-11-17 17:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(333,3,4,5,NULL,'2026-11-24 14:00:00','2026-11-24 14:30:00','2026-11-24 14:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(334,3,4,5,NULL,'2026-11-24 14:30:00','2026-11-24 15:00:00','2026-11-24 14:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(335,3,4,5,NULL,'2026-11-24 15:00:00','2026-11-24 15:30:00','2026-11-24 15:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(336,3,4,5,NULL,'2026-11-24 15:30:00','2026-11-24 16:00:00','2026-11-24 15:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(337,3,4,5,NULL,'2026-11-24 16:00:00','2026-11-24 16:30:00','2026-11-24 16:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(338,3,4,5,NULL,'2026-11-24 16:30:00','2026-11-24 17:00:00','2026-11-24 16:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(339,3,4,5,NULL,'2026-11-24 17:00:00','2026-11-24 17:30:00','2026-11-24 17:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(340,3,4,5,NULL,'2026-11-24 17:30:00','2026-11-24 18:00:00','2026-11-24 17:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(341,3,4,5,NULL,'2026-12-01 14:00:00','2026-12-01 14:30:00','2026-12-01 14:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(342,3,4,5,NULL,'2026-12-01 14:30:00','2026-12-01 15:00:00','2026-12-01 14:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(343,3,4,5,NULL,'2026-12-01 15:00:00','2026-12-01 15:30:00','2026-12-01 15:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(344,3,4,5,NULL,'2026-12-01 15:30:00','2026-12-01 16:00:00','2026-12-01 15:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(345,3,4,5,NULL,'2026-12-01 16:00:00','2026-12-01 16:30:00','2026-12-01 16:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(346,3,4,5,NULL,'2026-12-01 16:30:00','2026-12-01 17:00:00','2026-12-01 16:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(347,3,4,5,NULL,'2026-12-01 17:00:00','2026-12-01 17:30:00','2026-12-01 17:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(348,3,4,5,NULL,'2026-12-01 17:30:00','2026-12-01 18:00:00','2026-12-01 17:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(349,3,4,5,NULL,'2026-12-08 14:00:00','2026-12-08 14:30:00','2026-12-08 14:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(350,3,4,5,NULL,'2026-12-08 14:30:00','2026-12-08 15:00:00','2026-12-08 14:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(351,3,4,5,NULL,'2026-12-08 15:00:00','2026-12-08 15:30:00','2026-12-08 15:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(352,3,4,5,NULL,'2026-12-08 15:30:00','2026-12-08 16:00:00','2026-12-08 15:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(353,3,4,5,NULL,'2026-12-08 16:00:00','2026-12-08 16:30:00','2026-12-08 16:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(354,3,4,5,NULL,'2026-12-08 16:30:00','2026-12-08 17:00:00','2026-12-08 16:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(355,3,4,5,NULL,'2026-12-08 17:00:00','2026-12-08 17:30:00','2026-12-08 17:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(356,3,4,5,NULL,'2026-12-08 17:30:00','2026-12-08 18:00:00','2026-12-08 17:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(357,4,3,7,NULL,'2026-10-16 09:00:00','2026-10-16 09:30:00','2026-10-16 09:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(358,4,3,7,NULL,'2026-10-16 09:30:00','2026-10-16 10:00:00','2026-10-16 09:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(359,4,3,7,NULL,'2026-10-16 10:00:00','2026-10-16 10:30:00','2026-10-16 10:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(360,4,3,7,NULL,'2026-10-16 10:30:00','2026-10-16 11:00:00','2026-10-16 10:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(361,4,3,7,NULL,'2026-10-16 11:00:00','2026-10-16 11:30:00','2026-10-16 11:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(362,4,3,7,NULL,'2026-10-16 11:30:00','2026-10-16 12:00:00','2026-10-16 11:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(363,4,3,6,NULL,'2026-10-19 09:00:00','2026-10-19 09:30:00','2026-10-19 09:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(364,4,3,6,NULL,'2026-10-19 09:30:00','2026-10-19 10:00:00','2026-10-19 09:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(365,4,3,6,NULL,'2026-10-19 10:00:00','2026-10-19 10:30:00','2026-10-19 10:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(366,4,3,6,NULL,'2026-10-19 10:30:00','2026-10-19 11:00:00','2026-10-19 10:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(367,4,3,6,NULL,'2026-10-19 11:00:00','2026-10-19 11:30:00','2026-10-19 11:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(368,4,3,6,NULL,'2026-10-19 11:30:00','2026-10-19 12:00:00','2026-10-19 11:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(369,4,3,6,NULL,'2026-10-19 12:00:00','2026-10-19 12:30:00','2026-10-19 12:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(370,4,3,6,NULL,'2026-10-19 12:30:00','2026-10-19 13:00:00','2026-10-19 12:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(371,4,3,7,NULL,'2026-10-23 09:00:00','2026-10-23 09:30:00','2026-10-23 09:00:00','RESERVE',NULL,'2026-10-15 15:05:14'),(372,4,3,7,NULL,'2026-10-23 09:30:00','2026-10-23 10:00:00','2026-10-23 09:30:00','RESERVE',NULL,'2026-10-15 15:05:14'),(373,4,3,7,NULL,'2026-10-23 10:00:00','2026-10-23 10:30:00','2026-10-23 10:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(374,4,3,7,NULL,'2026-10-23 10:30:00','2026-10-23 11:00:00','2026-10-23 10:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(375,4,3,7,NULL,'2026-10-23 11:00:00','2026-10-23 11:30:00','2026-10-23 11:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(376,4,3,7,NULL,'2026-10-23 11:30:00','2026-10-23 12:00:00','2026-10-23 11:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(377,4,3,6,NULL,'2026-10-26 09:00:00','2026-10-26 09:30:00','2026-10-26 09:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(378,4,3,6,NULL,'2026-10-26 09:30:00','2026-10-26 10:00:00','2026-10-26 09:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(379,4,3,6,NULL,'2026-10-26 10:00:00','2026-10-26 10:30:00','2026-10-26 10:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(380,4,3,6,NULL,'2026-10-26 10:30:00','2026-10-26 11:00:00','2026-10-26 10:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(381,4,3,6,NULL,'2026-10-26 11:00:00','2026-10-26 11:30:00','2026-10-26 11:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(382,4,3,6,NULL,'2026-10-26 11:30:00','2026-10-26 12:00:00','2026-10-26 11:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(383,4,3,6,NULL,'2026-10-26 12:00:00','2026-10-26 12:30:00','2026-10-26 12:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(384,4,3,6,NULL,'2026-10-26 12:30:00','2026-10-26 13:00:00','2026-10-26 12:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(385,4,3,7,NULL,'2026-10-30 09:00:00','2026-10-30 09:30:00','2026-10-30 09:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(386,4,3,7,NULL,'2026-10-30 09:30:00','2026-10-30 10:00:00','2026-10-30 09:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(387,4,3,7,NULL,'2026-10-30 10:00:00','2026-10-30 10:30:00','2026-10-30 10:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(388,4,3,7,NULL,'2026-10-30 10:30:00','2026-10-30 11:00:00','2026-10-30 10:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(389,4,3,7,NULL,'2026-10-30 11:00:00','2026-10-30 11:30:00','2026-10-30 11:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(390,4,3,7,NULL,'2026-10-30 11:30:00','2026-10-30 12:00:00','2026-10-30 11:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(391,4,3,6,NULL,'2026-11-02 09:00:00','2026-11-02 09:30:00','2026-11-02 09:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(392,4,3,6,NULL,'2026-11-02 09:30:00','2026-11-02 10:00:00','2026-11-02 09:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(393,4,3,6,NULL,'2026-11-02 10:00:00','2026-11-02 10:30:00','2026-11-02 10:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(394,4,3,6,NULL,'2026-11-02 10:30:00','2026-11-02 11:00:00','2026-11-02 10:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(395,4,3,6,NULL,'2026-11-02 11:00:00','2026-11-02 11:30:00','2026-11-02 11:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(396,4,3,6,NULL,'2026-11-02 11:30:00','2026-11-02 12:00:00','2026-11-02 11:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(397,4,3,6,NULL,'2026-11-02 12:00:00','2026-11-02 12:30:00','2026-11-02 12:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(398,4,3,6,NULL,'2026-11-02 12:30:00','2026-11-02 13:00:00','2026-11-02 12:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(399,4,3,7,NULL,'2026-11-06 09:00:00','2026-11-06 09:30:00','2026-11-06 09:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(400,4,3,7,NULL,'2026-11-06 09:30:00','2026-11-06 10:00:00','2026-11-06 09:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(401,4,3,7,NULL,'2026-11-06 10:00:00','2026-11-06 10:30:00','2026-11-06 10:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(402,4,3,7,NULL,'2026-11-06 10:30:00','2026-11-06 11:00:00','2026-11-06 10:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(403,4,3,7,NULL,'2026-11-06 11:00:00','2026-11-06 11:30:00','2026-11-06 11:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(404,4,3,7,NULL,'2026-11-06 11:30:00','2026-11-06 12:00:00','2026-11-06 11:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(405,4,3,6,NULL,'2026-11-09 09:00:00','2026-11-09 09:30:00','2026-11-09 09:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(406,4,3,6,NULL,'2026-11-09 09:30:00','2026-11-09 10:00:00','2026-11-09 09:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(407,4,3,6,NULL,'2026-11-09 10:00:00','2026-11-09 10:30:00','2026-11-09 10:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(408,4,3,6,NULL,'2026-11-09 10:30:00','2026-11-09 11:00:00','2026-11-09 10:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(409,4,3,6,NULL,'2026-11-09 11:00:00','2026-11-09 11:30:00','2026-11-09 11:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(410,4,3,6,NULL,'2026-11-09 11:30:00','2026-11-09 12:00:00','2026-11-09 11:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(411,4,3,6,NULL,'2026-11-09 12:00:00','2026-11-09 12:30:00','2026-11-09 12:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(412,4,3,6,NULL,'2026-11-09 12:30:00','2026-11-09 13:00:00','2026-11-09 12:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(413,4,3,7,NULL,'2026-11-13 09:00:00','2026-11-13 09:30:00','2026-11-13 09:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(414,4,3,7,NULL,'2026-11-13 09:30:00','2026-11-13 10:00:00','2026-11-13 09:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(415,4,3,7,NULL,'2026-11-13 10:00:00','2026-11-13 10:30:00','2026-11-13 10:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(416,4,3,7,NULL,'2026-11-13 10:30:00','2026-11-13 11:00:00','2026-11-13 10:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(417,4,3,7,NULL,'2026-11-13 11:00:00','2026-11-13 11:30:00','2026-11-13 11:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(418,4,3,7,NULL,'2026-11-13 11:30:00','2026-11-13 12:00:00','2026-11-13 11:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(419,4,3,6,NULL,'2026-11-16 09:00:00','2026-11-16 09:30:00','2026-11-16 09:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(420,4,3,6,NULL,'2026-11-16 09:30:00','2026-11-16 10:00:00','2026-11-16 09:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(421,4,3,6,NULL,'2026-11-16 10:00:00','2026-11-16 10:30:00','2026-11-16 10:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(422,4,3,6,NULL,'2026-11-16 10:30:00','2026-11-16 11:00:00','2026-11-16 10:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(423,4,3,6,NULL,'2026-11-16 11:00:00','2026-11-16 11:30:00','2026-11-16 11:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(424,4,3,6,NULL,'2026-11-16 11:30:00','2026-11-16 12:00:00','2026-11-16 11:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(425,4,3,6,NULL,'2026-11-16 12:00:00','2026-11-16 12:30:00','2026-11-16 12:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(426,4,3,6,NULL,'2026-11-16 12:30:00','2026-11-16 13:00:00','2026-11-16 12:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(427,4,3,7,NULL,'2026-11-20 09:00:00','2026-11-20 09:30:00','2026-11-20 09:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(428,4,3,7,NULL,'2026-11-20 09:30:00','2026-11-20 10:00:00','2026-11-20 09:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(429,4,3,7,NULL,'2026-11-20 10:00:00','2026-11-20 10:30:00','2026-11-20 10:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(430,4,3,7,NULL,'2026-11-20 10:30:00','2026-11-20 11:00:00','2026-11-20 10:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(431,4,3,7,NULL,'2026-11-20 11:00:00','2026-11-20 11:30:00','2026-11-20 11:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(432,4,3,7,NULL,'2026-11-20 11:30:00','2026-11-20 12:00:00','2026-11-20 11:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(433,4,3,6,NULL,'2026-11-23 09:00:00','2026-11-23 09:30:00','2026-11-23 09:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(434,4,3,6,NULL,'2026-11-23 09:30:00','2026-11-23 10:00:00','2026-11-23 09:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(435,4,3,6,NULL,'2026-11-23 10:00:00','2026-11-23 10:30:00','2026-11-23 10:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(436,4,3,6,NULL,'2026-11-23 10:30:00','2026-11-23 11:00:00','2026-11-23 10:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(437,4,3,6,NULL,'2026-11-23 11:00:00','2026-11-23 11:30:00','2026-11-23 11:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(438,4,3,6,NULL,'2026-11-23 11:30:00','2026-11-23 12:00:00','2026-11-23 11:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(439,4,3,6,NULL,'2026-11-23 12:00:00','2026-11-23 12:30:00','2026-11-23 12:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(440,4,3,6,NULL,'2026-11-23 12:30:00','2026-11-23 13:00:00','2026-11-23 12:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(441,4,3,7,NULL,'2026-11-27 09:00:00','2026-11-27 09:30:00','2026-11-27 09:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(442,4,3,7,NULL,'2026-11-27 09:30:00','2026-11-27 10:00:00','2026-11-27 09:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(443,4,3,7,NULL,'2026-11-27 10:00:00','2026-11-27 10:30:00','2026-11-27 10:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(444,4,3,7,NULL,'2026-11-27 10:30:00','2026-11-27 11:00:00','2026-11-27 10:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(445,4,3,7,NULL,'2026-11-27 11:00:00','2026-11-27 11:30:00','2026-11-27 11:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(446,4,3,7,NULL,'2026-11-27 11:30:00','2026-11-27 12:00:00','2026-11-27 11:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(447,4,3,6,NULL,'2026-11-30 09:00:00','2026-11-30 09:30:00','2026-11-30 09:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(448,4,3,6,NULL,'2026-11-30 09:30:00','2026-11-30 10:00:00','2026-11-30 09:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(449,4,3,6,NULL,'2026-11-30 10:00:00','2026-11-30 10:30:00','2026-11-30 10:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(450,4,3,6,NULL,'2026-11-30 10:30:00','2026-11-30 11:00:00','2026-11-30 10:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(451,4,3,6,NULL,'2026-11-30 11:00:00','2026-11-30 11:30:00','2026-11-30 11:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(452,4,3,6,NULL,'2026-11-30 11:30:00','2026-11-30 12:00:00','2026-11-30 11:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(453,4,3,6,NULL,'2026-11-30 12:00:00','2026-11-30 12:30:00','2026-11-30 12:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(454,4,3,6,NULL,'2026-11-30 12:30:00','2026-11-30 13:00:00','2026-11-30 12:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(455,4,3,7,NULL,'2026-12-04 09:00:00','2026-12-04 09:30:00','2026-12-04 09:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(456,4,3,7,NULL,'2026-12-04 09:30:00','2026-12-04 10:00:00','2026-12-04 09:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(457,4,3,7,NULL,'2026-12-04 10:00:00','2026-12-04 10:30:00','2026-12-04 10:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(458,4,3,7,NULL,'2026-12-04 10:30:00','2026-12-04 11:00:00','2026-12-04 10:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(459,4,3,7,NULL,'2026-12-04 11:00:00','2026-12-04 11:30:00','2026-12-04 11:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(460,4,3,7,NULL,'2026-12-04 11:30:00','2026-12-04 12:00:00','2026-12-04 11:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(461,4,3,6,NULL,'2026-12-07 09:00:00','2026-12-07 09:30:00','2026-12-07 09:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(462,4,3,6,NULL,'2026-12-07 09:30:00','2026-12-07 10:00:00','2026-12-07 09:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(463,4,3,6,NULL,'2026-12-07 10:00:00','2026-12-07 10:30:00','2026-12-07 10:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(464,4,3,6,NULL,'2026-12-07 10:30:00','2026-12-07 11:00:00','2026-12-07 10:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(465,4,3,6,NULL,'2026-12-07 11:00:00','2026-12-07 11:30:00','2026-12-07 11:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(466,4,3,6,NULL,'2026-12-07 11:30:00','2026-12-07 12:00:00','2026-12-07 11:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(467,4,3,6,NULL,'2026-12-07 12:00:00','2026-12-07 12:30:00','2026-12-07 12:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(468,4,3,6,NULL,'2026-12-07 12:30:00','2026-12-07 13:00:00','2026-12-07 12:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(469,5,5,8,NULL,'2026-10-21 08:00:00','2026-10-21 08:20:00','2026-10-21 08:00:00','RESERVE',NULL,'2026-10-15 15:05:14'),(470,5,5,8,NULL,'2026-10-21 08:20:00','2026-10-21 08:40:00','2026-10-21 08:20:00','RESERVE',NULL,'2026-10-15 15:05:14'),(471,5,5,8,NULL,'2026-10-21 08:40:00','2026-10-21 09:00:00','2026-10-21 08:40:00','LIBRE',NULL,'2026-10-15 15:05:14'),(472,5,5,8,NULL,'2026-10-21 09:00:00','2026-10-21 09:20:00','2026-10-21 09:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(473,5,5,8,NULL,'2026-10-21 09:20:00','2026-10-21 09:40:00','2026-10-21 09:20:00','LIBRE',NULL,'2026-10-15 15:05:14'),(474,5,5,8,NULL,'2026-10-21 09:40:00','2026-10-21 10:00:00','2026-10-21 09:40:00','LIBRE',NULL,'2026-10-15 15:05:14'),(475,5,5,8,NULL,'2026-10-21 10:00:00','2026-10-21 10:20:00','2026-10-21 10:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(476,5,5,8,NULL,'2026-10-21 10:20:00','2026-10-21 10:40:00','2026-10-21 10:20:00','LIBRE',NULL,'2026-10-15 15:05:14'),(477,5,5,8,NULL,'2026-10-21 10:40:00','2026-10-21 11:00:00','2026-10-21 10:40:00','LIBRE',NULL,'2026-10-15 15:05:14'),(478,5,5,8,NULL,'2026-10-28 08:00:00','2026-10-28 08:20:00','2026-10-28 08:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(479,5,5,8,NULL,'2026-10-28 08:20:00','2026-10-28 08:40:00','2026-10-28 08:20:00','LIBRE',NULL,'2026-10-15 15:05:14'),(480,5,5,8,NULL,'2026-10-28 08:40:00','2026-10-28 09:00:00','2026-10-28 08:40:00','LIBRE',NULL,'2026-10-15 15:05:14'),(481,5,5,8,NULL,'2026-10-28 09:00:00','2026-10-28 09:20:00','2026-10-28 09:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(482,5,5,8,NULL,'2026-10-28 09:20:00','2026-10-28 09:40:00','2026-10-28 09:20:00','LIBRE',NULL,'2026-10-15 15:05:14'),(483,5,5,8,NULL,'2026-10-28 09:40:00','2026-10-28 10:00:00','2026-10-28 09:40:00','LIBRE',NULL,'2026-10-15 15:05:14'),(484,5,5,8,NULL,'2026-10-28 10:00:00','2026-10-28 10:20:00','2026-10-28 10:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(485,5,5,8,NULL,'2026-10-28 10:20:00','2026-10-28 10:40:00','2026-10-28 10:20:00','LIBRE',NULL,'2026-10-15 15:05:14'),(486,5,5,8,NULL,'2026-10-28 10:40:00','2026-10-28 11:00:00','2026-10-28 10:40:00','LIBRE',NULL,'2026-10-15 15:05:14'),(487,5,5,8,NULL,'2026-11-04 08:00:00','2026-11-04 08:20:00','2026-11-04 08:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(488,5,5,8,NULL,'2026-11-04 08:20:00','2026-11-04 08:40:00','2026-11-04 08:20:00','LIBRE',NULL,'2026-10-15 15:05:14'),(489,5,5,8,NULL,'2026-11-04 08:40:00','2026-11-04 09:00:00','2026-11-04 08:40:00','LIBRE',NULL,'2026-10-15 15:05:14'),(490,5,5,8,NULL,'2026-11-04 09:00:00','2026-11-04 09:20:00','2026-11-04 09:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(491,5,5,8,NULL,'2026-11-04 09:20:00','2026-11-04 09:40:00','2026-11-04 09:20:00','LIBRE',NULL,'2026-10-15 15:05:14'),(492,5,5,8,NULL,'2026-11-04 09:40:00','2026-11-04 10:00:00','2026-11-04 09:40:00','LIBRE',NULL,'2026-10-15 15:05:14'),(493,5,5,8,NULL,'2026-11-04 10:00:00','2026-11-04 10:20:00','2026-11-04 10:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(494,5,5,8,NULL,'2026-11-04 10:20:00','2026-11-04 10:40:00','2026-11-04 10:20:00','LIBRE',NULL,'2026-10-15 15:05:14'),(495,5,5,8,NULL,'2026-11-04 10:40:00','2026-11-04 11:00:00','2026-11-04 10:40:00','LIBRE',NULL,'2026-10-15 15:05:14'),(496,5,5,8,NULL,'2026-11-11 08:00:00','2026-11-11 08:20:00','2026-11-11 08:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(497,5,5,8,NULL,'2026-11-11 08:20:00','2026-11-11 08:40:00','2026-11-11 08:20:00','LIBRE',NULL,'2026-10-15 15:05:14'),(498,5,5,8,NULL,'2026-11-11 08:40:00','2026-11-11 09:00:00','2026-11-11 08:40:00','LIBRE',NULL,'2026-10-15 15:05:14'),(499,5,5,8,NULL,'2026-11-11 09:00:00','2026-11-11 09:20:00','2026-11-11 09:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(500,5,5,8,NULL,'2026-11-11 09:20:00','2026-11-11 09:40:00','2026-11-11 09:20:00','LIBRE',NULL,'2026-10-15 15:05:14'),(501,5,5,8,NULL,'2026-11-11 09:40:00','2026-11-11 10:00:00','2026-11-11 09:40:00','LIBRE',NULL,'2026-10-15 15:05:14'),(502,5,5,8,NULL,'2026-11-11 10:00:00','2026-11-11 10:20:00','2026-11-11 10:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(503,5,5,8,NULL,'2026-11-11 10:20:00','2026-11-11 10:40:00','2026-11-11 10:20:00','LIBRE',NULL,'2026-10-15 15:05:14'),(504,5,5,8,NULL,'2026-11-11 10:40:00','2026-11-11 11:00:00','2026-11-11 10:40:00','LIBRE',NULL,'2026-10-15 15:05:14'),(505,5,5,8,NULL,'2026-11-18 08:00:00','2026-11-18 08:20:00','2026-11-18 08:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(506,5,5,8,NULL,'2026-11-18 08:20:00','2026-11-18 08:40:00','2026-11-18 08:20:00','LIBRE',NULL,'2026-10-15 15:05:14'),(507,5,5,8,NULL,'2026-11-18 08:40:00','2026-11-18 09:00:00','2026-11-18 08:40:00','LIBRE',NULL,'2026-10-15 15:05:14'),(508,5,5,8,NULL,'2026-11-18 09:00:00','2026-11-18 09:20:00','2026-11-18 09:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(509,5,5,8,NULL,'2026-11-18 09:20:00','2026-11-18 09:40:00','2026-11-18 09:20:00','LIBRE',NULL,'2026-10-15 15:05:14'),(510,5,5,8,NULL,'2026-11-18 09:40:00','2026-11-18 10:00:00','2026-11-18 09:40:00','LIBRE',NULL,'2026-10-15 15:05:14'),(511,5,5,8,NULL,'2026-11-18 10:00:00','2026-11-18 10:20:00','2026-11-18 10:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(512,5,5,8,NULL,'2026-11-18 10:20:00','2026-11-18 10:40:00','2026-11-18 10:20:00','LIBRE',NULL,'2026-10-15 15:05:14'),(513,5,5,8,NULL,'2026-11-18 10:40:00','2026-11-18 11:00:00','2026-11-18 10:40:00','LIBRE',NULL,'2026-10-15 15:05:14'),(514,5,5,8,NULL,'2026-11-25 08:00:00','2026-11-25 08:20:00','2026-11-25 08:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(515,5,5,8,NULL,'2026-11-25 08:20:00','2026-11-25 08:40:00','2026-11-25 08:20:00','LIBRE',NULL,'2026-10-15 15:05:14'),(516,5,5,8,NULL,'2026-11-25 08:40:00','2026-11-25 09:00:00','2026-11-25 08:40:00','LIBRE',NULL,'2026-10-15 15:05:14'),(517,5,5,8,NULL,'2026-11-25 09:00:00','2026-11-25 09:20:00','2026-11-25 09:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(518,5,5,8,NULL,'2026-11-25 09:20:00','2026-11-25 09:40:00','2026-11-25 09:20:00','LIBRE',NULL,'2026-10-15 15:05:14'),(519,5,5,8,NULL,'2026-11-25 09:40:00','2026-11-25 10:00:00','2026-11-25 09:40:00','LIBRE',NULL,'2026-10-15 15:05:14'),(520,5,5,8,NULL,'2026-11-25 10:00:00','2026-11-25 10:20:00','2026-11-25 10:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(521,5,5,8,NULL,'2026-11-25 10:20:00','2026-11-25 10:40:00','2026-11-25 10:20:00','LIBRE',NULL,'2026-10-15 15:05:14'),(522,5,5,8,NULL,'2026-11-25 10:40:00','2026-11-25 11:00:00','2026-11-25 10:40:00','LIBRE',NULL,'2026-10-15 15:05:14'),(523,5,5,8,NULL,'2026-12-02 08:00:00','2026-12-02 08:20:00','2026-12-02 08:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(524,5,5,8,NULL,'2026-12-02 08:20:00','2026-12-02 08:40:00','2026-12-02 08:20:00','LIBRE',NULL,'2026-10-15 15:05:14'),(525,5,5,8,NULL,'2026-12-02 08:40:00','2026-12-02 09:00:00','2026-12-02 08:40:00','LIBRE',NULL,'2026-10-15 15:05:14'),(526,5,5,8,NULL,'2026-12-02 09:00:00','2026-12-02 09:20:00','2026-12-02 09:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(527,5,5,8,NULL,'2026-12-02 09:20:00','2026-12-02 09:40:00','2026-12-02 09:20:00','LIBRE',NULL,'2026-10-15 15:05:14'),(528,5,5,8,NULL,'2026-12-02 09:40:00','2026-12-02 10:00:00','2026-12-02 09:40:00','LIBRE',NULL,'2026-10-15 15:05:14'),(529,5,5,8,NULL,'2026-12-02 10:00:00','2026-12-02 10:20:00','2026-12-02 10:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(530,5,5,8,NULL,'2026-12-02 10:20:00','2026-12-02 10:40:00','2026-12-02 10:20:00','LIBRE',NULL,'2026-10-15 15:05:14'),(531,5,5,8,NULL,'2026-12-02 10:40:00','2026-12-02 11:00:00','2026-12-02 10:40:00','LIBRE',NULL,'2026-10-15 15:05:14'),(532,5,5,8,NULL,'2026-12-09 08:00:00','2026-12-09 08:20:00','2026-12-09 08:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(533,5,5,8,NULL,'2026-12-09 08:20:00','2026-12-09 08:40:00','2026-12-09 08:20:00','LIBRE',NULL,'2026-10-15 15:05:14'),(534,5,5,8,NULL,'2026-12-09 08:40:00','2026-12-09 09:00:00','2026-12-09 08:40:00','LIBRE',NULL,'2026-10-15 15:05:14'),(535,5,5,8,NULL,'2026-12-09 09:00:00','2026-12-09 09:20:00','2026-12-09 09:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(536,5,5,8,NULL,'2026-12-09 09:20:00','2026-12-09 09:40:00','2026-12-09 09:20:00','LIBRE',NULL,'2026-10-15 15:05:14'),(537,5,5,8,NULL,'2026-12-09 09:40:00','2026-12-09 10:00:00','2026-12-09 09:40:00','LIBRE',NULL,'2026-10-15 15:05:14'),(538,5,5,8,NULL,'2026-12-09 10:00:00','2026-12-09 10:20:00','2026-12-09 10:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(539,5,5,8,NULL,'2026-12-09 10:20:00','2026-12-09 10:40:00','2026-12-09 10:20:00','LIBRE',NULL,'2026-10-15 15:05:14'),(540,5,5,8,NULL,'2026-12-09 10:40:00','2026-12-09 11:00:00','2026-12-09 10:40:00','LIBRE',NULL,'2026-10-15 15:05:14'),(541,6,6,9,NULL,'2026-10-22 08:00:00','2026-10-22 08:30:00','2026-10-22 08:00:00','RESERVE',NULL,'2026-10-15 15:05:14'),(542,6,6,9,NULL,'2026-10-22 08:30:00','2026-10-22 09:00:00','2026-10-22 08:30:00','RESERVE',NULL,'2026-10-15 15:05:14'),(543,6,6,9,NULL,'2026-10-22 09:00:00','2026-10-22 09:30:00','2026-10-22 09:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(544,6,6,9,NULL,'2026-10-22 09:30:00','2026-10-22 10:00:00','2026-10-22 09:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(545,6,6,9,NULL,'2026-10-22 10:00:00','2026-10-22 10:30:00','2026-10-22 10:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(546,6,6,9,NULL,'2026-10-22 10:30:00','2026-10-22 11:00:00','2026-10-22 10:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(547,6,6,9,NULL,'2026-10-22 11:00:00','2026-10-22 11:30:00','2026-10-22 11:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(548,6,6,9,NULL,'2026-10-22 11:30:00','2026-10-22 12:00:00','2026-10-22 11:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(549,6,6,9,NULL,'2026-10-29 08:00:00','2026-10-29 08:30:00','2026-10-29 08:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(550,6,6,9,NULL,'2026-10-29 08:30:00','2026-10-29 09:00:00','2026-10-29 08:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(551,6,6,9,NULL,'2026-10-29 09:00:00','2026-10-29 09:30:00','2026-10-29 09:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(552,6,6,9,NULL,'2026-10-29 09:30:00','2026-10-29 10:00:00','2026-10-29 09:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(553,6,6,9,NULL,'2026-10-29 10:00:00','2026-10-29 10:30:00','2026-10-29 10:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(554,6,6,9,NULL,'2026-10-29 10:30:00','2026-10-29 11:00:00','2026-10-29 10:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(555,6,6,9,NULL,'2026-10-29 11:00:00','2026-10-29 11:30:00','2026-10-29 11:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(556,6,6,9,NULL,'2026-10-29 11:30:00','2026-10-29 12:00:00','2026-10-29 11:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(557,6,6,9,NULL,'2026-11-05 08:00:00','2026-11-05 08:30:00','2026-11-05 08:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(558,6,6,9,NULL,'2026-11-05 08:30:00','2026-11-05 09:00:00','2026-11-05 08:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(559,6,6,9,NULL,'2026-11-05 09:00:00','2026-11-05 09:30:00','2026-11-05 09:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(560,6,6,9,NULL,'2026-11-05 09:30:00','2026-11-05 10:00:00','2026-11-05 09:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(561,6,6,9,NULL,'2026-11-05 10:00:00','2026-11-05 10:30:00','2026-11-05 10:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(562,6,6,9,NULL,'2026-11-05 10:30:00','2026-11-05 11:00:00','2026-11-05 10:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(563,6,6,9,NULL,'2026-11-05 11:00:00','2026-11-05 11:30:00','2026-11-05 11:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(564,6,6,9,NULL,'2026-11-05 11:30:00','2026-11-05 12:00:00','2026-11-05 11:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(565,6,6,9,NULL,'2026-11-12 08:00:00','2026-11-12 08:30:00','2026-11-12 08:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(566,6,6,9,NULL,'2026-11-12 08:30:00','2026-11-12 09:00:00','2026-11-12 08:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(567,6,6,9,NULL,'2026-11-12 09:00:00','2026-11-12 09:30:00','2026-11-12 09:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(568,6,6,9,NULL,'2026-11-12 09:30:00','2026-11-12 10:00:00','2026-11-12 09:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(569,6,6,9,NULL,'2026-11-12 10:00:00','2026-11-12 10:30:00','2026-11-12 10:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(570,6,6,9,NULL,'2026-11-12 10:30:00','2026-11-12 11:00:00','2026-11-12 10:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(571,6,6,9,NULL,'2026-11-12 11:00:00','2026-11-12 11:30:00','2026-11-12 11:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(572,6,6,9,NULL,'2026-11-12 11:30:00','2026-11-12 12:00:00','2026-11-12 11:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(573,6,6,9,NULL,'2026-11-19 08:00:00','2026-11-19 08:30:00','2026-11-19 08:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(574,6,6,9,NULL,'2026-11-19 08:30:00','2026-11-19 09:00:00','2026-11-19 08:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(575,6,6,9,NULL,'2026-11-19 09:00:00','2026-11-19 09:30:00','2026-11-19 09:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(576,6,6,9,NULL,'2026-11-19 09:30:00','2026-11-19 10:00:00','2026-11-19 09:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(577,6,6,9,NULL,'2026-11-19 10:00:00','2026-11-19 10:30:00','2026-11-19 10:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(578,6,6,9,NULL,'2026-11-19 10:30:00','2026-11-19 11:00:00','2026-11-19 10:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(579,6,6,9,NULL,'2026-11-19 11:00:00','2026-11-19 11:30:00','2026-11-19 11:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(580,6,6,9,NULL,'2026-11-19 11:30:00','2026-11-19 12:00:00','2026-11-19 11:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(581,6,6,9,NULL,'2026-11-26 08:00:00','2026-11-26 08:30:00','2026-11-26 08:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(582,6,6,9,NULL,'2026-11-26 08:30:00','2026-11-26 09:00:00','2026-11-26 08:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(583,6,6,9,NULL,'2026-11-26 09:00:00','2026-11-26 09:30:00','2026-11-26 09:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(584,6,6,9,NULL,'2026-11-26 09:30:00','2026-11-26 10:00:00','2026-11-26 09:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(585,6,6,9,NULL,'2026-11-26 10:00:00','2026-11-26 10:30:00','2026-11-26 10:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(586,6,6,9,NULL,'2026-11-26 10:30:00','2026-11-26 11:00:00','2026-11-26 10:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(587,6,6,9,NULL,'2026-11-26 11:00:00','2026-11-26 11:30:00','2026-11-26 11:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(588,6,6,9,NULL,'2026-11-26 11:30:00','2026-11-26 12:00:00','2026-11-26 11:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(589,6,6,9,NULL,'2026-12-03 08:00:00','2026-12-03 08:30:00','2026-12-03 08:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(590,6,6,9,NULL,'2026-12-03 08:30:00','2026-12-03 09:00:00','2026-12-03 08:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(591,6,6,9,NULL,'2026-12-03 09:00:00','2026-12-03 09:30:00','2026-12-03 09:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(592,6,6,9,NULL,'2026-12-03 09:30:00','2026-12-03 10:00:00','2026-12-03 09:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(593,6,6,9,NULL,'2026-12-03 10:00:00','2026-12-03 10:30:00','2026-12-03 10:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(594,6,6,9,NULL,'2026-12-03 10:30:00','2026-12-03 11:00:00','2026-12-03 10:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(595,6,6,9,NULL,'2026-12-03 11:00:00','2026-12-03 11:30:00','2026-12-03 11:00:00','LIBRE',NULL,'2026-10-15 15:05:14'),(596,6,6,9,NULL,'2026-12-03 11:30:00','2026-12-03 12:00:00','2026-12-03 11:30:00','LIBRE',NULL,'2026-10-15 15:05:14'),(597,2,2,4,NULL,'2026-12-10 14:00:00','2026-12-10 14:20:00','2026-12-10 14:00:00','LIBRE',NULL,'2026-10-17 18:21:13'),(598,2,2,4,NULL,'2026-12-10 14:20:00','2026-12-10 14:40:00','2026-12-10 14:20:00','LIBRE',NULL,'2026-10-17 18:21:13'),(599,2,2,4,NULL,'2026-12-10 14:40:00','2026-12-10 15:00:00','2026-12-10 14:40:00','LIBRE',NULL,'2026-10-17 18:21:13'),(600,2,2,4,NULL,'2026-12-10 15:00:00','2026-12-10 15:20:00','2026-12-10 15:00:00','LIBRE',NULL,'2026-10-17 18:21:13'),(601,2,2,4,NULL,'2026-12-10 15:20:00','2026-12-10 15:40:00','2026-12-10 15:20:00','LIBRE',NULL,'2026-10-17 18:21:13'),(602,2,2,4,NULL,'2026-12-10 15:40:00','2026-12-10 16:00:00','2026-12-10 15:40:00','LIBRE',NULL,'2026-10-17 18:21:13'),(603,2,2,4,NULL,'2026-12-10 16:00:00','2026-12-10 16:20:00','2026-12-10 16:00:00','LIBRE',NULL,'2026-10-17 18:21:13'),(604,2,2,4,NULL,'2026-12-10 16:20:00','2026-12-10 16:40:00','2026-12-10 16:20:00','LIBRE',NULL,'2026-10-17 18:21:13'),(605,2,2,4,NULL,'2026-12-10 16:40:00','2026-12-10 17:00:00','2026-12-10 16:40:00','LIBRE',NULL,'2026-10-17 18:21:13'),(606,4,3,7,NULL,'2026-12-11 09:00:00','2026-12-11 09:30:00','2026-12-11 09:00:00','LIBRE',NULL,'2026-10-17 18:21:13'),(607,4,3,7,NULL,'2026-12-11 09:30:00','2026-12-11 10:00:00','2026-12-11 09:30:00','LIBRE',NULL,'2026-10-17 18:21:13'),(608,4,3,7,NULL,'2026-12-11 10:00:00','2026-12-11 10:30:00','2026-12-11 10:00:00','LIBRE',NULL,'2026-10-17 18:21:13'),(609,4,3,7,NULL,'2026-12-11 10:30:00','2026-12-11 11:00:00','2026-12-11 10:30:00','LIBRE',NULL,'2026-10-17 18:21:13'),(610,4,3,7,NULL,'2026-12-11 11:00:00','2026-12-11 11:30:00','2026-12-11 11:00:00','LIBRE',NULL,'2026-10-17 18:21:13'),(611,4,3,7,NULL,'2026-12-11 11:30:00','2026-12-11 12:00:00','2026-12-11 11:30:00','LIBRE',NULL,'2026-10-17 18:21:13'),(612,6,6,9,NULL,'2026-12-10 08:00:00','2026-12-10 08:30:00','2026-12-10 08:00:00','LIBRE',NULL,'2026-10-17 18:21:13'),(613,6,6,9,NULL,'2026-12-10 08:30:00','2026-12-10 09:00:00','2026-12-10 08:30:00','LIBRE',NULL,'2026-10-17 18:21:13'),(614,6,6,9,NULL,'2026-12-10 09:00:00','2026-12-10 09:30:00','2026-12-10 09:00:00','LIBRE',NULL,'2026-10-17 18:21:13'),(615,6,6,9,NULL,'2026-12-10 09:30:00','2026-12-10 10:00:00','2026-12-10 09:30:00','LIBRE',NULL,'2026-10-17 18:21:13'),(616,6,6,9,NULL,'2026-12-10 10:00:00','2026-12-10 10:30:00','2026-12-10 10:00:00','LIBRE',NULL,'2026-10-17 18:21:13'),(617,6,6,9,NULL,'2026-12-10 10:30:00','2026-12-10 11:00:00','2026-12-10 10:30:00','LIBRE',NULL,'2026-10-17 18:21:13'),(618,6,6,9,NULL,'2026-12-10 11:00:00','2026-12-10 11:30:00','2026-12-10 11:00:00','LIBRE',NULL,'2026-10-17 18:21:13'),(619,6,6,9,NULL,'2026-12-10 11:30:00','2026-12-10 12:00:00','2026-12-10 11:30:00','LIBRE',NULL,'2026-10-17 18:21:13'),(620,1,1,1,NULL,'2026-12-14 08:00:00','2026-12-14 08:30:00','2026-12-14 08:00:00','LIBRE',NULL,'2026-10-20 08:00:45'),(621,1,1,1,NULL,'2026-12-14 08:30:00','2026-12-14 09:00:00','2026-12-14 08:30:00','LIBRE',NULL,'2026-10-20 08:00:45'),(622,1,1,1,NULL,'2026-12-14 09:00:00','2026-12-14 09:30:00','2026-12-14 09:00:00','LIBRE',NULL,'2026-10-20 08:00:45'),(623,1,1,1,NULL,'2026-12-14 09:30:00','2026-12-14 10:00:00','2026-12-14 09:30:00','LIBRE',NULL,'2026-10-20 08:00:45'),(624,1,1,1,NULL,'2026-12-14 10:00:00','2026-12-14 10:30:00','2026-12-14 10:00:00','LIBRE',NULL,'2026-10-20 08:00:45'),(625,1,1,1,NULL,'2026-12-14 10:30:00','2026-12-14 11:00:00','2026-12-14 10:30:00','LIBRE',NULL,'2026-10-20 08:00:45'),(626,1,1,1,NULL,'2026-12-14 11:00:00','2026-12-14 11:30:00','2026-12-14 11:00:00','LIBRE',NULL,'2026-10-20 08:00:45'),(627,1,1,1,NULL,'2026-12-14 11:30:00','2026-12-14 12:00:00','2026-12-14 11:30:00','LIBRE',NULL,'2026-10-20 08:00:45'),(628,4,3,6,NULL,'2026-12-14 09:00:00','2026-12-14 09:30:00','2026-12-14 09:00:00','LIBRE',NULL,'2026-10-20 08:00:45'),(629,4,3,6,NULL,'2026-12-14 09:30:00','2026-12-14 10:00:00','2026-12-14 09:30:00','LIBRE',NULL,'2026-10-20 08:00:45'),(630,4,3,6,NULL,'2026-12-14 10:00:00','2026-12-14 10:30:00','2026-12-14 10:00:00','LIBRE',NULL,'2026-10-20 08:00:45'),(631,4,3,6,NULL,'2026-12-14 10:30:00','2026-12-14 11:00:00','2026-12-14 10:30:00','LIBRE',NULL,'2026-10-20 08:00:45'),(632,4,3,6,NULL,'2026-12-14 11:00:00','2026-12-14 11:30:00','2026-12-14 11:00:00','LIBRE',NULL,'2026-10-20 08:00:45'),(633,4,3,6,NULL,'2026-12-14 11:30:00','2026-12-14 12:00:00','2026-12-14 11:30:00','LIBRE',NULL,'2026-10-20 08:00:45'),(634,4,3,6,NULL,'2026-12-14 12:00:00','2026-12-14 12:30:00','2026-12-14 12:00:00','LIBRE',NULL,'2026-10-20 08:00:45'),(635,4,3,6,NULL,'2026-12-14 12:30:00','2026-12-14 13:00:00','2026-12-14 12:30:00','LIBRE',NULL,'2026-10-20 08:00:45'),(636,2,2,3,NULL,'2026-12-15 08:30:00','2026-12-15 08:50:00','2026-12-15 08:30:00','LIBRE',NULL,'2026-10-21 08:54:39'),(637,2,2,3,NULL,'2026-12-15 08:50:00','2026-12-15 09:10:00','2026-12-15 08:50:00','LIBRE',NULL,'2026-10-21 08:54:39'),(638,2,2,3,NULL,'2026-12-15 09:10:00','2026-12-15 09:30:00','2026-12-15 09:10:00','LIBRE',NULL,'2026-10-21 08:54:39'),(639,2,2,3,NULL,'2026-12-15 09:30:00','2026-12-15 09:50:00','2026-12-15 09:30:00','LIBRE',NULL,'2026-10-21 08:54:39'),(640,2,2,3,NULL,'2026-12-15 09:50:00','2026-12-15 10:10:00','2026-12-15 09:50:00','LIBRE',NULL,'2026-10-21 08:54:39'),(641,2,2,3,NULL,'2026-12-15 10:10:00','2026-12-15 10:30:00','2026-12-15 10:10:00','LIBRE',NULL,'2026-10-21 08:54:39'),(642,2,2,3,NULL,'2026-12-15 10:30:00','2026-12-15 10:50:00','2026-12-15 10:30:00','LIBRE',NULL,'2026-10-21 08:54:39'),(643,2,2,3,NULL,'2026-12-15 10:50:00','2026-12-15 11:10:00','2026-12-15 10:50:00','LIBRE',NULL,'2026-10-21 08:54:39'),(644,2,2,3,NULL,'2026-12-15 11:10:00','2026-12-15 11:30:00','2026-12-15 11:10:00','LIBRE',NULL,'2026-10-21 08:54:39'),(645,2,2,3,NULL,'2026-12-15 11:30:00','2026-12-15 11:50:00','2026-12-15 11:30:00','LIBRE',NULL,'2026-10-21 08:54:39'),(646,2,2,3,NULL,'2026-12-15 11:50:00','2026-12-15 12:10:00','2026-12-15 11:50:00','LIBRE',NULL,'2026-10-21 08:54:39'),(647,2,2,3,NULL,'2026-12-15 12:10:00','2026-12-15 12:30:00','2026-12-15 12:10:00','LIBRE',NULL,'2026-10-21 08:54:39'),(648,3,4,5,NULL,'2026-12-15 14:00:00','2026-12-15 14:30:00','2026-12-15 14:00:00','LIBRE',NULL,'2026-10-21 08:54:39'),(649,3,4,5,NULL,'2026-12-15 14:30:00','2026-12-15 15:00:00','2026-12-15 14:30:00','LIBRE',NULL,'2026-10-21 08:54:39'),(650,3,4,5,NULL,'2026-12-15 15:00:00','2026-12-15 15:30:00','2026-12-15 15:00:00','LIBRE',NULL,'2026-10-21 08:54:39'),(651,3,4,5,NULL,'2026-12-15 15:30:00','2026-12-15 16:00:00','2026-12-15 15:30:00','LIBRE',NULL,'2026-10-21 08:54:39'),(652,3,4,5,NULL,'2026-12-15 16:00:00','2026-12-15 16:30:00','2026-12-15 16:00:00','LIBRE',NULL,'2026-10-21 08:54:39'),(653,3,4,5,NULL,'2026-12-15 16:30:00','2026-12-15 17:00:00','2026-12-15 16:30:00','LIBRE',NULL,'2026-10-21 08:54:39'),(654,3,4,5,NULL,'2026-12-15 17:00:00','2026-12-15 17:30:00','2026-12-15 17:00:00','LIBRE',NULL,'2026-10-21 08:54:39'),(655,3,4,5,NULL,'2026-12-15 17:30:00','2026-12-15 18:00:00','2026-12-15 17:30:00','LIBRE',NULL,'2026-10-21 08:54:39'),(656,7,7,10,NULL,'2026-10-22 11:00:00','2026-10-22 11:20:00','2026-10-22 11:00:00','RESERVE',NULL,'2026-10-22 08:46:39'),(657,7,7,10,NULL,'2026-10-22 11:20:00','2026-10-22 11:40:00','2026-10-22 11:20:00','RESERVE',NULL,'2026-10-22 08:46:39'),(658,7,7,10,NULL,'2026-10-22 11:40:00','2026-10-22 12:00:00','2026-10-22 11:40:00','RESERVE',NULL,'2026-10-22 08:46:39'),(659,7,7,10,NULL,'2026-10-22 12:00:00','2026-10-22 12:20:00','2026-10-22 12:00:00','RESERVE',NULL,'2026-10-22 08:46:39'),(660,7,7,10,NULL,'2026-10-22 12:20:00','2026-10-22 12:40:00','2026-10-22 12:20:00','RESERVE',NULL,'2026-10-22 08:46:39'),(661,7,7,10,NULL,'2026-10-22 12:40:00','2026-10-22 13:00:00','2026-10-22 12:40:00','RESERVE',NULL,'2026-10-22 08:46:39'),(662,7,7,10,NULL,'2026-10-29 11:00:00','2026-10-29 11:20:00','2026-10-29 11:00:00','LIBRE',NULL,'2026-10-22 08:46:39'),(663,7,7,10,NULL,'2026-10-29 11:20:00','2026-10-29 11:40:00','2026-10-29 11:20:00','LIBRE',NULL,'2026-10-22 08:46:39'),(664,7,7,10,NULL,'2026-10-29 11:40:00','2026-10-29 12:00:00','2026-10-29 11:40:00','LIBRE',NULL,'2026-10-22 08:46:39'),(665,7,7,10,NULL,'2026-10-29 12:00:00','2026-10-29 12:20:00','2026-10-29 12:00:00','LIBRE',NULL,'2026-10-22 08:46:39'),(666,7,7,10,NULL,'2026-10-29 12:20:00','2026-10-29 12:40:00','2026-10-29 12:20:00','LIBRE',NULL,'2026-10-22 08:46:39'),(667,7,7,10,NULL,'2026-10-29 12:40:00','2026-10-29 13:00:00','2026-10-29 12:40:00','LIBRE',NULL,'2026-10-22 08:46:39'),(668,7,7,10,NULL,'2026-11-05 11:00:00','2026-11-05 11:20:00','2026-11-05 11:00:00','RESERVE',NULL,'2026-10-22 08:46:39'),(669,7,7,10,NULL,'2026-11-05 11:20:00','2026-11-05 11:40:00','2026-11-05 11:20:00','LIBRE',NULL,'2026-10-22 08:46:39'),(670,7,7,10,NULL,'2026-11-05 11:40:00','2026-11-05 12:00:00','2026-11-05 11:40:00','LIBRE',NULL,'2026-10-22 08:46:39'),(671,7,7,10,NULL,'2026-11-05 12:00:00','2026-11-05 12:20:00','2026-11-05 12:00:00','LIBRE',NULL,'2026-10-22 08:46:39'),(672,7,7,10,NULL,'2026-11-05 12:20:00','2026-11-05 12:40:00','2026-11-05 12:20:00','LIBRE',NULL,'2026-10-22 08:46:39'),(673,7,7,10,NULL,'2026-11-05 12:40:00','2026-11-05 13:00:00','2026-11-05 12:40:00','LIBRE',NULL,'2026-10-22 08:46:39'),(674,7,7,10,NULL,'2026-11-12 11:00:00','2026-11-12 11:20:00','2026-11-12 11:00:00','LIBRE',NULL,'2026-10-22 08:46:39'),(675,7,7,10,NULL,'2026-11-12 11:20:00','2026-11-12 11:40:00','2026-11-12 11:20:00','LIBRE',NULL,'2026-10-22 08:46:39'),(676,7,7,10,NULL,'2026-11-12 11:40:00','2026-11-12 12:00:00','2026-11-12 11:40:00','LIBRE',NULL,'2026-10-22 08:46:39'),(677,7,7,10,NULL,'2026-11-12 12:00:00','2026-11-12 12:20:00','2026-11-12 12:00:00','LIBRE',NULL,'2026-10-22 08:46:39'),(678,7,7,10,NULL,'2026-11-12 12:20:00','2026-11-12 12:40:00','2026-11-12 12:20:00','LIBRE',NULL,'2026-10-22 08:46:39'),(679,7,7,10,NULL,'2026-11-12 12:40:00','2026-11-12 13:00:00','2026-11-12 12:40:00','LIBRE',NULL,'2026-10-22 08:46:39'),(680,7,7,10,NULL,'2026-11-19 11:00:00','2026-11-19 11:20:00','2026-11-19 11:00:00','LIBRE',NULL,'2026-10-22 08:46:39'),(681,7,7,10,NULL,'2026-11-19 11:20:00','2026-11-19 11:40:00','2026-11-19 11:20:00','LIBRE',NULL,'2026-10-22 08:46:39'),(682,7,7,10,NULL,'2026-11-19 11:40:00','2026-11-19 12:00:00','2026-11-19 11:40:00','LIBRE',NULL,'2026-10-22 08:46:39'),(683,7,7,10,NULL,'2026-11-19 12:00:00','2026-11-19 12:20:00','2026-11-19 12:00:00','LIBRE',NULL,'2026-10-22 08:46:39'),(684,7,7,10,NULL,'2026-11-19 12:20:00','2026-11-19 12:40:00','2026-11-19 12:20:00','LIBRE',NULL,'2026-10-22 08:46:39'),(685,7,7,10,NULL,'2026-11-19 12:40:00','2026-11-19 13:00:00','2026-11-19 12:40:00','LIBRE',NULL,'2026-10-22 08:46:39'),(686,7,7,10,NULL,'2026-11-26 11:00:00','2026-11-26 11:20:00','2026-11-26 11:00:00','LIBRE',NULL,'2026-10-22 08:46:39'),(687,7,7,10,NULL,'2026-11-26 11:20:00','2026-11-26 11:40:00','2026-11-26 11:20:00','LIBRE',NULL,'2026-10-22 08:46:39'),(688,7,7,10,NULL,'2026-11-26 11:40:00','2026-11-26 12:00:00','2026-11-26 11:40:00','LIBRE',NULL,'2026-10-22 08:46:39'),(689,7,7,10,NULL,'2026-11-26 12:00:00','2026-11-26 12:20:00','2026-11-26 12:00:00','LIBRE',NULL,'2026-10-22 08:46:39'),(690,7,7,10,NULL,'2026-11-26 12:20:00','2026-11-26 12:40:00','2026-11-26 12:20:00','LIBRE',NULL,'2026-10-22 08:46:39'),(691,7,7,10,NULL,'2026-11-26 12:40:00','2026-11-26 13:00:00','2026-11-26 12:40:00','LIBRE',NULL,'2026-10-22 08:46:39'),(692,7,7,10,NULL,'2026-12-03 11:00:00','2026-12-03 11:20:00','2026-12-03 11:00:00','LIBRE',NULL,'2026-10-22 08:46:39'),(693,7,7,10,NULL,'2026-12-03 11:20:00','2026-12-03 11:40:00','2026-12-03 11:20:00','LIBRE',NULL,'2026-10-22 08:46:39'),(694,7,7,10,NULL,'2026-12-03 11:40:00','2026-12-03 12:00:00','2026-12-03 11:40:00','LIBRE',NULL,'2026-10-22 08:46:39'),(695,7,7,10,NULL,'2026-12-03 12:00:00','2026-12-03 12:20:00','2026-12-03 12:00:00','LIBRE',NULL,'2026-10-22 08:46:39'),(696,7,7,10,NULL,'2026-12-03 12:20:00','2026-12-03 12:40:00','2026-12-03 12:20:00','LIBRE',NULL,'2026-10-22 08:46:39'),(697,7,7,10,NULL,'2026-12-03 12:40:00','2026-12-03 13:00:00','2026-12-03 12:40:00','LIBRE',NULL,'2026-10-22 08:46:39'),(698,7,7,10,NULL,'2026-12-10 11:00:00','2026-12-10 11:20:00','2026-12-10 11:00:00','LIBRE',NULL,'2026-10-22 08:46:39'),(699,7,7,10,NULL,'2026-12-10 11:20:00','2026-12-10 11:40:00','2026-12-10 11:20:00','LIBRE',NULL,'2026-10-22 08:46:39'),(700,7,7,10,NULL,'2026-12-10 11:40:00','2026-12-10 12:00:00','2026-12-10 11:40:00','LIBRE',NULL,'2026-10-22 08:46:39'),(701,7,7,10,NULL,'2026-12-10 12:00:00','2026-12-10 12:20:00','2026-12-10 12:00:00','LIBRE',NULL,'2026-10-22 08:46:39'),(702,7,7,10,NULL,'2026-12-10 12:20:00','2026-12-10 12:40:00','2026-12-10 12:20:00','LIBRE',NULL,'2026-10-22 08:46:39'),(703,7,7,10,NULL,'2026-12-10 12:40:00','2026-12-10 13:00:00','2026-12-10 12:40:00','LIBRE',NULL,'2026-10-22 08:46:39'),(704,7,7,11,NULL,'2026-10-26 08:30:00','2026-10-26 08:50:00','2026-10-26 08:30:00','RESERVE',NULL,'2026-10-22 08:46:39'),(705,7,7,11,NULL,'2026-10-26 08:50:00','2026-10-26 09:10:00','2026-10-26 08:50:00','LIBRE',NULL,'2026-10-22 08:46:39'),(706,7,7,11,NULL,'2026-10-26 09:10:00','2026-10-26 09:30:00','2026-10-26 09:10:00','RESERVE',NULL,'2026-10-22 08:46:39'),(707,7,7,11,NULL,'2026-10-26 09:30:00','2026-10-26 09:50:00','2026-10-26 09:30:00','LIBRE',NULL,'2026-10-22 08:46:39'),(708,7,7,11,NULL,'2026-10-26 09:50:00','2026-10-26 10:10:00','2026-10-26 09:50:00','RESERVE',NULL,'2026-10-22 08:46:39'),(709,7,7,11,NULL,'2026-10-26 10:10:00','2026-10-26 10:30:00','2026-10-26 10:10:00','LIBRE',NULL,'2026-10-22 08:46:39'),(710,7,7,11,NULL,'2026-10-26 10:30:00','2026-10-26 10:50:00','2026-10-26 10:30:00','LIBRE',NULL,'2026-10-22 08:46:39'),(711,7,7,11,NULL,'2026-10-26 10:50:00','2026-10-26 11:10:00','2026-10-26 10:50:00','LIBRE',NULL,'2026-10-22 08:46:39'),(712,7,7,11,NULL,'2026-10-26 11:10:00','2026-10-26 11:30:00','2026-10-26 11:10:00','LIBRE',NULL,'2026-10-22 08:46:39'),(713,7,7,11,NULL,'2026-10-26 11:30:00','2026-10-26 11:50:00','2026-10-26 11:30:00','LIBRE',NULL,'2026-10-22 08:46:39'),(714,7,7,11,NULL,'2026-10-26 11:50:00','2026-10-26 12:10:00','2026-10-26 11:50:00','LIBRE',NULL,'2026-10-22 08:46:39'),(715,7,7,11,NULL,'2026-10-26 12:10:00','2026-10-26 12:30:00','2026-10-26 12:10:00','LIBRE',NULL,'2026-10-22 08:46:39'),(716,7,7,11,NULL,'2026-11-02 08:30:00','2026-11-02 08:50:00','2026-11-02 08:30:00','LIBRE',NULL,'2026-10-22 08:46:39'),(717,7,7,11,NULL,'2026-11-02 08:50:00','2026-11-02 09:10:00','2026-11-02 08:50:00','LIBRE',NULL,'2026-10-22 08:46:39'),(718,7,7,11,NULL,'2026-11-02 09:10:00','2026-11-02 09:30:00','2026-11-02 09:10:00','LIBRE',NULL,'2026-10-22 08:46:39'),(719,7,7,11,NULL,'2026-11-02 09:30:00','2026-11-02 09:50:00','2026-11-02 09:30:00','LIBRE',NULL,'2026-10-22 08:46:39'),(720,7,7,11,NULL,'2026-11-02 09:50:00','2026-11-02 10:10:00','2026-11-02 09:50:00','LIBRE',NULL,'2026-10-22 08:46:39'),(721,7,7,11,NULL,'2026-11-02 10:10:00','2026-11-02 10:30:00','2026-11-02 10:10:00','LIBRE',NULL,'2026-10-22 08:46:39'),(722,7,7,11,NULL,'2026-11-02 10:30:00','2026-11-02 10:50:00','2026-11-02 10:30:00','LIBRE',NULL,'2026-10-22 08:46:39'),(723,7,7,11,NULL,'2026-11-02 10:50:00','2026-11-02 11:10:00','2026-11-02 10:50:00','LIBRE',NULL,'2026-10-22 08:46:39'),(724,7,7,11,NULL,'2026-11-02 11:10:00','2026-11-02 11:30:00','2026-11-02 11:10:00','LIBRE',NULL,'2026-10-22 08:46:39'),(725,7,7,11,NULL,'2026-11-02 11:30:00','2026-11-02 11:50:00','2026-11-02 11:30:00','LIBRE',NULL,'2026-10-22 08:46:39'),(726,7,7,11,NULL,'2026-11-02 11:50:00','2026-11-02 12:10:00','2026-11-02 11:50:00','LIBRE',NULL,'2026-10-22 08:46:39'),(727,7,7,11,NULL,'2026-11-02 12:10:00','2026-11-02 12:30:00','2026-11-02 12:10:00','LIBRE',NULL,'2026-10-22 08:46:39'),(728,7,7,11,NULL,'2026-11-09 08:30:00','2026-11-09 08:50:00','2026-11-09 08:30:00','LIBRE',NULL,'2026-10-22 08:46:39'),(729,7,7,11,NULL,'2026-11-09 08:50:00','2026-11-09 09:10:00','2026-11-09 08:50:00','LIBRE',NULL,'2026-10-22 08:46:39'),(730,7,7,11,NULL,'2026-11-09 09:10:00','2026-11-09 09:30:00','2026-11-09 09:10:00','LIBRE',NULL,'2026-10-22 08:46:39'),(731,7,7,11,NULL,'2026-11-09 09:30:00','2026-11-09 09:50:00','2026-11-09 09:30:00','LIBRE',NULL,'2026-10-22 08:46:39'),(732,7,7,11,NULL,'2026-11-09 09:50:00','2026-11-09 10:10:00','2026-11-09 09:50:00','LIBRE',NULL,'2026-10-22 08:46:39'),(733,7,7,11,NULL,'2026-11-09 10:10:00','2026-11-09 10:30:00','2026-11-09 10:10:00','LIBRE',NULL,'2026-10-22 08:46:39'),(734,7,7,11,NULL,'2026-11-09 10:30:00','2026-11-09 10:50:00','2026-11-09 10:30:00','LIBRE',NULL,'2026-10-22 08:46:39'),(735,7,7,11,NULL,'2026-11-09 10:50:00','2026-11-09 11:10:00','2026-11-09 10:50:00','LIBRE',NULL,'2026-10-22 08:46:39'),(736,7,7,11,NULL,'2026-11-09 11:10:00','2026-11-09 11:30:00','2026-11-09 11:10:00','LIBRE',NULL,'2026-10-22 08:46:39'),(737,7,7,11,NULL,'2026-11-09 11:30:00','2026-11-09 11:50:00','2026-11-09 11:30:00','LIBRE',NULL,'2026-10-22 08:46:39'),(738,7,7,11,NULL,'2026-11-09 11:50:00','2026-11-09 12:10:00','2026-11-09 11:50:00','LIBRE',NULL,'2026-10-22 08:46:39'),(739,7,7,11,NULL,'2026-11-09 12:10:00','2026-11-09 12:30:00','2026-11-09 12:10:00','LIBRE',NULL,'2026-10-22 08:46:39'),(740,7,7,11,NULL,'2026-11-16 08:30:00','2026-11-16 08:50:00','2026-11-16 08:30:00','LIBRE',NULL,'2026-10-22 08:46:39'),(741,7,7,11,NULL,'2026-11-16 08:50:00','2026-11-16 09:10:00','2026-11-16 08:50:00','LIBRE',NULL,'2026-10-22 08:46:39'),(742,7,7,11,NULL,'2026-11-16 09:10:00','2026-11-16 09:30:00','2026-11-16 09:10:00','LIBRE',NULL,'2026-10-22 08:46:39'),(743,7,7,11,NULL,'2026-11-16 09:30:00','2026-11-16 09:50:00','2026-11-16 09:30:00','LIBRE',NULL,'2026-10-22 08:46:39'),(744,7,7,11,NULL,'2026-11-16 09:50:00','2026-11-16 10:10:00','2026-11-16 09:50:00','LIBRE',NULL,'2026-10-22 08:46:39'),(745,7,7,11,NULL,'2026-11-16 10:10:00','2026-11-16 10:30:00','2026-11-16 10:10:00','LIBRE',NULL,'2026-10-22 08:46:39'),(746,7,7,11,NULL,'2026-11-16 10:30:00','2026-11-16 10:50:00','2026-11-16 10:30:00','LIBRE',NULL,'2026-10-22 08:46:39'),(747,7,7,11,NULL,'2026-11-16 10:50:00','2026-11-16 11:10:00','2026-11-16 10:50:00','LIBRE',NULL,'2026-10-22 08:46:39'),(748,7,7,11,NULL,'2026-11-16 11:10:00','2026-11-16 11:30:00','2026-11-16 11:10:00','LIBRE',NULL,'2026-10-22 08:46:39'),(749,7,7,11,NULL,'2026-11-16 11:30:00','2026-11-16 11:50:00','2026-11-16 11:30:00','LIBRE',NULL,'2026-10-22 08:46:39'),(750,7,7,11,NULL,'2026-11-16 11:50:00','2026-11-16 12:10:00','2026-11-16 11:50:00','LIBRE',NULL,'2026-10-22 08:46:39'),(751,7,7,11,NULL,'2026-11-16 12:10:00','2026-11-16 12:30:00','2026-11-16 12:10:00','LIBRE',NULL,'2026-10-22 08:46:39'),(752,7,7,11,NULL,'2026-11-23 08:30:00','2026-11-23 08:50:00','2026-11-23 08:30:00','LIBRE',NULL,'2026-10-22 08:46:39'),(753,7,7,11,NULL,'2026-11-23 08:50:00','2026-11-23 09:10:00','2026-11-23 08:50:00','LIBRE',NULL,'2026-10-22 08:46:39'),(754,7,7,11,NULL,'2026-11-23 09:10:00','2026-11-23 09:30:00','2026-11-23 09:10:00','LIBRE',NULL,'2026-10-22 08:46:39'),(755,7,7,11,NULL,'2026-11-23 09:30:00','2026-11-23 09:50:00','2026-11-23 09:30:00','LIBRE',NULL,'2026-10-22 08:46:39'),(756,7,7,11,NULL,'2026-11-23 09:50:00','2026-11-23 10:10:00','2026-11-23 09:50:00','LIBRE',NULL,'2026-10-22 08:46:39'),(757,7,7,11,NULL,'2026-11-23 10:10:00','2026-11-23 10:30:00','2026-11-23 10:10:00','LIBRE',NULL,'2026-10-22 08:46:39'),(758,7,7,11,NULL,'2026-11-23 10:30:00','2026-11-23 10:50:00','2026-11-23 10:30:00','LIBRE',NULL,'2026-10-22 08:46:39'),(759,7,7,11,NULL,'2026-11-23 10:50:00','2026-11-23 11:10:00','2026-11-23 10:50:00','LIBRE',NULL,'2026-10-22 08:46:39'),(760,7,7,11,NULL,'2026-11-23 11:10:00','2026-11-23 11:30:00','2026-11-23 11:10:00','LIBRE',NULL,'2026-10-22 08:46:39'),(761,7,7,11,NULL,'2026-11-23 11:30:00','2026-11-23 11:50:00','2026-11-23 11:30:00','LIBRE',NULL,'2026-10-22 08:46:39'),(762,7,7,11,NULL,'2026-11-23 11:50:00','2026-11-23 12:10:00','2026-11-23 11:50:00','LIBRE',NULL,'2026-10-22 08:46:39'),(763,7,7,11,NULL,'2026-11-23 12:10:00','2026-11-23 12:30:00','2026-11-23 12:10:00','LIBRE',NULL,'2026-10-22 08:46:39'),(764,7,7,11,NULL,'2026-11-30 08:30:00','2026-11-30 08:50:00','2026-11-30 08:30:00','LIBRE',NULL,'2026-10-22 08:46:39'),(765,7,7,11,NULL,'2026-11-30 08:50:00','2026-11-30 09:10:00','2026-11-30 08:50:00','LIBRE',NULL,'2026-10-22 08:46:39'),(766,7,7,11,NULL,'2026-11-30 09:10:00','2026-11-30 09:30:00','2026-11-30 09:10:00','LIBRE',NULL,'2026-10-22 08:46:39'),(767,7,7,11,NULL,'2026-11-30 09:30:00','2026-11-30 09:50:00','2026-11-30 09:30:00','LIBRE',NULL,'2026-10-22 08:46:39'),(768,7,7,11,NULL,'2026-11-30 09:50:00','2026-11-30 10:10:00','2026-11-30 09:50:00','LIBRE',NULL,'2026-10-22 08:46:39'),(769,7,7,11,NULL,'2026-11-30 10:10:00','2026-11-30 10:30:00','2026-11-30 10:10:00','LIBRE',NULL,'2026-10-22 08:46:39'),(770,7,7,11,NULL,'2026-11-30 10:30:00','2026-11-30 10:50:00','2026-11-30 10:30:00','LIBRE',NULL,'2026-10-22 08:46:39'),(771,7,7,11,NULL,'2026-11-30 10:50:00','2026-11-30 11:10:00','2026-11-30 10:50:00','LIBRE',NULL,'2026-10-22 08:46:39'),(772,7,7,11,NULL,'2026-11-30 11:10:00','2026-11-30 11:30:00','2026-11-30 11:10:00','LIBRE',NULL,'2026-10-22 08:46:39'),(773,7,7,11,NULL,'2026-11-30 11:30:00','2026-11-30 11:50:00','2026-11-30 11:30:00','LIBRE',NULL,'2026-10-22 08:46:39'),(774,7,7,11,NULL,'2026-11-30 11:50:00','2026-11-30 12:10:00','2026-11-30 11:50:00','LIBRE',NULL,'2026-10-22 08:46:39'),(775,7,7,11,NULL,'2026-11-30 12:10:00','2026-11-30 12:30:00','2026-11-30 12:10:00','LIBRE',NULL,'2026-10-22 08:46:39'),(776,7,7,11,NULL,'2026-12-07 08:30:00','2026-12-07 08:50:00','2026-12-07 08:30:00','LIBRE',NULL,'2026-10-22 08:46:39'),(777,7,7,11,NULL,'2026-12-07 08:50:00','2026-12-07 09:10:00','2026-12-07 08:50:00','LIBRE',NULL,'2026-10-22 08:46:39'),(778,7,7,11,NULL,'2026-12-07 09:10:00','2026-12-07 09:30:00','2026-12-07 09:10:00','LIBRE',NULL,'2026-10-22 08:46:39'),(779,7,7,11,NULL,'2026-12-07 09:30:00','2026-12-07 09:50:00','2026-12-07 09:30:00','LIBRE',NULL,'2026-10-22 08:46:39'),(780,7,7,11,NULL,'2026-12-07 09:50:00','2026-12-07 10:10:00','2026-12-07 09:50:00','LIBRE',NULL,'2026-10-22 08:46:39'),(781,7,7,11,NULL,'2026-12-07 10:10:00','2026-12-07 10:30:00','2026-12-07 10:10:00','LIBRE',NULL,'2026-10-22 08:46:39'),(782,7,7,11,NULL,'2026-12-07 10:30:00','2026-12-07 10:50:00','2026-12-07 10:30:00','LIBRE',NULL,'2026-10-22 08:46:39'),(783,7,7,11,NULL,'2026-12-07 10:50:00','2026-12-07 11:10:00','2026-12-07 10:50:00','LIBRE',NULL,'2026-10-22 08:46:39'),(784,7,7,11,NULL,'2026-12-07 11:10:00','2026-12-07 11:30:00','2026-12-07 11:10:00','LIBRE',NULL,'2026-10-22 08:46:39'),(785,7,7,11,NULL,'2026-12-07 11:30:00','2026-12-07 11:50:00','2026-12-07 11:30:00','LIBRE',NULL,'2026-10-22 08:46:39'),(786,7,7,11,NULL,'2026-12-07 11:50:00','2026-12-07 12:10:00','2026-12-07 11:50:00','LIBRE',NULL,'2026-10-22 08:46:39'),(787,7,7,11,NULL,'2026-12-07 12:10:00','2026-12-07 12:30:00','2026-12-07 12:10:00','LIBRE',NULL,'2026-10-22 08:46:39'),(788,7,7,11,NULL,'2026-12-14 08:30:00','2026-12-14 08:50:00','2026-12-14 08:30:00','LIBRE',NULL,'2026-10-22 08:46:39'),(789,7,7,11,NULL,'2026-12-14 08:50:00','2026-12-14 09:10:00','2026-12-14 08:50:00','LIBRE',NULL,'2026-10-22 08:46:39'),(790,7,7,11,NULL,'2026-12-14 09:10:00','2026-12-14 09:30:00','2026-12-14 09:10:00','LIBRE',NULL,'2026-10-22 08:46:39'),(791,7,7,11,NULL,'2026-12-14 09:30:00','2026-12-14 09:50:00','2026-12-14 09:30:00','LIBRE',NULL,'2026-10-22 08:46:39'),(792,7,7,11,NULL,'2026-12-14 09:50:00','2026-12-14 10:10:00','2026-12-14 09:50:00','LIBRE',NULL,'2026-10-22 08:46:39'),(793,7,7,11,NULL,'2026-12-14 10:10:00','2026-12-14 10:30:00','2026-12-14 10:10:00','LIBRE',NULL,'2026-10-22 08:46:39'),(794,7,7,11,NULL,'2026-12-14 10:30:00','2026-12-14 10:50:00','2026-12-14 10:30:00','LIBRE',NULL,'2026-10-22 08:46:39'),(795,7,7,11,NULL,'2026-12-14 10:50:00','2026-12-14 11:10:00','2026-12-14 10:50:00','LIBRE',NULL,'2026-10-22 08:46:39'),(796,7,7,11,NULL,'2026-12-14 11:10:00','2026-12-14 11:30:00','2026-12-14 11:10:00','LIBRE',NULL,'2026-10-22 08:46:39'),(797,7,7,11,NULL,'2026-12-14 11:30:00','2026-12-14 11:50:00','2026-12-14 11:30:00','LIBRE',NULL,'2026-10-22 08:46:39'),(798,7,7,11,NULL,'2026-12-14 11:50:00','2026-12-14 12:10:00','2026-12-14 11:50:00','LIBRE',NULL,'2026-10-22 08:46:39'),(799,7,7,11,NULL,'2026-12-14 12:10:00','2026-12-14 12:30:00','2026-12-14 12:10:00','LIBRE',NULL,'2026-10-22 08:46:39'),(800,7,7,12,NULL,'2026-10-27 08:30:00','2026-10-27 08:50:00','2026-10-27 08:30:00','LIBRE',NULL,'2026-10-22 08:46:39'),(801,7,7,12,NULL,'2026-10-27 08:50:00','2026-10-27 09:10:00','2026-10-27 08:50:00','LIBRE',NULL,'2026-10-22 08:46:39'),(802,7,7,12,NULL,'2026-10-27 09:10:00','2026-10-27 09:30:00','2026-10-27 09:10:00','LIBRE',NULL,'2026-10-22 08:46:39'),(803,7,7,12,NULL,'2026-10-27 09:30:00','2026-10-27 09:50:00','2026-10-27 09:30:00','LIBRE',NULL,'2026-10-22 08:46:39'),(804,7,7,12,NULL,'2026-10-27 09:50:00','2026-10-27 10:10:00','2026-10-27 09:50:00','LIBRE',NULL,'2026-10-22 08:46:39'),(805,7,7,12,NULL,'2026-10-27 10:10:00','2026-10-27 10:30:00','2026-10-27 10:10:00','LIBRE',NULL,'2026-10-22 08:46:39'),(806,7,7,12,NULL,'2026-10-27 10:30:00','2026-10-27 10:50:00','2026-10-27 10:30:00','LIBRE',NULL,'2026-10-22 08:46:39'),(807,7,7,12,NULL,'2026-10-27 10:50:00','2026-10-27 11:10:00','2026-10-27 10:50:00','LIBRE',NULL,'2026-10-22 08:46:39'),(808,7,7,12,NULL,'2026-10-27 11:10:00','2026-10-27 11:30:00','2026-10-27 11:10:00','LIBRE',NULL,'2026-10-22 08:46:39'),(809,7,7,12,NULL,'2026-10-27 11:30:00','2026-10-27 11:50:00','2026-10-27 11:30:00','LIBRE',NULL,'2026-10-22 08:46:39'),(810,7,7,12,NULL,'2026-10-27 11:50:00','2026-10-27 12:10:00','2026-10-27 11:50:00','LIBRE',NULL,'2026-10-22 08:46:39'),(811,7,7,12,NULL,'2026-10-27 12:10:00','2026-10-27 12:30:00','2026-10-27 12:10:00','LIBRE',NULL,'2026-10-22 08:46:39'),(812,7,7,12,NULL,'2026-11-03 08:30:00','2026-11-03 08:50:00','2026-11-03 08:30:00','LIBRE',NULL,'2026-10-22 08:46:39'),(813,7,7,12,NULL,'2026-11-03 08:50:00','2026-11-03 09:10:00','2026-11-03 08:50:00','LIBRE',NULL,'2026-10-22 08:46:39'),(814,7,7,12,NULL,'2026-11-03 09:10:00','2026-11-03 09:30:00','2026-11-03 09:10:00','LIBRE',NULL,'2026-10-22 08:46:39'),(815,7,7,12,NULL,'2026-11-03 09:30:00','2026-11-03 09:50:00','2026-11-03 09:30:00','LIBRE',NULL,'2026-10-22 08:46:39'),(816,7,7,12,NULL,'2026-11-03 09:50:00','2026-11-03 10:10:00','2026-11-03 09:50:00','LIBRE',NULL,'2026-10-22 08:46:39'),(817,7,7,12,NULL,'2026-11-03 10:10:00','2026-11-03 10:30:00','2026-11-03 10:10:00','LIBRE',NULL,'2026-10-22 08:46:39'),(818,7,7,12,NULL,'2026-11-03 10:30:00','2026-11-03 10:50:00','2026-11-03 10:30:00','LIBRE',NULL,'2026-10-22 08:46:39'),(819,7,7,12,NULL,'2026-11-03 10:50:00','2026-11-03 11:10:00','2026-11-03 10:50:00','LIBRE',NULL,'2026-10-22 08:46:39'),(820,7,7,12,NULL,'2026-11-03 11:10:00','2026-11-03 11:30:00','2026-11-03 11:10:00','LIBRE',NULL,'2026-10-22 08:46:39'),(821,7,7,12,NULL,'2026-11-03 11:30:00','2026-11-03 11:50:00','2026-11-03 11:30:00','LIBRE',NULL,'2026-10-22 08:46:39'),(822,7,7,12,NULL,'2026-11-03 11:50:00','2026-11-03 12:10:00','2026-11-03 11:50:00','LIBRE',NULL,'2026-10-22 08:46:39'),(823,7,7,12,NULL,'2026-11-03 12:10:00','2026-11-03 12:30:00','2026-11-03 12:10:00','LIBRE',NULL,'2026-10-22 08:46:39'),(824,7,7,12,NULL,'2026-11-10 08:30:00','2026-11-10 08:50:00','2026-11-10 08:30:00','LIBRE',NULL,'2026-10-22 08:46:39'),(825,7,7,12,NULL,'2026-11-10 08:50:00','2026-11-10 09:10:00','2026-11-10 08:50:00','LIBRE',NULL,'2026-10-22 08:46:39'),(826,7,7,12,NULL,'2026-11-10 09:10:00','2026-11-10 09:30:00','2026-11-10 09:10:00','LIBRE',NULL,'2026-10-22 08:46:39'),(827,7,7,12,NULL,'2026-11-10 09:30:00','2026-11-10 09:50:00','2026-11-10 09:30:00','LIBRE',NULL,'2026-10-22 08:46:39'),(828,7,7,12,NULL,'2026-11-10 09:50:00','2026-11-10 10:10:00','2026-11-10 09:50:00','LIBRE',NULL,'2026-10-22 08:46:39'),(829,7,7,12,NULL,'2026-11-10 10:10:00','2026-11-10 10:30:00','2026-11-10 10:10:00','LIBRE',NULL,'2026-10-22 08:46:39'),(830,7,7,12,NULL,'2026-11-10 10:30:00','2026-11-10 10:50:00','2026-11-10 10:30:00','LIBRE',NULL,'2026-10-22 08:46:39'),(831,7,7,12,NULL,'2026-11-10 10:50:00','2026-11-10 11:10:00','2026-11-10 10:50:00','LIBRE',NULL,'2026-10-22 08:46:39'),(832,7,7,12,NULL,'2026-11-10 11:10:00','2026-11-10 11:30:00','2026-11-10 11:10:00','LIBRE',NULL,'2026-10-22 08:46:39'),(833,7,7,12,NULL,'2026-11-10 11:30:00','2026-11-10 11:50:00','2026-11-10 11:30:00','LIBRE',NULL,'2026-10-22 08:46:39'),(834,7,7,12,NULL,'2026-11-10 11:50:00','2026-11-10 12:10:00','2026-11-10 11:50:00','LIBRE',NULL,'2026-10-22 08:46:39'),(835,7,7,12,NULL,'2026-11-10 12:10:00','2026-11-10 12:30:00','2026-11-10 12:10:00','LIBRE',NULL,'2026-10-22 08:46:39'),(836,7,7,12,NULL,'2026-11-17 08:30:00','2026-11-17 08:50:00','2026-11-17 08:30:00','LIBRE',NULL,'2026-10-22 08:46:39'),(837,7,7,12,NULL,'2026-11-17 08:50:00','2026-11-17 09:10:00','2026-11-17 08:50:00','LIBRE',NULL,'2026-10-22 08:46:39'),(838,7,7,12,NULL,'2026-11-17 09:10:00','2026-11-17 09:30:00','2026-11-17 09:10:00','LIBRE',NULL,'2026-10-22 08:46:39'),(839,7,7,12,NULL,'2026-11-17 09:30:00','2026-11-17 09:50:00','2026-11-17 09:30:00','LIBRE',NULL,'2026-10-22 08:46:39'),(840,7,7,12,NULL,'2026-11-17 09:50:00','2026-11-17 10:10:00','2026-11-17 09:50:00','LIBRE',NULL,'2026-10-22 08:46:39'),(841,7,7,12,NULL,'2026-11-17 10:10:00','2026-11-17 10:30:00','2026-11-17 10:10:00','LIBRE',NULL,'2026-10-22 08:46:39'),(842,7,7,12,NULL,'2026-11-17 10:30:00','2026-11-17 10:50:00','2026-11-17 10:30:00','LIBRE',NULL,'2026-10-22 08:46:39'),(843,7,7,12,NULL,'2026-11-17 10:50:00','2026-11-17 11:10:00','2026-11-17 10:50:00','LIBRE',NULL,'2026-10-22 08:46:39'),(844,7,7,12,NULL,'2026-11-17 11:10:00','2026-11-17 11:30:00','2026-11-17 11:10:00','LIBRE',NULL,'2026-10-22 08:46:39'),(845,7,7,12,NULL,'2026-11-17 11:30:00','2026-11-17 11:50:00','2026-11-17 11:30:00','LIBRE',NULL,'2026-10-22 08:46:39'),(846,7,7,12,NULL,'2026-11-17 11:50:00','2026-11-17 12:10:00','2026-11-17 11:50:00','LIBRE',NULL,'2026-10-22 08:46:39'),(847,7,7,12,NULL,'2026-11-17 12:10:00','2026-11-17 12:30:00','2026-11-17 12:10:00','LIBRE',NULL,'2026-10-22 08:46:39'),(848,7,7,12,NULL,'2026-11-24 08:30:00','2026-11-24 08:50:00','2026-11-24 08:30:00','LIBRE',NULL,'2026-10-22 08:46:39'),(849,7,7,12,NULL,'2026-11-24 08:50:00','2026-11-24 09:10:00','2026-11-24 08:50:00','LIBRE',NULL,'2026-10-22 08:46:39'),(850,7,7,12,NULL,'2026-11-24 09:10:00','2026-11-24 09:30:00','2026-11-24 09:10:00','LIBRE',NULL,'2026-10-22 08:46:39'),(851,7,7,12,NULL,'2026-11-24 09:30:00','2026-11-24 09:50:00','2026-11-24 09:30:00','LIBRE',NULL,'2026-10-22 08:46:39'),(852,7,7,12,NULL,'2026-11-24 09:50:00','2026-11-24 10:10:00','2026-11-24 09:50:00','LIBRE',NULL,'2026-10-22 08:46:39'),(853,7,7,12,NULL,'2026-11-24 10:10:00','2026-11-24 10:30:00','2026-11-24 10:10:00','LIBRE',NULL,'2026-10-22 08:46:39'),(854,7,7,12,NULL,'2026-11-24 10:30:00','2026-11-24 10:50:00','2026-11-24 10:30:00','LIBRE',NULL,'2026-10-22 08:46:39'),(855,7,7,12,NULL,'2026-11-24 10:50:00','2026-11-24 11:10:00','2026-11-24 10:50:00','LIBRE',NULL,'2026-10-22 08:46:39'),(856,7,7,12,NULL,'2026-11-24 11:10:00','2026-11-24 11:30:00','2026-11-24 11:10:00','LIBRE',NULL,'2026-10-22 08:46:39'),(857,7,7,12,NULL,'2026-11-24 11:30:00','2026-11-24 11:50:00','2026-11-24 11:30:00','LIBRE',NULL,'2026-10-22 08:46:39'),(858,7,7,12,NULL,'2026-11-24 11:50:00','2026-11-24 12:10:00','2026-11-24 11:50:00','LIBRE',NULL,'2026-10-22 08:46:39'),(859,7,7,12,NULL,'2026-11-24 12:10:00','2026-11-24 12:30:00','2026-11-24 12:10:00','LIBRE',NULL,'2026-10-22 08:46:39'),(860,7,7,12,NULL,'2026-12-01 08:30:00','2026-12-01 08:50:00','2026-12-01 08:30:00','LIBRE',NULL,'2026-10-22 08:46:39'),(861,7,7,12,NULL,'2026-12-01 08:50:00','2026-12-01 09:10:00','2026-12-01 08:50:00','LIBRE',NULL,'2026-10-22 08:46:39'),(862,7,7,12,NULL,'2026-12-01 09:10:00','2026-12-01 09:30:00','2026-12-01 09:10:00','LIBRE',NULL,'2026-10-22 08:46:39'),(863,7,7,12,NULL,'2026-12-01 09:30:00','2026-12-01 09:50:00','2026-12-01 09:30:00','LIBRE',NULL,'2026-10-22 08:46:39'),(864,7,7,12,NULL,'2026-12-01 09:50:00','2026-12-01 10:10:00','2026-12-01 09:50:00','LIBRE',NULL,'2026-10-22 08:46:39'),(865,7,7,12,NULL,'2026-12-01 10:10:00','2026-12-01 10:30:00','2026-12-01 10:10:00','LIBRE',NULL,'2026-10-22 08:46:39'),(866,7,7,12,NULL,'2026-12-01 10:30:00','2026-12-01 10:50:00','2026-12-01 10:30:00','LIBRE',NULL,'2026-10-22 08:46:39'),(867,7,7,12,NULL,'2026-12-01 10:50:00','2026-12-01 11:10:00','2026-12-01 10:50:00','LIBRE',NULL,'2026-10-22 08:46:39'),(868,7,7,12,NULL,'2026-12-01 11:10:00','2026-12-01 11:30:00','2026-12-01 11:10:00','LIBRE',NULL,'2026-10-22 08:46:39'),(869,7,7,12,NULL,'2026-12-01 11:30:00','2026-12-01 11:50:00','2026-12-01 11:30:00','LIBRE',NULL,'2026-10-22 08:46:39'),(870,7,7,12,NULL,'2026-12-01 11:50:00','2026-12-01 12:10:00','2026-12-01 11:50:00','LIBRE',NULL,'2026-10-22 08:46:39'),(871,7,7,12,NULL,'2026-12-01 12:10:00','2026-12-01 12:30:00','2026-12-01 12:10:00','LIBRE',NULL,'2026-10-22 08:46:39'),(872,7,7,12,NULL,'2026-12-08 08:30:00','2026-12-08 08:50:00','2026-12-08 08:30:00','LIBRE',NULL,'2026-10-22 08:46:39'),(873,7,7,12,NULL,'2026-12-08 08:50:00','2026-12-08 09:10:00','2026-12-08 08:50:00','LIBRE',NULL,'2026-10-22 08:46:39'),(874,7,7,12,NULL,'2026-12-08 09:10:00','2026-12-08 09:30:00','2026-12-08 09:10:00','LIBRE',NULL,'2026-10-22 08:46:39'),(875,7,7,12,NULL,'2026-12-08 09:30:00','2026-12-08 09:50:00','2026-12-08 09:30:00','LIBRE',NULL,'2026-10-22 08:46:39'),(876,7,7,12,NULL,'2026-12-08 09:50:00','2026-12-08 10:10:00','2026-12-08 09:50:00','LIBRE',NULL,'2026-10-22 08:46:39'),(877,7,7,12,NULL,'2026-12-08 10:10:00','2026-12-08 10:30:00','2026-12-08 10:10:00','LIBRE',NULL,'2026-10-22 08:46:39'),(878,7,7,12,NULL,'2026-12-08 10:30:00','2026-12-08 10:50:00','2026-12-08 10:30:00','LIBRE',NULL,'2026-10-22 08:46:39'),(879,7,7,12,NULL,'2026-12-08 10:50:00','2026-12-08 11:10:00','2026-12-08 10:50:00','LIBRE',NULL,'2026-10-22 08:46:39'),(880,7,7,12,NULL,'2026-12-08 11:10:00','2026-12-08 11:30:00','2026-12-08 11:10:00','LIBRE',NULL,'2026-10-22 08:46:39'),(881,7,7,12,NULL,'2026-12-08 11:30:00','2026-12-08 11:50:00','2026-12-08 11:30:00','LIBRE',NULL,'2026-10-22 08:46:39'),(882,7,7,12,NULL,'2026-12-08 11:50:00','2026-12-08 12:10:00','2026-12-08 11:50:00','LIBRE',NULL,'2026-10-22 08:46:39'),(883,7,7,12,NULL,'2026-12-08 12:10:00','2026-12-08 12:30:00','2026-12-08 12:10:00','LIBRE',NULL,'2026-10-22 08:46:39'),(884,7,7,12,NULL,'2026-12-15 08:30:00','2026-12-15 08:50:00','2026-12-15 08:30:00','LIBRE',NULL,'2026-10-22 08:46:39'),(885,7,7,12,NULL,'2026-12-15 08:50:00','2026-12-15 09:10:00','2026-12-15 08:50:00','LIBRE',NULL,'2026-10-22 08:46:39'),(886,7,7,12,NULL,'2026-12-15 09:10:00','2026-12-15 09:30:00','2026-12-15 09:10:00','LIBRE',NULL,'2026-10-22 08:46:39'),(887,7,7,12,NULL,'2026-12-15 09:30:00','2026-12-15 09:50:00','2026-12-15 09:30:00','LIBRE',NULL,'2026-10-22 08:46:39'),(888,7,7,12,NULL,'2026-12-15 09:50:00','2026-12-15 10:10:00','2026-12-15 09:50:00','LIBRE',NULL,'2026-10-22 08:46:39'),(889,7,7,12,NULL,'2026-12-15 10:10:00','2026-12-15 10:30:00','2026-12-15 10:10:00','LIBRE',NULL,'2026-10-22 08:46:39'),(890,7,7,12,NULL,'2026-12-15 10:30:00','2026-12-15 10:50:00','2026-12-15 10:30:00','LIBRE',NULL,'2026-10-22 08:46:39'),(891,7,7,12,NULL,'2026-12-15 10:50:00','2026-12-15 11:10:00','2026-12-15 10:50:00','LIBRE',NULL,'2026-10-22 08:46:39'),(892,7,7,12,NULL,'2026-12-15 11:10:00','2026-12-15 11:30:00','2026-12-15 11:10:00','LIBRE',NULL,'2026-10-22 08:46:39'),(893,7,7,12,NULL,'2026-12-15 11:30:00','2026-12-15 11:50:00','2026-12-15 11:30:00','LIBRE',NULL,'2026-10-22 08:46:39'),(894,7,7,12,NULL,'2026-12-15 11:50:00','2026-12-15 12:10:00','2026-12-15 11:50:00','LIBRE',NULL,'2026-10-22 08:46:39'),(895,7,7,12,NULL,'2026-12-15 12:10:00','2026-12-15 12:30:00','2026-12-15 12:10:00','LIBRE',NULL,'2026-10-22 08:46:39'),(896,1,1,2,NULL,'2026-12-16 08:00:00','2026-12-16 08:30:00','2026-12-16 08:00:00','LIBRE',NULL,'2026-10-22 08:52:15'),(897,1,1,2,NULL,'2026-12-16 08:30:00','2026-12-16 09:00:00','2026-12-16 08:30:00','LIBRE',NULL,'2026-10-22 08:52:15'),(898,1,1,2,NULL,'2026-12-16 09:00:00','2026-12-16 09:30:00','2026-12-16 09:00:00','LIBRE',NULL,'2026-10-22 08:52:15'),(899,1,1,2,NULL,'2026-12-16 09:30:00','2026-12-16 10:00:00','2026-12-16 09:30:00','LIBRE',NULL,'2026-10-22 08:52:15'),(900,1,1,2,NULL,'2026-12-16 10:00:00','2026-12-16 10:30:00','2026-12-16 10:00:00','LIBRE',NULL,'2026-10-22 08:52:15'),(901,1,1,2,NULL,'2026-12-16 10:30:00','2026-12-16 11:00:00','2026-12-16 10:30:00','LIBRE',NULL,'2026-10-22 08:52:15'),(902,1,1,2,NULL,'2026-12-16 11:00:00','2026-12-16 11:30:00','2026-12-16 11:00:00','LIBRE',NULL,'2026-10-22 08:52:15'),(903,1,1,2,NULL,'2026-12-16 11:30:00','2026-12-16 12:00:00','2026-12-16 11:30:00','LIBRE',NULL,'2026-10-22 08:52:15'),(904,5,5,8,NULL,'2026-12-16 08:00:00','2026-12-16 08:20:00','2026-12-16 08:00:00','LIBRE',NULL,'2026-10-22 08:52:15'),(905,5,5,8,NULL,'2026-12-16 08:20:00','2026-12-16 08:40:00','2026-12-16 08:20:00','LIBRE',NULL,'2026-10-22 08:52:15'),(906,5,5,8,NULL,'2026-12-16 08:40:00','2026-12-16 09:00:00','2026-12-16 08:40:00','LIBRE',NULL,'2026-10-22 08:52:15'),(907,5,5,8,NULL,'2026-12-16 09:00:00','2026-12-16 09:20:00','2026-12-16 09:00:00','LIBRE',NULL,'2026-10-22 08:52:15'),(908,5,5,8,NULL,'2026-12-16 09:20:00','2026-12-16 09:40:00','2026-12-16 09:20:00','LIBRE',NULL,'2026-10-22 08:52:15'),(909,5,5,8,NULL,'2026-12-16 09:40:00','2026-12-16 10:00:00','2026-12-16 09:40:00','LIBRE',NULL,'2026-10-22 08:52:15'),(910,5,5,8,NULL,'2026-12-16 10:00:00','2026-12-16 10:20:00','2026-12-16 10:00:00','LIBRE',NULL,'2026-10-22 08:52:15'),(911,5,5,8,NULL,'2026-12-16 10:20:00','2026-12-16 10:40:00','2026-12-16 10:20:00','LIBRE',NULL,'2026-10-22 08:52:15'),(912,5,5,8,NULL,'2026-12-16 10:40:00','2026-12-16 11:00:00','2026-12-16 10:40:00','LIBRE',NULL,'2026-10-22 08:52:15');
/*!40000 ALTER TABLE `creneau` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `dossier_patient`
--

DROP TABLE IF EXISTS `dossier_patient`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `dossier_patient` (
  `id` int(10) unsigned NOT NULL AUTO_INCREMENT,
  `numero_dossier` varchar(20) DEFAULT NULL COMMENT 'SS-000123-6, attribué juste après insertion, puis immuable (trigger)',
  `patient_id` int(10) unsigned NOT NULL,
  `statut` enum('PROVISOIRE','VALIDE','FUSIONNE','ARCHIVE') NOT NULL DEFAULT 'PROVISOIRE',
  `origine` enum('ACCUEIL','MEDECIN') NOT NULL DEFAULT 'ACCUEIL',
  `identite_verifiee_le` datetime DEFAULT NULL,
  `identite_verifiee_par` int(10) unsigned DEFAULT NULL COMMENT 'Compte ayant vu la pièce d''identité',
  `fusionne_vers_id` int(10) unsigned DEFAULT NULL,
  `cree_le` datetime NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_dossier_patient` (`patient_id`),
  UNIQUE KEY `uk_dossier_numero` (`numero_dossier`),
  KEY `fk_dossier_verif` (`identite_verifiee_par`),
  KEY `fk_dossier_fusion` (`fusionne_vers_id`),
  KEY `idx_dossier_statut` (`statut`),
  CONSTRAINT `fk_dossier_fusion` FOREIGN KEY (`fusionne_vers_id`) REFERENCES `dossier_patient` (`id`),
  CONSTRAINT `fk_dossier_patient` FOREIGN KEY (`patient_id`) REFERENCES `patient` (`id`),
  CONSTRAINT `fk_dossier_verif` FOREIGN KEY (`identite_verifiee_par`) REFERENCES `compte_utilisateur` (`id`),
  CONSTRAINT `ck_dossier_valide` CHECK (`statut` <> 'VALIDE' or `identite_verifiee_le` is not null),
  CONSTRAINT `ck_dossier_fusion` CHECK (`statut` = 'FUSIONNE' = (`fusionne_vers_id` is not null))
) ENGINE=InnoDB AUTO_INCREMENT=25 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `dossier_patient`
--

LOCK TABLES `dossier_patient` WRITE;
/*!40000 ALTER TABLE `dossier_patient` DISABLE KEYS */;
INSERT INTO `dossier_patient` VALUES (1,'SS-000001-8',1,'VALIDE','ACCUEIL','2026-10-15 13:06:13',8,NULL,'2026-10-15 13:06:13'),(2,'SS-000002-6',2,'VALIDE','ACCUEIL','2026-10-15 13:06:13',8,NULL,'2026-10-15 13:06:13'),(3,'SS-000003-4',3,'VALIDE','ACCUEIL','2026-10-15 13:06:13',8,NULL,'2026-10-15 13:06:13'),(4,'SS-000004-2',4,'VALIDE','ACCUEIL','2026-10-19 08:25:32',8,NULL,'2026-10-19 08:25:32'),(5,'SS-000005-9',5,'VALIDE','ACCUEIL','2026-10-20 08:22:26',8,NULL,'2026-10-20 08:22:26'),(6,'SS-000006-7',6,'VALIDE','ACCUEIL','2026-10-20 08:22:26',8,NULL,'2026-10-20 08:22:26'),(7,'SS-000007-5',7,'VALIDE','ACCUEIL','2026-10-20 08:22:26',8,NULL,'2026-10-20 08:22:26'),(8,'SS-000008-3',8,'VALIDE','ACCUEIL','2026-10-20 08:22:26',8,NULL,'2026-10-20 08:22:26'),(9,'SS-000009-1',9,'VALIDE','ACCUEIL','2026-10-20 08:22:26',8,NULL,'2026-10-20 08:22:26'),(10,'SS-000010-9',10,'VALIDE','ACCUEIL','2026-10-20 08:22:26',8,NULL,'2026-10-20 08:22:26'),(11,'SS-000011-7',11,'VALIDE','ACCUEIL','2026-10-20 08:22:26',8,NULL,'2026-10-20 08:22:26'),(12,'SS-000012-5',12,'VALIDE','ACCUEIL','2026-10-20 08:22:26',8,NULL,'2026-10-20 08:22:26'),(13,'SS-000013-3',13,'VALIDE','ACCUEIL','2026-10-20 08:22:26',8,NULL,'2026-10-20 08:22:26'),(14,'SS-000014-1',14,'VALIDE','ACCUEIL','2026-10-20 08:22:26',8,NULL,'2026-10-20 08:22:26'),(15,'SS-000015-8',15,'VALIDE','ACCUEIL','2026-10-20 08:22:26',8,NULL,'2026-10-20 08:22:26'),(16,'SS-000016-6',16,'VALIDE','ACCUEIL','2026-10-20 08:22:26',8,NULL,'2026-10-20 08:22:26'),(17,'SS-000017-4',17,'VALIDE','ACCUEIL','2026-10-20 08:22:26',8,NULL,'2026-10-20 08:22:26'),(18,'SS-000018-2',18,'VALIDE','ACCUEIL','2026-10-20 08:22:26',8,NULL,'2026-10-20 08:22:26'),(19,'SS-000019-0',19,'VALIDE','ACCUEIL','2026-10-20 08:22:26',8,NULL,'2026-10-20 08:22:26'),(20,'SS-000020-8',20,'VALIDE','ACCUEIL','2026-10-20 08:22:26',8,NULL,'2026-10-20 08:22:26'),(21,'SS-000021-6',21,'VALIDE','ACCUEIL','2026-10-20 08:22:26',8,NULL,'2026-10-20 08:22:26'),(22,'SS-000022-4',22,'VALIDE','ACCUEIL','2026-10-20 08:22:26',8,NULL,'2026-10-20 08:22:26'),(23,'SS-000023-2',23,'VALIDE','ACCUEIL','2026-10-20 08:22:26',8,NULL,'2026-10-20 08:22:26'),(24,'SS-000024-0',24,'VALIDE','ACCUEIL','2026-10-20 08:22:26',8,NULL,'2026-10-20 08:22:26');
/*!40000 ALTER TABLE `dossier_patient` ENABLE KEYS */;
UNLOCK TABLES;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_general_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'NO_ZERO_IN_DATE,NO_ZERO_DATE,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
/*!50003 CREATE*/ /*!50017 DEFINER=`root`@`localhost`*/ /*!50003 TRIGGER trg_dossier_numero_immuable BEFORE UPDATE ON dossier_patient
FOR EACH ROW
BEGIN
    IF OLD.numero_dossier IS NOT NULL AND NOT (NEW.numero_dossier <=> OLD.numero_dossier) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Le numero de dossier est immuable';
    END IF;
END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;

--
-- Table structure for table `doublon_suspect`
--

DROP TABLE IF EXISTS `doublon_suspect`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `doublon_suspect` (
  `id` int(10) unsigned NOT NULL AUTO_INCREMENT,
  `dossier_id` int(10) unsigned NOT NULL COMMENT 'Dossier récent',
  `dossier_similaire_id` int(10) unsigned NOT NULL COMMENT 'Dossier existant qui lui ressemble',
  `critere` varchar(100) NOT NULL COMMENT 'Ex. NOM+PRENOM+DATE_NAISSANCE',
  `statut` enum('A_TRAITER','FUSIONNE','ECARTE') NOT NULL DEFAULT 'A_TRAITER',
  `traite_par` int(10) unsigned DEFAULT NULL,
  `traite_le` datetime DEFAULT NULL,
  `cree_le` datetime NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_doublon` (`dossier_id`,`dossier_similaire_id`),
  KEY `fk_doublon_d2` (`dossier_similaire_id`),
  KEY `fk_doublon_par` (`traite_par`),
  KEY `idx_doublon_statut` (`statut`),
  CONSTRAINT `fk_doublon_d1` FOREIGN KEY (`dossier_id`) REFERENCES `dossier_patient` (`id`),
  CONSTRAINT `fk_doublon_d2` FOREIGN KEY (`dossier_similaire_id`) REFERENCES `dossier_patient` (`id`),
  CONSTRAINT `fk_doublon_par` FOREIGN KEY (`traite_par`) REFERENCES `compte_utilisateur` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `doublon_suspect`
--

LOCK TABLES `doublon_suspect` WRITE;
/*!40000 ALTER TABLE `doublon_suspect` DISABLE KEYS */;
/*!40000 ALTER TABLE `doublon_suspect` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `etablissement`
--

DROP TABLE IF EXISTS `etablissement`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `etablissement` (
  `id` int(10) unsigned NOT NULL AUTO_INCREMENT,
  `code` varchar(20) NOT NULL,
  `nom` varchar(150) NOT NULL,
  `ville` varchar(80) NOT NULL,
  `adresse` varchar(255) DEFAULT NULL,
  `telephone` varchar(20) DEFAULT NULL,
  `actif` tinyint(1) NOT NULL DEFAULT 1,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_etablissement_code` (`code`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `etablissement`
--

LOCK TABLES `etablissement` WRITE;
/*!40000 ALTER TABLE `etablissement` DISABLE KEYS */;
INSERT INTO `etablissement` VALUES (1,'HSJD','Hôpital Saint Jean de Dieu','Thiès','Route de Dakar, Thiès','+221339511234',1),(2,'HMT','Hôpital de Base Militaire de Thiès','Thiès','Camp militaire, Thiès','+221339521234',1);
/*!40000 ALTER TABLE `etablissement` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `indisponibilite`
--

DROP TABLE IF EXISTS `indisponibilite`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `indisponibilite` (
  `id` int(10) unsigned NOT NULL AUTO_INCREMENT,
  `medecin_id` int(10) unsigned NOT NULL,
  `debut` datetime NOT NULL,
  `fin` datetime NOT NULL,
  `type` enum('CONGE','MISSION','FORMATION','MALADIE','URGENCE','AUTRE') NOT NULL,
  `motif` varchar(255) DEFAULT NULL COMMENT 'Interne, jamais envoyé au patient',
  `annulee_le` datetime DEFAULT NULL,
  `cree_par` int(10) unsigned NOT NULL,
  `cree_le` datetime NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  KEY `fk_indispo_compte` (`cree_par`),
  KEY `idx_indispo` (`medecin_id`,`debut`,`fin`),
  CONSTRAINT `fk_indispo_compte` FOREIGN KEY (`cree_par`) REFERENCES `compte_utilisateur` (`id`),
  CONSTRAINT `fk_indispo_medecin` FOREIGN KEY (`medecin_id`) REFERENCES `medecin` (`id`),
  CONSTRAINT `ck_indispo` CHECK (`fin` > `debut`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `indisponibilite`
--

LOCK TABLES `indisponibilite` WRITE;
/*!40000 ALTER TABLE `indisponibilite` DISABLE KEYS */;
/*!40000 ALTER TABLE `indisponibilite` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `journal_audit`
--

DROP TABLE IF EXISTS `journal_audit`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `journal_audit` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `horodatage` datetime(3) NOT NULL DEFAULT current_timestamp(3),
  `compte_id` int(10) unsigned DEFAULT NULL,
  `role_code` varchar(20) DEFAULT NULL,
  `action` varchar(60) NOT NULL COMMENT 'CONNEXION, LECTURE_DOSSIER_MEDICAL, RESERVATION…',
  `entite` varchar(40) DEFAULT NULL,
  `entite_id` varchar(40) DEFAULT NULL,
  `resultat` enum('SUCCES','REFUS','ECHEC') NOT NULL,
  `details` varchar(500) DEFAULT NULL COMMENT 'Jamais de donnée médicale ni de secret',
  `poste` varchar(100) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_audit_date` (`horodatage`),
  KEY `idx_audit_compte` (`compte_id`,`horodatage`),
  KEY `idx_audit_entite` (`entite`,`entite_id`)
) ENGINE=InnoDB AUTO_INCREMENT=269 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `journal_audit`
--

LOCK TABLES `journal_audit` WRITE;
/*!40000 ALTER TABLE `journal_audit` DISABLE KEYS */;
INSERT INTO `journal_audit` VALUES (1,'2026-10-15 13:08:22.739',1,'ADMIN','CONNEXION','compte_utilisateur','1','SUCCES',NULL,'DESKTOP-UDHV5AM'),(2,'2026-10-15 13:14:57.750',1,'ADMIN','DECONNEXION','compte_utilisateur','1','SUCCES',NULL,'DESKTOP-UDHV5AM'),(3,'2026-10-15 13:15:53.768',8,'ACCUEIL','CONNEXION','compte_utilisateur','8','ECHEC',NULL,'DESKTOP-UDHV5AM'),(4,'2026-10-15 13:16:19.413',8,'ACCUEIL','CONNEXION','compte_utilisateur','8','SUCCES',NULL,'DESKTOP-UDHV5AM'),(5,'2026-10-15 13:19:17.355',8,'ACCUEIL','DECONNEXION','compte_utilisateur','8','SUCCES',NULL,'DESKTOP-UDHV5AM'),(6,'2026-10-15 13:19:44.410',1,'ADMIN','CONNEXION','compte_utilisateur','1','SUCCES',NULL,'DESKTOP-UDHV5AM'),(7,'2026-10-15 13:21:41.369',1,'ADMIN','CONSULTATION_AUDIT','journal_audit',NULL,'SUCCES','2026-10-08 -> 2026-10-15','DESKTOP-UDHV5AM'),(8,'2026-10-15 13:22:00.343',1,'ADMIN','DECONNEXION','compte_utilisateur','1','SUCCES',NULL,'DESKTOP-UDHV5AM'),(9,'2026-10-15 13:22:33.235',2,'MEDECIN','CONNEXION','compte_utilisateur','2','SUCCES',NULL,'DESKTOP-UDHV5AM'),(10,'2026-10-15 13:48:09.156',2,'MEDECIN','DECONNEXION','compte_utilisateur','2','SUCCES',NULL,'DESKTOP-UDHV5AM'),(11,'2026-10-15 15:05:57.350',1,'ADMIN','CONNEXION','compte_utilisateur','1','SUCCES',NULL,'DESKTOP-UDHV5AM'),(12,'2026-10-15 15:10:42.689',1,'ADMIN','DECONNEXION','compte_utilisateur','1','SUCCES',NULL,'DESKTOP-UDHV5AM'),(13,'2026-10-15 15:11:19.058',8,'ACCUEIL','CONNEXION','compte_utilisateur','8','SUCCES',NULL,'DESKTOP-UDHV5AM'),(14,'2026-10-15 15:53:03.195',8,'ACCUEIL','DECONNEXION','compte_utilisateur','8','SUCCES',NULL,'DESKTOP-UDHV5AM'),(15,'2026-10-15 15:53:36.583',2,'MEDECIN','CONNEXION','compte_utilisateur','2','SUCCES',NULL,'DESKTOP-UDHV5AM'),(16,'2026-10-15 15:53:58.703',2,'MEDECIN','DECONNEXION','compte_utilisateur','2','SUCCES',NULL,'DESKTOP-UDHV5AM'),(17,'2026-10-15 15:54:15.328',1,'ADMIN','CONNEXION','compte_utilisateur','1','SUCCES',NULL,'DESKTOP-UDHV5AM'),(18,'2026-10-15 15:58:26.788',1,'ADMIN','DECONNEXION','compte_utilisateur','1','SUCCES',NULL,'DESKTOP-UDHV5AM'),(19,'2026-10-15 15:59:11.805',8,'ACCUEIL','CONNEXION','compte_utilisateur','8','SUCCES',NULL,'DESKTOP-UDHV5AM'),(20,'2026-10-15 16:02:22.144',8,'ACCUEIL','DECONNEXION','compte_utilisateur','8','SUCCES',NULL,'DESKTOP-UDHV5AM'),(21,'2026-10-15 16:02:42.976',2,'MEDECIN','CONNEXION','compte_utilisateur','2','ECHEC',NULL,'DESKTOP-UDHV5AM'),(22,'2026-10-15 16:02:57.143',2,'MEDECIN','CONNEXION','compte_utilisateur','2','SUCCES',NULL,'DESKTOP-UDHV5AM'),(23,'2026-10-15 16:04:35.946',2,'MEDECIN','DECONNEXION','compte_utilisateur','2','SUCCES',NULL,'DESKTOP-UDHV5AM'),(24,'2026-10-15 16:05:07.892',8,'ACCUEIL','CONNEXION','compte_utilisateur','8','ECHEC',NULL,'DESKTOP-UDHV5AM'),(25,'2026-10-15 16:05:23.583',8,'ACCUEIL','CONNEXION','compte_utilisateur','8','ECHEC',NULL,'DESKTOP-UDHV5AM'),(26,'2026-10-15 16:05:27.061',8,'ACCUEIL','CONNEXION','compte_utilisateur','8','SUCCES',NULL,'DESKTOP-UDHV5AM'),(27,'2026-10-15 16:05:34.747',8,'ACCUEIL','DECONNEXION','compte_utilisateur','8','SUCCES',NULL,'DESKTOP-UDHV5AM'),(28,'2026-10-15 16:06:39.556',1,'ADMIN','CONNEXION','compte_utilisateur','1','SUCCES',NULL,'DESKTOP-UDHV5AM'),(29,'2026-10-15 16:11:28.141',1,'ADMIN','DECONNEXION','compte_utilisateur','1','SUCCES',NULL,'DESKTOP-UDHV5AM'),(30,'2026-10-15 16:31:20.480',8,'ACCUEIL','CONNEXION','compte_utilisateur','8','SUCCES',NULL,'DESKTOP-UDHV5AM'),(31,'2026-10-15 16:31:28.628',8,'ACCUEIL','DECONNEXION','compte_utilisateur','8','SUCCES',NULL,'DESKTOP-UDHV5AM'),(32,'2026-10-15 16:31:28.980',2,'MEDECIN','CONNEXION','compte_utilisateur','2','SUCCES',NULL,'DESKTOP-UDHV5AM'),(33,'2026-10-15 16:31:32.771',2,'MEDECIN','DECONNEXION','compte_utilisateur','2','SUCCES',NULL,'DESKTOP-UDHV5AM'),(34,'2026-10-15 16:31:33.121',1,'ADMIN','CONNEXION','compte_utilisateur','1','SUCCES',NULL,'DESKTOP-UDHV5AM'),(35,'2026-10-15 16:31:44.307',1,'ADMIN','DECONNEXION','compte_utilisateur','1','SUCCES',NULL,'DESKTOP-UDHV5AM'),(36,'2026-10-15 16:32:10.509',8,'ACCUEIL','CONNEXION','compte_utilisateur','8','SUCCES',NULL,'DESKTOP-UDHV5AM'),(37,'2026-10-15 16:32:18.918',8,'ACCUEIL','DECONNEXION','compte_utilisateur','8','SUCCES',NULL,'DESKTOP-UDHV5AM'),(38,'2026-10-15 16:32:19.276',2,'MEDECIN','CONNEXION','compte_utilisateur','2','SUCCES',NULL,'DESKTOP-UDHV5AM'),(39,'2026-10-15 16:32:23.045',2,'MEDECIN','DECONNEXION','compte_utilisateur','2','SUCCES',NULL,'DESKTOP-UDHV5AM'),(40,'2026-10-15 16:32:23.424',1,'ADMIN','CONNEXION','compte_utilisateur','1','SUCCES',NULL,'DESKTOP-UDHV5AM'),(41,'2026-10-15 16:32:34.757',1,'ADMIN','DECONNEXION','compte_utilisateur','1','SUCCES',NULL,'DESKTOP-UDHV5AM'),(42,'2026-10-15 16:35:23.934',8,'ACCUEIL','CONNEXION','compte_utilisateur','8','SUCCES',NULL,'DESKTOP-UDHV5AM'),(43,'2026-10-15 16:35:32.119',8,'ACCUEIL','DECONNEXION','compte_utilisateur','8','SUCCES',NULL,'DESKTOP-UDHV5AM'),(44,'2026-10-15 16:35:32.474',2,'MEDECIN','CONNEXION','compte_utilisateur','2','SUCCES',NULL,'DESKTOP-UDHV5AM'),(45,'2026-10-15 16:35:36.262',2,'MEDECIN','DECONNEXION','compte_utilisateur','2','SUCCES',NULL,'DESKTOP-UDHV5AM'),(46,'2026-10-15 16:35:36.615',1,'ADMIN','CONNEXION','compte_utilisateur','1','SUCCES',NULL,'DESKTOP-UDHV5AM'),(47,'2026-10-15 16:35:47.958',1,'ADMIN','DECONNEXION','compte_utilisateur','1','SUCCES',NULL,'DESKTOP-UDHV5AM'),(48,'2026-10-15 16:39:27.915',1,'ADMIN','CONNEXION','compte_utilisateur','1','SUCCES',NULL,'DESKTOP-UDHV5AM'),(49,'2026-10-15 16:40:02.347',1,'ADMIN','CONSULTATION_AUDIT','journal_audit',NULL,'SUCCES','2026-10-08 -> 2026-10-15','DESKTOP-UDHV5AM'),(50,'2026-10-15 16:40:15.914',1,'ADMIN','DECONNEXION','compte_utilisateur','1','SUCCES',NULL,'DESKTOP-UDHV5AM'),(51,'2026-10-15 16:40:35.115',8,'ACCUEIL','CONNEXION','compte_utilisateur','8','SUCCES',NULL,'DESKTOP-UDHV5AM'),(52,'2026-10-15 16:41:52.006',8,'ACCUEIL','DECONNEXION','compte_utilisateur','8','SUCCES',NULL,'DESKTOP-UDHV5AM'),(53,'2026-10-15 16:42:13.480',2,'MEDECIN','CONNEXION','compte_utilisateur','2','SUCCES',NULL,'DESKTOP-UDHV5AM'),(54,'2026-10-15 16:43:17.343',2,'MEDECIN','DECONNEXION','compte_utilisateur','2','SUCCES',NULL,'DESKTOP-UDHV5AM'),(55,'2026-10-17 18:21:56.689',1,'ADMIN','CONNEXION','compte_utilisateur','1','SUCCES',NULL,'DESKTOP-UDHV5AM'),(56,'2026-10-17 18:28:25.946',1,'ADMIN','CONSULTATION_AUDIT','journal_audit',NULL,'SUCCES','2026-10-10 -> 2026-10-17','DESKTOP-UDHV5AM'),(57,'2026-10-17 18:30:01.477',1,'ADMIN','DECONNEXION','compte_utilisateur','1','SUCCES',NULL,'DESKTOP-UDHV5AM'),(58,'2026-10-17 18:30:29.071',8,'ACCUEIL','CONNEXION','compte_utilisateur','8','SUCCES',NULL,'DESKTOP-UDHV5AM'),(59,'2026-10-17 18:46:50.905',8,'ACCUEIL','DECONNEXION','compte_utilisateur','8','SUCCES',NULL,'DESKTOP-UDHV5AM'),(60,'2026-10-17 18:52:37.553',1,'ADMIN','CONNEXION','compte_utilisateur','1','SUCCES',NULL,'DESKTOP-UDHV5AM'),(61,'2026-10-17 18:52:40.528',1,'ADMIN','CONSULTATION_AUDIT','journal_audit',NULL,'SUCCES','2026-10-10 -> 2026-10-17','DESKTOP-UDHV5AM'),(62,'2026-10-17 18:53:38.054',1,'ADMIN','CONSULTATION_AUDIT','journal_audit',NULL,'SUCCES','2026-10-10 -> 2026-10-17','DESKTOP-UDHV5AM'),(63,'2026-10-17 18:53:40.203',1,'ADMIN','CONSULTATION_AUDIT','journal_audit',NULL,'SUCCES','2026-10-10 -> 2026-10-17','DESKTOP-UDHV5AM'),(64,'2026-10-17 18:53:49.735',1,'ADMIN','CONSULTATION_AUDIT','journal_audit',NULL,'SUCCES','2026-10-10 -> 2026-10-17','DESKTOP-UDHV5AM'),(65,'2026-10-17 19:11:10.904',1,'ADMIN','DECONNEXION','compte_utilisateur','1','SUCCES',NULL,'DESKTOP-UDHV5AM'),(66,'2026-10-18 06:33:27.810',8,'ACCUEIL','CONNEXION','compte_utilisateur','8','SUCCES',NULL,'DESKTOP-UDHV5AM'),(67,'2026-10-18 06:41:37.672',8,'ACCUEIL','DECONNEXION','compte_utilisateur','8','SUCCES',NULL,'DESKTOP-UDHV5AM'),(68,'2026-10-18 06:41:52.174',1,'ADMIN','CONNEXION','compte_utilisateur','1','SUCCES',NULL,'DESKTOP-UDHV5AM'),(69,'2026-10-18 06:41:54.354',1,'ADMIN','CONSULTATION_AUDIT','journal_audit',NULL,'SUCCES','2026-10-11 -> 2026-10-18','DESKTOP-UDHV5AM'),(70,'2026-10-18 06:42:09.358',1,'ADMIN','CONSULTATION_AUDIT','journal_audit',NULL,'SUCCES','2026-10-11 -> 2026-10-18','DESKTOP-UDHV5AM'),(71,'2026-10-18 07:00:46.279',1,'ADMIN','CONSULTATION_AUDIT','journal_audit',NULL,'SUCCES','2026-10-11 -> 2026-10-18','DESKTOP-UDHV5AM'),(72,'2026-10-18 07:02:37.487',1,'ADMIN','CONSULTATION_AUDIT','journal_audit',NULL,'SUCCES','2026-10-11 -> 2026-10-18','DESKTOP-UDHV5AM'),(73,'2026-10-18 07:02:51.789',1,'ADMIN','CONSULTATION_AUDIT','journal_audit',NULL,'SUCCES','2026-10-11 -> 2026-10-18','DESKTOP-UDHV5AM'),(74,'2026-10-18 07:03:06.082',1,'ADMIN','CONSULTATION_AUDIT','journal_audit',NULL,'SUCCES','2026-10-11 -> 2026-10-18','DESKTOP-UDHV5AM'),(75,'2026-10-18 07:05:45.624',1,'ADMIN','DECONNEXION','compte_utilisateur','1','SUCCES',NULL,'DESKTOP-UDHV5AM'),(76,'2026-10-18 07:06:18.579',8,'ACCUEIL','CONNEXION','compte_utilisateur','8','ECHEC',NULL,'DESKTOP-UDHV5AM'),(77,'2026-10-18 07:06:58.635',1,'ADMIN','CONNEXION','compte_utilisateur','1','SUCCES',NULL,'DESKTOP-UDHV5AM'),(78,'2026-10-18 07:07:00.774',1,'ADMIN','CONSULTATION_AUDIT','journal_audit',NULL,'SUCCES','2026-10-11 -> 2026-10-18','DESKTOP-UDHV5AM'),(79,'2026-10-18 07:23:57.997',1,'ADMIN','DECONNEXION','compte_utilisateur','1','SUCCES',NULL,'DESKTOP-UDHV5AM'),(80,'2026-10-18 08:36:03.769',1,'ADMIN','CONNEXION','compte_utilisateur','1','SUCCES',NULL,'DESKTOP-UDHV5AM'),(81,'2026-10-18 08:37:14.418',1,'ADMIN','CONSULTATION_AUDIT','journal_audit',NULL,'SUCCES','2026-10-11 -> 2026-10-18','DESKTOP-UDHV5AM'),(82,'2026-10-18 08:46:29.617',1,'ADMIN','CONNEXION','compte_utilisateur','1','SUCCES',NULL,'DESKTOP-UDHV5AM'),(83,'2026-10-18 08:46:32.171',1,'ADMIN','CONSULTATION_AUDIT','journal_audit',NULL,'SUCCES','2026-10-11 -> 2026-10-18','DESKTOP-UDHV5AM'),(84,'2026-10-18 08:47:16.045',1,'ADMIN','CONSULTATION_AUDIT','journal_audit',NULL,'SUCCES','2026-10-11 -> 2026-10-18','DESKTOP-UDHV5AM'),(85,'2026-10-18 08:51:44.503',1,'ADMIN','CONSULTATION_AUDIT','journal_audit',NULL,'SUCCES','2026-10-11 -> 2026-10-18','DESKTOP-UDHV5AM'),(86,'2026-10-18 08:52:01.037',1,'ADMIN','DECONNEXION','compte_utilisateur','1','SUCCES',NULL,'DESKTOP-UDHV5AM'),(87,'2026-10-18 10:35:14.965',1,'ADMIN','CONNEXION','compte_utilisateur','1','SUCCES',NULL,'DESKTOP-UDHV5AM'),(88,'2026-10-18 10:43:26.450',1,'ADMIN','CREATION_AGENT_ACCUEIL','compte_utilisateur','9','SUCCES','mamediarraboussothiam0@gmail.com','DESKTOP-UDHV5AM'),(89,'2026-10-18 10:44:32.385',1,'ADMIN','DECONNEXION','compte_utilisateur','1','SUCCES',NULL,'DESKTOP-UDHV5AM'),(90,'2026-10-18 10:45:36.458',NULL,NULL,'DEMANDE_REINITIALISATION',NULL,NULL,'SUCCES',NULL,'DESKTOP-UDHV5AM'),(91,'2026-10-18 10:50:40.063',9,'ACCUEIL','REINITIALISATION_MDP','compte_utilisateur','9','SUCCES',NULL,'DESKTOP-UDHV5AM'),(92,'2026-10-18 10:51:20.935',9,'ACCUEIL','CONNEXION','compte_utilisateur','9','SUCCES',NULL,'DESKTOP-UDHV5AM'),(93,'2026-10-18 10:55:40.837',9,'ACCUEIL','DECONNEXION','compte_utilisateur','9','SUCCES',NULL,'DESKTOP-UDHV5AM'),(94,'2026-10-18 11:19:01.858',NULL,NULL,'DEMANDE_REINITIALISATION',NULL,NULL,'SUCCES',NULL,'DESKTOP-UDHV5AM'),(95,'2026-10-18 11:32:01.882',NULL,NULL,'DEMANDE_REINITIALISATION',NULL,NULL,'SUCCES',NULL,'DESKTOP-UDHV5AM'),(96,'2026-10-18 11:34:09.217',NULL,NULL,'DEMANDE_REINITIALISATION',NULL,NULL,'SUCCES',NULL,'DESKTOP-UDHV5AM'),(97,'2026-10-18 11:36:01.816',NULL,NULL,'REINITIALISATION_MDP','compte_utilisateur',NULL,'ECHEC',NULL,'DESKTOP-UDHV5AM'),(98,'2026-10-18 11:36:19.565',9,'ACCUEIL','REINITIALISATION_MDP','compte_utilisateur','9','SUCCES',NULL,'DESKTOP-UDHV5AM'),(99,'2026-10-18 11:36:44.570',9,'ACCUEIL','CONNEXION','compte_utilisateur','9','SUCCES',NULL,'DESKTOP-UDHV5AM'),(100,'2026-10-18 11:44:18.776',9,'ACCUEIL','DECONNEXION','compte_utilisateur','9','SUCCES',NULL,'DESKTOP-UDHV5AM'),(101,'2026-10-18 11:44:55.877',1,'ADMIN','CONNEXION','compte_utilisateur','1','SUCCES',NULL,'DESKTOP-UDHV5AM'),(102,'2026-10-18 11:44:58.095',1,'ADMIN','DECONNEXION','compte_utilisateur','1','SUCCES',NULL,'DESKTOP-UDHV5AM'),(103,'2026-10-18 11:49:07.799',8,'ACCUEIL','CONNEXION','compte_utilisateur','8','SUCCES',NULL,'DESKTOP-UDHV5AM'),(104,'2026-10-18 11:56:11.140',8,'ACCUEIL','CONNEXION','compte_utilisateur','8','SUCCES',NULL,'DESKTOP-UDHV5AM'),(105,'2026-10-18 12:15:39.372',8,'ACCUEIL','DECONNEXION','compte_utilisateur','8','SUCCES',NULL,'DESKTOP-UDHV5AM'),(106,'2026-10-18 12:50:17.680',8,'ACCUEIL','CONNEXION','compte_utilisateur','8','SUCCES',NULL,'DESKTOP-UDHV5AM'),(107,'2026-10-18 13:03:07.219',8,'ACCUEIL','DECONNEXION','compte_utilisateur','8','SUCCES',NULL,'DESKTOP-UDHV5AM'),(108,'2026-10-18 15:12:57.998',8,'ACCUEIL','CONNEXION','compte_utilisateur','8','SUCCES',NULL,'DESKTOP-UDHV5AM'),(109,'2026-10-18 15:32:29.353',1,'ADMIN','CONSULTATION_AUDIT','journal_audit',NULL,'SUCCES','2026-10-11 -> 2026-10-18','DESKTOP-UDHV5AM'),(110,'2026-10-18 15:35:08.813',1,'ADMIN','CONSULTATION_AUDIT','journal_audit',NULL,'SUCCES','2026-10-11 -> 2026-10-18','DESKTOP-UDHV5AM'),(111,'2026-10-18 15:38:23.730',8,'ACCUEIL','DECONNEXION','compte_utilisateur','8','SUCCES',NULL,'DESKTOP-UDHV5AM'),(112,'2026-10-18 15:44:56.005',1,'ADMIN','CONNEXION','compte_utilisateur','1','ECHEC',NULL,'DESKTOP-UDHV5AM'),(113,'2026-10-18 15:45:13.699',1,'ADMIN','CONNEXION','compte_utilisateur','1','SUCCES',NULL,'DESKTOP-UDHV5AM'),(114,'2026-10-18 15:46:23.155',1,'ADMIN','CONSULTATION_AUDIT','journal_audit',NULL,'SUCCES','2026-10-11 -> 2026-10-18','DESKTOP-UDHV5AM'),(115,'2026-10-18 16:01:55.062',1,'ADMIN','CONSULTATION_AUDIT','journal_audit',NULL,'SUCCES','2026-10-11 -> 2026-10-18','DESKTOP-UDHV5AM'),(116,'2026-10-18 16:03:41.516',1,'ADMIN','CONSULTATION_AUDIT','journal_audit',NULL,'SUCCES','2026-10-11 -> 2026-10-18','DESKTOP-UDHV5AM'),(117,'2026-10-18 16:05:24.620',1,'ADMIN','CONSULTATION_AUDIT','journal_audit',NULL,'SUCCES','2026-10-11 -> 2026-10-18','DESKTOP-UDHV5AM'),(118,'2026-10-18 16:05:57.300',1,'ADMIN','DECONNEXION','compte_utilisateur','1','SUCCES',NULL,'DESKTOP-UDHV5AM'),(119,'2026-10-18 16:25:26.014',1,'ADMIN','CONSULTATION_AUDIT','journal_audit',NULL,'SUCCES','2026-10-11 -> 2026-10-18','DESKTOP-UDHV5AM'),(120,'2026-10-18 16:27:11.613',1,'ADMIN','CONSULTATION_AUDIT','journal_audit',NULL,'SUCCES','2026-10-11 -> 2026-10-18','DESKTOP-UDHV5AM'),(121,'2026-10-18 16:28:55.103',1,'ADMIN','CONSULTATION_AUDIT','journal_audit',NULL,'SUCCES','2026-10-11 -> 2026-10-18','DESKTOP-UDHV5AM'),(122,'2026-10-18 17:44:05.991',1,'ADMIN','CONSULTATION_AUDIT','journal_audit',NULL,'SUCCES','2026-10-11 -> 2026-10-18','DESKTOP-UDHV5AM'),(123,'2026-10-18 17:47:07.076',2,'MEDECIN','CONNEXION','compte_utilisateur','2','SUCCES',NULL,'DESKTOP-UDHV5AM'),(124,'2026-10-18 17:51:13.167',2,'MEDECIN','DECONNEXION','compte_utilisateur','2','SUCCES',NULL,'DESKTOP-UDHV5AM'),(125,'2026-10-18 21:34:22.479',2,'MEDECIN','CONNEXION','compte_utilisateur','2','SUCCES',NULL,'DESKTOP-UDHV5AM'),(126,'2026-10-18 21:34:53.585',2,'MEDECIN','DECONNEXION','compte_utilisateur','2','SUCCES',NULL,'DESKTOP-UDHV5AM'),(127,'2026-10-18 21:35:28.672',1,'ADMIN','CONNEXION','compte_utilisateur','1','SUCCES',NULL,'DESKTOP-UDHV5AM'),(128,'2026-10-18 21:36:15.466',1,'ADMIN','CONSULTATION_AUDIT','journal_audit',NULL,'SUCCES','2026-10-11 -> 2026-10-18','DESKTOP-UDHV5AM'),(129,'2026-10-18 21:55:46.101',1,'ADMIN','DECONNEXION','compte_utilisateur','1','SUCCES',NULL,'DESKTOP-UDHV5AM'),(130,'2026-10-19 08:18:19.902',8,'ACCUEIL','CONNEXION','compte_utilisateur','8','SUCCES',NULL,'DESKTOP-UDHV5AM'),(131,'2026-10-19 08:25:32.853',8,'ACCUEIL','CREATION_DOSSIER','dossier_patient','4','SUCCES','VALIDE','DESKTOP-UDHV5AM'),(132,'2026-10-19 08:27:29.630',8,'ACCUEIL','RESERVATION','rendez_vous','1','SUCCES','creneau 9','DESKTOP-UDHV5AM'),(133,'2026-10-19 08:40:43.767',8,'ACCUEIL','DECONNEXION','compte_utilisateur','8','SUCCES',NULL,'DESKTOP-UDHV5AM'),(134,'2026-10-20 08:01:50.701',8,'ACCUEIL','CONNEXION','compte_utilisateur','8','SUCCES',NULL,'DESKTOP-UDHV5AM'),(135,'2026-10-20 08:22:26.470',8,'ACCUEIL','CREATION_DOSSIER','dossier_patient','5','SUCCES','VALIDE','DESKTOP-UDHV5AM'),(136,'2026-10-20 08:22:26.510',8,'ACCUEIL','CREATION_DOSSIER','dossier_patient','6','SUCCES','VALIDE','DESKTOP-UDHV5AM'),(137,'2026-10-20 08:22:26.528',8,'ACCUEIL','CREATION_DOSSIER','dossier_patient','7','SUCCES','VALIDE','DESKTOP-UDHV5AM'),(138,'2026-10-20 08:22:26.546',8,'ACCUEIL','CREATION_DOSSIER','dossier_patient','8','SUCCES','VALIDE','DESKTOP-UDHV5AM'),(139,'2026-10-20 08:22:26.571',8,'ACCUEIL','CREATION_DOSSIER','dossier_patient','9','SUCCES','VALIDE','DESKTOP-UDHV5AM'),(140,'2026-10-20 08:22:26.597',8,'ACCUEIL','CREATION_DOSSIER','dossier_patient','10','SUCCES','VALIDE','DESKTOP-UDHV5AM'),(141,'2026-10-20 08:22:26.623',8,'ACCUEIL','CREATION_DOSSIER','dossier_patient','11','SUCCES','VALIDE','DESKTOP-UDHV5AM'),(142,'2026-10-20 08:22:26.642',8,'ACCUEIL','CREATION_DOSSIER','dossier_patient','12','SUCCES','VALIDE','DESKTOP-UDHV5AM'),(143,'2026-10-20 08:22:26.662',8,'ACCUEIL','CREATION_DOSSIER','dossier_patient','13','SUCCES','VALIDE','DESKTOP-UDHV5AM'),(144,'2026-10-20 08:22:26.684',8,'ACCUEIL','CREATION_DOSSIER','dossier_patient','14','SUCCES','VALIDE','DESKTOP-UDHV5AM'),(145,'2026-10-20 08:22:26.703',8,'ACCUEIL','CREATION_DOSSIER','dossier_patient','15','SUCCES','VALIDE','DESKTOP-UDHV5AM'),(146,'2026-10-20 08:22:26.730',8,'ACCUEIL','CREATION_DOSSIER','dossier_patient','16','SUCCES','VALIDE','DESKTOP-UDHV5AM'),(147,'2026-10-20 08:22:26.751',8,'ACCUEIL','CREATION_DOSSIER','dossier_patient','17','SUCCES','VALIDE','DESKTOP-UDHV5AM'),(148,'2026-10-20 08:22:26.775',8,'ACCUEIL','CREATION_DOSSIER','dossier_patient','18','SUCCES','VALIDE','DESKTOP-UDHV5AM'),(149,'2026-10-20 08:22:26.797',8,'ACCUEIL','CREATION_DOSSIER','dossier_patient','19','SUCCES','VALIDE','DESKTOP-UDHV5AM'),(150,'2026-10-20 08:22:26.813',8,'ACCUEIL','CREATION_DOSSIER','dossier_patient','20','SUCCES','VALIDE','DESKTOP-UDHV5AM'),(151,'2026-10-20 08:22:26.829',8,'ACCUEIL','CREATION_DOSSIER','dossier_patient','21','SUCCES','VALIDE','DESKTOP-UDHV5AM'),(152,'2026-10-20 08:22:26.845',8,'ACCUEIL','CREATION_DOSSIER','dossier_patient','22','SUCCES','VALIDE','DESKTOP-UDHV5AM'),(153,'2026-10-20 08:22:26.861',8,'ACCUEIL','CREATION_DOSSIER','dossier_patient','23','SUCCES','VALIDE','DESKTOP-UDHV5AM'),(154,'2026-10-20 08:22:26.893',8,'ACCUEIL','CREATION_DOSSIER','dossier_patient','24','SUCCES','VALIDE','DESKTOP-UDHV5AM'),(155,'2026-10-20 08:22:27.012',8,'ACCUEIL','RESERVATION','rendez_vous','2','SUCCES','creneau 140','DESKTOP-UDHV5AM'),(156,'2026-10-20 08:22:27.026',8,'ACCUEIL','RESERVATION','rendez_vous','3','SUCCES','creneau 141','DESKTOP-UDHV5AM'),(157,'2026-10-20 08:22:27.039',8,'ACCUEIL','RESERVATION','rendez_vous','4','SUCCES','creneau 142','DESKTOP-UDHV5AM'),(158,'2026-10-20 08:22:27.051',8,'ACCUEIL','RESERVATION','rendez_vous','5','SUCCES','creneau 143','DESKTOP-UDHV5AM'),(159,'2026-10-20 08:22:27.067',8,'ACCUEIL','RESERVATION','rendez_vous','6','SUCCES','creneau 293','DESKTOP-UDHV5AM'),(160,'2026-10-20 08:22:27.079',8,'ACCUEIL','RESERVATION','rendez_vous','7','SUCCES','creneau 294','DESKTOP-UDHV5AM'),(161,'2026-10-20 08:22:27.091',8,'ACCUEIL','RESERVATION','rendez_vous','8','SUCCES','creneau 295','DESKTOP-UDHV5AM'),(162,'2026-10-20 08:22:27.104',8,'ACCUEIL','RESERVATION','rendez_vous','9','SUCCES','creneau 296','DESKTOP-UDHV5AM'),(163,'2026-10-20 08:22:27.123',8,'ACCUEIL','RESERVATION','rendez_vous','10','SUCCES','creneau 10','DESKTOP-UDHV5AM'),(164,'2026-10-20 08:22:27.141',8,'ACCUEIL','RESERVATION','rendez_vous','11','SUCCES','creneau 11','DESKTOP-UDHV5AM'),(165,'2026-10-20 08:22:27.160',8,'ACCUEIL','RESERVATION','rendez_vous','12','SUCCES','creneau 469','DESKTOP-UDHV5AM'),(166,'2026-10-20 08:22:27.173',8,'ACCUEIL','RESERVATION','rendez_vous','13','SUCCES','creneau 470','DESKTOP-UDHV5AM'),(167,'2026-10-20 08:22:27.188',8,'ACCUEIL','RESERVATION','rendez_vous','14','SUCCES','creneau 146','DESKTOP-UDHV5AM'),(168,'2026-10-20 08:22:27.198',8,'ACCUEIL','RESERVATION','rendez_vous','15','SUCCES','creneau 147','DESKTOP-UDHV5AM'),(169,'2026-10-20 08:22:27.212',8,'ACCUEIL','RESERVATION','rendez_vous','16','SUCCES','creneau 541','DESKTOP-UDHV5AM'),(170,'2026-10-20 08:22:27.224',8,'ACCUEIL','RESERVATION','rendez_vous','17','SUCCES','creneau 542','DESKTOP-UDHV5AM'),(171,'2026-10-20 08:22:27.239',8,'ACCUEIL','RESERVATION','rendez_vous','18','SUCCES','creneau 371','DESKTOP-UDHV5AM'),(172,'2026-10-20 08:22:27.251',8,'ACCUEIL','RESERVATION','rendez_vous','19','SUCCES','creneau 372','DESKTOP-UDHV5AM'),(173,'2026-10-20 08:22:27.269',3,'MEDECIN','ARRIVEE_PATIENT','rendez_vous','2','SUCCES',NULL,'DESKTOP-UDHV5AM'),(174,'2026-10-20 08:22:27.275',3,'MEDECIN','ARRIVEE_PATIENT','rendez_vous','3','SUCCES',NULL,'DESKTOP-UDHV5AM'),(175,'2026-10-20 08:22:27.280',4,'MEDECIN','ARRIVEE_PATIENT','rendez_vous','6','SUCCES',NULL,'DESKTOP-UDHV5AM'),(176,'2026-10-20 08:29:22.894',8,'ACCUEIL','DECONNEXION','compte_utilisateur','8','SUCCES',NULL,'DESKTOP-UDHV5AM'),(177,'2026-10-20 08:29:58.177',8,'ACCUEIL','CONNEXION','compte_utilisateur','8','SUCCES',NULL,'DESKTOP-UDHV5AM'),(178,'2026-10-20 08:36:06.335',8,'ACCUEIL','DECONNEXION','compte_utilisateur','8','SUCCES',NULL,'DESKTOP-UDHV5AM'),(179,'2026-10-20 08:37:02.663',2,'MEDECIN','CONNEXION','compte_utilisateur','2','SUCCES',NULL,'DESKTOP-UDHV5AM'),(180,'2026-10-20 08:38:57.834',2,'MEDECIN','DECONNEXION','compte_utilisateur','2','SUCCES',NULL,'DESKTOP-UDHV5AM'),(181,'2026-10-20 08:39:26.951',8,'ACCUEIL','CONNEXION','compte_utilisateur','8','SUCCES',NULL,'DESKTOP-UDHV5AM'),(182,'2026-10-20 08:46:25.098',8,'ACCUEIL','DECONNEXION','compte_utilisateur','8','SUCCES',NULL,'DESKTOP-UDHV5AM'),(183,'2026-10-20 08:46:38.170',3,'MEDECIN','CONNEXION','compte_utilisateur','3','SUCCES',NULL,'DESKTOP-UDHV5AM'),(184,'2026-10-20 08:46:48.725',3,'MEDECIN','DEBUT_CONSULTATION','consultation','1','SUCCES','rdv 2','DESKTOP-UDHV5AM'),(185,'2026-10-20 08:46:48.826',3,'MEDECIN','LECTURE_CONSULTATION','consultation','1','SUCCES',NULL,'DESKTOP-UDHV5AM'),(186,'2026-10-20 08:46:48.871',3,'MEDECIN','LECTURE_DOSSIER_MEDICAL','dossier_patient','5','SUCCES',NULL,'DESKTOP-UDHV5AM'),(187,'2026-10-20 08:47:37.403',3,'MEDECIN','DEBUT_CONSULTATION','consultation','1','SUCCES','rdv 2','DESKTOP-UDHV5AM'),(188,'2026-10-20 08:47:37.422',3,'MEDECIN','LECTURE_CONSULTATION','consultation','1','SUCCES',NULL,'DESKTOP-UDHV5AM'),(189,'2026-10-20 08:47:37.436',3,'MEDECIN','LECTURE_DOSSIER_MEDICAL','dossier_patient','5','SUCCES',NULL,'DESKTOP-UDHV5AM'),(190,'2026-10-20 09:06:26.366',3,'MEDECIN','DECONNEXION','compte_utilisateur','3','SUCCES',NULL,'DESKTOP-UDHV5AM'),(191,'2026-10-20 18:12:57.616',3,'MEDECIN','DEBUT_CONSULTATION','consultation','1','SUCCES','rdv 2','DESKTOP-UDHV5AM'),(192,'2026-10-20 18:12:57.819',3,'MEDECIN','CLOTURE_CONSULTATION','consultation','1','SUCCES','suivi rdv 20','DESKTOP-UDHV5AM'),(193,'2026-10-20 18:12:57.853',3,'MEDECIN','DEBUT_CONSULTATION','consultation','2','SUCCES','rdv 3','DESKTOP-UDHV5AM'),(194,'2026-10-20 18:12:57.872',3,'MEDECIN','CLOTURE_CONSULTATION','consultation','2','SUCCES','suivi a programmer dans 4 semaine(s)','DESKTOP-UDHV5AM'),(195,'2026-10-20 18:12:57.886',3,'MEDECIN','DEBUT_CONSULTATION','consultation','3','SUCCES','rdv 4','DESKTOP-UDHV5AM'),(196,'2026-10-20 18:12:57.897',3,'MEDECIN','CLOTURE_CONSULTATION','consultation','3','SUCCES',NULL,'DESKTOP-UDHV5AM'),(197,'2026-10-20 18:12:57.907',3,'MEDECIN','ABSENCE_PATIENT','rendez_vous','5','SUCCES',NULL,'DESKTOP-UDHV5AM'),(198,'2026-10-20 18:12:57.930',3,'MEDECIN','ADDENDUM','consultation','1','SUCCES',NULL,'DESKTOP-UDHV5AM'),(199,'2026-10-20 18:12:57.947',4,'MEDECIN','DEBUT_CONSULTATION','consultation','4','SUCCES','rdv 6','DESKTOP-UDHV5AM'),(200,'2026-10-20 18:12:57.966',4,'MEDECIN','CLOTURE_CONSULTATION','consultation','4','SUCCES',NULL,'DESKTOP-UDHV5AM'),(201,'2026-10-20 18:12:57.979',4,'MEDECIN','DEBUT_CONSULTATION','consultation','5','SUCCES','rdv 7','DESKTOP-UDHV5AM'),(202,'2026-10-20 18:12:57.988',4,'MEDECIN','CLOTURE_CONSULTATION','consultation','5','SUCCES',NULL,'DESKTOP-UDHV5AM'),(203,'2026-10-20 18:12:57.997',4,'MEDECIN','ABSENCE_PATIENT','rendez_vous','8','SUCCES',NULL,'DESKTOP-UDHV5AM'),(204,'2026-10-20 18:12:58.003',4,'MEDECIN','ABSENCE_PATIENT','rendez_vous','9','SUCCES',NULL,'DESKTOP-UDHV5AM'),(205,'2026-10-20 18:12:58.095',8,'ACCUEIL','RESERVATION','rendez_vous','21','SUCCES','creneau 218','DESKTOP-UDHV5AM'),(206,'2026-10-20 18:14:55.584',1,'ADMIN','CONSULTATION_AUDIT','journal_audit',NULL,'SUCCES','2026-10-13 -> 2026-10-20','DESKTOP-UDHV5AM'),(207,'2026-10-20 18:21:15.393',3,'MEDECIN','CONNEXION','compte_utilisateur','3','SUCCES',NULL,'DESKTOP-UDHV5AM'),(208,'2026-10-20 18:21:29.561',3,'MEDECIN','LECTURE_CONSULTATION','consultation','1','SUCCES',NULL,'DESKTOP-UDHV5AM'),(209,'2026-10-20 18:21:29.675',3,'MEDECIN','LECTURE_DOSSIER_MEDICAL','dossier_patient','5','SUCCES',NULL,'DESKTOP-UDHV5AM'),(210,'2026-10-20 18:25:05.704',3,'MEDECIN','LECTURE_DOSSIER_MEDICAL','dossier_patient','7','SUCCES',NULL,'DESKTOP-UDHV5AM'),(211,'2026-10-20 18:25:40.541',3,'MEDECIN','LECTURE_CONSULTATION','consultation','3','SUCCES',NULL,'DESKTOP-UDHV5AM'),(212,'2026-10-20 18:25:40.557',3,'MEDECIN','LECTURE_DOSSIER_MEDICAL','dossier_patient','7','SUCCES',NULL,'DESKTOP-UDHV5AM'),(213,'2026-10-20 18:26:30.746',3,'MEDECIN','LECTURE_DOSSIER_MEDICAL','dossier_patient','17','SUCCES',NULL,'DESKTOP-UDHV5AM'),(214,'2026-10-20 18:28:37.745',3,'MEDECIN','DECONNEXION','compte_utilisateur','3','SUCCES',NULL,'DESKTOP-UDHV5AM'),(215,'2026-10-20 18:28:53.364',8,'ACCUEIL','CONNEXION','compte_utilisateur','8','SUCCES',NULL,'DESKTOP-UDHV5AM'),(216,'2026-10-20 18:36:43.907',8,'ACCUEIL','APPEL_PATIENT','notification','188','SUCCES','PAS_DE_REPONSE','DESKTOP-UDHV5AM'),(217,'2026-10-20 18:36:59.073',8,'ACCUEIL','APPEL_PATIENT','notification','67','SUCCES','JOINT','DESKTOP-UDHV5AM'),(218,'2026-10-20 18:37:45.962',8,'ACCUEIL','DECONNEXION','compte_utilisateur','8','SUCCES',NULL,'DESKTOP-UDHV5AM'),(219,'2026-10-20 18:38:09.629',1,'ADMIN','CONNEXION','compte_utilisateur','1','SUCCES',NULL,'DESKTOP-UDHV5AM'),(220,'2026-10-20 18:40:06.311',1,'ADMIN','CONSULTATION_AUDIT','journal_audit',NULL,'SUCCES','2026-10-13 -> 2026-10-20','DESKTOP-UDHV5AM'),(221,'2026-10-20 18:48:49.047',1,'ADMIN','CONSULTATION_AUDIT','journal_audit',NULL,'SUCCES','2026-10-13 -> 2026-10-20','DESKTOP-UDHV5AM'),(222,'2026-10-20 18:54:29.249',1,'ADMIN','DECONNEXION','compte_utilisateur','1','SUCCES',NULL,'DESKTOP-UDHV5AM'),(223,'2026-10-20 19:59:50.180',1,'ADMIN','CONNEXION','compte_utilisateur','1','SUCCES',NULL,'DESKTOP-UDHV5AM'),(224,'2026-10-20 20:11:09.754',1,'ADMIN','DECONNEXION','compte_utilisateur','1','SUCCES',NULL,'DESKTOP-UDHV5AM'),(225,'2026-10-20 20:11:26.952',3,'MEDECIN','CONNEXION','compte_utilisateur','3','SUCCES',NULL,'DESKTOP-UDHV5AM'),(226,'2026-10-20 20:11:40.055',3,'MEDECIN','LECTURE_CONSULTATION','consultation','1','SUCCES',NULL,'DESKTOP-UDHV5AM'),(227,'2026-10-20 20:11:40.083',3,'MEDECIN','LECTURE_DOSSIER_MEDICAL','dossier_patient','5','SUCCES',NULL,'DESKTOP-UDHV5AM'),(228,'2026-10-20 20:23:12.857',3,'MEDECIN','LECTURE_DOSSIER_MEDICAL','dossier_patient','7','SUCCES',NULL,'DESKTOP-UDHV5AM'),(229,'2026-10-20 20:27:02.299',3,'MEDECIN','DECONNEXION','compte_utilisateur','3','SUCCES',NULL,'DESKTOP-UDHV5AM'),(230,'2026-10-20 20:27:44.186',3,'MEDECIN','CONNEXION','compte_utilisateur','3','SUCCES',NULL,'DESKTOP-UDHV5AM'),(231,'2026-10-20 20:28:21.286',3,'MEDECIN','LECTURE_DOSSIER_MEDICAL','dossier_patient','7','SUCCES',NULL,'DESKTOP-UDHV5AM'),(232,'2026-10-20 20:36:22.789',3,'MEDECIN','DECONNEXION','compte_utilisateur','3','SUCCES',NULL,'DESKTOP-UDHV5AM'),(233,'2026-10-20 20:36:54.190',8,'ACCUEIL','CONNEXION','compte_utilisateur','8','SUCCES',NULL,'DESKTOP-UDHV5AM'),(234,'2026-10-21 13:47:32.378',8,'ACCUEIL','CONNEXION','compte_utilisateur','8','SUCCES',NULL,'DESKTOP-UDHV5AM'),(235,'2026-10-21 13:47:49.402',8,'ACCUEIL','ARRIVEE','rendez_vous','1','SUCCES','accueil','DESKTOP-UDHV5AM'),(236,'2026-10-21 14:14:24.452',8,'ACCUEIL','DECONNEXION','compte_utilisateur','8','SUCCES',NULL,'DESKTOP-UDHV5AM'),(237,'2026-10-21 14:14:38.998',2,'MEDECIN','CONNEXION','compte_utilisateur','2','SUCCES',NULL,'DESKTOP-UDHV5AM'),(238,'2026-10-21 14:37:20.422',2,'MEDECIN','DECONNEXION','compte_utilisateur','2','SUCCES',NULL,'DESKTOP-UDHV5AM'),(239,'2026-10-21 22:06:13.201',2,'MEDECIN','CONNEXION','compte_utilisateur','2','SUCCES',NULL,'DESKTOP-UDHV5AM'),(240,'2026-10-21 22:06:16.986',2,'MEDECIN','DEBUT_CONSULTATION','consultation','6','SUCCES','rdv 1','DESKTOP-UDHV5AM'),(241,'2026-10-21 22:06:17.275',2,'MEDECIN','LECTURE_CONSULTATION','consultation','6','SUCCES',NULL,'DESKTOP-UDHV5AM'),(242,'2026-10-21 22:06:17.382',2,'MEDECIN','LECTURE_DOSSIER_MEDICAL','dossier_patient','4','SUCCES',NULL,'DESKTOP-UDHV5AM'),(243,'2026-10-21 22:23:23.308',2,'MEDECIN','DECONNEXION','compte_utilisateur','2','SUCCES',NULL,'DESKTOP-UDHV5AM'),(244,'2026-10-22 08:45:41.008',1,'ADMIN','CREATION_SERVICE','service','7','SUCCES','Dermatologie','DESKTOP-UDHV5AM'),(245,'2026-10-22 08:45:41.064',1,'ADMIN','CREATION_MEDECIN','medecin','7','SUCCES','a.diagne@sunusante.test','DESKTOP-UDHV5AM'),(246,'2026-10-22 08:46:39.421',10,'MEDECIN','AJOUT_PLAGE','plage_disponibilite','10','SUCCES','THURSDAY 11:00-13:00 / 20 min','DESKTOP-UDHV5AM'),(247,'2026-10-22 08:46:39.559',10,'MEDECIN','AJOUT_PLAGE','plage_disponibilite','11','SUCCES','MONDAY 08:30-12:30 / 20 min','DESKTOP-UDHV5AM'),(248,'2026-10-22 08:46:39.687',10,'MEDECIN','AJOUT_PLAGE','plage_disponibilite','12','SUCCES','TUESDAY 08:30-12:30 / 20 min','DESKTOP-UDHV5AM'),(249,'2026-10-22 08:46:39.789',8,'ACCUEIL','RESERVATION','rendez_vous','22','SUCCES','creneau 656','DESKTOP-UDHV5AM'),(250,'2026-10-22 08:46:39.809',8,'ACCUEIL','RESERVATION','rendez_vous','23','SUCCES','creneau 657','DESKTOP-UDHV5AM'),(251,'2026-10-22 08:46:39.827',8,'ACCUEIL','RESERVATION','rendez_vous','24','SUCCES','creneau 658','DESKTOP-UDHV5AM'),(252,'2026-10-22 08:46:39.846',8,'ACCUEIL','RESERVATION','rendez_vous','25','SUCCES','creneau 659','DESKTOP-UDHV5AM'),(253,'2026-10-22 08:46:39.864',8,'ACCUEIL','RESERVATION','rendez_vous','26','SUCCES','creneau 660','DESKTOP-UDHV5AM'),(254,'2026-10-22 08:46:39.884',8,'ACCUEIL','RESERVATION','rendez_vous','27','SUCCES','creneau 661','DESKTOP-UDHV5AM'),(255,'2026-10-22 08:46:39.922',8,'ACCUEIL','RESERVATION','rendez_vous','28','SUCCES','creneau 704','DESKTOP-UDHV5AM'),(256,'2026-10-22 08:46:39.938',8,'ACCUEIL','RESERVATION','rendez_vous','29','SUCCES','creneau 706','DESKTOP-UDHV5AM'),(257,'2026-10-22 08:46:39.955',8,'ACCUEIL','RESERVATION','rendez_vous','30','SUCCES','creneau 708','DESKTOP-UDHV5AM'),(258,'2026-10-22 08:46:39.984',10,'MEDECIN','DEBUT_CONSULTATION','consultation','7','SUCCES','rdv 22','DESKTOP-UDHV5AM'),(259,'2026-10-22 08:46:40.071',10,'MEDECIN','CLOTURE_CONSULTATION','consultation','7','SUCCES','suivi rdv 31','DESKTOP-UDHV5AM'),(260,'2026-10-22 08:46:40.084',10,'MEDECIN','DEBUT_CONSULTATION','consultation','8','SUCCES','rdv 23','DESKTOP-UDHV5AM'),(261,'2026-10-22 08:46:40.101',10,'MEDECIN','CLOTURE_CONSULTATION','consultation','8','SUCCES','suivi a programmer dans 13 semaine(s)','DESKTOP-UDHV5AM'),(262,'2026-10-22 08:46:40.110',10,'MEDECIN','DEBUT_CONSULTATION','consultation','9','SUCCES','rdv 24','DESKTOP-UDHV5AM'),(263,'2026-10-22 08:46:40.120',10,'MEDECIN','CLOTURE_CONSULTATION','consultation','9','SUCCES','suivi a programmer dans 2 semaine(s)','DESKTOP-UDHV5AM'),(264,'2026-10-22 08:46:40.129',10,'MEDECIN','DEBUT_CONSULTATION','consultation','10','SUCCES','rdv 25','DESKTOP-UDHV5AM'),(265,'2026-10-22 08:46:40.139',10,'MEDECIN','CLOTURE_CONSULTATION','consultation','10','SUCCES','suivi a programmer dans 26 semaine(s)','DESKTOP-UDHV5AM'),(266,'2026-10-22 08:46:40.152',10,'MEDECIN','DEBUT_CONSULTATION','consultation','11','SUCCES','rdv 26','DESKTOP-UDHV5AM'),(267,'2026-10-22 08:46:40.164',10,'MEDECIN','CLOTURE_CONSULTATION','consultation','11','SUCCES',NULL,'DESKTOP-UDHV5AM'),(268,'2026-10-22 08:48:45.513',1,'ADMIN','CONSULTATION_AUDIT','journal_audit',NULL,'SUCCES','2026-10-15 -> 2026-10-22','DESKTOP-UDHV5AM');
/*!40000 ALTER TABLE `journal_audit` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `medecin`
--

DROP TABLE IF EXISTS `medecin`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `medecin` (
  `id` int(10) unsigned NOT NULL AUTO_INCREMENT,
  `compte_id` int(10) unsigned NOT NULL,
  `titre` enum('Dr','Pr') NOT NULL DEFAULT 'Dr',
  `nom` varchar(80) NOT NULL,
  `prenom` varchar(80) NOT NULL,
  `numero_ordre` varchar(30) DEFAULT NULL COMMENT 'N° d''inscription à l''Ordre des médecins',
  `specialite_id` int(10) unsigned NOT NULL,
  `service_id` int(10) unsigned NOT NULL COMMENT 'Service principal',
  `telephone_pro` varchar(16) DEFAULT NULL,
  `presentation` varchar(500) DEFAULT NULL,
  `duree_consultation_min` smallint(5) unsigned NOT NULL DEFAULT 30,
  `actif` tinyint(1) NOT NULL DEFAULT 1,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_medecin_compte` (`compte_id`),
  UNIQUE KEY `uk_medecin_ordre` (`numero_ordre`),
  KEY `fk_medecin_serv` (`service_id`),
  KEY `idx_medecin_spec` (`specialite_id`,`actif`),
  CONSTRAINT `fk_medecin_compte` FOREIGN KEY (`compte_id`) REFERENCES `compte_utilisateur` (`id`),
  CONSTRAINT `fk_medecin_serv` FOREIGN KEY (`service_id`) REFERENCES `service` (`id`),
  CONSTRAINT `fk_medecin_spec` FOREIGN KEY (`specialite_id`) REFERENCES `specialite` (`id`),
  CONSTRAINT `ck_medecin_duree` CHECK (`duree_consultation_min` between 10 and 120)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `medecin`
--

LOCK TABLES `medecin` WRITE;
/*!40000 ALTER TABLE `medecin` DISABLE KEYS */;
INSERT INTO `medecin` VALUES (1,2,'Dr','Diallo','Cheikh Tidiane','DEMO-0101',1,1,NULL,'Hypertension, insuffisance cardiaque, bilans cardiaques.',30,1),(2,3,'Pr','Sy','Aïssatou','DEMO-0102',2,2,NULL,'Suivi de l\'enfant, vaccinations, asthme de l\'enfant.',20,1),(3,4,'Dr','Ba','Mamadou','DEMO-0103',5,4,NULL,'Diabète de type 1 et 2, thyroïde.',30,1),(4,5,'Dr','Ndiaye','Fatou Bintou','DEMO-0104',3,3,NULL,'Suivi de grossesse, consultations prénatales.',30,1),(5,6,'Dr','Sarr','Ousmane','DEMO-0105',6,5,NULL,'Troubles de la vue, glaucome, cataracte.',20,1),(6,7,'Dr','Faye','Ndèye Coumba','DEMO-0106',4,6,NULL,'Bilans, maladies chroniques, orientation.',30,1),(7,10,'Dr','Diagne','Aliou','DEMO-0107',8,7,NULL,NULL,20,1);
/*!40000 ALTER TABLE `medecin` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `notification`
--

DROP TABLE IF EXISTS `notification`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `notification` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `compte_id` int(10) unsigned DEFAULT NULL COMMENT 'Compte du personnel destinataire (ex. création de compte) ; NULL pour un patient',
  `rendez_vous_id` int(10) unsigned DEFAULT NULL,
  `canal` enum('EMAIL','APPEL') NOT NULL COMMENT 'APPEL : à faire par téléphone par l''accueil (liste d''appels)',
  `type` varchar(40) NOT NULL COMMENT 'BIENVENUE, CODE_ACTIVATION, CONFIRMATION_RDV, RAPPEL_24H…',
  `destinataire` varchar(190) DEFAULT NULL COMMENT 'Adresse email / numéro au moment de l''envoi',
  `sujet` varchar(200) NOT NULL,
  `corps` text NOT NULL COMMENT 'Aucun contenu clinique ; codes effacés après envoi',
  `cle_dedoublonnage` varchar(100) DEFAULT NULL COMMENT 'Ex. RAPPEL_24H:42:EMAIL',
  `statut` enum('EN_ATTENTE','EN_COURS','ENVOYEE','ECHEC','ANNULEE') NOT NULL DEFAULT 'EN_ATTENTE',
  `tentatives` tinyint(3) unsigned NOT NULL DEFAULT 0,
  `prochaine_tentative_le` datetime NOT NULL DEFAULT current_timestamp(),
  `verrou` char(36) DEFAULT NULL COMMENT 'Jeton du worker qui traite la ligne',
  `verrouille_le` datetime DEFAULT NULL,
  `envoyee_le` datetime DEFAULT NULL,
  `derniere_erreur` varchar(500) DEFAULT NULL,
  `traite_par` int(10) unsigned DEFAULT NULL COMMENT 'Agent qui a passé l''appel',
  `cree_le` datetime NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_notif_dedup` (`cle_dedoublonnage`),
  KEY `fk_notif_compte` (`compte_id`),
  KEY `fk_notif_traite` (`traite_par`),
  KEY `idx_notif_file` (`statut`,`canal`,`prochaine_tentative_le`),
  KEY `idx_notif_rdv` (`rendez_vous_id`,`statut`),
  CONSTRAINT `fk_notif_compte` FOREIGN KEY (`compte_id`) REFERENCES `compte_utilisateur` (`id`),
  CONSTRAINT `fk_notif_rdv` FOREIGN KEY (`rendez_vous_id`) REFERENCES `rendez_vous` (`id`),
  CONSTRAINT `fk_notif_traite` FOREIGN KEY (`traite_par`) REFERENCES `compte_utilisateur` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2932 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `notification`
--

LOCK TABLES `notification` WRITE;
/*!40000 ALTER TABLE `notification` DISABLE KEYS */;
INSERT INTO `notification` VALUES (1,9,NULL,'EMAIL','COMPTE_CREE','mamediarraboussothiam0@gmail.com','Votre accès à SunuSanté','Bonjour Mame Diarra Bousso Thiam,\n\nUn compte SunuSanté vient d\'être créé pour vous par l\'administration de l\'hôpital.\n\nPour l\'activer et choisir votre mot de passe :\n  1. ouvrez SunuSanté ;\n  2. cliquez sur « Mot de passe oublié ? » ;\n  3. saisissez votre adresse : mamediarraboussothiam0@gmail.com ;\n  4. entrez le code reçu par email et choisissez votre mot de passe.\n\nPersonne d\'autre que vous ne connaîtra ce mot de passe, pas même l\'administrateur.\n\n—\nSunuSanté · Hôpital\nCet email est automatique, merci de ne pas y répondre. Pour toute question, appelez l\'accueil.\n',NULL,'ENVOYEE',1,'2026-10-18 10:43:26',NULL,'2026-10-18 10:43:26','2026-10-18 10:43:33',NULL,NULL,'2026-10-18 10:43:26'),(2,9,NULL,'EMAIL','CODE_REINITIALISATION','mamediarraboussothiam0@gmail.com','Votre code SunuSanté pour choisir un mot de passe','[contenu effacé après envoi]',NULL,'ENVOYEE',1,'2026-10-18 10:45:36',NULL,'2026-10-18 10:45:36','2026-10-18 10:45:42',NULL,NULL,'2026-10-18 10:45:36'),(3,9,NULL,'EMAIL','CODE_REINITIALISATION','mamediarraboussothiam0@gmail.com','Votre code SunuSanté pour choisir un mot de passe','[contenu effacé après envoi]',NULL,'ENVOYEE',1,'2026-10-18 11:19:01',NULL,'2026-10-18 11:19:01','2026-10-18 11:19:10',NULL,NULL,'2026-10-18 11:19:01'),(4,9,NULL,'EMAIL','CODE_REINITIALISATION','mamediarraboussothiam0@gmail.com','Votre code SunuSanté pour choisir un mot de passe','[contenu effacé après envoi]',NULL,'ENVOYEE',1,'2026-10-18 11:34:09',NULL,'2026-10-18 11:34:09','2026-10-18 11:34:16',NULL,NULL,'2026-10-18 11:34:09'),(5,NULL,NULL,'EMAIL','BIENVENUE','seckmote@gmail.com','Votre dossier à l\'hôpital — numéro SS-000004-2','Bonjour Adama,\n\nVotre dossier patient a été créé à l\'accueil de l\'hôpital.\n\n    Numéro de dossier : SS-000004-2\n\nConservez votre numéro de dossier, qui vous sera utile lors de vos prochaines visites à l\'hôpital.\nLes informations relatives à vos rendez-vous, notamment les confirmations et les rappels,\nvous seront envoyées à cette adresse.\n\n—\nSunuSanté · Hôpital\nCet email est automatique, merci de ne pas y répondre. Pour toute question, appelez l\'accueil.\n',NULL,'ENVOYEE',1,'2026-10-19 08:25:32',NULL,'2026-10-19 08:25:32','2026-10-19 08:25:35',NULL,NULL,'2026-10-19 08:25:32'),(6,NULL,1,'EMAIL','CONFIRMATION_RDV','seckmote@gmail.com','Rendez-vous confirmé — mercredi 21 octobre 2026 à 08h00','Bonjour Adama,\n\nVotre rendez-vous est confirmé :\n\n    Date       : mercredi 21 octobre 2026 à 08h00\n    Médecin    : Dr Cheikh Tidiane Diallo\n    Spécialité : Cardiologie\n    Lieu       : Cardiologie, Hôpital Saint Jean de Dieu\n                 Bâtiment B, rez-de-chaussée, porte 4\n    Référence  : 5Y9KKA3Q\n\nPrésentez-vous 15 minutes avant l\'heure avec votre pièce d\'identité, votre carnet de santé et vos anciens examens.\n\nUn rappel vous sera envoyé la veille. Si vous ne pouvez pas venir, appelez l\'accueil\npour libérer la place pour un autre patient.\n\n—\nSunuSanté · Hôpital\nCet email est automatique, merci de ne pas y répondre. Pour toute question, appelez l\'accueil.\n','CONFIRMATION:1:EMAIL','ENVOYEE',1,'2026-10-19 08:27:29',NULL,'2026-10-19 08:27:29','2026-10-19 08:27:32',NULL,NULL,'2026-10-19 08:27:29'),(7,NULL,1,'EMAIL','RAPPEL_1','seckmote@gmail.com','Rappel : rendez-vous demain à 08h00','Bonjour Adama,\n\nNous vous rappelons votre rendez-vous demain à 08h00 :\n\n    Date       : mercredi 21 octobre 2026 à 08h00\n    Médecin    : Dr Cheikh Tidiane Diallo\n    Spécialité : Cardiologie\n    Lieu       : Cardiologie, Hôpital Saint Jean de Dieu\n                 Bâtiment B, rez-de-chaussée, porte 4\n    Référence  : 5Y9KKA3Q\n\nPrésentez-vous 15 minutes avant l\'heure avec votre pièce d\'identité, votre carnet de santé et vos anciens examens.\n\nVous ne pouvez pas venir ? Appelez l\'accueil : la place pourra être donnée\nà un autre patient qui attend.\n\n—\nSunuSanté · Hôpital\nCet email est automatique, merci de ne pas y répondre. Pour toute question, appelez l\'accueil.\n','RAPPEL_1:1:EMAIL','ENVOYEE',3,'2026-10-20 08:06:46',NULL,'2026-10-20 08:06:47','2026-10-20 08:06:54',NULL,NULL,'2026-10-20 08:00:45'),(67,NULL,10,'APPEL','RAPPEL_1','+221770001109','Rappeler le rendez-vous de demain et vérifier que le patient viendra','Rappel : rendez-vous demain à 08h30','RAPPEL_1:10:APPEL','ENVOYEE',1,'2026-10-20 08:30:25',NULL,NULL,'2026-10-20 18:36:59',NULL,8,'2026-10-20 08:30:25'),(188,NULL,11,'APPEL','RAPPEL_1','+221770001110','Rappeler le rendez-vous de demain et vérifier que le patient viendra','Rappel : rendez-vous demain à 09h00','RAPPEL_1:11:APPEL','EN_ATTENTE',1,'2026-10-20 19:36:43',NULL,NULL,NULL,'Pas de réponse',8,'2026-10-20 09:00:26'),(264,NULL,21,'APPEL','SUIVI_RDV','+221770001102','Annoncer au patient la date de son rendez-vous de suivi','Rendez-vous de suivi programmé — mardi 17 novembre 2026 à 08h30','CONFIRMATION:21:APPEL','EN_ATTENTE',0,'2026-10-20 18:12:58',NULL,NULL,NULL,NULL,NULL,'2026-10-20 18:12:58'),(770,NULL,16,'APPEL','RAPPEL_1','+221770001115','Rappeler le rendez-vous de demain et vérifier que le patient viendra','Rappel : rendez-vous demain à 08h00','RAPPEL_1:16:APPEL','EN_ATTENTE',0,'2026-10-21 08:54:40',NULL,NULL,NULL,NULL,NULL,'2026-10-21 08:54:40'),(771,NULL,17,'APPEL','RAPPEL_1','+221770001116','Rappeler le rendez-vous de demain et vérifier que le patient viendra','Rappel : rendez-vous demain à 08h30','RAPPEL_1:17:APPEL','EN_ATTENTE',0,'2026-10-21 08:54:40',NULL,NULL,NULL,NULL,NULL,'2026-10-21 08:54:40'),(882,NULL,14,'APPEL','RAPPEL_1','+221770001113','Rappeler le rendez-vous de demain et vérifier que le patient viendra','Rappel : rendez-vous demain à 14h00','RAPPEL_1:14:APPEL','EN_ATTENTE',0,'2026-10-21 14:00:28',NULL,NULL,NULL,NULL,NULL,'2026-10-21 14:00:28'),(1003,NULL,15,'APPEL','RAPPEL_1','+221770001114','Rappeler le rendez-vous de demain et vérifier que le patient viendra','Rappel : rendez-vous demain à 14h20','RAPPEL_1:15:APPEL','EN_ATTENTE',0,'2026-10-21 14:20:29',NULL,NULL,NULL,NULL,NULL,'2026-10-21 14:20:29'),(1576,NULL,20,'APPEL','RAPPEL_1','+221770001101','Rappeler le rendez-vous de demain et vérifier que le patient viendra','Rappel : rendez-vous demain à 15h40','RAPPEL_1:20:APPEL','EN_ATTENTE',0,'2026-10-21 21:18:06',NULL,NULL,NULL,NULL,NULL,'2026-10-21 21:18:06'),(2867,10,NULL,'EMAIL','COMPTE_CREE','a.diagne@sunusante.test','Votre accès à SunuSanté','Bonjour Dr Aliou Diagne,\n\nUn compte SunuSanté vient d\'être créé pour vous par l\'administration de l\'hôpital.\n\nPour l\'activer et choisir votre mot de passe :\n  1. ouvrez SunuSanté ;\n  2. cliquez sur « Mot de passe oublié ? » ;\n  3. saisissez votre adresse : a.diagne@sunusante.test ;\n  4. entrez le code reçu par email et choisissez votre mot de passe.\n\nPersonne d\'autre que vous ne connaîtra ce mot de passe, pas même l\'administrateur.\n\n—\nSunuSanté · Hôpital\nCet email est automatique, merci de ne pas y répondre. Pour toute question, appelez l\'accueil.\n',NULL,'ANNULEE',0,'2026-10-22 08:45:41',NULL,NULL,NULL,'Adresse de dÚmonstration : e-mail non envoyÚ',NULL,'2026-10-22 08:45:41'),(2919,NULL,18,'APPEL','RAPPEL_1','+221770001117','Rappeler le rendez-vous de demain et vérifier que le patient viendra','Rappel : rendez-vous demain à 09h00','RAPPEL_1:18:APPEL','EN_ATTENTE',0,'2026-10-22 09:00:17',NULL,NULL,NULL,NULL,NULL,'2026-10-22 09:00:17');
/*!40000 ALTER TABLE `notification` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `parametre`
--

DROP TABLE IF EXISTS `parametre`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `parametre` (
  `cle` varchar(60) NOT NULL,
  `valeur` varchar(255) NOT NULL,
  `description` varchar(255) NOT NULL,
  `modifie_le` datetime NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  `modifie_par` int(10) unsigned DEFAULT NULL,
  PRIMARY KEY (`cle`),
  KEY `fk_param_compte` (`modifie_par`),
  CONSTRAINT `fk_param_compte` FOREIGN KEY (`modifie_par`) REFERENCES `compte_utilisateur` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `parametre`
--

LOCK TABLES `parametre` WRITE;
/*!40000 ALTER TABLE `parametre` DISABLE KEYS */;
INSERT INTO `parametre` VALUES ('agenda.horizon_generation_jours','56','Horizon de génération automatique des créneaux','2026-10-15 13:06:13',NULL),('code.validite_minutes','15','Validité d\'un code de vérification','2026-10-15 13:06:13',NULL),('message.jour_j','Présentez-vous 15 minutes avant l\'heure avec votre pièce d\'identité, votre carnet de santé et vos anciens examens.','Consigne donnée au patient et envoyée dans les emails','2026-10-15 13:06:13',NULL),('rappel.premier_heures','24','Premier rappel avant le RDV (heures)','2026-10-15 13:06:13',NULL),('rappel.second_heures','3','Second rappel avant le RDV (heures, 0 = désactivé)','2026-10-15 13:06:13',NULL),('rdv.delai_min_reservation_heures','2','Délai minimal entre la réservation et le début du RDV','2026-10-15 13:06:13',NULL),('rdv.horizon_reservation_jours','60','Pas de rendez-vous au-delà de ce nombre de jours','2026-10-15 13:06:13',NULL),('rdv.max_actifs_par_patient','3','Nombre maximal de RDV à venir par patient','2026-10-15 13:06:13',NULL),('securite.inactivite_minutes','15','Déconnexion automatique après inactivité','2026-10-15 13:06:13',NULL),('securite.max_tentatives','5','Échecs de connexion avant verrouillage','2026-10-15 13:06:13',NULL),('securite.verrouillage_minutes','15','Durée du verrouillage après trop d\'échecs','2026-10-15 13:06:13',NULL);
/*!40000 ALTER TABLE `parametre` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `patient`
--

DROP TABLE IF EXISTS `patient`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `patient` (
  `id` int(10) unsigned NOT NULL AUTO_INCREMENT,
  `nom` varchar(80) NOT NULL,
  `prenom` varchar(80) NOT NULL,
  `nom_naissance` varchar(80) DEFAULT NULL COMMENT 'Nom de jeune fille',
  `nom_normalise` varchar(80) NOT NULL COMMENT 'Majuscules, sans accents, espaces, apostrophes ni tirets (N''DIAYE = NDIAYE)',
  `prenom_normalise` varchar(80) NOT NULL,
  `date_naissance` date NOT NULL,
  `precision_naissance` enum('JOUR','ANNEE') NOT NULL DEFAULT 'JOUR' COMMENT 'ANNEE = « né vers 1960 »',
  `sexe` enum('M','F') NOT NULL,
  `telephone` varchar(16) NOT NULL,
  `email` varchar(190) DEFAULT NULL,
  `preference_contact` enum('APPEL','EMAIL') NOT NULL DEFAULT 'APPEL' COMMENT 'Comment prévenir le patient',
  `adresse` varchar(255) DEFAULT NULL,
  `commune` varchar(80) NOT NULL,
  `nin` varchar(20) DEFAULT NULL COMMENT 'N° d''identification nationale (CNI), optionnel',
  `profession` varchar(100) DEFAULT NULL,
  `contact_urgence_nom` varchar(120) DEFAULT NULL,
  `contact_urgence_tel` varchar(16) DEFAULT NULL,
  `contact_urgence_lien` varchar(40) DEFAULT NULL,
  `couverture_type` enum('AUCUNE','IPM','ASSURANCE','MUTUELLE','CMU','SESAME','AUTRE') NOT NULL DEFAULT 'AUCUNE',
  `couverture_organisme` varchar(120) DEFAULT NULL,
  `couverture_numero` varchar(60) DEFAULT NULL,
  `cree_le` datetime NOT NULL DEFAULT current_timestamp(),
  `maj_le` datetime NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_patient_nin` (`nin`),
  KEY `idx_patient_identite` (`nom_normalise`,`prenom_normalise`,`date_naissance`),
  KEY `idx_patient_tel` (`telephone`),
  CONSTRAINT `ck_patient_email` CHECK (`preference_contact` <> 'EMAIL' or `email` is not null)
) ENGINE=InnoDB AUTO_INCREMENT=25 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `patient`
--

LOCK TABLES `patient` WRITE;
/*!40000 ALTER TABLE `patient` DISABLE KEYS */;
INSERT INTO `patient` VALUES (1,'Thiam','Mame Diarra',NULL,'THIAM','MAMEDIARRA','1985-04-12','JOUR','F','+221770000201','patient@sunusante.test','EMAIL','Cité Lamy','Thiès',NULL,NULL,NULL,NULL,NULL,'IPM','IPM de démonstration',NULL,'2026-10-15 13:06:13','2026-10-15 13:06:13'),(2,'Ndoye','Ibrahima',NULL,'NDOYE','IBRAHIMA','1962-09-03','JOUR','M','+221770000202',NULL,'APPEL','Randoulène','Thiès',NULL,NULL,NULL,NULL,NULL,'AUCUNE',NULL,NULL,'2026-10-15 13:06:13','2026-10-15 13:06:13'),(3,'Faye','Awa',NULL,'FAYE','AWA','1950-01-01','ANNEE','F','+221770000203',NULL,'APPEL','Keur Mame El Hadji','Thiès',NULL,NULL,NULL,NULL,NULL,'AUCUNE',NULL,NULL,'2026-10-15 13:06:13','2026-10-15 13:06:13'),(4,'Seck','Adama',NULL,'SECK','ADAMA','2001-10-12','JOUR','M','+221761994984','seckmote@gmail.com','EMAIL','Rufisque Est','Rufisque',NULL,NULL,'Awa Seck','+221767847744',NULL,'AUCUNE',NULL,NULL,'2026-10-19 08:25:32','2026-10-19 08:25:32'),(5,'Diop','Aminata',NULL,'DIOP','AMINATA','1978-03-14','JOUR','F','+221770001101',NULL,'APPEL','Quartier Randoulène','Thiès',NULL,NULL,NULL,NULL,NULL,'IPM','IPM Sonatel',NULL,'2026-10-20 08:22:26','2026-10-20 08:22:26'),(6,'Fall','Moussa',NULL,'FALL','MOUSSA','1965-07-02','JOUR','M','+221770001102',NULL,'APPEL','Cité Malick Sy','Thiès',NULL,NULL,NULL,NULL,NULL,'SESAME',NULL,NULL,'2026-10-20 08:22:26','2026-10-20 08:22:26'),(7,'Sarr','Fatou',NULL,'SARR','FATOU','1990-11-21','JOUR','F','+221770001103',NULL,'APPEL','Quartier Médina Fall','Thiès',NULL,NULL,NULL,NULL,NULL,'MUTUELLE','Mutuelle de santé de Thiès',NULL,'2026-10-20 08:22:26','2026-10-20 08:22:26'),(8,'Ndiaye','Ousmane',NULL,'NDIAYE','OUSMANE','1984-01-09','JOUR','M','+221770001104',NULL,'APPEL','Quartier Keur Mame El Hadji','Tivaouane',NULL,NULL,NULL,NULL,NULL,'AUCUNE',NULL,NULL,'2026-10-20 08:22:26','2026-10-20 08:22:26'),(9,'Ba','Khadija',NULL,'BA','KHADIJA','2001-05-30','JOUR','F','+221770001105',NULL,'APPEL','Cité Lamy','Thiès',NULL,NULL,NULL,NULL,NULL,'ASSURANCE','AXA Assurances Sénégal',NULL,'2026-10-20 08:22:26','2026-10-20 08:22:26'),(10,'Mbaye','Cheikh',NULL,'MBAYE','CHEIKH','1958-09-17','JOUR','M','+221770001106',NULL,'APPEL','Quartier Grand Mbour','Mbour',NULL,NULL,NULL,NULL,NULL,'SESAME',NULL,NULL,'2026-10-20 08:22:26','2026-10-20 08:22:26'),(11,'Gueye','Rokhaya',NULL,'GUEYE','ROKHAYA','1995-02-12','JOUR','F','+221770001107',NULL,'APPEL','Quartier Nord','Thiès',NULL,NULL,NULL,NULL,NULL,'CMU',NULL,NULL,'2026-10-20 08:22:26','2026-10-20 08:22:26'),(12,'Sow','Abdoulaye',NULL,'SOW','ABDOULAYE','1972-12-03','JOUR','M','+221770001108',NULL,'APPEL','Quartier Sud Stade','Thiès',NULL,NULL,NULL,NULL,NULL,'IPM','IPM Senelec',NULL,'2026-10-20 08:22:26','2026-10-20 08:22:26'),(13,'Cissé','Mariama',NULL,'CISSE','MARIAMA','1988-06-25','JOUR','F','+221770001109',NULL,'APPEL','Quartier Escale','Khombole',NULL,NULL,NULL,NULL,NULL,'MUTUELLE','Mutuelle de santé de Khombole',NULL,'2026-10-20 08:22:26','2026-10-20 08:22:26'),(14,'Diouf','Pape',NULL,'DIOUF','PAPE','1969-04-08','JOUR','M','+221770001110',NULL,'APPEL','Cité Ballabey','Thiès',NULL,NULL,NULL,NULL,NULL,'AUCUNE',NULL,NULL,'2026-10-20 08:22:26','2026-10-20 08:22:26'),(15,'Seck','Ndèye',NULL,'SECK','NDEYE','2010-08-19','JOUR','F','+221770001111',NULL,'APPEL','Quartier Hersent','Thiès',NULL,NULL,NULL,NULL,NULL,'CMU',NULL,NULL,'2026-10-20 08:22:26','2026-10-20 08:22:26'),(16,'Kane','Ibrahima',NULL,'KANE','IBRAHIMA','1980-10-30','JOUR','M','+221770001112',NULL,'APPEL','Quartier Pout Centre','Pout',NULL,NULL,NULL,NULL,NULL,'IPM','IPM SDE',NULL,'2026-10-20 08:22:26','2026-10-20 08:22:26'),(17,'Faye','Astou',NULL,'FAYE','ASTOU','1993-01-27','JOUR','F','+221770001113',NULL,'APPEL','Quartier Diakhao','Thiès',NULL,NULL,NULL,NULL,NULL,'ASSURANCE','NSIA Assurances',NULL,'2026-10-20 08:22:26','2026-10-20 08:22:26'),(18,'Thiaw','Mamadou',NULL,'THIAW','MAMADOU','1955-03-05','JOUR','M','+221770001114',NULL,'APPEL','Quartier Thialy','Thiès',NULL,NULL,NULL,NULL,NULL,'SESAME',NULL,NULL,'2026-10-20 08:22:26','2026-10-20 08:22:26'),(19,'Diallo','Coumba',NULL,'DIALLO','COUMBA','1999-07-11','JOUR','F','+221770001115',NULL,'APPEL','Quartier Ndiaye Sylla','Tivaouane',NULL,NULL,NULL,NULL,NULL,'AUCUNE',NULL,NULL,'2026-10-20 08:22:26','2026-10-20 08:22:26'),(20,'Niang','Alioune',NULL,'NIANG','ALIOUNE','1976-11-16','JOUR','M','+221770001116',NULL,'APPEL','Cité Sones','Thiès',NULL,NULL,NULL,NULL,NULL,'IPM','IPM Ciments du Sahel',NULL,'2026-10-20 08:22:26','2026-10-20 08:22:26'),(21,'Sylla','Bineta',NULL,'SYLLA','BINETA','1987-09-09','JOUR','F','+221770001117',NULL,'APPEL','Quartier Médine','Mbour',NULL,NULL,NULL,NULL,NULL,'MUTUELLE','Mutuelle de santé de Mbour',NULL,'2026-10-20 08:22:26','2026-10-20 08:22:26'),(22,'Mboup','Serigne',NULL,'MBOUP','SERIGNE','2015-04-22','JOUR','M','+221770001118',NULL,'APPEL','Quartier Grand Thiès','Thiès',NULL,NULL,NULL,NULL,NULL,'CMU',NULL,NULL,'2026-10-20 08:22:26','2026-10-20 08:22:26'),(23,'Ndour','Awa',NULL,'NDOUR','AWA','1962-12-28','JOUR','F','+221770001119',NULL,'APPEL','Quartier Som','Thiès',NULL,NULL,NULL,NULL,NULL,'SESAME',NULL,NULL,'2026-10-20 08:22:26','2026-10-20 08:22:26'),(24,'Lo','Babacar',NULL,'LO','BABACAR','1991-02-14','JOUR','M','+221770001120',NULL,'APPEL','Quartier Thiénaba','Khombole',NULL,NULL,NULL,NULL,NULL,'AUCUNE',NULL,NULL,'2026-10-20 08:22:26','2026-10-20 08:22:26');
/*!40000 ALTER TABLE `patient` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `permission`
--

DROP TABLE IF EXISTS `permission`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `permission` (
  `code` varchar(50) NOT NULL,
  `libelle` varchar(150) NOT NULL,
  `donnee_medicale` tinyint(1) NOT NULL DEFAULT 0 COMMENT 'Jamais attribuable au rôle ADMIN (trigger)',
  PRIMARY KEY (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `permission`
--

LOCK TABLES `permission` WRITE;
/*!40000 ALTER TABLE `permission` DISABLE KEYS */;
INSERT INTO `permission` VALUES ('AGENDA_GERER','Gérer ses disponibilités et créneaux',0),('APPELS_GERER','Passer les appels de rappel aux patients',0),('AUDIT_VOIR','Consulter le journal d\'audit',0),('COMPTE_GERER','Gérer les comptes utilisateurs',0),('CONSULTATION_ECRIRE','Rédiger et clôturer une consultation',1),('DOSSIER_ADMIN_LIRE','Lire les données administratives d\'un dossier',0),('DOSSIER_FUSIONNER','Fusionner deux dossiers en doublon',0),('DOSSIER_MEDICAL_ECRIRE','Ajouter antécédents, allergies',1),('DOSSIER_MEDICAL_LIRE','Lire le contenu médical d\'un dossier',1),('IDENTITE_VERIFIER','Valider l\'identité d\'un patient sur pièce',0),('MEDECIN_GERER','Créer et modifier les médecins',0),('PARAMETRE_GERER','Modifier les paramètres du système',0),('PATIENT_GERER','Créer un dossier patient et modifier ses coordonnées',0),('RDV_CREER_SUIVI','Programmer un rendez-vous de suivi',0),('RDV_MARQUER_PRESENCE','Marquer l\'arrivée ou l\'absence d\'un patient',0),('RDV_RESERVER_POUR_AUTRUI','Prendre, déplacer ou annuler le rendez-vous d\'un patient',0),('RDV_VOIR_MEDECIN','Voir les rendez-vous de son agenda',0),('REFERENTIEL_GERER','Gérer spécialités, services, établissements',0),('STATS_VOIR','Voir les statistiques agrégées',0);
/*!40000 ALTER TABLE `permission` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `plage_disponibilite`
--

DROP TABLE IF EXISTS `plage_disponibilite`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `plage_disponibilite` (
  `id` int(10) unsigned NOT NULL AUTO_INCREMENT,
  `medecin_id` int(10) unsigned NOT NULL,
  `service_id` int(10) unsigned NOT NULL COMMENT 'Lieu de consultation',
  `jour_semaine` tinyint(3) unsigned NOT NULL COMMENT '1 = lundi … 7 = dimanche (ISO-8601)',
  `heure_debut` time NOT NULL,
  `heure_fin` time NOT NULL,
  `duree_creneau_min` smallint(5) unsigned NOT NULL,
  `valide_du` date NOT NULL,
  `valide_au` date DEFAULT NULL,
  `active` tinyint(1) NOT NULL DEFAULT 1,
  `cree_le` datetime NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  KEY `fk_plage_service` (`service_id`),
  KEY `idx_plage_medecin` (`medecin_id`,`active`,`jour_semaine`),
  CONSTRAINT `fk_plage_medecin` FOREIGN KEY (`medecin_id`) REFERENCES `medecin` (`id`),
  CONSTRAINT `fk_plage_service` FOREIGN KEY (`service_id`) REFERENCES `service` (`id`),
  CONSTRAINT `ck_plage_jour` CHECK (`jour_semaine` between 1 and 7),
  CONSTRAINT `ck_plage_heures` CHECK (`heure_fin` > `heure_debut`),
  CONSTRAINT `ck_plage_duree` CHECK (`duree_creneau_min` between 10 and 120),
  CONSTRAINT `ck_plage_dates` CHECK (`valide_au` is null or `valide_au` >= `valide_du`)
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `plage_disponibilite`
--

LOCK TABLES `plage_disponibilite` WRITE;
/*!40000 ALTER TABLE `plage_disponibilite` DISABLE KEYS */;
INSERT INTO `plage_disponibilite` VALUES (1,1,1,1,'08:00:00','12:00:00',30,'2026-10-15',NULL,1,'2026-10-15 13:06:13'),(2,1,1,3,'08:00:00','12:00:00',30,'2026-10-15',NULL,1,'2026-10-15 13:06:13'),(3,2,2,2,'08:30:00','12:30:00',20,'2026-10-15',NULL,1,'2026-10-15 13:06:13'),(4,2,2,4,'14:00:00','17:00:00',20,'2026-10-15',NULL,1,'2026-10-15 13:06:13'),(5,3,4,2,'14:00:00','18:00:00',30,'2026-10-15',NULL,1,'2026-10-15 13:06:13'),(6,4,3,1,'09:00:00','13:00:00',30,'2026-10-15',NULL,1,'2026-10-15 13:06:13'),(7,4,3,5,'09:00:00','12:00:00',30,'2026-10-15',NULL,1,'2026-10-15 13:06:13'),(8,5,5,3,'08:00:00','11:00:00',20,'2026-10-15',NULL,1,'2026-10-15 13:06:13'),(9,6,6,4,'08:00:00','12:00:00',30,'2026-10-15',NULL,1,'2026-10-15 13:06:13'),(10,7,7,4,'11:00:00','13:00:00',20,'2026-10-22',NULL,1,'2026-10-22 08:46:39'),(11,7,7,1,'08:30:00','12:30:00',20,'2026-10-22',NULL,1,'2026-10-22 08:46:39'),(12,7,7,2,'08:30:00','12:30:00',20,'2026-10-22',NULL,1,'2026-10-22 08:46:39');
/*!40000 ALTER TABLE `plage_disponibilite` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `prescription`
--

DROP TABLE IF EXISTS `prescription`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `prescription` (
  `id` int(10) unsigned NOT NULL AUTO_INCREMENT,
  `consultation_id` int(10) unsigned NOT NULL,
  `medicament` varchar(150) NOT NULL,
  `posologie` varchar(255) NOT NULL,
  `duree` varchar(60) DEFAULT NULL,
  `remarques` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_presc_consult` (`consultation_id`),
  CONSTRAINT `fk_presc_consult` FOREIGN KEY (`consultation_id`) REFERENCES `consultation` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `prescription`
--

LOCK TABLES `prescription` WRITE;
/*!40000 ALTER TABLE `prescription` DISABLE KEYS */;
INSERT INTO `prescription` VALUES (1,1,'Amoxicilline 1 g','1 comprimé matin et soir','7 jours',NULL),(2,1,'Paracétamol 500 mg','2 comprimés si fièvre, 3 fois par jour maximum','5 jours',NULL),(3,2,'Amlodipine 10 mg','1 comprimé le matin','1 mois',NULL),(4,4,'Metformine 850 mg','1 comprimé matin et soir au repas','3 mois',NULL),(5,7,'Bétaméthasone crème 0,05 %','1 application le soir sur les plaques','10 jours',NULL),(6,7,'Crème émolliente','Matin et soir sur les mains','1 mois',NULL),(7,8,'Doxycycline 100 mg','1 comprimé par jour au repas du soir','3 mois',NULL),(8,8,'Gel peroxyde de benzoyle 5 %','1 application le soir','3 mois',NULL),(9,9,'Calcipotriol + bétaméthasone pommade','1 application par jour sur les plaques','4 semaines',NULL),(10,10,'Éconazole crème 1 %','2 applications par jour','3 semaines',NULL);
/*!40000 ALTER TABLE `prescription` ENABLE KEYS */;
UNLOCK TABLES;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_general_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'NO_ZERO_IN_DATE,NO_ZERO_DATE,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
/*!50003 CREATE*/ /*!50017 DEFINER=`root`@`localhost`*/ /*!50003 TRIGGER trg_prescription_ins BEFORE INSERT ON prescription
FOR EACH ROW
BEGIN
    IF (SELECT statut FROM consultation WHERE id = NEW.consultation_id) = 'CLOTUREE' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Consultation cloturee : prescription non modifiable';
    END IF;
END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_general_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'NO_ZERO_IN_DATE,NO_ZERO_DATE,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
/*!50003 CREATE*/ /*!50017 DEFINER=`root`@`localhost`*/ /*!50003 TRIGGER trg_prescription_upd BEFORE UPDATE ON prescription
FOR EACH ROW
BEGIN
    IF (SELECT statut FROM consultation WHERE id = OLD.consultation_id) = 'CLOTUREE' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Consultation cloturee : prescription non modifiable';
    END IF;
END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_general_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'NO_ZERO_IN_DATE,NO_ZERO_DATE,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
/*!50003 CREATE*/ /*!50017 DEFINER=`root`@`localhost`*/ /*!50003 TRIGGER trg_prescription_del BEFORE DELETE ON prescription
FOR EACH ROW
BEGIN
    IF (SELECT statut FROM consultation WHERE id = OLD.consultation_id) = 'CLOTUREE' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Consultation cloturee : prescription non modifiable';
    END IF;
END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;

--
-- Table structure for table `rendez_vous`
--

DROP TABLE IF EXISTS `rendez_vous`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `rendez_vous` (
  `id` int(10) unsigned NOT NULL AUTO_INCREMENT,
  `reference` char(8) NOT NULL COMMENT 'Code court à dicter : K7M2QX9A',
  `dossier_id` int(10) unsigned NOT NULL,
  `medecin_id` int(10) unsigned NOT NULL,
  `creneau_id` int(10) unsigned NOT NULL,
  `creneau_actif_id` int(10) unsigned DEFAULT NULL,
  `debut` datetime NOT NULL COMMENT 'Copie du créneau (historique)',
  `fin` datetime NOT NULL,
  `type` enum('PREMIERE_CONSULTATION','SUIVI','CONTROLE') NOT NULL DEFAULT 'PREMIERE_CONSULTATION',
  `origine` enum('ACCUEIL','MEDECIN') NOT NULL COMMENT 'Pris au guichet / par téléphone, ou suivi programmé par le médecin',
  `statut` enum('CONFIRME','ARRIVE','EN_CONSULTATION','TERMINE','ANNULE_PATIENT','ANNULE_MEDECIN','REPORTE','A_REPROGRAMMER','ABSENT') NOT NULL DEFAULT 'CONFIRME',
  `motif_patient` varchar(255) DEFAULT NULL COMMENT 'Donnée potentiellement clinique : jamais dans les emails ni côté admin',
  `consultation_origine_id` int(10) unsigned DEFAULT NULL COMMENT 'Pour un RDV de suivi',
  `remplace_rdv_id` int(10) unsigned DEFAULT NULL COMMENT 'Pour un report ou une reprogrammation',
  `prioritaire_jusqua` datetime DEFAULT NULL COMMENT 'RDV à reprogrammer : priorité de choix jusqu''à cette date',
  `cree_par` int(10) unsigned NOT NULL,
  `arrive_le` datetime DEFAULT NULL,
  `annule_le` datetime DEFAULT NULL,
  `annule_par` int(10) unsigned DEFAULT NULL,
  `motif_annulation` varchar(255) DEFAULT NULL,
  `cree_le` datetime NOT NULL DEFAULT current_timestamp(),
  `maj_le` datetime NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_rdv_reference` (`reference`),
  UNIQUE KEY `uk_rdv_creneau_actif` (`creneau_actif_id`),
  UNIQUE KEY `uk_rdv_remplace` (`remplace_rdv_id`),
  KEY `fk_rdv_creneau` (`creneau_id`,`medecin_id`),
  KEY `fk_rdv_cree_par` (`cree_par`),
  KEY `fk_rdv_annule_par` (`annule_par`),
  KEY `idx_rdv_medecin_debut` (`medecin_id`,`debut`),
  KEY `idx_rdv_dossier_statut` (`dossier_id`,`statut`,`debut`),
  KEY `idx_rdv_statut_debut` (`statut`,`debut`),
  KEY `fk_rdv_consult_origine` (`consultation_origine_id`),
  CONSTRAINT `fk_rdv_annule_par` FOREIGN KEY (`annule_par`) REFERENCES `compte_utilisateur` (`id`),
  CONSTRAINT `fk_rdv_consult_origine` FOREIGN KEY (`consultation_origine_id`) REFERENCES `consultation` (`id`),
  CONSTRAINT `fk_rdv_cree_par` FOREIGN KEY (`cree_par`) REFERENCES `compte_utilisateur` (`id`),
  CONSTRAINT `fk_rdv_creneau` FOREIGN KEY (`creneau_id`, `medecin_id`) REFERENCES `creneau` (`id`, `medecin_id`),
  CONSTRAINT `fk_rdv_dossier` FOREIGN KEY (`dossier_id`) REFERENCES `dossier_patient` (`id`),
  CONSTRAINT `fk_rdv_medecin` FOREIGN KEY (`medecin_id`) REFERENCES `medecin` (`id`),
  CONSTRAINT `fk_rdv_remplace` FOREIGN KEY (`remplace_rdv_id`) REFERENCES `rendez_vous` (`id`),
  CONSTRAINT `ck_rdv_actif` CHECK (`creneau_actif_id` is null or `creneau_actif_id` = `creneau_id`),
  CONSTRAINT `ck_rdv_statut_creneau` CHECK (`statut` in ('CONFIRME','ARRIVE','EN_CONSULTATION','TERMINE','ABSENT') = (`creneau_actif_id` is not null))
) ENGINE=InnoDB AUTO_INCREMENT=32 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `rendez_vous`
--

LOCK TABLES `rendez_vous` WRITE;
/*!40000 ALTER TABLE `rendez_vous` DISABLE KEYS */;
INSERT INTO `rendez_vous` VALUES (1,'5Y9KKA3Q',4,1,9,9,'2026-10-21 08:00:00','2026-10-21 08:30:00','PREMIERE_CONSULTATION','ACCUEIL','EN_CONSULTATION','Douleurs thoraciques depuis 2 semaines',NULL,NULL,NULL,8,'2026-10-21 13:47:49',NULL,NULL,NULL,'2026-10-19 08:27:29','2026-10-21 22:06:16'),(2,'AXM7VC6E',5,2,140,140,'2026-10-20 10:30:00','2026-10-20 10:50:00','PREMIERE_CONSULTATION','ACCUEIL','TERMINE','Consultation',NULL,NULL,NULL,8,'2026-10-20 08:22:27',NULL,NULL,NULL,'2026-10-20 08:22:26','2026-10-20 18:12:57'),(3,'NWHPBU9N',6,2,141,141,'2026-10-20 10:50:00','2026-10-20 11:10:00','PREMIERE_CONSULTATION','ACCUEIL','TERMINE','Contrôle',NULL,NULL,NULL,8,'2026-10-20 08:22:27',NULL,NULL,NULL,'2026-10-20 08:22:27','2026-10-20 18:12:57'),(4,'2EX66ECU',7,2,142,142,'2026-10-20 11:10:00','2026-10-20 11:30:00','PREMIERE_CONSULTATION','ACCUEIL','TERMINE','Douleurs thoraciques',NULL,NULL,NULL,8,'2026-10-20 18:12:57',NULL,NULL,NULL,'2026-10-20 08:22:27','2026-10-20 18:12:57'),(5,'ZX6THUKW',8,2,143,143,'2026-10-20 11:30:00','2026-10-20 11:50:00','PREMIERE_CONSULTATION','ACCUEIL','ABSENT','Suivi du traitement',NULL,NULL,NULL,8,NULL,NULL,NULL,NULL,'2026-10-20 08:22:27','2026-10-20 18:12:57'),(6,'KV3KJ26G',9,3,293,293,'2026-10-20 14:00:00','2026-10-20 14:30:00','PREMIERE_CONSULTATION','ACCUEIL','TERMINE','Bilan annuel',NULL,NULL,NULL,8,'2026-10-20 08:22:27',NULL,NULL,NULL,'2026-10-20 08:22:27','2026-10-20 18:12:57'),(7,'HNHM7UPE',10,3,294,294,'2026-10-20 14:30:00','2026-10-20 15:00:00','PREMIERE_CONSULTATION','ACCUEIL','TERMINE','Fièvre persistante',NULL,NULL,NULL,8,'2026-10-20 18:12:57',NULL,NULL,NULL,'2026-10-20 08:22:27','2026-10-20 18:12:57'),(8,'KPD67F6M',11,3,295,295,'2026-10-20 15:00:00','2026-10-20 15:30:00','PREMIERE_CONSULTATION','ACCUEIL','ABSENT','Avis spécialisé',NULL,NULL,NULL,8,NULL,NULL,NULL,NULL,'2026-10-20 08:22:27','2026-10-20 18:12:57'),(9,'8KS9AZWP',12,3,296,296,'2026-10-20 15:30:00','2026-10-20 16:00:00','PREMIERE_CONSULTATION','ACCUEIL','ABSENT','Consultation',NULL,NULL,NULL,8,NULL,NULL,NULL,NULL,'2026-10-20 08:22:27','2026-10-20 18:12:57'),(10,'H6NW437M',13,1,10,10,'2026-10-21 08:30:00','2026-10-21 09:00:00','PREMIERE_CONSULTATION','ACCUEIL','ABSENT','Contrôle',NULL,NULL,NULL,8,NULL,NULL,NULL,NULL,'2026-10-20 08:22:27','2026-10-22 08:52:15'),(11,'Z3J765C4',14,1,11,11,'2026-10-21 09:00:00','2026-10-21 09:30:00','PREMIERE_CONSULTATION','ACCUEIL','ABSENT','Douleurs thoraciques',NULL,NULL,NULL,8,NULL,NULL,NULL,NULL,'2026-10-20 08:22:27','2026-10-22 08:52:15'),(12,'5M6KNBBY',15,5,469,469,'2026-10-21 08:00:00','2026-10-21 08:20:00','PREMIERE_CONSULTATION','ACCUEIL','ABSENT','Suivi du traitement',NULL,NULL,NULL,8,NULL,NULL,NULL,NULL,'2026-10-20 08:22:27','2026-10-22 08:52:15'),(13,'K85UU9HD',16,5,470,470,'2026-10-21 08:20:00','2026-10-21 08:40:00','PREMIERE_CONSULTATION','ACCUEIL','ABSENT','Bilan annuel',NULL,NULL,NULL,8,NULL,NULL,NULL,NULL,'2026-10-20 08:22:27','2026-10-22 08:52:15'),(14,'D4DCRRNU',17,2,146,146,'2026-10-22 14:00:00','2026-10-22 14:20:00','PREMIERE_CONSULTATION','ACCUEIL','CONFIRME','Fièvre persistante',NULL,NULL,NULL,8,NULL,NULL,NULL,NULL,'2026-10-20 08:22:27','2026-10-20 08:22:27'),(15,'939JBEHD',18,2,147,147,'2026-10-22 14:20:00','2026-10-22 14:40:00','PREMIERE_CONSULTATION','ACCUEIL','CONFIRME','Avis spécialisé',NULL,NULL,NULL,8,NULL,NULL,NULL,NULL,'2026-10-20 08:22:27','2026-10-20 08:22:27'),(16,'TPHNUWRM',19,6,541,541,'2026-10-22 08:00:00','2026-10-22 08:30:00','PREMIERE_CONSULTATION','ACCUEIL','CONFIRME','Consultation',NULL,NULL,NULL,8,NULL,NULL,NULL,NULL,'2026-10-20 08:22:27','2026-10-20 08:22:27'),(17,'Q2EA4W6C',20,6,542,542,'2026-10-22 08:30:00','2026-10-22 09:00:00','PREMIERE_CONSULTATION','ACCUEIL','CONFIRME','Contrôle',NULL,NULL,NULL,8,NULL,NULL,NULL,NULL,'2026-10-20 08:22:27','2026-10-20 08:22:27'),(18,'9J38DP9E',21,4,371,371,'2026-10-23 09:00:00','2026-10-23 09:30:00','PREMIERE_CONSULTATION','ACCUEIL','CONFIRME','Douleurs thoraciques',NULL,NULL,NULL,8,NULL,NULL,NULL,NULL,'2026-10-20 08:22:27','2026-10-20 08:22:27'),(19,'7R4H2ZRS',22,4,372,372,'2026-10-23 09:30:00','2026-10-23 10:00:00','PREMIERE_CONSULTATION','ACCUEIL','CONFIRME','Suivi du traitement',NULL,NULL,NULL,8,NULL,NULL,NULL,NULL,'2026-10-20 08:22:27','2026-10-20 08:22:27'),(20,'M5WCRP3N',5,2,151,151,'2026-10-22 15:40:00','2026-10-22 16:00:00','SUIVI','MEDECIN','CONFIRME',NULL,1,NULL,NULL,3,NULL,NULL,NULL,NULL,'2026-10-20 18:12:57','2026-10-20 18:12:57'),(21,'XF673SA3',6,2,218,218,'2026-11-17 08:30:00','2026-11-17 08:50:00','SUIVI','ACCUEIL','CONFIRME','Rendez-vous de suivi',2,NULL,NULL,8,NULL,NULL,NULL,NULL,'2026-10-20 18:12:58','2026-10-20 18:12:58'),(22,'9FGSDPWN',20,7,656,656,'2026-10-22 11:00:00','2026-10-22 11:20:00','PREMIERE_CONSULTATION','ACCUEIL','TERMINE','Eczéma des mains',NULL,NULL,NULL,8,'2026-10-22 08:46:39',NULL,NULL,NULL,'2026-10-22 08:46:39','2026-10-22 08:46:40'),(23,'D628BMAF',21,7,657,657,'2026-10-22 11:20:00','2026-10-22 11:40:00','PREMIERE_CONSULTATION','ACCUEIL','TERMINE','Acné sévère',NULL,NULL,NULL,8,'2026-10-22 08:46:40',NULL,NULL,NULL,'2026-10-22 08:46:39','2026-10-22 08:46:40'),(24,'5RH2HMA2',22,7,658,658,'2026-10-22 11:40:00','2026-10-22 12:00:00','PREMIERE_CONSULTATION','ACCUEIL','TERMINE','Plaques de psoriasis',NULL,NULL,NULL,8,'2026-10-22 08:46:40',NULL,NULL,NULL,'2026-10-22 08:46:39','2026-10-22 08:46:40'),(25,'892JX5D5',23,7,659,659,'2026-10-22 12:00:00','2026-10-22 12:20:00','PREMIERE_CONSULTATION','ACCUEIL','TERMINE','Mycose du pied',NULL,NULL,NULL,8,'2026-10-22 08:46:40',NULL,NULL,NULL,'2026-10-22 08:46:39','2026-10-22 08:46:40'),(26,'JM9A4TVB',24,7,660,660,'2026-10-22 12:20:00','2026-10-22 12:40:00','PREMIERE_CONSULTATION','ACCUEIL','TERMINE','Grain de beauté qui change',NULL,NULL,NULL,8,'2026-10-22 08:46:40',NULL,NULL,NULL,'2026-10-22 08:46:39','2026-10-22 08:46:40'),(27,'DHQW8B9R',19,7,661,661,'2026-10-22 12:40:00','2026-10-22 13:00:00','PREMIERE_CONSULTATION','ACCUEIL','CONFIRME','Démangeaisons et urticaire',NULL,NULL,NULL,8,NULL,NULL,NULL,NULL,'2026-10-22 08:46:39','2026-10-22 08:46:39'),(28,'TUQ7MF4Z',16,7,704,704,'2026-10-26 08:30:00','2026-10-26 08:50:00','PREMIERE_CONSULTATION','ACCUEIL','CONFIRME','Taches sur le visage',NULL,NULL,NULL,8,NULL,NULL,NULL,NULL,'2026-10-22 08:46:39','2026-10-22 08:46:39'),(29,'U7TWH5HP',17,7,706,706,'2026-10-26 09:10:00','2026-10-26 09:30:00','PREMIERE_CONSULTATION','ACCUEIL','CONFIRME','Chute de cheveux',NULL,NULL,NULL,8,NULL,NULL,NULL,NULL,'2026-10-22 08:46:39','2026-10-22 08:46:39'),(30,'PQSGXM9V',18,7,708,708,'2026-10-26 09:50:00','2026-10-26 10:10:00','PREMIERE_CONSULTATION','ACCUEIL','CONFIRME','Verrues',NULL,NULL,NULL,8,NULL,NULL,NULL,NULL,'2026-10-22 08:46:39','2026-10-22 08:46:39'),(31,'VQKA7UYD',20,7,668,668,'2026-11-05 11:00:00','2026-11-05 11:20:00','SUIVI','MEDECIN','CONFIRME',NULL,7,NULL,NULL,10,NULL,NULL,NULL,NULL,'2026-10-22 08:46:40','2026-10-22 08:46:40');
/*!40000 ALTER TABLE `rendez_vous` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `role`
--

DROP TABLE IF EXISTS `role`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `role` (
  `id` tinyint(3) unsigned NOT NULL,
  `code` varchar(20) NOT NULL,
  `libelle` varchar(60) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `role`
--

LOCK TABLES `role` WRITE;
/*!40000 ALTER TABLE `role` DISABLE KEYS */;
INSERT INTO `role` VALUES (2,'MEDECIN','Médecin spécialiste'),(3,'ADMIN','Administrateur'),(4,'ACCUEIL','Agent d\'accueil');
/*!40000 ALTER TABLE `role` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `role_permission`
--

DROP TABLE IF EXISTS `role_permission`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `role_permission` (
  `role_id` tinyint(3) unsigned NOT NULL,
  `permission_code` varchar(50) NOT NULL,
  PRIMARY KEY (`role_id`,`permission_code`),
  KEY `fk_rp_perm` (`permission_code`),
  CONSTRAINT `fk_rp_perm` FOREIGN KEY (`permission_code`) REFERENCES `permission` (`code`),
  CONSTRAINT `fk_rp_role` FOREIGN KEY (`role_id`) REFERENCES `role` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `role_permission`
--

LOCK TABLES `role_permission` WRITE;
/*!40000 ALTER TABLE `role_permission` DISABLE KEYS */;
INSERT INTO `role_permission` VALUES (2,'AGENDA_GERER'),(2,'CONSULTATION_ECRIRE'),(2,'DOSSIER_ADMIN_LIRE'),(2,'DOSSIER_MEDICAL_ECRIRE'),(2,'DOSSIER_MEDICAL_LIRE'),(2,'IDENTITE_VERIFIER'),(2,'RDV_CREER_SUIVI'),(2,'RDV_MARQUER_PRESENCE'),(2,'RDV_VOIR_MEDECIN'),(3,'AUDIT_VOIR'),(3,'COMPTE_GERER'),(3,'DOSSIER_ADMIN_LIRE'),(3,'DOSSIER_FUSIONNER'),(3,'MEDECIN_GERER'),(3,'PARAMETRE_GERER'),(3,'REFERENTIEL_GERER'),(3,'STATS_VOIR'),(4,'APPELS_GERER'),(4,'DOSSIER_ADMIN_LIRE'),(4,'IDENTITE_VERIFIER'),(4,'PATIENT_GERER'),(4,'RDV_MARQUER_PRESENCE'),(4,'RDV_RESERVER_POUR_AUTRUI');
/*!40000 ALTER TABLE `role_permission` ENABLE KEYS */;
UNLOCK TABLES;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_general_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'NO_ZERO_IN_DATE,NO_ZERO_DATE,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
/*!50003 CREATE*/ /*!50017 DEFINER=`root`@`localhost`*/ /*!50003 TRIGGER trg_role_permission_admin BEFORE INSERT ON role_permission
FOR EACH ROW
BEGIN
    IF (SELECT code FROM role WHERE id = NEW.role_id) = 'ADMIN'
       AND (SELECT donnee_medicale FROM permission WHERE code = NEW.permission_code) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Permission medicale interdite au role ADMIN';
    END IF;
END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_general_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'NO_ZERO_IN_DATE,NO_ZERO_DATE,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
/*!50003 CREATE*/ /*!50017 DEFINER=`root`@`localhost`*/ /*!50003 TRIGGER trg_role_permission_admin_upd BEFORE UPDATE ON role_permission
FOR EACH ROW
BEGIN
    IF (SELECT code FROM role WHERE id = NEW.role_id) = 'ADMIN'
       AND (SELECT donnee_medicale FROM permission WHERE code = NEW.permission_code) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Permission medicale interdite au role ADMIN';
    END IF;
END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;

--
-- Table structure for table `service`
--

DROP TABLE IF EXISTS `service`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `service` (
  `id` int(10) unsigned NOT NULL AUTO_INCREMENT,
  `etablissement_id` int(10) unsigned NOT NULL,
  `nom` varchar(120) NOT NULL,
  `localisation` varchar(150) DEFAULT NULL COMMENT 'Bâtiment, étage, porte : affiché au patient',
  `telephone` varchar(20) DEFAULT NULL,
  `actif` tinyint(1) NOT NULL DEFAULT 1,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_service` (`etablissement_id`,`nom`),
  CONSTRAINT `fk_service_etab` FOREIGN KEY (`etablissement_id`) REFERENCES `etablissement` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `service`
--

LOCK TABLES `service` WRITE;
/*!40000 ALTER TABLE `service` DISABLE KEYS */;
INSERT INTO `service` VALUES (1,1,'Cardiologie','Bâtiment B, rez-de-chaussée, porte 4',NULL,1),(2,1,'Pédiatrie','Bâtiment A, 1er étage',NULL,1),(3,1,'Gynécologie-Obstétrique','Pavillon Mère-Enfant',NULL,1),(4,1,'Endocrinologie','Bâtiment B, 1er étage, porte 12',NULL,1),(5,2,'Ophtalmologie','Aile Est, consultation externe',NULL,1),(6,2,'Médecine interne','Aile Ouest, porte 2',NULL,1),(7,1,'Dermatologie','Bâtiment C, porte 3',NULL,1);
/*!40000 ALTER TABLE `service` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `specialite`
--

DROP TABLE IF EXISTS `specialite`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `specialite` (
  `id` int(10) unsigned NOT NULL AUTO_INCREMENT,
  `code` varchar(30) NOT NULL,
  `libelle` varchar(100) NOT NULL,
  `description` varchar(255) DEFAULT NULL COMMENT 'Aide au patient en mots simples',
  `mots_cles` varchar(500) DEFAULT NULL COMMENT 'Symptômes courants pour la recherche : « cœur, tension, essoufflement »',
  `sensible` tinyint(1) NOT NULL DEFAULT 0 COMMENT 'Emails anonymisés (R-NOT-3)',
  `active` tinyint(1) NOT NULL DEFAULT 1,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_specialite_code` (`code`),
  UNIQUE KEY `uk_specialite_libelle` (`libelle`)
) ENGINE=InnoDB AUTO_INCREMENT=18 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `specialite`
--

LOCK TABLES `specialite` WRITE;
/*!40000 ALTER TABLE `specialite` DISABLE KEYS */;
INSERT INTO `specialite` VALUES (1,'CARDIO','Cardiologie','Cœur, tension artérielle, douleurs thoraciques, essoufflement','coeur cœur tension hypertension palpitations essoufflement douleur poitrine thorax malaise',0,1),(2,'PEDIA','Pédiatrie','Santé des enfants de 0 à 15 ans','enfant bébé nourrisson vaccin croissance fièvre enfant',0,1),(3,'GYNECO','Gynécologie-Obstétrique','Suivi de grossesse, santé de la femme','grossesse enceinte accouchement règles femme prénatal contraception',0,1),(4,'MEDINT','Médecine interne','Maladies générales, bilans, diagnostic difficile','bilan fatigue fièvre amaigrissement maladie chronique généraliste',0,1),(5,'ENDOC','Endocrinologie-Diabétologie','Diabète, thyroïde, hormones','diabète sucre glycémie thyroïde goitre hormones poids obésité',0,1),(6,'OPHTA','Ophtalmologie','Yeux, vue, lunettes','yeux œil oeil vue lunettes vision cataracte glaucome',0,1),(7,'ORL','ORL','Oreilles, nez, gorge','oreille nez gorge sinus angine audition surdité ronflement',0,1),(8,'DERMATO','Dermatologie','Peau, cheveux, ongles','peau bouton démangeaison eczéma cheveux ongles tache',0,1),(9,'NEURO','Neurologie','Maux de tête, AVC, épilepsie, nerfs','tête migraine maux de tête avc paralysie épilepsie convulsions vertige',0,1),(10,'PNEUMO','Pneumologie','Poumons, asthme, toux persistante','poumon toux asthme respiration essoufflement tuberculose',0,1),(11,'GASTRO','Gastro-entérologie','Estomac, intestins, foie','ventre estomac intestin foie digestion diarrhée constipation hépatite ulcère',0,1),(12,'RHUMATO','Rhumatologie','Articulations, dos, os','articulation genou dos rhumatisme arthrose os douleurs',0,1),(13,'TRAUMA','Traumatologie-Orthopédie','Fractures, entorses, chirurgie des os','fracture entorse os accident chute genou épaule',0,1),(14,'UROLOGIE','Urologie','Reins, vessie, prostate','urine prostate vessie rein calcul',0,1),(15,'NEPHRO','Néphrologie','Maladies des reins, dialyse','rein reins insuffisance rénale dialyse',0,1),(16,'PSY','Psychiatrie','Santé mentale','stress angoisse dépression sommeil santé mentale',1,1),(17,'INFECTIO','Maladies infectieuses','Infections, maladies tropicales','infection paludisme palu fièvre typhoïde',1,1);
/*!40000 ALTER TABLE `specialite` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `suivi_a_programmer`
--

DROP TABLE IF EXISTS `suivi_a_programmer`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `suivi_a_programmer` (
  `id` int(10) unsigned NOT NULL AUTO_INCREMENT,
  `consultation_id` int(10) unsigned NOT NULL,
  `dossier_id` int(10) unsigned NOT NULL,
  `medecin_id` int(10) unsigned NOT NULL,
  `a_partir_du` date NOT NULL COMMENT 'Date souhaitée par le médecin',
  `rendez_vous_id` int(10) unsigned DEFAULT NULL COMMENT 'Rendez-vous pris par l''accueil',
  `programme_le` datetime DEFAULT NULL,
  `cree_le` datetime NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_suivi_consultation` (`consultation_id`),
  KEY `fk_suivi_dossier` (`dossier_id`),
  KEY `fk_suivi_medecin` (`medecin_id`),
  KEY `idx_suivi_en_attente` (`rendez_vous_id`,`a_partir_du`),
  CONSTRAINT `fk_suivi_consultation` FOREIGN KEY (`consultation_id`) REFERENCES `consultation` (`id`),
  CONSTRAINT `fk_suivi_dossier` FOREIGN KEY (`dossier_id`) REFERENCES `dossier_patient` (`id`),
  CONSTRAINT `fk_suivi_medecin` FOREIGN KEY (`medecin_id`) REFERENCES `medecin` (`id`),
  CONSTRAINT `fk_suivi_rdv` FOREIGN KEY (`rendez_vous_id`) REFERENCES `rendez_vous` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `suivi_a_programmer`
--

LOCK TABLES `suivi_a_programmer` WRITE;
/*!40000 ALTER TABLE `suivi_a_programmer` DISABLE KEYS */;
INSERT INTO `suivi_a_programmer` VALUES (1,2,6,2,'2026-11-17',21,'2026-10-20 18:12:58','2026-10-20 18:12:57'),(2,8,21,7,'2027-01-21',NULL,NULL,'2026-10-22 08:46:40'),(3,9,22,7,'2026-11-05',NULL,NULL,'2026-10-22 08:46:40'),(4,10,23,7,'2027-04-22',NULL,NULL,'2026-10-22 08:46:40');
/*!40000 ALTER TABLE `suivi_a_programmer` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping routines for database 'sunusante'
--
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-10-22  9:02:06
