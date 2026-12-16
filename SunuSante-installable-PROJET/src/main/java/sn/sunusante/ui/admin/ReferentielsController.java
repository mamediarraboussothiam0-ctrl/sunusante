package sn.sunusante.ui.admin;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import sn.sunusante.repository.AdminRepository.Etablissement;
import sn.sunusante.repository.AdminRepository.SpecialiteAdmin;
import sn.sunusante.service.AdminService;
import sn.sunusante.ui.Composants;
import sn.sunusante.ui.composants.Bandeau;
import sn.sunusante.ui.mvc.ControleurFx;
import sn.sunusante.ui.mvc.MessagesErreur;
import sn.sunusante.ui.mvc.Taches;

import java.util.List;

/**
 * Contrôleur « Spécialités et services ». Une spécialité « sensible » (psychiatrie, infectiologie…) n'apparaît jamais
 * par son nom dans les emails et SMS envoyés au patient. Vue : Referentiels.fxml.
 */
public final class ReferentielsController extends ControleurFx {

    @FXML
    Bandeau bandeau;
    @FXML
    VBox specialites, services;
    @FXML
    TextField libelle, description, motsCles, nomService, localisation;
    @FXML
    CheckBox sensible;
    @FXML
    ComboBox<Etablissement> etablissement;

    private final AdminService admin;
    private final Taches taches;

    public ReferentielsController(AdminService admin, Taches taches) {
        this.admin = admin;
        this.taches = taches;
        charger("Referentiels.fxml");
        taches.executer(admin::etablissements, l -> {
            etablissement.getItems().setAll(l);
            if (!l.isEmpty()) {
                etablissement.setValue(l.get(0));
            }
        }, this::echec);
        charger();
    }

    private void charger() {
        taches.executer(admin::specialites, this::afficherSpecialites, this::echec);
        taches.executer(admin::services, l -> {
            services.getChildren().clear();
            l.forEach(s -> services.getChildren().add(Lignes.deuxColonnes(s.nom() + " — " + s.etablissement(),
                    s.localisation() == null ? "" : s.localisation())));
        }, this::echec);
    }

    private void afficherSpecialites(List<SpecialiteAdmin> liste) {
        specialites.getChildren().clear();
        for (SpecialiteAdmin sp : liste) {
            CheckBox active = new CheckBox("Active");
            active.setSelected(sp.active());
            CheckBox sens = new CheckBox("Sensible (emails anonymisés)");
            sens.setSelected(sp.sensible());
            active.setOnAction(e -> modifier(sp, active.isSelected(), sens.isSelected()));
            sens.setOnAction(e -> modifier(sp, active.isSelected(), sens.isSelected()));
            Label lib = new Label(sp.libelle());
            lib.getStyleClass().add("valeur");
            VBox infos = new VBox(2, lib, Composants.discret(sp.medecins() + " médecin(s) actif(s)"));
            HBox.setHgrow(infos, Priority.ALWAYS);
            HBox h = new HBox(16, infos, sens, active);
            h.setAlignment(Pos.CENTER_LEFT);
            h.getStyleClass().add("ligne-liste");
            specialites.getChildren().add(h);
        }
    }

    private void modifier(SpecialiteAdmin s, boolean active, boolean sens) {
        taches.executer(() -> admin.modifierSpecialite(s.id(), active, sens),
                () -> bandeau.succes("Spécialité « " + s.libelle() + " » mise à jour."), this::echec);
    }

    @FXML
    void creerSpecialite() {
        String l = libelle.getText();
        String d = description.getText();
        String m = motsCles.getText();
        boolean s = sensible.isSelected();
        taches.executer(() -> admin.creerSpecialite(l, d, m, s), id -> {
            bandeau.succes("Spécialité ajoutée.");
            List.of(libelle, description, motsCles).forEach(TextField::clear);
            sensible.setSelected(false);
            charger();
        }, this::echec);
    }

    @FXML
    void creerService() {
        if (etablissement.getValue() == null) {
            bandeau.erreur("Choisissez l'établissement.");
            return;
        }
        long etab = etablissement.getValue().id();
        String n = nomService.getText();
        String loc = localisation.getText();
        taches.executer(() -> admin.creerService(etab, n, loc), id -> {
            bandeau.succes("Service ajouté.");
            nomService.clear();
            localisation.clear();
            charger();
        }, this::echec);
    }

    private void echec(Throwable e) {
        bandeau.erreur(MessagesErreur.message(e));
    }
}
