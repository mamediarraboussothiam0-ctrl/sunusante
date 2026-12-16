package sn.sunusante.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import sn.sunusante.Contexte;
import sn.sunusante.model.Enumerations.PrecisionNaissance;
import sn.sunusante.model.Enumerations.Role;
import sn.sunusante.model.Enumerations.Sexe;
import sn.sunusante.model.Exceptions.AccesRefuseException;
import sn.sunusante.model.Exceptions.AuthentificationException;
import sn.sunusante.model.Exceptions.RegleMetierException;
import sn.sunusante.model.Exceptions.ValidationException;
import sn.sunusante.notification.ConsoleEmailSender;
import sn.sunusante.notification.NotificationWorker;
import sn.sunusante.dao.AdminRepository.LigneAudit;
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
    void lAdministrateurCorrigeUneErreurDeSaisieSurUnMedecin() throws Exception {
        long cardio = BaseDeTest.compter("SELECT id FROM specialite WHERE code = 'CARDIO'");
        long id = ctx.admin.creerMedecin(new AdminService.DemandeMedecin("Dr", "Ousmane", "Sar", "o.sarr@gmail.com",
                "77 555 44 33", "ORD-123", cardio, 1, 20, "provisoire du lundi matin"));
        ctx.admin.creerAgentAccueil("Awa", "Diop", "a.diop@gmail.com", null, "provisoire du lundi matin");

        // Le « 12 » oublié dans l'email et le nom mal écrit sont corrigés ; nouveau provisoire : jamais connecté
        ctx.admin.modifierMedecin(id, new AdminService.DemandeMedecin("Dr", "Ousmane", "Sarr", "O.Sarr12@gmail.com",
                "77 555 44 33", "ORD-123", cardio, 1, 30, "provisoire du mardi soir"));
        assertEquals("Sarr", BaseDeTest.texte("SELECT nom FROM medecin WHERE id = " + id));
        assertEquals(30, BaseDeTest.compter("SELECT duree_consultation_min FROM medecin WHERE id = " + id));
        assertEquals("o.sarr12@gmail.com", BaseDeTest.texte("SELECT c.email FROM compte_utilisateur c "
                + "JOIN medecin m ON m.compte_id = c.id WHERE m.id = " + id));
        assertEquals(1, BaseDeTest.compter("SELECT COUNT(*) FROM journal_audit WHERE action = 'MODIFICATION_MEDECIN'"));

        // Email déjà utilisé par un autre compte : refusé ; champs invalides : refusés comme à la création
        assertThrows(RegleMetierException.class, () -> ctx.admin.modifierMedecin(id, new AdminService.DemandeMedecin("Dr",
                "Ousmane", "Sarr", "a.diop@gmail.com", null, null, cardio, 1, 30, null)));
        assertThrows(ValidationException.class, () -> ctx.admin.modifierMedecin(id, new AdminService.DemandeMedecin("Dr",
                "", "Sarr", "pas-un-email", null, null, cardio, 1, 30, null)));

        // Le nouveau provisoire ouvre la première connexion ; une fois connecté, le mot de passe appartient au médecin
        ctx.auth.deconnecter();
        assertThrows(sn.sunusante.model.Exceptions.ChangementMotDePasseRequisException.class,
                () -> ctx.auth.connecter("o.sarr12@gmail.com", "provisoire du mardi soir"));
        ctx.auth.premierAcces("o.sarr12@gmail.com", "provisoire du mardi soir", "stethoscope et blouse blanche");
        ctx.auth.deconnecter();
        JeuDeDonnees.connecter(ctx, "admin@test.sn");
        assertThrows(RegleMetierException.class, () -> ctx.admin.modifierMedecin(id, new AdminService.DemandeMedecin("Dr",
                "Ousmane", "Sarr", "o.sarr12@gmail.com", null, null, cardio, 1, 30, "autre provisoire du soir")));
        // Sans mot de passe, la modification reste possible
        ctx.admin.modifierMedecin(id, new AdminService.DemandeMedecin("Pr", "Ousmane", "Sarr", "o.sarr12@gmail.com",
                "77 555 44 33", "ORD-124", cardio, 1, 30, ""));
        assertEquals("Pr", BaseDeTest.texte("SELECT titre FROM medecin WHERE id = " + id));
    }

    @Test
    void lAdministrateurCorrigeUneErreurDeSaisieSurUnAgentDAccueil() throws Exception {
        long agent = ctx.admin.creerAgentAccueil("Fatou", "Diaw", "f.diaw@gmail.com", null, "provisoire du lundi matin");
        ctx.admin.modifierAgentAccueil(agent, "Fatou", "Diaw", "f.diaw12@gmail.com", "77 111 22 33", "");
        assertEquals("f.diaw12@gmail.com", BaseDeTest.texte("SELECT email FROM compte_utilisateur WHERE id = " + agent));
        ctx.admin.modifierAgentAccueil(agent, "Fatou", "Ndiaw", "f.diaw12@gmail.com", null, null);
        assertEquals("Ndiaw", BaseDeTest.texte("SELECT nom FROM administrateur WHERE compte_id = " + agent));
        assertEquals(2, BaseDeTest.compter("SELECT COUNT(*) FROM journal_audit WHERE action = 'MODIFICATION_AGENT_ACCUEIL'"));
        // Seuls les comptes d'agents d'accueil passent par ce formulaire
        long admin = BaseDeTest.compter("SELECT id FROM compte_utilisateur WHERE email = 'admin@test.sn'");
        assertThrows(RegleMetierException.class, () -> ctx.admin.modifierAgentAccueil(admin, "X", "Y", "x.y@gmail.com", null, null));
    }

    @Test
    void creationDUnMedecinAvecMotDePasseProvisoireChangeAuPremierAcces() throws Exception {
        long cardio = BaseDeTest.compter("SELECT id FROM specialite WHERE code = 'CARDIO'");
        long id = ctx.admin.creerMedecin(new AdminService.DemandeMedecin("Dr", "ousmane", "SARR", "O.Sarr@Gmail.com",
                "77 555 44 33", "ORD-123", cardio, 1, 20, "provisoire du lundi matin"));
        assertEquals("EN_ATTENTE_VERIFICATION", BaseDeTest.texte("SELECT statut FROM compte_utilisateur WHERE email = 'o.sarr@gmail.com'"));
        assertTrue(BaseDeTest.texte("SELECT mot_de_passe_hash FROM compte_utilisateur WHERE email = 'o.sarr@gmail.com'").startsWith("$2"),
                "le mot de passe provisoire est haché, jamais en clair");
        assertEquals("Ousmane", BaseDeTest.texte("SELECT prenom FROM medecin WHERE id = " + id));
        assertThrows(RegleMetierException.class, () -> ctx.admin.creerMedecin(new AdminService.DemandeMedecin("Dr", "Autre", "Personne",
                "o.sarr@gmail.com", null, null, cardio, 1, 30, "provisoire du lundi matin")), "email déjà utilisé");
        assertThrows(ValidationException.class, () -> ctx.admin.creerMedecin(new AdminService.DemandeMedecin("Dr", "", "X",
                "pas-un-email", null, null, cardio, 1, 7, "provisoire du lundi matin")));
        assertThrows(ValidationException.class, () -> ctx.admin.creerMedecin(new AdminService.DemandeMedecin("Dr", "Awa", "Ba",
                "a.ba@gmail.com", null, null, cardio, 1, 20, "court")), "mot de passe provisoire trop court");

        // L'email ne contient jamais le mot de passe provisoire
        NotificationWorker w = new NotificationWorker(ctx.tx, ctx.notificationsRepo, boite, horloge, null);
        w.cycle();
        assertTrue(boite.envoyes().get(0).texte().contains("mot de passe provisoire"));
        assertFalse(boite.envoyes().get(0).texte().contains("provisoire du lundi matin"));
        ctx.auth.deconnecter();

        // Première connexion : le mot de passe provisoire n'ouvre pas de session, il faut d'abord choisir le sien
        assertThrows(AuthentificationException.class, () -> ctx.auth.connecter("o.sarr@gmail.com", "mauvais mot de passe"));
        assertThrows(sn.sunusante.model.Exceptions.ChangementMotDePasseRequisException.class,
                () -> ctx.auth.connecter("o.sarr@gmail.com", "provisoire du lundi matin"));
        assertThrows(ValidationException.class, () -> ctx.auth.premierAcces("o.sarr@gmail.com", "provisoire du lundi matin",
                "provisoire du lundi matin"), "le nouveau doit être différent du provisoire");
        assertThrows(AuthentificationException.class, () -> ctx.auth.premierAcces("o.sarr@gmail.com", "faux provisoire",
                "stethoscope et blouse blanche"), "provisoire faux");
        assertEquals(Role.MEDECIN, ctx.auth.premierAcces("o.sarr@gmail.com", "provisoire du lundi matin",
                "stethoscope et blouse blanche").role());
        assertEquals("ACTIF", BaseDeTest.texte("SELECT statut FROM compte_utilisateur WHERE email = 'o.sarr@gmail.com'"));
        ctx.auth.deconnecter();
        // Le provisoire ne marche plus ; le nouveau, oui
        assertThrows(AuthentificationException.class, () -> ctx.auth.connecter("o.sarr@gmail.com", "provisoire du lundi matin"));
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
        List<LigneAudit> l = ctx.admin.journal(aujourdhui.minusDays(1), aujourdhui.plusDays(1), "MODIFICATION_PARAMETRE", null, null);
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
