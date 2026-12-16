package sn.sunusante.ui;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextInputDialog;
import sn.sunusante.ui.mvc.Dialogues;

import java.util.Optional;

/** Boîtes de dialogue JavaFX (Alert, TextInputDialog). */
public final class DialoguesFx implements Dialogues {

    public static final DialoguesFx INSTANCE = new DialoguesFx();

    private DialoguesFx() {
    }

    @Override
    public boolean confirmer(String titre, String texte, String boutonOui) {
        ButtonType oui = new ButtonType(boutonOui, ButtonBar.ButtonData.OK_DONE);
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, texte, oui, ButtonType.CANCEL);
        a.setTitle("Confirmation");
        a.setHeaderText(titre);
        return a.showAndWait().filter(oui::equals).isPresent();
    }

    @Override
    public Optional<String> saisirTexte(String titre, String question, String libelle, String boutonOui, String boutonNon) {
        TextInputDialog d = new TextInputDialog();
        d.setTitle(titre);
        d.setHeaderText(question);
        d.setContentText(libelle);
        if (boutonOui != null) {
            d.getDialogPane().getButtonTypes().setAll(new ButtonType(boutonOui, ButtonBar.ButtonData.OK_DONE),
                    new ButtonType(boutonNon, ButtonBar.ButtonData.CANCEL_CLOSE));
        }
        return d.showAndWait();
    }
}
