package sn.sunusante.ui.auth;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import sn.sunusante.Contexte;
import sn.sunusante.domain.Enumerations.Role;
import sn.sunusante.notification.ConsoleEmailSender;
import sn.sunusante.support.BaseDeTest;
import sn.sunusante.support.Fx;
import sn.sunusante.support.JeuDeDonnees;
import sn.sunusante.support.NavigationEspion;
import sn.sunusante.support.TachesImmediates;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Le contrôleur de connexion testé avec sa vraie Vue (Connexion.fxml) : on remplit les champs, on « clique »
 * (appel du gestionnaire onAction), puis on lit ce que l'écran affiche.
 */
class ConnexionControllerTest {

    private Contexte ctx;
    private NavigationEspion navigation;
    private ConnexionController c;

    @BeforeAll
    static void javaFx() throws Exception {
        Fx.demarrer();
    }

    @BeforeEach
    void preparer() throws Exception {
        ctx = BaseDeTest.nouveauContexte(BaseDeTest.horloge(), new ConsoleEmailSender());
        JeuDeDonnees.installer(ctx);
        navigation = new NavigationEspion();
        c = Fx.sur(() -> new ConnexionController(ctx.auth, navigation, new TachesImmediates()));
    }

    @AfterEach
    void fermer() {
        ctx.close();
    }

    @Test
    void champsVidesRefusesSansAppelerLeModele() throws Exception {
        Fx.sur(() -> {
            c.email.setText("  ");
            c.seConnecter();
            assertEquals("Saisissez votre adresse email et votre mot de passe.", c.bandeau.message());
            assertNull(navigation.ecran, "on reste sur l'écran de connexion");
        });
    }

    @Test
    void bonMotDePasseOuvreLEspaceDuRole() throws Exception {
        Fx.sur(() -> {
            c.email.setText(" accueil@test.sn ");
            c.motDePasse.setText(JeuDeDonnees.MDP);
            c.seConnecter();
            assertNull(c.bandeau.message());
            assertFalse(c.seConnecter.isDisabled(), "bouton réactivé");
            assertEquals("espace", navigation.ecran);
            assertEquals(Role.ACCUEIL, navigation.session.role());
        });
    }

    @Test
    void mauvaisMotDePasseAfficheUneErreurEtVideLeChamp() throws Exception {
        Fx.sur(() -> {
            c.email.setText("accueil@test.sn");
            c.motDePasse.setText("pas le bon mot de passe");
            c.seConnecter();
            assertNotNull(c.bandeau.message());
            assertEquals("erreur", c.bandeau.genre());
            assertTrue(c.motDePasse.getText().isEmpty(), "mot de passe effacé");
            assertNull(navigation.ecran);
        });
    }

    @Test
    void lienMotDePasseOublie() throws Exception {
        Fx.sur(() -> c.motDePasseOublie());
        assertEquals("motDePasseOublie", navigation.ecran);
    }
}
