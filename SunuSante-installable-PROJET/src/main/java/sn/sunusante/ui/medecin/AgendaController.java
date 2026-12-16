package sn.sunusante.ui.medecin;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.geometry.Side;
import javafx.scene.Node;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import sn.sunusante.domain.Agenda.CaseAgenda;
import sn.sunusante.domain.Agenda.StatutCreneau;
import sn.sunusante.service.AgendaService;
import sn.sunusante.ui.Composants;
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
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Contrôleur « Agenda » du médecin : vue semaine (créneau par créneau) ou mois (charge par jour), navigation, blocage
 * et réouverture de créneaux. Les grilles ({@link GridPane}) sont construites à partir des données. Vue : Agenda.fxml.
 */
public final class AgendaController extends ControleurFx {

    private static final DateTimeFormatter JOUR_MOIS = DateTimeFormatter.ofPattern("d MMMM", Locale.FRENCH);
    private static final String[] JOURS = {"Lun", "Mar", "Mer", "Jeu", "Ven", "Sam", "Dim"};

    @FXML
    Label periode;
    @FXML
    ToggleButton semaine, mois;
    @FXML
    Bandeau bandeau;
    @FXML
    VBox zone;

    private final AgendaService agenda;
    private final Taches taches;
    private final Dialogues dialogues;
    private final Clock horloge;
    LocalDate reference;
    boolean enSemaine = true;

    public AgendaController(AgendaService agenda, Taches taches, Dialogues dialogues, Clock horloge) {
        this.agenda = agenda;
        this.taches = taches;
        this.dialogues = dialogues;
        this.horloge = horloge;
        this.reference = LocalDate.now(horloge);
        charger("Agenda.fxml");
        charger();
    }

    @FXML
    void precedent() {
        reference = enSemaine ? reference.minusWeeks(1) : reference.minusMonths(1);
        charger();
    }

    @FXML
    void suivant() {
        reference = enSemaine ? reference.plusWeeks(1) : reference.plusMonths(1);
        charger();
    }

    @FXML
    void aujourdhui() {
        reference = LocalDate.now(horloge);
        charger();
    }

    @FXML
    void vueSemaine() {
        enSemaine = true;
        charger();
    }

    @FXML
    void vueMois() {
        enSemaine = false;
        charger();
    }

    /** « Semaine du 5 au 11 octobre 2026 », ou « Octobre 2026 ». */
    String titre() {
        if (enSemaine) {
            LocalDate lundi = reference.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            LocalDate dimanche = lundi.plusDays(6);
            return "Semaine du " + (lundi.getMonth() == dimanche.getMonth() ? String.valueOf(lundi.getDayOfMonth()) : JOUR_MOIS.format(lundi))
                    + " au " + JOUR_MOIS.format(dimanche) + " " + dimanche.getYear();
        }
        return Textes.capitaliser(Textes.MOIS_ANNEE.format(YearMonth.from(reference)));
    }

    private void charger() {
        bandeau.masquer();
        LocalDate du;
        LocalDate au;
        if (enSemaine) {
            du = reference.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            au = du.plusDays(7);
        } else {
            YearMonth ym = YearMonth.from(reference);
            du = ym.atDay(1).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            au = ym.atEndOfMonth().with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY)).plusDays(1);
        }
        periode.setText(titre());
        (enSemaine ? semaine : mois).setSelected(true); // un clic sur le bouton actif ne le désélectionne pas
        zone.getChildren().setAll(new ProgressIndicator());
        boolean vueSemaine = enSemaine;
        taches.executer(() -> agenda.agenda(du, au), cases -> {
            Map<LocalDate, List<CaseAgenda>> parJour = cases.stream()
                    .collect(Collectors.groupingBy(c -> c.debut().toLocalDate(), TreeMap::new, Collectors.toList()));
            if (vueSemaine) {
                afficherSemaine(du, parJour.containsKey(du.plusDays(6)) ? 7 : 6, parJour);
            } else {
                afficherMois(du, au, parJour);
            }
        }, e -> {
            zone.getChildren().clear();
            bandeau.erreur(MessagesErreur.message(e));
        });
    }

    // --- Semaine ----------------------------------------------------------------------------------

    private void afficherSemaine(LocalDate lundi, int jours, Map<LocalDate, List<CaseAgenda>> parJour) {
        LocalDate aujourdhui = LocalDate.now(horloge);
        GridPane g = new GridPane();
        g.setHgap(10);
        g.getStyleClass().add("grille-semaine");
        for (int i = 0; i < jours; i++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setPercentWidth(100.0 / jours);
            g.getColumnConstraints().add(cc);
            LocalDate d = lundi.plusDays(i);
            Label entete = new Label(Textes.capitaliser(Textes.JOUR_MOIS.format(d)));
            entete.getStyleClass().add("entete-jour");
            if (d.equals(aujourdhui)) {
                entete.getStyleClass().add("aujourdhui");
            }
            VBox colonne = new VBox(6, entete);
            colonne.getStyleClass().add("colonne-jour");
            List<CaseAgenda> duJour = parJour.getOrDefault(d, List.of());
            if (duJour.isEmpty()) {
                colonne.getChildren().add(Composants.discret("Pas de consultation"));
            }
            duJour.forEach(c -> colonne.getChildren().add(tuile(c)));
            g.add(colonne, i, 0);
        }
        zone.getChildren().setAll(g);
        if (parJour.isEmpty()) {
            zone.getChildren().add(Composants.discret("Aucun créneau cette semaine. Ajoutez vos plages dans « Disponibilités » : "
                    + "les créneaux sont générés automatiquement."));
        }
    }

    private Node tuile(CaseAgenda c) {
        Label h = new Label(Textes.HEURE.format(c.debut()) + (c.exceptionnel() ? " ★" : ""));
        h.getStyleClass().add("tuile-heure");
        h.setMinWidth(Region.USE_PREF_SIZE);
        Label d = new Label(switch (c.statut()) {
            case LIBRE -> "Libre";
            case RESERVE -> c.patient() != null ? c.patient() : "Réservé";
            case BLOQUE -> c.motifBlocage() != null ? c.motifBlocage() : "Bloqué";
            case SUPPRIME -> "";
        });
        d.getStyleClass().add("tuile-detail");
        d.setWrapText(true);
        HBox t = new HBox(8, h, d);
        t.setAlignment(Pos.CENTER_LEFT);
        t.getStyleClass().addAll("tuile", "tuile-" + c.statut().name().toLowerCase());
        t.setMaxWidth(Double.MAX_VALUE);
        Tooltip bulle = new Tooltip(Textes.HEURE.format(c.debut()) + " – " + Textes.HEURE.format(c.fin())
                + "\n" + c.lieu() + (c.numeroDossier() != null ? "\nDossier " + c.numeroDossier() : "")
                + (c.exceptionnel() ? "\nCréneau exceptionnel" : ""));
        bulle.setShowDelay(Duration.seconds(1)); // ne doit pas masquer le menu du clic
        Tooltip.install(t, bulle);
        if (modifiable(c)) {
            t.setOnMouseClicked(e -> {
                bulle.hide();
                menu(c).show(t, Side.BOTTOM, 0, 0);
            });
            t.getStyleClass().add("cliquable");
        }
        return t;
    }

    /** Seuls les créneaux à venir, libres ou bloqués, se modifient (un créneau réservé appartient au patient). */
    boolean modifiable(CaseAgenda c) {
        return c.debut().isAfter(LocalDateTime.now(horloge))
                && (c.statut() == StatutCreneau.LIBRE || c.statut() == StatutCreneau.BLOQUE);
    }

    private ContextMenu menu(CaseAgenda c) {
        ContextMenu m = new ContextMenu();
        if (c.statut() == StatutCreneau.LIBRE) {
            MenuItem bloquer = new MenuItem("Bloquer ce créneau…");
            bloquer.setOnAction(e -> bloquer(c));
            m.getItems().add(bloquer);
        } else {
            MenuItem rouvrir = new MenuItem("Rouvrir ce créneau");
            rouvrir.setOnAction(e -> rouvrir(c));
            m.getItems().add(rouvrir);
        }
        return m;
    }

    void bloquer(CaseAgenda c) {
        dialogues.saisirTexte("Bloquer un créneau", "Bloquer " + Textes.JOUR_MOIS.format(c.debut()) + " à "
                        + Textes.HEURE.format(c.debut()), "Motif (interne, facultatif) :", null, null)
                .ifPresent(motif -> taches.executer(() -> agenda.bloquerCreneau(c.creneauId(), motif), () -> {
                    charger();
                    bandeau.succes("Créneau bloqué : il n'est plus proposé aux patients.");
                }, e -> bandeau.erreur(MessagesErreur.message(e))));
    }

    void rouvrir(CaseAgenda c) {
        taches.executer(() -> agenda.debloquerCreneau(c.creneauId()), () -> {
            charger();
            bandeau.succes("Créneau rouvert : il est de nouveau proposé aux patients.");
        }, e -> bandeau.erreur(MessagesErreur.message(e)));
    }

    // --- Mois -------------------------------------------------------------------------------------

    private void afficherMois(LocalDate du, LocalDate au, Map<LocalDate, List<CaseAgenda>> parJour) {
        LocalDate aujourdhui = LocalDate.now(horloge);
        int moisAffiche = reference.getMonthValue();
        GridPane g = new GridPane();
        g.setHgap(8);
        g.setVgap(8);
        for (int i = 0; i < 7; i++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setPercentWidth(100.0 / 7);
            g.getColumnConstraints().add(cc);
            Label l = new Label(JOURS[i]);
            l.getStyleClass().add("entete-jour");
            g.add(l, i, 0);
        }
        int ligne = 1;
        for (LocalDate d = du; d.isBefore(au); d = d.plusDays(1)) {
            int col = d.getDayOfWeek().getValue() - 1;
            List<CaseAgenda> l = parJour.getOrDefault(d, List.of());
            long libres = l.stream().filter(c -> c.statut() == StatutCreneau.LIBRE).count();
            long reserves = l.stream().filter(c -> c.statut() == StatutCreneau.RESERVE).count();
            Label num = new Label(String.valueOf(d.getDayOfMonth()));
            num.getStyleClass().add("numero-jour");
            VBox cellule = new VBox(4, num);
            if (reserves > 0) {
                Label rdv = new Label(reserves + " RDV");
                rdv.getStyleClass().add("nb-rdv");
                cellule.getChildren().add(rdv);
                cellule.getStyleClass().add("avec-rdv");
            }
            if (libres > 0) {
                cellule.getChildren().add(Composants.discret(Textes.pluriel(libres, "libre")));
            }
            cellule.getStyleClass().addAll("cellule-mois", "cliquable");
            if (d.getMonthValue() != moisAffiche) {
                cellule.getStyleClass().add("hors-mois");
            }
            if (d.equals(aujourdhui)) {
                cellule.getStyleClass().add("aujourdhui");
            }
            LocalDate jour = d;
            // Clic sur un jour : on ouvre sa semaine
            cellule.setOnMouseClicked(e -> {
                reference = jour;
                vueSemaine();
            });
            HBox.setHgrow(cellule, Priority.ALWAYS);
            g.add(cellule, col, ligne);
            if (col == 6) {
                ligne++;
            }
        }
        zone.getChildren().setAll(g);
    }
}
