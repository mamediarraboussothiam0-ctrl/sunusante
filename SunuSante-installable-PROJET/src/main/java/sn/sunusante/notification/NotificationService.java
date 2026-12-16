package sn.sunusante.notification;

import sn.sunusante.domain.Enumerations.CanalNotification;
import sn.sunusante.domain.Enumerations.PreferenceContact;
import sn.sunusante.repository.NotificationRepository;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.function.IntSupplier;

/**
 * Point d'entrée des notifications (patron « outbox ») : les services métier appellent ces méthodes DANS leur
 * transaction ; l'envoi réel (email, SMS) est fait après validation par le {@link NotificationWorker}. Les appels
 * téléphoniques, eux, sont passés par l'agent d'accueil depuis sa liste d'appels.
 */
public final class NotificationService {

    private final NotificationRepository depot;
    private final Clock horloge;
    private final IntSupplier maxSmsParJour;
    private volatile NotificationWorker worker;

    public NotificationService(NotificationRepository depot, Clock horloge) {
        this(depot, horloge, () -> 3);
    }

    public NotificationService(NotificationRepository depot, Clock horloge, IntSupplier maxSmsParJour) {
        this.depot = depot;
        this.horloge = horloge;
        this.maxSmsParJour = maxSmsParJour;
    }

    public void brancherWorker(NotificationWorker worker) {
        this.worker = worker;
    }

    /**
     * Prévient un patient selon sa préférence de contact.
     * @param email    contenu de l'email (préférence EMAIL)
     * @param sms      texte du SMS (préférence SMS), ou null s'il n'y a rien à envoyer par SMS
     * @param appel    motif de l'appel à passer par l'accueil (préférence APPEL), ou null si aucun appel n'est utile
     * @param cleBase  base de la clé de dédoublonnage (ex. « RAPPEL_1:42 »), ou null
     * @return id du message mis en file, ou 0 (rien à faire, déjà planifié, ou plafond SMS atteint)
     */
    public long prevenirPatient(PreferenceContact preference, String adresseEmail, String telephone, Long rendezVousId,
                                Gabarits.Contenu email, String sms, String appel, String cleBase) {
        return switch (preference) {
            case EMAIL -> adresseEmail != null ? emailer(null, rendezVousId, adresseEmail, email, cle(cleBase, "EMAIL"))
                    : appel != null ? appeler(rendezVousId, telephone, email.type(), appel, email.sujet(), cle(cleBase, "APPEL"))
                    : 0L;
            case SMS -> sms != null ? texter(rendezVousId, telephone, email.type(), sms, cle(cleBase, "SMS")) : 0L;
            case APPEL -> appel != null
                    ? appeler(rendezVousId, telephone, email.type(), appel, email.sujet(), cle(cleBase, "APPEL")) : 0L;
        };
    }

    private static String cle(String base, String canal) {
        return base == null ? null : base + ":" + canal;
    }

    /** Met un email en file (à appeler dans la transaction métier). @return id, ou 0 si déjà planifié. */
    public long emailer(Long compteId, Long rendezVousId, String destinataire, Gabarits.Contenu c, String cleDedoublonnage) {
        return depot.ajouter(compteId, rendezVousId, CanalNotification.EMAIL, c.type(), destinataire, c.sujet(), c.corps(),
                cleDedoublonnage, maintenant());
    }

    /**
     * Met un SMS en file. Au plus {@code sms.max_par_jour} SMS par numéro et par jour : au-delà, le SMS est ignoré
     * (coût, et respect du patient). @return id, ou 0.
     */
    public long texter(Long rendezVousId, String numero, String type, String texte, String cleDedoublonnage) {
        LocalDateTime maintenant = maintenant();
        if (numero == null || depot.smsDepuis(numero, maintenant.toLocalDate().atStartOfDay()) >= maxSmsParJour.getAsInt()) {
            return 0L;
        }
        return depot.ajouter(null, rendezVousId, CanalNotification.SMS, type, numero, "SMS", CanalSms.gsm7(texte),
                cleDedoublonnage, maintenant);
    }

    /** Ajoute un appel à la liste de l'accueil. */
    public long appeler(Long rendezVousId, String telephone, String type, String motif, String message, String cleDedoublonnage) {
        return depot.ajouter(null, rendezVousId, CanalNotification.APPEL, type, telephone, motif, message,
                cleDedoublonnage, maintenant());
    }

    /** Annule les rappels encore en attente d'un rendez-vous (annulé, déplacé, reprogrammé). */
    public void annulerRappels(long rendezVousId) {
        depot.annulerRappels(rendezVousId);
    }

    public void annulerAppels(long rendezVousId) {
        depot.annulerAppels(rendezVousId);
    }

    /** Demande un envoi immédiat : à appeler APRÈS la validation de la transaction. */
    public void envoyerSansAttendre() {
        NotificationWorker w = worker;
        if (w != null) {
            w.reveiller();
        }
    }

    private LocalDateTime maintenant() {
        return LocalDateTime.now(horloge).withNano(0);
    }
}
