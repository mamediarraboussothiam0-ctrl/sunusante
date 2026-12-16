package sn.sunusante.controller;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import sn.sunusante.Contexte;
import sn.sunusante.dao.RendezVousRepository.SuiviAProgrammer;
import sn.sunusante.model.Enumerations.PrecisionNaissance;
import sn.sunusante.model.Enumerations.PreferenceContact;
import sn.sunusante.model.Exceptions.ValidationException;
import sn.sunusante.model.Patient;
import sn.sunusante.model.RendezVous.MedecinOffre;
import sn.sunusante.model.RendezVous.Statut;
import sn.sunusante.model.RendezVous.Vue;
import sn.sunusante.model.Telephone;
import sn.sunusante.service.PatientService.Fiche;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/** Contrôleur de FichePatient.fxml : identité, coordonnées et rendez-vous d'un patient. */
public final class FichePatientController {

    private final Contexte ctx;
    private final EspaceAccueilController espace;
    private long patientId;
    private Fiche fiche;
    private Map<String, Champ> champs;

    @FXML private HBox entete;
    @FXML private Label nomPatient;
    @FXML private Label detailsPatient;
    @FXML private VBox blocDossier;
    @FXML private Label numeroDossier;
    @FXML private Bandeau bandeau;
    @FXML private VBox carteContact;
    @FXML private VBox lecture;
    @FXML private Label valeurTelephone;
    @FXML private Label valeurEmail;
    @FXML private Label valeurPreference;
    @FXML private Label valeurAdresse;
    @FXML private Label valeurUrgence;
    @FXML private VBox edition;
    @FXML private TextField tel;
    @FXML private TextField mail;
    @FXML private ComboBox<PreferenceContact> pref;
    @FXML private TextField com;
    @FXML private TextField adr;
    @FXML private Champ champTelephone;
    @FXML private Champ champEmail;
    @FXML private Champ champPreference;
    @FXML private Champ champCommune;
    @FXML private Champ champAdresse;
    @FXML private Button enregistrer;
    @FXML private VBox blocRendezVous;
    @FXML private VBox carteAVenir;
    @FXML private VBox carteHistorique;
    @FXML private ProgressIndicator chargement;

    public FichePatientController(Contexte ctx, EspaceAccueilController espace) {
        this.ctx = ctx;
        this.espace = espace;
    }

    @FXML
    private void initialize() {
        pref.getItems().setAll(PreferenceContact.APPEL, PreferenceContact.EMAIL);
        champs = Map.of("telephone", champTelephone, "email", champEmail, "preference", champPreference,
                "adresse", champAdresse, "commune", champCommune);
        // Le bouton « Enregistrer » ne répond à la touche Entrée que lorsque le formulaire est affiché.
        enregistrer.defaultButtonProperty().bind(edition.visibleProperty());
    }

    /** Affiche la fiche du patient ; {@code message} (facultatif) apparaît en haut, en vert. */
    void ouvrir(long patientId, String message) {
        this.patientId = patientId;
        if (message != null) {
            bandeau.succes(message);
        }
        charger();
    }

    private record Donnees(Fiche fiche, List<Vue> rendezVous, List<SuiviAProgrammer> suivis) {
    }

    private void charger() {
        Async.executer(null, () -> new Donnees(ctx.patientsAccueil.fiche(patientId), ctx.reservation.rendezVousDuPatient(patientId),
                        ctx.reservation.suivisAProgrammer().stream().filter(s -> s.patientId() == patientId).toList()),
                d -> {
                    fiche = d.fiche();
                    afficherEntete(d.fiche());
                    afficherContact(d.fiche().patient());
                    afficherRendezVous(d);
                    montrer(entete, true);
                    montrer(carteContact, true);
                    montrer(blocRendezVous, true);
                    montrer(chargement, false);
                },
                e -> bandeau.erreur(Async.message(e)));
    }

    // --- En-tête : identité et dossier ------------------------------------------------------------

    private void afficherEntete(Fiche f) {
        Patient p = f.patient();
        String naissance = p.precisionNaissance() == PrecisionNaissance.ANNEE ? "né(e) vers " + p.dateNaissance().getYear()
                : "né(e) le " + Formats.DATE_COURTE.format(p.dateNaissance());
        nomPatient.setText(p.prenom() + " " + p.nom());
        detailsPatient.setText(p.sexe().libelle + " · " + naissance + " (" + p.age(java.time.LocalDate.now(ctx.horloge)) + " ans)"
                + " · prise en charge : " + p.couvertureType().libelle
                + (p.couvertureOrganisme() != null ? " (" + p.couvertureOrganisme() + ")" : ""));
        numeroDossier.setText(f.dossier().numeroDossier());
        // Sous le numéro : le statut du dossier (les deux premiers éléments viennent du FXML)
        blocDossier.getChildren().remove(2, blocDossier.getChildren().size());
        if (f.dossier().identiteVerifiee()) {
            blocDossier.getChildren().add(Composants.pastille("Identité vérifiée", "pastille-succes"));
        } else {
            Button valider = Composants.secondaire("Pièce d'identité vue : valider le dossier");
            valider.setOnAction(e -> Async.executer(valider, () -> {
                ctx.patientsAccueil.validerIdentite(patientId);
                return null;
            }, ok -> {
                bandeau.succes("Dossier validé.");
                charger();
            }, err -> bandeau.erreur(Async.message(err))));
            blocDossier.getChildren().addAll(Composants.pastille("Dossier provisoire", "pastille-attention"), valider);
        }
    }

    // --- Coordonnées et préférence de contact ------------------------------------------------------

    private void afficherContact(Patient p) {
        valeurTelephone.setText(Telephone.formater(p.telephone()));
        valeurEmail.setText(p.email() == null ? "—" : p.email());
        valeurPreference.setText(p.preferenceContact().libelle);
        valeurAdresse.setText((p.adresse() == null ? "" : p.adresse() + ", ") + p.commune());
        valeurUrgence.setText(p.contactUrgenceNom() == null ? "—"
                : p.contactUrgenceNom() + " · " + Telephone.formater(p.contactUrgenceTel()));
        abandonner();
    }

    @FXML
    private void modifier() {
        Patient p = fiche.patient();
        tel.setText(Telephone.formater(p.telephone()));
        mail.setText(p.email() == null ? "" : p.email());
        pref.setValue(p.preferenceContact());
        adr.setText(p.adresse() == null ? "" : p.adresse());
        com.setText(p.commune());
        champs.values().forEach(c -> c.erreur(null));
        montrer(lecture, false);
        montrer(edition, true);
    }

    @FXML
    private void abandonner() {
        montrer(edition, false);
        montrer(lecture, true);
    }

    @FXML
    private void enregistrer() {
        Async.executer(enregistrer,
                () -> ctx.patientsAccueil.modifierContact(patientId, tel.getText(), mail.getText(), pref.getValue(),
                        adr.getText(), com.getText()),
                f -> {
                    bandeau.succes("Coordonnées enregistrées.");
                    charger();
                },
                err -> {
                    if (err instanceof ValidationException v) {
                        Composants.afficherErreurs(v.erreurs(), champs);
                    } else {
                        bandeau.erreur(Async.message(err));
                    }
                });
    }

    // --- Rendez-vous ------------------------------------------------------------------------------

    @FXML
    private void prendreRendezVous() {
        espace.prendreRendezVous(fiche, null, null);
    }

    private void afficherRendezVous(Donnees d) {
        LocalDateTime m = LocalDateTime.now(ctx.horloge);
        List<Vue> aVenir = d.rendezVous().stream().filter(v -> v.aVenir(m) || aReprogrammer(v, m))
                .sorted(Comparator.comparing(Vue::debut)).toList();
        List<Vue> passes = d.rendezVous().stream().filter(v -> !aVenir.contains(v)).limit(10).toList();

        // Le premier élément de chaque carte (titre) vient du FXML ; les lignes sont recréées à chaque chargement.
        carteAVenir.getChildren().remove(1, carteAVenir.getChildren().size());
        for (SuiviAProgrammer s : d.suivis()) {
            Button programmer = Composants.primaire("Programmer ce suivi");
            programmer.setDefaultButton(false);
            programmer.setMaxWidth(220);
            programmer.setOnAction(e -> espace.programmerSuivi(s, bandeau));
            HBox h = new HBox(16, new VBox(2, Composants.texte("Suivi demandé par " + s.medecin() + " à partir du "
                    + Formats.JOUR_LONG.format(s.aPartirDu())), Composants.discret("Pas encore de date : à programmer")),
                    Composants.ressort(), Composants.pastille("À programmer", "pastille-attention"), programmer);
            h.setAlignment(Pos.CENTER_LEFT);
            h.getStyleClass().add("ligne-liste");
            carteAVenir.getChildren().add(h);
        }
        if (aVenir.isEmpty() && d.suivis().isEmpty()) {
            carteAVenir.getChildren().add(Composants.discret("Aucun rendez-vous à venir."));
        }
        aVenir.forEach(v -> carteAVenir.getChildren().add(ligneRdv(v)));

        carteHistorique.getChildren().remove(1, carteHistorique.getChildren().size());
        if (passes.isEmpty()) {
            carteHistorique.getChildren().add(Composants.discret("Aucun."));
        }
        passes.forEach(v -> carteHistorique.getChildren().add(ligneRdv(v)));
    }

    private static boolean aReprogrammer(Vue v, LocalDateTime m) {
        return v.statut() == Statut.A_REPROGRAMMER && v.prioritaireJusqua() != null && v.prioritaireJusqua().isAfter(m);
    }

    private Node ligneRdv(Vue v) {
        Label quand = new Label(Formats.capitaliser(Formats.JOUR_LONG.format(v.debut())) + " à " + Formats.HEURE.format(v.debut()));
        quand.getStyleClass().add("valeur");
        VBox infos = new VBox(2, quand, Composants.discret(v.medecin() + " · " + v.specialite() + " · " + v.lieu()
                + " · réf. " + v.reference()));
        HBox.setHgrow(infos, Priority.ALWAYS);
        HBox h = new HBox(16, infos, Composants.pastilleStatut(v.statut()));
        h.setAlignment(Pos.CENTER_LEFT);
        MedecinOffre memeMedecin = new MedecinOffre(v.medecinId(), v.medecin(), v.specialite(), null, v.lieu(), null);
        if (v.peutAnnuler()) {
            Button deplacer = Composants.lien("Déplacer");
            deplacer.setOnAction(e -> espace.prendreRendezVous(fiche, v, memeMedecin));
            Button annuler = Composants.lien("Annuler");
            annuler.getStyleClass().add("lien-danger");
            annuler.setOnAction(e -> annuler(v, annuler));
            h.getChildren().addAll(deplacer, annuler);
        } else if (aReprogrammer(v, LocalDateTime.now(ctx.horloge))) {
            Button choisir = Composants.primaire("Nouvelle date (prioritaire)");
            choisir.setDefaultButton(false);
            choisir.setMaxWidth(240);
            choisir.setOnAction(e -> espace.prendreRendezVous(fiche, null, memeMedecin));
            h.getChildren().add(choisir);
        }
        h.getStyleClass().add("ligne-liste");
        return h;
    }

    private void annuler(Vue v, Button bouton) {
        TextInputDialog d = new TextInputDialog();
        d.setTitle("Annuler le rendez-vous");
        d.setHeaderText("Annuler le rendez-vous du " + Formats.JOUR_LONG.format(v.debut()) + " à " + Formats.HEURE.format(v.debut()) + " ?");
        d.setContentText("Raison donnée par le patient (facultatif) :");
        d.getDialogPane().getButtonTypes().setAll(new ButtonType("Oui, annuler", ButtonBar.ButtonData.OK_DONE),
                new ButtonType("Non, garder", ButtonBar.ButtonData.CANCEL_CLOSE));
        d.showAndWait().ifPresent(motif -> Async.executer(bouton, () -> {
            ctx.reservation.annuler(v.id(), motif);
            return null;
        }, ok -> {
            bandeau.succes("Rendez-vous annulé. Le créneau est de nouveau libre pour un autre patient.");
            charger();
        }, e -> bandeau.erreur(Async.message(e))));
    }

    private static void montrer(Node noeud, boolean visible) {
        noeud.setVisible(visible);
        noeud.setManaged(visible);
    }
}
