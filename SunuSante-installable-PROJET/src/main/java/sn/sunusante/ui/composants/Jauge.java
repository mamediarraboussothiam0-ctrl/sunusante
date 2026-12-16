package sn.sunusante.ui.composants;

import javafx.beans.NamedArg;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

/** Jauge à segments (étapes d'un assistant). En FXML : {@code <Jauge fx:id="jauge" segments="4"/>}. */
public class Jauge extends HBox {

    private final Region[] segments;

    public Jauge(@NamedArg("segments") int nombre) {
        super(6);
        segments = new Region[nombre];
        for (int i = 0; i < nombre; i++) {
            Region r = new Region();
            r.getStyleClass().add("segment");
            r.setPrefHeight(8);
            r.setMinHeight(8);
            r.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(r, Priority.ALWAYS);
            segments[i] = r;
        }
        getChildren().addAll(segments);
        getStyleClass().add("jauge");
    }

    /** Colore les {@code n} premiers segments avec le style donné (segment-vert, segment-jaune, segment-rouge). */
    public void remplir(int n, String style) {
        for (int i = 0; i < segments.length; i++) {
            segments[i].getStyleClass().removeAll("segment-vert", "segment-jaune", "segment-rouge");
            if (i < n) {
                segments[i].getStyleClass().add(style);
            }
        }
    }
}
