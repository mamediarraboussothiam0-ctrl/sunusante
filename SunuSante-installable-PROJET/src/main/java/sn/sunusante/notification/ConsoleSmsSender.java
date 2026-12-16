package sn.sunusante.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** Développement et tests : le SMS est écrit dans le journal, rien n'est envoyé (interdit en production). */
public final class ConsoleSmsSender implements CanalSms {

    private static final Logger LOG = LoggerFactory.getLogger("SMS-DEV");

    public record Sms(String numero, String texte) {
    }

    private final List<Sms> envoyes = new CopyOnWriteArrayList<>();

    @Override
    public void envoyer(String numero, String texte) {
        envoyes.add(new Sms(numero, texte));
        LOG.info("SMS (mode console, non envoyé) à {} : {}", numero, texte);
    }

    public List<Sms> envoyes() {
        return envoyes;
    }
}
