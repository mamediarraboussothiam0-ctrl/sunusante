package sn.sunusante.notification;

/**
 * Transport d'un email. Implémentations : {@link SmtpEmailSender} (Gmail ou tout serveur SMTP) et
 * {@link ConsoleEmailSender} (développement). Changer de fournisseur ne touche que la configuration.
 */
public interface CanalEmail {

    record Message(String destinataire, String sujet, String texte) {
    }

    void envoyer(Message message) throws EchecEnvoiException;

    class EchecEnvoiException extends Exception {
        private final boolean definitif;

        public EchecEnvoiException(String message, Throwable cause, boolean definitif) {
            super(message, cause);
            this.definitif = definitif;
        }

        /** Vrai si réessayer ne sert à rien (adresse invalide…). */
        public boolean definitif() {
            return definitif;
        }
    }
}
