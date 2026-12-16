package sn.sunusante.controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import sn.sunusante.Contexte;
import sn.sunusante.model.Exceptions.ValidationException;

/**
 * Contrôleur de PremierAcces.fxml : à la première connexion, le titulaire remplace le mot de passe provisoire donné
 * par l'administrateur par son propre mot de passe, puis entre dans son espace.
 */
public final class PremierAccesController {

    private final Contexte ctx;
    private final Navigateur nav;
    private String email;
    private String provisoire;

    @FXML private Bandeau bandeau;
    @FXML private Label adresse;
    @FXML private Champ champMdp;
    @FXML private PasswordField nouveau;
    @FXML private PasswordField confirmation;
    @FXML private Button valider;

    public PremierAccesController(Contexte ctx, Navigateur nav) {
        this.ctx = ctx;
        this.nav = nav;
    }

    void preparer(String email, String provisoire) {
        this.email = email;
        this.provisoire = provisoire;
        adresse.setText(email);
        bandeau.info("Bienvenue ! Pour protéger votre compte, remplacez le mot de passe provisoire par votre propre mot de passe.");
        Platform.runLater(nouveau::requestFocus);
    }

    @FXML
    private void valider() {
        champMdp.erreur(null);
        if (!nouveau.getText().equals(confirmation.getText())) {
            champMdp.erreur("Les deux mots de passe ne sont pas identiques.");
            return;
        }
        Async.executer(valider, () -> ctx.auth.premierAcces(email, provisoire, nouveau.getText()), session -> {
            provisoire = null;
            nav.espace(session);
        }, erreur -> {
            if (erreur instanceof ValidationException v) {
                champMdp.erreur(v.erreurs().get("motDePasse"));
            } else {
                bandeau.erreur(Async.message(erreur));
            }
        });
    }

    @FXML
    private void retour() {
        provisoire = null;
        nav.connexion();
    }
}
