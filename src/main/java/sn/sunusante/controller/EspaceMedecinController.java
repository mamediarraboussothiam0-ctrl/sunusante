package sn.sunusante.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ToggleButton;
import sn.sunusante.Contexte;
import sn.sunusante.util.Session;

/** Contrôleur de EspaceMedecin.fxml : affiche la page choisie et enchaîne journée → consultation → dossier. */
public final class EspaceMedecinController extends EspaceBaseController {

    @FXML private ToggleButton entreeAujourdhui;

    public EspaceMedecinController(Contexte ctx, Navigateur nav, Session session) {
        super(ctx, nav, session);
    }

    @Override
    @FXML
    protected void initialize() {
        super.initialize();
        entreeAujourdhui.setSelected(true);
        afficherJournee();
    }

    // --- Menu -------------------------------------------------------------------------------------

    @FXML
    private void allerAujourdhui(ActionEvent e) {
        garderSelection(e);
        afficherJournee();
    }

    @FXML
    private void allerAgenda(ActionEvent e) {
        garderSelection(e);
        page("Agenda");
    }

    @FXML
    private void allerDisponibilites(ActionEvent e) {
        garderSelection(e);
        page("Disponibilites");
    }

    @FXML
    private void allerMesPatients(ActionEvent e) {
        garderSelection(e);
        afficherMesPatients();
    }

    // --- Navigation entre les pages du médecin ------------------------------------------------------

    void afficherJournee() {
        page("JourneeMedecin");
    }

    void afficherMesPatients() {
        page("MesPatients");
    }

    void ouvrirDossier(long dossierId) {
        DossierPatientController dossier = page("DossierPatient");
        dossier.ouvrir(dossierId);
    }

    /** Ouvre une consultation ; {@code retour} est exécuté en la quittant (journée ou dossier du patient). */
    void ouvrirConsultation(long consultationId, Runnable retour) {
        ConsultationController consultation = page("Consultation");
        consultation.ouvrir(consultationId, retour);
    }
}
