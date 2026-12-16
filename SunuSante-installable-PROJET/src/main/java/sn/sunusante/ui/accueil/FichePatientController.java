package sn.sunusante.ui.accueil;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import sn.sunusante.domain.Enumerations.PreferenceContact;
import sn.sunusante.domain.Exceptions.ValidationException;
import sn.sunusante.domain.Patient;
import sn.sunusante.domain.RendezVous.MedecinOffre;
import sn.sunusante.domain.RendezVous.Statut;
import sn.sunusante.domain.RendezVous.Vue;
import sn.sunusante.domain.Telephone;
import sn.sunusante.repository.RendezVousRepository.SuiviAProgrammer;
import sn.sunusante.service.PatientService;
import sn.sunusante.service.PatientService.Fiche;
import sn.sunusante.service.ReservationService;
import sn.sunusante.ui.Composants;
import sn.sunusante.ui.composants.Bandeau;
import sn.sunusante.ui.composants.Champ;
import sn.sunusante.ui.mvc.ControleurFx;
import sn.sunusante.ui.mvc.Dialogues;
import sn.sunusante.ui.mvc.MessagesErreur;
import sn.sunusante.ui.mvc.Taches;
import sn.sunusante.ui.mvc.Textes;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * Contrôleur « Fiche patient » (accueil) : identité, coordonnées et préférence de contact (lecture / modification),
 * rendez-vous à venir et passés, suivis à programmer. Il décide quelles actions sont possibles sur chaque rendez-vous.
 * Vue : FichePatient.fxml.
 */
public final class FichePatientController extends ControleurFx {

    /** Ce que l'agent peut faire sur un rendez-vous de la fiche. */
    enum ActionRdv { DEPLACER_OU_ANNULER, NOUVELLE_DATE, AUCUNE }

    private record Donnees(Fiche fiche, List<Vue> rendezVous, List<SuiviAProgrammer> suivis) {
    }

    @FXML
    Bandeau bandeau;
    @FXML
    ProgressIndicator chargement;
    @FXML
    VBox contenu, blocDossier, carteLecture, carteEdition, listeAVenir, listePasses;
    @FXML
    Label nomComplet, identite, numeroDossier, lTelephone, lEmail, lPreference, lAdresse, lUrgence;
    @FXML
    TextField telephone, email, commune, adresse;
    @FXML
    ComboBox<PreferenceContact> preference;
    @FXML
    Champ cTelephone, cEmail, cPreference, cCommune, cAdresse;

    private final long patientId;
    private final PatientService patients;
    private final ReservationService reservation;
    private final NavigationAccueil navigation;
    private final Taches taches;
    private final Dialogues dialogues;
    private final Clock horloge;
    private final List<Node> entetes = new ArrayList<>();
    private Map<String, Champ> champsContact;
    private Fiche fiche;

    /** @param message message de succès à afficher (ex. dossier créé), ou null */
    public FichePatientController(long patientId, String message, PatientService patients, ReservationService reservation,
                                  NavigationAccueil navigation, Taches taches, Dialogues dialogues, Clock horloge) {
        this.patientId = patientId;
        this.patients = patients;
        this.reservation = reservation;
        this.navigation = navigation;
        this.taches = taches;
        this.dialogues = dialogues;
        this.horloge = horloge;
        charger("FichePatient.fxml");
        if (message != null) {
            bandeau.succes(message);
        }
        charger();
    }

    @FXML
    private void initialize() {
        preference.getItems().setAll(PreferenceContact.values());
        champsContact = Map.of("telephone", cTelephone, "email", cEmail, "preference", cPreference,
                "commune", cCommune, "adresse", cAdresse);
        entetes.add(listeAVenir.getChildren().get(0));
        entetes.add(listePasses.getChildren().get(0));
    }

    private void charger() {
        taches.executer(() -> new Donnees(patients.fiche(patientId), reservation.rendezVousDuPatient(patientId),
                        reservation.suivisAProgrammer().stream().filter(s -> s.patientId() == patientId).toList()),
                this::afficher, this::echec);
    }

    private void afficher(Donnees d) {
        fiche = d.fiche();
        Patient p = fiche.patient();
        nomComplet.setText(p.prenom() + " " + p.nom());
        identite.setText(p.sexe().libelle + " · " + Textes.naissance(p.dateNaissance(), p.precisionNaissance())
                + " (" + p.age(LocalDate.now(horloge)) + " ans) · prise en charge : " + p.couvertureType().libelle
                + (p.couvertureOrganisme() != null ? " (" + p.couvertureOrganisme() + ")" : ""));
        numeroDossier.setText(fiche.dossier().numeroDossier());
        blocDossier.getChildren().remove(2, blocDossier.getChildren().size()); // garde « Numéro de dossier » + numéro
        if (fiche.dossier().identiteVerifiee()) {
            blocDossier.getChildren().add(Composants.pastille("Identité vérifiée", "pastille-succes"));
        } else {
            Button valider = Composants.secondaire("Pièce d'identité vue : valider le dossier");
            valider.setOnAction(e -> validerIdentite(valider));
            blocDossier.getChildren().addAll(Composants.pastille("Dossier provisoire", "pastille-attention"), valider);
        }
        lTelephone.setText(Telephone.formater(p.telephone()));
        lEmail.setText(p.email() == null ? "—" : p.email());
        lPreference.setText(p.preferenceContact().libelle);
        lAdresse.setText((p.adresse() == null ? "" : p.adresse() + ", ") + p.commune());
        lUrgence.setText(p.contactUrgenceNom() == null ? "—" : p.contactUrgenceNom() + " · " + Telephone.formater(p.contactUrgenceTel()));

        LocalDateTime m = LocalDateTime.now(horloge);
        List<Vue> aVenir = d.rendezVous().stream().filter(v -> v.aVenir(m) || aReprogrammer(v, m))
                .sorted(Comparator.comparing(Vue::debut)).toList();
        List<Vue> passes = d.rendezVous().stream().filter(v -> !aVenir.contains(v)).limit(10).toList();
        listeAVenir.getChildren().retainAll(entetes);
        listePasses.getChildren().retainAll(entetes);
        d.suivis().forEach(s -> listeAVenir.getChildren().add(ligneSuivi(s)));
        if (aVenir.isEmpty() && d.suivis().isEmpty()) {
            listeAVenir.getChildren().add(Composants.discret("Aucun rendez-vous à venir."));
        }
        aVenir.forEach(v -> listeAVenir.getChildren().add(ligneRdv(v)));
        if (passes.isEmpty()) {
            listePasses.getChildren().add(Composants.discret("Aucun."));
        }
        passes.forEach(v -> listePasses.getChildren().add(ligneRdv(v)));
        montrer(chargement, false);
        montrer(contenu, true);
    }

    private static boolean aReprogrammer(Vue v, LocalDateTime m) {
        return v.statut() == Statut.A_REPROGRAMMER && v.prioritaireJusqua() != null && v.prioritaireJusqua().isAfter(m);
    }

    ActionRdv action(Vue v) {
        if (v.peutAnnuler()) {
            return ActionRdv.DEPLACER_OU_ANNULER;
        }
        return aReprogrammer(v, LocalDateTime.now(horloge)) ? ActionRdv.NOUVELLE_DATE : ActionRdv.AUCUNE;
    }

    private HBox ligneSuivi(SuiviAProgrammer s) {
        Button programmer = Composants.primaire("Programmer ce suivi");
        programmer.setDefaultButton(false);
        programmer.setMaxWidth(220);
        programmer.setOnAction(e -> ProgrammationSuivi.ouvrir(s, patients, navigation, taches, bandeau::erreur));
        HBox h = new HBox(16, new VBox(2, Composants.texte("Suivi demandé par " + s.medecin() + " à partir du "
                + Textes.JOUR_LONG.format(s.aPartirDu())), Composants.discret("Pas encore de date : à programmer")),
                Composants.ressort(), Composants.pastille("À programmer", "pastille-attention"), programmer);
        h.setAlignment(Pos.CENTER_LEFT);
        h.getStyleClass().add("ligne-liste");
        return h;
    }

    private HBox ligneRdv(Vue v) {
        Label quand = new Label(Textes.jourEtHeure(v.debut()));
        quand.getStyleClass().add("valeur");
        VBox infos = new VBox(2, quand, Composants.discret(v.medecin() + " · " + v.specialite() + " · " + v.lieu()
                + " · réf. " + v.reference()));
        HBox.setHgrow(infos, Priority.ALWAYS);
        HBox h = new HBox(16, infos, Composants.pastilleStatut(v.statut()));
        h.setAlignment(Pos.CENTER_LEFT);
        h.getStyleClass().add("ligne-liste");
        MedecinOffre memeMedecin = new MedecinOffre(v.medecinId(), v.medecin(), v.specialite(), null, v.lieu(), null);
        switch (action(v)) {
            case DEPLACER_OU_ANNULER -> {
                Button deplacer = Composants.lien("Déplacer");
                deplacer.setOnAction(e -> navigation.prendreRendezVous(fiche, v, memeMedecin));
                Button annuler = Composants.lien("Annuler");
                annuler.getStyleClass().add("lien-danger");
                annuler.setOnAction(e -> annuler(v));
                h.getChildren().addAll(deplacer, annuler);
            }
            case NOUVELLE_DATE -> {
                // Rendez-vous annulé par l'hôpital : nouvelle date prioritaire chez le même médecin
                Button choisir = Composants.primaire("Nouvelle date (prioritaire)");
                choisir.setDefaultButton(false);
                choisir.setMaxWidth(240);
                choisir.setOnAction(e -> navigation.prendreRendezVous(fiche, null, memeMedecin));
                h.getChildren().add(choisir);
            }
            case AUCUNE -> {
            }
        }
        return h;
    }

    // --- Actions ----------------------------------------------------------------------------------

    private void validerIdentite(Button bouton) {
        bouton.setDisable(true);
        taches.executer(() -> patients.validerIdentite(patientId), () -> {
            bandeau.succes("Dossier validé.");
            charger();
        }, this::echec);
    }

    @FXML
    void modifierContact() {
        Patient p = fiche.patient();
        telephone.setText(Telephone.formater(p.telephone()));
        email.setText(p.email() == null ? "" : p.email());
        preference.setValue(p.preferenceContact());
        adresse.setText(p.adresse() == null ? "" : p.adresse());
        commune.setText(p.commune());
        montrer(carteLecture, false);
        montrer(carteEdition, true);
        telephone.requestFocus();
    }

    @FXML
    void abandonnerContact() {
        champsContact.values().forEach(c -> c.erreur(null));
        montrer(carteEdition, false);
        montrer(carteLecture, true);
    }

    @FXML
    void enregistrerContact() {
        champsContact.values().forEach(c -> c.erreur(null));
        taches.executer(() -> patients.modifierContact(patientId, telephone.getText(), email.getText(), preference.getValue(),
                adresse.getText(), commune.getText()), f -> {
            bandeau.succes("Coordonnées enregistrées.");
            abandonnerContact();
            charger();
        }, e -> {
            if (e instanceof ValidationException v) {
                champsContact.forEach((cle, champ) -> champ.erreur(v.erreurs().get(cle)));
            } else {
                bandeau.erreur(MessagesErreur.message(e));
            }
        });
    }

    @FXML
    void prendreRendezVous() {
        navigation.prendreRendezVous(fiche, null, null);
    }

    void annuler(Vue v) {
        dialogues.saisirTexte("Annuler le rendez-vous", "Annuler le rendez-vous du " + Textes.JOUR_LONG.format(v.debut())
                        + " à " + Textes.HEURE.format(v.debut()) + " ?", "Raison donnée par le patient (facultatif) :",
                "Oui, annuler", "Non, garder")
                .ifPresent(motif -> taches.executer(() -> reservation.annuler(v.id(), motif), () -> {
                    bandeau.succes("Rendez-vous annulé. Le créneau est de nouveau libre pour un autre patient.");
                    charger();
                }, this::echec));
    }

    private void echec(Throwable e) {
        montrer(chargement, false);
        bandeau.erreur(MessagesErreur.message(e));
    }

    private static void montrer(Node n, boolean visible) {
        n.setVisible(visible);
        n.setManaged(visible);
    }
}
