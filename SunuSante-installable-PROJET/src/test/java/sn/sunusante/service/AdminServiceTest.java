package sn.sunusante.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import sn.sunusante.Contexte;
import sn.sunusante.domain.Enumerations.PrecisionNaissance;
import sn.sunusante.domain.Enumerations.Role;
import sn.sunusante.domain.Enumerations.Sexe;
import sn.sunusante.domain.Exceptions.AccesRefuseException;
import sn.sunusante.domain.Exceptions.AuthentificationException;
import sn.sunusante.domain.Exceptions.RegleMetierException;
import sn.sunusante.domain.Exceptions.ValidationException;
import sn.sunusante.notification.ConsoleEmailSender;
import sn.sunusante.notification.NotificationWorker;
import sn.sunusante.repository.AdminRepository.LigneAudit;
import sn.sunusante.support.BaseDeTest;
import sn.sunusante.support.HorlogeTest;
import sn.sunusante.support.JeuDeDonnees;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Sprint 6 — administration. */
class AdminServiceTest {

    private HorlogeTest horloge;
    private ConsoleEmailSender boite;
    private Contexte ctx;

    @BeforeEach
    void preparer() throws Exception {
        horloge = BaseDeTest.horloge();
        boite = new ConsoleEmailSender();
        ctx = BaseDeTest.nouveauContexte(horloge, boite);
        JeuDeDonnees.installer(ctx);
        JeuDeDonnees.connecter(ctx, "admin@test.sn");
    }

    @AfterEach
    void fermer() {
        ctx.close();
    }

    @Test
    void creationDUnMedecinQuiActiveLuiMemeSonCompte() throws Exception {
        long cardio = BaseDeTest.compter("SELECT id FROM specialite WHERE code = 'CARDIO'");
        long id = ctx.admin.creerMedecin(new AdminService.DemandeMedecin("Dr", "ousmane", "SARR", "O.Sarr@Gmail.com",
                "77 555 44 33", "ORD-123", cardio, 1, 20));
        assertEquals("EN_ATTENTE_VERIFICATION", BaseDeTest.texte("SELECT statut FROM compte_utilisateur WHERE email = 'o.sarr@gmail.com'"));
        assertEquals(null, BaseDeTest.texte("SELECT mot_de_passe_hash FROM compte_utilisateur WHERE email = 'o.sarr@gmail.com'"),
                "l'administrateur ne fixe jamais le mot de passe");
        assertEquals("Ousmane", BaseDeTest.texte("SELECT prenom FROM medecin WHERE id = " + id));
        assertThrows(RegleMetierException.class, () -> ctx.admin.creerMedecin(new AdminService.DemandeMedecin("Dr", "Autre", "Personne",
                "o.sarr@gmail.com", null, null, cardio, 1, 30)), "email déjà utilisé");
        assertThrows(ValidationException.class, () -> ctx.admin.creerMedecin(new AdminService.DemandeMedecin("Dr", "", "X",
                "pas-un-email", null, null, cardio, 1, 7)));

        // Le médecin active son compte avec « mot de passe oublié »
        NotificationWorker w = new NotificationWorker(ctx.tx, ctx.notificationsRepo, boite, horloge, null);
        w.cycle();
        assertTrue(boite.envoyes().get(0).texte().contains("Mot de passe oublié"));
        ctx.auth.deconnecter();
        assertThrows(AuthentificationException.class, () -> ctx.auth.connecter("o.sarr@gmail.com", ""));
        ctx.auth.demanderReinitialisation("o.sarr@gmail.com");
        w.cycle();
        Matcher m = Pattern.compile("\\b(\\d{6})\\b").matcher(boite.envoyes().get(boite.envoyes().size() - 1).texte());
        assertTrue(m.find());
        ctx.auth.reinitialiser("o.sarr@gmail.com", m.group(1), "stethoscope et blouse blanche");
        assertEquals(Role.MEDECIN, ctx.auth.connecter("o.sarr@gmail.com", "stethoscope et blouse blanche").role());
        w.close();
    }

    @Test
    void statistiquesEtListes() throws Exception {
        JeuDeDonnees.connecter(ctx, "accueil@test.sn");
        ctx.reservation.reserver(JeuDeDonnees.AWA, JeuDeDonnees.creneau(1, LocalDate.of(2026, 10, 5).atTime(11, 0)), null);
        JeuDeDonnees.connecter(ctx, "admin@test.sn");
        var stats = ctx.admin.statistiques();
        assertEquals(1, stats.rdvAujourdhui());
        assertEquals(1, stats.rdvSemaine());
        assertEquals(2, stats.patients());
        assertEquals("Cardiologie", stats.delais().get(0).specialite());
        assertEquals(2, ctx.admin.medecins().size());
        assertEquals(1, ctx.admin.medecins().stream().filter(x -> x.nom().equals("Cheikh Diallo")).findFirst().orElseThrow().rdvAVenir());
        assertEquals(1, ctx.admin.comptes("khady").size());
        assertEquals("Khady Sow", ctx.admin.comptes("accueil").get(0).nom());
    }

    @Test
    void referentiels() throws Exception {
        long id = ctx.admin.creerSpecialite("Médecine du sport", "Blessures du sportif", "genou sport", false);
        assertThrows(RegleMetierException.class, () -> ctx.admin.creerSpecialite("Médecine du sport", null, null, false));
        ctx.admin.modifierSpecialite(id, true, true);
        assertEquals(1, BaseDeTest.compter("SELECT sensible FROM specialite WHERE id = " + id));
        ctx.admin.creerService(1, "Médecine du sport", "Bâtiment C");
        assertThrows(RegleMetierException.class, () -> ctx.admin.creerService(1, "Médecine du sport", null));
        assertEquals(3, ctx.admin.services().size());
    }

    @Test
    void suspensionDUnCompte() throws Exception {
        long awa = BaseDeTest.compter("SELECT id FROM compte_utilisateur WHERE email = 'accueil@test.sn'");
        long moi = BaseDeTest.compter("SELECT id FROM compte_utilisateur WHERE email = 'admin@test.sn'");
        ctx.admin.suspendre(awa);
        assertThrows(RegleMetierException.class, () -> ctx.admin.suspendre(moi));
        ctx.auth.deconnecter();
        AuthentificationException e = assertThrows(AuthentificationException.class, () -> ctx.auth.connecter("accueil@test.sn", JeuDeDonnees.MDP));
        assertTrue(e.getMessage().contains("administration"));
        JeuDeDonnees.connecter(ctx, "admin@test.sn");
        ctx.admin.reactiver(awa);
        ctx.auth.deconnecter();
        ctx.auth.connecter("accueil@test.sn", JeuDeDonnees.MDP);
    }

    @Test
    void doublons() throws Exception {
        // L'agent a créé un second dossier « Awa Fall » en confirmant qu'il s'agissait d'une autre personne
        JeuDeDonnees.connecter(ctx, "accueil@test.sn");
        ctx.patientsAccueil.creer(new PatientService.Demande("Awa", "Fall", LocalDate.of(1990, 1, 1), PrecisionNaissance.JOUR,
                Sexe.F, "76 999 99 99", null, sn.sunusante.domain.Enumerations.PreferenceContact.APPEL, "Thiès", null, null,
                null, null, null, null, true), true);
        JeuDeDonnees.connecter(ctx, "admin@test.sn");
        var liste = ctx.admin.doublons();
        assertEquals(1, liste.size());
        assertEquals("Awa Fall", liste.get(0).recent().nom());
        assertEquals("SS-000001-8", liste.get(0).existant().numero());
        ctx.admin.fusionnerDoublon(liste.get(0).id());
        assertEquals("FUSIONNE", BaseDeTest.texte("SELECT statut FROM dossier_patient WHERE id = " + liste.get(0).recent().dossierId()));
        assertTrue(ctx.admin.doublons().isEmpty());
        assertThrows(RegleMetierException.class, () -> ctx.admin.ecarterDoublon(liste.get(0).id()), "déjà traité");
    }

    @Test
    void parametresValidesEtPrisEnCompte() throws Exception {
        ctx.admin.modifierParametre(ParametreService.MAX_RDV_ACTIFS, "5");
        assertEquals(5, ctx.parametres.entier(ParametreService.MAX_RDV_ACTIFS, 3), "cache rechargé");
        assertThrows(RegleMetierException.class, () -> ctx.admin.modifierParametre(ParametreService.MAX_RDV_ACTIFS, "0"));
        assertThrows(RegleMetierException.class, () -> ctx.admin.modifierParametre(ParametreService.MAX_RDV_ACTIFS, "trois"));
        assertThrows(RegleMetierException.class, () -> ctx.admin.modifierParametre("inconnu", "1"));
        ctx.admin.modifierParametre(ParametreService.MESSAGE_JOUR_J, "Venez 20 minutes avant.");
        assertEquals("Venez 20 minutes avant.", ctx.parametres.texte(ParametreService.MESSAGE_JOUR_J, ""));
    }

    @Test
    void journalDAuditFiltreEtExportSansFormule() throws Exception {
        ctx.admin.modifierParametre(ParametreService.MAX_RDV_ACTIFS, "4");
        LocalDate aujourdhui = LocalDate.now(); // horodatage du journal = horloge de la base
        List<LigneAudit> l = ctx.admin.journal(aujourdhui.minusDays(1), aujourdhui.plusDays(1), "PARAMETRE", null, null);
        assertEquals(1, l.size());
        assertEquals("admin@test.sn", l.get(0).compte());
        String csv = AdminService.enCsv(List.of(new LigneAudit(LocalDateTime.now(), "x@test.sn", "ADMIN", "=HYPERLINK(\"http://x\")",
                null, null, "SUCCES", "+cmd", "poste")));
        assertTrue(csv.contains("\"'=HYPERLINK(\"\"http://x\"\")\""), csv);
        assertTrue(csv.contains("\"'+cmd\""));
        Path f = Files.createTempFile("audit", ".csv");
        Files.writeString(f, csv);
        assertFalse(Files.readString(f).isEmpty());
        Files.delete(f);
    }

    @Test
    void lAdministrateurNAccedeJamaisAuContenuMedical() {
        assertThrows(AccesRefuseException.class, () -> ctx.consultations.dossier(1));
        assertThrows(AccesRefuseException.class, () -> ctx.consultations.journee(LocalDate.now(horloge)));
        assertThrows(AccesRefuseException.class, () -> ctx.consultations.mesPatients(null));
        // Et l'accueil n'accède pas à l'administration
        JeuDeDonnees.connecter(ctx, "accueil@test.sn");
        assertThrows(AccesRefuseException.class, () -> ctx.admin.statistiques());
        assertThrows(AccesRefuseException.class, () -> ctx.admin.comptes(null));
    }
}
