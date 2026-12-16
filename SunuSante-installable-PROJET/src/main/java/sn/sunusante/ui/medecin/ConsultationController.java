package sn.sunusante.ui.medecin;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputControl;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import javafx.util.StringConverter;
import sn.sunusante.domain.Medical.Consultation;
import sn.sunusante.domain.Medical.DossierMedical;
import sn.sunusante.domain.Medical.Prescription;
import sn.sunusante.domain.Medical.Saisie;
import sn.sunusante.domain.RendezVous.CreneauLibre;
import sn.sunusante.service.ConsultationService;
import sn.sunusante.ui.Composants;
import sn.sunusante.ui.composants.Bandeau;
import sn.sunusante.ui.mvc.ControleurFx;
import sn.sunusante.ui.mvc.Dialogues;
import sn.sunusante.ui.mvc.MessagesErreur;
import sn.sunusante.ui.mvc.Taches;
import sn.sunusante.ui.mvc.Textes;

import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * Contrôleur « Consultation » : dossier du patient à gauche (composant {@link DossierMedicalController}), saisie à
 * droite (ou lecture si la consultation est clôturée). Il gère l'enregistrement automatique toutes les 30 s
 * ({@link Timeline}), le <b>rendez-vous de suivi</b> (un créneau de l'agenda, ou un délai que l'accueil programmera),
 * la clôture et les addenda. Vue : Consultation.fxml.
 */
public final class ConsultationController extends ControleurFx implements DossierMedicalController.Hote {

    /** Délais de suivi proposés, en semaines (2 semaines à 1 an). */
    public static final List<Integer> DELAIS_SEMAINES = List.of(2, 4, 6, 8, 13, 26, 52);

    private record Donnees(Consultation consultation, DossierMedical dossier) {
    }

    @FXML
    Button retour, enregistrer, cloturer;
    @FXML
    Bandeau bandeau;
    @FXML
    VBox emplacementBandeauPatient, emplacementDossier, formulaire, lecture, carteLecture, listeAddenda, lignesOrdonnance;
    @FXML
    ProgressIndicator chargement;
    @FXML
    TextField motif;
    @FXML
    TextArea observations, diagnostic, traitement, conclusion, recommandations, texteAddendum;
    @FXML
    CheckBox suivi;
    @FXML
    ComboBox<CreneauLibre> creneauSuivi;
    @FXML
    ComboBox<Integer> delaiSuivi;
    @FXML
    Label etatEnregistrement;

    private final long consultationId;
    private final Long dossierRetour;
    private final ConsultationService consultations;
    private final NavigationMedecin navigation;
    private final Taches taches;
    private final Dialogues dialogues;
    private final DossierMedicalController dossier;
    private final List<TextField[]> ordonnance = new ArrayList<>();
    boolean modifie;
    private boolean creneauxCharges;
    private Timeline autoSauvegarde;

    /** @param dossierRetour dossier à rouvrir en quittant, ou null pour revenir à la journée */
    public ConsultationController(long consultationId, Long dossierRetour, ConsultationService consultations,
                                  NavigationMedecin navigation, Taches taches, Dialogues dialogues, Clock horloge) {
        this.consultationId = consultationId;
        this.dossierRetour = dossierRetour;
        this.consultations = consultations;
        this.navigation = navigation;
        this.taches = taches;
        this.dialogues = dialogues;
        this.dossier = new DossierMedicalController(consultations, taches, horloge, this, null);
        charger("Consultation.fxml");
        emplacementBandeauPatient.getChildren().add(dossier.bandeau());
        emplacementDossier.getChildren().add(dossier.racine());
        retour.setText(dossierRetour != null ? "← Retour au dossier" : "← Retour à la journée");
        preparerSuivi();
        for (TextInputControl t : List.of(motif, observations, diagnostic, traitement, conclusion, recommandations)) {
            t.textProperty().addListener((o, a, n) -> modifie = true);
        }
        suivi.selectedProperty().addListener((o, a, coche) -> {
            modifie = true;
            suiviCoche(coche);
        });
        charger();
    }

    /** « 1 mois », « 3 mois », « 2 semaines »… */
    public static String libelleDelai(int semaines) {
        return switch (semaines) {
            case 4 -> "1 mois";
            case 8 -> "2 mois";
            case 13 -> "3 mois";
            case 26 -> "6 mois";
            case 52 -> "1 an";
            default -> semaines + " semaines";
        };
    }

    /** Les deux choix de suivi s'excluent : un créneau précis, OU un délai que l'accueil programmera. */
    private void preparerSuivi() {
        creneauSuivi.setConverter(convertisseur(c -> Textes.capitaliser(Textes.JOUR_MOIS.format(c.debut())) + " à "
                + Textes.HEURE.format(c.debut()) + " — " + c.lieu()));
        delaiSuivi.setConverter(convertisseur(ConsultationController::libelleDelai));
        delaiSuivi.getItems().setAll(DELAIS_SEMAINES);
        creneauSuivi.disableProperty().bind(suivi.selectedProperty().not());
        delaiSuivi.disableProperty().bind(suivi.selectedProperty().not());
        creneauSuivi.valueProperty().addListener((o, a, n) -> {
            if (n != null) {
                delaiSuivi.setValue(null);
            }
        });
        delaiSuivi.valueProperty().addListener((o, a, n) -> {
            if (n != null) {
                creneauSuivi.setValue(null);
            }
        });
    }

    private static <T> StringConverter<T> convertisseur(Function<T, String> f) {
        return new StringConverter<>() {
            @Override
            public String toString(T t) {
                return t == null ? "" : f.apply(t);
            }

            @Override
            public T fromString(String s) {
                return null;
            }
        };
    }

    // --- Chargement -------------------------------------------------------------------------------

    private void charger() {
        taches.executer(() -> {
            Consultation c = consultations.consultation(consultationId);
            return new Donnees(c, consultations.dossier(c.dossierId()));
        }, d -> {
            dossier.afficher(d.dossier());
            if (d.consultation().modifiable()) {
                modeSaisie(d.consultation().saisie());
            } else {
                modeLecture(d.consultation());
            }
        }, this::echec);
    }

    @Override
    public void recharger() {
        charger();
    }

    private void modeSaisie(Saisie s) {
        motif.setText(s.motif());
        observations.setText(s.observations());
        diagnostic.setText(s.diagnostic());
        traitement.setText(s.traitement());
        conclusion.setText(s.conclusion());
        recommandations.setText(s.recommandations());
        suivi.setSelected(s.suiviNecessaire());
        ordonnance.clear();
        lignesOrdonnance.getChildren().clear();
        s.prescriptions().forEach(this::ajouterLigne);
        if (s.prescriptions().isEmpty()) {
            ajouterLigne(null);
        }
        modifie = false;
        montrer(chargement, false);
        montrer(lecture, false);
        montrer(formulaire, true);
        demarrerAutoSauvegarde();
    }

    /** « Suivi nécessaire » coché : on propose les créneaux libres de l'agenda du médecin (120 jours). */
    void suiviCoche(boolean coche) {
        if (coche && !creneauxCharges) {
            creneauxCharges = true;
            taches.executer(() -> consultations.creneauxPourSuivi(120), l -> creneauSuivi.getItems().setAll(l), this::echec);
        }
    }

    @FXML
    void ajouterMedicament() {
        ajouterLigne(null);
    }

    private void ajouterLigne(Prescription p) {
        TextField med = new TextField(p == null ? "" : p.medicament());
        med.setPromptText("Médicament et dosage");
        TextField poso = new TextField(p == null ? "" : p.posologie());
        poso.setPromptText("Posologie");
        TextField duree = new TextField(p == null || p.duree() == null ? "" : p.duree());
        duree.setPromptText("Durée");
        duree.setPrefWidth(110);
        HBox.setHgrow(med, Priority.ALWAYS);
        HBox.setHgrow(poso, Priority.ALWAYS);
        TextField[] champs = {med, poso, duree};
        for (TextField t : champs) {
            t.textProperty().addListener((o, a, n) -> modifie = true);
        }
        Button retirer = Composants.lien("✕");
        HBox ligne = new HBox(8, med, poso, duree, retirer);
        ligne.setAlignment(Pos.CENTER_LEFT);
        retirer.setOnAction(e -> {
            ordonnance.remove(champs);
            lignesOrdonnance.getChildren().remove(ligne);
            modifie = true;
        });
        ordonnance.add(champs);
        lignesOrdonnance.getChildren().add(ligne);
    }

    private Saisie saisie() {
        List<Prescription> lignes = ordonnance.stream()
                .map(t -> new Prescription(t[0].getText(), t[1].getText(), t[2].getText(), null)).toList();
        return new Saisie(motif.getText(), observations.getText(), diagnostic.getText(), traitement.getText(),
                conclusion.getText(), recommandations.getText(), suivi.isSelected(), lignes);
    }

    // --- Enregistrement ---------------------------------------------------------------------------

    @FXML
    void enregistrer() {
        enregistrer(true);
    }

    private void enregistrer(boolean manuel) {
        modifie = false;
        Saisie s = saisie();
        taches.executer(() -> consultations.enregistrer(consultationId, s),
                quand -> etatEnregistrement.setText((manuel ? "Enregistré" : "Enregistré automatiquement") + " à "
                        + Textes.HEURE.format(quand)),
                e -> {
                    modifie = true;
                    echec(e);
                });
    }

    private void demarrerAutoSauvegarde() {
        arreterAutoSauvegarde();
        autoSauvegarde = new Timeline(new KeyFrame(Duration.seconds(30), e -> {
            if (modifie) {
                enregistrer(false);
            }
        }));
        autoSauvegarde.setCycleCount(Timeline.INDEFINITE);
        autoSauvegarde.play();
        // Arrêt quand la page quitte l'écran (navigation, déconnexion)
        racine().sceneProperty().addListener((o, a, scene) -> {
            if (scene == null) {
                arreterAutoSauvegarde();
            }
        });
    }

    private void arreterAutoSauvegarde() {
        if (autoSauvegarde != null) {
            autoSauvegarde.stop();
        }
    }

    // --- Clôture ----------------------------------------------------------------------------------

    /** Texte de la boîte de confirmation de clôture : il dit ce qui va se passer pour le suivi. */
    static String texteCloture(CreneauLibre creneau, Integer delai) {
        return "Après clôture, la consultation ne pourra plus être modifiée (seulement complétée par un addendum)."
                + (creneau != null ? "\n\nRendez-vous de suivi : " + Textes.JOUR_LONG.format(creneau.debut()) + " à "
                + Textes.HEURE.format(creneau.debut()) + ". Le patient sera prévenu." : "")
                + (delai != null ? "\n\nSuivi à programmer par l'accueil dans " + libelleDelai(delai) + "." : "");
    }

    @FXML
    void cloturer() {
        Saisie s = saisie();
        CreneauLibre creneau = s.suiviNecessaire() ? creneauSuivi.getValue() : null;
        Integer delai = s.suiviNecessaire() && creneau == null ? delaiSuivi.getValue() : null;
        if (!dialogues.confirmer("Clôturer la consultation ?", texteCloture(creneau, delai), "Clôturer")) {
            return;
        }
        occupe(true);
        taches.executer(() -> consultations.cloturer(consultationId, s, creneau == null ? null : creneau.id(), delai),
                suiviId -> {
                    arreterAutoSauvegarde();
                    allerAuRetour();
                },
                e -> {
                    occupe(false);
                    echec(e);
                });
    }

    private void occupe(boolean occupe) {
        cloturer.setDisable(occupe);
        enregistrer.setDisable(occupe);
    }

    /** « ← Retour » : ce qui a été saisi est enregistré avant de partir. */
    @FXML
    void quitter() {
        arreterAutoSauvegarde();
        if (modifie) {
            Saisie s = saisie();
            taches.executer(() -> consultations.enregistrer(consultationId, s), quand -> allerAuRetour(), this::echec);
        } else {
            allerAuRetour();
        }
    }

    private void allerAuRetour() {
        if (dossierRetour != null) {
            navigation.dossier(dossierRetour);
        } else {
            navigation.journee();
        }
    }

    // --- Lecture et addenda (consultation clôturée) -----------------------------------------------

    private void modeLecture(Consultation c) {
        arreterAutoSauvegarde();
        Saisie s = c.saisie();
        carteLecture.getChildren().setAll(Composants.titreCarte("Consultation du " + Textes.JOUR_LONG.format(c.debut())),
                Composants.discret(c.medecin()));
        ajouter("Motif", s.motif());
        ajouter("Observations", s.observations());
        ajouter("Diagnostic", s.diagnostic());
        ajouter("Traitement", s.traitement());
        ajouter("Conclusion", s.conclusion());
        ajouter("Recommandations au patient", s.recommandations());
        if (!s.prescriptions().isEmpty()) {
            StringBuilder b = new StringBuilder();
            s.prescriptions().forEach(p -> b.append("• ").append(p.medicament()).append(" — ").append(p.posologie())
                    .append(p.duree() != null ? " — " + p.duree() : "").append('\n'));
            ajouter("Ordonnance", b.toString().strip());
        }
        carteLecture.getChildren().add(Composants.pastille("Clôturée", "pastille-neutre"));
        listeAddenda.getChildren().clear();
        c.addenda().forEach(a -> listeAddenda.getChildren().add(Composants.texte(Textes.DATE_COURTE.format(a.date()) + " "
                + Textes.HEURE.format(a.date()) + " — " + a.medecin() + " : " + a.texte())));
        texteAddendum.clear();
        montrer(chargement, false);
        montrer(formulaire, false);
        montrer(lecture, true);
    }

    private void ajouter(String libelle, String valeur) {
        if (valeur == null || valeur.isBlank()) {
            return;
        }
        Label l = new Label(libelle);
        l.getStyleClass().add("libelle");
        carteLecture.getChildren().addAll(l, Composants.texte(valeur));
    }

    @FXML
    void ajouterAddendum() {
        String texte = texteAddendum.getText();
        taches.executer(() -> consultations.ajouterAddendum(consultationId, texte), this::charger, this::echec);
    }

    @Override
    public void succes(String message) {
        bandeau.succes(message);
    }

    @Override
    public void erreur(String message) {
        montrer(chargement, false);
        bandeau.erreur(message);
    }

    private void echec(Throwable e) {
        erreur(MessagesErreur.message(e));
    }

    private static void montrer(Node n, boolean visible) {
        n.setVisible(visible);
        n.setManaged(visible);
    }
}
