package sn.sunusante.ui.accueil;

import javafx.fxml.FXML;
import javafx.scene.control.ToggleButton;
import sn.sunusante.Contexte;
import sn.sunusante.domain.RendezVous.MedecinOffre;
import sn.sunusante.domain.RendezVous.Vue;
import sn.sunusante.security.Session;
import sn.sunusante.service.PatientService.Fiche;
import sn.sunusante.ui.CadreEspace;
import sn.sunusante.ui.DialoguesFx;
import sn.sunusante.ui.TachesFx;
import sn.sunusante.ui.mvc.Navigation;
import sn.sunusante.ui.mvc.Taches;

/**
 * Contrôleur de l'espace Accueil (menu en FXML : EspaceAccueil.fxml). Chaque entrée crée le contrôleur de la page,
 * en lui donnant son Modèle (les services du {@link Contexte}) ; le contrôleur charge alors sa Vue FXML.
 * Les pages demandent un changement de page par {@link NavigationAccueil}.
 */
public final class EspaceAccueilController extends CadreEspace implements NavigationAccueil {

    @FXML
    ToggleButton entreeJournee, entreePatients, entreeNouveau, entreeSuivis, entreeAppels;

    private final Contexte ctx;
    private final Taches taches = TachesFx.INSTANCE;

    public EspaceAccueilController(Contexte ctx, Navigation navigation, Session session) {
        super(navigation, session);
        this.ctx = ctx;
        chargerCadre("EspaceAccueil.fxml");
        journee();
    }

    @FXML
    @Override
    public void journee() {
        selectionner(entreeJournee);
        afficher(new JourneeController(ctx.reservation, this, taches, ctx.horloge).racine());
    }

    @FXML
    @Override
    public void patients() {
        selectionner(entreePatients);
        afficher(new PatientsController(ctx.patientsAccueil, this, taches).racine());
    }

    @FXML
    @Override
    public void nouveauPatient() {
        selectionner(entreeNouveau);
        afficher(new NouveauPatientController(ctx.patientsAccueil, this, taches).racine());
    }

    @FXML
    @Override
    public void suivis() {
        selectionner(entreeSuivis);
        afficher(new SuivisController(ctx.reservation, ctx.patientsAccueil, this, taches, ctx.horloge).racine());
    }

    @FXML
    @Override
    public void appels() {
        selectionner(entreeAppels);
        afficher(new AppelsController(ctx.appels, this, taches).racine());
    }

    @Override
    public void fiche(long patientId, String message) {
        selectionner(entreePatients);
        afficher(new FichePatientController(patientId, message, ctx.patientsAccueil, ctx.reservation, this, taches,
                DialoguesFx.INSTANCE, ctx.horloge).racine());
    }

    @Override
    public void prendreRendezVous(Fiche fiche, Vue aReporter, MedecinOffre medecinImpose) {
        afficher(new PrendreRdvController(fiche, aReporter, medecinImpose, ctx.reservation, this, taches).racine());
    }
}
