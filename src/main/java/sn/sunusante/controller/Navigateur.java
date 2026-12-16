package sn.sunusante.controller;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.collections.ListChangeListener;
import javafx.event.Event;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.stage.Window;
import javafx.util.Duration;
import sn.sunusante.Contexte;
import sn.sunusante.util.Session;

/**
 * Change l'écran affiché et surveille l'inactivité : après N minutes sans clavier ni souris
 * (paramètre {@code securite.inactivite_minutes}), la session est fermée.
 */
public final class Navigateur {

    private final Contexte ctx;
    private final Scene scene;
    private volatile long derniereActivite = System.currentTimeMillis();
    private final Timeline surveillance;

    public Navigateur(Contexte ctx, Scene scene) {
        this.ctx = ctx;
        this.scene = scene;
        // Toutes les fenêtres comptent (boîtes de dialogue, listes déroulantes, calendriers…)
        Window.getWindows().addListener((ListChangeListener<Window>) c -> {
            while (c.next()) {
                c.getAddedSubList().forEach(this::ecouter);
            }
        });
        Window.getWindows().forEach(this::ecouter);
        surveillance = new Timeline(new KeyFrame(Duration.seconds(20), e -> verifierInactivite()));
        surveillance.setCycleCount(Timeline.INDEFINITE);
        surveillance.play();
    }

    private void ecouter(Window w) {
        w.addEventFilter(MouseEvent.MOUSE_PRESSED, this::activite);
        w.addEventFilter(MouseEvent.MOUSE_MOVED, this::activite);
        w.addEventFilter(KeyEvent.KEY_PRESSED, this::activite);
    }

    private void activite(Event e) {
        derniereActivite = System.currentTimeMillis();
    }

    private void verifierInactivite() {
        if (ctx.session.session().isEmpty()) {
            return;
        }
        int minutes = ctx.inactiviteMinutes();
        if (System.currentTimeMillis() - derniereActivite > minutes * 60_000L) {
            ctx.auth.deconnecter();
            connexion("Vous avez été déconnecté après " + minutes + " minutes d'inactivité, pour protéger vos données.");
        }
    }

    public void afficher(Parent racine) {
        scene.setRoot(racine);
    }

    public void connexion() {
        afficher(Vues.charger("Connexion", ctx, this).racine());
    }

    /** Écran de connexion avec un message d'information en haut du formulaire. */
    public void connexion(String message) {
        Vues.Vue<ConnexionController> vue = Vues.charger("Connexion", ctx, this);
        vue.controleur().informer(message);
        afficher(vue.racine());
    }

    /** Première connexion avec le mot de passe provisoire : écran pour choisir son propre mot de passe. */
    public void premierAcces(String email, String motDePasseProvisoire) {
        Vues.Vue<PremierAccesController> vue = Vues.charger("PremierAcces", ctx, this);
        vue.controleur().preparer(email, motDePasseProvisoire);
        afficher(vue.racine());
    }

    public void motDePasseOublie() {
        afficher(Vues.charger("MotDePasseOublie", ctx, this).racine());
    }

    /** Aiguillage selon le rôle : chaque profil a son propre espace. */
    public void espace(Session s) {
        derniereActivite = System.currentTimeMillis();
        switch (s.role()) {
            case ACCUEIL -> afficher(Vues.charger("EspaceAccueil", ctx, this, s).racine());
            case MEDECIN -> afficher(Vues.charger("EspaceMedecin", ctx, this, s).racine());
            case ADMIN -> afficher(Vues.charger("EspaceAdmin", ctx, this, s).racine());
        }
    }

    public void deconnecter() {
        ctx.auth.deconnecter();
        connexion();
    }
}
