package sn.sunusante.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import sn.sunusante.Contexte;
import sn.sunusante.model.Enumerations.Role;
import sn.sunusante.model.Exceptions.AuthentificationException;
import sn.sunusante.model.Exceptions.RegleMetierException;
import sn.sunusante.model.Exceptions.ValidationException;
import sn.sunusante.notification.CanalEmail;
import sn.sunusante.notification.ConsoleEmailSender;
import sn.sunusante.notification.NotificationWorker;
import sn.sunusante.util.Permission;
import sn.sunusante.util.Session;
import sn.sunusante.support.BaseDeTest;
import sn.sunusante.support.HorlogeTest;
import sn.sunusante.support.JeuDeDonnees;

import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Connexion du personnel (accueil, médecins, administration), verrouillage, choix et oubli du mot de passe. */
class ConnexionTest {

    private static final String MDP = JeuDeDonnees.MDP;

    private HorlogeTest horloge;
    private ConsoleEmailSender boite;
    private Contexte ctx;
    private NotificationWorker worker;

    @BeforeEach
    void preparer() throws Exception {
        horloge = BaseDeTest.horloge();
        boite = new ConsoleEmailSender();
        ctx = BaseDeTest.nouveauContexte(horloge, boite);
        JeuDeDonnees.installer(ctx);
        worker = new NotificationWorker(ctx.tx, ctx.notificationsRepo, boite, horloge, null);
    }

    @AfterEach
    void fermer() {
        worker.close();
        ctx.close();
    }

    private String dernierCode(String email) {
        worker.cycle();
        CanalEmail.Message m = boite.envoyes().stream().filter(e -> e.destinataire().equals(email))
                .reduce((a, b) -> b).orElseThrow();
        Matcher c = Pattern.compile("\\b(\\d{6})\\b").matcher(m.texte());
        assertTrue(c.find(), "code présent dans l'email");
        return c.group(1);
    }

    @Test
    void chaqueRoleOuvreSaSessionAvecSesPermissions() {
        Session accueil = ctx.auth.connecter("accueil@test.sn", MDP);
        assertEquals(Role.ACCUEIL, accueil.role());
        assertEquals("Khady Sow", accueil.nomAffiche());
        assertTrue(accueil.peut(Permission.PATIENT_GERER) && accueil.peut(Permission.APPELS_GERER));
        assertFalse(accueil.peut(Permission.DOSSIER_MEDICAL_LIRE), "l'accueil ne lit jamais le contenu médical");

        JeuDeDonnees.connecter(ctx, "dr1@test.sn");
        Session medecin = ctx.session.exiger();
        assertEquals(Role.MEDECIN, medecin.role());
        assertTrue(medecin.peut(Permission.CONSULTATION_ECRIRE));
        assertFalse(medecin.peut(Permission.PATIENT_GERER));

        JeuDeDonnees.connecter(ctx, "admin@test.sn");
        Session admin = ctx.session.exiger();
        assertEquals(Role.ADMIN, admin.role());
        assertFalse(admin.peut(Permission.RDV_RESERVER_POUR_AUTRUI));
        assertFalse(admin.peut(Permission.DOSSIER_MEDICAL_LIRE));
    }

    @Test
    void injectionSqlSansEffet() throws Exception {
        long comptes = BaseDeTest.compter("SELECT COUNT(*) FROM compte_utilisateur");
        assertThrows(AuthentificationException.class, () -> ctx.auth.connecter("' OR '1'='1' -- ", "' OR '1'='1"));
        assertEquals(comptes, BaseDeTest.compter("SELECT COUNT(*) FROM compte_utilisateur"));
    }

    @Test
    void verrouillageCinqMinutesApresCinqEchecs() throws Exception {
        for (int i = 0; i < 5; i++) {
            AuthentificationException e = assertThrows(AuthentificationException.class,
                    () -> ctx.auth.connecter("dr1@test.sn", "mauvais mot de passe"));
            assertEquals(AuthService.ECHEC_CONNEXION, e.getMessage(), "message identique à un email inconnu");
        }
        // Verrouillé : même le bon mot de passe est refusé, avec le même message
        AuthentificationException e = assertThrows(AuthentificationException.class, () -> ctx.auth.connecter("dr1@test.sn", MDP));
        assertEquals(AuthService.ECHEC_CONNEXION, e.getMessage());
        horloge.avancer(Duration.ofMinutes(4));
        assertThrows(AuthentificationException.class, () -> ctx.auth.connecter("dr1@test.sn", MDP), "encore bloqué à 4 min");
        horloge.avancer(Duration.ofMinutes(1).plusSeconds(1));
        // Blocage terminé : une nouvelle erreur ne rebloque pas aussitôt (5 nouveaux essais)
        assertThrows(AuthentificationException.class, () -> ctx.auth.connecter("dr1@test.sn", "mauvais mot de passe"));
        assertNotNull(ctx.auth.connecter("dr1@test.sn", MDP));
        assertEquals(0, BaseDeTest.compter("SELECT tentatives_echouees FROM compte_utilisateur WHERE email = 'dr1@test.sn'"));
        assertTrue(BaseDeTest.compter("SELECT COUNT(*) FROM journal_audit WHERE action='CONNEXION' AND resultat='ECHEC'") >= 6);
    }

    @Test
    void compteSuspenduRefuse() throws Exception {
        BaseDeTest.sql("UPDATE compte_utilisateur SET statut = 'SUSPENDU' WHERE email = 'dr2@test.sn'");
        AuthentificationException e = assertThrows(AuthentificationException.class, () -> ctx.auth.connecter("dr2@test.sn", MDP));
        assertTrue(e.getMessage().contains("pas disponible"), e.getMessage());
    }

    @Test
    void motDePasseOublie() throws Exception {
        ctx.auth.demanderReinitialisation("inconnu@test.sn"); // aucune erreur : pas d'énumération
        ctx.auth.demanderReinitialisation("dr1@test.sn");
        String code = dernierCode("dr1@test.sn");
        assertThrows(ValidationException.class, () -> ctx.auth.reinitialiser("dr1@test.sn", code, "court"));
        ctx.auth.reinitialiser("dr1@test.sn", code, "nouvelle phrase secrete du matin");
        assertThrows(AuthentificationException.class, () -> ctx.auth.connecter("dr1@test.sn", MDP));
        assertNotNull(ctx.auth.connecter("dr1@test.sn", "nouvelle phrase secrete du matin"));
        // Le code est à usage unique
        assertThrows(AuthentificationException.class, () -> ctx.auth.reinitialiser("dr1@test.sn", code, "encore une autre phrase"));
    }

    @Test
    void lAgentCreeParLAdministrateurChangeSonMotDePasseProvisoireAuPremierAcces() {
        JeuDeDonnees.connecter(ctx, "admin@test.sn");
        ctx.admin.creerAgentAccueil("fatou", "ndiaye", "f.ndiaye@test.sn", "77 555 44 33", "provisoire de l'accueil");
        ctx.auth.deconnecter();
        worker.cycle();
        assertTrue(boite.envoyes().stream().anyMatch(m -> m.destinataire().equals("f.ndiaye@test.sn")
                && m.texte().contains("mot de passe provisoire") && !m.texte().contains("provisoire de l'accueil")));
        // Le mot de passe provisoire n'ouvre pas l'espace : il faut d'abord choisir le sien
        assertThrows(sn.sunusante.model.Exceptions.ChangementMotDePasseRequisException.class,
                () -> ctx.auth.connecter("f.ndiaye@test.sn", "provisoire de l'accueil"));
        Session premiere = ctx.auth.premierAcces("f.ndiaye@test.sn", "provisoire de l'accueil", "le baobab de la place de France");
        assertEquals(Role.ACCUEIL, premiere.role());
        ctx.auth.deconnecter();
        Session s = ctx.auth.connecter("f.ndiaye@test.sn", "le baobab de la place de France");
        assertEquals(Role.ACCUEIL, s.role());
        assertEquals("Fatou Ndiaye", s.nomAffiche());
    }

    @Test
    void limiteDeTroisCodesParHeure() {
        ctx.auth.demanderReinitialisation("dr2@test.sn");
        ctx.auth.demanderReinitialisation("dr2@test.sn");
        ctx.auth.demanderReinitialisation("dr2@test.sn");
        assertThrows(RegleMetierException.class, () -> ctx.auth.demanderReinitialisation("dr2@test.sn"));
        horloge.avancer(Duration.ofMinutes(61));
        ctx.auth.demanderReinitialisation("dr2@test.sn");
    }
}
