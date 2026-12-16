package sn.sunusante.ui.mvc;

import sn.sunusante.domain.Enumerations.PrecisionNaissance;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Locale;

/** Mise en forme des dates et heures en français. Sans JavaFX : utilisable par les contrôleurs et le domaine. */
public final class Textes {

    public static final DateTimeFormatter HEURE = DateTimeFormatter.ofPattern("HH:mm");
    public static final DateTimeFormatter DATE_COURTE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    public static final DateTimeFormatter JOUR_LONG = DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", Locale.FRENCH);
    public static final DateTimeFormatter JOUR_MOIS = DateTimeFormatter.ofPattern("EEE d MMM", Locale.FRENCH);
    public static final DateTimeFormatter MOIS_ANNEE = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.FRENCH);

    private Textes() {
    }

    public static String capitaliser(String s) {
        return s == null || s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    public static String jour(DayOfWeek j) {
        return capitaliser(j.getDisplayName(TextStyle.FULL, Locale.FRENCH));
    }

    /** « Mardi 29 septembre 2026 ». */
    public static String jourLong(LocalDate d) {
        return capitaliser(JOUR_LONG.format(d));
    }

    /** « Mardi 29 septembre 2026 à 09:00 ». */
    public static String jourEtHeure(LocalDateTime d) {
        return jourLong(d.toLocalDate()) + " à " + HEURE.format(d);
    }

    /** « né(e) le 01/01/1990 », ou « né(e) vers 1950 » quand seule l'année est connue. */
    public static String naissance(LocalDate date, PrecisionNaissance precision) {
        return precision == PrecisionNaissance.ANNEE ? "né(e) vers " + date.getYear() : "né(e) le " + DATE_COURTE.format(date);
    }

    public static String pluriel(long n, String mot) {
        return n + " " + mot + (n > 1 ? "s" : "");
    }
}
