package sn.sunusante.ui.accueil;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.material2.Material2MZ;
import sn.sunusante.domain.Telephone;
import sn.sunusante.repository.NotificationRepository.AppelAFaire;
import sn.sunusante.service.AppelsService;
import sn.sunusante.ui.Composants;
import sn.sunusante.ui.composants.Bandeau;
import sn.sunusante.ui.mvc.ControleurFx;
import sn.sunusante.ui.mvc.MessagesErreur;
import sn.sunusante.ui.mvc.Taches;
import sn.sunusante.ui.mvc.Textes;

import java.util.List;

/**
 * Contrôleur « Appels à passer » : patients qui ont choisi d'être prévenus par téléphone. L'agent appelle puis note
 * « joint » ou « pas de réponse » (nouvel essai une heure plus tard). Vue : Appels.fxml.
 */
public final class AppelsController extends ControleurFx {

    @FXML
    Label consigne;
    @FXML
    Bandeau bandeau;
    @FXML
    VBox liste;

    private final AppelsService appels;
    private final NavigationAccueil navigation;
    private final Taches taches;

    public AppelsController(AppelsService appels, NavigationAccueil navigation, Taches taches) {
        this.appels = appels;
        this.navigation = navigation;
        this.taches = taches;
        charger("Appels.fxml");
        consigne.setText("Patients qui ont choisi d'être prévenus par téléphone : rappel du rendez-vous de demain, ou "
                + "rendez-vous annulé par l'hôpital. Appelez, puis notez le résultat. Sans réponse, l'appel revient dans la "
                + "liste une heure plus tard (" + AppelsService.ESSAIS_MAX + " essais au plus).");
        charger();
    }

    private void charger() {
        taches.executer(appels::aFaire, this::afficher, this::echec);
    }

    private void afficher(List<AppelAFaire> aFaire) {
        liste.getChildren().clear();
        if (aFaire.isEmpty()) {
            liste.getChildren().add(Composants.carte(Composants.texte("Aucun appel à passer pour le moment.")));
        }
        aFaire.forEach(a -> liste.getChildren().add(carte(a)));
    }

    private VBox carte(AppelAFaire a) {
        Label telephone = new Label(Telephone.formater(a.telephone()));
        telephone.getStyleClass().add("valeur-forte");
        VBox infos = new VBox(4, Composants.titreCarte(a.patient() + " · " + a.numeroDossier()), telephone,
                Composants.texte(a.motif()),
                Composants.discret("Rendez-vous du " + Textes.JOUR_LONG.format(a.debut()) + " à " + Textes.HEURE.format(a.debut())
                        + " · " + a.medecin() + " · réf. " + a.reference()
                        + (a.tentatives() > 0 ? " · déjà " + a.tentatives() + " essai(s) sans réponse" : "")));
        HBox.setHgrow(infos, Priority.ALWAYS);
        Button joint = Composants.primaire("Patient joint");
        joint.setDefaultButton(false);
        Button sansReponse = Composants.secondaire("Pas de réponse");
        Button fiche = Composants.lien("Ouvrir la fiche (déplacer, annuler)");
        joint.setOnAction(e -> noter(a, AppelsService.Resultat.JOINT, joint));
        sansReponse.setOnAction(e -> noter(a, AppelsService.Resultat.PAS_DE_REPONSE, sansReponse));
        fiche.setOnAction(e -> navigation.fiche(a.patientId(), null));
        VBox actions = new VBox(8, joint, sansReponse, fiche);
        actions.setMinWidth(230);
        actions.setAlignment(Pos.TOP_RIGHT);
        VBox carte = Composants.carte(new HBox(20, Composants.icone(Material2MZ.PHONE, 28), infos, actions));
        // Un rendez-vous annulé par l'hôpital se signale en couleur : c'est l'appel à passer en premier
        if ("RDV_A_REPROGRAMMER".equals(a.type())) {
            carte.getStyleClass().add("carte-alerte");
        }
        return carte;
    }

    private void noter(AppelAFaire a, AppelsService.Resultat resultat, Button bouton) {
        bouton.setDisable(true);
        taches.executer(() -> appels.noter(a.id(), a.tentatives(), resultat), this::charger, this::echec);
    }

    private void echec(Throwable e) {
        bandeau.erreur(MessagesErreur.message(e));
    }
}
