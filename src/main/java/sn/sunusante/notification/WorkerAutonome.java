package sn.sunusante.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import sn.sunusante.Contexte;

import java.util.TimeZone;
import java.util.concurrent.CountDownLatch;

/**
 * Worker de notifications SANS interface, à lancer sur le poste qui détient les identifiants SMTP
 * (tâche planifiée Windows au démarrage) pour que confirmations et rappels partent même si aucun
 * médecin n'est connecté :
 * <pre>java -cp sunusante.jar sn.sunusante.notification.WorkerAutonome</pre>
 */
public final class WorkerAutonome {

    private static final Logger LOG = LoggerFactory.getLogger(WorkerAutonome.class);

    private WorkerAutonome() {
    }

    public static void main(String[] args) throws InterruptedException {
        TimeZone.setDefault(TimeZone.getTimeZone(Contexte.DAKAR));
        Contexte contexte = Contexte.demarrer();
        contexte.demarrerWorker();
        CountDownLatch arret = new CountDownLatch(1);
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            LOG.info("Arrêt du worker de notifications");
            contexte.close();
            arret.countDown();
        }));
        LOG.info("Worker autonome en service. Ctrl+C pour arrêter.");
        arret.await();
    }
}
