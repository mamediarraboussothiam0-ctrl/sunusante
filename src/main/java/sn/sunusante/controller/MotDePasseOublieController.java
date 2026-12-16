package sn.sunusante.controller;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import sn.sunusante.Contexte;
import sn.sunusante.model.Exceptions.ValidationException;

/** Contrôleur de MotDePasseOublie.fxml : email → code reçu + nouveau mot de passe. */
public final class MotDePasseOublieController {

    private final Contexte ctx;
    private final Navigateur nav;

    @FXML private Bandeau bandeau;
    @FXML private Label sousTitre;
    @FXML private HBox note;
    @FXML private TextField email;
    @FXML private Button envoyer;
    @FXML private VBox etape2;
    @FXML private TextField code;
    @FXML private Champ champMdp;
    @FXML private PasswordField nouveau;
    @FXML private PasswordField confirmation;
    @FXML private Button changer;

    public MotDePasseOublieController(Contexte ctx, Navigateur nav) {
        this.ctx = ctx;
        this.nav = nav;
    }

    @FXML
    private void retour() {
        nav.connexion();
    }

    @FXML
    private void envoyer() {
        if (email.getText().isBlank()) {
            bandeau.erreur("Saisissez votre adresse email.");
            return;
        }
        Async.executer(envoyer, () -> {
            ctx.auth.demanderReinitialisation(email.getText());
            return null;
        }, ok -> {
            bandeau.succes("Si un compte existe pour cette adresse, un code vient d'y être envoyé.");
            etape2.setVisible(true);
            etape2.setManaged(true);
            email.setDisable(true);
            // Étape 2 : on retire ce qui n'est plus utile pour que tout l'écran tienne sans défiler
            for (var n : new Node[] {envoyer, note, sousTitre}) {
                n.setVisible(false);
                n.setManaged(false);
            }
            envoyer.setDefaultButton(false);
            changer.setDefaultButton(true);
            code.requestFocus();
        }, erreur -> bandeau.erreur(Async.message(erreur)));
    }

    @FXML
    private void changer() {
        champMdp.erreur(null);
        if (!nouveau.getText().equals(confirmation.getText())) {
            champMdp.erreur("Les deux mots de passe ne sont pas identiques.");
            return;
        }
        Async.executer(changer, () -> {
            ctx.auth.reinitialiser(email.getText(), code.getText(), nouveau.getText());
            return null;
        }, ok -> nav.connexion("Votre mot de passe a été changé. Vous pouvez vous connecter."), erreur -> {
            if (erreur instanceof ValidationException v) {
                champMdp.erreur(v.erreurs().get("motDePasse"));
            } else {
                bandeau.erreur(Async.message(erreur));
            }
        });
    }
}
