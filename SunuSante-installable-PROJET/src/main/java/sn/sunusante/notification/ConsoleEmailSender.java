package sn.sunusante.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * DÉVELOPPEMENT UNIQUEMENT ({@code email.mode=console}) : n'envoie rien, affiche l'email dans la console
 * pour pouvoir tester l'inscription sans identifiants SMTP. Les codes y apparaissent en clair :
 * ce mode est refusé si {@code app.environnement=production}.
 */
public final class ConsoleEmailSender implements CanalEmail {

    private static final Logger LOG = LoggerFactory.getLogger("EMAIL-DEV");

    /** Derniers messages « envoyés » (utilisé par les tests). */
    private final List<Message> envoyes = new CopyOnWriteArrayList<>();

    @Override
    public void envoyer(Message m) {
        envoyes.add(m);
        LOG.info("""

                ┌──────── EMAIL (mode console, non envoyé) ────────
                │ À      : {}
                │ Sujet  : {}
                └──────────────────────────────────────────────────
                {}
                """, m.destinataire(), m.sujet(), m.texte());
    }

    public List<Message> envoyes() {
        return envoyes;
    }
}
