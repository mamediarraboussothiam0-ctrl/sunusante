package sn.sunusante.controller;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;

/** Bandeau de message (erreur, succès, information) en haut d'un formulaire. */
public final class Bandeau extends HBox {
    private final Label texte = Composants.multiligne(new Label());

    public Bandeau() {
        super(8);
        setAlignment(Pos.CENTER_LEFT);
        texte.setWrapText(true);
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

    private void afficher(String message, String style) {
        getStyleClass().removeAll("bandeau-erreur", "bandeau-succes", "bandeau-info");
        getStyleClass().add(style);
        texte.setText(message);
        setManaged(true);
        setVisible(true);
        // Le message doit être vu : on remonte la zone défilante qui le contient.
        for (javafx.scene.Parent p = getParent(); p != null; p = p.getParent()) {
            if (p instanceof javafx.scene.control.ScrollPane sp) {
                javafx.application.Platform.runLater(() -> sp.setVvalue(0));
                break;
            }
        }
    }

    public void masquer() {
        setManaged(false);
        setVisible(false);
    }
}
