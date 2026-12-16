package sn.sunusante.ui.accueil;

import sn.sunusante.domain.RendezVous.MedecinOffre;
import sn.sunusante.domain.RendezVous.Vue;
import sn.sunusante.service.PatientService.Fiche;

/** Navigation factice de l'espace accueil : retient la dernière page demandée par un contrôleur. */
final class NavigationAccueilEspion implements NavigationAccueil {

    String page;
    long patientId;
    String message;
    MedecinOffre medecinImpose;

    @Override
    public void journee() {
        page = "journee";
    }

    @Override
    public void patients() {
        page = "patients";
    }

    @Override
    public void nouveauPatient() {
        page = "nouveauPatient";
    }

    @Override
    public void fiche(long patientId, String message) {
        page = "fiche";
        this.patientId = patientId;
        this.message = message;
    }

    @Override
    public void prendreRendezVous(Fiche fiche, Vue aReporter, MedecinOffre medecinImpose) {
        page = "prendreRendezVous";
        this.patientId = fiche.patient().id();
        this.medecinImpose = medecinImpose;
    }

    @Override
    public void suivis() {
        page = "suivis";
    }

    @Override
    public void appels() {
        page = "appels";
    }
}
