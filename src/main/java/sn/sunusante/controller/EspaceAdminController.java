package sn.sunusante.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ToggleButton;
import sn.sunusante.Contexte;
import sn.sunusante.util.Session;

/** Contrôleur de EspaceAdmin.fxml : affiche la page d'administration choisie dans le menu. */
public final class EspaceAdminController extends EspaceBaseController {

    @FXML private ToggleButton entreeTableau;

    public EspaceAdminController(Contexte ctx, Navigateur nav, Session session) {
        super(ctx, nav, session);
    }

    @Override
    @FXML
    protected void initialize() {
        super.initialize();
        entreeTableau.setSelected(true);
        page("TableauDeBord");
    }

    @FXML
    private void allerTableau(ActionEvent e) {
        garderSelection(e);
        page("TableauDeBord");
    }

    @FXML
    private void allerMedecins(ActionEvent e) {
        garderSelection(e);
        afficherMedecins();
    }

    @FXML
    private void allerAgents(ActionEvent e) {
        garderSelection(e);
        page("Agents");
    }

    @FXML
    private void allerReferentiels(ActionEvent e) {
        garderSelection(e);
        page("SpecialitesServices");
    }

    @FXML
    private void allerComptes(ActionEvent e) {
        garderSelection(e);
        page("Comptes");
    }

    @FXML
    private void allerParametres(ActionEvent e) {
        garderSelection(e);
        page("Parametres");
    }

    @FXML
    private void allerAudit(ActionEvent e) {
        garderSelection(e);
        page("JournalAudit");
    }

    void afficherMedecins() {
        page("Medecins");
    }

    void afficherDoublons() {
        page("Doublons");
    }
}
