package sn.sunusante.repository;

import sn.sunusante.db.Sql;
import sn.sunusante.domain.Dossier;
import sn.sunusante.domain.Enumerations.OrigineDossier;
import sn.sunusante.domain.Enumerations.StatutDossier;
import sn.sunusante.domain.NumeroDossier;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public final class DossierRepository {

    private static final String COLONNES = "id, numero_dossier, patient_id, statut, origine, identite_verifiee_le, cree_le";

    private final Sql sql;

    public DossierRepository(Sql sql) {
        this.sql = sql;
    }

    /** Crée le dossier et lui attribue son numéro (dérivé de l'identifiant, avec clé de contrôle). */
    public Dossier creer(long patientId, OrigineDossier origine) {
        long id = sql.inserer("INSERT INTO dossier_patient (patient_id, statut, origine) VALUES (?, 'PROVISOIRE', ?)",
                patientId, origine);
        String numero = NumeroDossier.depuisIdentifiant(id).valeur();
        sql.modifier("UPDATE dossier_patient SET numero_dossier = ? WHERE id = ?", numero, id);
        return parId(id).orElseThrow();
    }

    public Optional<Dossier> parId(long id) {
        return sql.un("SELECT " + COLONNES + " FROM dossier_patient WHERE id = ?", DossierRepository::lire, id);
    }

    public Optional<Dossier> parPatient(long patientId) {
        return sql.un("SELECT " + COLONNES + " FROM dossier_patient WHERE patient_id = ?", DossierRepository::lire, patientId);
    }

    public Optional<Dossier> parNumero(String numero) {
        return sql.un("SELECT " + COLONNES + " FROM dossier_patient WHERE numero_dossier = ?",
                DossierRepository::lire, numero.strip().toUpperCase());
    }

    /** Identité vérifiée sur pièce : le dossier provisoire devient VALIDE. Faux s'il l'était déjà. */
    public boolean validerIdentite(long dossierId, long parCompte, java.time.LocalDateTime quand) {
        return sql.modifier("UPDATE dossier_patient SET statut = 'VALIDE', identite_verifiee_le = ?, identite_verifiee_par = ? "
                + "WHERE id = ? AND statut = 'PROVISOIRE'", quand, parCompte, dossierId) == 1;
    }

    public void signalerDoublon(long dossierId, long dossierSimilaireId, String critere) {
        sql.modifier("INSERT INTO doublon_suspect (dossier_id, dossier_similaire_id, critere) "
                        + "SELECT ?, ?, ? FROM DUAL WHERE NOT EXISTS "
                        + "(SELECT 1 FROM doublon_suspect WHERE dossier_id = ? AND dossier_similaire_id = ?)",
                dossierId, dossierSimilaireId, critere, dossierId, dossierSimilaireId);
    }

    public long doublonsATraiter() {
        return sql.compter("SELECT COUNT(*) FROM doublon_suspect WHERE statut = 'A_TRAITER'");
    }

    static Dossier lire(ResultSet rs) throws SQLException {
        return new Dossier(
                rs.getLong("id"),
                rs.getString("numero_dossier"),
                rs.getLong("patient_id"),
                StatutDossier.valueOf(rs.getString("statut")),
                OrigineDossier.valueOf(rs.getString("origine")),
                Sql.dateHeure(rs, "identite_verifiee_le"),
                Sql.dateHeure(rs, "cree_le"));
    }
}
