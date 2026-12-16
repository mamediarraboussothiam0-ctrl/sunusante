package sn.sunusante.util;

import sn.sunusante.model.Enumerations.ResultatAudit;
import sn.sunusante.model.Exceptions.AccesRefuseException;
import sn.sunusante.service.AuditService;

/**
 * Point unique de vérification des droits. Chaque méthode de service sensible commence par
 * {@code controle.exiger(Permission.X)} ; les refus sont tracés.
 */
public final class ControleAcces {

    private final SessionCourante session;
    private final AuditService audit;

    public ControleAcces(SessionCourante session, AuditService audit) {
        this.session = session;
        this.audit = audit;
    }

    public Session exiger(Permission permission) {
        Session s = session.exiger();
        if (!s.peut(permission)) {
            audit.tracer("ACCES_REFUSE", "permission", permission.name(), ResultatAudit.REFUS, null);
            throw new AccesRefuseException("Vous n'avez pas l'autorisation d'effectuer cette action.");
        }
        return s;
    }
}
