package sn.sunusante.ui;

import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.VBox;
import sn.sunusante.security.Session;
import sn.sunusante.ui.mvc.ControleurFx;
import sn.sunusante.ui.mvc.Navigation;

/**
 * Cadre commun des espaces connectés (accueil, médecin, administration) : barre latérale décrite en FXML
 * (menu, nom de la personne, déconnexion) et zone de contenu défilante où s'affichent les pages.
 * <p>
 * C'est le contrôleur du menu : chaque entrée crée le contrôleur de la page demandée, qui charge sa Vue FXML.
 */
public abstract class CadreEspace extends ControleurFx {

    @FXML
    private Label nomUtilisateur;
    @FXML
    private ScrollPane zone;

    private final Navigation navigation;
    private final Session session;

    protected CadreEspace(Navigation navigation, Session session) {
        this.navigation = navigation;
        this.session = session;
    }

    /** Charge le FXML du cadre (à appeler à la fin du constructeur de l'espace). */
    protected final void chargerCadre(String fichierFxml) {
        charger(fichierFxml);
        nomUtilisateur.setText(session.nomAffiche());
    }

    /** Affiche une page dans la zone de contenu, remontée en haut. */
    protected final void afficher(Parent page) {
        VBox conteneur = new VBox(page);
        conteneur.getStyleClass().add("page");
        zone.setContent(conteneur);
        zone.setVvalue(0);
    }

    /** Garde l'entrée de menu sélectionnée (un clic sur l'entrée active ne la désélectionne pas). */
    protected static void selectionner(ToggleButton entree) {
        entree.setSelected(true);
    }

    @FXML
    private void deconnecter() {
        navigation.deconnecter();
    }
}
