package sn.sunusante.ui.medecin;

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
import sn.sunusante.support.TachesImmediates;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Le contrôleur de consultation avec sa vraie Vue : le médecin remplit la consultation, fixe le rendez-vous de suivi
 * (créneau ou délai) et clôture. La boîte de confirmation est remplacée par {@link DialoguesPrevus}.
 */
class ConsultationControllerTest {

    /** Navigation factice de l'espace médecin. */
    static final class NavigationEspion implements NavigationMedecin {
        String page;

        @Override
        public void journee() {
            page = "journee";
        }

        @Override
        public void agenda() {
            page = "agenda";
        }

        @Override
        public void disponibilites() {
            page = "disponibilites";
        }

        @Override
        public void mesPatients() {
            page = "mesPatients";
        }

        @Override
        public void dossier(long dossierId) {
            page = "dossier";
        }

        @Override
        public void consultation(long consultationId, Long dossierRetour) {
            page = "consultation";
        }
    }

    private static final LocalDate AUJOURDHUI = LocalDate.of(2026, 10, 5);

    private Contexte ctx;
    private NavigationEspion navigation;
    private DialoguesPrevus dialogues;
    private ConsultationController c;

    @BeforeAll
    static void javaFx() throws Exception {
        Fx.demarrer();
    }

    @BeforeEach
    void preparer() throws Exception {
        ctx = BaseDeTest.nouveauContexte(BaseDeTest.horloge(), new ConsoleEmailSender());
        JeuDeDonnees.installer(ctx);
        JeuDeDonnees.connecter(ctx, "accueil@test.sn");
        var rdv = ctx.reservation.reserver(JeuDeDonnees.AWA, JeuDeDonnees.creneau(1, AUJOURDHUI.atTime(11, 0)), "Palpitations");
        JeuDeDonnees.connecter(ctx, "dr1@test.sn");
        long consultationId = ctx.consultations.demarrer(rdv.id());
        navigation = new NavigationEspion();
        dialogues = new DialoguesPrevus();
        c = Fx.sur(() -> new ConsultationController(consultationId, null, ctx.consultations, navigation, new TachesImmediates(),
                dialogues, ctx.horloge));
        Fx.sur(() -> {
            c.diagnostic.setText("Hypertension artérielle grade 1");
            c.recommandations.setText("Réduire le sel");
        });
    }

    @AfterEach
    void fermer() {
        ctx.close();
    }

    @Test
    void chargementDuDossierEtDuFormulaire() throws Exception {
        Fx.sur(() -> {
            assertTrue(c.formulaire.isVisible());
            assertFalse(c.lecture.isVisible());
            assertEquals("Palpitations", c.motif.getText(), "motif du rendez-vous pré-rempli");
            assertEquals(1, c.emplacementBandeauPatient.getChildren().size(), "bandeau patient du composant dossier");
            assertEquals("← Retour à la journée", c.retour.getText());
        });
    }

    @Test
    void suiviDansTroisMoisLaConfirmationLeDitPuisLAccueilLeVoit() throws Exception {
        Fx.sur(() -> {
            c.suivi.setSelected(true);
            c.delaiSuivi.setValue(13);
            assertEquals("3 mois", c.delaiSuivi.getConverter().toString(13));
            c.cloturer();
            assertTrue(dialogues.dernierTexte.contains("Suivi à programmer par l'accueil dans 3 mois."), dialogues.dernierTexte);
            assertNull(c.bandeau.message());
        });
        assertEquals("journee", navigation.page, "retour à la journée après la clôture");
        assertEquals("2027-01-04", BaseDeTest.texte("SELECT a_partir_du FROM suivi_a_programmer"), "5 octobre + 13 semaines");
    }

    @Test
    void suiviSurUnCreneauDeLAgenda() throws Exception {
        Fx.sur(() -> {
            c.suivi.setSelected(true);
            assertFalse(c.creneauSuivi.getItems().isEmpty(), "les créneaux libres du médecin sont proposés");
            c.creneauSuivi.setValue(c.creneauSuivi.getItems().get(0));
            c.cloturer();
            assertTrue(dialogues.dernierTexte.contains("Rendez-vous de suivi : ")
                    && dialogues.dernierTexte.contains("Le patient sera prévenu."), dialogues.dernierTexte);
        });
        assertEquals(1, BaseDeTest.compter("SELECT COUNT(*) FROM rendez_vous WHERE type = 'SUIVI'"));
    }

    @Test
    void creneauEtDelaiSExcluent() throws Exception {
        Fx.sur(() -> {
            assertTrue(c.delaiSuivi.isDisabled(), "grisé tant que « Suivi nécessaire » n'est pas coché");
            c.suivi.setSelected(true);
            c.creneauSuivi.setValue(c.creneauSuivi.getItems().get(0));
            c.delaiSuivi.setValue(26);
            assertNull(c.creneauSuivi.getValue(), "choisir un délai efface le créneau");
        });
    }

    @Test
    void siLeMedecinRenonceRienNEstClotureEtOnResteSurLaPage() throws Exception {
        dialogues.reponse = false;
        Fx.sur(() -> c.cloturer());
        assertNull(navigation.page);
        assertEquals("EN_COURS", BaseDeTest.texte("SELECT statut FROM consultation"));
    }

    @Test
    void suiviCocheSansCreneauNiDelaiRefuseAvecUnMessage() throws Exception {
        Fx.sur(() -> {
            c.suivi.setSelected(true);
            c.cloturer();
            assertNotNull(c.bandeau.message(), "le Modèle exige un créneau ou un délai");
            assertFalse(c.cloturer.isDisabled());
        });
        assertNull(navigation.page);
    }
}
