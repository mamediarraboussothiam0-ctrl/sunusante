package sn.sunusante.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Transactions JDBC explicites. La connexion de la transaction en cours est portée par le thread :
 * les repositories l'obtiennent via {@link #connexion()}. Une transaction imbriquée rejoint la transaction
 * englobante. Les interblocages InnoDB (erreur 1213) et délais de verrou (1205) sont rejoués jusqu'à 3 fois.
 */
public final class TransactionManager {

    private static final Logger LOG = LoggerFactory.getLogger(TransactionManager.class);
    private static final int ESSAIS_MAX = 3;

    @FunctionalInterface
    public interface Travail<T> {
        T executer() throws Exception;
    }

    @FunctionalInterface
    public interface TravailSansResultat {
        void executer() throws Exception;
    }

    private final DataSource source;
    private final ThreadLocal<Connection> courante = new ThreadLocal<>();

    public TransactionManager(DataSource source) {
        this.source = source;
    }

    public DataSource source() {
        return source;
    }

    public void executer(TravailSansResultat travail) {
        executer(() -> {
            travail.executer();
            return null;
        });
    }

    public <T> T executer(Travail<T> travail) {
        if (courante.get() != null) {
            return lancer(travail);
        }
        for (int essai = 1; ; essai++) {
            try (Connection c = source.getConnection()) {
                c.setAutoCommit(false);
                courante.set(c);
                try {
                    T resultat = travail.executer();
                    c.commit();
                    return resultat;
                } catch (Throwable e) {
                    annuler(c);
                    if (estRejouable(e) && essai < ESSAIS_MAX) {
                        LOG.warn("Interblocage détecté, nouvel essai {}/{}", essai + 1, ESSAIS_MAX);
                        continue;
                    }
                    throw propager(e);
                } finally {
                    courante.remove();
                    c.setAutoCommit(true);
                }
            } catch (SQLException e) {
                throw new AccesDonneesException("Base de données indisponible", e);
            }
        }
    }

    /** Connexion de la transaction en cours ; erreur de programmation si appelée hors transaction. */
    public Connection connexion() {
        Connection c = courante.get();
        if (c == null) {
            throw new IllegalStateException("Accès aux données hors transaction : utiliser TransactionManager.executer");
        }
        return c;
    }

    private static <T> T lancer(Travail<T> travail) {
        try {
            return travail.executer();
        } catch (Throwable e) {
            throw propager(e);
        }
    }

    private static void annuler(Connection c) {
        try {
            c.rollback();
        } catch (SQLException e) {
            LOG.error("Échec du rollback", e);
        }
    }

    private static boolean estRejouable(Throwable e) {
        for (Throwable t = e; t != null; t = t.getCause()) {
            if (t instanceof SQLException s && (s.getErrorCode() == 1213 || s.getErrorCode() == 1205)) {
                return true;
            }
        }
        return false;
    }

    private static RuntimeException propager(Throwable e) {
        if (e instanceof RuntimeException r) {
            return r;
        }
        if (e instanceof Error err) {
            throw err;
        }
        if (e instanceof SQLException s) {
            return new AccesDonneesException("Erreur d'accès aux données", s);
        }
        return new IllegalStateException(e);
    }
}
