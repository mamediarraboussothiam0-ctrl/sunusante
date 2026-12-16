package sn.sunusante.ui.auth;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import sn.sunusante.domain.Exceptions.ValidationException;
import sn.sunusante.service.AuthService;
import sn.sunusante.ui.composants.Bandeau;
import sn.sunusante.ui.composants.Champ;
import sn.sunusante.ui.mvc.ControleurFx;
import sn.sunusante.ui.mvc.MessagesErreur;
import sn.sunusante.ui.mvc.Navigation;
import sn.sunusante.ui.mvc.Taches;

/**
 * Contrôleur « Mot de passe oublié ou premier accès » : email → code reçu + nouveau mot de passe. La réponse est la
 * même que le compte existe ou non (on ne révèle pas quelles adresses ont un compte).
 */
public final class MotDePasseOublieController extends ControleurFx {

    static final String CODE_ENVOYE = "Si un compte existe pour cette adresse, un code vient d'y être envoyé.";
    static final String MOT_DE_PASSE_CHANGE = "Votre mot de passe a été changé. Vous pouvez vous connecter.";

    @FXML
    Bandeau bandeau;
    @FXML
    TextField email, code;
    @FXML
    Button envoyer, changer;
    @FXML
    VBox etapeCode;
    @FXML
    Champ champMotDePasse;
    @FXML
    PasswordField nouveau, confirmation;

    private final AuthService auth;
    private final Navigation navigation;
    private final Taches taches;

    public MotDePasseOublieController(AuthService auth, Navigation navigation, Taches taches) {
        this.auth = auth;
        this.navigation = navigation;
        this.taches = taches;
        charger("MotDePasseOublie.fxml");
    }

    @FXML
    void recevoirCode() {
        String adresse = email.getText().strip();
        if (adresse.isEmpty()) {
            bandeau.erreur("Saisissez votre adresse email.");
            return;
        }
        envoyer.setDisable(true);
        taches.executer(() -> auth.demanderReinitialisation(adresse), () -> {
            bandeau.succes(CODE_ENVOYE);
            // Étape 2 : l'email est figé, on saisit le code et le nouveau mot de passe
            etapeCode.setVisible(true);
            etapeCode.setManaged(true);
            email.setDisable(true);
            envoyer.setDefaultButton(false);
            changer.setDefaultButton(true);
            code.requestFocus();
        }, erreur -> {
            envoyer.setDisable(false);
            bandeau.erreur(MessagesErreur.message(erreur));
        });
    }

    @FXML
    void changer() {
        champMotDePasse.erreur(null);
        if (!nouveau.getText().equals(confirmation.getText())) {
            champMotDePasse.erreur("Les deux mots de passe ne sont pas identiques.");
            return;
        }
        changer.setDisable(true);
        taches.executer(() -> auth.reinitialiser(email.getText().strip(), code.getText(), nouveau.getText()),
                () -> navigation.connexion(MOT_DE_PASSE_CHANGE),
                erreur -> {
                    changer.setDisable(false);
                    if (erreur instanceof ValidationException v && v.erreurs().containsKey("motDePasse")) {
                        champMotDePasse.erreur(v.erreurs().get("motDePasse"));
                    } else {
                        bandeau.erreur(MessagesErreur.message(erreur));
                    }
                });
    }

    @FXML
    void retour() {
        navigation.connexion(null);
    }
}
