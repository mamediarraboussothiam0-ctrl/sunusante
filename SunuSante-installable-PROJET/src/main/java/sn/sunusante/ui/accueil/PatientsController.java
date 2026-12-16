package sn.sunusante.ui.accueil;

import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import sn.sunusante.domain.Telephone;
import sn.sunusante.repository.PatientRepository.Trouve;
import sn.sunusante.service.PatientService;
import sn.sunusante.ui.Composants;
import sn.sunusante.ui.composants.Bandeau;
import sn.sunusante.ui.mvc.ControleurFx;
import sn.sunusante.ui.mvc.MessagesErreur;
import sn.sunusante.ui.mvc.Taches;
import sn.sunusante.ui.mvc.Textes;

/**
 * Contrôleur « Patients » (accueil) : recherche par nom, téléphone ou numéro de dossier. La recherche part à la frappe
 * après une courte pause ({@link PauseTransition}) ; chaque résultat est dessiné par une cellule personnalisée de la
 * {@link ListView}. Vue : Patients.fxml.
 */
public final class PatientsController extends ControleurFx {

    static final String CONSIGNE = "Tapez au moins deux lettres du nom, ou quatre chiffres du téléphone.";
    static final String AUCUN = "Aucun patient trouvé. S'il vient pour la première fois, créez son dossier avec « Nouveau patient ».";
    private static final double HAUTEUR_LIGNE = 64;

    @FXML
    TextField recherche;
    @FXML
    Bandeau bandeau;
    @FXML
    Label message;
    @FXML
    ListView<Trouve> resultats;

    private final PatientService patients;
    private final NavigationAccueil navigation;
    private final Taches taches;
    private final PauseTransition pause = new PauseTransition(Duration.millis(300));

    public PatientsController(PatientService patients, NavigationAccueil navigation, Taches taches) {
        this.patients = patients;
        this.navigation = navigation;
        this.taches = taches;
        charger("Patients.fxml");
    }

    @FXML
    private void initialize() {
        resultats.setCellFactory(liste -> new CellulePatient());
        // Hauteur ajustée au nombre de résultats (7 lignes visibles au plus, puis défilement)
        resultats.setFixedCellSize(HAUTEUR_LIGNE);
        resultats.prefHeightProperty().bind(Bindings.min(7, Bindings.size(resultats.getItems())).multiply(HAUTEUR_LIGNE).add(4));
        // Un clic ou Entrée sur un patient ouvre sa fiche
        resultats.setOnMouseClicked(e -> ouvrirSelection());
        resultats.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER) {
                ouvrirSelection();
            }
        });
        pause.setOnFinished(e -> rechercher());
        recherche.textProperty().addListener((o, a, n) -> pause.playFromStart());
        montrerMessage(CONSIGNE);
        Platform.runLater(recherche::requestFocus);
    }

    @FXML
    void rechercherMaintenant() {
        pause.stop();
        rechercher();
    }

    void rechercher() {
        String q = recherche.getText().strip();
        if (q.length() < 2) {
            montrerMessage(CONSIGNE);
            return;
        }
        taches.executer(() -> patients.rechercher(q), liste -> {
            if (liste.isEmpty()) {
                montrerMessage(AUCUN);
            } else {
                bandeau.masquer();
                montrer(message, false);
                resultats.getItems().setAll(liste);
                montrer(resultats, true);
            }
        }, e -> bandeau.erreur(MessagesErreur.message(e)));
    }

    private void montrerMessage(String texte) {
        message.setText(texte);
        montrer(message, true);
        resultats.getItems().clear();
        montrer(resultats, false);
    }

    private void ouvrirSelection() {
        Trouve t = resultats.getSelectionModel().getSelectedItem();
        if (t != null) {
            navigation.fiche(t.patientId(), null);
        }
    }

    @FXML
    void nouveauPatient() {
        navigation.nouveauPatient();
    }

    private static void montrer(Node n, boolean visible) {
        n.setVisible(visible);
        n.setManaged(visible);
    }

    /** Cellule d'un résultat : nom, naissance, téléphone, commune, numéro de dossier et état de l'identité. */
    private static final class CellulePatient extends ListCell<Trouve> {
        @Override
        protected void updateItem(Trouve t, boolean vide) {
            super.updateItem(t, vide);
            setText(null);
            if (vide || t == null) {
                setGraphic(null);
                return;
            }
            VBox infos = new VBox(2, Composants.titreCarte(t.prenom() + " " + t.nom()),
                    Composants.discret(Textes.naissance(t.dateNaissance(), t.precision()) + " · "
                            + Telephone.formater(t.telephone()) + " · " + t.commune()));
            HBox.setHgrow(infos, Priority.ALWAYS);
            Label numero = new Label(t.numeroDossier());
            numero.getStyleClass().add("valeur");
            HBox h = new HBox(16, infos, numero, "VALIDE".equals(t.statutDossier())
                    ? Composants.pastille("Identité vérifiée", "pastille-succes")
                    : Composants.pastille("Pièce d'identité à voir", "pastille-attention"));
            h.setAlignment(Pos.CENTER_LEFT);
            setGraphic(h);
        }
    }
}
