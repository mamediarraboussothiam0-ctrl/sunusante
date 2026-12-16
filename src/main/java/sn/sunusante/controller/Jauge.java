package sn.sunusante.controller;

import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

/** Jauge à segments (étapes d'un assistant, robustesse d'un mot de passe) : lisible même en petit. */
public final class Jauge extends HBox {
    private final Region[] segments;

    /** Pour FXML : {@code <Jauge nombre="4"/>}. */
    public Jauge(@javafx.beans.NamedArg("nombre") int nombre) {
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
