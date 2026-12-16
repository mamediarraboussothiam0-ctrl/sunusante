package sn.sunusante.controller;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.javafx.FontIcon;

import java.time.LocalDateTime;
import java.util.Locale;

/**
 * Éléments des pages d'accueil des espaces (« Aujourd'hui », tableau de bord) : bandeau de bienvenue,
 * indicateurs avec icône, avatar aux initiales, bloc horaire et barre de progression.
 */
public final class Tableaux {

    private Tableaux() {
    }

    /** Bandeau de bienvenue en dégradé vert : sur-titre, titre, résumé et grande icône à droite. */
    public static HBox bandeauAccueil(String surTitre, String titre, String resume, String icone) {
        Label sur = new Label(surTitre.toUpperCase(Locale.FRENCH));
        sur.getStyleClass().add("hero-surtitre");
        Label t = new Label(titre);
        t.getStyleClass().add("hero-titre");
        t.setWrapText(true);
        Label r = new Label(resume);
        r.getStyleClass().add("hero-resume");
        r.setWrapText(true);
        VBox textes = new VBox(6, sur, t, r);
        HBox.setHgrow(textes, Priority.ALWAYS);
        FontIcon ic = new FontIcon(icone);
        ic.setIconSize(64);
        ic.getStyleClass().add("hero-icone");
        StackPane rond = new StackPane(ic);
        rond.getStyleClass().add("hero-rond");
        rond.setMinSize(120, 120);
        rond.setMaxSize(120, 120);
        HBox h = new HBox(24, textes, rond);
        h.setAlignment(Pos.CENTER_LEFT);
        h.getStyleClass().add("hero");
        return h;
    }

    /** Indicateur : icône dans une pastille colorée, grande valeur et libellé. {@code variante} : succes, info, attente, danger, neutre. */
    public static VBox indicateur(String icone, String valeur, String libelle, String variante) {
        FontIcon ic = new FontIcon(icone);
        ic.setIconSize(22);
        ic.getStyleClass().add("kpi-icone");
        StackPane pastille = new StackPane(ic);
        pastille.getStyleClass().addAll("kpi-pastille", "kpi-" + variante);
        pastille.setMinSize(44, 44);
        pastille.setMaxSize(44, 44);
        Label v = new Label(valeur);
        v.getStyleClass().add("kpi-valeur");
        Label l = new Label(libelle);
        l.getStyleClass().add("kpi-libelle");
        l.setWrapText(true);
        VBox c = new VBox(10, pastille, v, l);
        c.getStyleClass().add("kpi");
        HBox.setHgrow(c, Priority.ALWAYS);
        c.setMinWidth(0);
        c.setPrefWidth(100); // même largeur pour tous les indicateurs d'une rangée
        c.setMaxWidth(Double.MAX_VALUE);
        return c;
    }

    /** Ligne d'indicateurs de même largeur. */
    public static HBox rangee(Node... indicateurs) {
        HBox h = new HBox(16, indicateurs);
        h.setFillHeight(true);
        return h;
    }

    /** Avatar rond avec les initiales (« Mame Diarra Thiam » → « MT »). */
    public static StackPane avatar(String nom) {
        String[] mots = nom.strip().split("\\s+");
        String initiales = mots.length == 0 || mots[0].isEmpty() ? "?"
                : (mots[0].substring(0, 1) + (mots.length > 1 ? mots[mots.length - 1].substring(0, 1) : "")).toUpperCase(Locale.FRENCH);
        Label l = new Label(initiales);
        l.getStyleClass().add("avatar-texte");
        StackPane p = new StackPane(l);
        p.getStyleClass().add("avatar");
        p.setMinSize(42, 42);
        p.setMaxSize(42, 42);
        return p;
    }

    /** Heure d'un rendez-vous dans un bloc arrondi. */
    public static VBox blocHeure(LocalDateTime debut) {
        Label h = new Label(Formats.HEURE.format(debut));
        h.getStyleClass().add("bloc-heure-texte");
        VBox b = new VBox(h);
        b.setAlignment(Pos.CENTER);
        b.getStyleClass().add("bloc-heure");
        b.setMinWidth(78);
        return b;
    }

    /** Avancement de la journée : « 3 patients vus sur 8 » et barre de progression. */
    public static VBox progression(long faits, long total, String libelle) {
        Label l = new Label(libelle);
        l.getStyleClass().add("progression-libelle");
        Label pct = new Label(total == 0 ? "—" : Math.round(100.0 * faits / total) + " %");
        pct.getStyleClass().add("progression-pct");
        HBox haut = new HBox(l, Composants.ressort(), pct);
        haut.setAlignment(Pos.CENTER_LEFT);
        ProgressBar barre = new ProgressBar(total == 0 ? 0 : (double) faits / total);
        barre.setMaxWidth(Double.MAX_VALUE);
        barre.getStyleClass().add("progression-jour");
        VBox v = new VBox(8, haut, barre);
        v.getStyleClass().add("carte");
        return v;
    }

    /**
     * En-tête de page : pastille avec l'icône de l'entrée de menu, sur-titre (espace · date), titre, description,
     * et l'icône en filigrane à droite. Le titre et la description existants sont repris tels quels (le contrôleur
     * de la page peut continuer à modifier leur texte).
     */
    public static HBox enTetePage(String icone, String surTitre, Label titre, Label description, Node actions) {
        FontIcon ic = new FontIcon(icone);
        ic.getStyleClass().add("en-tete-icone");
        StackPane pastille = new StackPane(ic);
        pastille.getStyleClass().add("en-tete-pastille");
        Label sur = new Label(surTitre.toUpperCase(Locale.FRENCH));
        sur.getStyleClass().add("en-tete-surtitre");
        titre.getStyleClass().setAll("label", "en-tete-titre");
        VBox textes = new VBox(4, sur, titre);
        if (description != null) {
            description.getStyleClass().setAll("label", "en-tete-description");
            textes.getChildren().add(description);
        }
        HBox.setHgrow(textes, Priority.ALWAYS);
        Node droite = actions;
        if (droite == null) {
            FontIcon filigrane = new FontIcon(icone);
            filigrane.getStyleClass().add("en-tete-filigrane");
            droite = filigrane;
        }
        HBox h = new HBox(18, pastille, textes, droite);
        h.setAlignment(Pos.CENTER_LEFT);
        h.getStyleClass().add("en-tete-page");
        return h;
    }

    /** En-tête d'une carte de liste : titre à gauche, élément libre à droite. */
    public static HBox enTete(String titre, Node droite) {
        Label t = new Label(titre);
        t.getStyleClass().add("titre-carte");
        HBox h = droite == null ? new HBox(t) : new HBox(12, t, Composants.ressort(), droite);
        h.setAlignment(Pos.CENTER_LEFT);
        h.getStyleClass().add("entete-carte");
        return h;
    }
}
