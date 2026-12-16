package sn.sunusante.ui.medecin;

/** Changements de page dans l'espace médecin, tels que les contrôleurs de page les demandent. */
public interface NavigationMedecin {

    void journee();

    void agenda();

    void disponibilites();

    void mesPatients();

    void dossier(long dossierId);

    /** @param dossierRetour dossier à rouvrir en quittant la consultation, ou null pour revenir à la journée */
    void consultation(long consultationId, Long dossierRetour);
}
