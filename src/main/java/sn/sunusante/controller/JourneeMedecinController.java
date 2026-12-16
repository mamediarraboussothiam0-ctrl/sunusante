package sn.sunusante.controller;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import sn.sunusante.Contexte;
import sn.sunusante.model.Agenda.CaseAgenda;
import sn.sunusante.model.Agenda.StatutCreneau;
import sn.sunusante.model.Medical.PatientDuJour;
import sn.sunusante.model.RendezVous.Statut;
import sn.sunusante.util.Session;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Contrôleur de JourneeMedecin.fxml : la journée du médecin (arrivées, absences, consultations). */
public final class JourneeMedecinController {

    private final Contexte ctx;
    private final Session session;
    private final EspaceMedecinController espace;

    @FXML private VBox page;
    @FXML private Bandeau bandeau;
    @FXML private ProgressIndicator chargement;

    public JourneeMedecinController(Contexte ctx, Session session, EspaceMedecinController espace) {
        this.ctx = ctx;
        this.session = session;
        this.espace = espace;
    }

    private record Journee(List<PatientDuJour> patients, List<CaseAgenda> creneaux) {
    }

    @FXML
    private void initialize() {
        LocalDate jour = LocalDate.now(ctx.horloge);
        Async.executer(null, () -> new Journee(ctx.consultations.journee(jour), ctx.agenda.agenda(jour, jour.plusDays(1))), j -> {
            page.getChildren().remove(chargement);
            long vus = j.patients().stream().filter(p -> p.statut() == Statut.TERMINE).count();
            page.getChildren().addAll(accueil(jour, j.patients()), compteurs(j),
                    Tableaux.progression(vus, j.patients().size(), "Avancement de la journée : " + vus + " patient(s) vu(s) sur "
                            + j.patients().size()), liste(j.patients()));
        }, e -> bandeau.erreur(Async.message(e)));
    }

    private Node accueil(LocalDate jour, List<PatientDuJour> patients) {
        long enAttente = patients.stream().filter(p -> p.statut() == Statut.ARRIVE).count();
        PatientDuJour prochain = patients.stream().filter(p -> p.statut() == Statut.ARRIVE || p.statut() == Statut.CONFIRME)
                .findFirst().orElse(null);
        String resume = patients.isEmpty() ? "Aucun patient prévu aujourd'hui. Vos créneaux libres restent proposés à l'accueil."
                : patients.size() + " patient(s) aujourd'hui"
                + (enAttente > 0 ? "  ·  " + enAttente + " en salle d'attente" : "")
                + (prochain != null ? "  ·  Prochain : " + Formats.HEURE.format(prochain.debut()) + ", " + prochain.patient()
                : "  ·  Toutes les consultations du jour sont terminées.");
        return Tableaux.bandeauAccueil("Espace médecin  ·  " + Formats.capitaliser(Formats.JOUR_LONG.format(jour)),
                "Bonjour " + session.nomAffiche(), resume, "mdmz-medical_services");
    }

    private Node compteurs(Journee j) {
        long attendus = j.patients().stream().filter(p -> p.statut() == Statut.CONFIRME).count();
        long arrives = j.patients().stream().filter(p -> p.statut() == Statut.ARRIVE || p.statut() == Statut.EN_CONSULTATION).count();
        long vus = j.patients().stream().filter(p -> p.statut() == Statut.TERMINE).count();
        long libres = j.creneaux().stream().filter(c -> c.statut() == StatutCreneau.LIBRE).count();
        return Tableaux.rangee(
                Tableaux.indicateur("mdal-hourglass_empty", String.valueOf(attendus), "Patients attendus", "attente"),
                Tableaux.indicateur("mdmz-person", String.valueOf(arrives), "En salle d'attente", "info"),
                Tableaux.indicateur("mdal-check_circle", String.valueOf(vus), "Consultations terminées", "succes"),
                Tableaux.indicateur("mdmz-schedule", String.valueOf(libres), "Créneaux encore libres", "neutre"));
    }

    private Node liste(List<PatientDuJour> patients) {
        VBox carte = Composants.carte(Tableaux.enTete("Patients du jour", null));
        if (patients.isEmpty()) {
            carte.getChildren().add(Composants.discret("Aucun rendez-vous aujourd'hui."));
        }
        LocalDateTime maintenant = LocalDateTime.now(ctx.horloge);
        for (PatientDuJour p : patients) {
            Label nom = new Label(p.patient());
            nom.getStyleClass().addAll("valeur", "nom-patient");
            VBox qui = new VBox(2, nom, Composants.discret("Dossier " + p.numeroDossier()
                    + (p.type() == sn.sunusante.model.RendezVous.Type.PREMIERE_CONSULTATION ? " · 1re consultation" : " · " + p.type().name().toLowerCase().replace('_', ' '))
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
                    actions.getChildren().add(action("Arrivé", () -> ctx.consultations.marquerArrivee(p.rendezVousId())));
                    if (!p.debut().isAfter(maintenant)) {
                        actions.getChildren().add(action("Absent", () -> ctx.consultations.marquerAbsent(p.rendezVousId())));
                    }
                    actions.getChildren().add(consulter(p, "Consulter"));
                }
                case ARRIVE -> actions.getChildren().add(consulter(p, "Consulter"));
                case EN_CONSULTATION -> actions.getChildren().add(consulter(p, "Reprendre"));
                case TERMINE -> {
                    if (p.consultationId() != null) {
                        Button voir = Composants.lien("Voir");
                        voir.setOnAction(e -> ouvrirConsultation(p.consultationId()));
                        actions.getChildren().add(voir);
                    }
                }
                default -> { }
            }
            HBox h = new HBox(16, Tableaux.blocHeure(p.debut()), Tableaux.avatar(p.patient()), qui, actions);
            h.setAlignment(Pos.CENTER_LEFT);
            h.getStyleClass().addAll("ligne-planning", "ligne-" + p.statut().name().toLowerCase());
            carte.getChildren().add(h);
        }
        return carte;
    }

    private Button action(String libelle, Runnable r) {
        Button b = Composants.lien(libelle);
        b.setOnAction(e -> Async.executer(b, () -> {
            r.run();
            return null;
        }, ok -> espace.afficherJournee(), err -> bandeau.erreur(Async.message(err))));
        return b;
    }

    private Button consulter(PatientDuJour p, String libelle) {
        Button b = Composants.primaire(libelle);
        b.setDefaultButton(false);
        b.setMaxWidth(160);
        b.setOnAction(e -> Async.executer(b, () -> ctx.consultations.demarrer(p.rendezVousId()),
                this::ouvrirConsultation, err -> bandeau.erreur(Async.message(err))));
        return b;
    }

    private void ouvrirConsultation(long consultationId) {
        espace.ouvrirConsultation(consultationId, espace::afficherJournee);
    }

    private static String style(Statut s) {
        return switch (s) {
            case CONFIRME -> "pastille-neutre";
            case ARRIVE, EN_CONSULTATION -> "pastille-info";
            case TERMINE -> "pastille-succes";
            case ABSENT -> "pastille-danger";
            default -> "pastille-neutre";
        };
    }
}
