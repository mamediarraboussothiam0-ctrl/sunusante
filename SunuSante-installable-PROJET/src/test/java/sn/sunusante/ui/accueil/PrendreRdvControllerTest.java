package sn.sunusante.ui.accueil;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import sn.sunusante.Contexte;
import sn.sunusante.domain.RendezVous.CreneauLibre;
import sn.sunusante.domain.RendezVous.MedecinOffre;
import sn.sunusante.domain.RendezVous.SpecialiteOffre;
import sn.sunusante.domain.RendezVous.Vue;
import sn.sunusante.notification.ConsoleEmailSender;
import sn.sunusante.service.ReservationService;
import sn.sunusante.support.BaseDeTest;
import sn.sunusante.support.Fx;
import sn.sunusante.support.JeuDeDonnees;
import sn.sunusante.support.TachesImmediates;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** L'assistant de prise de rendez-vous, parcouru étape par étape sur sa vraie Vue FXML. */
class PrendreRdvControllerTest {

    private static final MedecinOffre DIALLO = new MedecinOffre(1, "Dr Cheikh Diallo", "Cardiologie", null, "Cardiologie", null);

    private Contexte ctx;
    private NavigationAccueilEspion navigation;

    @BeforeAll
    static void javaFx() throws Exception {
        Fx.demarrer();
    }

    @BeforeEach
    void preparer() throws Exception {
        ctx = BaseDeTest.nouveauContexte(BaseDeTest.horloge(), new ConsoleEmailSender());
        JeuDeDonnees.installer(ctx);
        JeuDeDonnees.connecter(ctx, "accueil@test.sn");
        navigation = new NavigationAccueilEspion();
    }

    @AfterEach
    void fermer() {
        ctx.close();
    }

    private PrendreRdvController assistant(Vue aReporter, MedecinOffre medecinImpose) throws Exception {
        var fiche = ctx.patientsAccueil.fiche(JeuDeDonnees.AWA);
        return Fx.sur(() -> new PrendreRdvController(fiche, aReporter, medecinImpose, ctx.reservation, navigation,
                new TachesImmediates()));
    }

    @Test
    void parcoursCompletSpecialiteMedecinCreneauConfirmation() throws Exception {
        PrendreRdvController c = assistant(null, null);
        Fx.sur(() -> {
            assertEquals("Nouveau rendez-vous", c.titre.getText());
            assertEquals("Étape 1 sur 4 · Spécialité", c.etape.getText());
            assertTrue(c.paneSpecialites.isVisible());

            c.rechercheSpecialite.setText("coeur"); // recherche par symptôme
            SpecialiteOffre cardio = c.specialitesAffichees.stream().filter(s -> s.libelle().equals("Cardiologie")).findFirst().orElseThrow();
            c.choisirSpecialite(cardio);
            assertTrue(c.paneMedecins.isVisible());
            assertEquals("Dr Cheikh Diallo", c.medecinsAffiches.get(0).nomComplet());

            c.choisirMedecin(c.medecinsAffiches.get(0));
            assertTrue(c.paneCreneaux.isVisible());
            assertEquals("← Changer de médecin", c.retourCreneaux.getText());
            assertFalse(c.heuresAffichees.isEmpty(), "les heures du premier jour sont affichées d'office");
            assertTrue(c.continuer.isDisabled(), "« Continuer » reste grisé tant qu'aucune heure n'est choisie");

            c.choisirCreneau(c.heuresAffichees.get(0));
            assertFalse(c.continuer.isDisabled());
            c.continuer();
            assertEquals("Étape 4 sur 4 · Confirmation", c.etape.getText());
            assertEquals("Confirmer le rendez-vous", c.confirmer.getText());
            assertTrue(c.consigne.getText().startsWith("À dire au patient : "));

            c.confirmer();
            assertTrue(c.paneSucces.isVisible());
            assertEquals("Rendez-vous confirmé", c.succesTitre.getText());
            assertEquals(8, c.succesReference.getText().length());
            assertTrue(c.succesPrevention.getText().contains("email"), "Awa est prévenue par email");
        });
    }

    @Test
    void creneauPrisEntreTempsOnReproposeLesHeuresAvecUnMessage() throws Exception {
        PrendreRdvController c = assistant(null, DIALLO);
        CreneauLibre pris = Fx.sur(() -> {
            CreneauLibre h = c.heuresAffichees.get(0);
            c.choisirCreneau(h);
            c.continuer();
            return h;
        });
        ctx.reservation.reserver(JeuDeDonnees.MODOU, pris.id(), null); // un autre guichet prend la même heure
        Fx.sur(() -> {
            c.confirmer();
            assertEquals(ReservationService.CRENEAU_PRIS, c.bandeau.message());
            assertEquals("Étape 3 sur 4 · Jour et heure", c.etape.getText());
            assertFalse(c.paneSucces.isVisible());
            assertTrue(c.heuresAffichees.stream().noneMatch(h -> h.id() == pris.id()), "l'heure prise n'est plus proposée");
        });
    }

    @Test
    void deplacementDemarreAuChoixDuCreneauEtLeRetourMeneALaFiche() throws Exception {
        Vue existant = ctx.reservation.reserver(JeuDeDonnees.AWA,
                JeuDeDonnees.creneau(1, LocalDate.of(2026, 10, 12).atTime(9, 0)), null);
        PrendreRdvController c = assistant(existant, DIALLO);
        Fx.sur(() -> {
            assertEquals("Déplacer le rendez-vous", c.titre.getText());
            assertEquals("Étape 3 sur 4 · Jour et heure", c.etape.getText(), "pas de choix de spécialité ni de médecin");
            assertEquals("← Retour à la fiche", c.retourCreneaux.getText());
            c.choisirCreneau(c.heuresAffichees.get(1));
            c.continuer();
            assertTrue(c.rdvLibere.getText().contains("lundi 12 octobre 2026 à 09:00"), c.rdvLibere.getText());
            assertFalse(c.blocMotif.isVisible(), "pas de nouveau motif pour un déplacement");
            c.retourDepuisCreneaux();
        });
        assertEquals("fiche", navigation.page);
    }
}
