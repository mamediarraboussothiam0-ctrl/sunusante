package sn.sunusante.ui.accueil;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.VBox;
import sn.sunusante.domain.Enumerations.CouvertureType;
import sn.sunusante.domain.Enumerations.PrecisionNaissance;
import sn.sunusante.domain.Enumerations.PreferenceContact;
import sn.sunusante.domain.Enumerations.Sexe;
import sn.sunusante.domain.Exceptions.ValidationException;
import sn.sunusante.domain.Patient;
import sn.sunusante.service.PatientService;
import sn.sunusante.service.PatientService.Fiche;
import sn.sunusante.ui.Composants;
import sn.sunusante.ui.Formats;
import sn.sunusante.ui.composants.Bandeau;
import sn.sunusante.ui.composants.Champ;
import sn.sunusante.ui.mvc.ControleurFx;
import sn.sunusante.ui.mvc.MessagesErreur;
import sn.sunusante.ui.mvc.Taches;
import sn.sunusante.ui.mvc.Textes;

import java.util.List;
import java.util.Map;

/**
 * Contrôleur « Nouveau patient » (première visite). Avant de créer le dossier, il cherche les homonymes : s'il y en a,
 * l'agent les voit et décide (ouvrir le dossier existant, ou créer quand même : le dossier sera signalé à
 * l'administrateur). Vue : NouveauPatient.fxml.
 */
public final class NouveauPatientController extends ControleurFx {

    static final String CHAMPS_EN_ROUGE = "Vérifiez les champs signalés en rouge.";

    @FXML
    Bandeau bandeau;
    @FXML
    TextField prenom, nom, nin, organisme, telephone, email, commune, adresse, urgenceNom, urgenceTel;
    @FXML
    DatePicker naissance;
    @FXML
    CheckBox anneeSeule, identiteVue;
    @FXML
    ToggleGroup sexe;
    @FXML
    ComboBox<CouvertureType> couverture;
    @FXML
    ComboBox<PreferenceContact> preference;
    @FXML
    Champ cPrenom, cNom, cNaissance, cSexe, cNin, cTelephone, cEmail, cPreference, cCommune, cAdresse, cUrgenceTel;
    @FXML
    VBox zoneHomonymes, listeHomonymes;
    @FXML
    Button creer, creerQuandMeme;

    private final PatientService patients;
    private final NavigationAccueil navigation;
    private final Taches taches;
    private Map<String, Champ> champs;
    /** Saisie mise de côté pendant que l'agent examine les homonymes. */
    private PatientService.Demande enAttente;

    public NouveauPatientController(PatientService patients, NavigationAccueil navigation, Taches taches) {
        this.patients = patients;
        this.navigation = navigation;
        this.taches = taches;
        charger("NouveauPatient.fxml");
    }

    @FXML
    private void initialize() {
        Formats.configurerDate(naissance);
        couverture.getItems().setAll(CouvertureType.values());
        couverture.setValue(CouvertureType.AUCUNE);
        preference.getItems().setAll(PreferenceContact.values());
        preference.setValue(PreferenceContact.APPEL);
        // Clés = noms des champs dans les erreurs de validation du Modèle (PatientService)
        champs = Map.ofEntries(Map.entry("prenom", cPrenom), Map.entry("nom", cNom), Map.entry("dateNaissance", cNaissance),
                Map.entry("sexe", cSexe), Map.entry("nin", cNin), Map.entry("telephone", cTelephone),
                Map.entry("email", cEmail), Map.entry("preference", cPreference), Map.entry("commune", cCommune),
                Map.entry("adresse", cAdresse), Map.entry("contactUrgenceTel", cUrgenceTel));
        Platform.runLater(prenom::requestFocus);
    }

    private PatientService.Demande saisie() {
        Sexe s = sexe.getSelectedToggle() == null ? null : Sexe.valueOf((String) sexe.getSelectedToggle().getUserData());
        return new PatientService.Demande(prenom.getText(), nom.getText(), Formats.valeur(naissance),
                anneeSeule.isSelected() ? PrecisionNaissance.ANNEE : PrecisionNaissance.JOUR, s, telephone.getText(),
                email.getText(), preference.getValue(), commune.getText(), adresse.getText(), nin.getText(),
                couverture.getValue(), organisme.getText(), urgenceNom.getText(), urgenceTel.getText(),
                identiteVue.isSelected());
    }

    /** Bouton « Créer le dossier » : d'abord les homonymes. */
    @FXML
    void creer() {
        bandeau.masquer();
        champs.values().forEach(c -> c.erreur(null));
        masquerHomonymes();
        PatientService.Demande d = saisie();
        occupe(true);
        taches.executer(() -> patients.homonymes(d.prenom(), d.nom(), d.dateNaissance(), d.precisionNaissance()),
                homonymes -> {
                    if (homonymes.isEmpty()) {
                        enregistrer(d, false);
                    } else {
                        occupe(false);
                        enAttente = d;
                        afficherHomonymes(homonymes);
                    }
                }, this::echec);
    }

    /** « Personne différente : créer quand même ». */
    @FXML
    void creerQuandMeme() {
        if (enAttente != null) {
            occupe(true);
            enregistrer(enAttente, true);
        }
    }

    @FXML
    private void basculerIdentite() {
        identiteVue.setSelected(!identiteVue.isSelected());
    }

    private void enregistrer(PatientService.Demande d, boolean malgreHomonymes) {
        taches.executer(() -> patients.creer(d, malgreHomonymes),
                f -> navigation.fiche(f.patient().id(), "Dossier créé : numéro " + f.dossier().numeroDossier()
                        + ". Notez-le sur le carnet de santé du patient."),
                this::echec);
    }

    private void afficherHomonymes(List<Fiche> homonymes) {
        listeHomonymes.getChildren().clear();
        for (Fiche h : homonymes) {
            Patient p = h.patient();
            // « C'est ce patient » : pas de second dossier
            Button ouvrir = Composants.lien("C'est ce patient : ouvrir son dossier " + h.dossier().numeroDossier());
            ouvrir.setOnAction(e -> navigation.fiche(p.id(), null));
            listeHomonymes.getChildren().add(new VBox(2, Composants.texte(p.prenom() + " " + p.nom() + " — "
                    + Textes.naissance(p.dateNaissance(), p.precisionNaissance()) + " · " + p.telephone() + " · "
                    + p.commune()), ouvrir));
        }
        zoneHomonymes.setVisible(true);
        zoneHomonymes.setManaged(true);
    }

    private void masquerHomonymes() {
        zoneHomonymes.setVisible(false);
        zoneHomonymes.setManaged(false);
    }

    private void occupe(boolean occupe) {
        creer.setDisable(occupe);
        creerQuandMeme.setDisable(occupe);
    }

    private void echec(Throwable e) {
        occupe(false);
        if (e instanceof ValidationException v) {
            champs.forEach((cle, champ) -> champ.erreur(v.erreurs().get(cle)));
            bandeau.erreur(CHAMPS_EN_ROUGE);
        } else {
            bandeau.erreur(MessagesErreur.message(e));
        }
    }
}
