package sn.sunusante.ui.accueil;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import sn.sunusante.domain.RendezVous.Statut;
import sn.sunusante.repository.RendezVousRepository.RdvDuJour;
import sn.sunusante.service.ReservationService;
import sn.sunusante.ui.Composants;
import sn.sunusante.ui.composants.Bandeau;
import sn.sunusante.ui.mvc.ControleurFx;
import sn.sunusante.ui.mvc.MessagesErreur;
import sn.sunusante.ui.mvc.Taches;
import sn.sunusante.ui.mvc.Textes;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

/** Contrôleur « Rendez-vous du jour » (accueil) : compteurs attendus / arrivés / vus, bouton « Arrivé ». Vue : Journee.fxml. */
public final class JourneeController extends ControleurFx {

    @FXML
    Label date, attendus, arrives, vus;
    @FXML
    Bandeau bandeau;
    @FXML
    VBox liste;

    private final ReservationService reservation;
    private final NavigationAccueil navigation;
    private final Taches taches;
    private final Clock horloge;

    public JourneeController(ReservationService reservation, NavigationAccueil navigation, Taches taches, Clock horloge) {
        this.reservation = reservation;
        this.navigation = navigation;
        this.taches = taches;
        this.horloge = horloge;
        charger("Journee.fxml");
        actualiser();
    }

    @FXML
    void actualiser() {
        bandeau.masquer();
        LocalDate jour = LocalDate.now(horloge);
        date.setText(Textes.jourLong(jour));
        taches.executer(() -> reservation.journee(jour), this::afficher, e -> bandeau.erreur(MessagesErreur.message(e)));
    }

    private void afficher(List<RdvDuJour> rdv) {
        attendus.setText(String.valueOf(rdv.stream().filter(r -> r.statut() == Statut.CONFIRME).count()));
        arrives.setText(String.valueOf(rdv.stream().filter(r -> r.statut() == Statut.ARRIVE || r.statut() == Statut.EN_CONSULTATION).count()));
        vus.setText(String.valueOf(rdv.stream().filter(r -> r.statut() == Statut.TERMINE).count()));
        liste.getChildren().clear();
        if (rdv.isEmpty()) {
            liste.getChildren().add(Composants.discret("Aucun rendez-vous aujourd'hui."));
        }
        rdv.forEach(r -> liste.getChildren().add(ligne(r)));
    }

    private HBox ligne(RdvDuJour r) {
        Label heure = new Label(Textes.HEURE.format(r.debut()));
        heure.getStyleClass().add("valeur-forte");
        heure.setMinWidth(70);
        Button patient = Composants.lien(r.patient());
        patient.setOnAction(e -> navigation.fiche(r.patientId(), null));
        VBox infos = new VBox(2, patient, Composants.discret(r.numeroDossier() + " · " + r.medecin() + " · " + r.lieu()));
        HBox.setHgrow(infos, Priority.ALWAYS);
        HBox h = new HBox(16, heure, infos, Composants.pastilleStatut(r.statut()));
        h.setAlignment(Pos.CENTER_LEFT);
        h.getStyleClass().add("ligne-liste");
        if (r.statut() == Statut.CONFIRME) {
            Button arrive = Composants.primaire("Arrivé");
            arrive.setDefaultButton(false);
            arrive.setMaxWidth(120);
            arrive.setOnAction(e -> {
                arrive.setDisable(true);
                taches.executer(() -> reservation.marquerArrivee(r.id()), this::actualiser,
                        err -> bandeau.erreur(MessagesErreur.message(err)));
            });
            h.getChildren().add(arrive);
        }
        return h;
    }
}
