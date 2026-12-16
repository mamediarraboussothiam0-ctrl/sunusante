package sn.sunusante.controller;

import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.util.StringConverter;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Formats d'affichage en français et contrôles de saisie de dates/heures. */
public final class Formats {

    public static final DateTimeFormatter HEURE = DateTimeFormatter.ofPattern("HH:mm");
    public static final DateTimeFormatter DATE_COURTE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    public static final DateTimeFormatter JOUR_LONG = DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", Locale.FRENCH);
    public static final DateTimeFormatter JOUR_MOIS = DateTimeFormatter.ofPattern("EEE d MMM", Locale.FRENCH);
    public static final DateTimeFormatter MOIS_ANNEE = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.FRENCH);

    private Formats() {
    }

    public static String jour(DayOfWeek j) {
        return capitaliser(j.getDisplayName(TextStyle.FULL, Locale.FRENCH));
    }

    public static String capitaliser(String s) {
        return s == null || s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    /** Heures au quart d'heure entre deux bornes, pour les listes déroulantes. */
    public static List<LocalTime> heures(LocalTime de, LocalTime a) {
        List<LocalTime> l = new ArrayList<>();
        for (LocalTime t = de; !t.isAfter(a); t = t.plusMinutes(15)) {
            l.add(t);
            if (t.equals(LocalTime.of(23, 45))) {
                break;
            }
        }
        return l;
    }

    public static ComboBox<LocalTime> choixHeure(LocalTime valeur) {
        return configurerHeure(new ComboBox<>(), valeur);
    }

    /** Heures de 6 h à 21 h, format HH:mm : pour une liste créée en Java ou déclarée dans un FXML. */
    public static ComboBox<LocalTime> configurerHeure(ComboBox<LocalTime> c, LocalTime valeur) {
        c.getItems().setAll(heures(LocalTime.of(6, 0), LocalTime.of(21, 0)));
        c.setConverter(new StringConverter<>() {
            @Override
            public String toString(LocalTime t) {
                return t == null ? "" : HEURE.format(t);
            }

            @Override
            public LocalTime fromString(String s) {
                return s == null || s.isBlank() ? null : LocalTime.parse(s, HEURE);
            }
        });
        c.setValue(valeur);
        c.setVisibleRowCount(10);
        return c;
    }

    public static DatePicker choixDate(LocalDate valeur) {
        return configurerDate(new DatePicker(), valeur);
    }

    /** Format jj/mm/aaaa et pleine largeur : pour un DatePicker créé en Java ou déclaré dans un FXML. */
    public static DatePicker configurerDate(DatePicker d, LocalDate valeur) {
        d.setConverter(new StringConverter<>() {
            @Override
            public String toString(LocalDate v) {
                return v == null ? "" : DATE_COURTE.format(v);
            }

            @Override
            public LocalDate fromString(String s) {
                try {
                    return s == null || s.isBlank() ? null : LocalDate.parse(s.strip(), DATE_COURTE);
                } catch (DateTimeParseException e) {
                    return null;
                }
            }
        });
        d.setValue(valeur);
        d.setMaxWidth(Double.MAX_VALUE);
        return d;
    }

    /** Valeur d'un DatePicker, y compris une date tapée au clavier sans validation par Entrée. */
    public static LocalDate valeur(DatePicker d) {
        LocalDate v = d.getConverter().fromString(d.getEditor().getText());
        return v != null ? v : d.getValue();
    }
}
