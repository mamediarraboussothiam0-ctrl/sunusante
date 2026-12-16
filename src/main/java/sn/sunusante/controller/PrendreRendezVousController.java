package sn.sunusante.controller;

import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.material2.Material2AL;
import sn.sunusante.Contexte;
import sn.sunusante.model.RendezVous.CreneauLibre;
import sn.sunusante.model.RendezVous.JourDisponible;
import sn.sunusante.model.RendezVous.MedecinOffre;
import sn.sunusante.model.RendezVous.SpecialiteOffre;
import sn.sunusante.model.RendezVous.Vue;
import sn.sunusante.service.PatientService.Fiche;
import sn.sunusante.service.ParametreService;
import sn.sunusante.service.ReservationService;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/** Contrôleur de PrendreRendezVous.fxml : l'assistant spécialité → médecin → jour et heure → confirmation. */
public final class PrendreRendezVousController {

    private static final DateTimeFormatter JOUR_BOUTON = DateTimeFormatter.ofPattern("EEE d MMM", Locale.FRENCH);

    private final Contexte ctx;
    private final EspaceAccueilController espace;

    private Fiche fiche;
    private Vue aReporter;
    private SpecialiteOffre specialite;
    private MedecinOffre medecin;
    private CreneauLibre creneau;
    private ChangeListener<String> ecouteRecherche;

    @FXML private Label titre;
    @FXML private Label patient;
    @FXML private Label etape;
    @FXML private Jauge jauge;
    @FXML private Bandeau bandeau;

    @FXML private VBox etapeSpecialite;
    @FXML private TextField rechercheSpecialite;
    @FXML private FlowPane tuiles;

    @FXML private VBox etapeMedecin;
    @FXML private Label titreMedecins;
    @FXML private VBox listeMedecins;

    @FXML private VBox etapeCreneau;
    @FXML private Button retourCreneau;
    @FXML private Label titreJours;
    @FXML private FlowPane jours;
    @FXML private Label titreHeures;
    @FXML private FlowPane heures;
    @FXML private Button continuer;

    @FXML private VBox etapeConfirmation;
    @FXML private Label recapQuand;
    @FXML private Label recapMedecin;
    @FXML private Label recapLieu;
    @FXML private VBox blocMotif;
    @FXML private TextField motif;
    @FXML private Label liberation;
    @FXML private Label consigne;
    @FXML private Button confirmer;

    @FXML private VBox etapeSucces;
    @FXML private Label succesTitre;
    @FXML private Label succesQuand;
    @FXML private Label succesMedecin;
    @FXML private Label succesLieu;
    @FXML private Label succesReference;
    @FXML private Label succesConsigne;
    @FXML private Label succesPrevenu;
    @FXML private Button retourSucces;

    public PrendreRendezVousController(Contexte ctx, EspaceAccueilController espace) {
        this.ctx = ctx;
        this.espace = espace;
    }

    @FXML
    private void initialize() {
        // Chaque bouton principal ne répond à la touche Entrée que dans son étape.
        continuer.defaultButtonProperty().bind(etapeCreneau.visibleProperty());
        confirmer.defaultButtonProperty().bind(etapeConfirmation.visibleProperty());
        retourSucces.defaultButtonProperty().bind(etapeSucces.visibleProperty());
    }

    /**
     * @param aReporter rendez-vous à déplacer, ou null
     * @param medecinImpose médecin déjà choisi (déplacement, reprogrammation), ou null
     */
    void demarrer(Fiche fiche, Vue aReporter, MedecinOffre medecinImpose) {
        this.fiche = fiche;
        this.aReporter = aReporter;
        titre.setText(aReporter != null ? "Déplacer le rendez-vous" : "Nouveau rendez-vous");
        patient.setText("Patient : " + fiche.patient().prenom() + " " + fiche.patient().nom()
                + " (" + fiche.dossier().numeroDossier() + ")");
        if (medecinImpose != null) {
            medecin = medecinImpose;
            etapeCreneau();
        } else {
            etapeSpecialite();
        }
    }

    @FXML
    private void retourFiche() {
        espace.ouvrirFiche(fiche.patient().id(), null);
    }

    private void progression(int n, String libelle, VBox etapeAffichee) {
        bandeau.masquer();
        etape.setText("Étape " + n + " sur 4 · " + libelle);
        jauge.remplir(n, "segment-vert");
        afficherSeulement(etapeAffichee);
    }

    private void afficherSeulement(VBox etapeAffichee) {
        for (VBox v : List.of(etapeSpecialite, etapeMedecin, etapeCreneau, etapeConfirmation, etapeSucces)) {
            v.setVisible(v == etapeAffichee);
            v.setManaged(v == etapeAffichee);
        }
    }

    // --- 1. Spécialité ----------------------------------------------------------------------------

    @FXML
    private void etapeSpecialite() {
        progression(1, "Spécialité", etapeSpecialite);
        if (ecouteRecherche != null) {
            rechercheSpecialite.textProperty().removeListener(ecouteRecherche);
        }
        rechercheSpecialite.clear();
        tuiles.getChildren().clear();
        ecouteRecherche = (o, a, n) -> chargerSpecialites();
        rechercheSpecialite.textProperty().addListener(ecouteRecherche);
        chargerSpecialites();
        Platform.runLater(rechercheSpecialite::requestFocus);
    }

    private void chargerSpecialites() {
        Async.executer(null, () -> ctx.reservation.specialites(rechercheSpecialite.getText()), liste -> {
            tuiles.getChildren().clear();
            if (liste.isEmpty()) {
                tuiles.getChildren().add(Composants.discret("Aucune spécialité ne correspond. Essayez un autre mot."));
            }
            liste.forEach(s -> tuiles.getChildren().add(tuileSpecialite(s)));
        }, this::erreur);
    }

    private Node tuileSpecialite(SpecialiteOffre s) {
        Label libelle = new Label(s.libelle());
        libelle.getStyleClass().add("titre-carte");
        Label description = Composants.discret(s.description() == null ? "" : s.description());
        Label nb = Composants.pastille(s.nombreMedecins() + " médecin" + (s.nombreMedecins() > 1 ? "s" : ""), "pastille-succes");
        VBox t = new VBox(8, libelle, description, Composants.ressort(), nb);
        t.getStyleClass().addAll("carte", "tuile-choix");
        t.setPrefSize(250, 140);
        t.setOnMouseClicked(e -> {
            specialite = s;
            etapeMedecin();
        });
        return t;
    }

    // --- 2. Médecin -------------------------------------------------------------------------------

    private void etapeMedecin() {
        progression(2, "Médecin", etapeMedecin);
        titreMedecins.setText(specialite.libelle() + " : choisissez un médecin");
        listeMedecins.getChildren().setAll(new ProgressIndicator());
        Async.executer(null, () -> ctx.reservation.medecins(specialite.id()), medecins -> {
            listeMedecins.getChildren().clear();
            medecins.forEach(m -> listeMedecins.getChildren().add(carteMedecin(m)));
        }, this::erreur);
    }

    private Node carteMedecin(MedecinOffre m) {
        Label nom = new Label(m.nomComplet());
        nom.getStyleClass().add("titre-carte");
        VBox infos = new VBox(4, nom, ligneIcone(Material2AL.LOCAL_HOSPITAL, m.lieu()));
        if (m.presentation() != null) {
            infos.getChildren().add(Composants.discret(m.presentation()));
        }
        HBox.setHgrow(infos, Priority.ALWAYS);
        VBox droite = new VBox(8);
        droite.setAlignment(Pos.CENTER_RIGHT);
        if (m.prochaineDisponibilite() != null) {
            droite.getChildren().add(Composants.discret("Prochaine disponibilité"));
            Label quand = new Label(Formats.capitaliser(Formats.JOUR_MOIS.format(m.prochaineDisponibilite()))
                    + " à " + Formats.HEURE.format(m.prochaineDisponibilite()));
            quand.getStyleClass().add("valeur-forte");
            Button choisir = Composants.primaire("Voir les créneaux");
            choisir.setDefaultButton(false);
            choisir.setMaxWidth(220);
            choisir.setOnAction(e -> {
                medecin = m;
                etapeCreneau();
            });
            droite.getChildren().addAll(quand, choisir);
        } else {
            droite.getChildren().add(Composants.pastille("Aucun créneau disponible pour le moment", "pastille-neutre"));
        }
        HBox h = new HBox(20, infos, droite);
        h.setAlignment(Pos.CENTER_LEFT);
        return Composants.carte(h);
    }

    // --- 3. Jour et heure -------------------------------------------------------------------------

    @FXML
    private void etapeCreneau() {
        progression(3, "Jour et heure", etapeCreneau);
        retourCreneau.setText(aReporter != null || specialite == null ? "← Retour à la fiche" : "← Changer de médecin");
        titreJours.setText(medecin.nomComplet() + " — choisissez un jour");
        titreHeures.setText("");
        jours.getChildren().clear();
        heures.getChildren().clear();
        continuer.setDisable(true);
        creneau = null;

        Async.executer(null, () -> ctx.reservation.joursDisponibles(medecin.id()), liste -> {
            jours.getChildren().clear();
            if (liste.isEmpty()) {
                jours.getChildren().add(Composants.discret("Ce médecin n'a plus de créneau libre pour le moment. "
                        + "Proposez un autre médecin de la même spécialité, ou de rappeler dans quelques jours."));
                return;
            }
            ToggleGroup groupe = new ToggleGroup();
            for (JourDisponible j : liste) {
                ToggleButton b = new ToggleButton(Formats.capitaliser(JOUR_BOUTON.format(j.date())) + "\n"
                        + j.creneaux() + " place" + (j.creneaux() > 1 ? "s" : ""));
                b.getStyleClass().add("bouton-jour");
                b.setToggleGroup(groupe);
                b.setOnAction(e -> {
                    b.setSelected(true);
                    afficherHeures(j.date());
                });
                jours.getChildren().add(b);
            }
            ((ToggleButton) jours.getChildren().get(0)).setSelected(true);
            afficherHeures(liste.get(0).date());
        }, this::erreur);
    }

    @FXML
    private void retourDepuisCreneau() {
        if (aReporter != null || specialite == null) {
            retourFiche();
        } else {
            etapeMedecin();
        }
    }

    private void afficherHeures(LocalDate jour) {
        titreHeures.setText("Heures libres le " + Formats.JOUR_LONG.format(jour));
        heures.getChildren().setAll(new ProgressIndicator());
        creneau = null;
        continuer.setDisable(true);
        Async.executer(null, () -> ctx.reservation.creneauxDuJour(medecin.id(), jour), liste -> {
            heures.getChildren().clear();
            ToggleGroup groupe = new ToggleGroup();
            for (CreneauLibre c : liste) {
                ToggleButton b = new ToggleButton(Formats.HEURE.format(c.debut()));
                b.getStyleClass().add("bouton-heure");
                b.setToggleGroup(groupe);
                b.setOnAction(e -> {
                    creneau = b.isSelected() ? c : null;
                    continuer.setDisable(creneau == null);
                });
                heures.getChildren().add(b);
            }
            if (liste.isEmpty()) {
                heures.getChildren().add(Composants.discret("Plus de place ce jour-là."));
            }
        }, this::erreur);
    }

    // --- 4. Confirmation --------------------------------------------------------------------------

    @FXML
    private void etapeConfirmation() {
        progression(4, "Confirmation", etapeConfirmation);
        recapQuand.setText(Formats.capitaliser(Formats.JOUR_LONG.format(creneau.debut())) + " à "
                + Formats.HEURE.format(creneau.debut()));
        recapMedecin.setText(medecin.nomComplet() + " · " + medecin.specialite());
        recapLieu.setText(creneau.lieu());
        motif.clear();
        boolean deplacement = aReporter != null;
        blocMotif.setVisible(!deplacement);
        blocMotif.setManaged(!deplacement);
        liberation.setVisible(deplacement);
        liberation.setManaged(deplacement);
        if (deplacement) {
            liberation.setText("Le rendez-vous actuel du " + Formats.JOUR_LONG.format(aReporter.debut()) + " à "
                    + Formats.HEURE.format(aReporter.debut()) + " sera libéré.");
        }
        consigne.setText("À dire au patient : " + ctx.reservation.consigneJourJ());
        confirmer.setText(deplacement ? "Confirmer le nouveau créneau" : "Confirmer le rendez-vous");
    }

    @FXML
    private void confirmer() {
        Async.executer(confirmer,
                () -> aReporter != null ? ctx.reservation.reporter(aReporter.id(), creneau.id())
                        : ctx.reservation.reserver(fiche.patient().id(), creneau.id(), motif.getText()),
                this::succes,
                erreur -> {
                    if (ReservationService.CRENEAU_PRIS.equals(erreur.getMessage())) {
                        etapeCreneau();
                    }
                    bandeau.erreur(Async.message(erreur));
                });
    }

    // --- Succès -----------------------------------------------------------------------------------

    private void succes(Vue v) {
        etape.setText("Terminé");
        jauge.remplir(4, "segment-vert");
        succesTitre.setText(aReporter != null ? "Rendez-vous déplacé" : "Rendez-vous confirmé");
        succesQuand.setText(Formats.capitaliser(Formats.JOUR_LONG.format(v.debut())) + " à " + Formats.HEURE.format(v.debut()));
        succesMedecin.setText(v.medecin() + " · " + v.specialite());
        succesLieu.setText(v.lieu() + ", " + v.etablissement() + (v.localisation() != null ? " — " + v.localisation() : ""));
        succesReference.setText(v.reference());
        succesConsigne.setText("À dire au patient : " + ctx.reservation.consigneJourJ());
        // Pas de rappel pour un rendez-vous réservé dans la fenêtre du rappel (règle du RappelService)
        long heuresAvant = java.time.Duration.between(java.time.LocalDateTime.now(ctx.horloge), v.debut()).toHours();
        boolean rappelVeille = heuresAvant >= ctx.parametres.entier(ParametreService.RAPPEL_1_H, 24);
        boolean rappelJourJ = heuresAvant >= ctx.parametres.entier(ParametreService.RAPPEL_2_H, 3);
        succesPrevenu.setText(switch (fiche.patient().preferenceContact()) {
            case EMAIL -> "Une confirmation est envoyée au patient par email ; "
                    + (rappelVeille ? "un rappel lui sera envoyé la veille."
                    : rappelJourJ ? "le rendez-vous étant proche, un rappel lui sera envoyé quelques heures avant."
                    : "le rendez-vous étant très proche, il n'y aura pas de rappel.");
            case APPEL -> rappelVeille
                    ? "Le patient sera appelé la veille par l'accueil (liste « Appels à passer »)."
                    : "Le rendez-vous est dans moins de 24 heures : il n'y aura pas d'appel de rappel, "
                    + "donnez-lui la date et l'heure dès maintenant.";
        });
        afficherSeulement(etapeSucces);
    }

    // --- Utilitaires ------------------------------------------------------------------------------

    private static HBox ligneIcone(org.kordamp.ikonli.Ikon icone, String texte) {
        Label l = new Label(texte);
        l.setWrapText(true);
        l.getStyleClass().add("valeur");
        HBox h = new HBox(10, Composants.icone(icone, 20), l);
        h.setAlignment(Pos.CENTER_LEFT);
        return h;
    }

    private void erreur(Throwable e) {
        bandeau.erreur(Async.message(e));
    }
}
