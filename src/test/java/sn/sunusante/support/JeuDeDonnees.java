package sn.sunusante.support;

import sn.sunusante.Contexte;
import sn.sunusante.util.PasswordHasher;

/**
 * Jeu de données commun aux tests (horloge : lundi 5 octobre 2026, 09h00) :
 * <ul>
 *   <li>médecin 1 : Dr Cheikh Diallo (cardiologie), lundi et mardi 08h–12h / 30 min — dr1@test.sn ;</li>
 *   <li>médecin 2 : Dr Fatou Kane (psychiatrie, sensible), mardi 14h–16h — dr2@test.sn ;</li>
 *   <li>patients : Awa Fall (dossier 1, awa@test.sn), Modou Ba (dossier 2, modou@test.sn) ;</li>
 *   <li>administrateur : admin@test.sn.</li>
 * </ul>
 * Tous les comptes ont le mot de passe {@link #MDP}.
 */
public final class JeuDeDonnees {

    public static final String MDP = "mangue verte sous la pluie";

    private JeuDeDonnees() {
    }

    public static void installer(Contexte ctx) throws Exception {
        String h = new PasswordHasher(4).hacher(MDP);
        BaseDeTest.sql(
                "INSERT INTO etablissement (code, nom, ville) VALUES ('HSJD', 'Hôpital Saint Jean de Dieu', 'Thiès')",
                "INSERT INTO service (etablissement_id, nom, localisation) VALUES (1, 'Cardiologie', 'Bâtiment B, porte 4')",
                "INSERT INTO service (etablissement_id, nom) VALUES (1, 'Psychiatrie')",
                "INSERT INTO compte_utilisateur (email, mot_de_passe_hash, role_id, statut) VALUES "
                        + "('dr1@test.sn', '" + h + "', 2, 'ACTIF'), ('dr2@test.sn', '" + h + "', 2, 'ACTIF'), "
                        + "('accueil@test.sn', '" + h + "', 4, 'ACTIF'), ('admin@test.sn', '" + h + "', 3, 'ACTIF')",
                "INSERT INTO medecin (compte_id, nom, prenom, specialite_id, service_id) VALUES "
                        + "(1, 'Diallo', 'Cheikh', (SELECT id FROM specialite WHERE code = 'CARDIO'), 1), "
                        + "(2, 'Kane', 'Fatou', (SELECT id FROM specialite WHERE code = 'PSY'), 2)",
                // Awa est prévenue par email, Modou par un appel de l'accueil (pas d'adresse email)
                "INSERT INTO patient (nom, prenom, nom_normalise, prenom_normalise, date_naissance, sexe, telephone, email, "
                        + "preference_contact, commune) VALUES "
                        + "('Fall', 'Awa', 'FALL', 'AWA', '1990-01-01', 'F', '+221771234567', 'awa@test.sn', 'EMAIL', 'Thiès'), "
                        + "('Ba', 'Modou', 'BA', 'MODOU', '1985-01-01', 'M', '+221771234568', NULL, 'APPEL', 'Thiès')",
                "INSERT INTO dossier_patient (patient_id, origine, numero_dossier) VALUES "
                        + "(1, 'ACCUEIL', 'SS-000001-8'), (2, 'ACCUEIL', 'SS-000002-6')",
                "INSERT INTO administrateur (compte_id, nom, prenom, fonction) VALUES (3, 'Sow', 'Khady', 'Agent d''accueil'), "
                        + "(4, 'Diop', 'Abdou', NULL)",
                "INSERT INTO plage_disponibilite (medecin_id, service_id, jour_semaine, heure_debut, heure_fin, duree_creneau_min, valide_du) VALUES "
                        + "(1, 1, 1, '08:00', '12:00', 30, '2026-10-01'), (1, 1, 2, '08:00', '12:00', 30, '2026-10-01'), "
                        + "(2, 2, 2, '14:00', '16:00', 30, '2026-10-01')");
        ctx.agenda.genererPourTous();
    }

    public static long creneau(long medecin, java.time.LocalDateTime debut) throws Exception {
        return BaseDeTest.compter("SELECT id FROM creneau WHERE medecin_id = " + medecin + " AND debut = '" + debut + "'");
    }

    /** Patients du jeu de données (identifiants en base). */
    public static final long AWA = 1;
    public static final long MODOU = 2;

    public static void connecter(Contexte ctx, String email) {
        ctx.auth.deconnecter();
        ctx.auth.connecter(email, MDP);
    }
}
