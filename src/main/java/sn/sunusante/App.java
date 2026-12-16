package sn.sunusante;

import atlantafx.base.theme.PrimerLight;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.stage.Screen;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import sn.sunusante.controller.Composants;
import sn.sunusante.controller.Navigateur;

import java.util.Objects;

/** Application JavaFX : thème, fenêtre, démarrage des services et premier écran. */
public final class App extends Application {

    private static final Logger LOG = LoggerFactory.getLogger(App.class);
    private Contexte contexte;

    @Override
    public void start(Stage stage) {
        Application.setUserAgentStylesheet(new PrimerLight().getUserAgentStylesheet());
        StackPane attente = new StackPane(new Label("Démarrage de SunuSanté…"));
        // Taille adaptée à l'écran (portables 1366×768, mise à l'échelle Windows 125–150 %)
        Rectangle2D ecran = Screen.getPrimary().getVisualBounds();
        double largeur = Math.min(1280, ecran.getWidth() * 0.95);
        double hauteur = Math.min(820, ecran.getHeight() * 0.92);
        Scene scene = new Scene(attente, largeur, hauteur);
        scene.getStylesheets().add(Objects.requireNonNull(App.class.getResource("/sn/sunusante/css/app.css")).toExternalForm());
        stage.setTitle("SunuSanté — Rendez-vous chez le spécialiste");
        stage.setMinWidth(Math.min(1000, largeur));
        stage.setMinHeight(Math.min(600, hauteur));
        var icone = App.class.getResourceAsStream("/sn/sunusante/css/icone.png");
        if (icone != null) {
            stage.getIcons().add(new Image(icone));
        }
        stage.setScene(scene);
        stage.show();

        try {
            contexte = Contexte.demarrer();
            contexte.base.verifierConnexion();
            if (contexte.config.booleen("notification.worker.actif", true)) {
                contexte.demarrerWorker();
            }
            new Navigateur(contexte, scene).connexion();
        } catch (Exception e) {
            LOG.error("Démarrage impossible", e);
            scene.setRoot(ecranPanne(e));
        }
    }

    private static VBox ecranPanne(Exception e) {
        String cause = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
        VBox v = new VBox(12,
                Composants.titre("SunuSanté ne peut pas démarrer"),
                Composants.texte("La base de données n'est pas accessible ou la configuration est incomplète."),
                Composants.texte("• Vérifiez que MySQL est démarré dans le panneau de contrôle XAMPP.\n"
                        + "• Vérifiez que database/installer-base.ps1 a bien été exécuté.\n"
                        + "• Détail technique : " + cause));
        v.setAlignment(Pos.CENTER_LEFT);
        v.setMaxWidth(640);
        v.getStyleClass().add("carte");
        VBox fond = new VBox(v);
        fond.setAlignment(Pos.CENTER);
        fond.getStyleClass().add("fond");
        return fond;
    }

    @Override
    public void stop() {
        if (contexte != null) {
            contexte.auth.deconnecter();
            contexte.close();
        }
    }
}
