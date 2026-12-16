package sn.sunusante.ui.composants;

import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

/** Bandeau de message (erreur, succès, information) en haut d'un écran. Utilisable en FXML : {@code <Bandeau fx:id="bandeau"/>}. */
public class Bandeau extends HBox {

    private final Label texte = new Label();

    public Bandeau() {
        super(8);
        setAlignment(Pos.CENTER_LEFT);
        texte.setWrapText(true);
        texte.setMinHeight(Region.USE_PREF_SIZE);
        HBox.setHgrow(texte, Priority.ALWAYS);
        getChildren().add(texte);
        getStyleClass().add("bandeau");
        masquer();
    }

    public void erreur(String message) {
        afficher(message, "bandeau-erreur");
    }

    public void succes(String message) {
        afficher(message, "bandeau-succes");
    }

    public void info(String message) {
        afficher(message, "bandeau-info");
    }

    /** Message affiché, ou null si le bandeau est masqué (utile aux tests). */
    public String message() {
        return isVisible() ? texte.getText() : null;
    }

    /** « erreur », « succes », « info », ou null si le bandeau est masqué. */
    public String genre() {
        if (!isVisible()) {
            return null;
        }
        return getStyleClass().contains("bandeau-erreur") ? "erreur" : getStyleClass().contains("bandeau-succes") ? "succes" : "info";
    }

    public void masquer() {
        setManaged(false);
        setVisible(false);
    }

    private void afficher(String message, String style) {
        getStyleClass().removeAll("bandeau-erreur", "bandeau-succes", "bandeau-info");
        getStyleClass().add(style);
        texte.setText(message);
        setManaged(true);
        setVisible(true);
        // Le message doit être vu : on remonte la zone défilante qui le contient.
        for (Parent p = getParent(); p != null; p = p.getParent()) {
            if (p instanceof ScrollPane sp) {
                Platform.runLater(() -> sp.setVvalue(0));
                break;
            }
        }
    }
}
