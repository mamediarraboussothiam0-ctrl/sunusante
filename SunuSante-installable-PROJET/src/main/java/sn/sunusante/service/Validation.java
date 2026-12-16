package sn.sunusante.service;

import sn.sunusante.domain.Exceptions.ValidationException;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

/** Accumule les erreurs de saisie, champ par champ, puis lève une seule {@link ValidationException}. */
public final class Validation {

    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9._%+\\-]+@[A-Za-z0-9.\\-]+\\.[A-Za-z]{2,}$");
    private static final Pattern NOM = Pattern.compile("^[\\p{L}][\\p{L} '’\\-]*$");

    private final Map<String, String> erreurs = new LinkedHashMap<>();

    public Validation exiger(String champ, String valeur, String libelle) {
        if (valeur == null || valeur.isBlank()) {
            erreur(champ, libelle + " est obligatoire.");
        }
        return this;
    }

    public Validation longueurMax(String champ, String valeur, int max, String libelle) {
        if (valeur != null && valeur.strip().length() > max) {
            erreur(champ, libelle + " ne doit pas dépasser " + max + " caractères.");
        }
        return this;
    }

    public Validation nomPropre(String champ, String valeur, String libelle) {
        if (valeur != null && !valeur.isBlank() && !NOM.matcher(valeur.strip()).matches()) {
            erreur(champ, libelle + " ne doit contenir que des lettres, espaces, apostrophes ou tirets.");
        }
        return longueurMax(champ, valeur, 80, libelle);
    }

    public Validation email(String champ, String valeur) {
        if (valeur != null && !valeur.isBlank()
                && (valeur.length() > 190 || !EMAIL.matcher(valeur.strip()).matches())) {
            erreur(champ, "Adresse email invalide (exemple : prenom.nom@gmail.com).");
        }
        return this;
    }

    public Validation verifier(boolean condition, String champ, String message) {
        if (!condition) {
            erreur(champ, message);
        }
        return this;
    }

    public Validation erreur(String champ, String message) {
        erreurs.putIfAbsent(champ, message);
        return this;
    }

    public void lever() {
        if (!erreurs.isEmpty()) {
            throw new ValidationException(erreurs);
        }
    }

    public static String nettoyer(String s) {
        return s == null || s.isBlank() ? null : s.strip().replaceAll("\\s+", " ");
    }
}
