package sn.sunusante.controller;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import sn.sunusante.Contexte;
import sn.sunusante.dao.AdminRepository.Parametre;

/** Contrôleur de Parametres.fxml : lecture et modification des paramètres de l'application. */
public final class ParametresController {

    private final Contexte ctx;

    @FXML private Bandeau bandeau;
    @FXML private VBox liste;

    public ParametresController(Contexte ctx) {
        this.ctx = ctx;
    }

    @FXML
    private void initialize() {
        Async.executer(null, ctx.admin::parametres, params -> {
            for (Parametre p : params) {
                TextField valeur = new TextField(p.valeur());
                valeur.setPrefWidth(p.cle().startsWith("message") ? 520 : 110);
                Button enregistrer = Composants.lien("Enregistrer");
                enregistrer.setOnAction(e -> Async.executer(enregistrer, () -> {
                    ctx.admin.modifierParametre(p.cle(), valeur.getText());
                    return null;
                }, ok -> bandeau.succes("« " + p.description() + " » : nouvelle valeur enregistrée."),
                        err -> bandeau.erreur(Async.message(err))));
                Label desc = new Label(p.description());
                desc.setWrapText(true);
                VBox infos = new VBox(2, desc, Composants.discret(p.cle()));
                HBox.setHgrow(infos, Priority.ALWAYS);
                HBox h = new HBox(16, infos, valeur, enregistrer);
                h.setAlignment(Pos.CENTER_LEFT);
                h.getStyleClass().add("ligne-liste");
                liste.getChildren().add(h);
            }
        }, e -> bandeau.erreur(Async.message(e)));
    }
}
