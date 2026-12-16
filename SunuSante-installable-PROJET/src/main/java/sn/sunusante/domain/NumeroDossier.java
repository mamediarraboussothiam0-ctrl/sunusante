package sn.sunusante.domain;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Numéro de dossier patient : {@code SS-000123-6}. Opaque (ne porte aucune information personnelle),
 * dictable au téléphone, recopiable sur le carnet de santé. Le dernier chiffre est une clé de Luhn
 * qui détecte toute faute de frappe sur un chiffre et la plupart des inversions de deux chiffres.
 */
public record NumeroDossier(String valeur) {

    private static final Pattern FORMAT = Pattern.compile("SS-(\\d{6,})-(\\d)");

    public NumeroDossier {
        if (!estValide(valeur)) {
            throw new IllegalArgumentException("Numéro de dossier invalide : " + valeur);
        }
    }

    public static NumeroDossier depuisIdentifiant(long id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Identifiant de dossier invalide : " + id);
        }
        String corps = String.format("%06d", id);
        return new NumeroDossier("SS-" + corps + "-" + cleLuhn(corps));
    }

    public static boolean estValide(String saisie) {
        if (saisie == null) {
            return false;
        }
        Matcher m = FORMAT.matcher(saisie.strip().toUpperCase());
        return m.matches() && cleLuhn(m.group(1)) == Integer.parseInt(m.group(2));
    }

    static int cleLuhn(String chiffres) {
        int somme = 0;
        boolean doubler = true; // en partant de la droite, le premier chiffre du corps est doublé
        for (int i = chiffres.length() - 1; i >= 0; i--) {
            int d = chiffres.charAt(i) - '0';
            if (doubler) {
                d *= 2;
                if (d > 9) {
                    d -= 9;
                }
            }
            somme += d;
            doubler = !doubler;
        }
        return (10 - somme % 10) % 10;
    }

    @Override
    public String toString() {
        return valeur;
    }
}
