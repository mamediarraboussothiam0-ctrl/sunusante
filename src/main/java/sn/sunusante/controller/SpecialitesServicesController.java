package sn.sunusante.controller;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import sn.sunusante.Contexte;
import sn.sunusante.dao.AdminRepository.Etablissement;
import sn.sunusante.dao.AdminRepository.ServiceAdmin;
import sn.sunusante.dao.AdminRepository.SpecialiteAdmin;

import java.util.List;

/** Contrôleur de SpecialitesServices.fxml : référentiels des spécialités et des services. */
public final class SpecialitesServicesController {

    private final Contexte ctx;

    @FXML private Bandeau bandeau;
    @FXML private VBox specialites;
    @FXML private TextField libelle;
    @FXML private TextField description;
    @FXML private TextField motsCles;
    @FXML private CheckBox sensible;
    @FXML private Button creerSpecialite;
    @FXML private VBox services;
    @FXML private ComboBox<Etablissement> etablissement;
    @FXML private TextField nomService;
    @FXML private TextField localisation;
    @FXML private Button creerService;

    public SpecialitesServicesController(Contexte ctx) {
        this.ctx = ctx;
    }

    @FXML
    private void initialize() {
        Async.executer(null, ctx.admin::etablissements, l -> {
            etablissement.getItems().setAll(l);
            if (!l.isEmpty()) {
                etablissement.setValue(l.get(0));
            }
        }, e -> bandeau.erreur(Async.message(e)));
        charger();
    }

    private void charger() {
        Async.executer(null, () -> List.of(ctx.admin.specialites(), ctx.admin.services()), l -> {
            @SuppressWarnings("unchecked") List<SpecialiteAdmin> s = (List<SpecialiteAdmin>) l.get(0);
            @SuppressWarnings("unchecked") List<ServiceAdmin> sv = (List<ServiceAdmin>) l.get(1);
            specialites.getChildren().clear();
            for (SpecialiteAdmin sp : s) {
                CheckBox active = new CheckBox("Active");
                active.setSelected(sp.active());
                CheckBox sensibleSp = new CheckBox("Sensible (emails anonymisés)");
                sensibleSp.setSelected(sp.sensible());
                Runnable maj = () -> Async.executer(null, () -> {
                    ctx.admin.modifierSpecialite(sp.id(), active.isSelected(), sensibleSp.isSelected());
                    return null;
                }, ok -> bandeau.succes("Spécialité « " + sp.libelle() + " » mise à jour."), e -> bandeau.erreur(Async.message(e)));
                active.setOnAction(e -> maj.run());
                sensibleSp.setOnAction(e -> maj.run());
                Label lib = new Label(sp.libelle());
                lib.getStyleClass().add("valeur");
                VBox infos = new VBox(2, lib, Composants.discret(sp.medecins() + " médecin(s) actif(s)"));
                HBox.setHgrow(infos, Priority.ALWAYS);
                HBox h = new HBox(16, infos, sensibleSp, active);
                h.setAlignment(Pos.CENTER_LEFT);
                h.getStyleClass().add("ligne-liste");
                specialites.getChildren().add(h);
            }
            services.getChildren().clear();
            sv.forEach(x -> services.getChildren().add(Composants.ligne2(x.nom() + " — " + x.etablissement(),
                    x.localisation() == null ? "" : x.localisation())));
        }, e -> bandeau.erreur(Async.message(e)));
    }

    @FXML
    private void creerSpecialite() {
        Async.executer(creerSpecialite, () -> ctx.admin.creerSpecialite(libelle.getText(), description.getText(),
                motsCles.getText(), sensible.isSelected()), id -> {
            bandeau.succes("Spécialité ajoutée.");
            libelle.clear();
            description.clear();
            motsCles.clear();
            charger();
        }, err -> bandeau.erreur(Async.message(err)));
    }

    @FXML
    private void creerService() {
        Async.executer(creerService, () -> ctx.admin.creerService(etablissement.getValue().id(),
                nomService.getText(), localisation.getText()), id -> {
            bandeau.succes("Service ajouté.");
            nomService.clear();
            localisation.clear();
            charger();
        }, err -> bandeau.erreur(Async.message(err)));
    }
}
