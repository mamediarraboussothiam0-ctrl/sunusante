package sn.sunusante.controller;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import sn.sunusante.Contexte;
import sn.sunusante.model.Agenda;
import sn.sunusante.model.Agenda.Indisponibilite;
import sn.sunusante.model.Agenda.Lieu;
import sn.sunusante.model.Agenda.Plage;
import sn.sunusante.model.Agenda.TypeIndisponibilite;
import sn.sunusante.model.Exceptions.ValidationException;
import sn.sunusante.service.AgendaService;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

/** Contrôleur de Disponibilites.fxml : plages, absences et créneaux exceptionnels du médecin. */
public final class DisponibilitesController {

    private final Contexte ctx;

    @FXML private Bandeau bandeau;
    @FXML private VBox listePlages;
    @FXML private VBox listeAbsences;
    @FXML private ComboBox<DayOfWeek> jour;
    @FXML private ComboBox<LocalTime> debut;
    @FXML private ComboBox<LocalTime> fin;
    @FXML private ComboBox<Integer> duree;
    @FXML private ComboBox<Lieu> lieuPlage;
    @FXML private DatePicker aPartirDu;
    @FXML private Label apercu;
    @FXML private Button ajouter;
    @FXML private DatePicker absenceDu;
    @FXML private DatePicker absenceAu;
    @FXML private ComboBox<TypeIndisponibilite> typeAbsence;
    @FXML private TextField motifAbsence;
    @FXML private Button declarer;
    @FXML private DatePicker dateExceptionnelle;
    @FXML private ComboBox<LocalTime> heureExceptionnelle;
    @FXML private ComboBox<Integer> dureeExceptionnelle;
    @FXML private ComboBox<Lieu> lieuExceptionnel;
    @FXML private Button ouvrir;

    public DisponibilitesController(Contexte ctx) {
        this.ctx = ctx;
    }

    @FXML
    private void initialize() {
        // Nouvelle plage
        jour.getItems().setAll(DayOfWeek.values());
        jour.setConverter(convertisseur(Formats::jour));
        jour.setValue(DayOfWeek.MONDAY);
        Formats.configurerHeure(debut, LocalTime.of(8, 0));
        Formats.configurerHeure(fin, LocalTime.of(12, 0));
        configurerDuree(duree, 30);
        Formats.configurerDate(aPartirDu, LocalDate.now(ctx.horloge));
        debut.valueProperty().addListener((o, a, n) -> majApercu());
        fin.valueProperty().addListener((o, a, n) -> majApercu());
        duree.valueProperty().addListener((o, a, n) -> majApercu());
        majApercu();

        // Absences
        Formats.configurerDate(absenceDu, null);
        Formats.configurerDate(absenceAu, null);
        typeAbsence.getItems().setAll(TypeIndisponibilite.values());
        typeAbsence.setValue(TypeIndisponibilite.CONGE);

        // Créneau exceptionnel
        Formats.configurerDate(dateExceptionnelle, null);
        Formats.configurerHeure(heureExceptionnelle, LocalTime.of(14, 0));
        configurerDuree(dureeExceptionnelle, 30);

        chargerLieux();
        rafraichir();
    }

    private void chargerLieux() {
        for (ComboBox<Lieu> c : List.of(lieuPlage, lieuExceptionnel)) {
            c.setMaxWidth(Double.MAX_VALUE);
        }
        Async.executer(null, () -> List.of(ctx.agenda.lieux(), List.of(ctx.agenda.monLieuPrincipal())), r -> {
            for (ComboBox<Lieu> c : List.of(lieuPlage, lieuExceptionnel)) {
                c.getItems().setAll(r.get(0));
                Lieu principal = r.get(1).get(0);
                c.getItems().stream().filter(l -> l.id() == principal.id()).findFirst().ifPresent(c::setValue);
            }
        }, erreur -> bandeau.erreur(Async.message(erreur)));
    }

    private void rafraichir() {
        listePlages.getChildren().setAll(new ProgressIndicator());
        Async.executer(null, ctx.agenda::mesPlages, plages -> {
            listePlages.getChildren().clear();
            if (plages.isEmpty()) {
                listePlages.getChildren().add(Composants.discret("Aucune plage : les patients ne peuvent pas encore réserver avec vous."));
            }
            plages.forEach(p -> listePlages.getChildren().add(lignePlage(p)));
        }, erreur -> bandeau.erreur(Async.message(erreur)));
        Async.executer(null, ctx.agenda::mesIndisponibilites, absences -> {
            listeAbsences.getChildren().clear();
            if (absences.isEmpty()) {
                listeAbsences.getChildren().add(Composants.discret("Aucune absence prévue."));
            }
            absences.forEach(a -> listeAbsences.getChildren().add(ligneAbsence(a)));
        }, erreur -> bandeau.erreur(Async.message(erreur)));
    }

    // --- Plages -----------------------------------------------------------------------------------

    private void majApercu() {
        if (debut.getValue() == null || fin.getValue() == null || duree.getValue() == null) {
            return;
        }
        List<Agenda.Intervalle> l = Agenda.decouper(LocalDate.now(ctx.horloge), debut.getValue(), fin.getValue(), duree.getValue());
        apercu.setText(l.isEmpty() ? "Aucune consultation ne tient dans cette plage."
                : l.size() + " consultation" + (l.size() > 1 ? "s" : "") + " par jour : "
                + l.stream().limit(6).map(i -> Formats.HEURE.format(i.debut())).collect(Collectors.joining(", "))
                + (l.size() > 6 ? " …" : ""));
    }

    @FXML
    private void ajouterPlage() {
        if (lieuPlage.getValue() == null) {
            bandeau.erreur("Choisissez le lieu de consultation.");
            return;
        }
        Async.executer(ajouter, () -> ctx.agenda.ajouterPlage(jour.getValue(), debut.getValue(), fin.getValue(),
                        duree.getValue(), lieuPlage.getValue().id(), Formats.valeur(aPartirDu), null),
                r -> {
                    bandeau.succes("Plage ajoutée : " + r.creneauxGeneres() + " créneaux générés et proposés aux patients.");
                    rafraichir();
                }, this::erreur);
    }

    private Node lignePlage(Plage p) {
        Label texte = new Label(Formats.jour(p.jour()) + "  " + Formats.HEURE.format(p.debut()) + " – "
                + Formats.HEURE.format(p.fin()) + "  ·  " + p.dureeMinutes() + " min  ·  " + p.nombreParJour()
                + " consultations");
        texte.getStyleClass().add("valeur");
        Label lieu = Composants.discret(p.lieu() + "  ·  depuis le " + Formats.DATE_COURTE.format(p.valideDu())
                + (p.valideAu() != null ? " jusqu'au " + Formats.DATE_COURTE.format(p.valideAu()) : ""));
        VBox infos = new VBox(2, texte, lieu);
        HBox.setHgrow(infos, Priority.ALWAYS);
        HBox ligne = new HBox(12, infos);
        ligne.setAlignment(Pos.CENTER_LEFT);
        ligne.getStyleClass().add("ligne-liste");
        if (p.active()) {
            Button desactiver = Composants.lien("Désactiver");
            desactiver.setOnAction(e -> {
                if (confirmer("Désactiver la plage du " + Formats.jour(p.jour()).toLowerCase() + " ?",
                        "Les créneaux libres à venir ne seront plus proposés. Les rendez-vous déjà pris sont conservés.")) {
                    Async.executer(desactiver, () -> ctx.agenda.desactiverPlage(p.id()), r -> {
                        bandeau.succes(r.creneauxRetires() + " créneau(x) retiré(s)."
                                + (r.rendezVousConserves() > 0 ? " " + r.rendezVousConserves()
                                + " rendez-vous déjà pris restent dans votre agenda." : ""));
                        rafraichir();
                    }, this::erreur);
                }
            });
            ligne.getChildren().add(desactiver);
        } else {
            ligne.getChildren().add(Composants.pastille("Désactivée", "pastille-neutre"));
            ligne.getStyleClass().add("inactive");
        }
        return ligne;
    }

    // --- Absences ---------------------------------------------------------------------------------

    @FXML
    private void declarerAbsence() {
        LocalDate d = Formats.valeur(absenceDu);
        LocalDate f = Formats.valeur(absenceAu) == null ? d : Formats.valeur(absenceAu);
        if (d == null) {
            bandeau.erreur("Indiquez au moins le premier jour d'absence.");
            return;
        }
        LocalDateTime debutAbsence = d.atStartOfDay();
        LocalDateTime finAbsence = f.plusDays(1).atStartOfDay();
        Async.executer(declarer, () -> ctx.agenda.apercuIndisponibilite(debutAbsence, finAbsence), apercuAbsence -> {
            StringBuilder msg = new StringBuilder();
            msg.append(apercuAbsence.creneauxLibres()).append(" créneau(x) libre(s) seront fermés.\n");
            if (apercuAbsence.rendezVous().isEmpty()) {
                msg.append("Aucun rendez-vous n'est touché.");
            } else {
                msg.append(apercuAbsence.rendezVous().size()).append(" rendez-vous seront à reprogrammer ; les patients ")
                        .append("seront prévenus immédiatement par email et dans l'application :\n");
                apercuAbsence.rendezVous().forEach(r -> msg.append("  • ").append(Formats.JOUR_MOIS.format(r.debut()))
                        .append(" ").append(Formats.HEURE.format(r.debut())).append(" — ").append(r.prenom()).append("\n"));
            }
            if (confirmer("Confirmer l'absence du " + Formats.DATE_COURTE.format(d) + " au " + Formats.DATE_COURTE.format(f) + " ?",
                    msg.toString())) {
                Async.executer(declarer, () -> ctx.agenda.declarerIndisponibilite(debutAbsence, finAbsence,
                                typeAbsence.getValue(), motifAbsence.getText()),
                        r -> {
                            bandeau.succes("Absence enregistrée : " + r.creneauxBloques() + " créneau(x) fermé(s)"
                                    + (r.rendezVousAReprogrammer() > 0 ? ", " + r.rendezVousAReprogrammer()
                                    + " patient(s) prévenu(s)." : "."));
                            motifAbsence.clear();
                            rafraichir();
                        }, this::erreur);
            }
        }, this::erreur);
    }

    private Node ligneAbsence(Indisponibilite a) {
        Label texte = new Label(a.type().libelle + " : du " + Formats.JOUR_LONG.format(a.debut()) + " au "
                + Formats.JOUR_LONG.format(a.fin().minusMinutes(1)));
        texte.getStyleClass().add("valeur");
        VBox infos = new VBox(2, texte);
        if (a.motif() != null) {
            infos.getChildren().add(Composants.discret(a.motif()));
        }
        HBox.setHgrow(infos, Priority.ALWAYS);
        Button annuler = Composants.lien("Annuler l'absence");
        annuler.setOnAction(e -> {
            if (confirmer("Annuler cette absence ?", "Les créneaux fermés redeviendront réservables. "
                    + "Les rendez-vous déjà reprogrammés ne sont pas rétablis automatiquement.")) {
                Async.executer(annuler, () -> ctx.agenda.annulerIndisponibilite(a.id()), n -> {
                    bandeau.succes("Absence annulée : " + n + " créneau(x) rouvert(s).");
                    rafraichir();
                }, this::erreur);
            }
        });
        HBox ligne = new HBox(12, infos, annuler);
        ligne.setAlignment(Pos.CENTER_LEFT);
        ligne.getStyleClass().add("ligne-liste");
        return ligne;
    }

    // --- Créneau exceptionnel ---------------------------------------------------------------------

    @FXML
    private void ouvrirCreneau() {
        if (lieuExceptionnel.getValue() == null) {
            bandeau.erreur("Choisissez le lieu de consultation.");
            return;
        }
        Async.executer(ouvrir, () -> ctx.agenda.ouvrirCreneauExceptionnel(Formats.valeur(dateExceptionnelle),
                heureExceptionnelle.getValue(), dureeExceptionnelle.getValue(), lieuExceptionnel.getValue().id()), id -> {
            bandeau.succes("Créneau exceptionnel ouvert : il est proposé aux patients.");
            dateExceptionnelle.setValue(null);
            dateExceptionnelle.getEditor().clear();
        }, this::erreur);
    }

    // --- Utilitaires ------------------------------------------------------------------------------

    private void erreur(Throwable e) {
        bandeau.erreur(e instanceof ValidationException v ? String.join(" ", v.erreurs().values()) : Async.message(e));
    }

    private static void configurerDuree(ComboBox<Integer> c, int valeur) {
        c.getItems().setAll(AgendaService.DUREES_AUTORISEES.stream().sorted().toList());
        c.setConverter(convertisseur(m -> m + " minutes"));
        c.setValue(valeur);
    }

    private static <T> StringConverter<T> convertisseur(java.util.function.Function<T, String> f) {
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

    private static boolean confirmer(String titre, String texte) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, texte, new ButtonType("Confirmer"), ButtonType.CANCEL);
        a.setTitle("Confirmation");
        a.setHeaderText(titre);
        return a.showAndWait().filter(b -> b.getText().equals("Confirmer")).isPresent();
    }
}
