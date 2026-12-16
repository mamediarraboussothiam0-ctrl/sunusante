package sn.sunusante.ui.medecin;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import sn.sunusante.domain.Medical.PatientSuivi;
import sn.sunusante.service.ConsultationService;
import sn.sunusante.ui.Composants;
import sn.sunusante.ui.composants.Bandeau;
import sn.sunusante.ui.mvc.ControleurFx;
import sn.sunusante.ui.mvc.MessagesErreur;
import sn.sunusante.ui.mvc.Taches;
import sn.sunusante.ui.mvc.Textes;

import java.util.List;

/**
 * Contrôleur « Mes patients » : patients venus chez le médecin, ou attendus dans les 48 heures (l'accès est limité par
 * le Modèle à la relation de soins). Vue : MesPatients.fxml.
 */
public final class MesPatientsController extends ControleurFx {

    @FXML
    TextField recherche;
    @FXML
    Bandeau bandeau;
    @FXML
    VBox liste;

    private final ConsultationService consultations;
    private final NavigationMedecin navigation;
    private final Taches taches;

    public MesPatientsController(ConsultationService consultations, NavigationMedecin navigation, Taches taches) {
        this.consultations = consultations;
        this.navigation = navigation;
        this.taches = taches;
        charger("MesPatients.fxml");
        recherche.textProperty().addListener((o, a, n) -> rechercher(n));
        rechercher("");
    }

    private void rechercher(String saisie) {
        taches.executer(() -> consultations.mesPatients(saisie), this::afficher, e -> bandeau.erreur(MessagesErreur.message(e)));
    }

    private void afficher(List<PatientSuivi> patients) {
        liste.getChildren().clear();
        if (patients.isEmpty()) {
            liste.getChildren().add(Composants.discret("Aucun patient."));
        }
        for (PatientSuivi p : patients) {
            VBox infos = new VBox(2, Composants.titreCarte(p.nom()), Composants.discret("Dossier " + p.numeroDossier()
                    + (p.dernierRendezVous() != null ? " · dernier RDV le " + Textes.DATE_COURTE.format(p.dernierRendezVous()) : "")
                    + (p.prochainRendezVous() != null ? " · prochain le " + Textes.DATE_COURTE.format(p.prochainRendezVous()) : "")));
            HBox.setHgrow(infos, Priority.ALWAYS);
            Button ouvrir = Composants.secondaire("Ouvrir le dossier");
            ouvrir.setMaxWidth(200);
            ouvrir.setOnAction(e -> navigation.dossier(p.dossierId()));
            HBox h = new HBox(16, infos, ouvrir);
            h.setAlignment(Pos.CENTER_LEFT);
            liste.getChildren().add(Composants.carte(h));
        }
    }
}
