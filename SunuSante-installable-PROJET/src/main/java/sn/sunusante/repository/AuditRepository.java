package sn.sunusante.repository;

import sn.sunusante.domain.Enumerations.ResultatAudit;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Types;

/**
 * Écriture du journal d'audit sur une connexion SÉPARÉE, en auto-commit : un refus ou un échec reste tracé
 * même si la transaction métier est annulée.
 */
public final class AuditRepository {

    private final DataSource source;

    public AuditRepository(DataSource source) {
        this.source = source;
    }

    public void ecrire(Long compteId, String roleCode, String action, String entite, String entiteId,
                       ResultatAudit resultat, String details, String poste) throws SQLException {
        try (Connection c = source.getConnection();
             PreparedStatement ps = c.prepareStatement("INSERT INTO journal_audit "
                     + "(compte_id, role_code, action, entite, entite_id, resultat, details, poste) VALUES (?, ?, ?, ?, ?, ?, ?, ?)")) {
            if (compteId == null) {
                ps.setNull(1, Types.INTEGER);
            } else {
                ps.setLong(1, compteId);
            }
            ps.setString(2, roleCode);
            ps.setString(3, action);
            ps.setString(4, entite);
            ps.setString(5, entiteId);
            ps.setString(6, resultat.name());
            ps.setString(7, details == null ? null : details.substring(0, Math.min(details.length(), 500)));
            ps.setString(8, poste);
            ps.executeUpdate();
        }
    }
}
