package sn.sunusante.ui.admin;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import sn.sunusante.service.AdminService;
import sn.sunusante.service.AdminService.Statistiques;
import sn.sunusante.ui.Composants;
import sn.sunusante.ui.composants.Bandeau;
import sn.sunusante.ui.mvc.ControleurFx;
import sn.sunusante.ui.mvc.MessagesErreur;
import sn.sunusante.ui.mvc.Taches;

/** Contrôleur « Tableau de bord » : indicateurs d'activité agrégés, jamais de donnée médicale. Vue : TableauBord.fxml. */
public final class TableauBordController extends ControleurFx {

    @FXML
    Bandeau bandeau;
    @FXML
    FlowPane indicateurs;
    @FXML
    VBox delais;

    private final Node titreDelais;

    public TableauBordController(AdminService admin, Taches taches) {
        charger("TableauBord.fxml");
        titreDelais = delais.getChildren().get(0);
        taches.executer(admin::statistiques, this::afficher, e -> {
            indicateurs.getChildren().clear();
            bandeau.erreur(MessagesErreur.message(e));
        });
    }

    private void afficher(Statistiques s) {
        indicateurs.getChildren().setAll(
                indicateur(String.valueOf(s.rdvAujourdhui()), "Rendez-vous aujourd'hui"),
                indicateur(String.valueOf(s.rdvSemaine()), "Rendez-vous cette semaine"),
                indicateur(String.format("%.0f %%", s.tauxAbsence30j()), "Taux d'absence (30 jours)"),
                indicateur(String.valueOf(s.patients()), "Dossiers patients"),
                indicateur(String.valueOf(s.comptesEnAttente()), "Comptes pas encore activés"),
                indicateur(String.valueOf(s.notificationsEnEchec()), "Emails et SMS en échec"),
                indicateur(String.valueOf(s.doublonsATraiter()), "Doublons à traiter"));
        delais.getChildren().setAll(titreDelais);
        if (s.delais().isEmpty()) {
            delais.getChildren().add(Composants.discret("Pas encore de réservation."));
        }
        s.delais().forEach(d -> delais.getChildren().add(Lignes.deuxColonnes(d.specialite(),
                String.format("%.1f jours  ·  %d rendez-vous", d.delaiMoyenJours(), d.rendezVous()))));
    }

    private static VBox indicateur(String valeur, String libelle) {
        Label v = new Label(valeur);
        v.getStyleClass().add("compteur");
        VBox c = Composants.carte(v, Composants.discret(libelle));
        c.setPrefWidth(250);
        return c;
    }
}
