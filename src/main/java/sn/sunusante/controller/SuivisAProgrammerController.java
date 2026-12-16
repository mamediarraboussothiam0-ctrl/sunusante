package sn.sunusante.controller;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import sn.sunusante.Contexte;
import sn.sunusante.dao.RendezVousRepository.SuiviAProgrammer;
import sn.sunusante.model.Telephone;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Contrôleur de SuivisAProgrammer.fxml : un suivi par carte, avec le bouton « Prendre le rendez-vous ». */
public final class SuivisAProgrammerController {

    private final Contexte ctx;
    private final EspaceAccueilController espace;

    @FXML private Bandeau bandeau;
    @FXML private VBox liste;

    public SuivisAProgrammerController(Contexte ctx, EspaceAccueilController espace) {
        this.ctx = ctx;
        this.espace = espace;
    }

    @FXML
    private void initialize() {
        Async.executer(null, ctx.reservation::suivisAProgrammer, suivis -> {
            liste.getChildren().clear();
            if (suivis.isEmpty()) {
                liste.getChildren().add(Composants.carte(Composants.texte("Aucun suivi en attente.")));
            }
            LocalDate aujourdhui = LocalDate.now(ctx.horloge);
            for (SuiviAProgrammer s : suivis) {
                Button patient = Composants.lien(s.patient() + " · " + s.numeroDossier());
                patient.setOnAction(e -> espace.ouvrirFiche(s.patientId(), null));
                VBox infos = new VBox(4, patient,
                        Composants.texte("Suivi avec " + s.medecin() + " (" + s.specialite() + ") à partir du "
                                + Formats.JOUR_LONG.format(s.aPartirDu())),
                        Composants.discret("Demandé le " + Formats.DATE_COURTE.format(s.demandeLe()) + " · "
                                + Telephone.formater(s.telephone())));
                HBox.setHgrow(infos, Priority.ALWAYS);
                Button programmer = Composants.primaire("Prendre le rendez-vous");
                programmer.setDefaultButton(false);
                programmer.setMaxWidth(240);
                programmer.setOnAction(e -> espace.programmerSuivi(s, bandeau));
                HBox h = new HBox(16, infos, !s.aPartirDu().isAfter(aujourdhui.plusDays(7))
                        ? Composants.pastille("À programmer maintenant", "pastille-attention")
                        : Composants.pastille(delaiLisible(ChronoUnit.DAYS.between(aujourdhui, s.aPartirDu())),
                        "pastille-neutre"), programmer);
                h.setAlignment(Pos.CENTER_LEFT);
                liste.getChildren().add(Composants.carte(h));
            }
        }, e -> bandeau.erreur(Async.message(e)));
    }

    /** Délai dit comme le médecin l'a demandé : « Dans 15 jours », « Dans 2 semaines », « Dans 3 mois ». */
    static String delaiLisible(long jours) {
        if (jours < 14) {
            return "Dans " + jours + (jours > 1 ? " jours" : " jour");
        }
        if (jours < 28) {
            return "Dans " + Math.round(jours / 7.0) + " semaines";
        }
        long mois = Math.max(1, Math.round(jours / 30.44));
        return "Dans " + mois + " mois";
    }
}
