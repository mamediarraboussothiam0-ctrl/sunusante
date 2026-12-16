package sn.sunusante.controller;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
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
import sn.sunusante.Contexte;
import sn.sunusante.model.Medical.Consultation;
import sn.sunusante.model.Medical.DossierMedical;
import sn.sunusante.model.Medical.Prescription;
import sn.sunusante.model.Medical.Saisie;
import sn.sunusante.model.RendezVous.CreneauLibre;

import java.util.ArrayList;
import java.util.List;

/** Contrôleur de Consultation.fxml : saisie (brouillon enregistré automatiquement), clôture, lecture et addenda. */
public final class ConsultationController {

    private final Contexte ctx;
    private long consultationId;
    private Runnable retour;
    private final List<TextField[]> ordonnance = new ArrayList<>();
    private boolean modifie;
    private Timeline autoSauvegarde;

    @FXML private VBox page;
    @FXML private Button retourJournee;
    @FXML private Bandeau bandeau;
    @FXML private VBox zoneBandeauPatient;
    @FXML private HBox corps;
    @FXML private VBox zoneColonne;
    @FXML private ProgressIndicator chargement;

    @FXML private VBox formulaire;
    @FXML private TextField motif;
    @FXML private TextArea observations;
    @FXML private TextArea diagnostic;
    @FXML private TextArea traitement;
    @FXML private TextArea conclusion;
    @FXML private TextArea recommandations;
    @FXML private VBox lignesOrdonnance;
    @FXML private CheckBox suivi;
    @FXML private ComboBox<CreneauLibre> creneauSuivi;
    /** Délai de suivi (en semaines) : le rendez-vous est fixé tout de suite sur le premier créneau libre à partir de cette date. */
    @FXML private ComboBox<Integer> delaiSuivi;
    @FXML private Button enregistrer;
    @FXML private Button cloturer;
    @FXML private Label etatEnregistrement;

    @FXML private VBox lecture;
    @FXML private VBox carteLecture;
    @FXML private Label titreLecture;
    @FXML private Label medecinLecture;
    @FXML private VBox carteAddenda;
    @FXML private TextArea texteAddendum;
    @FXML private Button ajouterAddendum;

    public ConsultationController(Contexte ctx) {
        this.ctx = ctx;
    }

    @FXML
    private void initialize() {
        for (TextInputControl t : List.of(motif, observations, diagnostic, traitement, conclusion, recommandations)) {
            t.textProperty().addListener((o, a, n) -> modifie = true);
        }
        suivi.selectedProperty().addListener((o, a, n) -> modifie = true);

        creneauSuivi.setConverter(new StringConverter<>() {
            @Override
            public String toString(CreneauLibre x) {
                return x == null ? "" : Formats.capitaliser(Formats.JOUR_MOIS.format(x.debut())) + " à " + Formats.HEURE.format(x.debut())
                        + " — " + x.lieu();
            }

            @Override
            public CreneauLibre fromString(String t) {
                return null;
            }
        });
        creneauSuivi.disableProperty().bind(suivi.selectedProperty().not());
        delaiSuivi.getItems().setAll(2, 4, 6, 8, 13, 26, 52);
        delaiSuivi.setConverter(new StringConverter<>() {
            @Override
            public String toString(Integer semaines) {
                if (semaines == null) {
                    return "";
                }
                return switch (semaines) {
                    case 2 -> "15 jours";
                    case 4 -> "1 mois";
                    case 8 -> "2 mois";
                    case 13 -> "3 mois";
                    case 26 -> "6 mois";
                    case 52 -> "1 an";
                    default -> semaines + " semaines";
                };
            }

            @Override
            public Integer fromString(String t) {
                return null;
            }
        });
        delaiSuivi.disableProperty().bind(suivi.selectedProperty().not());
        // Les deux choix s'excluent : un créneau précis, OU un délai (premier créneau libre à partir de cette date)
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
        suivi.selectedProperty().addListener((o, a, oui) -> {
            if (oui && creneauSuivi.getItems().isEmpty()) {
                chargerCreneauxSuivi();
            }
        });
        // Arrêt de l'enregistrement automatique quand la page quitte l'écran (navigation, déconnexion)
        page.sceneProperty().addListener((o, a, scene) -> {
            if (scene == null && autoSauvegarde != null) {
                autoSauvegarde.stop();
            }
        });
    }

    /** Ouvre la consultation ; {@code retour} est exécuté en la quittant. */
    void ouvrir(long consultationId, Runnable retour) {
        this.consultationId = consultationId;
        this.retour = retour;
        charger();
    }

    private record Donnees(Consultation consultation, DossierMedical dossier) {
    }

    private void charger() {
        afficherSeulement(chargement);
        Async.executer(null, () -> {
            Consultation c = ctx.consultations.consultation(consultationId);
            return new Donnees(c, ctx.consultations.dossier(c.dossierId()));
        }, this::afficher, e -> {
            afficherSeulement(bandeau);
            bandeau.erreur(Async.message(e));
        });
    }

    /** Montre uniquement ce nœud de la page (chargement en cours, ou erreur). */
    private void afficherSeulement(Node noeud) {
        for (Node n : List.of(retourJournee, zoneBandeauPatient, corps, chargement)) {
            n.setVisible(n == noeud);
            n.setManaged(n == noeud);
        }
    }

    private void afficher(Donnees d) {
        Consultation c = d.consultation();
        Vues.Vue<DossierColonneController> colonne = Vues.charger("DossierColonne", ctx);
        colonne.controleur().afficher(d.dossier(), null, this::charger, bandeau);
        zoneColonne.getChildren().setAll(colonne.racine());
        Vues.Vue<DossierBandeauController> bandeauPatient = Vues.charger("DossierBandeau", ctx);
        bandeauPatient.controleur().afficher(d.dossier(), this::charger, bandeau);
        zoneBandeauPatient.getChildren().setAll(bandeauPatient.racine());

        boolean modifiable = c.modifiable();
        formulaire.setVisible(modifiable);
        formulaire.setManaged(modifiable);
        lecture.setVisible(!modifiable);
        lecture.setManaged(!modifiable);
        if (modifiable) {
            remplirFormulaire(c);
        } else {
            remplirLecture(c);
        }
        for (Node n : List.of(retourJournee, zoneBandeauPatient, corps)) {
            n.setVisible(true);
            n.setManaged(true);
        }
        chargement.setVisible(false);
        chargement.setManaged(false);
        if (modifiable) {
            demarrerAutoSauvegarde();
        }
    }

    // --- Saisie -----------------------------------------------------------------------------------

    private void remplirFormulaire(Consultation c) {
        Saisie s = c.saisie();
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
        if (suivi.isSelected()) {
            chargerCreneauxSuivi();
        }
    }

    private void chargerCreneauxSuivi() {
        Async.executer(null, () -> ctx.consultations.creneauxPourSuivi(120),
                l -> creneauSuivi.getItems().setAll(l), e -> bandeau.erreur(Async.message(e)));
    }

    @FXML
    private void ajouterMedicament() {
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

    @FXML
    private void enregistrer() {
        sauvegarder(enregistrer, true);
    }

    private void sauvegarder(Button bouton, boolean manuel) {
        modifie = false;
        Saisie s = saisie();
        Async.executer(bouton, () -> ctx.consultations.enregistrer(consultationId, s),
                quand -> etatEnregistrement.setText((manuel ? "Enregistré" : "Enregistré automatiquement") + " à "
                        + Formats.HEURE.format(quand)),
                e -> {
                    modifie = true;
                    bandeau.erreur(Async.message(e));
                });
    }

    private void demarrerAutoSauvegarde() {
        if (autoSauvegarde != null) {
            return; // déjà en marche (rechargement de la page après un ajout au dossier)
        }
        autoSauvegarde = new Timeline(new KeyFrame(Duration.seconds(30), e -> {
            if (modifie) {
                sauvegarder(null, false);
            }
        }));
        autoSauvegarde.setCycleCount(Timeline.INDEFINITE);
        autoSauvegarde.play();
    }

    @FXML
    private void cloturer() {
        CreneauLibre c = suivi.isSelected() ? creneauSuivi.getValue() : null;
        Integer delai = suivi.isSelected() && c == null ? delaiSuivi.getValue() : null;
        String texte = "Après clôture, la consultation ne pourra plus être modifiée (seulement complétée par un addendum)."
                + (c != null ? "\n\nRendez-vous de suivi : " + Formats.JOUR_LONG.format(c.debut()) + " à " + Formats.HEURE.format(c.debut())
                + ". Le patient sera prévenu." : "")
                + (delai != null ? "\n\nRendez-vous de suivi dans " + delaiSuivi.getConverter().toString(delai)
                + " : il sera fixé tout de suite sur votre premier créneau libre à partir de cette date." : "");
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, texte, new ButtonType("Clôturer"), ButtonType.CANCEL);
        a.setTitle("Confirmation");
        a.setHeaderText("Clôturer la consultation ?");
        if (a.showAndWait().filter(b -> b.getText().equals("Clôturer")).isEmpty()) {
            return;
        }
        Saisie s = saisie();
        Async.executer(cloturer, () -> {
            Long suivi = ctx.consultations.cloturer(consultationId, s, c == null ? null : c.id(), delai);
            return suivi == null ? null : ctx.consultations.debutSuivi(suivi);
        }, debutSuivi -> {
            if (autoSauvegarde != null) {
                autoSauvegarde.stop();
            }
            if (debutSuivi != null) {
                // Le patient est devant le médecin : il lui donne la date tout de suite
                Alert info = new Alert(Alert.AlertType.INFORMATION, "Rendez-vous de suivi fixé le "
                        + Formats.JOUR_LONG.format(debutSuivi) + " à " + Formats.HEURE.format(debutSuivi)
                        + ".\n\nDonnez cette date au patient ; il recevra aussi un rappel la veille.");
                info.setTitle("Rendez-vous de suivi");
                info.setHeaderText("Suivi fixé");
                info.showAndWait();
            }
            retour.run();
        }, e -> bandeau.erreur(Async.message(e)));
    }

    @FXML
    private void quitter() {
        if (modifie) {
            sauvegarder(null, false);
        }
        retour.run();
    }

    // --- Lecture (consultation clôturée) ----------------------------------------------------------

    private void remplirLecture(Consultation c) {
        Saisie s = c.saisie();
        titreLecture.setText("Consultation du " + Formats.JOUR_LONG.format(c.debut()));
        medecinLecture.setText(c.medecin());
        carteLecture.getChildren().remove(1, carteLecture.getChildren().size());
        ajouter(carteLecture, "Motif", s.motif());
        ajouter(carteLecture, "Observations", s.observations());
        ajouter(carteLecture, "Diagnostic", s.diagnostic());
        ajouter(carteLecture, "Traitement", s.traitement());
        ajouter(carteLecture, "Conclusion", s.conclusion());
        ajouter(carteLecture, "Recommandations au patient", s.recommandations());
        if (!s.prescriptions().isEmpty()) {
            StringBuilder b = new StringBuilder();
            s.prescriptions().forEach(p -> b.append("• ").append(p.medicament()).append(" — ").append(p.posologie())
                    .append(p.duree() != null ? " — " + p.duree() : "").append('\n'));
            ajouter(carteLecture, "Ordonnance", b.toString().strip());
        }
        carteLecture.getChildren().add(Composants.pastille("Clôturée", "pastille-neutre"));

        // Addenda existants : entre le titre (premier élément) et la zone de saisie (deux derniers éléments)
        int fin = carteAddenda.getChildren().size() - 2;
        carteAddenda.getChildren().remove(1, fin);
        List<Node> addenda = new ArrayList<>();
        c.addenda().forEach(a -> addenda.add(Composants.texte(Formats.DATE_COURTE.format(a.date()) + " "
                + Formats.HEURE.format(a.date()) + " — " + a.medecin() + " : " + a.texte())));
        carteAddenda.getChildren().addAll(1, addenda);
        texteAddendum.clear();
    }

    @FXML
    private void ajouterAddendum() {
        Async.executer(ajouterAddendum, () -> {
            ctx.consultations.ajouterAddendum(consultationId, texteAddendum.getText());
            return null;
        }, ok -> charger(), err -> bandeau.erreur(Async.message(err)));
    }

    private static void ajouter(VBox v, String libelle, String valeur) {
        if (valeur == null || valeur.isBlank()) {
            return;
        }
        Label l = new Label(libelle);
        l.getStyleClass().add("libelle");
        v.getChildren().addAll(l, Composants.texte(valeur));
    }
}
