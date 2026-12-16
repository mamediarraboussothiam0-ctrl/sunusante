package sn.sunusante.security;

import java.util.Optional;

/**
 * Utilisateur connecté.
 * <ul>
 *   <li><b>Mode poste</b> (V1, JavaFX local) : une seule session pour l'application, partagée entre le thread
 *       JavaFX et les threads de fond (volatile).</li>
 *   <li><b>Mode serveur</b> (V2) : une session <em>par requête</em> (ThreadLocal), posée par le serveur au début de la
 *       requête et effacée à la fin. Aucun repli sur une session globale : une requête ne peut jamais hériter de
 *       l'identité d'un autre utilisateur.</li>
 * </ul>
 */
public final class SessionCourante {

    private volatile Session globale;
    private final ThreadLocal<Session> parRequete = new ThreadLocal<>();
    private volatile boolean modeServeur;

    /** À appeler une fois, au démarrage du serveur. */
    public void activerModeServeur() {
        this.modeServeur = true;
        this.globale = null;
    }

    public boolean modeServeur() {
        return modeServeur;
    }

    public Optional<Session> session() {
        return Optional.ofNullable(modeServeur ? parRequete.get() : globale);
    }

    public Session exiger() {
        return session().orElseThrow(sn.sunusante.domain.Exceptions.SessionExpireeException::new);
    }

    public void ouvrir(Session s) {
        if (modeServeur) {
            parRequete.set(s);
        } else {
            globale = s;
        }
    }

    public void fermer() {
        if (modeServeur) {
            parRequete.remove();
        } else {
            globale = null;
        }
    }
}
