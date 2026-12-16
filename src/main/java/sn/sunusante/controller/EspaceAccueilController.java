package sn.sunusante.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ToggleButton;
import sn.sunusante.Contexte;
import sn.sunusante.dao.RendezVousRepository.SuiviAProgrammer;
import sn.sunusante.model.RendezVous.MedecinOffre;
import sn.sunusante.model.RendezVous.Vue;
import sn.sunusante.service.PatientService.Fiche;
import sn.sunusante.util.Session;

/**
 * Contrôleur de EspaceAccueil.fxml : le guichet de l'hôpital. Il affiche la page choisie dans le menu et sert
 * d'aiguillage entre les pages de l'accueil (fiche patient, prise de rendez-vous…).
 */
public final class EspaceAccueilController extends EspaceBaseController {

    @FXML private ToggleButton entreeJournee;
    @FXML private ToggleButton entreePatients;

    public EspaceAccueilController(Contexte ctx, Navigateur nav, Session session) {
        super(ctx, nav, session);
    }

    @Override
    @FXML
    protected void initialize() {
        super.initialize();
        entreeJournee.setSelected(true);
        afficherJournee();
    }

    // --- Menu -------------------------------------------------------------------------------------

    @FXML
    private void allerJournee(ActionEvent e) {
        garderSelection(e);
        afficherJournee();
    }

    @FXML
    private void allerPatients(ActionEvent e) {
        garderSelection(e);
        page("Patients");
    }

    @FXML
    private void allerSuivis(ActionEvent e) {
        garderSelection(e);
        page("SuivisAProgrammer");
    }

    @FXML
    private void allerAppels(ActionEvent e) {
        garderSelection(e);
        afficherAppels();
    }

    // --- Navigation entre les pages de l'accueil ----------------------------------------------------

    void afficherJournee() {
        page("RendezVousDuJour");
    }

    void afficherAppels() {
        page("AppelsAPasser");
    }

    void nouveauPatient() {
        entreePatients.setSelected(true);
        page("NouveauPatient");
    }

    void ouvrirFiche(long patientId, String message) {
        entreePatients.setSelected(true);
        FichePatientController fiche = page("FichePatient");
        fiche.ouvrir(patientId, message);
    }

    /**
     * @param aReporter rendez-vous à déplacer, ou null
     * @param medecinImpose médecin déjà choisi (déplacement, reprogrammation), ou null
     */
    void prendreRendezVous(Fiche fiche, Vue aReporter, MedecinOffre medecinImpose) {
        PrendreRendezVousController assistant = page("PrendreRendezVous");
        assistant.demarrer(fiche, aReporter, medecinImpose);
    }

    /** Ouvre la prise de rendez-vous directement chez le médecin qui a demandé le suivi. */
    void programmerSuivi(SuiviAProgrammer s, Bandeau bandeau) {
        Async.executer(null, () -> ctx.patientsAccueil.fiche(s.patientId()),
                fiche -> prendreRendezVous(fiche, null,
                        new MedecinOffre(s.medecinId(), s.medecin(), s.specialite(), null, s.lieu(), null)),
                e -> bandeau.erreur(Async.message(e)));
    }
}
