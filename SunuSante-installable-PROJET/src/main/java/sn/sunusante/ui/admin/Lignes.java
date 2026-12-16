package sn.sunusante.ui.admin;

import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import sn.sunusante.ui.Composants;

/** Petits éléments de liste communs aux Vues de l'administration. */
final class Lignes {

    private Lignes() {
    }

    /** Ligne « libellé fort ··· texte discret ». */
    static Node deuxColonnes(String a, String b) {
        Label l = new Label(a);
        l.getStyleClass().add("valeur");
        HBox.setHgrow(l, Priority.ALWAYS);
        l.setMaxWidth(Double.MAX_VALUE);
        HBox h = new HBox(16, l, Composants.discret(b));
        h.getStyleClass().add("ligne-liste");
        return h;
    }

    static <T> javafx.util.StringConverter<T> convertisseur(java.util.function.Function<T, String> f) {
        return new javafx.util.StringConverter<>() {
            @Override
            public String toString(T t) {
                return t == null ? "" : f.apply(t);
            }

            @Override
            public T fromString(String s) {
                return null;
            }
        };
    }
}
