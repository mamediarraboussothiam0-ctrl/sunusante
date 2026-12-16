package sn.sunusante.ui.medecin;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import sn.sunusante.domain.Agenda;
import sn.sunusante.domain.Agenda.Indisponibilite;
import sn.sunusante.domain.Agenda.Lieu;
import sn.sunusante.domain.Agenda.Plage;
import sn.sunusante.domain.Agenda.TypeIndisponibilite;
import sn.sunusante.domain.Exceptions.ValidationException;
import sn.sunusante.service.AgendaService;
import sn.sunusante.ui.Composants;
import sn.sunusante.ui.Formats;
import sn.sunusante.ui.composants.Bandeau;
import sn.sunusante.ui.mvc.ControleurFx;
import sn.sunusante.ui.mvc.Dialogues;
import sn.sunusante.ui.mvc.MessagesErreur;
import sn.sunusante.ui.mvc.Taches;
import sn.sunusante.ui.mvc.Textes;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Contrôleur « Mes disponibilités » : les plages génèrent les créneaux sur 8 semaines ; une absence ferme les créneaux
 * libres et met les rendez-vous touchés « à reprogrammer » (le médecin voit l'impact avant de confirmer) ; créneau
 * exceptionnel. Vue : Disponibilites.fxml.
 */
public final class DisponibilitesController extends ControleurFx {

    @FXML
    Bandeau bandeau;
    @FXML
    VBox listePlages, listeAbsences;
    @FXML
    ComboBox<DayOfWeek> jourPlage;
    @FXML
    ComboBox<LocalTime> debutPlage, finPlage, heureExceptionnel;
    @FXML
    ComboBox<Integer> dureePlage, dureeExceptionnel;
    @FXML
    ComboBox<Lieu> lieuPlage, lieuExceptionnel;
    @FXML
    DatePicker aPartirDu, absenceDu, absenceAu, dateExceptionnel;
    @FXML
    ComboBox<TypeIndisponibilite> typeAbsence;
    @FXML
    TextField motifAbsence;
    @FXML
    Label apercu;

    private final AgendaService agenda;
    private final Taches taches;
    private final Dialogues dialogues;
    private final Clock horloge;

    private record Lieux(List<Lieu> lieux, Lieu principal) {
    }

    public DisponibilitesController(AgendaService agenda, Taches taches, Dialogues dialogues, Clock horloge) {
        this.agenda = agenda;
        this.taches = taches;
        this.dialogues = dialogues;
        this.horloge = horloge;
        charger("Disponibilites.fxml");
        preparerFormulaires();
        taches.executer(() -> new Lieux(agenda.lieux(), agenda.monLieuPrincipal()), l -> {
            for (ComboBox<Lieu> c : List.of(lieuPlage, lieuExceptionnel)) {
                c.getItems().setAll(l.lieux());
                l.lieux().stream().filter(x -> x.id() == l.principal().id()).findFirst().ifPresent(c::setValue);
            }
        }, this::echec);
        rafraichir();
    }

    private void preparerFormulaires() {
        jourPlage.getItems().setAll(DayOfWeek.values());
        jourPlage.setConverter(convertisseur(Textes::jour));
        jourPlage.setValue(DayOfWeek.MONDAY);
        for (ComboBox<LocalTime> c : List.of(debutPlage, finPlage, heureExceptionnel)) {
            c.getItems().setAll(Formats.heures(LocalTime.of(6, 0), LocalTime.of(21, 0)));
            c.setConverter(convertisseur(Textes.HEURE::format));
            c.setVisibleRowCount(10);
        }
        debutPlage.setValue(LocalTime.of(8, 0));
        finPlage.setValue(LocalTime.of(12, 0));
        heureExceptionnel.setValue(LocalTime.of(14, 0));
        for (ComboBox<Integer> c : List.of(dureePlage, dureeExceptionnel)) {
            c.getItems().setAll(AgendaService.DUREES_AUTORISEES.stream().sorted().toList());
            c.setConverter(convertisseur(m -> m + " minutes"));
            c.setValue(30);
        }
        for (DatePicker d : List.of(aPartirDu, absenceDu, absenceAu, dateExceptionnel)) {
            Formats.configurerDate(d);
        }
        aPartirDu.setValue(LocalDate.now(horloge));
        typeAbsence.getItems().setAll(TypeIndisponibilite.values());
        typeAbsence.setValue(TypeIndisponibilite.CONGE);
        lieuPlage.setMaxWidth(Double.MAX_VALUE);
        lieuExceptionnel.setMaxWidth(Double.MAX_VALUE);
        // L'aperçu « n consultations par jour » suit la saisie
        debutPlage.valueProperty().addListener((o, a, n) -> majApercu());
        finPlage.valueProperty().addListener((o, a, n) -> majApercu());
        dureePlage.valueProperty().addListener((o, a, n) -> majApercu());
        majApercu();
    }

    private static <T> StringConverter<T> convertisseur(Function<T, String> f) {
        return new StringConverter<>() {
            @Override
            public String toString(T t) {
                return t == null ? "" : f.apply(t);
            }

            @Override
            public T fromString(String s) {
                return null;
            }
        };
    }

    private void rafraichir() {
        taches.executer(agenda::mesPlages, this::afficherPlages, this::echec);
        taches.executer(agenda::mesIndisponibilites, this::afficherAbsences, this::echec);
    }

    // --- Plages -----------------------------------------------------------------------------------

    void majApercu() {
        if (debutPlage.getValue() == null || finPlage.getValue() == null || dureePlage.getValue() == null) {
            apercu.setText("");
            return;
        }
        List<Agenda.Intervalle> l = Agenda.decouper(LocalDate.now(horloge), debutPlage.getValue(), finPlage.getValue(),
                dureePlage.getValue());
        apercu.setText(l.isEmpty() ? "Aucune consultation ne tient dans cette plage."
                : Textes.pluriel(l.size(), "consultation") + " par jour : "
                + l.stream().limit(6).map(i -> Textes.HEURE.format(i.debut())).collect(Collectors.joining(", "))
                + (l.size() > 6 ? " …" : ""));
    }

    private void afficherPlages(List<Plage> plages) {
        listePlages.getChildren().clear();
        if (plages.isEmpty()) {
            listePlages.getChildren().add(Composants.discret("Aucune plage : les patients ne peuvent pas encore réserver avec vous."));
        }
        for (Plage p : plages) {
            Label texte = new Label(Textes.jour(p.jour()) + "  " + Textes.HEURE.format(p.debut()) + " – "
                    + Textes.HEURE.format(p.fin()) + "  ·  " + p.dureeMinutes() + " min  ·  " + p.nombreParJour() + " consultations");
            texte.getStyleClass().add("valeur");
            VBox infos = new VBox(2, texte, Composants.discret(p.lieu() + "  ·  depuis le " + Textes.DATE_COURTE.format(p.valideDu())
                    + (p.valideAu() != null ? " jusqu'au " + Textes.DATE_COURTE.format(p.valideAu()) : "")));
            HBox.setHgrow(infos, Priority.ALWAYS);
            HBox ligne = new HBox(12, infos);
            ligne.setAlignment(Pos.CENTER_LEFT);
            ligne.getStyleClass().add("ligne-liste");
            if (p.active()) {
                Button desactiver = Composants.lien("Désactiver");
                desactiver.setOnAction(e -> desactiver(p));
                ligne.getChildren().add(desactiver);
            } else {
                ligne.getChildren().add(Composants.pastille("Désactivée", "pastille-neutre"));
                ligne.getStyleClass().add("inactive");
            }
            listePlages.getChildren().add(ligne);
        }
    }

    @FXML
    void ajouterPlage() {
        if (lieuPlage.getValue() == null) {
            bandeau.erreur("Choisissez le lieu de consultation.");
            return;
        }
        DayOfWeek jour = jourPlage.getValue();
        LocalTime debut = debutPlage.getValue();
        LocalTime fin = finPlage.getValue();
        int duree = dureePlage.getValue();
        long lieu = lieuPlage.getValue().id();
        LocalDate aPartir = Formats.valeur(aPartirDu);
        taches.executer(() -> agenda.ajouterPlage(jour, debut, fin, duree, lieu, aPartir, null), r -> {
            bandeau.succes("Plage ajoutée : " + r.creneauxGeneres() + " créneaux générés et proposés aux patients.");
            rafraichir();
        }, this::echec);
    }

    void desactiver(Plage p) {
        if (!dialogues.confirmer("Désactiver la plage du " + Textes.jour(p.jour()).toLowerCase() + " ?",
                "Les créneaux libres à venir ne seront plus proposés. Les rendez-vous déjà pris sont conservés.", "Confirmer")) {
            return;
        }
        taches.executer(() -> agenda.desactiverPlage(p.id()), r -> {
            bandeau.succes(r.creneauxRetires() + " créneau(x) retiré(s)." + (r.rendezVousConserves() > 0
                    ? " " + r.rendezVousConserves() + " rendez-vous déjà pris restent dans votre agenda." : ""));
            rafraichir();
        }, this::echec);
    }

    // --- Absences ---------------------------------------------------------------------------------

    private void afficherAbsences(List<Indisponibilite> absences) {
        listeAbsences.getChildren().clear();
        if (absences.isEmpty()) {
            listeAbsences.getChildren().add(Composants.discret("Aucune absence prévue."));
        }
        for (Indisponibilite a : absences) {
            Label texte = new Label(a.type().libelle + " : du " + Textes.JOUR_LONG.format(a.debut()) + " au "
                    + Textes.JOUR_LONG.format(a.fin().minusMinutes(1)));
            texte.getStyleClass().add("valeur");
            VBox infos = new VBox(2, texte);
            if (a.motif() != null) {
                infos.getChildren().add(Composants.discret(a.motif()));
            }
            HBox.setHgrow(infos, Priority.ALWAYS);
            Button annuler = Composants.lien("Annuler l'absence");
            annuler.setOnAction(e -> annulerAbsence(a));
            HBox ligne = new HBox(12, infos, annuler);
            ligne.setAlignment(Pos.CENTER_LEFT);
            ligne.getStyleClass().add("ligne-liste");
            listeAbsences.getChildren().add(ligne);
        }
    }

    @FXML
    void declarerAbsence() {
        LocalDate du = Formats.valeur(absenceDu);
        if (du == null) {
            bandeau.erreur("Indiquez au moins le premier jour d'absence.");
            return;
        }
        LocalDate fin = Formats.valeur(absenceAu) == null ? du : Formats.valeur(absenceAu);
        LocalDateTime debut = du.atStartOfDay();
        LocalDateTime finExclue = fin.plusDays(1).atStartOfDay();
        TypeIndisponibilite type = typeAbsence.getValue();
        String motif = motifAbsence.getText();
        taches.executer(() -> agenda.apercuIndisponibilite(debut, finExclue), ap -> {
            StringBuilder msg = new StringBuilder();
            msg.append(ap.creneauxLibres()).append(" créneau(x) libre(s) seront fermés.\n");
            if (ap.rendezVous().isEmpty()) {
                msg.append("Aucun rendez-vous n'est touché.");
            } else {
                msg.append(ap.rendezVous().size()).append(" rendez-vous seront à reprogrammer ; les patients seront ")
                        .append("prévenus (email, SMS, ou appel de l'accueil) et prioritaires pour une nouvelle date :\n");
                ap.rendezVous().forEach(r -> msg.append("  • ").append(Textes.JOUR_MOIS.format(r.debut())).append(" ")
                        .append(Textes.HEURE.format(r.debut())).append(" — ").append(r.prenom()).append("\n"));
            }
            if (dialogues.confirmer("Confirmer l'absence du " + Textes.DATE_COURTE.format(du) + " au "
                    + Textes.DATE_COURTE.format(fin) + " ?", msg.toString(), "Confirmer")) {
                taches.executer(() -> agenda.declarerIndisponibilite(debut, finExclue, type, motif), r -> {
                    bandeau.succes("Absence enregistrée : " + r.creneauxBloques() + " créneau(x) fermé(s)"
                            + (r.rendezVousAReprogrammer() > 0 ? ", " + r.rendezVousAReprogrammer() + " patient(s) prévenu(s)." : "."));
                    motifAbsence.clear();
                    rafraichir();
                }, this::echec);
            }
        }, this::echec);
    }

    void annulerAbsence(Indisponibilite a) {
        if (!dialogues.confirmer("Annuler cette absence ?", "Les créneaux fermés redeviendront réservables. "
                + "Les rendez-vous déjà reprogrammés ne sont pas rétablis automatiquement.", "Confirmer")) {
            return;
        }
        taches.executer(() -> agenda.annulerIndisponibilite(a.id()), n -> {
            bandeau.succes("Absence annulée : " + n + " créneau(x) rouvert(s).");
            rafraichir();
        }, this::echec);
    }

    // --- Créneau exceptionnel ---------------------------------------------------------------------

    @FXML
    void ouvrirExceptionnel() {
        if (lieuExceptionnel.getValue() == null) {
            bandeau.erreur("Choisissez le lieu de consultation.");
            return;
        }
        LocalDate date = Formats.valeur(dateExceptionnel);
        LocalTime heure = heureExceptionnel.getValue();
        int duree = dureeExceptionnel.getValue();
        long lieu = lieuExceptionnel.getValue().id();
        taches.executer(() -> agenda.ouvrirCreneauExceptionnel(date, heure, duree, lieu), id -> {
            bandeau.succes("Créneau exceptionnel ouvert : il est proposé aux patients.");
            dateExceptionnel.setValue(null);
            dateExceptionnel.getEditor().clear();
        }, this::echec);
    }

    private void echec(Throwable e) {
        bandeau.erreur(e instanceof ValidationException v ? String.join(" ", v.erreurs().values()) : MessagesErreur.message(e));
    }
}
