package sn.sunusante.dao;

import sn.sunusante.util.Sql;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Requêtes de l'administration. AUCUNE colonne médicale n'est lue ici (consultation, antécédent, allergie,
 * prescription, motif du patient) : moindre privilège vérifiable par simple lecture de ce fichier.
 */
public final class AdminRepository {

    private final Sql sql;

    public AdminRepository(Sql sql) {
        this.sql = sql;
    }

    // --- Statistiques -----------------------------------------------------------------------------

    public long compter(String requete, Object... parametres) {
        return sql.compter(requete, parametres);
    }

    public record DelaiSpecialite(String specialite, long rendezVous, double delaiMoyenJours) {
    }

    /** Délai moyen entre la réservation et le rendez-vous, par spécialité (rendez-vous pris depuis {@code depuis}). */
    public List<DelaiSpecialite> delais(LocalDateTime depuis) {
        return sql.liste("SELECT sp.libelle, COUNT(*), AVG(TIMESTAMPDIFF(HOUR, r.cree_le, r.debut)) / 24 FROM rendez_vous r "
                        + "JOIN medecin m ON m.id = r.medecin_id JOIN specialite sp ON sp.id = m.specialite_id "
                        + "WHERE r.cree_le >= ? AND r.origine = 'ACCUEIL' GROUP BY sp.libelle ORDER BY 3 DESC",
                rs -> new DelaiSpecialite(rs.getString(1), rs.getLong(2), rs.getDouble(3)), depuis);
    }

    // --- Médecins ---------------------------------------------------------------------------------

    public record MedecinAdmin(long id, long compteId, String titre, String nom, String specialite, String service,
                               String email, String telephone, boolean actif, String statutCompte, long rdvAVenir) {
    }

    public List<MedecinAdmin> medecins(LocalDateTime maintenant) {
        return sql.liste("SELECT m.id, m.compte_id, m.titre, CONCAT(m.prenom, ' ', m.nom), sp.libelle, CONCAT(s.nom, ' — ', e.nom), "
                        + "c.email, c.telephone, m.actif, c.statut, "
                        + "(SELECT COUNT(*) FROM rendez_vous r WHERE r.medecin_id = m.id AND r.statut = 'CONFIRME' AND r.debut > ?) "
                        + "FROM medecin m JOIN compte_utilisateur c ON c.id = m.compte_id JOIN specialite sp ON sp.id = m.specialite_id "
                        + "JOIN service s ON s.id = m.service_id JOIN etablissement e ON e.id = s.etablissement_id ORDER BY m.nom, m.prenom",
                rs -> new MedecinAdmin(rs.getLong(1), rs.getLong(2), rs.getString(3), rs.getString(4), rs.getString(5),
                        rs.getString(6), rs.getString(7), rs.getString(8), rs.getBoolean(9), rs.getString(10), rs.getLong(11)),
                maintenant);
    }

    public long creerAdministrateur(long compteId, String nom, String prenom, String fonction) {
        return sql.inserer("INSERT INTO administrateur (compte_id, nom, prenom, fonction) VALUES (?, ?, ?, ?)",
                compteId, nom, prenom, fonction);
    }

    public long creerMedecin(long compteId, String titre, String nom, String prenom, String numeroOrdre, long specialiteId,
                             long serviceId, int duree) {
        return sql.inserer("INSERT INTO medecin (compte_id, titre, nom, prenom, numero_ordre, specialite_id, service_id, "
                        + "duree_consultation_min) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                compteId, titre, nom, prenom, numeroOrdre, specialiteId, serviceId, duree);
    }

    public boolean numeroOrdreExiste(String numero) {
        return sql.compter("SELECT COUNT(*) FROM medecin WHERE numero_ordre = ?", numero) > 0;
    }

    public void activerMedecin(long medecinId, boolean actif) {
        sql.modifier("UPDATE medecin SET actif = ? WHERE id = ?", actif, medecinId);
    }

    /** Ce qu'il faut pour pré-remplir le formulaire de modification ; jamaisConnecte autorise un nouveau mot de passe provisoire. */
    public record FicheMedecin(long id, long compteId, String titre, String prenom, String nom, String email, String telephone,
                               String numeroOrdre, long specialiteId, long serviceId, int duree, boolean jamaisConnecte) {
    }

    public Optional<FicheMedecin> ficheMedecin(long medecinId) {
        return sql.un("SELECT m.id, m.compte_id, m.titre, m.prenom, m.nom, c.email, c.telephone, m.numero_ordre, m.specialite_id, "
                        + "m.service_id, m.duree_consultation_min, c.dernier_login_le IS NULL "
                        + "FROM medecin m JOIN compte_utilisateur c ON c.id = m.compte_id WHERE m.id = ?",
                rs -> new FicheMedecin(rs.getLong(1), rs.getLong(2), rs.getString(3), rs.getString(4), rs.getString(5),
                        rs.getString(6), rs.getString(7), rs.getString(8), rs.getLong(9), rs.getLong(10), rs.getInt(11),
                        rs.getBoolean(12)), medecinId);
    }

    public boolean numeroOrdreExisteAilleurs(String numero, long medecinId) {
        return sql.compter("SELECT COUNT(*) FROM medecin WHERE numero_ordre = ? AND id <> ?", numero, medecinId) > 0;
    }

    public void modifierMedecin(long medecinId, String titre, String nom, String prenom, String numeroOrdre, long specialiteId,
                                long serviceId, int duree) {
        sql.modifier("UPDATE medecin SET titre = ?, nom = ?, prenom = ?, numero_ordre = ?, specialite_id = ?, service_id = ?, "
                + "duree_consultation_min = ? WHERE id = ?", titre, nom, prenom, numeroOrdre, specialiteId, serviceId, duree, medecinId);
    }

    // --- Agents d'accueil -------------------------------------------------------------------------

    public record FicheAgent(long compteId, String prenom, String nom, String email, String telephone, boolean jamaisConnecte) {
    }

    public Optional<FicheAgent> ficheAgent(long compteId) {
        return sql.un("SELECT c.id, a.prenom, a.nom, c.email, c.telephone, c.dernier_login_le IS NULL FROM compte_utilisateur c "
                        + "JOIN administrateur a ON a.compte_id = c.id JOIN role r ON r.id = c.role_id "
                        + "WHERE c.id = ? AND r.code = 'ACCUEIL'",
                rs -> new FicheAgent(rs.getLong(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5),
                        rs.getBoolean(6)), compteId);
    }

    public void modifierIdentiteAgent(long compteId, String nom, String prenom) {
        sql.modifier("UPDATE administrateur SET nom = ?, prenom = ? WHERE compte_id = ?", nom, prenom, compteId);
    }

    // --- Référentiels -----------------------------------------------------------------------------

    public record SpecialiteAdmin(long id, String code, String libelle, String description, boolean sensible, boolean active,
                                  long medecins) {
    }

    public List<SpecialiteAdmin> specialites() {
        return sql.liste("SELECT s.id, s.code, s.libelle, s.description, s.sensible, s.active, "
                        + "(SELECT COUNT(*) FROM medecin m WHERE m.specialite_id = s.id AND m.actif) FROM specialite s ORDER BY s.libelle",
                rs -> new SpecialiteAdmin(rs.getLong(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getBoolean(5),
                        rs.getBoolean(6), rs.getLong(7)));
    }

    public long creerSpecialite(String code, String libelle, String description, String motsCles, boolean sensible) {
        return sql.inserer("INSERT INTO specialite (code, libelle, description, mots_cles, sensible) VALUES (?, ?, ?, ?, ?)",
                code, libelle, description, motsCles, sensible);
    }

    public void modifierSpecialite(long id, boolean active, boolean sensible) {
        sql.modifier("UPDATE specialite SET active = ?, sensible = ? WHERE id = ?", active, sensible, id);
    }

    public record Etablissement(long id, String code, String nom, String ville) {
        @Override
        public String toString() {
            return nom + " (" + ville + ")";
        }
    }

    public List<Etablissement> etablissements() {
        return sql.liste("SELECT id, code, nom, ville FROM etablissement WHERE actif ORDER BY nom",
                rs -> new Etablissement(rs.getLong(1), rs.getString(2), rs.getString(3), rs.getString(4)));
    }

    public record ServiceAdmin(long id, String nom, String localisation, String etablissement, boolean actif) {
        @Override
        public String toString() {
            return nom + " — " + etablissement;
        }
    }

    public List<ServiceAdmin> services() {
        return sql.liste("SELECT s.id, s.nom, s.localisation, e.nom, s.actif FROM service s JOIN etablissement e "
                        + "ON e.id = s.etablissement_id ORDER BY e.nom, s.nom",
                rs -> new ServiceAdmin(rs.getLong(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getBoolean(5)));
    }

    public long creerService(long etablissementId, String nom, String localisation) {
        return sql.inserer("INSERT INTO service (etablissement_id, nom, localisation) VALUES (?, ?, ?)",
                etablissementId, nom, localisation);
    }

    // --- Comptes ----------------------------------------------------------------------------------

    public record CompteAdmin(long id, String email, String role, String statut, String nom, LocalDateTime dernierLogin,
                              LocalDateTime creeLe) {
    }

    public List<CompteAdmin> comptes(String filtre) {
        String f = filtre == null || filtre.isBlank() ? null : "%" + filtre.strip().toLowerCase() + "%";
        return sql.liste("SELECT c.id, c.email, r.code, c.statut, "
                        + "COALESCE(CONCAT(m.titre, ' ', m.prenom, ' ', m.nom), CONCAT(a.prenom, ' ', a.nom)), "
                        + "c.dernier_login_le, c.cree_le FROM compte_utilisateur c JOIN role r ON r.id = c.role_id "
                        + "LEFT JOIN medecin m ON m.compte_id = c.id LEFT JOIN administrateur a ON a.compte_id = c.id "
                        + "WHERE ? IS NULL OR LOWER(CONCAT(c.email, ' ', COALESCE(a.nom, ''), ' ', COALESCE(a.prenom, ''), ' ', "
                        + "COALESCE(m.nom, ''), ' ', COALESCE(m.prenom, ''))) LIKE ? ORDER BY c.cree_le DESC LIMIT 300",
                rs -> new CompteAdmin(rs.getLong(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5),
                        Sql.dateHeure(rs, "dernier_login_le"), Sql.dateHeure(rs, "cree_le")), f, f);
    }

    public boolean changerStatutCompte(long compteId, String attendu, String nouveau) {
        return sql.modifier("UPDATE compte_utilisateur SET statut = ? WHERE id = ? AND statut = ?", nouveau, compteId, attendu) == 1;
    }

    // --- Doublons ---------------------------------------------------------------------------------

    public record IdentiteDossier(long dossierId, String numero, String nom, String naissance, String telephone,
                                  String commune, String statut, long rendezVous) {
    }

    public record Doublon(long id, IdentiteDossier recent, IdentiteDossier existant, String critere, LocalDateTime creeLe) {
    }

    private static final String IDENTITE = "d.id, d.numero_dossier, CONCAT(p.prenom, ' ', p.nom), "
            + "IF(p.precision_naissance = 'ANNEE', CONCAT('vers ', YEAR(p.date_naissance)), DATE_FORMAT(p.date_naissance, '%d/%m/%Y')), "
            + "p.telephone, p.commune, d.statut, (SELECT COUNT(*) FROM rendez_vous r WHERE r.dossier_id = d.id)";

    public List<Doublon> doublonsATraiter() {
        return sql.liste("SELECT ds.id, ds.critere, ds.cree_le, ds.dossier_id, ds.dossier_similaire_id FROM doublon_suspect ds "
                        + "WHERE ds.statut = 'A_TRAITER' ORDER BY ds.cree_le",
                rs -> new Object[]{rs.getLong(1), rs.getString(2), Sql.dateHeure(rs, "cree_le"), rs.getLong(4), rs.getLong(5)})
                .stream().map(o -> new Doublon((long) o[0], identite((long) o[3]), identite((long) o[4]), (String) o[1],
                        (LocalDateTime) o[2])).toList();
    }

    private IdentiteDossier identite(long dossierId) {
        return sql.un("SELECT " + IDENTITE + " FROM dossier_patient d JOIN patient p ON p.id = d.patient_id WHERE d.id = ?",
                rs -> new IdentiteDossier(rs.getLong(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5),
                        rs.getString(6), rs.getString(7), rs.getLong(8)), dossierId).orElseThrow();
    }

    public record DoublonBrut(long id, long dossierId, long similaireId, String statut) {
    }

    public Optional<DoublonBrut> doublonPourMiseAJour(long id) {
        return sql.un("SELECT id, dossier_id, dossier_similaire_id, statut FROM doublon_suspect WHERE id = ? FOR UPDATE",
                rs -> new DoublonBrut(rs.getLong(1), rs.getLong(2), rs.getLong(3), rs.getString(4)), id);
    }

    public void traiterDoublon(long id, String statut, long parCompte, LocalDateTime quand) {
        sql.modifier("UPDATE doublon_suspect SET statut = ?, traite_par = ?, traite_le = ? WHERE id = ?", statut, parCompte, quand, id);
    }

    public long rendezVousDuDossier(long dossierId) {
        return sql.compter("SELECT COUNT(*) FROM rendez_vous WHERE dossier_id = ?", dossierId);
    }

    /** Fusion simple : le dossier récent (sans aucun rendez-vous) est marqué FUSIONNÉ vers le dossier conservé. */
    public void fusionner(long dossierRecent, long dossierConserve) {
        sql.modifier("UPDATE dossier_patient SET statut = 'FUSIONNE', fusionne_vers_id = ? WHERE id = ?", dossierConserve, dossierRecent);
    }

    // --- Paramètres -------------------------------------------------------------------------------

    public record Parametre(String cle, String valeur, String description, LocalDateTime modifieLe) {
    }

    public List<Parametre> parametres() {
        return sql.liste("SELECT cle, valeur, description, modifie_le FROM parametre ORDER BY cle",
                rs -> new Parametre(rs.getString(1), rs.getString(2), rs.getString(3), Sql.dateHeure(rs, "modifie_le")));
    }

    public boolean modifierParametre(String cle, String valeur, long parCompte) {
        return sql.modifier("UPDATE parametre SET valeur = ?, modifie_par = ? WHERE cle = ?", valeur, parCompte, cle) == 1;
    }

    // --- Audit ------------------------------------------------------------------------------------

    public record LigneAudit(LocalDateTime horodatage, String compte, String role, String action, String entite,
                             String entiteId, String resultat, String details, String poste) {
    }

    public List<LigneAudit> audit(LocalDateTime du, LocalDateTime au, String action, String compte, String resultat, int limite) {
        String a = action == null || action.isBlank() ? null : action.strip().toUpperCase();
        String c = compte == null || compte.isBlank() ? null : "%" + compte.strip().toLowerCase() + "%";
        return sql.liste("SELECT j.horodatage, cu.email, j.role_code, j.action, j.entite, j.entite_id, j.resultat, j.details, j.poste "
                        + "FROM journal_audit j LEFT JOIN compte_utilisateur cu ON cu.id = j.compte_id "
                        + "WHERE j.horodatage >= ? AND j.horodatage < ? AND (? IS NULL OR j.action = ?) "
                        + "AND (? IS NULL OR LOWER(cu.email) LIKE ?) AND (? IS NULL OR j.resultat = ?) "
                        + "ORDER BY j.horodatage DESC, j.id DESC LIMIT " + limite,
                rs -> new LigneAudit(Sql.dateHeure(rs, "horodatage"), rs.getString(2), rs.getString(3), rs.getString(4),
                        rs.getString(5), rs.getString(6), rs.getString(7), rs.getString(8), rs.getString(9)),
                du, au, a, a, c, c, resultat, resultat);
    }
}
