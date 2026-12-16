package sn.sunusante.ui;

import javafx.scene.Parent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import sn.sunusante.Contexte;
import sn.sunusante.notification.ConsoleEmailSender;
import sn.sunusante.support.BaseDeTest;
import sn.sunusante.support.DialoguesPrevus;
import sn.sunusante.support.Fx;
import sn.sunusante.support.JeuDeDonnees;
import sn.sunusante.support.NavigationEspion;
import sn.sunusante.support.TachesImmediates;
import sn.sunusante.ui.accueil.AppelsController;
import sn.sunusante.ui.accueil.EspaceAccueilController;
import sn.sunusante.ui.accueil.FichePatientController;
import sn.sunusante.ui.accueil.JourneeController;
import sn.sunusante.ui.accueil.NavigationAccueil;
import sn.sunusante.ui.accueil.NouveauPatientController;
import sn.sunusante.ui.accueil.PatientsController;
import sn.sunusante.ui.accueil.PrendreRdvController;
import sn.sunusante.ui.accueil.SuivisController;
import sn.sunusante.ui.admin.AuditController;
import sn.sunusante.ui.admin.ComptesController;
import sn.sunusante.ui.admin.DoublonsController;
import sn.sunusante.ui.admin.EspaceAdminController;
import sn.sunusante.ui.admin.MedecinsController;
import sn.sunusante.ui.admin.ParametresController;
import sn.sunusante.ui.admin.ReferentielsController;
import sn.sunusante.ui.admin.TableauBordController;
import sn.sunusante.ui.auth.ConnexionController;
import sn.sunusante.ui.auth.MotDePasseOublieController;
import sn.sunusante.ui.medecin.AgendaController;
import sn.sunusante.ui.medecin.ConsultationController;
import sn.sunusante.ui.medecin.DisponibilitesController;
import sn.sunusante.ui.medecin.DossierPatientController;
import sn.sunusante.ui.medecin.EspaceMedecinController;
import sn.sunusante.ui.medecin.JourneeMedecinController;
import sn.sunusante.ui.medecin.MesPatientsController;
import sn.sunusante.ui.medecin.NavigationMedecin;
import sn.sunusante.ui.mvc.ControleurFx;
import sn.sunusante.ui.mvc.Taches;

import java.lang.reflect.Proxy;
import java.time.LocalDate;
import java.util.concurrent.Callable;

import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Chaque contrôleur charge sa Vue FXML sans erreur (fx:id présents et du bon type, gestionnaires onAction existants,
 * composants et icônes connus) et affiche ses données. Ces erreurs n'apparaissent qu'à l'exécution, pas à la
 * compilation : ce test les attrape toutes.
 */
class ChargementFxmlTest {

    private final Taches taches = new TachesImmediates();
    private final DialoguesPrevus dialogues = new DialoguesPrevus();
    private final NavigationEspion navigation = new NavigationEspion();
    private final NavigationAccueil navAccueil = factice(NavigationAccueil.class);
    private final NavigationMedecin navMedecin = factice(NavigationMedecin.class);
    private Contexte ctx;

    @SuppressWarnings("unchecked")
    private static <T> T factice(Class<T> type) {
        return (T) Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, (p, m, a) -> null);
    }

    @BeforeAll
    static void javaFx() throws Exception {
        Fx.demarrer();
    }

    @BeforeEach
    void preparer() throws Exception {
        ctx = BaseDeTest.nouveauContexte(BaseDeTest.horloge(), new ConsoleEmailSender());
        JeuDeDonnees.installer(ctx);
    }

    @AfterEach
    void fermer() throws InterruptedException {
        Thread.sleep(1500); // laisse finir les chargements lancés en arrière-plan par les espaces (TachesFx)
        ctx.close();
    }

    private static void charger(String nom, Callable<? extends ControleurFx> fabrique) throws Exception {
        Parent racine;
        try {
            racine = Fx.sur(() -> fabrique.call().racine());
        } catch (Exception e) {
            throw new AssertionError(nom + " : chargement impossible — " + e, e);
        }
        assertNotNull(racine, nom);
    }

    @Test
    void ecransDeConnexion() throws Exception {
        charger("Connexion", () -> new ConnexionController(ctx.auth, navigation, taches));
        charger("MotDePasseOublie", () -> new MotDePasseOublieController(ctx.auth, navigation, taches));
    }

    @Test
    void espaceAccueil() throws Exception {
        JeuDeDonnees.connecter(ctx, "accueil@test.sn");
        var fiche = ctx.patientsAccueil.fiche(JeuDeDonnees.AWA);
        charger("Journee", () -> new JourneeController(ctx.reservation, navAccueil, taches, ctx.horloge));
        charger("Patients", () -> new PatientsController(ctx.patientsAccueil, navAccueil, taches));
        charger("NouveauPatient", () -> new NouveauPatientController(ctx.patientsAccueil, navAccueil, taches));
        charger("FichePatient", () -> new FichePatientController(JeuDeDonnees.AWA, "ok", ctx.patientsAccueil, ctx.reservation,
                navAccueil, taches, dialogues, ctx.horloge));
        charger("PrendreRdv", () -> new PrendreRdvController(fiche, null, null, ctx.reservation, navAccueil, taches));
        charger("Suivis", () -> new SuivisController(ctx.reservation, ctx.patientsAccueil, navAccueil, taches, ctx.horloge));
        charger("Appels", () -> new AppelsController(ctx.appels, navAccueil, taches));
        charger("EspaceAccueil", () -> new EspaceAccueilController(ctx, navigation, ctx.session.session().orElseThrow()));
    }

    @Test
    void espaceMedecin() throws Exception {
        JeuDeDonnees.connecter(ctx, "accueil@test.sn");
        var rdv = ctx.reservation.reserver(JeuDeDonnees.AWA,
                JeuDeDonnees.creneau(1, LocalDate.of(2026, 10, 5).atTime(11, 0)), "Palpitations");
        JeuDeDonnees.connecter(ctx, "dr1@test.sn");
        long consultation = ctx.consultations.demarrer(rdv.id());
        charger("JourneeMedecin", () -> new JourneeMedecinController("Dr Diallo", ctx.consultations, ctx.agenda, navMedecin,
                taches, ctx.horloge));
        charger("Agenda", () -> new AgendaController(ctx.agenda, taches, dialogues, ctx.horloge));
        charger("Disponibilites", () -> new DisponibilitesController(ctx.agenda, taches, dialogues, ctx.horloge));
        charger("MesPatients", () -> new MesPatientsController(ctx.consultations, navMedecin, taches));
        charger("DossierPatient", () -> new DossierPatientController(1, ctx.consultations, navMedecin, taches, ctx.horloge));
        charger("Consultation", () -> new ConsultationController(consultation, null, ctx.consultations, navMedecin, taches,
                dialogues, ctx.horloge));
        charger("EspaceMedecin", () -> new EspaceMedecinController(ctx, navigation, ctx.session.session().orElseThrow()));
    }

    @Test
    void espaceAdministration() throws Exception {
        JeuDeDonnees.connecter(ctx, "admin@test.sn");
        long moi = ctx.session.session().orElseThrow().compteId();
        charger("TableauBord", () -> new TableauBordController(ctx.admin, taches));
        charger("Medecins", () -> new MedecinsController(ctx.admin, taches));
        charger("Referentiels", () -> new ReferentielsController(ctx.admin, taches));
        charger("Comptes", () -> new ComptesController(ctx.admin, taches, dialogues, moi));
        charger("Doublons", () -> new DoublonsController(ctx.admin, taches, dialogues));
        charger("Parametres", () -> new ParametresController(ctx.admin, taches));
        charger("Audit", () -> new AuditController(ctx.admin, taches, ctx.horloge));
        charger("EspaceAdmin", () -> new EspaceAdminController(ctx, navigation, ctx.session.session().orElseThrow()));
    }
}
