package sn.sunusante.repository;

import sn.sunusante.db.Sql;
import sn.sunusante.domain.Medical.Addendum;
import sn.sunusante.domain.Medical.Allergie;
import sn.sunusante.domain.Medical.Antecedent;
import sn.sunusante.domain.Medical.ConsultationResume;
import sn.sunusante.domain.Medical.PatientDuJour;
import sn.sunusante.domain.Medical.PatientSuivi;
import sn.sunusante.domain.Medical.Prescription;
import sn.sunusante.domain.Medical.Saisie;
import sn.sunusante.domain.Medical.Severite;
import sn.sunusante.domain.Medical.TypeAntecedent;
import sn.sunusante.domain.RendezVous;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/** Journée du médecin, consultations et contenu médical des dossiers. */
public final class ConsultationRepository {

    private final Sql sql;

    public ConsultationRepository(Sql sql) {
        this.sql = sql;
    }

    // --- Journée du médecin -----------------------------------------------------------------------

    public List<PatientDuJour> journee(long medecinId, LocalDateTime du, LocalDateTime au) {
        return sql.liste("SELECT r.id, r.reference, r.debut, r.fin, r.statut, r.type, d.id AS dossier_id, "
                        + "CONCAT(p.prenom, ' ', p.nom) AS patient, d.numero_dossier, d.statut AS dossier_statut, "
                        + "r.motif_patient, c.id AS consultation_id, c.statut AS consultation_statut "
                        + "FROM rendez_vous r JOIN dossier_patient d ON d.id = r.dossier_id JOIN patient p ON p.id = d.patient_id "
                        + "LEFT JOIN consultation c ON c.rendez_vous_id = r.id "
                        + "WHERE r.medecin_id = ? AND r.debut >= ? AND r.debut < ? "
                        + "AND r.statut IN ('CONFIRME', 'ARRIVE', 'EN_CONSULTATION', 'TERMINE', 'ABSENT') ORDER BY r.debut",
                rs -> new PatientDuJour(rs.getLong("id"), rs.getString("reference"), Sql.dateHeure(rs, "debut"),
                        Sql.dateHeure(rs, "fin"), RendezVous.Statut.valueOf(rs.getString("statut")),
                        RendezVous.Type.valueOf(rs.getString("type")), rs.getLong("dossier_id"), rs.getString("patient"),
                        rs.getString("numero_dossier"), "VALIDE".equals(rs.getString("dossier_statut")),
                        rs.getString("motif_patient"), Sql.entierLong(rs, "consultation_id"), rs.getString("consultation_statut")),
                medecinId, du, au);
    }

    public boolean changerStatutRdv(long rdvId, RendezVous.Statut attendu, RendezVous.Statut nouveau, LocalDateTime arrivee) {
        return sql.modifier("UPDATE rendez_vous SET statut = ?, arrive_le = COALESCE(arrive_le, ?) WHERE id = ? AND statut = ?",
                nouveau, arrivee, rdvId, attendu) == 1;
    }

    // --- Droit d'accès (R-ACC-1) ------------------------------------------------------------------

    /**
     * Un médecin accède au dossier s'il a une relation de soins avec le patient : un rendez-vous où le patient
     * est venu (ARRIVÉ, EN_CONSULTATION, TERMINÉ), un rendez-vous confirmé dans les 48 heures, ou une consultation
     * qu'il a rédigée. Un rendez-vous annulé ne donne aucun accès.
     */
    public boolean relationDeSoins(long medecinId, long dossierId, LocalDateTime maintenant) {
        return sql.compter("SELECT (SELECT COUNT(*) FROM rendez_vous WHERE medecin_id = ? AND dossier_id = ? "
                        + "  AND (statut IN ('ARRIVE', 'EN_CONSULTATION', 'TERMINE') OR (statut = 'CONFIRME' AND debut <= ?))) "
                        + "+ (SELECT COUNT(*) FROM consultation WHERE medecin_id = ? AND dossier_id = ?)",
                medecinId, dossierId, maintenant.plusHours(48), medecinId, dossierId) > 0;
    }

    public List<PatientSuivi> mesPatients(long medecinId, String filtre, LocalDateTime maintenant) {
        String f = filtre == null || filtre.isBlank() ? null : "%" + filtre.strip().toUpperCase() + "%";
        return sql.liste("SELECT d.id, d.numero_dossier, CONCAT(p.prenom, ' ', p.nom) AS nom, "
                        + "MAX(CASE WHEN r.debut <= ? THEN r.debut END) AS dernier, MIN(CASE WHEN r.debut > ? AND r.statut = 'CONFIRME' THEN r.debut END) AS prochain "
                        + "FROM rendez_vous r JOIN dossier_patient d ON d.id = r.dossier_id JOIN patient p ON p.id = d.patient_id "
                        + "WHERE r.medecin_id = ? AND (r.statut IN ('ARRIVE', 'EN_CONSULTATION', 'TERMINE') "
                        + "  OR (r.statut = 'CONFIRME' AND r.debut <= ?)) "
                        + "AND (? IS NULL OR UPPER(CONCAT(p.prenom, ' ', p.nom, ' ', d.numero_dossier)) LIKE ?) "
                        + "GROUP BY d.id, d.numero_dossier, p.prenom, p.nom ORDER BY dernier DESC LIMIT 200",
                rs -> new PatientSuivi(rs.getLong(1), rs.getString(2), rs.getString(3), Sql.dateHeure(rs, "dernier"),
                        Sql.dateHeure(rs, "prochain")),
                maintenant, maintenant, medecinId, maintenant.plusHours(48), f, f);
    }

    // --- Contenu médical --------------------------------------------------------------------------

    public List<Allergie> allergies(long dossierId) {
        return sql.liste("SELECT id, substance, reaction, severite FROM allergie WHERE dossier_id = ? ORDER BY severite DESC, substance",
                rs -> new Allergie(rs.getLong(1), rs.getString(2), rs.getString(3), Severite.valueOf(rs.getString(4))), dossierId);
    }

    public List<Antecedent> antecedents(long dossierId) {
        return sql.liste("SELECT id, type, libelle, details, annee FROM antecedent WHERE dossier_id = ? ORDER BY type, annee DESC",
                rs -> new Antecedent(rs.getLong(1), TypeAntecedent.valueOf(rs.getString(2)), rs.getString(3), rs.getString(4),
                        rs.getObject(5) == null ? null : rs.getInt(5)), dossierId);
    }

    public void ajouterAllergie(long dossierId, String substance, String reaction, Severite severite, long medecinId) {
        sql.inserer("INSERT INTO allergie (dossier_id, substance, reaction, severite, medecin_id) VALUES (?, ?, ?, ?, ?)",
                dossierId, substance, reaction, severite, medecinId);
    }

    public void ajouterAntecedent(long dossierId, TypeAntecedent type, String libelle, String details, Integer annee, long medecinId) {
        sql.inserer("INSERT INTO antecedent (dossier_id, type, libelle, details, annee, medecin_id) VALUES (?, ?, ?, ?, ?, ?)",
                dossierId, type, libelle, details, annee, medecinId);
    }

    public List<ConsultationResume> historique(long dossierId) {
        return sql.liste("SELECT c.id, c.debut, CONCAT(m.titre, ' ', m.prenom, ' ', m.nom), sp.libelle, c.motif, c.diagnostic, "
                        + "c.recommandations, c.statut FROM consultation c JOIN medecin m ON m.id = c.medecin_id "
                        + "JOIN specialite sp ON sp.id = m.specialite_id WHERE c.dossier_id = ? ORDER BY c.debut DESC",
                rs -> new ConsultationResume(rs.getLong(1), Sql.dateHeure(rs, "debut"), rs.getString(3), rs.getString(4),
                        rs.getString(5), rs.getString(6), rs.getString(7), "CLOTUREE".equals(rs.getString(8))), dossierId);
    }

    // --- Consultation -----------------------------------------------------------------------------

    public long creer(long rdvId, long dossierId, long medecinId, LocalDateTime debut, String motif) {
        return sql.inserer("INSERT INTO consultation (rendez_vous_id, dossier_id, medecin_id, debut, motif) VALUES (?, ?, ?, ?, ?)",
                rdvId, dossierId, medecinId, debut, motif);
    }

    public Optional<Long> parRendezVous(long rdvId) {
        return sql.un("SELECT id FROM consultation WHERE rendez_vous_id = ?", rs -> rs.getLong(1), rdvId);
    }

    public record LigneConsultation(long id, Long rendezVousId, long dossierId, long medecinId, String medecin,
                                    LocalDateTime debut, LocalDateTime fin, boolean cloturee, Saisie saisie,
                                    LocalDateTime brouillonMajLe) {
    }

    public Optional<LigneConsultation> consultation(long id, boolean verrouiller) {
        return sql.un("SELECT c.*, CONCAT(m.titre, ' ', m.prenom, ' ', m.nom) AS nom_medecin FROM consultation c "
                        + "JOIN medecin m ON m.id = c.medecin_id WHERE c.id = ?" + (verrouiller ? " FOR UPDATE" : ""),
                rs -> new LigneConsultation(rs.getLong("id"), Sql.entierLong(rs, "rendez_vous_id"), rs.getLong("dossier_id"),
                        rs.getLong("medecin_id"), rs.getString("nom_medecin"), Sql.dateHeure(rs, "debut"), Sql.dateHeure(rs, "fin"),
                        "CLOTUREE".equals(rs.getString("statut")), lireSaisie(rs, List.of()), Sql.dateHeure(rs, "brouillon_maj_le")),
                id);
    }

    private static Saisie lireSaisie(ResultSet rs, List<Prescription> prescriptions) throws SQLException {
        return new Saisie(rs.getString("motif"), rs.getString("observations"), rs.getString("diagnostic"),
                rs.getString("traitement"), rs.getString("conclusion"), rs.getString("recommandations"),
                rs.getBoolean("suivi_necessaire"), prescriptions);
    }

    public void enregistrer(long id, Saisie s, LocalDateTime quand) {
        sql.modifier("UPDATE consultation SET motif = ?, observations = ?, diagnostic = ?, traitement = ?, conclusion = ?, "
                        + "recommandations = ?, suivi_necessaire = ?, brouillon_maj_le = ? WHERE id = ? AND statut = 'EN_COURS'",
                s.motif(), s.observations(), s.diagnostic(), s.traitement(), s.conclusion(), s.recommandations(),
                s.suiviNecessaire(), quand, id);
        sql.modifier("DELETE FROM prescription WHERE consultation_id = ?", id);
        for (Prescription p : s.prescriptions()) {
            sql.inserer("INSERT INTO prescription (consultation_id, medicament, posologie, duree, remarques) VALUES (?, ?, ?, ?, ?)",
                    id, p.medicament(), p.posologie(), p.duree(), p.remarques());
        }
    }

    public void cloturer(long id, LocalDateTime quand) {
        sql.modifier("UPDATE consultation SET statut = 'CLOTUREE', cloturee_le = ?, fin = ? WHERE id = ? AND statut = 'EN_COURS'",
                quand, quand, id);
    }

    public List<Prescription> prescriptions(long consultationId) {
        return sql.liste("SELECT medicament, posologie, duree, remarques FROM prescription WHERE consultation_id = ? ORDER BY id",
                rs -> new Prescription(rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4)), consultationId);
    }

    public List<Addendum> addenda(long consultationId) {
        return sql.liste("SELECT a.cree_le, CONCAT(m.titre, ' ', m.prenom, ' ', m.nom), a.texte FROM consultation_addendum a "
                        + "JOIN medecin m ON m.id = a.medecin_id WHERE a.consultation_id = ? ORDER BY a.id",
                rs -> new Addendum(Sql.dateHeure(rs, "cree_le"), rs.getString(2), rs.getString(3)), consultationId);
    }

    public void ajouterAddendum(long consultationId, long medecinId, String texte, LocalDateTime quand) {
        sql.inserer("INSERT INTO consultation_addendum (consultation_id, medecin_id, texte, cree_le) VALUES (?, ?, ?, ?)",
                consultationId, medecinId, texte, quand);
    }

    // --- Identité ---------------------------------------------------------------------------------

    public boolean validerIdentite(long dossierId, long parCompte, LocalDateTime quand) {
        return sql.modifier("UPDATE dossier_patient SET statut = 'VALIDE', identite_verifiee_le = ?, identite_verifiee_par = ? "
                + "WHERE id = ? AND statut = 'PROVISOIRE'", quand, parCompte, dossierId) == 1;
    }
}
