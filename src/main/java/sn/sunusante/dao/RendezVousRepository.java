package sn.sunusante.dao;

import sn.sunusante.util.Sql;
import sn.sunusante.model.Enumerations.PreferenceContact;
import sn.sunusante.model.RendezVous.CreneauLibre;
import sn.sunusante.model.RendezVous.JourDisponible;
import sn.sunusante.model.RendezVous.MedecinOffre;
import sn.sunusante.model.RendezVous.SpecialiteOffre;
import sn.sunusante.model.RendezVous.Statut;
import sn.sunusante.model.RendezVous.Type;
import sn.sunusante.model.RendezVous.Vue;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/** Catalogue (spécialités, médecins, créneaux libres) et rendez-vous des patients, gérés par l'accueil. */
public final class RendezVousRepository {

    private final Sql sql;

    public RendezVousRepository(Sql sql) {
        this.sql = sql;
    }

    // --- Catalogue --------------------------------------------------------------------------------

    public List<SpecialiteOffre> specialites() {
        return sql.liste("SELECT s.id, s.libelle, s.description, s.mots_cles, COUNT(m.id) AS nb FROM specialite s "
                        + "JOIN medecin m ON m.specialite_id = s.id AND m.actif WHERE s.active "
                        + "GROUP BY s.id, s.libelle, s.description, s.mots_cles ORDER BY s.libelle",
                rs -> new SpecialiteOffre(rs.getLong(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getInt(5)));
    }

    /** Médecins d'une spécialité et leur prochain créneau réservable dans la fenêtre [des, jusqua]. */
    public List<MedecinOffre> medecins(long specialiteId, LocalDateTime des, LocalDateTime jusqua) {
        return sql.liste("SELECT m.id, CONCAT(m.titre, ' ', m.prenom, ' ', m.nom) AS nom, sp.libelle, m.presentation, "
                        + "CONCAT(sv.nom, ' — ', e.nom) AS lieu, "
                        + "(SELECT MIN(c.debut) FROM creneau c WHERE c.medecin_id = m.id AND c.statut = 'LIBRE' "
                        + "  AND c.debut >= ? AND c.debut <= ?) AS prochaine "
                        + "FROM medecin m JOIN specialite sp ON sp.id = m.specialite_id JOIN service sv ON sv.id = m.service_id "
                        + "JOIN etablissement e ON e.id = sv.etablissement_id WHERE m.actif AND m.specialite_id = ? "
                        + "ORDER BY prochaine IS NULL, prochaine, m.nom",
                rs -> new MedecinOffre(rs.getLong(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5),
                        Sql.dateHeure(rs, "prochaine")),
                des, jusqua, specialiteId);
    }

    public List<JourDisponible> joursDisponibles(long medecinId, LocalDateTime des, LocalDateTime jusqua) {
        return sql.liste("SELECT DATE(debut) AS jour, COUNT(*) FROM creneau WHERE medecin_id = ? AND statut = 'LIBRE' "
                        + "AND debut >= ? AND debut <= ? GROUP BY DATE(debut) ORDER BY jour",
                rs -> new JourDisponible(Sql.date(rs, "jour"), rs.getInt(2)), medecinId, des, jusqua);
    }

    public List<CreneauLibre> creneauxLibres(long medecinId, LocalDateTime des, LocalDateTime jusqua) {
        return sql.liste("SELECT c.id, c.debut, c.fin, CONCAT(s.nom, ' — ', e.nom) FROM creneau c "
                        + "JOIN service s ON s.id = c.service_id JOIN etablissement e ON e.id = s.etablissement_id "
                        + "WHERE c.medecin_id = ? AND c.statut = 'LIBRE' AND c.debut >= ? AND c.debut <= ? ORDER BY c.debut",
                rs -> new CreneauLibre(rs.getLong(1), Sql.dateHeure(rs, "debut"), Sql.dateHeure(rs, "fin"), rs.getString(4)),
                medecinId, des, jusqua);
    }

    // --- Réservation ------------------------------------------------------------------------------

    public record DossierPatient(long dossierId, String prenom, String statut) {
    }

    /** Verrou sur le dossier : sérialise les réservations d'un même patient (quotas, chevauchements). */
    public Optional<DossierPatient> dossierPourMiseAJour(long patientId) {
        return sql.un("SELECT d.id, p.prenom, d.statut FROM dossier_patient d JOIN patient p ON p.id = d.patient_id "
                        + "WHERE d.patient_id = ? FOR UPDATE",
                rs -> new DossierPatient(rs.getLong(1), rs.getString(2), rs.getString(3)), patientId);
    }

    public record CreneauReservable(long id, long medecinId, LocalDateTime debut, LocalDateTime fin, String statut,
                                    boolean medecinActif) {
    }

    public Optional<CreneauReservable> creneauPourMiseAJour(long creneauId) {
        return sql.un("SELECT c.id, c.medecin_id, c.debut, c.fin, c.statut, m.actif FROM creneau c "
                        + "JOIN medecin m ON m.id = c.medecin_id WHERE c.id = ? FOR UPDATE",
                rs -> new CreneauReservable(rs.getLong(1), rs.getLong(2), Sql.dateHeure(rs, "debut"),
                        Sql.dateHeure(rs, "fin"), rs.getString(5), rs.getBoolean(6)), creneauId);
    }

    public record RdvActif(long id, long medecinId, LocalDateTime debut, LocalDateTime fin) {
    }

    /** Rendez-vous à venir qui comptent dans les quotas (CONFIRME ou ARRIVE, pas encore terminés). */
    public List<RdvActif> actifsAVenir(long dossierId, LocalDateTime maintenant) {
        return sql.liste("SELECT id, medecin_id, debut, fin FROM rendez_vous WHERE dossier_id = ? "
                        + "AND statut IN ('CONFIRME', 'ARRIVE') AND fin > ?",
                rs -> new RdvActif(rs.getLong(1), rs.getLong(2), Sql.dateHeure(rs, "debut"), Sql.dateHeure(rs, "fin")),
                dossierId, maintenant);
    }

    /** Rendez-vous annulé par l'hôpital encore prioritaire avec ce médecin (et pas encore remplacé). */
    public Optional<Long> aReprogrammer(long dossierId, long medecinId, LocalDateTime maintenant) {
        return sql.un("SELECT r.id FROM rendez_vous r WHERE r.dossier_id = ? AND r.medecin_id = ? "
                        + "AND r.statut = 'A_REPROGRAMMER' AND r.prioritaire_jusqua >= ? "
                        + "AND NOT EXISTS (SELECT 1 FROM rendez_vous n WHERE n.remplace_rdv_id = r.id) ORDER BY r.debut LIMIT 1",
                rs -> rs.getLong(1), dossierId, medecinId, maintenant);
    }

    public boolean aDejaConsulte(long dossierId, long medecinId) {
        return sql.compter("SELECT COUNT(*) FROM rendez_vous WHERE dossier_id = ? AND medecin_id = ? AND statut = 'TERMINE'",
                dossierId, medecinId) > 0;
    }

    /** Passage LIBRE → RÉSERVÉ conditionnel : faux si quelqu'un a réservé entre-temps. */
    public boolean occuperCreneau(long creneauId) {
        return sql.modifier("UPDATE creneau SET statut = 'RESERVE' WHERE id = ? AND statut = 'LIBRE'", creneauId) == 1;
    }

    public boolean libererCreneau(long creneauId) {
        return sql.modifier("UPDATE creneau SET statut = 'LIBRE', motif_blocage = NULL WHERE id = ? AND statut = 'RESERVE'",
                creneauId) == 1;
    }

    public boolean referenceExiste(String reference) {
        return sql.compter("SELECT COUNT(*) FROM rendez_vous WHERE reference = ?", reference) > 0;
    }

    public long creer(String reference, long dossierId, CreneauReservable c, Type type, String origine, String motif,
                      Long remplace, Long consultationOrigine, long creePar, LocalDateTime maintenant) {
        return sql.inserer("INSERT INTO rendez_vous (reference, dossier_id, medecin_id, creneau_id, creneau_actif_id, debut, fin, "
                        + "type, origine, statut, motif_patient, remplace_rdv_id, consultation_origine_id, cree_par, cree_le) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 'CONFIRME', ?, ?, ?, ?, ?)",
                reference, dossierId, c.medecinId(), c.id(), c.id(), c.debut(), c.fin(), type, origine, motif, remplace,
                consultationOrigine, creePar, maintenant);
    }

    public Optional<Long> patientDuRendezVous(long rdvId) {
        return sql.un("SELECT d.patient_id FROM rendez_vous r JOIN dossier_patient d ON d.id = r.dossier_id WHERE r.id = ?",
                rs -> rs.getLong(1), rdvId);
    }

    public record RdvModifiable(long id, long dossierId, long creneauId, long medecinId, LocalDateTime debut,
                                Statut statut) {
    }

    public Optional<RdvModifiable> pourMiseAJour(long rdvId) {
        return sql.un("SELECT id, dossier_id, creneau_id, medecin_id, debut, statut FROM rendez_vous WHERE id = ? FOR UPDATE",
                rs -> new RdvModifiable(rs.getLong(1), rs.getLong(2), rs.getLong(3), rs.getLong(4),
                        Sql.dateHeure(rs, "debut"), Statut.valueOf(rs.getString("statut"))), rdvId);
    }

    /** Annulation / report : libère le créneau du rendez-vous (creneau_actif_id = NULL, cf. CHECK). */
    public boolean terminerSansConsultation(long rdvId, Statut nouveau, String motif, long parCompte, LocalDateTime maintenant) {
        return sql.modifier("UPDATE rendez_vous SET statut = ?, creneau_actif_id = NULL, annule_le = ?, annule_par = ?, "
                        + "motif_annulation = ? WHERE id = ? AND statut = 'CONFIRME'",
                nouveau, maintenant, parCompte, motif, rdvId) == 1;
    }

    // --- Rappels et absences ----------------------------------------------------------------------

    /** Qui prévenir d'un rendez-vous, et comment (préférence enregistrée par l'accueil sur la fiche patient). */
    public record Destinataire(long rendezVousId, String prenom, String email, String telephone,
                               PreferenceContact preference) {
    }

    /** Colonnes du destinataire, à sélectionner après une jointure sur {@code patient p}. */
    public static final String COLONNES_DESTINATAIRE = "p.prenom, p.email, p.telephone, p.preference_contact";

    private static Destinataire destinataire(ResultSet rs) throws SQLException {
        return new Destinataire(rs.getLong(1), rs.getString("prenom"), rs.getString("email"), rs.getString("telephone"),
                PreferenceContact.valueOf(rs.getString("preference_contact")));
    }

    /**
     * Rendez-vous confirmés commençant dans les {@code heures} prochaines heures ET réservés avant l'ouverture de
     * cette fenêtre (inutile de rappeler un rendez-vous pris il y a dix minutes).
     */
    public List<Destinataire> aRappeler(LocalDateTime maintenant, int heures) {
        return sql.liste("SELECT r.id, " + COLONNES_DESTINATAIRE + " FROM rendez_vous r "
                        + "JOIN dossier_patient d ON d.id = r.dossier_id JOIN patient p ON p.id = d.patient_id "
                        + "WHERE r.statut = 'CONFIRME' AND r.debut > ? AND r.debut <= ? "
                        + "AND r.cree_le <= DATE_SUB(r.debut, INTERVAL ? HOUR)",
                RendezVousRepository::destinataire, maintenant, maintenant.plusHours(heures), heures);
    }

    /** Qui prévenir pour un rendez-vous donné. */
    public Destinataire destinataire(long rdvId) {
        return sql.un("SELECT r.id, " + COLONNES_DESTINATAIRE + " FROM rendez_vous r "
                        + "JOIN dossier_patient d ON d.id = r.dossier_id JOIN patient p ON p.id = d.patient_id "
                        + "WHERE r.id = ?",
                RendezVousRepository::destinataire, rdvId).orElseThrow();
    }

    public boolean estConfirme(long rdvId) {
        return sql.compter("SELECT COUNT(*) FROM rendez_vous WHERE id = ? AND statut = 'CONFIRME'", rdvId) > 0;
    }

    /** R-RDV-7 : un rendez-vous confirmé dont la journée est passée sans arrivée du patient devient ABSENT. */
    public int marquerAbsences(LocalDateTime debutDuJour) {
        return sql.modifier("UPDATE rendez_vous SET statut = 'ABSENT' WHERE statut = 'CONFIRME' AND fin < ?", debutDuJour);
    }

    // --- Suivis à programmer par l'accueil -----------------------------------------------------------

    public void creerSuiviAProgrammer(long consultationId, long dossierId, long medecinId, java.time.LocalDate aPartirDu,
                                      LocalDateTime maintenant) {
        sql.inserer("INSERT INTO suivi_a_programmer (consultation_id, dossier_id, medecin_id, a_partir_du, cree_le) "
                + "VALUES (?, ?, ?, ?, ?)", consultationId, dossierId, medecinId, aPartirDu, maintenant);
    }

    /** Suivi demandé par un médecin, que l'accueil doit transformer en rendez-vous. */
    public record SuiviAProgrammer(long id, long patientId, String patient, String numeroDossier, String telephone,
                                   long medecinId, String medecin, String specialite, String lieu,
                                   java.time.LocalDate aPartirDu, LocalDateTime demandeLe) {
    }

    public List<SuiviAProgrammer> suivisAProgrammer() {
        return sql.liste("SELECT s.id, p.id AS patient_id, CONCAT(p.prenom, ' ', p.nom) AS patient, d.numero_dossier, p.telephone, "
                        + "m.id AS medecin_id, CONCAT(m.titre, ' ', m.prenom, ' ', m.nom) AS medecin, sp.libelle, sv.nom AS lieu, "
                        + "s.a_partir_du, s.cree_le FROM suivi_a_programmer s "
                        + "JOIN dossier_patient d ON d.id = s.dossier_id JOIN patient p ON p.id = d.patient_id "
                        + "JOIN medecin m ON m.id = s.medecin_id JOIN specialite sp ON sp.id = m.specialite_id "
                        + "JOIN service sv ON sv.id = m.service_id "
                        + "WHERE s.rendez_vous_id IS NULL AND d.statut <> 'FUSIONNE' ORDER BY s.a_partir_du, s.id",
                rs -> new SuiviAProgrammer(rs.getLong("id"), rs.getLong("patient_id"), rs.getString("patient"),
                        rs.getString("numero_dossier"), rs.getString("telephone"), rs.getLong("medecin_id"),
                        rs.getString("medecin"), rs.getString("libelle"), rs.getString("lieu"), Sql.date(rs, "a_partir_du"),
                        Sql.dateHeure(rs, "cree_le")));
    }

    public long consultationDuSuivi(long suiviId) {
        return sql.compter("SELECT consultation_id FROM suivi_a_programmer WHERE id = ?", suiviId);
    }

    /**
     * Un rendez-vous vient d'être pris avec ce médecin : s'il répond à un suivi à programmer, il devient le rendez-vous
     * de suivi de la consultation d'origine. @return vrai si un suivi a été programmé
     */
    public boolean rattacherSuivi(long dossierId, long medecinId, long rendezVousId, LocalDateTime maintenant) {
        Optional<long[]> suivi = sql.un("SELECT id, consultation_id FROM suivi_a_programmer WHERE dossier_id = ? "
                        + "AND medecin_id = ? AND rendez_vous_id IS NULL ORDER BY a_partir_du LIMIT 1 FOR UPDATE",
                rs -> new long[]{rs.getLong(1), rs.getLong(2)}, dossierId, medecinId);
        suivi.ifPresent(s -> {
            sql.modifier("UPDATE suivi_a_programmer SET rendez_vous_id = ?, programme_le = ? WHERE id = ?",
                    rendezVousId, maintenant, s[0]);
            sql.modifier("UPDATE rendez_vous SET type = 'SUIVI', consultation_origine_id = ? WHERE id = ?", s[1], rendezVousId);
        });
        return suivi.isPresent();
    }

    // --- Journée de l'accueil ----------------------------------------------------------------------

    /** Un rendez-vous de la journée, vu du guichet : qui arrive, chez quel médecin, où en est-il. */
    public record RdvDuJour(long id, String reference, LocalDateTime debut, Statut statut, long patientId,
                            String patient, String numeroDossier, String telephone, String medecin, String lieu) {
    }

    public List<RdvDuJour> journee(LocalDateTime du, LocalDateTime au) {
        return sql.liste("SELECT r.id, r.reference, r.debut, r.statut, p.id AS patient_id, CONCAT(p.prenom, ' ', p.nom) AS patient, "
                        + "d.numero_dossier, p.telephone, CONCAT(m.titre, ' ', m.prenom, ' ', m.nom) AS medecin, sv.nom AS lieu "
                        + "FROM rendez_vous r JOIN dossier_patient d ON d.id = r.dossier_id JOIN patient p ON p.id = d.patient_id "
                        + "JOIN medecin m ON m.id = r.medecin_id JOIN creneau c ON c.id = r.creneau_id "
                        + "JOIN service sv ON sv.id = c.service_id "
                        + "WHERE r.debut >= ? AND r.debut < ? AND r.statut IN ('CONFIRME', 'ARRIVE', 'EN_CONSULTATION', 'TERMINE', 'ABSENT') "
                        + "ORDER BY r.debut, medecin",
                rs -> new RdvDuJour(rs.getLong("id"), rs.getString("reference"), Sql.dateHeure(rs, "debut"),
                        Statut.valueOf(rs.getString("statut")), rs.getLong("patient_id"), rs.getString("patient"),
                        rs.getString("numero_dossier"), rs.getString("telephone"), rs.getString("medecin"), rs.getString("lieu")),
                du, au);
    }

    /** Le patient s'est présenté au guichet (seulement pour un rendez-vous confirmé du jour même). */
    public boolean marquerArrivee(long rdvId, LocalDateTime maintenant) {
        return sql.modifier("UPDATE rendez_vous SET statut = 'ARRIVE', arrive_le = ? WHERE id = ? AND statut = 'CONFIRME' "
                + "AND DATE(debut) = DATE(?)", maintenant, rdvId, maintenant) == 1;
    }

    // --- Lecture patient --------------------------------------------------------------------------

    private static final String VUE = "SELECT r.id, r.reference, r.debut, r.fin, r.statut, r.type, r.medecin_id, "
            + "CONCAT(m.titre, ' ', m.prenom, ' ', m.nom) AS medecin, sp.libelle AS specialite, sv.nom AS lieu, "
            + "sv.localisation, e.nom AS etablissement, r.motif_patient, r.prioritaire_jusqua, sp.sensible "
            + "FROM rendez_vous r JOIN medecin m ON m.id = r.medecin_id JOIN specialite sp ON sp.id = m.specialite_id "
            + "JOIN creneau c ON c.id = r.creneau_id JOIN service sv ON sv.id = c.service_id "
            + "JOIN etablissement e ON e.id = sv.etablissement_id ";

    public record VueBrute(Vue vue, boolean specialiteSensible) {
    }

    public Optional<VueBrute> vue(long rdvId) {
        return sql.un(VUE + "WHERE r.id = ?", RendezVousRepository::lireVue, rdvId);
    }

    public List<VueBrute> duDossier(long dossierId) {
        return sql.liste(VUE + "WHERE r.dossier_id = ? ORDER BY r.debut DESC", RendezVousRepository::lireVue, dossierId);
    }

    private static VueBrute lireVue(ResultSet rs) throws SQLException {
        return new VueBrute(new Vue(rs.getLong("id"), rs.getString("reference"), Sql.dateHeure(rs, "debut"),
                Sql.dateHeure(rs, "fin"), Statut.valueOf(rs.getString("statut")), Type.valueOf(rs.getString("type")),
                rs.getLong("medecin_id"), rs.getString("medecin"), rs.getString("specialite"), rs.getString("lieu"),
                rs.getString("localisation"), rs.getString("etablissement"), rs.getString("motif_patient"),
                Sql.dateHeure(rs, "prioritaire_jusqua"), false), rs.getBoolean("sensible"));
    }
}
