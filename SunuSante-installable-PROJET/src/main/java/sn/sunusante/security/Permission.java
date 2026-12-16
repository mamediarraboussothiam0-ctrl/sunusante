package sn.sunusante.security;

/** Permissions applicatives (table {@code permission}). Les permissions médicales ne vont jamais au rôle ADMIN. */
public enum Permission {
    PATIENT_GERER, APPELS_GERER,
    AGENDA_GERER, RDV_VOIR_MEDECIN, RDV_CREER_SUIVI, RDV_MARQUER_PRESENCE, RDV_RESERVER_POUR_AUTRUI,
    DOSSIER_ADMIN_LIRE, IDENTITE_VERIFIER, DOSSIER_FUSIONNER,
    DOSSIER_MEDICAL_LIRE(true), DOSSIER_MEDICAL_ECRIRE(true), CONSULTATION_ECRIRE(true),
    COMPTE_GERER, MEDECIN_GERER, REFERENTIEL_GERER, PARAMETRE_GERER, STATS_VOIR, AUDIT_VOIR;

    public final boolean donneeMedicale;

    Permission() {
        this(false);
    }

    Permission(boolean donneeMedicale) {
        this.donneeMedicale = donneeMedicale;
    }
}
