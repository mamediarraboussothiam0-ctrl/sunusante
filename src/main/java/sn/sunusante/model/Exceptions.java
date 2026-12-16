package sn.sunusante.model;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Exceptions métier. Leur message est destiné à l'utilisateur : il est clair, en français,
 * et ne révèle jamais d'information sur d'autres personnes.
 */
public final class Exceptions {

    private Exceptions() {
    }

    /** Une règle métier empêche l'action (créneau pris, délai dépassé…). */
    public static class RegleMetierException extends RuntimeException {
        public RegleMetierException(String message) {
            super(message);
        }
    }

    /** Saisie invalide : une erreur par champ, pour les afficher sous chaque champ du formulaire. */
    public static class ValidationException extends RuntimeException {
        private final Map<String, String> erreurs;

        public ValidationException(Map<String, String> erreurs) {
            super(String.join("\n", erreurs.values()));
            this.erreurs = Collections.unmodifiableMap(new LinkedHashMap<>(erreurs));
        }

        public static ValidationException surChamp(String champ, String message) {
            return new ValidationException(Map.of(champ, message));
        }

        public Map<String, String> erreurs() {
            return erreurs;
        }
    }

    /** L'utilisateur n'a pas le droit d'effectuer cette action (tracé dans le journal d'audit). */
    public static class AccesRefuseException extends RuntimeException {
        public AccesRefuseException(String message) {
            super(message);
        }
    }

    /** Aucune session (jamais connecté, expirée, révoquée) : l'API répond 401 et le client renvoie vers la connexion. */
    public static class SessionExpireeException extends AccesRefuseException {
        public SessionExpireeException() {
            super("Session expirée : veuillez vous reconnecter.");
        }
    }

    /** Ressource inexistante OU non autorisée : même réponse (404) pour ne rien révéler (anti-IDOR). */
    public static class IntrouvableException extends AccesRefuseException {
        public IntrouvableException(String message) {
            super(message);
        }
    }

    /** Trop de tentatives (limitation de débit) : l'API répond 429. */
    public static class TropDeTentativesException extends RegleMetierException {
        public TropDeTentativesException() {
            super("Trop de tentatives. Patientez quelques minutes avant de réessayer.");
        }
    }

    /** Échec d'authentification : message volontairement générique. */
    public static class AuthentificationException extends RuntimeException {
        public AuthentificationException(String message) {
            super(message);
        }
    }

    /**
     * Première connexion avec le mot de passe provisoire donné par l'administrateur : le titulaire doit d'abord
     * choisir son propre mot de passe (aucune session n'est ouverte avant).
     */
    public static final class ChangementMotDePasseRequisException extends AuthentificationException {
        public ChangementMotDePasseRequisException() {
            super("Première connexion : choisissez votre propre mot de passe.");
        }
    }
}
