package sn.sunusante.security;

import at.favre.lib.crypto.bcrypt.BCrypt;

import java.nio.charset.StandardCharsets;

/**
 * Hachage des mots de passe avec bcrypt (sel aléatoire intégré au haché, coût adaptatif).
 * Le mot de passe en clair n'est jamais stocké ni journalisé.
 */
public final class PasswordHasher {

    private final int cout;
    /** Haché factice : vérifié quand l'email est inconnu, pour que le temps de réponse ne trahisse rien. */
    private final String hacheFactice;

    public PasswordHasher(int cout) {
        this.cout = cout;
        this.hacheFactice = hacher("mot-de-passe-factice-" + System.nanoTime());
    }

    public String hacher(String motDePasse) {
        return BCrypt.withDefaults().hashToString(cout, motDePasse.toCharArray());
    }

    public boolean verifier(String motDePasse, String hache) {
        if (motDePasse == null || hache == null) {
            return false;
        }
        return BCrypt.verifyer().verify(motDePasse.getBytes(StandardCharsets.UTF_8),
                hache.getBytes(StandardCharsets.UTF_8)).verified;
    }

    /** Consomme le même temps qu'une vérification réelle. Retourne toujours faux. */
    public boolean verifierFactice(String motDePasse) {
        verifier(motDePasse == null ? "" : motDePasse, hacheFactice);
        return false;
    }
}
