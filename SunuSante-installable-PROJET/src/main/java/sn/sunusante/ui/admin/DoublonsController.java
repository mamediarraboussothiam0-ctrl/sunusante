package sn.sunusante.ui.admin;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import sn.sunusante.repository.AdminRepository.Doublon;
import sn.sunusante.repository.AdminRepository.IdentiteDossier;
import sn.sunusante.service.AdminService;
import sn.sunusante.ui.Composants;
import sn.sunusante.ui.composants.Bandeau;
import sn.sunusante.ui.mvc.ControleurFx;
import sn.sunusante.ui.mvc.Dialogues;
import sn.sunusante.ui.mvc.MessagesErreur;
import sn.sunusante.ui.mvc.Taches;
import sn.sunusante.ui.mvc.Textes;

import java.util.List;

/**
 * Contrôleur « Doublons de dossiers » : l'accueil a créé un dossier malgré un homonyme ; l'administrateur compare et
 * décide. Une fusion garde tout l'historique (rien n'est supprimé). Vue : Doublons.fxml.
 */
public final class DoublonsController extends ControleurFx {

    @FXML
    Bandeau bandeau;
    @FXML
    VBox liste;

    private final AdminService admin;
    private final Taches taches;
    private final Dialogues dialogues;

    public DoublonsController(AdminService admin, Taches taches, Dialogues dialogues) {
        this.admin = admin;
        this.taches = taches;
        this.dialogues = dialogues;
        charger("Doublons.fxml");
        charger();
    }

    private void charger() {
        taches.executer(admin::doublons, this::afficher, this::echec);
    }

    private void afficher(List<Doublon> doublons) {
        liste.getChildren().clear();
        if (doublons.isEmpty()) {
            liste.getChildren().add(Composants.discret("Aucun doublon à traiter."));
        }
        for (Doublon d : doublons) {
            HBox comparaison = new HBox(16, identite("Dossier récent", d.recent()), identite("Dossier existant", d.existant()));
            Button ecarter = Composants.secondaire("Personnes différentes");
            ecarter.setMaxWidth(240);
            ecarter.setOnAction(e -> taches.executer(() -> admin.ecarterDoublon(d.id()), () -> {
                bandeau.succes("Signalement classé : ce sont deux personnes différentes.");
                charger();
            }, this::echec));
            Button fusionner = Composants.primaire("Même personne : fusionner");
            fusionner.setDefaultButton(false);
            fusionner.setMaxWidth(280);
            fusionner.setOnAction(e -> fusionner(d));
            liste.getChildren().add(Composants.carte(Composants.discret("Critère : " + d.critere() + " · signalé le "
                    + Textes.DATE_COURTE.format(d.creeLe())), comparaison, new HBox(12, ecarter, fusionner)));
        }
    }

    private void fusionner(Doublon d) {
        if (!dialogues.confirmer("Fusionner les deux dossiers ?", "Le dossier " + d.recent().numero() + " sera rattaché au dossier "
                + d.existant().numero() + ". Les rendez-vous et consultations des deux dossiers sont conservés.", "Fusionner")) {
            return;
        }
        taches.executer(() -> admin.fusionnerDoublon(d.id()), () -> {
            bandeau.succes("Dossiers fusionnés dans " + d.existant().numero() + ".");
            charger();
        }, this::echec);
    }

    private static Node identite(String titre, IdentiteDossier i) {
        Label t = new Label(titre);
        t.getStyleClass().add("libelle");
        VBox v = new VBox(2, t, Composants.texte(i.nom() + " — " + i.numero()),
                Composants.discret("Né(e) le " + i.naissance() + " · " + i.telephone() + " · " + i.commune()),
                Composants.discret(i.statut() + " · " + i.rendezVous() + " rendez-vous"));
        HBox.setHgrow(v, Priority.ALWAYS);
        return v;
    }

    private void echec(Throwable e) {
        bandeau.erreur(MessagesErreur.message(e));
    }
}
