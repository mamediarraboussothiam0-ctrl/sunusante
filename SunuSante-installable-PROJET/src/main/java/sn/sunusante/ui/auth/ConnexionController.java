package sn.sunusante.ui.auth;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import sn.sunusante.service.AuthService;
import sn.sunusante.ui.composants.Bandeau;
import sn.sunusante.ui.mvc.ControleurFx;
import sn.sunusante.ui.mvc.MessagesErreur;
import sn.sunusante.ui.mvc.Navigation;
import sn.sunusante.ui.mvc.Taches;

/**
 * Contrôleur « Connexion » (MVC) : Vue = Connexion.fxml, Modèle = {@link AuthService}. Il lit la saisie, appelle le
 * Modèle en arrière-plan, puis affiche l'erreur ou ouvre l'espace du rôle.
 */
public final class ConnexionController extends ControleurFx {

    @FXML
    Bandeau bandeau;
    @FXML
    TextField email;
    @FXML
    PasswordField motDePasse;
    @FXML
    Button seConnecter;

    private final AuthService auth;
    private final Navigation navigation;
    private final Taches taches;

    public ConnexionController(AuthService auth, Navigation navigation, Taches taches) {
        this.auth = auth;
        this.navigation = navigation;
        this.taches = taches;
        charger("Connexion.fxml");
    }

    /** Appelé par FXMLLoader une fois les champs @FXML injectés. */
    @FXML
    private void initialize() {
        Platform.runLater(email::requestFocus);
    }

    /** Message d'information au-dessus du formulaire (ex. déconnexion pour inactivité). */
    public void informer(String message) {
        bandeau.info(message);
    }

    @FXML
    void seConnecter() {
        bandeau.masquer();
        String adresse = email.getText().strip();
        String mdp = motDePasse.getText();
        if (adresse.isEmpty() || mdp.isEmpty()) {
            bandeau.erreur("Saisissez votre adresse email et votre mot de passe.");
            return;
        }
        seConnecter.setDisable(true);
        taches.executer(() -> auth.connecter(adresse, mdp),
                session -> {
                    seConnecter.setDisable(false);
                    navigation.espace(session);
                },
                erreur -> {
                    seConnecter.setDisable(false);
                    motDePasse.clear();
                    bandeau.erreur(MessagesErreur.message(erreur));
                });
    }

    @FXML
    void motDePasseOublie() {
        navigation.motDePasseOublie();
    }
}
