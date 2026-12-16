package sn.sunusante.ui;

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
import sn.sunusante.security.Session;
import sn.sunusante.ui.accueil.EspaceAccueilController;
import sn.sunusante.ui.admin.EspaceAdminController;
import sn.sunusante.ui.auth.ConnexionController;
import sn.sunusante.ui.auth.MotDePasseOublieController;
import sn.sunusante.ui.medecin.EspaceMedecinController;
import sn.sunusante.ui.mvc.Navigation;

/**
 * Change l'écran affiché et surveille l'inactivité : après N minutes sans clavier ni souris
 * (paramètre {@code securite.inactivite_minutes}), la session est fermée.
 * <p>
 * C'est ici que les écrans principaux sont créés selon le modèle MVC : chaque contrôleur reçoit son Modèle (les
 * services du {@link Contexte}) puis charge sa Vue (le fichier FXML).
 */
public final class Navigateur implements Navigation {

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
        connexion(null);
    }

    @Override
    public void connexion(String information) {
        ConnexionController c = new ConnexionController(ctx.auth, this, TachesFx.INSTANCE);
        if (information != null) {
            c.informer(information);
        }
        afficher(c.racine());
    }

    @Override
    public void motDePasseOublie() {
        afficher(new MotDePasseOublieController(ctx.auth, this, TachesFx.INSTANCE).racine());
    }

    /** Aiguillage selon le rôle : chaque profil a son propre espace. */
    @Override
    public void espace(Session s) {
        derniereActivite = System.currentTimeMillis();
        switch (s.role()) {
            case ACCUEIL -> afficher(new EspaceAccueilController(ctx, this, s).racine());
            case MEDECIN -> afficher(new EspaceMedecinController(ctx, this, s).racine());
            case ADMIN -> afficher(new EspaceAdminController(ctx, this, s).racine());
        }
    }

    @Override
    public void deconnecter() {
        ctx.auth.deconnecter();
        connexion();
    }
}
