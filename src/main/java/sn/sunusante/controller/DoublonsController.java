package sn.sunusante.controller;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import sn.sunusante.Contexte;
import sn.sunusante.dao.AdminRepository.Doublon;
import sn.sunusante.dao.AdminRepository.IdentiteDossier;

/** Contrôleur de Doublons.fxml : comparaison des deux dossiers et décision. */
public final class DoublonsController {

    private final Contexte ctx;
    private final EspaceAdminController espace;

    @FXML private Bandeau bandeau;
    @FXML private VBox liste;

    public DoublonsController(Contexte ctx, EspaceAdminController espace) {
        this.ctx = ctx;
        this.espace = espace;
    }

    @FXML
    private void initialize() {
        Async.executer(null, ctx.admin::doublons, doublons -> {
            if (doublons.isEmpty()) {
                liste.getChildren().add(Composants.discret("Aucun doublon à traiter."));
            }
            for (Doublon d : doublons) {
                HBox comparaison = new HBox(16, identite("Dossier récent", d.recent()), identite("Dossier existant", d.existant()));
                Button ecarter = Composants.secondaire("Personnes différentes");
                ecarter.setMaxWidth(240);
                ecarter.setOnAction(e -> Async.executer(ecarter, () -> {
                    ctx.admin.ecarterDoublon(d.id());
                    return null;
                }, ok -> espace.afficherDoublons(), err -> bandeau.erreur(Async.message(err))));
                Button fusionner = Composants.primaire("Même personne : fusionner");
                fusionner.setDefaultButton(false);
                fusionner.setMaxWidth(280);
                fusionner.setOnAction(e -> Async.executer(fusionner, () -> {
                    ctx.admin.fusionnerDoublon(d.id());
                    return null;
                }, ok -> espace.afficherDoublons(), err -> bandeau.erreur(Async.message(err))));
                liste.getChildren().add(Composants.carte(Composants.discret("Critère : " + d.critere() + " · signalé le "
                        + Formats.DATE_COURTE.format(d.creeLe())), comparaison, new HBox(12, ecarter, fusionner)));
            }
        }, e -> bandeau.erreur(Async.message(e)));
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
}
