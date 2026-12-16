package sn.sunusante.repository;

import sn.sunusante.db.Sql;
import sn.sunusante.domain.Agenda.CaseAgenda;
import sn.sunusante.domain.Agenda.Indisponibilite;
import sn.sunusante.domain.Agenda.Intervalle;
import sn.sunusante.domain.Agenda.Lieu;
import sn.sunusante.domain.Agenda.Plage;
import sn.sunusante.domain.Agenda.StatutCreneau;
import sn.sunusante.domain.Agenda.TypeIndisponibilite;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import sn.sunusante.domain.Enumerations.PreferenceContact;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

/**
 * Accès aux plages, créneaux et indisponibilités. Les écritures doivent être précédées de
 * {@link #verrouillerMedecin(long)} dans la même transaction (sérialise les modifications d'un agenda).
 */
public final class AgendaRepository {

    private static final String PLAGE = "SELECT p.id, p.medecin_id, p.jour_semaine, p.heure_debut, p.heure_fin, "
            + "p.duree_creneau_min, p.valide_du, p.valide_au, p.active, s.id AS s_id, s.nom AS s_nom, "
            + "s.localisation AS s_loc, e.nom AS e_nom FROM plage_disponibilite p "
            + "JOIN service s ON s.id = p.service_id JOIN etablissement e ON e.id = s.etablissement_id ";

    private final Sql sql;

    public AgendaRepository(Sql sql) {
        this.sql = sql;
    }

    public void verrouillerMedecin(long medecinId) {
        sql.un("SELECT id FROM medecin WHERE id = ? FOR UPDATE", rs -> rs.getLong(1), medecinId);
    }

    public List<Long> medecinsActifs() {
        return sql.liste("SELECT id FROM medecin WHERE actif ORDER BY id", rs -> rs.getLong(1));
    }

    // --- Lieux ------------------------------------------------------------------------------------

    public List<Lieu> lieux() {
        return sql.liste("SELECT s.id, s.nom, s.localisation, e.nom FROM service s JOIN etablissement e "
                + "ON e.id = s.etablissement_id WHERE s.actif AND e.actif ORDER BY e.nom, s.nom", AgendaRepository::lieu);
    }

    public Optional<Lieu> lieuPrincipal(long medecinId) {
        return sql.un("SELECT s.id, s.nom, s.localisation, e.nom FROM medecin m JOIN service s ON s.id = m.service_id "
                + "JOIN etablissement e ON e.id = s.etablissement_id WHERE m.id = ?", AgendaRepository::lieu, medecinId);
    }

    public boolean lieuExiste(long serviceId) {
        return sql.compter("SELECT COUNT(*) FROM service WHERE id = ? AND actif", serviceId) > 0;
    }

    private static Lieu lieu(ResultSet rs) throws SQLException {
        return new Lieu(rs.getLong(1), rs.getString(2), rs.getString(3), rs.getString(4));
    }

    // --- Plages -----------------------------------------------------------------------------------

    public List<Plage> plages(long medecinId, boolean activesSeulement) {
        return sql.liste(PLAGE + "WHERE p.medecin_id = ? " + (activesSeulement ? "AND p.active " : "")
                + "ORDER BY p.active DESC, p.jour_semaine, p.heure_debut", AgendaRepository::plage, medecinId);
    }

    public Optional<Plage> plage(long id) {
        return sql.un(PLAGE + "WHERE p.id = ?", AgendaRepository::plage, id);
    }

    /** Plages actives du même jour dont les heures ET les périodes de validité se chevauchent. */
    public long plagesChevauchantes(long medecinId, DayOfWeek jour, LocalTime debut, LocalTime fin,
                                    LocalDate du, LocalDate au) {
        return sql.compter("SELECT COUNT(*) FROM plage_disponibilite WHERE medecin_id = ? AND active AND jour_semaine = ? "
                        + "AND heure_debut < ? AND heure_fin > ? AND (valide_au IS NULL OR valide_au >= ?) "
                        + "AND (? IS NULL OR valide_du <= ?)",
                medecinId, jour.getValue(), fin, debut, du, au, au);
    }

    public long creerPlage(long medecinId, long serviceId, DayOfWeek jour, LocalTime debut, LocalTime fin, int duree,
                           LocalDate du, LocalDate au) {
        return sql.inserer("INSERT INTO plage_disponibilite (medecin_id, service_id, jour_semaine, heure_debut, heure_fin, "
                + "duree_creneau_min, valide_du, valide_au) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                medecinId, serviceId, jour.getValue(), debut, fin, duree, du, au);
    }

    public void desactiverPlage(long id) {
        sql.modifier("UPDATE plage_disponibilite SET active = FALSE WHERE id = ?", id);
    }

    private static Plage plage(ResultSet rs) throws SQLException {
        return new Plage(rs.getLong("id"), rs.getLong("medecin_id"),
                new Lieu(rs.getLong("s_id"), rs.getString("s_nom"), rs.getString("s_loc"), rs.getString("e_nom")),
                DayOfWeek.of(rs.getInt("jour_semaine")), rs.getTime("heure_debut").toLocalTime(),
                rs.getTime("heure_fin").toLocalTime(), rs.getInt("duree_creneau_min"), Sql.date(rs, "valide_du"),
                Sql.date(rs, "valide_au"), rs.getBoolean("active"));
    }

    // --- Créneaux ---------------------------------------------------------------------------------

    /** Intervalles occupés (créneaux non supprimés) d'un médecin sur une période : base du contrôle de chevauchement. */
    public List<Intervalle> intervallesOccupes(long medecinId, LocalDateTime du, LocalDateTime au) {
        return sql.liste("SELECT debut, fin FROM creneau WHERE medecin_id = ? AND statut <> 'SUPPRIME' "
                        + "AND debut < ? AND fin > ? ORDER BY debut",
                rs -> new Intervalle(Sql.dateHeure(rs, "debut"), Sql.dateHeure(rs, "fin")), medecinId, au, du);
    }

    public long creerCreneau(long medecinId, long serviceId, Long plageId, LocalDateTime debut, LocalDateTime fin,
                             StatutCreneau statut, Long indisponibiliteId, String motif) {
        return sql.inserer("INSERT INTO creneau (medecin_id, service_id, plage_id, indisponibilite_id, debut, fin, "
                        + "debut_actif, statut, motif_blocage) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                medecinId, serviceId, plageId, indisponibiliteId, debut, fin, debut, statut, motif);
    }

    public record CreneauBrut(long id, long medecinId, Long plageId, LocalDateTime debut, LocalDateTime fin,
                              StatutCreneau statut, Long indisponibiliteId) {
    }

    public Optional<CreneauBrut> creneauPourMiseAJour(long id) {
        return sql.un("SELECT id, medecin_id, plage_id, debut, fin, statut, indisponibilite_id FROM creneau "
                + "WHERE id = ? FOR UPDATE", rs -> new CreneauBrut(rs.getLong(1), rs.getLong(2), Sql.entierLong(rs, "plage_id"),
                Sql.dateHeure(rs, "debut"), Sql.dateHeure(rs, "fin"), StatutCreneau.valueOf(rs.getString("statut")),
                Sql.entierLong(rs, "indisponibilite_id")), id);
    }

    /** Transition conditionnelle : ne modifie que si le statut attendu est toujours le bon. */
    public boolean changerStatut(long id, StatutCreneau attendu, StatutCreneau nouveau, String motif) {
        return sql.modifier("UPDATE creneau SET statut = ?, motif_blocage = ?, "
                        + "debut_actif = IF(? = 'SUPPRIME', NULL, debut) WHERE id = ? AND statut = ?",
                nouveau, motif, nouveau, id, attendu) == 1;
    }

    /** Retire les créneaux LIBRES futurs d'une plage (les créneaux réservés sont conservés, R-DIS-4). */
    public int supprimerLibresDeLaPlage(long plageId, LocalDateTime apres) {
        return sql.modifier("UPDATE creneau SET statut = 'SUPPRIME', debut_actif = NULL "
                + "WHERE plage_id = ? AND statut IN ('LIBRE', 'BLOQUE') AND debut > ?", plageId, apres);
    }

    public long reservesFutursDeLaPlage(long plageId, LocalDateTime apres) {
        return sql.compter("SELECT COUNT(*) FROM creneau WHERE plage_id = ? AND statut = 'RESERVE' AND debut > ?",
                plageId, apres);
    }

    public int bloquerLibres(long medecinId, LocalDateTime du, LocalDateTime au, long indisponibiliteId, String motif) {
        return sql.modifier("UPDATE creneau SET statut = 'BLOQUE', indisponibilite_id = ?, motif_blocage = ? "
                        + "WHERE medecin_id = ? AND statut = 'LIBRE' AND debut < ? AND fin > ?",
                indisponibiliteId, motif, medecinId, au, du);
    }

    public int bloquerCreneau(long creneauId, long indisponibiliteId, String motif) {
        return sql.modifier("UPDATE creneau SET statut = 'BLOQUE', indisponibilite_id = ?, motif_blocage = ? WHERE id = ?",
                indisponibiliteId, motif, creneauId);
    }

    public int liberer(long indisponibiliteId, LocalDateTime apres) {
        return sql.modifier("UPDATE creneau SET statut = 'LIBRE', indisponibilite_id = NULL, motif_blocage = NULL "
                + "WHERE indisponibilite_id = ? AND statut = 'BLOQUE' AND debut > ?", indisponibiliteId, apres);
    }

    public List<CaseAgenda> agenda(long medecinId, LocalDateTime du, LocalDateTime au) {
        return sql.liste("SELECT c.id, c.debut, c.fin, c.statut, c.motif_blocage, c.plage_id, s.nom AS lieu, "
                        + "r.id AS rdv_id, r.statut AS rdv_statut, CONCAT(p.prenom, ' ', p.nom) AS patient, d.numero_dossier "
                        + "FROM creneau c JOIN service s ON s.id = c.service_id "
                        + "LEFT JOIN rendez_vous r ON r.creneau_actif_id = c.id "
                        + "LEFT JOIN dossier_patient d ON d.id = r.dossier_id LEFT JOIN patient p ON p.id = d.patient_id "
                        + "WHERE c.medecin_id = ? AND c.statut <> 'SUPPRIME' AND c.debut >= ? AND c.debut < ? "
                        + "ORDER BY c.debut",
                rs -> new CaseAgenda(rs.getLong("id"), Sql.dateHeure(rs, "debut"), Sql.dateHeure(rs, "fin"),
                        StatutCreneau.valueOf(rs.getString("statut")), rs.getString("lieu"), rs.getString("motif_blocage"),
                        Sql.entierLong(rs, "plage_id") == null, Sql.entierLong(rs, "rdv_id"), rs.getString("patient"),
                        rs.getString("numero_dossier"), rs.getString("rdv_statut")),
                medecinId, du, au);
    }

    // --- Indisponibilités ----------------------------------------------------------------------

    public long creerIndisponibilite(long medecinId, LocalDateTime debut, LocalDateTime fin, TypeIndisponibilite type,
                                     String motif, long creePar, LocalDateTime maintenant) {
        return sql.inserer("INSERT INTO indisponibilite (medecin_id, debut, fin, type, motif, cree_par, cree_le) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)", medecinId, debut, fin, type, motif, creePar, maintenant);
    }

    public List<Indisponibilite> indisponibilitesAVenir(long medecinId, LocalDateTime maintenant) {
        return sql.liste("SELECT id, medecin_id, debut, fin, type, motif, annulee_le FROM indisponibilite "
                + "WHERE medecin_id = ? AND annulee_le IS NULL AND fin > ? ORDER BY debut", AgendaRepository::indispo,
                medecinId, maintenant);
    }

    /** Indisponibilités actives d'un médecin sur une période (pour ne pas générer de créneaux libres dedans). */
    public List<Indisponibilite> indisponibilitesActives(long medecinId, LocalDateTime du, LocalDateTime au) {
        return sql.liste("SELECT id, medecin_id, debut, fin, type, motif, annulee_le FROM indisponibilite "
                + "WHERE medecin_id = ? AND annulee_le IS NULL AND debut < ? AND fin > ?", AgendaRepository::indispo,
                medecinId, au, du);
    }

    public Optional<Indisponibilite> indisponibilite(long id) {
        return sql.un("SELECT id, medecin_id, debut, fin, type, motif, annulee_le FROM indisponibilite WHERE id = ?",
                AgendaRepository::indispo, id);
    }

    public void annulerIndisponibilite(long id, LocalDateTime quand) {
        sql.modifier("UPDATE indisponibilite SET annulee_le = ? WHERE id = ?", quand, id);
    }

    private static Indisponibilite indispo(ResultSet rs) throws SQLException {
        return new Indisponibilite(rs.getLong("id"), rs.getLong("medecin_id"), Sql.dateHeure(rs, "debut"),
                Sql.dateHeure(rs, "fin"), TypeIndisponibilite.valueOf(rs.getString("type")), rs.getString("motif"),
                Sql.dateHeure(rs, "annulee_le"));
    }

    // --- Rendez-vous touchés par une indisponibilité -------------------------------------------

    /** Ce qu'il faut pour prévenir le patient, sans rien de clinique. */
    public record RdvImpacte(long rendezVousId, long creneauId, LocalDateTime debut, String prenom, String email,
                             String telephone, PreferenceContact preference, String medecin, String specialite,
                             boolean specialiteSensible, String lieu) {
    }

    public List<RdvImpacte> rdvConfirmesSurPeriode(long medecinId, LocalDateTime du, LocalDateTime au, boolean verrouiller) {
        return sql.liste("SELECT r.id, r.creneau_id, r.debut, " + RendezVousRepository.COLONNES_DESTINATAIRE + ", "
                        + "CONCAT(m.titre, ' ', m.prenom, ' ', m.nom) AS medecin, sp.libelle, sp.sensible, "
                        + "CONCAT(s.nom, ', ', e.nom) AS lieu "
                        + "FROM rendez_vous r JOIN dossier_patient d ON d.id = r.dossier_id JOIN patient p ON p.id = d.patient_id "
                        + "JOIN medecin m ON m.id = r.medecin_id "
                        + "JOIN specialite sp ON sp.id = m.specialite_id JOIN creneau c ON c.id = r.creneau_id "
                        + "JOIN service s ON s.id = c.service_id JOIN etablissement e ON e.id = s.etablissement_id "
                        + "WHERE r.medecin_id = ? AND r.statut = 'CONFIRME' AND r.debut < ? AND r.fin > ? ORDER BY r.debut"
                        + (verrouiller ? " FOR UPDATE" : ""),
                rs -> new RdvImpacte(rs.getLong(1), rs.getLong(2), Sql.dateHeure(rs, "debut"), rs.getString("prenom"),
                        rs.getString("email"), rs.getString("telephone"),
                        sn.sunusante.domain.Enumerations.PreferenceContact.valueOf(rs.getString("preference_contact")),
                        rs.getString("medecin"), rs.getString("libelle"),
                        rs.getBoolean("sensible"), rs.getString("lieu")),
                medecinId, au, du);
    }

    public void marquerAReprogrammer(long rendezVousId, LocalDateTime prioritaireJusqua, long parCompte,
                                     LocalDateTime maintenant) {
        sql.modifier("UPDATE rendez_vous SET statut = 'A_REPROGRAMMER', creneau_actif_id = NULL, prioritaire_jusqua = ?, "
                        + "annule_le = ?, annule_par = ?, motif_annulation = 'Indisponibilité du médecin' WHERE id = ?",
                prioritaireJusqua, maintenant, parCompte, rendezVousId);
    }
}
