package sn.sunusante.security;

import sn.sunusante.domain.Noms;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

/**
 * Politique inspirée du NIST SP 800-63B : longueur minimale, refus des mots de passe courants et des
 * informations personnelles, pas de règles de composition arbitraires (qui poussent à « Passer@123 »).
 */
public final class PolitiqueMotDePasse {

    public static final int LONGUEUR_MIN = 10;
    /** bcrypt ignore tout au-delà de 72 octets. */
    public static final int OCTETS_MAX = 72;

    private final Set<String> interdits;

    public PolitiqueMotDePasse() {
        this.interdits = chargerListe();
    }

    /** @return le message d'erreur, ou vide si le mot de passe est acceptable. */
    public Optional<String> verifier(String motDePasse, List<String> informationsPersonnelles) {
        if (motDePasse == null || motDePasse.length() < LONGUEUR_MIN) {
            return Optional.of("Le mot de passe doit contenir au moins " + LONGUEUR_MIN + " caractères.");
        }
        if (motDePasse.getBytes(StandardCharsets.UTF_8).length > OCTETS_MAX) {
            return Optional.of("Le mot de passe est trop long (" + OCTETS_MAX + " caractères maximum).");
        }
        String bas = motDePasse.toLowerCase(Locale.ROOT);
        if (interdits.contains(bas) || estRepetitif(bas)) {
            return Optional.of("Ce mot de passe est trop courant. Choisissez une phrase facile à retenir, "
                    + "par exemple trois mots séparés par des espaces.");
        }
        String compact = Noms.normaliser(motDePasse);
        for (String info : informationsPersonnelles) {
            if (info == null) {
                continue;
            }
            // « Mame Diarra », « prenom.nom@gmail.com », « +221771234567 » : chaque morceau compte.
            String numero = info.replaceAll("\\D", "");
            String[] morceaux = info.split("[\\s@._+\\-’']+");
            for (String m : morceaux) {
                String i = Noms.normaliser(m);
                if (i.length() >= 4 && !i.equals("GMAIL") && compact.contains(i)) {
                    return Optional.of("Le mot de passe ne doit pas contenir votre nom, votre email ou votre téléphone.");
                }
            }
            if (numero.length() >= 9 && compact.contains(numero.substring(numero.length() - 9))) {
                return Optional.of("Le mot de passe ne doit pas contenir votre nom, votre email ou votre téléphone.");
            }
        }
        return Optional.empty();
    }

    /** Estimation grossière de robustesse pour l'indicateur visuel (0 à 4). */
    public int force(String motDePasse) {
        if (motDePasse == null || motDePasse.length() < LONGUEUR_MIN) {
            return motDePasse == null || motDePasse.length() < 6 ? 0 : 1;
        }
        int score = 2;
        if (motDePasse.length() >= 14) {
            score++;
        }
        int familles = 0;
        if (motDePasse.chars().anyMatch(Character::isLowerCase)) familles++;
        if (motDePasse.chars().anyMatch(Character::isUpperCase)) familles++;
        if (motDePasse.chars().anyMatch(Character::isDigit)) familles++;
        if (motDePasse.chars().anyMatch(c -> !Character.isLetterOrDigit(c))) familles++;
        if (familles >= 3) {
            score++;
        }
        return Math.min(score, 4);
    }

    private static boolean estRepetitif(String s) {
        return s.chars().distinct().count() <= 3;
    }

    private static Set<String> chargerListe() {
        Set<String> liste = new HashSet<>();
        try (InputStream in = PolitiqueMotDePasse.class.getResourceAsStream("/sn/sunusante/mots-de-passe-interdits.txt")) {
            if (in == null) {
                return liste;
            }
            try (BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
                r.lines().map(String::strip).filter(l -> !l.isEmpty() && !l.startsWith("#"))
                        .forEach(l -> liste.add(l.toLowerCase(Locale.ROOT)));
            }
        } catch (IOException e) {
            throw new IllegalStateException("Liste des mots de passe interdits illisible", e);
        }
        return liste;
    }
}
