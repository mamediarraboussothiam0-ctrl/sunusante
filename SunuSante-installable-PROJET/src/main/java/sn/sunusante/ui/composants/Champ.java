package sn.sunusante.ui.composants;

import javafx.beans.DefaultProperty;
import javafx.css.PseudoClass;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Champ de formulaire : libellé au-dessus, contrôle, aide facultative, message d'erreur en dessous.
 * Composant utilisable en FXML — le contrôle est sa propriété par défaut :
 * <pre>{@code <Champ libelle="Adresse email"><TextField fx:id="email"/></Champ>}</pre>
 */
@DefaultProperty("controle")
public class Champ extends VBox {

    private static final PseudoClass INVALIDE = PseudoClass.getPseudoClass("invalide");

    private final Label libelle = new Label();
    private final Label aide = new Label();
    private final Label erreur = new Label();
    private Node controle;

    public Champ() {
        super(4);
        libelle.getStyleClass().add("libelle");
        aide.getStyleClass().add("discret");
        aide.setWrapText(true);
        aide.setMinHeight(Region.USE_PREF_SIZE);
        erreur.getStyleClass().add("erreur-champ");
        erreur.setWrapText(true);
        montrer(aide, false);
        montrer(erreur, false);
        getChildren().addAll(libelle, aide, erreur);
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
        return aide.getText();
    }

    public void setAide(String texte) {
        aide.setText(texte);
        montrer(aide, texte != null && !texte.isBlank());
    }

    public Node getControle() {
        return controle;
    }

    public void setControle(Node c) {
        if (controle != null) {
            getChildren().remove(controle);
        }
        controle = c;
        getChildren().add(1, c);
        libelle.setLabelFor(c);
        if (c instanceof Region r) {
            r.setMaxWidth(Double.MAX_VALUE);
        }
    }

    /** Affiche (ou efface, avec null) le message d'erreur sous le contrôle. */
    public void erreur(String message) {
        boolean presente = message != null && !message.isBlank();
        erreur.setText(presente ? message : "");
        montrer(erreur, presente);
        if (controle != null) {
            controle.pseudoClassStateChanged(INVALIDE, presente);
        }
    }

    /** Message d'erreur affiché sous le contrôle, ou null (utile aux tests). */
    public String messageErreur() {
        return erreur.isVisible() ? erreur.getText() : null;
    }

    private static void montrer(Node n, boolean visible) {
        n.setVisible(visible);
        n.setManaged(visible);
    }
}
