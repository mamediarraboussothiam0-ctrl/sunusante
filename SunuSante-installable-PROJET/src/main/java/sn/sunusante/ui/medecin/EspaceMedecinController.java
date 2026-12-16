package sn.sunusante.ui.medecin;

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
 * Contrôleur de l'espace médecin (menu en FXML : EspaceMedecin.fxml) : la journée d'abord, puis l'agenda, les
 * disponibilités et les patients. Chaque entrée crée le contrôleur de la page avec son Modèle (services du Contexte).
 */
public final class EspaceMedecinController extends CadreEspace implements NavigationMedecin {

    @FXML
    ToggleButton entreeJournee, entreeAgenda, entreeDisponibilites, entreePatients;

    private final Contexte ctx;
    private final Session session;
    private final Taches taches = TachesFx.INSTANCE;

    public EspaceMedecinController(Contexte ctx, Navigation navigation, Session session) {
        super(navigation, session);
        this.ctx = ctx;
        this.session = session;
        chargerCadre("EspaceMedecin.fxml");
        journee();
    }

    @FXML
    @Override
    public void journee() {
        selectionner(entreeJournee);
        afficher(new JourneeMedecinController(session.nomAffiche(), ctx.consultations, ctx.agenda, this, taches, ctx.horloge).racine());
    }

    @FXML
    @Override
    public void agenda() {
        selectionner(entreeAgenda);
        afficher(new AgendaController(ctx.agenda, taches, DialoguesFx.INSTANCE, ctx.horloge).racine());
    }

    @FXML
    @Override
    public void disponibilites() {
        selectionner(entreeDisponibilites);
        afficher(new DisponibilitesController(ctx.agenda, taches, DialoguesFx.INSTANCE, ctx.horloge).racine());
    }

    @FXML
    @Override
    public void mesPatients() {
        selectionner(entreePatients);
        afficher(new MesPatientsController(ctx.consultations, this, taches).racine());
    }

    @Override
    public void dossier(long dossierId) {
        selectionner(entreePatients);
        afficher(new DossierPatientController(dossierId, ctx.consultations, this, taches, ctx.horloge).racine());
    }

    @Override
    public void consultation(long consultationId, Long dossierRetour) {
        afficher(new ConsultationController(consultationId, dossierRetour, ctx.consultations, this, taches,
                DialoguesFx.INSTANCE, ctx.horloge).racine());
    }
}
