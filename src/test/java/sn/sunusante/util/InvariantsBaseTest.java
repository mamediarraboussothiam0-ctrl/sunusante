package sn.sunusante.util;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import sn.sunusante.support.BaseDeTest;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Invariants garantis PAR LA BASE (triggers, contraintes), indépendamment du code Java :
 * ils tiennent même si quelqu'un modifie les données depuis phpMyAdmin.
 */
class InvariantsBaseTest {

    @BeforeAll
    static void preparer() throws SQLException {
        BaseDeTest.recreer();
        BaseDeTest.sql(
                "INSERT INTO etablissement (code, nom, ville) VALUES ('HSJD', 'Hôpital test', 'Thiès')",
                "INSERT INTO service (etablissement_id, nom) VALUES (1, 'Cardiologie')",
                "INSERT INTO compte_utilisateur (email, mot_de_passe_hash, role_id, statut) VALUES ('dr@test.sn', 'x', 2, 'ACTIF')",
                "INSERT INTO compte_utilisateur (email, mot_de_passe_hash, role_id, statut) VALUES ('accueil@test.sn', 'x', 4, 'ACTIF')",
                "INSERT INTO medecin (compte_id, nom, prenom, specialite_id, service_id) VALUES (1, 'Diallo', 'Cheikh', 1, 1)",
                "INSERT INTO patient (nom, prenom, nom_normalise, prenom_normalise, date_naissance, sexe, telephone, commune) "
                        + "VALUES ('Fall', 'Awa', 'FALL', 'AWA', '1990-01-01', 'F', '+221771234567', 'Thiès')",
                "INSERT INTO dossier_patient (patient_id, origine, numero_dossier) VALUES (1, 'ACCUEIL', 'SS-000001-8')",
                "INSERT INTO creneau (medecin_id, service_id, debut, fin, debut_actif, statut) "
                        + "VALUES (1, 1, '2026-10-12 08:00', '2026-10-12 08:30', '2026-10-12 08:00', 'LIBRE')");
    }

    @Test
    void numeroDeDossierImmuable() {
        SQLException e = assertThrows(SQLException.class,
                () -> BaseDeTest.sql("UPDATE dossier_patient SET numero_dossier = 'SS-000002-6' WHERE id = 1"));
        assertEquals("45000", e.getSQLState());
    }

    @Test
    void adminNePeutPasRecevoirDePermissionMedicale() {
        assertThrows(SQLException.class,
                () -> BaseDeTest.sql("INSERT INTO role_permission VALUES (3, 'CONSULTATION_ECRIRE')"));
    }

    @Test
    void unSeulRendezVousActifParCreneau() throws SQLException {
        BaseDeTest.sql("INSERT INTO rendez_vous (reference, dossier_id, medecin_id, creneau_id, creneau_actif_id, debut, fin, origine, cree_par) "
                + "VALUES ('AAAA0001', 1, 1, 1, 1, '2026-10-12 08:00', '2026-10-12 08:30', 'ACCUEIL', 2)");
        SQLException e = assertThrows(SQLException.class, () -> BaseDeTest.sql(
                "INSERT INTO rendez_vous (reference, dossier_id, medecin_id, creneau_id, creneau_actif_id, debut, fin, origine, cree_par) "
                        + "VALUES ('AAAA0002', 1, 1, 1, 1, '2026-10-12 08:00', '2026-10-12 08:30', 'ACCUEIL', 2)"));
        assertEquals(1062, e.getErrorCode(), "doublon refusé par l'index unique");
        // Un RDV actif doit occuper son créneau ; un RDV annulé doit le libérer
        assertThrows(SQLException.class, () -> BaseDeTest.sql(
                "UPDATE rendez_vous SET statut = 'ANNULE_PATIENT' WHERE reference = 'AAAA0001'"));
        BaseDeTest.sql("UPDATE rendez_vous SET statut = 'ANNULE_PATIENT', creneau_actif_id = NULL WHERE reference = 'AAAA0001'");
        BaseDeTest.sql("INSERT INTO rendez_vous (reference, dossier_id, medecin_id, creneau_id, creneau_actif_id, debut, fin, origine, cree_par) "
                + "VALUES ('AAAA0003', 1, 1, 1, 1, '2026-10-12 08:00', '2026-10-12 08:30', 'ACCUEIL', 2)");
    }

    @Test
    void creneauSupprimeNeBloquePasUneRegeneration() throws SQLException {
        BaseDeTest.sql("INSERT INTO creneau (medecin_id, service_id, debut, fin, debut_actif) "
                + "VALUES (1, 1, '2026-10-19 08:00', '2026-10-19 08:30', '2026-10-19 08:00')");
        assertThrows(SQLException.class, () -> BaseDeTest.sql("INSERT INTO creneau (medecin_id, service_id, debut, fin, debut_actif) "
                + "VALUES (1, 1, '2026-10-19 08:00', '2026-10-19 08:20', '2026-10-19 08:00')"));
        BaseDeTest.sql("UPDATE creneau SET statut = 'SUPPRIME', debut_actif = NULL WHERE debut = '2026-10-19 08:00'");
        BaseDeTest.sql("INSERT INTO creneau (medecin_id, service_id, debut, fin, debut_actif) "
                + "VALUES (1, 1, '2026-10-19 08:00', '2026-10-19 08:20', '2026-10-19 08:00')");
        assertEquals(2, BaseDeTest.compter("SELECT COUNT(*) FROM creneau WHERE debut = '2026-10-19 08:00'"));
    }

    @Test
    void consultationClotureeNonModifiable() throws SQLException {
        BaseDeTest.sql("INSERT INTO consultation (dossier_id, medecin_id, debut, motif) VALUES (1, 1, '2026-10-12 08:05', 'Contrôle')",
                "INSERT INTO prescription (consultation_id, medicament, posologie) VALUES (1, 'Amlodipine 5 mg', '1 cp/jour')",
                "UPDATE consultation SET statut = 'CLOTUREE', cloturee_le = '2026-10-12 08:25' WHERE id = 1");
        assertThrows(SQLException.class, () -> BaseDeTest.sql("UPDATE consultation SET diagnostic = 'modifié' WHERE id = 1"));
        assertThrows(SQLException.class, () -> BaseDeTest.sql("DELETE FROM prescription WHERE consultation_id = 1"));
        assertThrows(SQLException.class, () -> BaseDeTest.sql(
                "INSERT INTO prescription (consultation_id, medicament, posologie) VALUES (1, 'Autre', '1/j')"));
        BaseDeTest.sql("INSERT INTO consultation_addendum (consultation_id, medecin_id, texte) VALUES (1, 1, 'Précision ajoutée')");
        assertTrue(BaseDeTest.compter("SELECT COUNT(*) FROM consultation_addendum") >= 1);
    }

    @Test
    void preferenceEmailExigeUneAdresse() {
        assertThrows(SQLException.class, () -> BaseDeTest.sql("UPDATE patient SET preference_contact = 'EMAIL' WHERE id = 1"));
    }

    @Test
    void dossierValideExigeUneIdentiteVerifiee() {
        assertThrows(SQLException.class, () -> BaseDeTest.sql("UPDATE dossier_patient SET statut = 'VALIDE' WHERE id = 1"));
    }
}
