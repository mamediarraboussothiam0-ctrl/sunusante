package sn.sunusante.controller;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.geometry.Side;
import javafx.scene.Node;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import sn.sunusante.Contexte;
import sn.sunusante.model.Agenda.CaseAgenda;
import sn.sunusante.model.Agenda.StatutCreneau;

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

/** Contrôleur de Agenda.fxml : navigation semaine/mois et grille des créneaux. */
public final class AgendaController {

    private final Contexte ctx;
    private LocalDate reference;

    @FXML private ToggleGroup vue;
    @FXML private ToggleButton semaine;
    @FXML private ToggleButton mois;
    @FXML private Label titrePeriode;
    @FXML private Bandeau bandeau;
    @FXML private VBox zone;

    public AgendaController(Contexte ctx) {
        this.ctx = ctx;
    }

    @FXML
    private void initialize() {
        reference = LocalDate.now(ctx.horloge);
        vue.selectedToggleProperty().addListener((o, a, n) -> {
            if (n == null) {
                a.setSelected(true);
            } else {
                charger();
            }
        });
        charger();
    }

    @FXML
    private void precedent() {
        deplacer(-1);
    }

    @FXML
    private void suivant() {
        deplacer(1);
    }

    @FXML
    private void aujourdhui() {
        reference = LocalDate.now(ctx.horloge);
        charger();
    }

    private void deplacer(int sens) {
        reference = semaine.isSelected() ? reference.plusWeeks(sens) : reference.plusMonths(sens);
        charger();
    }

    private void charger() {
        bandeau.masquer();
        LocalDate du;
        LocalDate au;
        if (semaine.isSelected()) {
            du = reference.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            au = du.plusDays(7);
            LocalDate dimanche = au.minusDays(1);
            DateTimeFormatter jourMois = DateTimeFormatter.ofPattern("d MMMM", Locale.FRENCH);
            titrePeriode.setText("Semaine du " + (du.getMonth() == dimanche.getMonth()
                    ? String.valueOf(du.getDayOfMonth()) : jourMois.format(du))
                    + " au " + jourMois.format(dimanche) + " " + dimanche.getYear());
        } else {
            YearMonth ym = YearMonth.from(reference);
            du = ym.atDay(1).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            au = ym.atEndOfMonth().with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY)).plusDays(1);
            titrePeriode.setText(Formats.capitaliser(Formats.MOIS_ANNEE.format(ym)));
        }
        zone.getChildren().setAll(new ProgressIndicator());
        Async.executer(null, () -> ctx.agenda.agenda(du, au), cases -> {
            zone.getChildren().setAll(semaine.isSelected() ? vueSemaine(du, cases) : vueMois(du, au, cases));
        }, erreur -> {
            zone.getChildren().clear();
            bandeau.erreur(Async.message(erreur));
        });
    }

    // --- Semaine ----------------------------------------------------------------------------------

    private Node vueSemaine(LocalDate lundi, List<CaseAgenda> cases) {
        Map<LocalDate, List<CaseAgenda>> parJour = cases.stream()
                .collect(Collectors.groupingBy(c -> c.debut().toLocalDate(), TreeMap::new, Collectors.toList()));
        boolean dimanche = parJour.containsKey(lundi.plusDays(6));
        int jours = dimanche ? 7 : 6;
        GridPane g = new GridPane();
        g.setHgap(10);
        g.getStyleClass().add("grille-semaine");
        LocalDate aujourdhui = LocalDate.now(ctx.horloge);
        for (int i = 0; i < jours; i++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setPercentWidth(100.0 / jours);
            g.getColumnConstraints().add(cc);
            LocalDate d = lundi.plusDays(i);
            Label entete = new Label(Formats.capitaliser(Formats.JOUR_MOIS.format(d)));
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
        if (cases.isEmpty()) {
            return new VBox(12, g, Composants.discret("Aucun créneau cette semaine. Ajoutez vos plages dans « Disponibilités » : "
                    + "les créneaux sont générés automatiquement."));
        }
        return g;
    }

    private Node tuile(CaseAgenda c) {
        Label h = new Label(Formats.HEURE.format(c.debut()) + (c.exceptionnel() ? " ★" : ""));
        h.getStyleClass().add("tuile-heure");
        h.setMinWidth(javafx.scene.layout.Region.USE_PREF_SIZE);
        String detail = switch (c.statut()) {
            case LIBRE -> "Libre";
            case RESERVE -> c.patient() != null ? c.patient() : "Réservé";
            case BLOQUE -> c.motifBlocage() != null ? c.motifBlocage() : "Bloqué";
            case SUPPRIME -> "";
        };
        Label d = new Label(detail);
        d.getStyleClass().add("tuile-detail");
        d.setWrapText(true);
        HBox t = new HBox(8, h, d);
        t.setAlignment(Pos.CENTER_LEFT);
        t.getStyleClass().addAll("tuile", "tuile-" + c.statut().name().toLowerCase());
        t.setMaxWidth(Double.MAX_VALUE);
        Tooltip bulle = new Tooltip(Formats.HEURE.format(c.debut()) + " – " + Formats.HEURE.format(c.fin())
                + "\n" + c.lieu() + (c.numeroDossier() != null ? "\nDossier " + c.numeroDossier() : "")
                + (c.exceptionnel() ? "\nCréneau exceptionnel" : ""));
        bulle.setShowDelay(javafx.util.Duration.seconds(1)); // ne doit pas masquer le menu du clic
        Tooltip.install(t, bulle);
        boolean futur = c.debut().isAfter(LocalDateTime.now(ctx.horloge));
        if (futur && (c.statut() == StatutCreneau.LIBRE || c.statut() == StatutCreneau.BLOQUE)) {
            t.setOnMouseClicked(e -> {
                bulle.hide();
                menu(c).show(t, Side.BOTTOM, 0, 0);
            });
            t.getStyleClass().add("cliquable");
        }
        return t;
    }

    private ContextMenu menu(CaseAgenda c) {
        ContextMenu m = new ContextMenu();
        if (c.statut() == StatutCreneau.LIBRE) {
            MenuItem bloquer = new MenuItem("Bloquer ce créneau…");
            bloquer.setOnAction(e -> {
                TextInputDialog d = new TextInputDialog();
                d.setTitle("Bloquer un créneau");
                d.setHeaderText("Bloquer " + Formats.JOUR_MOIS.format(c.debut()) + " à " + Formats.HEURE.format(c.debut()));
                d.setContentText("Motif (interne, facultatif) :");
                d.showAndWait().ifPresent(motif -> action(() -> ctx.agenda.bloquerCreneau(c.creneauId(), motif),
                        "Créneau bloqué : il n'est plus proposé aux patients."));
            });
            m.getItems().add(bloquer);
        } else {
            MenuItem rouvrir = new MenuItem("Rouvrir ce créneau");
            rouvrir.setOnAction(e -> action(() -> ctx.agenda.debloquerCreneau(c.creneauId()),
                    "Créneau rouvert : il est de nouveau proposé aux patients."));
            m.getItems().add(rouvrir);
        }
        return m;
    }

    private void action(Runnable r, String succes) {
        Async.executer(null, () -> {
            r.run();
            return null;
        }, ok -> {
            charger();
            bandeau.succes(succes);
        }, erreur -> bandeau.erreur(Async.message(erreur)));
    }

    // --- Mois -------------------------------------------------------------------------------------

    private Node vueMois(LocalDate du, LocalDate au, List<CaseAgenda> cases) {
        Map<LocalDate, List<CaseAgenda>> parJour = cases.stream()
                .collect(Collectors.groupingBy(c -> c.debut().toLocalDate()));
        GridPane g = new GridPane();
        g.setHgap(8);
        g.setVgap(8);
        String[] noms = {"Lun", "Mar", "Mer", "Jeu", "Ven", "Sam", "Dim"};
        for (int i = 0; i < 7; i++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setPercentWidth(100.0 / 7);
            g.getColumnConstraints().add(cc);
            Label l = new Label(noms[i]);
            l.getStyleClass().add("entete-jour");
            g.add(l, i, 0);
        }
        int moisCourant = reference.getMonthValue();
        LocalDate aujourdhui = LocalDate.now(ctx.horloge);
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
            }
            if (libres > 0) {
                cellule.getChildren().add(Composants.discret(libres + " libre" + (libres > 1 ? "s" : "")));
            }
            cellule.getStyleClass().add("cellule-mois");
            if (d.getMonthValue() != moisCourant) {
                cellule.getStyleClass().add("hors-mois");
            }
            if (d.equals(aujourdhui)) {
                cellule.getStyleClass().add("aujourdhui");
            }
            if (reserves > 0) {
                cellule.getStyleClass().add("avec-rdv");
            }
            LocalDate jour = d;
            cellule.setOnMouseClicked(e -> {
                reference = jour;
                semaine.setSelected(true);
            });
            cellule.getStyleClass().add("cliquable");
            HBox.setHgrow(cellule, Priority.ALWAYS);
            g.add(cellule, col, ligne);
            if (col == 6) {
                ligne++;
            }
        }
        return g;
    }
}
