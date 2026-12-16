package sn.sunusante.ui.medecin;

import javafx.fxml.FXML;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.layout.VBox;
import sn.sunusante.service.ConsultationService;
import sn.sunusante.ui.composants.Bandeau;
import sn.sunusante.ui.mvc.ControleurFx;
import sn.sunusante.ui.mvc.MessagesErreur;
import sn.sunusante.ui.mvc.Taches;

import java.time.Clock;

/**
 * Contrôleur « Dossier d'un patient » (depuis « Mes patients ») : il intègre le composant
 * {@link DossierMedicalController}, avec l'ouverture des consultations précédentes. Vue : DossierPatient.fxml.
 */
public final class DossierPatientController extends ControleurFx implements DossierMedicalController.Hote {

    @FXML
    Bandeau bandeau;
    @FXML
    ProgressIndicator chargement;
    @FXML
    VBox contenu, emplacementBandeauPatient, emplacementDossier;

    private final long dossierId;
    private final ConsultationService consultations;
    private final NavigationMedecin navigation;
    private final Taches taches;
    private final DossierMedicalController dossier;

    public DossierPatientController(long dossierId, ConsultationService consultations, NavigationMedecin navigation,
                                    Taches taches, Clock horloge) {
        this.dossierId = dossierId;
        this.consultations = consultations;
        this.navigation = navigation;
        this.taches = taches;
        this.dossier = new DossierMedicalController(consultations, taches, horloge, this,
                consultationId -> navigation.consultation(consultationId, dossierId));
        charger("DossierPatient.fxml");
        emplacementBandeauPatient.getChildren().add(dossier.bandeau());
        emplacementDossier.getChildren().add(dossier.racine());
        recharger();
    }

    @Override
    public void recharger() {
        taches.executer(() -> consultations.dossier(dossierId), d -> {
            dossier.afficher(d);
            chargement.setVisible(false);
            chargement.setManaged(false);
            contenu.setVisible(true);
            contenu.setManaged(true);
        }, e -> erreur(MessagesErreur.message(e)));
    }

    @FXML
    void retour() {
        navigation.mesPatients();
    }

    @Override
    public void succes(String message) {
        bandeau.succes(message);
    }

    @Override
    public void erreur(String message) {
        chargement.setVisible(false);
        chargement.setManaged(false);
        bandeau.erreur(message);
    }
}
