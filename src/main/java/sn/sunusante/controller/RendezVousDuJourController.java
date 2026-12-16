package sn.sunusante.controller;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import sn.sunusante.Contexte;
import sn.sunusante.dao.RendezVousRepository.RdvDuJour;
import sn.sunusante.model.RendezVous.Statut;
import sn.sunusante.util.Session;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Contrôleur de RendezVousDuJour.fxml : la journée de l'accueil — bandeau de bienvenue, indicateurs, avancement
 * et planning des rendez-vous du jour (arrivées au guichet).
 */
public final class RendezVousDuJourController {

    private final Contexte ctx;
    private final Session session;
    private final EspaceAccueilController espace;

    @FXML private Bandeau bandeau;
    @FXML private VBox contenu;

    public RendezVousDuJourController(Contexte ctx, Session session, EspaceAccueilController espace) {
        this.ctx = ctx;
        this.session = session;
        this.espace = espace;
    }

    @FXML
    private void initialize() {
        LocalDate jour = LocalDate.now(ctx.horloge);
        Async.executer(null, () -> ctx.reservation.journee(jour),
                rdv -> contenu.getChildren().setAll(accueil(jour, rdv), indicateurs(rdv), avancement(rdv), planning(rdv)),
                e -> bandeau.erreur(Async.message(e)));
    }

    @FXML
    private void actualiser() {
        bandeau.masquer();
        espace.afficherJournee();
    }

    private static boolean arrive(RdvDuJour r) {
        return r.statut() == Statut.ARRIVE || r.statut() == Statut.EN_CONSULTATION;
    }

    /** Prochain patient attendu (rendez-vous confirmé, pas encore arrivé), ou null. */
    private RdvDuJour prochain(List<RdvDuJour> rdv) {
        LocalDateTime maintenant = LocalDateTime.now(ctx.horloge).minusMinutes(30);
        return rdv.stream().filter(r -> r.statut() == Statut.CONFIRME && r.debut().isAfter(maintenant)).findFirst()
                .orElse(rdv.stream().filter(r -> r.statut() == Statut.CONFIRME).findFirst().orElse(null));
    }

    private Node accueil(LocalDate jour, List<RdvDuJour> rdv) {
        RdvDuJour p = prochain(rdv);
        String resume = rdv.isEmpty() ? "Aucun rendez-vous prévu aujourd'hui. Les nouveaux rendez-vous apparaîtront ici."
                : rdv.size() + " rendez-vous aujourd'hui"
                + (p != null ? "  ·  Prochain patient attendu à " + Formats.HEURE.format(p.debut()) + " : " + p.patient()
                + " (" + p.medecin() + ")" : "  ·  Plus aucun patient attendu aujourd'hui.");
        return Tableaux.bandeauAccueil("Accueil  ·  " + Formats.capitaliser(Formats.JOUR_LONG.format(jour)),
                "Bonjour " + session.nomAffiche(), resume, "mdal-event_available");
    }

    private Node indicateurs(List<RdvDuJour> rdv) {
        long attendus = rdv.stream().filter(r -> r.statut() == Statut.CONFIRME).count();
        long arrives = rdv.stream().filter(RendezVousDuJourController::arrive).count();
        long vus = rdv.stream().filter(r -> r.statut() == Statut.TERMINE).count();
        long absents = rdv.stream().filter(r -> r.statut() == Statut.ABSENT).count();
        return Tableaux.rangee(
                Tableaux.indicateur("mdal-hourglass_empty", String.valueOf(attendus), "Patients attendus", "attente"),
                Tableaux.indicateur("mdmz-person", String.valueOf(arrives), "Arrivés, en salle d'attente", "info"),
                Tableaux.indicateur("mdal-check_circle", String.valueOf(vus), "Patients vus", "succes"),
                Tableaux.indicateur("mdal-event_busy", String.valueOf(absents), "Absents", "danger"));
    }

    private Node avancement(List<RdvDuJour> rdv) {
        long vus = rdv.stream().filter(r -> r.statut() == Statut.TERMINE).count();
        return Tableaux.progression(vus, rdv.size(), "Avancement de la journée : " + vus + " patient(s) vu(s) sur " + rdv.size());
    }

    private Node planning(List<RdvDuJour> rdv) {
        Button actualiser = Composants.lien("Actualiser");
        actualiser.setOnAction(e -> actualiser());
        VBox carte = Composants.carte(Tableaux.enTete("Planning du jour", actualiser));
        if (rdv.isEmpty()) {
            carte.getChildren().add(Composants.discret("Aucun rendez-vous aujourd'hui."));
            return carte;
        }
        RdvDuJour p = prochain(rdv);
        for (RdvDuJour r : rdv) {
            Button patient = Composants.lien(r.patient());
            patient.getStyleClass().add("nom-patient");
            patient.setOnAction(e -> espace.ouvrirFiche(r.patientId(), null));
            VBox infos = new VBox(2, patient, Composants.discret(r.numeroDossier() + "  ·  " + r.medecin() + "  ·  " + r.lieu()));
            HBox.setHgrow(infos, Priority.ALWAYS);
            HBox h = new HBox(16, Tableaux.blocHeure(r.debut()), Tableaux.avatar(r.patient()), infos);
            if (r == p) {
                h.getChildren().add(Composants.pastille("Prochain", "pastille-attention"));
            }
            h.getChildren().add(Composants.pastilleStatut(r.statut()));
            if (r.statut() == Statut.CONFIRME) {
                Button arrive = Composants.primaire("Marquer arrivé");
                arrive.setDefaultButton(false);
                arrive.getStyleClass().add("bouton-compact");
                arrive.setOnAction(e -> Async.executer(arrive, () -> {
                    ctx.reservation.marquerArrivee(r.id());
                    return null;
                }, ok -> espace.afficherJournee(), err -> bandeau.erreur(Async.message(err))));
                h.getChildren().add(arrive);
            }
            h.setAlignment(Pos.CENTER_LEFT);
            h.getStyleClass().addAll("ligne-planning", "ligne-" + r.statut().name().toLowerCase());
            if (r == p) {
                h.getStyleClass().add("ligne-prochaine");
            }
            carte.getChildren().add(h);
        }
        return carte;
    }
}
