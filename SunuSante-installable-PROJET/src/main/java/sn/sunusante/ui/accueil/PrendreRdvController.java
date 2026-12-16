package sn.sunusante.ui.accueil;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.material2.Material2AL;
import sn.sunusante.domain.RendezVous.CreneauLibre;
import sn.sunusante.domain.RendezVous.JourDisponible;
import sn.sunusante.domain.RendezVous.MedecinOffre;
import sn.sunusante.domain.RendezVous.SpecialiteOffre;
import sn.sunusante.domain.RendezVous.Vue;
import sn.sunusante.service.PatientService.Fiche;
import sn.sunusante.service.ReservationService;
import sn.sunusante.ui.Composants;
import sn.sunusante.ui.composants.Bandeau;
import sn.sunusante.ui.composants.Jauge;
import sn.sunusante.ui.mvc.ControleurFx;
import sn.sunusante.ui.mvc.MessagesErreur;
import sn.sunusante.ui.mvc.Taches;
import sn.sunusante.ui.mvc.Textes;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * Contrôleur « Prendre un rendez-vous » : assistant spécialité → médecin → jour et heure → confirmation. En mode
 * « déplacer » (ou nouvelle date prioritaire, ou suivi à programmer), l'assistant démarre au choix du créneau chez le
 * médecin imposé. Les cinq panneaux sont décrits dans PrendreRdv.fxml ; le contrôleur n'en montre qu'un à la fois.
 */
public final class PrendreRdvController extends ControleurFx {

    private static final DateTimeFormatter JOUR_BOUTON = DateTimeFormatter.ofPattern("EEE d MMM", Locale.FRENCH);

    @FXML
    Label titre, patient, etape, titreMedecins, titreJours, titreHeures;
    @FXML
    Jauge jauge;
    @FXML
    Bandeau bandeau;
    @FXML
    VBox paneSpecialites, paneMedecins, paneCreneaux, paneConfirmation, paneSucces, listeMedecins, blocMotif;
    @FXML
    TextField rechercheSpecialite, motif;
    @FXML
    FlowPane tuiles, jours, heures;
    @FXML
    Button retourCreneaux, continuer, confirmer;
    @FXML
    Label recapQuand, recapMedecin, recapLieu, rdvLibere, consigne;
    @FXML
    Label succesTitre, succesQuand, succesMedecin, succesLieu, succesReference, succesConsigne, succesPrevention;

    private final Fiche fiche;
    private final Vue aReporter;
    private final ReservationService reservation;
    private final NavigationAccueil navigation;
    private final Taches taches;

    // État de l'assistant : les choix faits
    SpecialiteOffre specialite;
    MedecinOffre medecin;
    CreneauLibre creneau;
    List<SpecialiteOffre> specialitesAffichees = List.of();
    List<MedecinOffre> medecinsAffiches = List.of();
    List<CreneauLibre> heuresAffichees = List.of();

    /**
     * @param aReporter     rendez-vous à déplacer, ou null
     * @param medecinImpose médecin déjà choisi (déplacement, reprogrammation, suivi), ou null
     */
    public PrendreRdvController(Fiche fiche, Vue aReporter, MedecinOffre medecinImpose, ReservationService reservation,
                                NavigationAccueil navigation, Taches taches) {
        this.fiche = fiche;
        this.aReporter = aReporter;
        this.medecin = medecinImpose;
        this.reservation = reservation;
        this.navigation = navigation;
        this.taches = taches;
        charger("PrendreRdv.fxml");
        titre.setText(aReporter != null ? "Déplacer le rendez-vous" : "Nouveau rendez-vous");
        patient.setText("Patient : " + fiche.patient().prenom() + " " + fiche.patient().nom() + " ("
                + fiche.dossier().numeroDossier() + ")");
        if (medecin != null) {
            ouvrirCreneaux();
        } else {
            ouvrirSpecialites();
        }
    }

    @FXML
    private void initialize() {
        rechercheSpecialite.textProperty().addListener((o, a, n) -> rechercherSpecialites(n));
    }

    private void etape(int n, String libelle) {
        bandeau.masquer();
        etape.setText("Étape " + n + " sur 4 · " + libelle);
        jauge.remplir(n, "segment-vert");
    }

    private void montrerSeulement(VBox pane) {
        for (VBox p : List.of(paneSpecialites, paneMedecins, paneCreneaux, paneConfirmation, paneSucces)) {
            p.setVisible(p == pane);
            p.setManaged(p == pane);
        }
    }

    // --- 1. Spécialité ----------------------------------------------------------------------------

    private void ouvrirSpecialites() {
        etape(1, "Spécialité");
        montrerSeulement(paneSpecialites);
        rechercherSpecialites("");
        Platform.runLater(rechercheSpecialite::requestFocus);
    }

    /** Recherche par nom de spécialité ou par symptôme (« cœur », « diabète »…). */
    void rechercherSpecialites(String saisie) {
        taches.executer(() -> reservation.specialites(saisie), liste -> {
            specialitesAffichees = liste;
            tuiles.getChildren().clear();
            if (liste.isEmpty()) {
                tuiles.getChildren().add(Composants.discret("Aucune spécialité ne correspond. Essayez un autre mot."));
            }
            for (SpecialiteOffre s : liste) {
                VBox t = new VBox(8, Composants.titreCarte(s.libelle()),
                        Composants.discret(s.description() == null ? "" : s.description()), Composants.ressort(),
                        Composants.pastille(Textes.pluriel(s.nombreMedecins(), "médecin"), "pastille-succes"));
                t.getStyleClass().addAll("carte", "tuile-choix");
                t.setPrefSize(250, 140);
                t.setOnMouseClicked(e -> choisirSpecialite(s));
                tuiles.getChildren().add(t);
            }
        }, this::echec);
    }

    void choisirSpecialite(SpecialiteOffre s) {
        specialite = s;
        ouvrirMedecins();
    }

    @FXML
    void retourSpecialites() {
        ouvrirSpecialites();
    }

    // --- 2. Médecin -------------------------------------------------------------------------------

    private void ouvrirMedecins() {
        etape(2, "Médecin");
        taches.executer(() -> reservation.medecins(specialite.id()), medecins -> {
            medecinsAffiches = medecins;
            titreMedecins.setText(specialite.libelle() + " : choisissez un médecin");
            listeMedecins.getChildren().clear();
            medecins.forEach(m -> listeMedecins.getChildren().add(carteMedecin(m)));
            montrerSeulement(paneMedecins);
        }, this::echec);
    }

    private VBox carteMedecin(MedecinOffre m) {
        VBox infos = new VBox(4, Composants.titreCarte(m.nomComplet()), Composants.ligneIcone(Material2AL.LOCAL_HOSPITAL, m.lieu()));
        if (m.presentation() != null) {
            infos.getChildren().add(Composants.discret(m.presentation()));
        }
        HBox.setHgrow(infos, Priority.ALWAYS);
        VBox droite = new VBox(8);
        droite.setAlignment(Pos.CENTER_RIGHT);
        if (m.prochaineDisponibilite() != null) {
            Label quand = new Label(Textes.capitaliser(Textes.JOUR_MOIS.format(m.prochaineDisponibilite())) + " à "
                    + Textes.HEURE.format(m.prochaineDisponibilite()));
            quand.getStyleClass().add("valeur-forte");
            Button choisir = Composants.primaire("Voir les créneaux");
            choisir.setDefaultButton(false);
            choisir.setMaxWidth(220);
            choisir.setOnAction(e -> choisirMedecin(m));
            droite.getChildren().addAll(Composants.discret("Prochaine disponibilité"), quand, choisir);
        } else {
            droite.getChildren().add(Composants.pastille("Aucun créneau disponible pour le moment", "pastille-neutre"));
        }
        HBox h = new HBox(20, infos, droite);
        h.setAlignment(Pos.CENTER_LEFT);
        return Composants.carte(h);
    }

    void choisirMedecin(MedecinOffre m) {
        medecin = m;
        ouvrirCreneaux();
    }

    // --- 3. Jour et heure -------------------------------------------------------------------------

    private boolean retourVersLaFiche() {
        return aReporter != null || specialite == null;
    }

    private void ouvrirCreneaux() {
        etape(3, "Jour et heure");
        choisirCreneau(null);
        titreJours.setText(medecin.nomComplet() + " — choisissez un jour");
        retourCreneaux.setText(retourVersLaFiche() ? "← Retour à la fiche" : "← Changer de médecin");
        jours.getChildren().clear();
        heures.getChildren().clear();
        titreHeures.setText("");
        montrerSeulement(paneCreneaux);
        taches.executer(() -> reservation.joursDisponibles(medecin.id()), this::afficherJours, this::echec);
    }

    private void afficherJours(List<JourDisponible> liste) {
        jours.getChildren().clear();
        if (liste.isEmpty()) {
            jours.getChildren().add(Composants.discret("Ce médecin n'a plus de créneau libre pour le moment. "
                    + "Proposez un autre médecin de la même spécialité, ou de rappeler dans quelques jours."));
            return;
        }
        ToggleGroup groupe = new ToggleGroup();
        for (JourDisponible j : liste) {
            ToggleButton b = new ToggleButton(Textes.capitaliser(JOUR_BOUTON.format(j.date())) + "\n"
                    + Textes.pluriel(j.creneaux(), "place"));
            b.getStyleClass().add("bouton-jour");
            b.setToggleGroup(groupe);
            b.setOnAction(e -> {
                b.setSelected(true);
                choisirJour(j.date());
            });
            jours.getChildren().add(b);
        }
        ((ToggleButton) jours.getChildren().get(0)).setSelected(true);
        choisirJour(liste.get(0).date()); // les heures du premier jour sont affichées d'office
    }

    @FXML
    void retourDepuisCreneaux() {
        if (retourVersLaFiche()) {
            retourFiche();
        } else {
            ouvrirMedecins();
        }
    }

    void choisirJour(LocalDate jour) {
        choisirCreneau(null);
        taches.executer(() -> reservation.creneauxDuJour(medecin.id(), jour), liste -> {
            heuresAffichees = liste;
            titreHeures.setText("Heures libres le " + Textes.JOUR_LONG.format(jour));
            heures.getChildren().clear();
            if (liste.isEmpty()) {
                heures.getChildren().add(Composants.discret("Plus de place ce jour-là."));
            }
            ToggleGroup groupe = new ToggleGroup();
            for (CreneauLibre c : liste) {
                ToggleButton b = new ToggleButton(Textes.HEURE.format(c.debut()));
                b.getStyleClass().add("bouton-heure");
                b.setToggleGroup(groupe);
                b.setOnAction(e -> choisirCreneau(b.isSelected() ? c : null));
                heures.getChildren().add(b);
            }
        }, this::echec);
    }

    /** @param c créneau coché, ou null si l'agent a décoché l'heure : « Continuer » reste grisé sans heure. */
    void choisirCreneau(CreneauLibre c) {
        creneau = c;
        continuer.setDisable(c == null);
    }

    @FXML
    void continuer() {
        if (creneau == null) {
            return;
        }
        etape(4, "Confirmation");
        boolean deplacement = aReporter != null;
        recapQuand.setText(Textes.jourEtHeure(creneau.debut()));
        recapMedecin.setText(medecin.nomComplet() + " · " + medecin.specialite());
        recapLieu.setText(creneau.lieu());
        montrer(blocMotif, !deplacement);
        rdvLibere.setText(deplacement ? "Le rendez-vous actuel du " + Textes.JOUR_LONG.format(aReporter.debut()) + " à "
                + Textes.HEURE.format(aReporter.debut()) + " sera libéré." : "");
        montrer(rdvLibere, deplacement);
        consigne.setText("À dire au patient : " + reservation.consigneJourJ());
        confirmer.setText(deplacement ? "Confirmer le nouveau créneau" : "Confirmer le rendez-vous");
        confirmer.setDisable(false);
        montrerSeulement(paneConfirmation);
    }

    @FXML
    void retourCreneauxDepuisConfirmation() {
        ouvrirCreneaux();
    }

    // --- 4. Confirmation --------------------------------------------------------------------------

    @FXML
    void confirmer() {
        confirmer.setDisable(true);
        long creneauId = creneau.id();
        String motifSaisi = motif.getText();
        taches.executer(() -> aReporter != null ? reservation.reporter(aReporter.id(), creneauId)
                        : reservation.reserver(fiche.patient().id(), creneauId, motifSaisi),
                this::termine,
                e -> {
                    confirmer.setDisable(false);
                    if (ReservationService.CRENEAU_PRIS.equals(e.getMessage())) {
                        ouvrirCreneaux(); // quelqu'un l'a pris entre-temps : on repropose les heures libres
                    }
                    bandeau.erreur(MessagesErreur.message(e));
                });
    }

    private void termine(Vue v) {
        etape.setText("Terminé");
        jauge.remplir(4, "segment-vert");
        succesTitre.setText(aReporter != null ? "Rendez-vous déplacé" : "Rendez-vous confirmé");
        succesQuand.setText(Textes.jourEtHeure(v.debut()));
        succesMedecin.setText(v.medecin() + " · " + v.specialite());
        succesLieu.setText(v.lieu() + ", " + v.etablissement() + (v.localisation() != null ? " — " + v.localisation() : ""));
        succesReference.setText(v.reference());
        succesConsigne.setText("À dire au patient : " + reservation.consigneJourJ());
        succesPrevention.setText(switch (fiche.patient().preferenceContact()) {
            case EMAIL -> "Une confirmation part par email ; un rappel sera envoyé la veille.";
            case SMS -> "Une confirmation part par SMS ; un rappel sera envoyé la veille.";
            case APPEL -> "Le patient sera appelé la veille par l'accueil (liste « Appels à passer »).";
        });
        montrerSeulement(paneSucces);
    }

    @FXML
    void retourFiche() {
        navigation.fiche(fiche.patient().id(), null);
    }

    private void echec(Throwable e) {
        bandeau.erreur(MessagesErreur.message(e));
    }

    private static void montrer(Node n, boolean visible) {
        n.setVisible(visible);
        n.setManaged(visible);
    }
}
