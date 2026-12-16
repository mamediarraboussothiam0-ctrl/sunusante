package sn.sunusante.ui.admin;

import javafx.fxml.FXML;
import javafx.scene.control.ToggleButton;
import sn.sunusante.Contexte;
import sn.sunusante.security.Session;
import sn.sunusante.ui.CadreEspace;
import sn.sunusante.ui.DialoguesFx;
import sn.sunusante.ui.TachesFx;
import sn.sunusante.ui.mvc.Navigation;
import sn.sunusante.ui.mvc.Taches;

/**
 * Contrôleur de l'espace administration (menu en FXML : EspaceAdmin.fxml) : gestion du système, sans aucun contenu
 * médical. Chaque entrée crée le contrôleur de la page avec son Modèle ({@link sn.sunusante.service.AdminService}).
 */
public final class EspaceAdminController extends CadreEspace {

    @FXML
    ToggleButton entreeTableau, entreeMedecins, entreeReferentiels, entreeComptes, entreeDoublons, entreeParametres, entreeAudit;

    private final Contexte ctx;
    private final Session session;
    private final Taches taches = TachesFx.INSTANCE;

    public EspaceAdminController(Contexte ctx, Navigation navigation, Session session) {
        super(navigation, session);
        this.ctx = ctx;
        this.session = session;
        chargerCadre("EspaceAdmin.fxml");
        tableauDeBord();
    }

    @FXML
    private void tableauDeBord() {
        selectionner(entreeTableau);
        afficher(new TableauBordController(ctx.admin, taches).racine());
    }

    @FXML
    private void medecins() {
        selectionner(entreeMedecins);
        afficher(new MedecinsController(ctx.admin, taches).racine());
    }

    @FXML
    private void referentiels() {
        selectionner(entreeReferentiels);
        afficher(new ReferentielsController(ctx.admin, taches).racine());
    }

    @FXML
    private void comptes() {
        selectionner(entreeComptes);
        afficher(new ComptesController(ctx.admin, taches, DialoguesFx.INSTANCE, session.compteId()).racine());
    }

    @FXML
    private void doublons() {
        selectionner(entreeDoublons);
        afficher(new DoublonsController(ctx.admin, taches, DialoguesFx.INSTANCE).racine());
    }

    @FXML
    private void parametres() {
        selectionner(entreeParametres);
        afficher(new ParametresController(ctx.admin, taches).racine());
    }

    @FXML
    private void audit() {
        selectionner(entreeAudit);
        afficher(new AuditController(ctx.admin, taches, ctx.horloge).racine());
    }
}
