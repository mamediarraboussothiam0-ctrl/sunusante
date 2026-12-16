package sn.sunusante.domain;

/** Énumérations du domaine, alignées sur les ENUM MySQL du schéma. */
public final class Enumerations {

    private Enumerations() {
    }

    public enum Role {
        MEDECIN(2), ADMIN(3), ACCUEIL(4);

        public final int id;

        Role(int id) {
            this.id = id;
        }

        public static Role depuisId(int id) {
            for (Role r : values()) {
                if (r.id == id) {
                    return r;
                }
            }
            throw new IllegalArgumentException("Rôle inconnu : " + id);
        }
    }

    public enum StatutCompte { EN_ATTENTE_VERIFICATION, ACTIF, SUSPENDU, DESACTIVE }

    public enum Sexe {
        M("Masculin"), F("Féminin");

        public final String libelle;

        Sexe(String libelle) {
            this.libelle = libelle;
        }

        @Override
        public String toString() {
            return libelle;
        }
    }

    public enum PrecisionNaissance { JOUR, ANNEE }

    public enum CouvertureType {
        AUCUNE("Aucune"), IPM("IPM"), ASSURANCE("Assurance privée"), MUTUELLE("Mutuelle de santé"),
        CMU("Couverture maladie universelle"), SESAME("Plan Sésame"), AUTRE("Autre");

        public final String libelle;

        CouvertureType(String libelle) {
            this.libelle = libelle;
        }

        @Override
        public String toString() {
            return libelle;
        }
    }

    public enum StatutDossier { PROVISOIRE, VALIDE, FUSIONNE, ARCHIVE }

    public enum OrigineDossier { ACCUEIL, MEDECIN }

    /** Comment le patient (qui n'a pas de compte) est prévenu de ses rendez-vous. */
    public enum PreferenceContact {
        APPEL("Appel téléphonique de l'accueil"), SMS("SMS"), EMAIL("Email");

        public final String libelle;

        PreferenceContact(String libelle) {
            this.libelle = libelle;
        }

        @Override
        public String toString() {
            return libelle;
        }
    }

    /** APPEL : rappel à passer par téléphone par l'agent d'accueil (liste d'appels), jamais envoyé automatiquement. */
    public enum CanalNotification { EMAIL, SMS, APPEL }

    public enum StatutNotification { EN_ATTENTE, EN_COURS, ENVOYEE, ECHEC, ANNULEE }

    public enum ObjetCode { REINITIALISATION_MDP }

    public enum ResultatAudit { SUCCES, REFUS, ECHEC }
}
