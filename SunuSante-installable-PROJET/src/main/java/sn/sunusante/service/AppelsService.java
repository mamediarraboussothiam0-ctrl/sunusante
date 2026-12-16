package sn.sunusante.service;

import sn.sunusante.db.TransactionManager;
import sn.sunusante.domain.Enumerations.ResultatAudit;
import sn.sunusante.domain.Exceptions.RegleMetierException;
import sn.sunusante.repository.NotificationRepository;
import sn.sunusante.repository.NotificationRepository.AppelAFaire;
import sn.sunusante.security.ControleAcces;
import sn.sunusante.security.Permission;
import sn.sunusante.security.Session;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Liste d'appels de l'accueil : patients qui ont choisi d'être prévenus par téléphone (rappel de la veille,
 * rendez-vous annulé par l'hôpital). L'agent appelle, puis note le résultat.
 */
public final class AppelsService {

    /** Après le dernier essai sans réponse, l'appel sort de la liste (le rendez-vous reste confirmé). */
    public static final int ESSAIS_MAX = 3;
    /** Délai avant de rappeler un patient qui n'a pas décroché. */
    public static final int RAPPELER_APRES_MINUTES = 60;

    public enum Resultat { JOINT, PAS_DE_REPONSE }

    private final TransactionManager tx;
    private final NotificationRepository depot;
    private final ControleAcces controle;
    private final AuditService audit;
    private final Clock horloge;

    public AppelsService(TransactionManager tx, NotificationRepository depot, ControleAcces controle, AuditService audit,
                         Clock horloge) {
        this.tx = tx;
        this.depot = depot;
        this.controle = controle;
        this.audit = audit;
        this.horloge = horloge;
    }

    public List<AppelAFaire> aFaire() {
        controle.exiger(Permission.APPELS_GERER);
        LocalDateTime maintenant = LocalDateTime.now(horloge);
        return tx.executer(() -> depot.appelsAFaire(maintenant));
    }

    public void noter(long appelId, int tentativesDejaFaites, Resultat resultat) {
        Session s = controle.exiger(Permission.APPELS_GERER);
        LocalDateTime maintenant = LocalDateTime.now(horloge);
        boolean ok = tx.executer(() -> resultat == Resultat.JOINT
                ? depot.appelAbouti(appelId, s.compteId(), maintenant)
                : depot.appelSansReponse(appelId, s.compteId(), maintenant.plusMinutes(RAPPELER_APRES_MINUTES),
                        tentativesDejaFaites + 1 >= ESSAIS_MAX));
        if (!ok) {
            throw new RegleMetierException("Cet appel a déjà été traité par un autre poste. Actualisez la liste.");
        }
        audit.tracer("APPEL_PATIENT", "notification", appelId, ResultatAudit.SUCCES, resultat.name());
    }
}
