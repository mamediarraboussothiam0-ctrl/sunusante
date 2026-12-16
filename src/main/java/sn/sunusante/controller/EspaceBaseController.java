package sn.sunusante.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Window;
import org.kordamp.ikonli.javafx.FontIcon;
import sn.sunusante.Contexte;
import sn.sunusante.util.Session;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Locale;
import java.util.stream.Stream;

/**
 * Base des contrôleurs d'espace (Accueil, Médecin, Admin) : la vue (EspaceXxx.fxml) contient la barre latérale
 * et la zone de contenu défilante ; chaque entrée du menu charge une page FXML dans cette zone.
 */
public abstract class EspaceBaseController {

    protected final Contexte ctx;
    protected final Navigateur nav;
    protected final Session session;

    @FXML protected ScrollPane zone;
    @FXML private Label nomUtilisateur;
    @FXML private Label roleEspace;
    @FXML private HBox carteUtilisateur;
    @FXML private ToggleGroup menu;

    protected EspaceBaseController(Contexte ctx, Navigateur nav, Session session) {
        this.ctx = ctx;
        this.nav = nav;
        this.session = session;
    }

    /** Appelé par FXMLLoader ; les espaces qui le redéfinissent appellent {@code super.initialize()}. */
    @FXML
    protected void initialize() {
        nomUtilisateur.setText(session.nomAffiche());
        if (carteUtilisateur != null) {
            carteUtilisateur.getChildren().add(0, Tableaux.avatar(session.nomAffiche()));
        }
    }

    @FXML
    private void deconnecter() {
        if (confirmerDeconnexion(zone.getScene().getWindow(), session.nomAffiche())) {
            nav.deconnecter();
        }
    }

    /** Fenêtre « Confirmer la déconnexion » avec deux boutons : Se déconnecter ou Annuler. */
    static boolean confirmerDeconnexion(Window fenetre, String nomAffiche) {
        ButtonType seDeconnecter = new ButtonType("Se déconnecter", ButtonBar.ButtonData.OK_DONE);
        ButtonType annuler = new ButtonType("Annuler", ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert a = new Alert(Alert.AlertType.NONE, null, annuler, seDeconnecter);
        a.initOwner(fenetre);
        a.setTitle("Déconnexion");

        FontIcon icone = new FontIcon("mdal-log_out");
        icone.getStyleClass().add("badge-deconnexion-icone");
        StackPane badge = new StackPane(icone);
        badge.getStyleClass().add("badge-deconnexion");
        Label titre = new Label("Confirmer la déconnexion");
        titre.getStyleClass().add("titre-dialogue");
        Label texte = new Label(nomAffiche + ", voulez-vous vraiment vous déconnecter ? "
                + "Vous devrez saisir à nouveau votre mot de passe pour revenir dans SunuSanté.");
        texte.setWrapText(true);
        texte.setMinHeight(Region.USE_PREF_SIZE);
        texte.getStyleClass().add("texte-dialogue");
        VBox textes = new VBox(6, titre, texte);
        HBox.setHgrow(textes, Priority.ALWAYS);
        HBox contenu = new HBox(16, badge, textes);
        contenu.getStyleClass().add("contenu-dialogue");

        DialogPane pane = a.getDialogPane();
        pane.setContent(contenu);
        pane.setPrefWidth(470);
        pane.getStylesheets().setAll(fenetre.getScene().getStylesheets());
        pane.getStyleClass().add("dialogue-sunu");
        Button boutonOui = (Button) pane.lookupButton(seDeconnecter);
        boutonOui.getStyleClass().add("bouton-danger");
        boutonOui.setDefaultButton(false);
        Button boutonNon = (Button) pane.lookupButton(annuler);
        boutonNon.getStyleClass().add("bouton-secondaire");
        boutonNon.setDefaultButton(true); // Entrée = Annuler : on ne se déconnecte pas par erreur
        return a.showAndWait().filter(seDeconnecter::equals).isPresent();
    }

    /** Affiche une page dans la zone de contenu (en haut de la page). */
    protected void afficher(Node page) {
        ajouterEnTete(page);
        VBox conteneur = new VBox(page);
        conteneur.getStyleClass().add("page");
        zone.setContent(conteneur);
        zone.setVvalue(0);
    }

    /**
     * Charge la page {@code nom}.fxml, l'affiche et retourne son contrôleur. Le contrôleur de la page peut recevoir
     * le contexte, la session, cet espace et les {@code donnees} fournies.
     */
    protected <C> C page(String nom, Object... donnees) {
        Object[] dependances = Stream.concat(Stream.of(ctx, nav, session, this), Arrays.stream(donnees)).toArray();
        Vues.Vue<C> vue = Vues.charger(nom, dependances);
        afficher(vue.racine());
        return vue.controleur();
    }

    private static final DateTimeFormatter DATE_ENTETE = DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", Locale.FRENCH);

    /**
     * Même présentation pour toutes les pages : le titre de la page (et sa description, juste en dessous) devient
     * un en-tête avec l'icône de l'entrée de menu active. Un lien « Retour » placé avant le titre reste au-dessus.
     */
    private void ajouterEnTete(Node page) {
        if (!(page instanceof VBox v)) {
            return;
        }
        var enfants = v.getChildren();
        int i = !enfants.isEmpty() && enfants.get(0).getStyleClass().contains("bouton-lien") ? 1 : 0;
        if (enfants.size() <= i || !(enfants.get(i) instanceof Label titre) || !titre.getStyleClass().contains("titre")) {
            return;
        }
        Label description = enfants.size() > i + 1 && enfants.get(i + 1) instanceof Label d
                && (d.getStyleClass().contains("discret") || d.getStyleClass().contains("sous-titre")) ? d : null;
        enfants.remove(titre);
        if (description != null) {
            enfants.remove(description);
        }
        // Boutons de la page à placer dans l'en-tête (ex. « Créer le compte médecin »)
        Node actions = enfants.stream().filter(n -> n.getStyleClass().contains("actions-en-tete")).findFirst().orElse(null);
        if (actions != null) {
            enfants.remove(actions);
        }
        String espace = roleEspace == null ? "SunuSanté" : roleEspace.getText();
        enfants.add(i, Tableaux.enTetePage(iconeMenu(), espace + " · " + DATE_ENTETE.format(LocalDate.now(ctx.horloge)),
                titre, description, actions));
    }

    /** Icône de l'entrée de menu sélectionnée (celle de la page affichée). */
    private String iconeMenu() {
        Toggle t = menu == null ? null : menu.getSelectedToggle();
        if (t instanceof ToggleButton b && b.getGraphic() instanceof FontIcon f) {
            return f.getIconLiteral();
        }
        return "mdal-dashboard";
    }

    /** Un clic sur l'entrée de menu déjà active ne doit pas la désélectionner. */
    protected static void garderSelection(ActionEvent e) {
        ((ToggleButton) e.getSource()).setSelected(true);
    }
}
