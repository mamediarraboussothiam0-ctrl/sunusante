package sn.sunusante.controller;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.material2.Material2MZ;
import sn.sunusante.Contexte;
import sn.sunusante.dao.NotificationRepository.AppelAFaire;
import sn.sunusante.model.Telephone;
import sn.sunusante.service.AppelsService;

/** Contrôleur de AppelsAPasser.fxml : appeler, puis noter « joint » ou « pas de réponse ». */
public final class AppelsAPasserController {

    private final Contexte ctx;
    private final EspaceAccueilController espace;

    @FXML private Label explication;
    @FXML private Bandeau bandeau;
    @FXML private VBox liste;

    public AppelsAPasserController(Contexte ctx, EspaceAccueilController espace) {
        this.ctx = ctx;
        this.espace = espace;
    }

    @FXML
    private void initialize() {
        explication.setText("Patients qui ont choisi d'être prévenus par téléphone : rappel du rendez-vous de demain, "
                + "ou rendez-vous annulé par l'hôpital. Appelez, puis notez le résultat. Sans réponse, l'appel "
                + "revient dans la liste une heure plus tard (" + AppelsService.ESSAIS_MAX + " essais au plus).");
        Async.executer(null, ctx.appels::aFaire, appels -> {
            liste.getChildren().clear();
            if (appels.isEmpty()) {
                liste.getChildren().add(Composants.carte(Composants.texte("Aucun appel à passer pour le moment.")));
            }
            appels.forEach(a -> liste.getChildren().add(carteAppel(a)));
        }, e -> bandeau.erreur(Async.message(e)));
    }

    private Node carteAppel(AppelAFaire a) {
        Label telephone = new Label(Telephone.formater(a.telephone()));
        telephone.getStyleClass().add("valeur-forte");
        Label patient = new Label(a.patient() + " · " + a.numeroDossier());
        patient.getStyleClass().add("titre-carte");
        VBox infos = new VBox(4, patient, telephone, Composants.texte(a.motif()),
                Composants.discret("Rendez-vous du " + Formats.JOUR_LONG.format(a.debut()) + " à " + Formats.HEURE.format(a.debut())
                        + " · " + a.medecin() + " · réf. " + a.reference()
                        + (a.tentatives() > 0 ? " · déjà " + a.tentatives() + " essai(s) sans réponse" : "")));
        HBox.setHgrow(infos, Priority.ALWAYS);

        Button joint = Composants.primaire("Patient joint");
        joint.setDefaultButton(false);
        Button sansReponse = Composants.secondaire("Pas de réponse");
        Button fiche = Composants.lien("Ouvrir la fiche (déplacer, annuler)");
        fiche.setOnAction(e -> espace.ouvrirFiche(a.patientId(), null));
        joint.setOnAction(e -> noter(a, AppelsService.Resultat.JOINT, joint));
        sansReponse.setOnAction(e -> noter(a, AppelsService.Resultat.PAS_DE_REPONSE, sansReponse));
        VBox actions = new VBox(8, joint, sansReponse, fiche);
        actions.setMinWidth(230);
        actions.setAlignment(Pos.TOP_RIGHT);
        VBox carte = Composants.carte(new HBox(20, Composants.icone(Material2MZ.PHONE, 28), infos, actions));
        if ("RDV_A_REPROGRAMMER".equals(a.type())) {
            carte.getStyleClass().add("carte-alerte");
        }
        return carte;
    }

    private void noter(AppelAFaire a, AppelsService.Resultat resultat, Button bouton) {
        Async.executer(bouton, () -> {
            ctx.appels.noter(a.id(), a.tentatives(), resultat);
            return null;
        }, ok -> espace.afficherAppels(), err -> bandeau.erreur(Async.message(err)));
    }
}
