package sn.sunusante.notification;

import sn.sunusante.Contexte;
import sn.sunusante.config.Configuration;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Vérifie la configuration SMTP en envoyant un email de test (sans passer par la base) :
 * <pre>.\config\tester-email.ps1 destinataire@gmail.com</pre>
 */
public final class TestEmail {

    private TestEmail() {
    }

    public static void main(String[] args) {
        Configuration config = Configuration.charger();
        String destinataire = args.length > 0 ? args[0] : config.obligatoire("smtp.user");
        CanalEmail canal = Contexte.canalEmail(config);
        if (!(canal instanceof SmtpEmailSender)) {
            System.err.println("email.mode n'est pas 'smtp' : aucun email réel ne serait envoyé. "
                    + "Exécutez d'abord .\\config\\configurer-email.ps1");
            System.exit(2);
        }
        String quand = LocalDateTime.now(Contexte.DAKAR).format(DateTimeFormatter.ofPattern("dd/MM/yyyy à HH:mm"));
        try {
            canal.envoyer(new CanalEmail.Message(destinataire, "SunuSanté — email de test",
                    "Bonjour,\n\nCet email confirme que SunuSanté peut envoyer des notifications réelles.\n"
                            + "Envoyé le " + quand + ".\n\n— SunuSanté"));
            System.out.println("OK : email de test envoyé à " + destinataire);
        } catch (CanalEmail.EchecEnvoiException e) {
            System.err.println("ÉCHEC : " + e.getMessage());
            if (e.getMessage() != null && e.getMessage().contains("535")) {
                System.err.println("Gmail refuse l'identification : vérifiez l'adresse et le mot de passe d'application "
                        + "(pas le mot de passe normal du compte Google).");
            }
            System.exit(1);
        }
    }
}
