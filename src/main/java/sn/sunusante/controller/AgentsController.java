package sn.sunusante.controller;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import sn.sunusante.Contexte;
import sn.sunusante.dao.AdminRepository.CompteAdmin;
import sn.sunusante.model.Exceptions.ValidationException;

import java.util.List;
import java.util.Map;

/** Contrôleur de Agents.fxml : agents d'accueil en cartes, création et correction d'un compte (comme la page Médecins). */
public final class AgentsController {

    private static final String AIDE_CREATION = "Donnez à l'agent un mot de passe provisoire : à sa première connexion, "
            + "il le remplacera par son propre mot de passe, que l'administration ne connaîtra jamais.";

    private final Contexte ctx;
    private Map<String, Champ> champs;

    @FXML private Bandeau bandeau;
    @FXML private FlowPane liste;
    @FXML private Label resume;
    @FXML private VBox formulaire;
    @FXML private Button ouvrir;
    @FXML private Label titreFormulaire;
    @FXML private Label aideFormulaire;
    @FXML private TextField prenom;
    @FXML private TextField nom;
    @FXML private TextField email;
    @FXML private TextField telephone;
    @FXML private PasswordField motDePasse;
    @FXML private Champ champPrenom;
    @FXML private Champ champNom;
    @FXML private Champ champEmail;
    @FXML private Champ champTelephone;
    @FXML private Champ champMotDePasse;
    @FXML private Button creer;

    /** Compte d'agent en cours de modification, ou null quand le formulaire sert à créer un compte. */
    private Long enModification;

    public AgentsController(Contexte ctx) {
        this.ctx = ctx;
    }

    @FXML
    private void initialize() {
        champs = Map.of("prenom", champPrenom, "nom", champNom, "email", champEmail, "telephone", champTelephone,
                "motDePasse", champMotDePasse);
        aideFormulaire.setText(AIDE_CREATION);
        charger();
    }

    private void charger() {
        Async.executer(null, () -> ctx.admin.comptes(""), comptes -> {
            liste.getChildren().clear();
            List<CompteAdmin> agents = comptes.stream().filter(c -> "ACCUEIL".equals(c.role())).toList();
            long actifs = agents.stream().filter(c -> "ACTIF".equals(c.statut())).count();
            resume.setText(agents.size() + " agent(s) d'accueil  ·  " + actifs + " actif(s)");
            for (CompteAdmin c : agents) {
                String nomComplet = c.nom() == null ? c.email() : c.nom();
                Label nomAgent = new Label(nomComplet);
                nomAgent.getStyleClass().add("titre-carte");
                // Nom long (ex. « Mame Diarra Bousso Thiam ») : passe à la ligne au lieu d'être coupé par « … »
                nomAgent.setWrapText(true);
                nomAgent.setMinHeight(Region.USE_PREF_SIZE);
                Label fonction = new Label("Agent d'accueil");
                fonction.getStyleClass().add("specialite-medecin");
                VBox identite = new VBox(2, nomAgent, fonction);
                HBox.setHgrow(identite, Priority.ALWAYS);
                HBox haut = new HBox(12, Tableaux.avatar(nomComplet), identite);
                haut.setAlignment(Pos.CENTER_LEFT);
                VBox details = new VBox(4, Composants.discret(c.email()),
                        Composants.discret("Créé le " + Formats.DATE_COURTE.format(c.creeLe())));
                Label connexion = new Label(c.dernierLogin() != null
                        ? "Dernière connexion le " + Formats.DATE_COURTE.format(c.dernierLogin())
                        : "Jamais connecté");
                connexion.getStyleClass().add("libelle");
                Label etat = Composants.pastille(libelleStatut(c.statut()), styleStatut(c.statut()));
                Button modifier = Composants.lien("Modifier");
                modifier.setMinWidth(Region.USE_PREF_SIZE);
                modifier.setOnAction(e -> modifier(c.id(), modifier));
                HBox bas = new HBox(10, etat, Composants.ressort(), modifier);
                bas.setAlignment(Pos.CENTER_LEFT);
                VBox carte = Composants.carte(haut, details, connexion, bas);
                carte.setSpacing(12);
                carte.setPrefWidth(300);
                carte.getStyleClass().add("carte-medecin");
                liste.getChildren().add(carte);
            }
        }, e -> bandeau.erreur(Async.message(e)));
    }

    @FXML
    private void ouvrirFormulaire() {
        enModification = null;
        viderFormulaire();
        titreFormulaire.setText("Nouvel agent d'accueil");
        aideFormulaire.setText(AIDE_CREATION);
        champMotDePasse.setLibelle("Mot de passe provisoire");
        afficherMotDePasse(true);
        creer.setText("Créer le compte");
        montrerFormulaire();
    }

    /** Ouvre le même formulaire, pré-rempli avec l'agent choisi, pour corriger une erreur de saisie. */
    private void modifier(long compteId, Button bouton) {
        Async.executer(bouton, () -> ctx.admin.ficheAgent(compteId), f -> {
            enModification = f.compteId();
            viderFormulaire();
            prenom.setText(f.prenom());
            nom.setText(f.nom());
            email.setText(f.email());
            telephone.setText(f.telephone() == null ? "" : f.telephone());
            titreFormulaire.setText("Modifier l'agent d'accueil");
            if (f.jamaisConnecte()) {
                aideFormulaire.setText("Corrigez les champs erronés. Cet agent ne s'est encore jamais connecté : vous pouvez "
                        + "aussi lui donner un nouveau mot de passe provisoire (laissez vide pour garder l'actuel).");
                champMotDePasse.setLibelle("Nouveau mot de passe provisoire (facultatif)");
            } else {
                aideFormulaire.setText("Corrigez les champs erronés. Cet agent a déjà choisi son mot de passe, qui lui "
                        + "appartient : en cas d'oubli, utilisez « Réinitialiser l'accès » dans la page Comptes.");
            }
            afficherMotDePasse(f.jamaisConnecte());
            creer.setText("Enregistrer les modifications");
            montrerFormulaire();
        }, err -> bandeau.erreur(Async.message(err)));
    }

    private void montrerFormulaire() {
        formulaire.setVisible(true);
        formulaire.setManaged(true);
        ouvrir.setDisable(true);
        prenom.requestFocus();
        for (javafx.scene.Node n = formulaire.getParent(); n != null; n = n.getParent()) {
            if (n instanceof javafx.scene.control.ScrollPane sp) {
                sp.setVvalue(0);
                break;
            }
        }
    }

    private void afficherMotDePasse(boolean visible) {
        champMotDePasse.setVisible(visible);
        champMotDePasse.setManaged(visible);
    }

    private void viderFormulaire() {
        List.of(prenom, nom, email, telephone).forEach(TextField::clear);
        motDePasse.clear();
        champs.values().forEach(c -> c.erreur(null));
    }

    @FXML
    private void fermerFormulaire() {
        formulaire.setVisible(false);
        formulaire.setManaged(false);
        ouvrir.setDisable(false);
        enModification = null;
    }

    @FXML
    private void creerAgent() {
        Long id = enModification;
        Async.executer(creer,
                () -> {
                    if (id == null) {
                        ctx.admin.creerAgentAccueil(prenom.getText(), nom.getText(), email.getText(), telephone.getText(),
                                motDePasse.getText());
                    } else {
                        ctx.admin.modifierAgentAccueil(id, prenom.getText(), nom.getText(), email.getText(),
                                telephone.getText(), motDePasse.getText());
                    }
                    return null;
                },
                ok -> {
                    bandeau.succes(id == null
                            ? "Compte créé : remettez le mot de passe provisoire à l'agent (" + email.getText().strip()
                                    + ") ; il choisira le sien à sa première connexion."
                            : "Agent d'accueil modifié.");
                    viderFormulaire();
                    fermerFormulaire();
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

    private static String libelleStatut(String s) {
        return switch (s) {
            case "ACTIF" -> "Actif";
            case "SUSPENDU" -> "Suspendu";
            case "DESACTIVE" -> "Désactivé";
            default -> "Non activé";
        };
    }

    private static String styleStatut(String s) {
        return switch (s) {
            case "ACTIF" -> "pastille-succes";
            case "SUSPENDU" -> "pastille-danger";
            case "DESACTIVE" -> "pastille-neutre";
            default -> "pastille-attention";
        };
    }
}
