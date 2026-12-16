package sn.sunusante.controller;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.util.Duration;
import sn.sunusante.Contexte;

import java.time.Instant;

/**
 * Contrôleur de Connexion.fxml : connexion du personnel ; l'espace ouvert dépend du rôle.
 * Après N échecs de suite sur ce poste, le bouton est bloqué pendant une durée fixe, avec un compte à rebours.
 * N et la durée sont les réglages de la page Paramètres (securite.max_tentatives et securite.verrouillage_minutes :
 * 5 erreurs, 5 minutes), les mêmes que pour le verrouillage du compte. Le message est le même que
 * l'adresse existe ou non : il ne révèle rien.
 * Le verrouillage du compte dans la base (AuthService) reste en place en plus.
 */
public final class ConnexionController {


    // Partagés par tous les écrans de connexion ouverts sur ce poste (l'écran est recréé à chaque déconnexion)
    private static int echecs;
    private static Instant blocageJusqua;

    private final Contexte ctx;
    private final Navigateur nav;
    private Timeline minuterie;

    @FXML private Bandeau bandeau;
    @FXML private TextField email;
    @FXML private PasswordField motDePasse;
    @FXML private Button seConnecter;

    public ConnexionController(Contexte ctx, Navigateur nav) {
        this.ctx = ctx;
        this.nav = nav;
    }

    @FXML
    private void initialize() {
        Platform.runLater(email::requestFocus);
        if (bloque()) {
            demarrerCompteARebours();
        }
    }

    @FXML
    private void seConnecter() {
        if (bloque()) {
            return;
        }
        bandeau.masquer();
        if (email.getText().isBlank() || motDePasse.getText().isEmpty()) {
            bandeau.erreur("Saisissez votre adresse email et votre mot de passe.");
            return;
        }
        String adresse = email.getText().strip();
        String saisi = motDePasse.getText();
        Async.executer(seConnecter, () -> ctx.auth.connecter(adresse, saisi),
                session -> {
                    echecs = 0;
                    nav.espace(session);
                },
                erreur -> {
                    motDePasse.clear();
                    if (erreur instanceof sn.sunusante.model.Exceptions.ChangementMotDePasseRequisException) {
                        echecs = 0;
                        nav.premierAcces(adresse, saisi); // mot de passe provisoire : choisir le sien
                    } else if (sn.sunusante.service.AuthService.ECHEC_CONNEXION.equals(erreur.getMessage())) {
                        // Seules les erreurs d'identifiants comptent (pas « compte suspendu » ni une panne de la base)
                        echecConnexion();
                    } else {
                        bandeau.erreur(Async.message(erreur));
                    }
                });
    }

    /** Une erreur d'identifiants de plus sur ce poste : prévient, puis bloque l'écran au cinquième essai. */
    void echecConnexion() {
        int seuil = reglage(sn.sunusante.service.ParametreService.MAX_TENTATIVES, 5);
        int duree = reglage(sn.sunusante.service.ParametreService.VERROUILLAGE_MIN, 5);
        echecs++;
        int restants = seuil - echecs;
        if (restants > 0) {
            bandeau.erreur("Email ou mot de passe incorrect. "
                    + (restants == 1 ? "Attention : encore 1 essai avant le blocage de la connexion."
                    : "Il vous reste " + restants + " essais."));
            return;
        }
        echecs = 0;
        blocageJusqua = Instant.now().plusSeconds(duree * 60L);
        demarrerCompteARebours();
    }

    /** Réglage de la page Paramètres, ou la valeur par défaut si la base ne répond pas. */
    private int reglage(String cle, int defaut) {
        try {
            return Math.max(1, ctx.parametres.entier(cle, defaut));
        } catch (RuntimeException e) {
            return defaut;
        }
    }

    private static boolean bloque() {
        return blocageJusqua != null && Instant.now().isBefore(blocageJusqua);
    }

    private void demarrerCompteARebours() {
        bandeau.erreur("Trop de tentatives : la connexion est bloquée pendant quelques minutes sur ce poste. "
                + "Si vous avez oublié votre mot de passe, cliquez sur « Mot de passe oublié ? ».");
        email.setDisable(true);
        motDePasse.setDisable(true);
        seConnecter.setDisable(true);
        if (minuterie != null) {
            minuterie.stop();
        }
        minuterie = new Timeline(new KeyFrame(Duration.seconds(1), e -> rafraichir()));
        minuterie.setCycleCount(Timeline.INDEFINITE);
        rafraichir();
        minuterie.play();
    }

    private void rafraichir() {
        long reste = bloque() ? java.time.Duration.between(Instant.now(), blocageJusqua).toSeconds() + 1 : 0;
        if (reste <= 0) {
            minuterie.stop();
            email.setDisable(false);
            motDePasse.setDisable(false);
            seConnecter.setDisable(false);
            seConnecter.setText("Se connecter");
            bandeau.info("Vous pouvez réessayer. Vérifiez votre adresse email et votre mot de passe.");
            Platform.runLater(motDePasse::requestFocus);
            return;
        }
        seConnecter.setText(String.format("Réessayez dans %d:%02d", reste / 60, reste % 60));
    }

    @FXML
    private void motDePasseOublie() {
        nav.motDePasseOublie();
    }

    /** Message d'information affiché en haut du formulaire (déconnexion pour inactivité, mot de passe changé). */
    public void informer(String message) {
        bandeau.info(message);
    }
}
