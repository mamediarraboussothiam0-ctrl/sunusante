package sn.sunusante.dao;

import sn.sunusante.util.Sql;
import sn.sunusante.model.Compte;
import sn.sunusante.model.Enumerations.Role;
import sn.sunusante.model.Enumerations.StatutCompte;
import sn.sunusante.util.Permission;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.Optional;
import java.util.Set;

public final class CompteRepository {

    private static final String COLONNES = "id, email, telephone, mot_de_passe_hash, role_id, statut, email_verifie_le, "
            + "tentatives_echouees, verrouille_jusqua, dernier_login_le";

    private final Sql sql;

    public CompteRepository(Sql sql) {
        this.sql = sql;
    }

    public long creer(String email, String telephone, String hash, Role role, StatutCompte statut) {
        return sql.inserer("INSERT INTO compte_utilisateur (email, telephone, mot_de_passe_hash, role_id, statut) "
                + "VALUES (?, ?, ?, ?, ?)", email, telephone, hash, role.id, statut);
    }

    public Optional<Compte> parEmail(String email) {
        return sql.un("SELECT " + COLONNES + " FROM compte_utilisateur WHERE email = ?", CompteRepository::lire, email);
    }

    public Optional<Compte> parId(long id) {
        return sql.un("SELECT " + COLONNES + " FROM compte_utilisateur WHERE id = ?", CompteRepository::lire, id);
    }

    /** Verrou de ligne : sérialise les tentatives de connexion concurrentes sur un même compte. */
    public Optional<Compte> parEmailPourMiseAJour(String email) {
        return sql.un("SELECT " + COLONNES + " FROM compte_utilisateur WHERE email = ? FOR UPDATE",
                CompteRepository::lire, email);
    }

    public boolean emailExiste(String email) {
        return sql.compter("SELECT COUNT(*) FROM compte_utilisateur WHERE email = ?", email) > 0;
    }

    public boolean emailExisteAilleurs(String email, long compteId) {
        return sql.compter("SELECT COUNT(*) FROM compte_utilisateur WHERE email = ? AND id <> ?", email, compteId) > 0;
    }

    public void modifierCoordonnees(long id, String email, String telephone) {
        sql.modifier("UPDATE compte_utilisateur SET email = ?, telephone = ? WHERE id = ?", email, telephone, id);
    }

    public void enregistrerEchec(long id, int tentatives, LocalDateTime verrouilleJusqua) {
        sql.modifier("UPDATE compte_utilisateur SET tentatives_echouees = ?, verrouille_jusqua = ? WHERE id = ?",
                tentatives, verrouilleJusqua, id);
    }

    public void enregistrerConnexion(long id, LocalDateTime quand) {
        sql.modifier("UPDATE compte_utilisateur SET tentatives_echouees = 0, verrouille_jusqua = NULL, "
                + "dernier_login_le = ? WHERE id = ?", quand, id);
    }

    public void activer(long id, LocalDateTime quand) {
        sql.modifier("UPDATE compte_utilisateur SET statut = 'ACTIF', email_verifie_le = ? "
                + "WHERE id = ? AND statut = 'EN_ATTENTE_VERIFICATION'", quand, id);
    }

    public void changerMotDePasse(long id, String hash) {
        sql.modifier("UPDATE compte_utilisateur SET mot_de_passe_hash = ?, tentatives_echouees = 0, "
                + "verrouille_jusqua = NULL WHERE id = ?", hash, id);
    }

    /** Compte à réactiver : plus de mot de passe, statut en attente (le titulaire choisira un nouveau mot de passe). */
    public void effacerMotDePasse(long id) {
        sql.modifier("UPDATE compte_utilisateur SET mot_de_passe_hash = NULL, statut = 'EN_ATTENTE_VERIFICATION', "
                + "tentatives_echouees = 0, verrouille_jusqua = NULL WHERE id = ?", id);
    }

    public Set<Permission> permissions(Role role) {
        Set<Permission> p = EnumSet.noneOf(Permission.class);
        sql.liste("SELECT permission_code FROM role_permission WHERE role_id = ?",
                rs -> rs.getString(1), role.id).forEach(code -> p.add(Permission.valueOf(code)));
        return p;
    }

    /** Profil associé au compte selon son rôle : (id du médecin / de l'agent ou administrateur, nom à afficher). */
    public record Profil(long id, String nomAffiche) {
    }

    public Optional<Profil> profil(long compteId, Role role) {
        String requete = switch (role) {
            case MEDECIN -> "SELECT id, CONCAT(titre, ' ', prenom, ' ', nom) FROM medecin WHERE compte_id = ? AND actif";
            case ADMIN, ACCUEIL -> "SELECT id, CONCAT(prenom, ' ', nom) FROM administrateur WHERE compte_id = ?";
        };
        return sql.un(requete, rs -> new Profil(rs.getLong(1), rs.getString(2)), compteId);
    }

    static Compte lire(ResultSet rs) throws SQLException {
        return new Compte(
                rs.getLong("id"),
                rs.getString("email"),
                rs.getString("telephone"),
                rs.getString("mot_de_passe_hash"),
                Role.depuisId(rs.getInt("role_id")),
                StatutCompte.valueOf(rs.getString("statut")),
                Sql.dateHeure(rs, "email_verifie_le"),
                rs.getInt("tentatives_echouees"),
                Sql.dateHeure(rs, "verrouille_jusqua"),
                Sql.dateHeure(rs, "dernier_login_le"));
    }
}
