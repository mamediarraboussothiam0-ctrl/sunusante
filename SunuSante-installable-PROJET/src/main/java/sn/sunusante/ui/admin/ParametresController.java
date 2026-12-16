package sn.sunusante.ui.admin;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import sn.sunusante.repository.AdminRepository.Parametre;
import sn.sunusante.service.AdminService;
import sn.sunusante.ui.Composants;
import sn.sunusante.ui.composants.Bandeau;
import sn.sunusante.ui.mvc.ControleurFx;
import sn.sunusante.ui.mvc.MessagesErreur;
import sn.sunusante.ui.mvc.Taches;

import java.util.List;

/** Contrôleur « Paramètres » : les valeurs sont bornées par le Modèle (un délai négatif est refusé, etc.). Vue : Parametres.fxml. */
public final class ParametresController extends ControleurFx {

    @FXML
    Bandeau bandeau;
    @FXML
    VBox liste;

    private final AdminService admin;
    private final Taches taches;

    public ParametresController(AdminService admin, Taches taches) {
        this.admin = admin;
        this.taches = taches;
        charger("Parametres.fxml");
        taches.executer(admin::parametres, this::afficher, e -> bandeau.erreur(MessagesErreur.message(e)));
    }

    private void afficher(List<Parametre> parametres) {
        liste.getChildren().clear();
        for (Parametre p : parametres) {
            TextField valeur = new TextField(p.valeur());
            // Les textes (messages) ont un champ large, les nombres un champ court
            valeur.setPrefWidth(p.cle().startsWith("message") ? 520 : 110);
            Button enregistrer = Composants.lien("Enregistrer");
            enregistrer.setOnAction(e -> taches.executer(() -> admin.modifierParametre(p.cle(), valeur.getText()),
                    () -> bandeau.succes("« " + p.description() + " » : nouvelle valeur enregistrée."),
                    err -> bandeau.erreur(MessagesErreur.message(err))));
            Label desc = new Label(p.description());
            desc.setWrapText(true);
            VBox infos = new VBox(2, desc, Composants.discret(p.cle()));
            HBox.setHgrow(infos, Priority.ALWAYS);
            HBox h = new HBox(16, infos, valeur, enregistrer);
            h.setAlignment(Pos.CENTER_LEFT);
            h.getStyleClass().add("ligne-liste");
            liste.getChildren().add(h);
        }
    }
}
