package sn.sunusante.ui.accueil;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import sn.sunusante.domain.Telephone;
import sn.sunusante.repository.RendezVousRepository.SuiviAProgrammer;
import sn.sunusante.service.PatientService;
import sn.sunusante.service.ReservationService;
import sn.sunusante.ui.Composants;
import sn.sunusante.ui.composants.Bandeau;
import sn.sunusante.ui.mvc.ControleurFx;
import sn.sunusante.ui.mvc.MessagesErreur;
import sn.sunusante.ui.mvc.Taches;
import sn.sunusante.ui.mvc.Textes;

import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Contrôleur « Suivis à programmer » : suivis demandés par un médecin avec un délai (« dans 3 mois ») ; l'agent prend
 * le rendez-vous chez ce médecin dès que son agenda est ouvert. Vue : Suivis.fxml.
 */
public final class SuivisController extends ControleurFx {

    @FXML
    Bandeau bandeau;
    @FXML
    VBox liste;

    private final ReservationService reservation;
    private final PatientService patients;
    private final NavigationAccueil navigation;
    private final Taches taches;
    private final Clock horloge;

    public SuivisController(ReservationService reservation, PatientService patients, NavigationAccueil navigation,
                            Taches taches, Clock horloge) {
        this.reservation = reservation;
        this.patients = patients;
        this.navigation = navigation;
        this.taches = taches;
        this.horloge = horloge;
        charger("Suivis.fxml");
        taches.executer(reservation::suivisAProgrammer, this::afficher, e -> bandeau.erreur(MessagesErreur.message(e)));
    }

    private void afficher(List<SuiviAProgrammer> suivis) {
        liste.getChildren().clear();
        if (suivis.isEmpty()) {
            liste.getChildren().add(Composants.carte(Composants.texte("Aucun suivi en attente.")));
        }
        for (SuiviAProgrammer s : suivis) {
            Button patient = Composants.lien(s.patient() + " · " + s.numeroDossier());
            patient.setOnAction(e -> navigation.fiche(s.patientId(), null));
            VBox infos = new VBox(4, patient,
                    Composants.texte("Suivi avec " + s.medecin() + " (" + s.specialite() + ") à partir du "
                            + Textes.JOUR_LONG.format(s.aPartirDu())),
                    Composants.discret("Demandé le " + Textes.DATE_COURTE.format(s.demandeLe()) + " · "
                            + Telephone.formater(s.telephone())));
            HBox.setHgrow(infos, Priority.ALWAYS);
            Button programmer = Composants.primaire("Prendre le rendez-vous");
            programmer.setDefaultButton(false);
            programmer.setMaxWidth(240);
            programmer.setOnAction(e -> ProgrammationSuivi.ouvrir(s, patients, navigation, taches, bandeau::erreur));
            HBox h = new HBox(16, infos, pastilleEcheance(s), programmer);
            h.setAlignment(Pos.CENTER_LEFT);
            liste.getChildren().add(Composants.carte(h));
        }
    }

    /** À programmer dans la semaine (orange), ou « Dans n jours ». */
    private javafx.scene.control.Label pastilleEcheance(SuiviAProgrammer s) {
        LocalDate aujourdhui = LocalDate.now(horloge);
        if (!s.aPartirDu().isAfter(aujourdhui.plusDays(7))) {
            return Composants.pastille("À programmer maintenant", "pastille-attention");
        }
        return Composants.pastille("Dans " + ChronoUnit.DAYS.between(aujourdhui, s.aPartirDu()) + " jours", "pastille-neutre");
    }
}
