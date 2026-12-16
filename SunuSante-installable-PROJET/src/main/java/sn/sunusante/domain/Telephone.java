package sn.sunusante.domain;

import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Numéro de téléphone sénégalais, normalisé au format international {@code +221XXXXXXXXX}.
 * Mobiles : 70, 75, 76, 77, 78 ; fixes : 33. Accepte les saisies courantes :
 * « 77 123 45 67 », « 771234567 », « +221 77-123-45-67 », « 00221771234567 ».
 */
public final class Telephone {

    private static final Pattern NATIONAL = Pattern.compile("(7[05678]|33)\\d{7}");

    private Telephone() {
    }

    public static Optional<String> normaliser(String saisie) {
        if (saisie == null) {
            return Optional.empty();
        }
        String chiffres = saisie.replaceAll("[\\s.\\-()]", "");
        if (chiffres.startsWith("+221")) {
            chiffres = chiffres.substring(4);
        } else if (chiffres.startsWith("00221")) {
            chiffres = chiffres.substring(5);
        } else if (chiffres.startsWith("221") && chiffres.length() == 12) {
            chiffres = chiffres.substring(3);
        }
        return NATIONAL.matcher(chiffres).matches() ? Optional.of("+221" + chiffres) : Optional.empty();
    }

    /** Affichage lisible : +221 77 123 45 67 */
    public static String formater(String normalise) {
        if (normalise == null || !normalise.startsWith("+221") || normalise.length() != 13) {
            return normalise;
        }
        String n = normalise.substring(4);
        return "+221 " + n.substring(0, 2) + " " + n.substring(2, 5) + " " + n.substring(5, 7) + " " + n.substring(7);
    }
}
