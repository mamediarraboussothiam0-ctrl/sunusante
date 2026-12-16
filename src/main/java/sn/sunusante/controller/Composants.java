package sn.sunusante.controller;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.Ikon;
import org.kordamp.ikonli.javafx.FontIcon;

import java.util.Map;

/** Petits composants réutilisables : l'interface garde partout la même grammaire visuelle. */
public final class Composants {

    private Composants() {
    }

    public static Label titre(String texte) {
        Label l = multiligne(new Label(texte));
        l.getStyleClass().add("titre");
        return l;
    }

    /**
     * Texte sur plusieurs lignes qui ne se tronque jamais en « … » : sans hauteur minimale = hauteur préférée,
     * JavaFX calcule la hauteur sur une seule ligne dans une VBox (défaut constaté sur plusieurs écrans).
     */
    public static Label multiligne(Label l) {
        l.setWrapText(true);
        l.setMinHeight(Region.USE_PREF_SIZE);
        return l;
    }

    public static Label sousTitre(String texte) {
        Label l = multiligne(new Label(texte));
        l.getStyleClass().add("sous-titre");
        return l;
    }

    public static Label texte(String texte) {
        return multiligne(new Label(texte));
    }

    public static Label discret(String texte) {
        Label l = texte(texte);
        l.getStyleClass().add("discret");
        return l;
    }

    public static Button primaire(String texte) {
        Button b = new Button(texte);
        b.getStyleClass().add("bouton-primaire");
        b.setDefaultButton(true);
        b.setMaxWidth(Double.MAX_VALUE);
        b.setMinWidth(Region.USE_PREF_SIZE); // jamais de libellé tronqué (« Prendre le rendez-vo… »)
        return b;
    }

    public static Button secondaire(String texte) {
        Button b = new Button(texte);
        b.getStyleClass().add("bouton-secondaire");
        b.setMaxWidth(Double.MAX_VALUE);
        b.setMinWidth(Region.USE_PREF_SIZE);
        return b;
    }

    public static Button lien(String texte) {
        Button b = new Button(texte);
        b.getStyleClass().add("bouton-lien");
        return b;
    }

    public static FontIcon icone(Ikon ikon, int taille) {
        FontIcon i = FontIcon.of(ikon, taille);
        i.getStyleClass().add("icone");
        return i;
    }

    /** Affiche les erreurs d'une ValidationException sous les champs correspondants. */
    public static void afficherErreurs(Map<String, String> erreurs, Map<String, Champ> champs) {
        champs.forEach((cle, champ) -> champ.erreur(erreurs.get(cle)));
    }

    /** Case à cocher dont le texte long passe à la ligne (le libellé intégré d'une CheckBox est tronqué). */
    public static HBox caseACocher(javafx.scene.control.CheckBox caseAC, String texte) {
        return new CaseACocher(caseAC, texte);
    }

    /** Carte : bloc blanc arrondi, élément de base des tableaux de bord. */
    public static VBox carte(Node... contenu) {
        VBox v = new VBox(10, contenu);
        v.getStyleClass().add("carte");
        return v;
    }

    public static Label pastille(String texte, String style) {
        Label l = new Label(texte);
        l.getStyleClass().addAll("pastille", style);
        l.setMinWidth(Region.USE_PREF_SIZE);
        return l;
    }

    /** Pastille colorée du statut d'un rendez-vous. */
    public static Label pastilleStatut(sn.sunusante.model.RendezVous.Statut statut) {
        String style = switch (statut) {
            case CONFIRME -> "pastille-succes";
            case ARRIVE, EN_CONSULTATION -> "pastille-info";
            case A_REPROGRAMMER -> "pastille-attention";
            case ANNULE_PATIENT, ANNULE_MEDECIN, ABSENT -> "pastille-danger";
            default -> "pastille-neutre";
        };
        return pastille(statut.libelle, style);
    }

    /** Éléments côte à côte, alignés en haut (ex. une rangée de cartes compteurs). */
    public static HBox ligne(Node... n) {
        HBox h = new HBox(16, n);
        h.setAlignment(Pos.TOP_LEFT);
        return h;
    }

    /** Ligne « libellé en gras · détail discret », étirée sur toute la largeur. */
    public static HBox ligne2(String a, String b) {
        Label l = new Label(a);
        l.getStyleClass().add("valeur");
        HBox.setHgrow(l, Priority.ALWAYS);
        l.setMaxWidth(Double.MAX_VALUE);
        HBox h = new HBox(16, l, discret(b));
        h.getStyleClass().add("ligne-liste");
        return h;
    }

    public static Region ressort() {
        Region r = new Region();
        HBox.setHgrow(r, Priority.ALWAYS);
        VBox.setVgrow(r, Priority.ALWAYS);
        return r;
    }
}
