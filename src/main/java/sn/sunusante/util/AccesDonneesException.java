package sn.sunusante.util;

import java.sql.SQLException;

/** Erreur technique d'accès à la base (réseau, contrainte inattendue…). */
public class AccesDonneesException extends RuntimeException {

    public AccesDonneesException(String message, Throwable cause) {
        super(message, cause);
    }

    /** Vrai si la cause est une violation d'unicité MySQL (erreur 1062). */
    public boolean estDoublon() {
        for (Throwable t = getCause(); t != null; t = t.getCause()) {
            if (t instanceof SQLException s && s.getErrorCode() == 1062) {
                return true;
            }
        }
        return false;
    }

    /** Vrai si la cause est un refus levé par un trigger (SIGNAL SQLSTATE '45000'). */
    public boolean estRefusTrigger() {
        for (Throwable t = getCause(); t != null; t = t.getCause()) {
            if (t instanceof SQLException s && "45000".equals(s.getSQLState())) {
                return true;
            }
        }
        return false;
    }
}
