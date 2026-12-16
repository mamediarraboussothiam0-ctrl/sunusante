package sn.sunusante.ui.medecin;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import sn.sunusante.domain.Agenda.CaseAgenda;
import sn.sunusante.domain.Agenda.StatutCreneau;
import sn.sunusante.domain.Medical.PatientDuJour;
import sn.sunusante.domain.RendezVous.Statut;
import sn.sunusante.domain.RendezVous.Type;
import sn.sunusante.service.AgendaService;
import sn.sunusante.service.ConsultationService;
import sn.sunusante.ui.Composants;
import sn.sunusante.ui.composants.Bandeau;
import sn.sunusante.ui.mvc.ControleurFx;
import sn.sunusante.ui.mvc.MessagesErreur;
import sn.sunusante.ui.mvc.Taches;
import sn.sunusante.ui.mvc.Textes;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Contrôleur « Aujourd'hui » du médecin : patients du jour, arrivées, absences, consultations. Vue : JourneeMedecin.fxml. */
public final class JourneeMedecinController extends ControleurFx {

    private record Journee(List<PatientDuJour> patients, List<CaseAgenda> creneaux) {
    }

    @FXML
    Label bonjour, date, attendus, arrives, vus, libres;
    @FXML
    Bandeau bandeau;
    @FXML
    VBox liste;

    private final ConsultationService consultations;
    private final AgendaService agenda;
    private final NavigationMedecin navigation;
    private final Taches taches;
    private final Clock horloge;
    private final Node titreListe;

    public JourneeMedecinController(String nomMedecin, ConsultationService consultations, AgendaService agenda,
                                    NavigationMedecin navigation, Taches taches, Clock horloge) {
        this.consultations = consultations;
        this.agenda = agenda;
        this.navigation = navigation;
        this.taches = taches;
        this.horloge = horloge;
        charger("JourneeMedecin.fxml");
        titreListe = liste.getChildren().get(0);
        bonjour.setText("Bonjour " + nomMedecin);
        charger();
    }

    private void charger() {
        LocalDate jour = LocalDate.now(horloge);
        date.setText(Textes.jourLong(jour));
        taches.executer(() -> new Journee(consultations.journee(jour), agenda.agenda(jour, jour.plusDays(1))), j -> {
            List<PatientDuJour> p = j.patients();
            attendus.setText(String.valueOf(p.stream().filter(x -> x.statut() == Statut.CONFIRME).count()));
            arrives.setText(String.valueOf(p.stream().filter(x -> x.statut() == Statut.ARRIVE || x.statut() == Statut.EN_CONSULTATION).count()));
            vus.setText(String.valueOf(p.stream().filter(x -> x.statut() == Statut.TERMINE).count()));
            libres.setText(String.valueOf(j.creneaux().stream().filter(c -> c.statut() == StatutCreneau.LIBRE).count()));
            liste.getChildren().setAll(titreListe);
            if (p.isEmpty()) {
                liste.getChildren().add(Composants.discret("Aucun rendez-vous aujourd'hui."));
            }
            p.forEach(x -> liste.getChildren().add(ligne(x)));
        }, this::echec);
    }

    private HBox ligne(PatientDuJour p) {
        Label heure = new Label(Textes.HEURE.format(p.debut()));
        heure.getStyleClass().add("tuile-heure");
        heure.setMinWidth(60);
        Label nom = new Label(p.patient());
        nom.getStyleClass().add("valeur");
        VBox qui = new VBox(2, nom, Composants.discret("Dossier " + p.numeroDossier()
                + (p.type() == Type.PREMIERE_CONSULTATION ? " · 1re consultation" : " · " + p.type().name().toLowerCase().replace('_', ' '))
                + (p.motif() != null ? " · « " + p.motif() + " »" : "")));
        HBox.setHgrow(qui, Priority.ALWAYS);
        HBox actions = new HBox(10);
        actions.setAlignment(Pos.CENTER_RIGHT);
        if (!p.identiteVerifiee()) {
            actions.getChildren().add(Composants.pastille("Identité à vérifier", "pastille-attention"));
        }
        actions.getChildren().add(Composants.pastille(p.statut().libelle.replace(" par vous", ""), style(p.statut())));
        switch (p.statut()) {
            case CONFIRME -> {
                actions.getChildren().add(lien("Arrivé", () -> taches.executer(() -> consultations.marquerArrivee(p.rendezVousId()),
                        this::charger, this::echec)));
                // « Absent » seulement une fois l'heure passée
                if (!p.debut().isAfter(LocalDateTime.now(horloge))) {
                    actions.getChildren().add(lien("Absent", () -> taches.executer(() -> consultations.marquerAbsent(p.rendezVousId()),
                            this::charger, this::echec)));
                }
                actions.getChildren().add(principal("Consulter", () -> consulter(p)));
            }
            case ARRIVE -> actions.getChildren().add(principal("Consulter", () -> consulter(p)));
            case EN_CONSULTATION -> actions.getChildren().add(principal("Reprendre", () -> consulter(p)));
            case TERMINE -> {
                if (p.consultationId() != null) {
                    actions.getChildren().add(lien("Voir", () -> navigation.consultation(p.consultationId(), null)));
                }
            }
            default -> {
            }
        }
        HBox h = new HBox(16, heure, qui, actions);
        h.setAlignment(Pos.CENTER_LEFT);
        h.getStyleClass().addAll("ligne-liste", "ligne-" + p.statut().name().toLowerCase());
        return h;
    }

    /** Démarre (ou reprend) la consultation puis l'ouvre. */
    void consulter(PatientDuJour p) {
        taches.executer(() -> consultations.demarrer(p.rendezVousId()), id -> navigation.consultation(id, null), this::echec);
    }

    private static Button lien(String texte, Runnable action) {
        Button b = Composants.lien(texte);
        b.setOnAction(e -> {
            b.setDisable(true);
            action.run();
        });
        return b;
    }

    private static Button principal(String texte, Runnable action) {
        Button b = Composants.primaire(texte);
        b.setDefaultButton(false);
        b.setMaxWidth(160);
        b.setOnAction(e -> {
            b.setDisable(true);
            action.run();
        });
        return b;
    }

    private static String style(Statut s) {
        return switch (s) {
            case ARRIVE, EN_CONSULTATION -> "pastille-info";
            case TERMINE -> "pastille-succes";
            case ABSENT -> "pastille-danger";
            default -> "pastille-neutre";
        };
    }

    private void echec(Throwable e) {
        bandeau.erreur(MessagesErreur.message(e));
    }
}
