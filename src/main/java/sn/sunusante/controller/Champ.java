package sn.sunusante.controller;

import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Champ de formulaire : libellé au-dessus, aide éventuelle, message d'erreur en dessous.
 * Utilisable en Java ({@code new Champ("Email", champ, null)}) ou en FXML :
 * {@code <Champ libelle="Email" aide="…"><TextField fx:id="email"/></Champ>}.
 */
@javafx.beans.DefaultProperty("controle")
public final class Champ extends VBox {
    private final Label libelle = new Label();
    private Label aide;
    private final Label erreur = new Label();
    private Node controle;

    public Champ() {
        super(4);
        libelle.getStyleClass().add("libelle");
        erreur.getStyleClass().add("erreur-champ");
        erreur.setWrapText(true);
        erreur.setManaged(false);
        erreur.setVisible(false);
        getChildren().addAll(libelle, erreur);
    }

    public Champ(String libelle, Node controle, String aide) {
        this();
        setLibelle(libelle);
        setControle(controle);
        setAide(aide);
    }

    public String getLibelle() {
        return libelle.getText();
    }

    public void setLibelle(String texte) {
        libelle.setText(texte);
    }

    public String getAide() {
        return aide == null ? null : aide.getText();
    }

    /** Texte d'aide discret affiché sous le contrôle. */
    public void setAide(String texte) {
        if (aide != null) {
            getChildren().remove(aide);
            aide = null;
        }
        if (texte != null) {
            aide = Composants.discret(texte);
            getChildren().add(getChildren().indexOf(erreur), aide);
        }
    }

    public Node getControle() {
        return controle;
    }

    public void setControle(Node nouveau) {
        if (controle != null) {
            getChildren().remove(controle);
        }
        controle = nouveau;
        libelle.setLabelFor(nouveau);
        getChildren().add(1, nouveau);
        if (nouveau instanceof Region r) {
            r.setMaxWidth(Double.MAX_VALUE);
        }
    }

    public void erreur(String message) {
        boolean presente = message != null && !message.isBlank();
        erreur.setText(presente ? message : "");
        erreur.setManaged(presente);
        erreur.setVisible(presente);
        controle.pseudoClassStateChanged(javafx.css.PseudoClass.getPseudoClass("invalide"), presente);
    }
}
