package sn.sunusante.ui;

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

    /** Pastille colorée d'un statut de rendez-vous (couleur doublée du texte : lisible sans distinguer les couleurs). */
    public static Label pastilleStatut(sn.sunusante.domain.RendezVous.Statut statut) {
        String style = switch (statut) {
            case CONFIRME -> "pastille-succes";
            case ARRIVE, EN_CONSULTATION -> "pastille-info";
            case A_REPROGRAMMER -> "pastille-attention";
            case ANNULE_PATIENT, ANNULE_MEDECIN, ABSENT -> "pastille-danger";
            default -> "pastille-neutre";
        };
        return pastille(statut.libelle, style);
    }

    /** Ligne « icône + texte » (récapitulatifs). */
    public static HBox ligneIcone(Ikon ikon, String texte) {
        Label l = new Label(texte);
        l.setWrapText(true);
        l.getStyleClass().add("valeur");
        HBox h = new HBox(10, icone(ikon, 20), l);
        h.setAlignment(Pos.CENTER_LEFT);
        return h;
    }

    public static Label titreCarte(String texte) {
        Label l = multiligne(new Label(texte));
        l.getStyleClass().add("titre-carte");
        return l;
    }

    public static Region ressort() {
        Region r = new Region();
        HBox.setHgrow(r, Priority.ALWAYS);
        VBox.setVgrow(r, Priority.ALWAYS);
        return r;
    }
}
