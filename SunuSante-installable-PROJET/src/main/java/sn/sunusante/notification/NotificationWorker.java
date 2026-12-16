package sn.sunusante.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import sn.sunusante.db.TransactionManager;
import sn.sunusante.repository.NotificationRepository;
import sn.sunusante.repository.NotificationRepository.Notification;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Envoie les notifications en file. Peut tourner dans l'application (thread démon) ou seul
 * ({@link WorkerAutonome}) sur le poste qui détient les identifiants SMTP. Plusieurs workers peuvent
 * tourner en même temps : chaque lot est réservé par un jeton unique.
 */
public final class NotificationWorker implements AutoCloseable {

    private static final Logger LOG = LoggerFactory.getLogger(NotificationWorker.class);
    /** Délais entre deux essais : 1 min, 5 min, 30 min, 2 h, 6 h, puis abandon. */
    private static final Duration[] REPRISES = {
            Duration.ofMinutes(1), Duration.ofMinutes(5), Duration.ofMinutes(30), Duration.ofHours(2), Duration.ofHours(6)};
    /** Types dont le corps contient un secret : effacé dès l'envoi. */
    private static final Set<String> CORPS_SECRET = Set.of("CODE_REINITIALISATION");
    private static final int TAILLE_LOT = 20;

    private final TransactionManager tx;
    private final NotificationRepository depot;
    private final CanalEmail email;
    private final CanalSms sms;
    private final Clock horloge;
    private final ScheduledExecutorService planificateur;
    private final Runnable avantChaqueCycle;

    public NotificationWorker(TransactionManager tx, NotificationRepository depot, CanalEmail email, Clock horloge,
                              Runnable avantChaqueCycle) {
        this(tx, depot, email, CanalSms.DESACTIVE, horloge, avantChaqueCycle);
    }

    public NotificationWorker(TransactionManager tx, NotificationRepository depot, CanalEmail email, CanalSms sms,
                              Clock horloge, Runnable avantChaqueCycle) {
        this.tx = tx;
        this.depot = depot;
        this.email = email;
        this.sms = sms;
        this.horloge = horloge;
        this.avantChaqueCycle = avantChaqueCycle;
        this.planificateur = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "notifications");
            t.setDaemon(true);
            return t;
        });
    }

    public void demarrer(int intervalleSecondes) {
        planificateur.scheduleWithFixedDelay(this::cycleProtege, 2, intervalleSecondes, TimeUnit.SECONDS);
        LOG.info("Worker de notifications démarré (toutes les {} s)", intervalleSecondes);
    }

    /** Traite la file tout de suite (ex. code de vérification que l'utilisateur attend). */
    public void reveiller() {
        planificateur.execute(this::cycleProtege);
    }

    private void cycleProtege() {
        try {
            cycle();
        } catch (Exception e) {
            LOG.warn("Cycle de notifications interrompu : {}", e.getMessage());
        }
    }

    /** Un cycle complet ; public pour les tests. @return nombre de messages traités. */
    public int cycle() {
        if (avantChaqueCycle != null) {
            avantChaqueCycle.run(); // ex. planification des rappels (sprint 4)
        }
        LocalDateTime maintenant = LocalDateTime.now(horloge);
        tx.executer(() -> depot.libererVerrousExpires(maintenant.minusMinutes(10)));
        String jeton = UUID.randomUUID().toString();
        List<Notification> lot = tx.executer(() -> depot.reserverLot(jeton, maintenant, TAILLE_LOT));
        for (Notification n : lot) {
            envoyer(n);
        }
        return lot.size();
    }

    private void envoyer(Notification n) {
        // Dernier contrôle : un rappel ne part jamais pour un rendez-vous qui n'est plus confirmé.
        if (n.type().startsWith("RAPPEL") && n.rendezVousId() != null
                && !tx.executer(() -> depot.rendezVousConfirme(n.rendezVousId()))) {
            tx.executer(() -> depot.marquerAnnulee(n.id()));
            LOG.info("Rappel {} annulé : le rendez-vous n'est plus confirmé", n.id());
            return;
        }
        try {
            switch (n.canal()) {
                case EMAIL -> email.envoyer(new CanalEmail.Message(n.destinataire(), n.sujet(), n.corps()));
                case SMS -> sms.envoyer(n.destinataire(), n.corps());
                case APPEL -> { /* jamais réservé par le worker : passé par l'agent d'accueil */ }
            }
            tx.executer(() -> depot.marquerEnvoyee(n.id(), LocalDateTime.now(horloge), CORPS_SECRET.contains(n.type())));
            LOG.info("Notification {} ({}) envoyée", n.id(), n.type());
        } catch (CanalEmail.EchecEnvoiException e) {
            int essai = n.tentatives(); // nombre d'essais déjà faits avant celui-ci
            boolean definitif = e.definitif() || essai >= REPRISES.length;
            LocalDateTime prochaine = LocalDateTime.now(horloge).plus(REPRISES[Math.min(essai, REPRISES.length - 1)]);
            tx.executer(() -> depot.marquerEchec(n.id(), e.getMessage(), prochaine, definitif));
            LOG.warn("Notification {} ({}) non envoyée{} : {}", n.id(), n.type(), definitif ? " (abandon)" : "", e.getMessage());
        }
    }

    @Override
    public void close() {
        planificateur.shutdownNow();
    }
}
