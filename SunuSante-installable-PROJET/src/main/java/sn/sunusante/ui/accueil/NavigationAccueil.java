package sn.sunusante.ui.accueil;

import sn.sunusante.domain.RendezVous.MedecinOffre;
import sn.sunusante.domain.RendezVous.Vue;
import sn.sunusante.service.PatientService.Fiche;

/**
 * Changements de page dans l'espace de l'accueil, tels que les contrôleurs de page les demandent.
 * Implémentée par {@link EspaceAccueilController}, qui crée le contrôleur de chaque page.
 */
public interface NavigationAccueil {

    void journee();

    void patients();

    void nouveauPatient();

    /** Fiche d'un patient, avec un message de succès facultatif (null = aucun). */
    void fiche(long patientId, String message);

    /**
     * @param aReporter     rendez-vous à déplacer, ou null
     * @param medecinImpose médecin déjà choisi (déplacement, reprogrammation, suivi), ou null
     */
    void prendreRendezVous(Fiche fiche, Vue aReporter, MedecinOffre medecinImpose);

    void suivis();

    void appels();
}
