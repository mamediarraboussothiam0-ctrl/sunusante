package sn.sunusante.controller;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import sn.sunusante.Contexte;
import sn.sunusante.dao.AdminRepository.CompteAdmin;
import sn.sunusante.util.Session;

/** Contrôleur de Comptes.fxml : comptes du personnel (les agents d'accueil se créent dans la page Agents). */
public final class ComptesController {

    private final Contexte ctx;
    private final Session session;

    @FXML private TextField recherche;
    @FXML private Bandeau bandeau;
    @FXML private VBox liste;

    public ComptesController(Contexte ctx, Session session) {
        this.ctx = ctx;
        this.session = session;
    }

    @FXML
    private void initialize() {
        recherche.textProperty().addListener((o, a, n) -> charger());
        charger();
    }

    private void charger() {
        Async.executer(null, () -> ctx.admin.comptes(recherche.getText()), comptes -> {
            liste.getChildren().clear();
            for (CompteAdmin c : comptes) {
                Label adresse = new Label(c.email());
                adresse.getStyleClass().add("valeur");
                VBox infos = new VBox(2, adresse, Composants.discret((c.nom() == null ? "—" : c.nom()) + " · " + c.role()
                        + " · créé le " + Formats.DATE_COURTE.format(c.creeLe())
                        + (c.dernierLogin() != null ? " · dernière connexion " + Formats.DATE_COURTE.format(c.dernierLogin()) : "")));
                HBox.setHgrow(infos, Priority.ALWAYS);
                HBox h = new HBox(16, infos, Composants.pastille(libelleStatut(c.statut()), styleStatut(c.statut())));
                h.setAlignment(Pos.CENTER_LEFT);
                if ("ACTIF".equals(c.statut()) && c.id() != session.compteId()) {
                    Button b = Composants.lien("Suspendre");
                    b.getStyleClass().add("lien-danger");
                    b.setOnAction(e -> Async.executer(b, () -> {
                        ctx.admin.suspendre(c.id());
                        return null;
                    }, ok -> charger(), err -> bandeau.erreur(Async.message(err))));
                    h.getChildren().add(b);
                } else if ("SUSPENDU".equals(c.statut())) {
                    Button b = Composants.lien("Réactiver");
                    b.setOnAction(e -> Async.executer(b, () -> {
                        ctx.admin.reactiver(c.id());
                        return null;
                    }, ok -> charger(), err -> bandeau.erreur(Async.message(err))));
                    h.getChildren().add(b);
                }
                // Mot de passe ou téléphone d'authentification perdu (médecins, administration)
                if (!"PATIENT".equals(c.role()) && c.id() != session.compteId() && !"DESACTIVE".equals(c.statut())) {
                    Button r = Composants.lien("Réinitialiser l'accès");
                    r.setOnAction(e -> {
                        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION,
                                "Le mot de passe de " + c.email() + " sera effacé : l'ancien ne fonctionnera plus. "
                                        + "La personne recevra un e-mail lui expliquant comment choisir un nouveau mot de passe "
                                        + "(lien « Mot de passe oublié ? » sur l'écran de connexion).\n\n"
                                        + "Vérifiez son identité avant de continuer.",
                                ButtonType.OK, ButtonType.CANCEL);
                        confirmation.setHeaderText("Réinitialiser l'accès ?");
                        if (confirmation.showAndWait().filter(ButtonType.OK::equals).isPresent()) {
                            Async.executer(r, () -> {
                                ctx.admin.reinitialiserAcces(c.id());
                                return null;
                            }, ok -> {
                                bandeau.succes("Accès réinitialisé : " + c.email() + " a reçu les instructions par email.");
                                charger();
                            }, err -> bandeau.erreur(Async.message(err)));
                        }
                    });
                    h.getChildren().add(r);
                }
                h.getStyleClass().add("ligne-liste");
                liste.getChildren().add(h);
            }
        }, e -> bandeau.erreur(Async.message(e)));
    }

    private static String libelleStatut(String s) {
        return switch (s) {
            case "ACTIF" -> "Actif";
            case "SUSPENDU" -> "Suspendu";
            case "DESACTIVE" -> "Désactivé";
            default -> "Email non vérifié";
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
