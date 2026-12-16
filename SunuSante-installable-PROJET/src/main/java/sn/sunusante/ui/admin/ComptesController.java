package sn.sunusante.ui.admin;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import sn.sunusante.domain.Exceptions.ValidationException;
import sn.sunusante.repository.AdminRepository.CompteAdmin;
import sn.sunusante.service.AdminService;
import sn.sunusante.ui.Composants;
import sn.sunusante.ui.composants.Bandeau;
import sn.sunusante.ui.composants.Champ;
import sn.sunusante.ui.mvc.ControleurFx;
import sn.sunusante.ui.mvc.Dialogues;
import sn.sunusante.ui.mvc.MessagesErreur;
import sn.sunusante.ui.mvc.Taches;
import sn.sunusante.ui.mvc.Textes;

import java.util.List;
import java.util.Map;

/**
 * Contrôleur « Comptes » (personnel uniquement : les patients n'ont pas de compte) : création d'un agent d'accueil,
 * recherche, suspension, réactivation, réinitialisation d'accès. L'administrateur ne peut ni se suspendre ni
 * réinitialiser son propre accès. Vue : Comptes.fxml.
 */
public final class ComptesController extends ControleurFx {

    @FXML
    Bandeau bandeau;
    @FXML
    TextField prenom, nom, email, telephone, recherche;
    @FXML
    Champ cPrenom, cNom, cEmail, cTelephone;
    @FXML
    VBox liste;

    private final AdminService admin;
    private final Taches taches;
    private final Dialogues dialogues;
    private final long monCompteId;

    public ComptesController(AdminService admin, Taches taches, Dialogues dialogues, long monCompteId) {
        this.admin = admin;
        this.taches = taches;
        this.dialogues = dialogues;
        this.monCompteId = monCompteId;
        charger("Comptes.fxml");
        recherche.textProperty().addListener((o, a, n) -> rechercher());
        rechercher();
    }

    private void rechercher() {
        String q = recherche.getText();
        taches.executer(() -> admin.comptes(q), this::afficher, this::echec);
    }

    private void afficher(List<CompteAdmin> comptes) {
        liste.getChildren().clear();
        if (comptes.isEmpty()) {
            liste.getChildren().add(Composants.discret("Aucun compte."));
        }
        for (CompteAdmin c : comptes) {
            Label adresse = new Label(c.email());
            adresse.getStyleClass().add("valeur");
            VBox infos = new VBox(2, adresse, Composants.discret((c.nom() == null ? "—" : c.nom()) + " · " + c.role()
                    + " · créé le " + Textes.DATE_COURTE.format(c.creeLe())
                    + (c.dernierLogin() != null ? " · dernière connexion " + Textes.DATE_COURTE.format(c.dernierLogin()) : "")));
            HBox.setHgrow(infos, Priority.ALWAYS);
            HBox h = new HBox(16, infos, Composants.pastille(libelleStatut(c.statut()), styleStatut(c.statut())));
            h.setAlignment(Pos.CENTER_LEFT);
            boolean moi = c.id() == monCompteId;
            if ("ACTIF".equals(c.statut()) && !moi) {
                Button b = Composants.lien("Suspendre");
                b.getStyleClass().add("lien-danger");
                b.setOnAction(e -> taches.executer(() -> admin.suspendre(c.id()), this::rechercher, this::echec));
                h.getChildren().add(b);
            } else if ("SUSPENDU".equals(c.statut())) {
                Button b = Composants.lien("Réactiver");
                b.setOnAction(e -> taches.executer(() -> admin.reactiver(c.id()), this::rechercher, this::echec));
                h.getChildren().add(b);
            }
            if (!moi && !"DESACTIVE".equals(c.statut())) {
                Button r = Composants.lien("Réinitialiser l'accès");
                r.setOnAction(e -> reinitialiser(c));
                h.getChildren().add(r);
            }
            h.getStyleClass().add("ligne-liste");
            liste.getChildren().add(h);
        }
    }

    static String libelleStatut(String statut) {
        return switch (statut) {
            case "ACTIF" -> "Actif";
            case "SUSPENDU" -> "Suspendu";
            case "DESACTIVE" -> "Désactivé";
            default -> "Pas encore activé";
        };
    }

    private static String styleStatut(String statut) {
        return switch (statut) {
            case "ACTIF" -> "pastille-succes";
            case "SUSPENDU" -> "pastille-danger";
            case "DESACTIVE" -> "pastille-neutre";
            default -> "pastille-attention";
        };
    }

    @FXML
    void creerAgent() {
        Map<String, Champ> champs = Map.of("prenom", cPrenom, "nom", cNom, "email", cEmail, "telephone", cTelephone);
        champs.values().forEach(c -> c.erreur(null));
        String p = prenom.getText();
        String n = nom.getText();
        String m = email.getText();
        String t = telephone.getText();
        taches.executer(() -> admin.creerAgentAccueil(p, n, m, t), id -> {
            bandeau.succes("Compte créé : " + m.strip() + " a reçu un email pour choisir son mot de passe.");
            List.of(prenom, nom, email, telephone).forEach(TextField::clear);
            rechercher();
        }, e -> {
            if (e instanceof ValidationException v) {
                champs.forEach((cle, champ) -> champ.erreur(v.erreurs().get(cle)));
            } else {
                echec(e);
            }
        });
    }

    /** Mot de passe perdu ou email compromis : il est effacé, la personne reçoit un email pour en choisir un nouveau. */
    private void reinitialiser(CompteAdmin c) {
        if (!dialogues.confirmer("Réinitialiser l'accès ?", "Le mot de passe de " + c.email() + " sera effacé. "
                + "La personne recevra un email pour choisir un nouveau mot de passe.\n\n"
                + "Vérifiez son identité avant de continuer.", "Réinitialiser")) {
            return;
        }
        taches.executer(() -> admin.reinitialiserAcces(c.id()), () -> {
            bandeau.succes("Accès réinitialisé : " + c.email() + " a reçu les instructions par email.");
            rechercher();
        }, this::echec);
    }

    private void echec(Throwable e) {
        bandeau.erreur(MessagesErreur.message(e));
    }
}
