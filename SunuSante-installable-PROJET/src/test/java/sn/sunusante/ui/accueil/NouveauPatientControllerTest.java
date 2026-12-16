package sn.sunusante.ui.accueil;

import javafx.scene.control.Toggle;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import sn.sunusante.Contexte;
import sn.sunusante.domain.Enumerations.PreferenceContact;
import sn.sunusante.notification.ConsoleEmailSender;
import sn.sunusante.support.BaseDeTest;
import sn.sunusante.support.Fx;
import sn.sunusante.support.JeuDeDonnees;
import sn.sunusante.support.TachesImmediates;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Contrôleur « Nouveau patient » avec sa Vue FXML : validation, homonymes montrés avant création, création. */
class NouveauPatientControllerTest {

    private Contexte ctx;
    private NavigationAccueilEspion navigation;
    private NouveauPatientController c;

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
        c = Fx.sur(() -> new NouveauPatientController(ctx.patientsAccueil, navigation, new TachesImmediates()));
    }

    @AfterEach
    void fermer() {
        ctx.close();
    }

    /** Remplit le formulaire comme le ferait l'agent. */
    private void saisir(String prenom, String nom, LocalDate naissance, String telephone) {
        c.prenom.setText(prenom);
        c.nom.setText(nom);
        c.naissance.setValue(naissance);
        Toggle feminin = c.sexe.getToggles().get(0);
        c.sexe.selectToggle(feminin);
        c.telephone.setText(telephone);
        c.preference.setValue(PreferenceContact.SMS);
        c.adresse.setText("Randoulène");
    }

    @Test
    void saisieInvalideLesChampsFautifsSontSignalesEnRouge() throws Exception {
        Fx.sur(() -> {
            saisir("", "Diop", LocalDate.of(1995, 3, 2), "12");
            c.creer();
            assertEquals(NouveauPatientController.CHAMPS_EN_ROUGE, c.bandeau.message());
            assertNotNull(c.cPrenom.messageErreur(), "prénom manquant");
            assertNotNull(c.cTelephone.messageErreur(), "téléphone invalide");
            assertNull(c.cNom.messageErreur());
            assertFalse(c.creer.isDisabled(), "le bouton est réactivé");
            assertNull(navigation.page);
        });
    }

    @Test
    void nouveauPatientSansHomonymeDossierCreePuisFicheOuverte() throws Exception {
        Fx.sur(() -> {
            saisir("Fatou", "Diop", LocalDate.of(1995, 3, 2), "77 555 66 77");
            c.creer();
            assertFalse(c.zoneHomonymes.isVisible());
            assertEquals("fiche", navigation.page);
            assertTrue(navigation.message.startsWith("Dossier créé : numéro SS-"), navigation.message);
        });
        assertEquals(3, BaseDeTest.compter("SELECT COUNT(*) FROM dossier_patient"));
    }

    @Test
    void homonymeMontreAvantToutCreationPuisCreationSurDecisionDeLAgent() throws Exception {
        // Awa Fall, née le 01/01/1990, est déjà dans le jeu de données
        Fx.sur(() -> {
            saisir("Awa", "Fall", LocalDate.of(1990, 1, 1), "76 111 22 33");
            c.creer();
            assertTrue(c.zoneHomonymes.isVisible(), "l'homonyme est montré");
            assertEquals(1, c.listeHomonymes.getChildren().size());
            assertNull(navigation.page, "rien n'est créé tant que l'agent n'a pas décidé");
        });
        assertEquals(2, BaseDeTest.compter("SELECT COUNT(*) FROM dossier_patient"));

        Fx.sur(() -> c.creerQuandMeme());
        assertEquals("fiche", navigation.page);
        assertEquals(3, BaseDeTest.compter("SELECT COUNT(*) FROM dossier_patient"));
        assertEquals(1, BaseDeTest.compter("SELECT COUNT(*) FROM doublon_suspect"), "signalé à l'administrateur");
    }
}
