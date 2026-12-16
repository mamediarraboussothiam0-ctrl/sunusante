package sn.sunusante.controller;

import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import sn.sunusante.Contexte;
import sn.sunusante.dao.PatientRepository.Trouve;
import sn.sunusante.model.Enumerations.PrecisionNaissance;
import sn.sunusante.model.Telephone;

/** Contrôleur de Patients.fxml : recherche à la frappe, un résultat par ligne. */
public final class PatientsController {

    private static final String AIDE = "Pour retrouver un patient, tapez au moins deux lettres de son nom ou quatre chiffres de son téléphone.";

    private final Contexte ctx;
    private final EspaceAccueilController espace;

    @FXML private TextField recherche;
    @FXML private Bandeau bandeau;
    @FXML private VBox resultats;

    public PatientsController(Contexte ctx, EspaceAccueilController espace) {
        this.ctx = ctx;
        this.espace = espace;
    }

    @FXML
    private void initialize() {
        // Recherche à la frappe, après une courte pause (pas une requête par touche)
        PauseTransition pause = new PauseTransition(Duration.millis(300));
        pause.setOnFinished(e -> chercher());
        recherche.textProperty().addListener((o, a, n) -> pause.playFromStart());
        Platform.runLater(recherche::requestFocus);
        afficherTous();
    }

    @FXML
    private void nouveauPatient() {
        espace.nouveauPatient();
    }

    @FXML
    private void chercher() {
        String q = recherche.getText();
        if (q.strip().length() < 2) {
            afficherTous();
            return;
        }
        Async.executer(null, () -> ctx.patientsAccueil.rechercher(q), liste -> {
            resultats.getChildren().clear();
            if (liste.isEmpty()) {
                resultats.getChildren().add(Composants.texte("Aucun patient trouvé. S'il vient pour la première fois, "
                        + "créez son dossier avec « Nouveau patient »."));
            }
            liste.forEach(t -> resultats.getChildren().add(ligne(t)));
        }, err -> bandeau.erreur(Async.message(err)));
    }

    /** Sans recherche : la liste de tous les patients, par ordre alphabétique. */
    private void afficherTous() {
        Async.executer(null, ctx.patientsAccueil::tous, liste -> {
            Label entete = new Label("Tous les patients (" + liste.size() + ")");
            entete.getStyleClass().add("titre-carte");
            resultats.getChildren().setAll(entete, Composants.discret(AIDE));
            if (liste.isEmpty()) {
                resultats.getChildren().add(Composants.texte("Aucun patient enregistré pour le moment. Créez le premier "
                        + "dossier avec « Nouveau patient (première visite) »."));
            }
            liste.forEach(t -> resultats.getChildren().add(ligne(t)));
        }, err -> bandeau.erreur(Async.message(err)));
    }

    private HBox ligne(Trouve t) {
        Button nom = Composants.lien(t.prenom() + " " + t.nom());
        nom.setOnAction(e -> espace.ouvrirFiche(t.patientId(), null));
        String naissance = t.precision() == PrecisionNaissance.ANNEE ? "né(e) vers " + t.dateNaissance().getYear()
                : "né(e) le " + Formats.DATE_COURTE.format(t.dateNaissance());
        VBox infos = new VBox(2, nom, Composants.discret(naissance + " · " + Telephone.formater(t.telephone()) + " · " + t.commune()));
        HBox.setHgrow(infos, Priority.ALWAYS);
        Label numero = new Label(t.numeroDossier());
        numero.getStyleClass().add("valeur");
        HBox h = new HBox(16, infos, numero, "VALIDE".equals(t.statutDossier())
                ? Composants.pastille("Identité vérifiée", "pastille-succes")
                : Composants.pastille("Pièce d'identité à voir", "pastille-attention"));
        h.setAlignment(Pos.CENTER_LEFT);
        h.getStyleClass().add("ligne-liste");
        h.setOnMouseClicked(e -> espace.ouvrirFiche(t.patientId(), null));
        return h;
    }
}
