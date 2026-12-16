package sn.sunusante.controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.VBox;
import sn.sunusante.Contexte;
import sn.sunusante.model.Enumerations.CouvertureType;
import sn.sunusante.model.Enumerations.PrecisionNaissance;
import sn.sunusante.model.Enumerations.PreferenceContact;
import sn.sunusante.model.Enumerations.Sexe;
import sn.sunusante.model.Exceptions.ValidationException;
import sn.sunusante.service.PatientService;
import sn.sunusante.service.PatientService.Fiche;

import java.util.List;
import java.util.Map;

/** Contrôleur de NouveauPatient.fxml : homonymes vérifiés d'abord, puis création du dossier. */
public final class NouveauPatientController {

    private final Contexte ctx;
    private final EspaceAccueilController espace;

    @FXML private Bandeau bandeau;
    @FXML private VBox zoneHomonymes;
    @FXML private TextField prenom;
    @FXML private TextField nom;
    @FXML private DatePicker naissance;
    @FXML private CaseACocher anneeSeule;
    @FXML private ToggleGroup sexe;
    @FXML private ToggleButton sexeF;
    @FXML private ToggleButton sexeM;
    @FXML private TextField telephone;
    @FXML private TextField email;
    @FXML private ComboBox<PreferenceContact> preference;
    @FXML private TextField commune;
    @FXML private TextField adresse;
    @FXML private TextField nin;
    @FXML private ComboBox<CouvertureType> couverture;
    @FXML private TextField organisme;
    @FXML private TextField urgenceNom;
    @FXML private TextField urgenceTel;
    @FXML private CaseACocher identiteVue;
    @FXML private Button creer;

    @FXML private Champ champPrenom;
    @FXML private Champ champNom;
    @FXML private Champ champNaissance;
    @FXML private Champ champSexe;
    @FXML private Champ champTelephone;
    @FXML private Champ champEmail;
    @FXML private Champ champPreference;
    @FXML private Champ champCommune;
    @FXML private Champ champAdresse;
    @FXML private Champ champNin;
    @FXML private Champ champUrgenceTel;

    private Map<String, Champ> champs;

    public NouveauPatientController(Contexte ctx, EspaceAccueilController espace) {
        this.ctx = ctx;
        this.espace = espace;
    }

    @FXML
    private void initialize() {
        Formats.configurerDate(naissance, null);
        preference.getItems().setAll(PreferenceContact.APPEL, PreferenceContact.EMAIL);
        preference.setValue(PreferenceContact.APPEL);
        couverture.getItems().setAll(CouvertureType.values());
        couverture.setValue(CouvertureType.AUCUNE);
        sexeF.setText(Sexe.F.libelle);
        sexeM.setText(Sexe.M.libelle);
        sexeF.setUserData(Sexe.F);
        sexeM.setUserData(Sexe.M);
        champs = Map.ofEntries(Map.entry("prenom", champPrenom), Map.entry("nom", champNom),
                Map.entry("dateNaissance", champNaissance), Map.entry("sexe", champSexe),
                Map.entry("telephone", champTelephone), Map.entry("email", champEmail),
                Map.entry("preference", champPreference), Map.entry("commune", champCommune),
                Map.entry("adresse", champAdresse), Map.entry("nin", champNin), Map.entry("contactUrgenceTel", champUrgenceTel));
        Platform.runLater(prenom::requestFocus);
    }

    private PatientService.Demande demande() {
        Sexe s = sexe.getSelectedToggle() == null ? null : (Sexe) sexe.getSelectedToggle().getUserData();
        return new PatientService.Demande(prenom.getText(), nom.getText(), Formats.valeur(naissance),
                anneeSeule.isSelected() ? PrecisionNaissance.ANNEE : PrecisionNaissance.JOUR, s, telephone.getText(),
                email.getText(), preference.getValue(), commune.getText(), adresse.getText(), nin.getText(),
                couverture.getValue(), organisme.getText(), urgenceNom.getText(), urgenceTel.getText(), identiteVue.isSelected());
    }

    /** Étape 1 : chercher un patient identique ; s'il existe, la création est refusée et son dossier est proposé. */
    @FXML
    private void verifierPuisCreer() {
        bandeau.masquer();
        champs.values().forEach(c -> c.erreur(null));
        zoneHomonymes.getChildren().clear();
        PatientService.Demande d = demande();
        Async.executer(creer, () -> ctx.patientsAccueil.homonymes(d.prenom(), d.nom(), d.dateNaissance(), d.precisionNaissance()),
                homonymes -> {
                    if (homonymes.isEmpty()) {
                        creer(d, creer);
                    } else {
                        afficherHomonymes(homonymes, d);
                    }
                }, this::erreur);
    }

    private void afficherHomonymes(List<Fiche> homonymes, PatientService.Demande d) {
        VBox liste = new VBox(8);
        for (Fiche h : homonymes) {
            Button ouvrir = Composants.lien("Ouvrir son dossier " + h.dossier().numeroDossier());
            ouvrir.setOnAction(e -> espace.ouvrirFiche(h.patient().id(), null));
            liste.getChildren().add(new VBox(2, Composants.texte(h.patient().prenom() + " " + h.patient().nom() + " — né(e) le "
                    + Formats.DATE_COURTE.format(h.patient().dateNaissance()) + " · " + h.patient().telephone() + " · "
                    + h.patient().commune()), ouvrir));
        }
        VBox carte = Composants.carte(titre("Création refusée : ce patient est déjà enregistré"),
                Composants.texte("Un patient de même prénom, même nom et même date de naissance existe déjà. "
                        + "Un patient ne peut avoir qu'un seul dossier : ouvrez son dossier existant."),
                liste);
        carte.getStyleClass().add("carte-alerte");
        zoneHomonymes.getChildren().setAll(carte);
    }

    private void creer(PatientService.Demande d, Button bouton) {
        Async.executer(bouton, () -> ctx.patientsAccueil.creer(d),
                f -> espace.ouvrirFiche(f.patient().id(), "Dossier créé : numéro " + f.dossier().numeroDossier()
                        + ". Notez-le sur le carnet de santé du patient."),
                this::erreur);
    }

    private void erreur(Throwable e) {
        if (e instanceof ValidationException v) {
            Composants.afficherErreurs(v.erreurs(), champs);
            bandeau.erreur("Vérifiez les champs signalés en rouge.");
        } else {
            bandeau.erreur(Async.message(e));
        }
    }

    private static Label titre(String t) {
        Label l = new Label(t);
        l.getStyleClass().add("titre-carte");
        return l;
    }
}
