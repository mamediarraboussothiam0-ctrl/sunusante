package sn.sunusante.controller;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import sn.sunusante.Contexte;
import sn.sunusante.dao.AdminRepository.DelaiSpecialite;
import sn.sunusante.service.AdminService.Statistiques;
import sn.sunusante.util.Session;

import java.time.LocalDate;

/** Contrôleur de TableauDeBord.fxml : bandeau de bienvenue et indicateurs de l'établissement. */
public final class TableauDeBordController {

    private final Contexte ctx;
    private final Session session;

    @FXML private VBox page;
    @FXML private ProgressIndicator chargement;

    public TableauDeBordController(Contexte ctx, Session session) {
        this.ctx = ctx;
        this.session = session;
    }

    @FXML
    private void initialize() {
        Async.executer(null, ctx.admin::statistiques, s -> {
            page.getChildren().remove(chargement);
            page.getChildren().addAll(accueil(s), indicateurs(s), delais(s));
        }, e -> {
            Bandeau b = new Bandeau();
            b.erreur(Async.message(e));
            page.getChildren().set(page.getChildren().indexOf(chargement), b);
        });
    }

    private Node accueil(Statistiques s) {
        LocalDate jour = LocalDate.now(ctx.horloge);
        String resume = s.rdvAujourdhui() + " rendez-vous aujourd'hui  ·  " + s.rdvSemaine() + " cette semaine  ·  "
                + s.patients() + " dossiers patients";
        return Tableaux.bandeauAccueil("Administration  ·  " + Formats.capitaliser(Formats.JOUR_LONG.format(jour)),
                "Bonjour " + session.nomAffiche(), resume, "mdal-insights");
    }

    private Node indicateurs(Statistiques s) {
        HBox l1 = Tableaux.rangee(
                Tableaux.indicateur("mdmz-today", String.valueOf(s.rdvAujourdhui()), "Rendez-vous aujourd'hui", "succes"),
                Tableaux.indicateur("mdal-event_available", String.valueOf(s.rdvSemaine()), "Rendez-vous cette semaine", "info"),
                Tableaux.indicateur("mdal-event_busy", String.format("%.0f %%", s.tauxAbsence30j()), "Taux d'absence (30 jours)",
                        s.tauxAbsence30j() > 15 ? "danger" : "attente"));
        HBox l2 = Tableaux.rangee(
                Tableaux.indicateur("mdal-folder_shared", String.valueOf(s.patients()), "Dossiers patients", "neutre"),
                Tableaux.indicateur("mdmz-person_search", String.valueOf(s.comptesEnAttente()), "Comptes à activer",
                        s.comptesEnAttente() > 0 ? "attente" : "neutre"),
                Tableaux.indicateur("mdal-email", String.valueOf(s.notificationsEnEchec()), "E-mails en échec",
                        s.notificationsEnEchec() > 0 ? "danger" : "succes"));
        return new VBox(16, l1, l2);
    }

    private Node delais(Statistiques s) {
        VBox carte = Composants.carte(Tableaux.enTete("Délai moyen pour obtenir un rendez-vous", Composants.discret("90 derniers jours")));
        if (s.delais().isEmpty()) {
            carte.getChildren().add(Composants.discret("Pas encore de réservation."));
            return carte;
        }
        double max = s.delais().stream().mapToDouble(DelaiSpecialite::delaiMoyenJours).max().orElse(1);
        for (DelaiSpecialite d : s.delais()) {
            Label nom = new Label(d.specialite());
            nom.getStyleClass().add("libelle");
            nom.setMinWidth(220);
            ProgressBar barre = new ProgressBar(max <= 0 ? 0 : d.delaiMoyenJours() / max);
            barre.getStyleClass().add("barre-delai");
            barre.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(barre, Priority.ALWAYS);
            Label valeur = new Label(String.format("%.1f j", d.delaiMoyenJours()));
            valeur.getStyleClass().add("valeur-forte");
            valeur.setMinWidth(70);
            Label nb = Composants.discret(d.rendezVous() + " RDV");
            nb.setMinWidth(70);
            HBox h = new HBox(16, nom, barre, valeur, nb);
            h.setAlignment(Pos.CENTER_LEFT);
            h.getStyleClass().add("ligne-liste");
            carte.getChildren().add(h);
        }
        return carte;
    }
}
