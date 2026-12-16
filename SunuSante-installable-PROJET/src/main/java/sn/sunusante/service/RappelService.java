package sn.sunusante.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import sn.sunusante.db.TransactionManager;
import sn.sunusante.domain.RendezVous.Vue;
import sn.sunusante.notification.Gabarits;
import sn.sunusante.notification.NotificationService;
import sn.sunusante.repository.RendezVousRepository;
import sn.sunusante.repository.RendezVousRepository.Destinataire;
import sn.sunusante.repository.RendezVousRepository.VueBrute;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Tâches système liées aux rendez-vous (R-NOT-2, R-RDV-7), exécutées par le worker de notifications :
 * <ul>
 *   <li>rappels la veille (24 h) et le jour même (3 h), paramétrables, par email ou SMS selon la préférence du
 *       patient ; pour les patients à appeler, un seul appel la veille dans la liste de l'accueil ;</li>
 *   <li>jamais en double (clé de dédoublonnage),
 *       jamais pour un rendez-vous annulé, et pas pour un rendez-vous réservé dans la fenêtre du rappel ;</li>
 *   <li>passage en ABSENT des rendez-vous confirmés d'une journée terminée sans arrivée du patient.</li>
 * </ul>
 * Aucune session : ce sont des traitements du système, tracés par le journal technique.
 */
public final class RappelService {

    private static final Logger LOG = LoggerFactory.getLogger(RappelService.class);

    private final TransactionManager tx;
    private final RendezVousRepository depot;
    private final NotificationService notifications;
    private final ParametreService parametres;
    private final Clock horloge;

    public RappelService(TransactionManager tx, RendezVousRepository depot, NotificationService notifications,
                         ParametreService parametres, Clock horloge) {
        this.tx = tx;
        this.depot = depot;
        this.notifications = notifications;
        this.parametres = parametres;
        this.horloge = horloge;
    }

    /** @return nombre de rappels mis en file. */
    public int planifier() {
        int total = planifier(1, parametres.entier(ParametreService.RAPPEL_1_H, 24));
        int second = parametres.entier(ParametreService.RAPPEL_2_H, 3);
        if (second > 0) {
            total += planifier(2, second);
        }
        if (total > 0) {
            LOG.info("{} rappel(s) planifié(s)", total);
        }
        return total;
    }

    private int planifier(int numero, int heures) {
        LocalDateTime maintenant = LocalDateTime.now(horloge);
        LocalDate aujourdhui = maintenant.toLocalDate();
        String consigne = parametres.texte(ParametreService.MESSAGE_JOUR_J,
                "Présentez-vous 15 minutes avant l'heure avec votre pièce d'identité.");
        return tx.executer(() -> {
            int crees = 0;
            for (Destinataire d : depot.aRappeler(maintenant, heures)) {
                VueBrute vb = depot.vue(d.rendezVousId()).orElseThrow();
                Vue v = vb.vue();
                Gabarits.Contenu c = Gabarits.rappelRdv(new Gabarits.DetailsRdv(d.prenom(), v.debut(), v.medecin(),
                        v.specialite(), vb.specialiteSensible(), v.lieu(), v.localisation(), v.etablissement(),
                        v.reference(), consigne), numero, aujourdhui);
                // Par téléphone : un seul appel, la veille (l'agent ne rappelle pas le matin même)
                String appel = numero == 1 ? "Rappeler le rendez-vous de demain et vérifier que le patient viendra" : null;
                long id = notifications.prevenirPatient(d.preference(), d.email(), d.telephone(), v.id(), c,
                        Gabarits.smsRappel(v.debut(), v.etablissement(), v.reference(), aujourdhui), appel,
                        "RAPPEL_" + numero + ":" + v.id());
                if (id > 0) {
                    crees++;
                }
            }
            return crees;
        });
    }

    /** À exécuter une fois par jour. @return nombre de rendez-vous passés en ABSENT. */
    public int marquerAbsences() {
        int n = tx.executer(() -> depot.marquerAbsences(LocalDate.now(horloge).atStartOfDay()));
        if (n > 0) {
            LOG.info("{} rendez-vous marqué(s) ABSENT", n);
        }
        return n;
    }
}
