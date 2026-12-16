package sn.sunusante.domain;

import java.text.Normalizer;
import java.util.Locale;

/** Normalisation des noms pour la détection de doublons : N'Diaye, Ndiaye, NDIAYE et N’DIAYE sont égaux. */
public final class Noms {

    private Noms() {
    }

    public static String normaliser(String nom) {
        if (nom == null) {
            return "";
        }
        String sansAccents = Normalizer.normalize(nom, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return sansAccents.toUpperCase(Locale.ROOT).replaceAll("[^A-Z0-9]", "");
    }

    /** Mise en forme d'affichage : « aminata » → « Aminata », « sow-ba » → « Sow-Ba ». */
    public static String capitaliser(String nom) {
        if (nom == null) {
            return null;
        }
        String n = nom.strip().replaceAll("\\s+", " ").toLowerCase(Locale.FRENCH);
        StringBuilder sb = new StringBuilder(n.length());
        boolean debutMot = true;
        for (char ch : n.toCharArray()) {
            sb.append(debutMot ? Character.toUpperCase(ch) : ch);
            debutMot = ch == ' ' || ch == '-' || ch == '\'' || ch == '’';
        }
        return sb.toString();
    }
}
