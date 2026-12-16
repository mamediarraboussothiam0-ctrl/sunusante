package sn.sunusante.controller;

import javafx.geometry.Pos;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

/**
 * Case à cocher dont le texte long passe à la ligne (le libellé intégré d'une CheckBox est tronqué).
 * Utilisable en FXML : {@code <CaseACocher fx:id="identiteVue" texte="…" selected="true"/>}.
 */
public final class CaseACocher extends HBox {

    private final CheckBox caseAC;
    private final Label libelle = new Label();

    public CaseACocher() {
        this(new CheckBox(), "");
    }

    public CaseACocher(CheckBox caseAC, String texte) {
        super(10);
        this.caseAC = caseAC;
        libelle.setText(texte);
        libelle.setWrapText(true);
        libelle.setOnMouseClicked(e -> caseAC.setSelected(!caseAC.isSelected()));
        libelle.setMaxWidth(Double.MAX_VALUE);
        libelle.setPrefWidth(300);                    // largeur de départ modeste : l'HBox l'étire
        libelle.setMinHeight(Region.USE_PREF_SIZE);   // hauteur multi-ligne, jamais « … »
        HBox.setHgrow(libelle, Priority.ALWAYS);
        getChildren().addAll(caseAC, libelle);
        setAlignment(Pos.TOP_LEFT);
    }

    public String getTexte() {
        return libelle.getText();
    }

    public void setTexte(String texte) {
        libelle.setText(texte);
    }

    public boolean isSelected() {
        return caseAC.isSelected();
    }

    public void setSelected(boolean coche) {
        caseAC.setSelected(coche);
    }

    public CheckBox getCaseACocher() {
        return caseAC;
    }
}
