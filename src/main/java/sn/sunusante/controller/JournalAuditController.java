package sn.sunusante.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ListCell;
import javafx.util.StringConverter;
import sn.sunusante.Contexte;
import sn.sunusante.dao.AdminRepository.LigneAudit;
import sn.sunusante.service.AdminService;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/** Contrôleur de JournalAudit.fxml : recherche dans le journal d'audit et export CSV. */
public final class JournalAuditController {

    private static final DateTimeFormatter HORODATAGE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    /** Toutes les actions que l'application enregistre dans le journal, avec leur explication. */
    private static final Map<String, String> ACTIONS = new LinkedHashMap<>();

    static {
        ACTIONS.put("", "Toutes les actions");
        // Comptes et sécurité
        ACTIONS.put("CONNEXION", "Connexion à l'application");
        ACTIONS.put("DECONNEXION", "Déconnexion");
        ACTIONS.put("PREMIER_ACCES", "Premier accès : mot de passe provisoire remplacé");
        ACTIONS.put("DEMANDE_REINITIALISATION", "Demande de mot de passe oublié");
        ACTIONS.put("REINITIALISATION_MDP", "Nouveau mot de passe choisi");
        ACTIONS.put("ACCES_REFUSE", "Accès refusé à une fonction");
        ACTIONS.put("CREATION_MEDECIN", "Création d'un compte médecin");
        ACTIONS.put("MODIFICATION_MEDECIN", "Modification d'un médecin");
        ACTIONS.put("MODIFICATION_AGENT_ACCUEIL", "Modification d'un compte accueil");
        ACTIONS.put("ACTIVATION_MEDECIN", "Médecin réactivé");
        ACTIONS.put("DESACTIVATION_MEDECIN", "Médecin désactivé");
        ACTIONS.put("CREATION_AGENT_ACCUEIL", "Création d'un compte accueil");
        ACTIONS.put("SUSPENSION_COMPTE", "Compte suspendu");
        ACTIONS.put("REACTIVATION_COMPTE", "Compte réactivé");
        ACTIONS.put("REINITIALISATION_ACCES", "Accès d'un compte réinitialisé");
        // Administration
        ACTIONS.put("CREATION_SPECIALITE", "Nouvelle spécialité");
        ACTIONS.put("MODIFICATION_SPECIALITE", "Spécialité modifiée");
        ACTIONS.put("CREATION_SERVICE", "Nouveau service");
        ACTIONS.put("MODIFICATION_PARAMETRE", "Paramètre modifié");
        ACTIONS.put("CONSULTATION_AUDIT", "Consultation du journal d'audit");
        // Patients et dossiers
        ACTIONS.put("CREATION_DOSSIER", "Nouveau dossier patient");
        ACTIONS.put("MODIFICATION_CONTACT", "Coordonnées du patient modifiées");
        ACTIONS.put("VALIDATION_IDENTITE", "Identité du patient vérifiée");
        ACTIONS.put("LECTURE_DOSSIER_MEDICAL", "Ouverture d'un dossier médical");
        ACTIONS.put("AJOUT_ALLERGIE", "Allergie ajoutée");
        ACTIONS.put("AJOUT_ANTECEDENT", "Antécédent ajouté");
        // Rendez-vous
        ACTIONS.put("RESERVATION", "Rendez-vous réservé");
        ACTIONS.put("REPORT", "Rendez-vous déplacé");
        ACTIONS.put("ANNULATION", "Rendez-vous annulé");
        ACTIONS.put("ARRIVEE", "Arrivée notée par l'accueil");
        ACTIONS.put("ARRIVEE_PATIENT", "Arrivée notée par le médecin");
        ACTIONS.put("ABSENCE_PATIENT", "Patient absent");
        ACTIONS.put("APPEL_PATIENT", "Appel du patient par l'accueil");
        // Consultations
        ACTIONS.put("DEBUT_CONSULTATION", "Début de consultation");
        ACTIONS.put("LECTURE_CONSULTATION", "Consultation relue");
        ACTIONS.put("CLOTURE_CONSULTATION", "Consultation terminée");
        ACTIONS.put("ADDENDUM", "Complément ajouté à une consultation");
        // Agenda des médecins
        ACTIONS.put("AJOUT_PLAGE", "Disponibilité ajoutée");
        ACTIONS.put("DESACTIVATION_PLAGE", "Disponibilité retirée");
        ACTIONS.put("BLOCAGE_CRENEAU", "Créneau bloqué");
        ACTIONS.put("DEBLOCAGE_CRENEAU", "Créneau débloqué");
        ACTIONS.put("CRENEAU_EXCEPTIONNEL", "Créneau exceptionnel ajouté");
        ACTIONS.put("INDISPONIBILITE", "Absence du médecin déclarée");
        ACTIONS.put("ANNULATION_INDISPONIBILITE", "Absence du médecin annulée");
    }

    private final Contexte ctx;

    @FXML private DatePicker du;
    @FXML private DatePicker au;
    @FXML private ComboBox<String> resultat;
    @FXML private ComboBox<String> action;
    @FXML private TextField compte;
    @FXML private Button rechercher;
    @FXML private Button exporter;
    @FXML private Bandeau bandeau;
    @FXML private TableView<LigneAudit> table;
    @FXML private TableColumn<LigneAudit, String> colDate;
    @FXML private TableColumn<LigneAudit, String> colCompte;
    @FXML private TableColumn<LigneAudit, String> colRole;
    @FXML private TableColumn<LigneAudit, String> colAction;
    @FXML private TableColumn<LigneAudit, String> colObjet;
    @FXML private TableColumn<LigneAudit, String> colResultat;
    @FXML private TableColumn<LigneAudit, String> colDetails;
    @FXML private TableColumn<LigneAudit, String> colPoste;

    public JournalAuditController(Contexte ctx) {
        this.ctx = ctx;
    }

    @FXML
    private void initialize() {
        Formats.configurerDate(du, LocalDate.now(ctx.horloge).minusDays(7));
        Formats.configurerDate(au, LocalDate.now(ctx.horloge));
        resultat.getItems().setAll("", "SUCCES", "REFUS", "ECHEC");
        resultat.setValue("");
        action.getItems().setAll(ACTIONS.keySet());
        action.setConverter(new StringConverter<>() {
            @Override
            public String toString(String code) {
                return libelleAction(code);
            }

            @Override
            public String fromString(String texte) {
                return texte;
            }
        });
        action.setCellFactory(l -> new ListCell<>() {
            @Override
            protected void updateItem(String code, boolean vide) {
                super.updateItem(code, vide);
                setText(vide || code == null ? null : libelleAction(code));
            }
        });
        action.setValue("");
        valeurs(colDate, l -> HORODATAGE.format(l.horodatage()));
        valeurs(colCompte, LigneAudit::compte);
        valeurs(colRole, LigneAudit::role);
        valeurs(colAction, LigneAudit::action);
        valeurs(colObjet, l -> l.entite() == null ? "" : l.entite() + " " + (l.entiteId() == null ? "" : l.entiteId()));
        valeurs(colResultat, LigneAudit::resultat);
        valeurs(colDetails, LigneAudit::details);
        valeurs(colPoste, LigneAudit::poste);
        rechercher();
    }

    @FXML
    private void rechercher() {
        Async.executer(rechercher, () -> ctx.admin.journal(Formats.valeur(du), Formats.valeur(au),
                action.getValue(), compte.getText(), resultat.getValue()), l -> {
            table.getItems().setAll(l);
            bandeau.info(l.size() + " entrée(s)" + (l.size() >= 1000 ? " (1000 au maximum : affinez la recherche)" : "") + ".");
        }, err -> bandeau.erreur(Async.message(err)));
    }

    @FXML
    private void exporter() {
        // Pas de fenêtre « Enregistrer sous » (elle pouvait s'ouvrir derrière l'application) : le fichier est
        // enregistré directement dans Documents\SunuSante-exports, puis montré dans l'Explorateur Windows.
        List<LigneAudit> lignes = List.copyOf(table.getItems());
        String nom = "journal-audit-" + java.time.LocalDateTime.now(ctx.horloge)
                .format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd-HH'h'mm'm'ss")) + ".csv";
        Async.executer(exporter, () -> {
            java.nio.file.Path maison = java.nio.file.Path.of(System.getProperty("user.home"));
            java.nio.file.Path documents = Files.isDirectory(maison.resolve("Documents")) ? maison.resolve("Documents") : maison;
            java.nio.file.Path dossier = Files.createDirectories(documents.resolve("SunuSante-exports"));
            java.nio.file.Path fichier = dossier.resolve(nom);
            Files.writeString(fichier, AdminService.enCsv(lignes), StandardCharsets.UTF_8);
            return fichier;
        }, fichier -> {
            bandeau.succes(lignes.size() + " ligne(s) exportée(s) dans : " + fichier);
            try {
                new ProcessBuilder("explorer.exe", "/select,", fichier.toString()).start();
            } catch (java.io.IOException e) {
                // L'export est fait ; seule l'ouverture de l'Explorateur a échoué : le chemin est affiché ci-dessus
            }
        }, err -> bandeau.erreur("Export impossible : " + err.getMessage()));
    }

    private static String libelleAction(String code) {
        if (code == null || code.isEmpty()) {
            return ACTIONS.get("");
        }
        return code + " : " + ACTIONS.getOrDefault(code, "");
    }

    private static void valeurs(TableColumn<LigneAudit, String> colonne, Function<LigneAudit, String> f) {
        colonne.setCellValueFactory(x -> new SimpleStringProperty(f.apply(x.getValue())));
    }
}
