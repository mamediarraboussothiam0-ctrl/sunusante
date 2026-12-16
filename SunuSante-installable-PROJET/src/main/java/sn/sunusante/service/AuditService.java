package sn.sunusante.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import sn.sunusante.domain.Enumerations.ResultatAudit;
import sn.sunusante.domain.Enumerations.Role;
import sn.sunusante.repository.AuditRepository;
import sn.sunusante.security.Session;
import sn.sunusante.security.SessionCourante;

import java.net.InetAddress;

/**
 * Traçabilité des actions sensibles. Ne jamais passer de donnée médicale, de mot de passe ni de code
 * dans {@code details}.
 */
public final class AuditService {

    private static final Logger LOG = LoggerFactory.getLogger(AuditService.class);

    private final AuditRepository depot;
    private final SessionCourante session;
    private final String poste;
    /** Mode serveur : origine de la requête en cours (IP et navigateur), à la place du nom du poste. */
    private final ThreadLocal<String> origine = new ThreadLocal<>();

    public AuditService(AuditRepository depot, SessionCourante session) {
        this.depot = depot;
        this.session = session;
        this.poste = nomDuPoste();
    }

    /** Action de l'utilisateur connecté. */
    public void tracer(String action, String entite, Object entiteId, ResultatAudit resultat, String details) {
        Session s = session.session().orElse(null);
        tracerPour(s == null ? null : s.compteId(), s == null ? null : s.role(), action, entite, entiteId, resultat, details);
    }

    /** Action d'un compte identifié hors session (inscription, tentative de connexion…). */
    public void tracerPour(Long compteId, Role role, String action, String entite, Object entiteId,
                           ResultatAudit resultat, String details) {
        try {
            depot.ecrire(compteId, role == null ? null : role.name(), action, entite,
                    entiteId == null ? null : entiteId.toString(), resultat, details, origine.get() != null ? origine.get() : poste);
        } catch (Exception e) {
            // L'échec d'audit est grave mais ne doit pas masquer l'erreur métier d'origine.
            LOG.error("ÉCHEC D'ÉCRITURE DANS LE JOURNAL D'AUDIT : action={} entite={} resultat={}", action, entite, resultat, e);
        }
    }

    public void definirOrigine(String ipEtNavigateur) {
        origine.set(ipEtNavigateur == null ? null : ipEtNavigateur.substring(0, Math.min(ipEtNavigateur.length(), 100)));
    }

    public void effacerOrigine() {
        origine.remove();
    }

    private static String nomDuPoste() {
        try {
            return InetAddress.getLocalHost().getHostName();
        } catch (Exception e) {
            return "inconnu";
        }
    }
}
