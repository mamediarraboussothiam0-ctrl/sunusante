package sn.sunusante.notification;

import jakarta.mail.Authenticator;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.SendFailedException;
import jakarta.mail.Transport;
import jakarta.mail.internet.AddressException;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import sn.sunusante.config.Configuration;

import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/**
 * Envoi SMTP authentifié, chiffré par STARTTLS (obligatoire). Pour Gmail : {@code smtp.gmail.com:587}
 * avec un « mot de passe d'application » (validation en 2 étapes requise sur le compte expéditeur).
 * Les identifiants viennent de la configuration locale ou de variables d'environnement, jamais du code.
 */
public final class SmtpEmailSender implements CanalEmail {

    private final jakarta.mail.Session session;
    private final InternetAddress expediteur;

    public SmtpEmailSender(Configuration config) {
        String hote = config.texte("smtp.host", "smtp.gmail.com");
        String port = config.texte("smtp.port", "587");
        String utilisateur = config.obligatoire("smtp.user");
        String motDePasse = config.obligatoire("smtp.password");

        Properties p = new Properties();
        p.put("mail.smtp.host", hote);
        p.put("mail.smtp.port", port);
        p.put("mail.smtp.auth", "true");
        p.put("mail.smtp.starttls.enable", "true");
        p.put("mail.smtp.starttls.required", "true");
        p.put("mail.smtp.ssl.protocols", "TLSv1.2 TLSv1.3");
        p.put("mail.smtp.ssl.checkserveridentity", "true");
        p.put("mail.smtp.connectiontimeout", "10000");
        p.put("mail.smtp.timeout", "15000");
        p.put("mail.smtp.writetimeout", "15000");
        this.session = jakarta.mail.Session.getInstance(p, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(utilisateur, motDePasse);
            }
        });
        try {
            this.expediteur = new InternetAddress(utilisateur, config.texte("email.expediteur.nom", "SunuSanté"),
                    StandardCharsets.UTF_8.name());
        } catch (UnsupportedEncodingException e) {
            throw new IllegalStateException(e);
        }
    }

    @Override
    public void envoyer(Message m) throws EchecEnvoiException {
        try {
            MimeMessage mime = new MimeMessage(session);
            mime.setFrom(expediteur);
            mime.setRecipient(jakarta.mail.Message.RecipientType.TO, new InternetAddress(m.destinataire(), true));
            mime.setSubject(m.sujet(), StandardCharsets.UTF_8.name());
            mime.setText(m.texte(), StandardCharsets.UTF_8.name());
            Transport.send(mime);
        } catch (AddressException | SendFailedException e) {
            throw new EchecEnvoiException("Adresse refusée : " + e.getMessage(), e, true);
        } catch (MessagingException e) {
            throw new EchecEnvoiException("Envoi SMTP impossible : " + e.getMessage(), e, false);
        }
    }
}
