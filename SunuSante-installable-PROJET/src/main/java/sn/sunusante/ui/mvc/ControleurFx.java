package sn.sunusante.ui.mvc;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URL;
import java.util.Objects;

/**
 * Base des <b>contrôleurs</b> du modèle MVC.
 * <ul>
 *   <li><b>Modèle</b> : les services métier ({@code sn.sunusante.service}) et le domaine, reçus par le constructeur ;</li>
 *   <li><b>Vue</b> : le fichier FXML de l'écran (mise en page) et la feuille de style ;</li>
 *   <li><b>Contrôleur</b> : la sous-classe, déclarée dans le FXML par {@code fx:controller}. Elle reçoit les
 *       événements ({@code onAction="#..."}), appelle le Modèle et met à jour la Vue (champs {@code @FXML}).</li>
 * </ul>
 * Le contrôleur est construit par le code (il reçoit ses services), puis charge son FXML : au chargement, la
 * « fabrique de contrôleurs » du {@link FXMLLoader} renvoie cette instance au lieu d'en créer une nouvelle.
 */
public abstract class ControleurFx {

    private Parent racine;

    /** À appeler à la fin du constructeur, une fois les services mémorisés (initialize() peut s'en servir). */
    protected final void charger(String fichierFxml) {
        racine = chargerFxml(this, fichierFxml);
    }

    /** Nœud racine de la Vue, à placer dans la scène. */
    public Parent racine() {
        return racine;
    }

    /** Charge un FXML situé à côté de la classe du contrôleur donné, avec ce contrôleur. */
    public static <T extends Parent> T chargerFxml(Object controleur, String fichierFxml) {
        URL url = Objects.requireNonNull(controleur.getClass().getResource(fichierFxml),
                () -> "FXML introuvable : " + fichierFxml + " (à côté de " + controleur.getClass().getSimpleName() + ")");
        FXMLLoader loader = new FXMLLoader(url);
        loader.setControllerFactory(type -> controleur);
        try {
            return loader.load();
        } catch (IOException e) {
            throw new UncheckedIOException("Chargement de " + fichierFxml + " impossible", e);
        }
    }
}
