package sn.sunusante.util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Petit assistant JDBC utilisé par les repositories. Uniquement des requêtes préparées :
 * les valeurs saisies ne sont JAMAIS concaténées dans le SQL (protection contre l'injection).
 */
public final class Sql {

    @FunctionalInterface
    public interface Lecteur<T> {
        T lire(ResultSet rs) throws SQLException;
    }

    private final TransactionManager tx;

    public Sql(TransactionManager tx) {
        this.tx = tx;
    }

    public long inserer(String sql, Object... parametres) {
        try (PreparedStatement ps = tx.connexion().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            lier(ps, parametres);
            ps.executeUpdate();
            try (ResultSet cles = ps.getGeneratedKeys()) {
                return cles.next() ? cles.getLong(1) : 0L;
            }
        } catch (SQLException e) {
            throw new AccesDonneesException("Insertion impossible", e);
        }
    }

    public int modifier(String sql, Object... parametres) {
        try (PreparedStatement ps = tx.connexion().prepareStatement(sql)) {
            lier(ps, parametres);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new AccesDonneesException("Mise à jour impossible", e);
        }
    }

    public <T> List<T> liste(String sql, Lecteur<T> lecteur, Object... parametres) {
        Connection c = tx.connexion();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            lier(ps, parametres);
            try (ResultSet rs = ps.executeQuery()) {
                List<T> resultat = new ArrayList<>();
                while (rs.next()) {
                    resultat.add(lecteur.lire(rs));
                }
                return resultat;
            }
        } catch (SQLException e) {
            throw new AccesDonneesException("Lecture impossible", e);
        }
    }

    public <T> Optional<T> un(String sql, Lecteur<T> lecteur, Object... parametres) {
        List<T> l = liste(sql, lecteur, parametres);
        return l.isEmpty() ? Optional.empty() : Optional.of(l.get(0));
    }

    public long compter(String sql, Object... parametres) {
        return un(sql, rs -> rs.getLong(1), parametres).orElse(0L);
    }

    private static void lier(PreparedStatement ps, Object[] parametres) throws SQLException {
        for (int i = 0; i < parametres.length; i++) {
            Object v = parametres[i];
            int index = i + 1;
            if (v == null) {
                ps.setNull(index, Types.NULL);
            } else if (v instanceof LocalDateTime d) {
                ps.setTimestamp(index, Timestamp.valueOf(d));
            } else if (v instanceof LocalDate d) {
                ps.setDate(index, java.sql.Date.valueOf(d));
            } else if (v instanceof LocalTime t) {
                ps.setTime(index, java.sql.Time.valueOf(t));
            } else if (v instanceof Enum<?> e) {
                ps.setString(index, e.name());
            } else {
                ps.setObject(index, v);
            }
        }
    }

    // --- Lecture de colonnes pouvant être NULL -------------------------------------------------

    public static LocalDateTime dateHeure(ResultSet rs, String colonne) throws SQLException {
        Timestamp t = rs.getTimestamp(colonne);
        return t == null ? null : t.toLocalDateTime();
    }

    public static LocalDate date(ResultSet rs, String colonne) throws SQLException {
        java.sql.Date d = rs.getDate(colonne);
        return d == null ? null : d.toLocalDate();
    }

    public static Long entierLong(ResultSet rs, String colonne) throws SQLException {
        long v = rs.getLong(colonne);
        return rs.wasNull() ? null : v;
    }

    public static <E extends Enum<E>> E enumeration(ResultSet rs, String colonne, Class<E> type) throws SQLException {
        String v = rs.getString(colonne);
        return v == null ? null : Enum.valueOf(type, v);
    }
}
