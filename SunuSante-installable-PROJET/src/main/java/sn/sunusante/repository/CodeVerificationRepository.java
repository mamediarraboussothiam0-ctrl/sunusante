package sn.sunusante.repository;

import sn.sunusante.db.Sql;
import sn.sunusante.domain.Enumerations.ObjetCode;

import java.time.LocalDateTime;
import java.util.Optional;

public final class CodeVerificationRepository {

    public record CodeActif(long id, String codeHmac, int tentatives, LocalDateTime expireLe) {
    }

    private final Sql sql;

    public CodeVerificationRepository(Sql sql) {
        this.sql = sql;
    }

    /** Les dates viennent de l'horloge applicative (et non de CURRENT_TIMESTAMP) : une seule source de temps. */
    public long creer(long compteId, ObjetCode objet, String hmac, LocalDateTime creeLe, LocalDateTime expireLe) {
        return sql.inserer("INSERT INTO code_verification (compte_id, canal, objet, code_hmac, cree_le, expire_le) "
                + "VALUES (?, 'EMAIL', ?, ?, ?, ?)", compteId, objet, hmac, creeLe, expireLe);
    }

    /** Un nouveau code rend les précédents inutilisables. */
    public void invaliderPrecedents(long compteId, ObjetCode objet, LocalDateTime maintenant) {
        sql.modifier("UPDATE code_verification SET invalide_le = ? "
                + "WHERE compte_id = ? AND objet = ? AND utilise_le IS NULL AND invalide_le IS NULL", maintenant, compteId, objet);
    }

    public long nombreDepuis(long compteId, ObjetCode objet, LocalDateTime depuis) {
        return sql.compter("SELECT COUNT(*) FROM code_verification WHERE compte_id = ? AND objet = ? AND cree_le >= ?",
                compteId, objet, depuis);
    }

    public Optional<CodeActif> dernierActif(long compteId, ObjetCode objet) {
        return sql.un("SELECT id, code_hmac, tentatives, expire_le FROM code_verification "
                        + "WHERE compte_id = ? AND objet = ? AND utilise_le IS NULL AND invalide_le IS NULL "
                        + "ORDER BY id DESC LIMIT 1 FOR UPDATE",
                rs -> new CodeActif(rs.getLong(1), rs.getString(2), rs.getInt(3), Sql.dateHeure(rs, "expire_le")),
                compteId, objet);
    }

    public void incrementerTentatives(long id) {
        sql.modifier("UPDATE code_verification SET tentatives = tentatives + 1 WHERE id = ?", id);
    }

    public void marquerUtilise(long id, LocalDateTime quand) {
        sql.modifier("UPDATE code_verification SET utilise_le = ? WHERE id = ?", quand, id);
    }
}
