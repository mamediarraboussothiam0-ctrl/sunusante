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
import sn.sunusante.model.Medical.PatientSuivi;

/** Contrôleur de MesPatients.fxml : recherche à la frappe et ouverture du dossier. */
public final class MesPatientsController {

    private final Contexte ctx;
    private final EspaceMedecinController espace;

    @FXML private TextField recherche;
    @FXML private Bandeau messages;
    @FXML private VBox liste;

    public MesPatientsController(Contexte ctx, EspaceMedecinController espace) {
        this.ctx = ctx;
        this.espace = espace;
    }

    @FXML
    private void initialize() {
        recherche.textProperty().addListener((o, a, n) -> charger());
        charger();
    }

    private void charger() {
        Async.executer(null, () -> ctx.consultations.mesPatients(recherche.getText()), patients -> {
            liste.getChildren().clear();
            if (patients.isEmpty()) {
                liste.getChildren().add(Composants.discret("Aucun patient."));
            }
            for (PatientSuivi p : patients) {
                Label nom = new Label(p.nom());
                nom.getStyleClass().add("titre-carte");
                VBox infos = new VBox(2, nom, Composants.discret("Dossier " + p.numeroDossier()
                        + (p.dernierRendezVous() != null ? " · dernier RDV le " + Formats.DATE_COURTE.format(p.dernierRendezVous()) : "")
                        + (p.prochainRendezVous() != null ? " · prochain le " + Formats.DATE_COURTE.format(p.prochainRendezVous()) : "")));
                HBox.setHgrow(infos, Priority.ALWAYS);
                Button ouvrir = Composants.secondaire("Ouvrir le dossier");
                ouvrir.setMaxWidth(200);
                ouvrir.setOnAction(e -> espace.ouvrirDossier(p.dossierId()));
                HBox h = new HBox(16, infos, ouvrir);
                h.setAlignment(Pos.CENTER_LEFT);
                liste.getChildren().add(Composants.carte(h));
            }
        }, e -> messages.erreur(Async.message(e)));
    }
}
