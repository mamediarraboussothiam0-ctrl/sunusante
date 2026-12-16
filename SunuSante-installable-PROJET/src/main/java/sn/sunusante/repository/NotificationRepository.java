package sn.sunusante.repository;

import sn.sunusante.db.AccesDonneesException;
import sn.sunusante.db.Sql;
import sn.sunusante.domain.Enumerations.CanalNotification;

import java.time.LocalDateTime;
import java.util.List;

/**
 * File des messages aux patients et au personnel (patron « outbox »). Les emails et SMS sont envoyés par le worker ;
 * les APPELS restent dans la file jusqu'à ce qu'un agent d'accueil les passe (liste d'appels).
 */
public final class NotificationRepository {

    public record Notification(long id, Long compteId, Long rendezVousId, CanalNotification canal, String type,
                               String destinataire, String sujet, String corps, int tentatives, LocalDateTime creeLe) {
    }

    private static final String COLONNES = "id, compte_id, rendez_vous_id, canal, type, destinataire, sujet, corps, "
            + "tentatives, cree_le";

    private final Sql sql;

    public NotificationRepository(Sql sql) {
        this.sql = sql;
    }

    /**
     * Ajoute un message à la file, horodaté par l'horloge de l'application (ADR-009). Avec une clé de dédoublonnage
     * déjà présente, rien n'est inséré (retourne 0) : un rappel ne part jamais deux fois.
     */
    public long ajouter(Long compteId, Long rendezVousId, CanalNotification canal, String type, String destinataire,
                        String sujet, String corps, String cleDedoublonnage, LocalDateTime creeLe) {
        // Pas d'INSERT IGNORE : il masquerait aussi les violations de clé étrangère.
        // Une erreur d'unicité n'annule que l'instruction, pas la transaction englobante (InnoDB).
        try {
            return sql.inserer("INSERT INTO notification (compte_id, rendez_vous_id, canal, type, destinataire, sujet, "
                            + "corps, cle_dedoublonnage, statut, cree_le, prochaine_tentative_le) "
                            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'EN_ATTENTE', ?, ?)",
                    compteId, rendezVousId, canal, type, destinataire, sujet, corps, cleDedoublonnage, creeLe, creeLe);
        } catch (AccesDonneesException e) {
            if (cleDedoublonnage != null && e.estDoublon()) {
                return 0L;
            }
            throw e;
        }
    }

    /** SMS déjà mis en file pour ce numéro depuis cette date (plafond quotidien). */
    public long smsDepuis(String numero, LocalDateTime depuis) {
        return sql.compter("SELECT COUNT(*) FROM notification WHERE destinataire = ? AND canal = 'SMS' AND cree_le >= ? "
                + "AND statut <> 'ANNULEE'", numero, depuis);
    }

    /** Réserve un lot d'emails et de SMS pour ce worker (compatible MariaDB 10.4 : pas de SKIP LOCKED). */
    public List<Notification> reserverLot(String verrou, LocalDateTime maintenant, int taille) {
        sql.modifier("UPDATE notification SET statut = 'EN_COURS', verrou = ?, verrouille_le = ? "
                + "WHERE statut = 'EN_ATTENTE' AND canal <> 'APPEL' AND prochaine_tentative_le <= ? "
                + "ORDER BY prochaine_tentative_le LIMIT " + taille, verrou, maintenant, maintenant);
        return sql.liste("SELECT " + COLONNES + " FROM notification WHERE verrou = ? AND statut = 'EN_COURS'",
                NotificationRepository::lire, verrou);
    }

    public void marquerEnvoyee(long id, LocalDateTime quand, boolean effacerCorps) {
        sql.modifier("UPDATE notification SET statut = 'ENVOYEE', envoyee_le = ?, verrou = NULL, tentatives = tentatives + 1, "
                        + "corps = IF(?, '[contenu effacé après envoi]', corps), derniere_erreur = NULL WHERE id = ?",
                quand, effacerCorps, id);
    }

    public void marquerEchec(long id, String erreur, LocalDateTime prochaineTentative, boolean definitif) {
        sql.modifier("UPDATE notification SET statut = ?, verrou = NULL, tentatives = tentatives + 1, "
                        + "prochaine_tentative_le = ?, derniere_erreur = ? WHERE id = ?",
                definitif ? "ECHEC" : "EN_ATTENTE", prochaineTentative,
                erreur == null ? null : erreur.substring(0, Math.min(erreur.length(), 500)), id);
    }

    /** Un rendez-vous annulé ou déplacé ne doit plus recevoir ses rappels en attente (emails, SMS et appels). */
    public int annulerRappels(long rendezVousId) {
        return sql.modifier("UPDATE notification SET statut = 'ANNULEE', verrou = NULL WHERE rendez_vous_id = ? "
                + "AND type LIKE 'RAPPEL%' AND statut IN ('EN_ATTENTE', 'EN_COURS')", rendezVousId);
    }

    /** Appels devenus inutiles (le patient a repris rendez-vous, ou le rendez-vous a été annulé). */
    public int annulerAppels(long rendezVousId) {
        return sql.modifier("UPDATE notification SET statut = 'ANNULEE' WHERE rendez_vous_id = ? AND canal = 'APPEL' "
                + "AND statut = 'EN_ATTENTE'", rendezVousId);
    }

    public boolean rendezVousConfirme(long rendezVousId) {
        return sql.compter("SELECT COUNT(*) FROM rendez_vous WHERE id = ? AND statut = 'CONFIRME'", rendezVousId) > 0;
    }

    public void marquerAnnulee(long id) {
        sql.modifier("UPDATE notification SET statut = 'ANNULEE', verrou = NULL WHERE id = ?", id);
    }

    /** Remet en file les messages d'un worker arrêté brutalement. */
    public int libererVerrousExpires(LocalDateTime avant) {
        return sql.modifier("UPDATE notification SET statut = 'EN_ATTENTE', verrou = NULL "
                + "WHERE statut = 'EN_COURS' AND verrouille_le < ?", avant);
    }

    // --- Liste d'appels de l'accueil --------------------------------------------------------------

    /** Un appel à passer : le motif, le patient à joindre et son rendez-vous. */
    public record AppelAFaire(long id, String type, String motif, String message, int tentatives, long rendezVousId,
                              String reference, LocalDateTime debut, long patientId, String patient, String numeroDossier,
                              String telephone, String medecin) {
    }

    public List<AppelAFaire> appelsAFaire(LocalDateTime maintenant) {
        return sql.liste("SELECT n.id, n.type, n.sujet, n.corps, n.tentatives, r.id AS rdv, r.reference, r.debut, "
                        + "p.id AS patient_id, CONCAT(p.prenom, ' ', p.nom) AS patient, d.numero_dossier, n.destinataire, "
                        + "CONCAT(m.titre, ' ', m.prenom, ' ', m.nom) AS medecin "
                        + "FROM notification n JOIN rendez_vous r ON r.id = n.rendez_vous_id "
                        + "JOIN dossier_patient d ON d.id = r.dossier_id JOIN patient p ON p.id = d.patient_id "
                        + "JOIN medecin m ON m.id = r.medecin_id "
                        + "WHERE n.canal = 'APPEL' AND n.statut = 'EN_ATTENTE' AND n.prochaine_tentative_le <= ? "
                        + "ORDER BY r.debut, n.id",
                rs -> new AppelAFaire(rs.getLong("id"), rs.getString("type"), rs.getString("sujet"), rs.getString("corps"),
                        rs.getInt("tentatives"), rs.getLong("rdv"), rs.getString("reference"), Sql.dateHeure(rs, "debut"),
                        rs.getLong("patient_id"), rs.getString("patient"), rs.getString("numero_dossier"), rs.getString("destinataire"),
                        rs.getString("medecin")),
                maintenant);
    }

    /** Patient joint : l'appel sort de la liste. */
    public boolean appelAbouti(long id, long agentCompteId, LocalDateTime quand) {
        return sql.modifier("UPDATE notification SET statut = 'ENVOYEE', envoyee_le = ?, traite_par = ?, "
                + "tentatives = tentatives + 1, derniere_erreur = NULL WHERE id = ? AND canal = 'APPEL' "
                + "AND statut = 'EN_ATTENTE'", quand, agentCompteId, id) == 1;
    }

    /** Pas de réponse : l'appel revient dans la liste plus tard, ou est abandonné après le dernier essai. */
    public boolean appelSansReponse(long id, long agentCompteId, LocalDateTime rappelerA, boolean abandon) {
        return sql.modifier("UPDATE notification SET statut = ?, traite_par = ?, tentatives = tentatives + 1, "
                        + "prochaine_tentative_le = ?, derniere_erreur = 'Pas de réponse' WHERE id = ? AND canal = 'APPEL' "
                        + "AND statut = 'EN_ATTENTE'",
                abandon ? "ECHEC" : "EN_ATTENTE", agentCompteId, rappelerA, id) == 1;
    }

    static Notification lire(java.sql.ResultSet rs) throws java.sql.SQLException {
        return new Notification(rs.getLong("id"), Sql.entierLong(rs, "compte_id"), Sql.entierLong(rs, "rendez_vous_id"),
                CanalNotification.valueOf(rs.getString("canal")), rs.getString("type"), rs.getString("destinataire"),
                rs.getString("sujet"), rs.getString("corps"), rs.getInt("tentatives"), Sql.dateHeure(rs, "cree_le"));
    }
}
