package sn.sunusante.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import sn.sunusante.Contexte;
import sn.sunusante.model.Medical.Allergie;
import sn.sunusante.model.Medical.DossierMedical;
import sn.sunusante.model.Medical.Severite;
import sn.sunusante.model.Patient;
import sn.sunusante.model.Telephone;

import java.time.LocalDate;

/** Contrôleur de DossierBandeau.fxml : identité, statut du dossier et allergies du patient. */
public final class DossierBandeauController {

    private final Contexte ctx;

    @FXML private Label nom;
    @FXML private Label infos;
    @FXML private HBox identite;
    @FXML private FlowPane allergies;

    public DossierBandeauController(Contexte ctx) {
        this.ctx = ctx;
    }

    /**
     * @param apresValidation exécuté après la validation de l'identité (rechargement de la page)
     * @param messages        bandeau de la page, pour les messages de succès ou d'erreur
     */
    void afficher(DossierMedical d, Runnable apresValidation, Bandeau messages) {
        Patient p = d.patient();
        nom.setText(p.nomComplet());
        String age = p.age(LocalDate.now(ctx.horloge)) + " ans" + (p.precisionNaissance().name().equals("ANNEE") ? " (environ)" : "");
        infos.setText(p.sexe().libelle + " · " + age + " · Dossier " + d.dossier().numeroDossier()
                + " · " + Telephone.formater(p.telephone()) + " · " + p.couvertureType().libelle);
        identite.getChildren().clear();
        if (d.dossier().identiteVerifiee()) {
            identite.getChildren().add(Composants.pastille("Identité vérifiée", "pastille-succes"));
        } else {
            identite.getChildren().add(Composants.pastille("Identité non vérifiée", "pastille-attention"));
            Button valider = Composants.lien("J'ai vu sa pièce d'identité → valider le dossier");
            valider.setOnAction(e -> Async.executer(valider, () -> {
                ctx.consultations.validerIdentite(d.dossier().id());
                return null;
            }, ok -> {
                messages.succes("Dossier validé : l'identité du patient a été vérifiée.");
                apresValidation.run();
            }, err -> messages.erreur(Async.message(err))));
            identite.getChildren().add(valider);
        }
        allergies.getChildren().clear();
        if (d.allergies().isEmpty()) {
            allergies.getChildren().add(Composants.discret("Aucune allergie connue"));
        }
        for (Allergie a : d.allergies()) {
            Label l = Composants.pastille("⚠ " + a.substance() + (a.reaction() != null ? " (" + a.reaction() + ")" : ""),
                    a.severite() == Severite.LEGERE ? "pastille-attention" : "pastille-danger");
            allergies.getChildren().add(l);
        }
    }
}
