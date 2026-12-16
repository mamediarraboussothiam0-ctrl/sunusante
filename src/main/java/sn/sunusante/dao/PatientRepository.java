package sn.sunusante.dao;

import sn.sunusante.util.Sql;
import sn.sunusante.model.Enumerations.CouvertureType;
import sn.sunusante.model.Enumerations.PrecisionNaissance;
import sn.sunusante.model.Enumerations.PreferenceContact;
import sn.sunusante.model.Enumerations.Sexe;
import sn.sunusante.model.Noms;
import sn.sunusante.model.Patient;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Identité administrative des patients. Aucune colonne médicale ici. */
public final class PatientRepository {

    private static final String COLONNES = "id, nom, prenom, date_naissance, precision_naissance, sexe, "
            + "telephone, email, preference_contact, adresse, commune, nin, contact_urgence_nom, contact_urgence_tel, contact_urgence_lien, "
            + "couverture_type, couverture_organisme, couverture_numero";

    private final Sql sql;

    public PatientRepository(Sql sql) {
        this.sql = sql;
    }

    public long creer(Patient p) {
        return sql.inserer("INSERT INTO patient (nom, prenom, nom_normalise, prenom_normalise, date_naissance, "
                        + "precision_naissance, sexe, telephone, email, preference_contact, adresse, commune, nin, contact_urgence_nom, "
                        + "contact_urgence_tel, contact_urgence_lien, couverture_type, couverture_organisme, couverture_numero) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                p.nom(), p.prenom(), Noms.normaliser(p.nom()), Noms.normaliser(p.prenom()),
                p.dateNaissance(), p.precisionNaissance(), p.sexe(), p.telephone(), p.email(), p.preferenceContact(), p.adresse(),
                p.commune(), p.nin(), p.contactUrgenceNom(), p.contactUrgenceTel(), p.contactUrgenceLien(),
                p.couvertureType(), p.couvertureOrganisme(), p.couvertureNumero());
    }

    public Optional<Patient> parId(long id) {
        return sql.un("SELECT " + COLONNES + " FROM patient WHERE id = ?", PatientRepository::lire, id);
    }

    /** Coordonnées et préférence de contact (l'identité, elle, ne change qu'avec l'administrateur). */
    public void modifierContact(long id, String telephone, String email, PreferenceContact preference, String adresse,
                                String commune) {
        sql.modifier("UPDATE patient SET telephone = ?, email = ?, preference_contact = ?, adresse = ?, commune = ? WHERE id = ?",
                telephone, email, preference, adresse, commune, id);
    }

    /** Ligne de résultat de la recherche du guichet. */
    public record Trouve(long patientId, String numeroDossier, String statutDossier, String prenom, String nom,
                         LocalDate dateNaissance, PrecisionNaissance precision, String telephone, String commune) {
    }

    /**
     * Recherche au guichet : numéro de dossier, téléphone (au moins 4 chiffres) ou nom/prénom (chaque mot doit
     * figurer dans le nom ou le prénom, sans tenir compte des accents ni des espaces). Dossiers fusionnés exclus.
     */
    public List<Trouve> rechercher(String saisie, int limite) {
        String q = saisie == null ? "" : saisie.strip();
        StringBuilder where = new StringBuilder("d.statut <> 'FUSIONNE'");
        List<Object> params = new java.util.ArrayList<>();
        String chiffres = q.replaceAll("\\D", "");
        if (q.toUpperCase().startsWith("SS-")) {
            where.append(" AND d.numero_dossier LIKE ?");
            params.add(q.toUpperCase() + "%");
        } else if (!chiffres.isEmpty() && chiffres.length() == q.replaceAll("[\\s+.-]", "").length()) {
            if (chiffres.length() < 4) {
                return List.of();
            }
            where.append(" AND p.telephone LIKE ?");
            params.add("%" + chiffres + "%");
        } else {
            String[] mots = q.split("\\s+");
            int utiles = 0;
            for (String mot : mots) {
                String m = Noms.normaliser(mot);
                if (m.length() >= 2) {
                    where.append(" AND (p.nom_normalise LIKE ? OR p.prenom_normalise LIKE ?)");
                    params.add("%" + m + "%");
                    params.add("%" + m + "%");
                    utiles++;
                }
            }
            if (utiles == 0) {
                return List.of();
            }
        }
        return sql.liste("SELECT p.id, d.numero_dossier, d.statut, p.prenom, p.nom, p.date_naissance, p.precision_naissance, "
                        + "p.telephone, p.commune FROM patient p JOIN dossier_patient d ON d.patient_id = p.id WHERE " + where
                        + " ORDER BY p.nom, p.prenom LIMIT " + limite,
                rs -> new Trouve(rs.getLong(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5),
                        Sql.date(rs, "date_naissance"), PrecisionNaissance.valueOf(rs.getString("precision_naissance")),
                        rs.getString("telephone"), rs.getString("commune")),
                params.toArray());
    }

    /** Tous les patients (dossiers fusionnés exclus), par nom puis prénom. */
    public List<Trouve> tous(int limite) {
        return sql.liste("SELECT p.id, d.numero_dossier, d.statut, p.prenom, p.nom, p.date_naissance, p.precision_naissance, "
                        + "p.telephone, p.commune FROM patient p JOIN dossier_patient d ON d.patient_id = p.id "
                        + "WHERE d.statut <> 'FUSIONNE' ORDER BY p.nom, p.prenom LIMIT " + limite,
                rs -> new Trouve(rs.getLong(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5),
                        Sql.date(rs, "date_naissance"), PrecisionNaissance.valueOf(rs.getString("precision_naissance")),
                        rs.getString("telephone"), rs.getString("commune")));
    }

    public boolean ninExiste(String nin) {
        return sql.compter("SELECT COUNT(*) FROM patient WHERE nin = ?", nin) > 0;
    }

    /**
     * Personnes de même nom et prénom normalisés nées à la même date — ou la même année si l'une des deux
     * dates est approximative (« né vers 1960 »). Utilisé pour la détection de doublons.
     */
    public List<Patient> homonymes(String nom, String prenom, LocalDate naissance, PrecisionNaissance precision) {
        return sql.liste("SELECT " + COLONNES + " FROM patient WHERE nom_normalise = ? AND prenom_normalise = ? "
                        + "AND (date_naissance = ? OR ((precision_naissance = 'ANNEE' OR ? = 'ANNEE') "
                        + "     AND YEAR(date_naissance) = ?))",
                PatientRepository::lire, Noms.normaliser(nom), Noms.normaliser(prenom), naissance,
                precision, naissance.getYear());
    }

    static Patient lire(ResultSet rs) throws SQLException {
        return new Patient(
                rs.getLong("id"),
                rs.getString("nom"),
                rs.getString("prenom"),
                Sql.date(rs, "date_naissance"),
                PrecisionNaissance.valueOf(rs.getString("precision_naissance")),
                Sexe.valueOf(rs.getString("sexe")),
                rs.getString("telephone"),
                rs.getString("email"),
                PreferenceContact.valueOf(rs.getString("preference_contact")),
                rs.getString("adresse"),
                rs.getString("commune"),
                rs.getString("nin"),
                rs.getString("contact_urgence_nom"),
                rs.getString("contact_urgence_tel"),
                rs.getString("contact_urgence_lien"),
                CouvertureType.valueOf(rs.getString("couverture_type")),
                rs.getString("couverture_organisme"),
                rs.getString("couverture_numero"));
    }
}
