package sn.sunusante.controller;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.reflect.Constructor;
import java.net.URL;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Objects;

/**
 * Charge une vue FXML ({@code /sn/sunusante/fxml/Nom.fxml}) et crée son contrôleur (déclaré par
 * {@code fx:controller}) en lui passant ce dont il a besoin, choisi parmi les objets fournis :
 * contexte, navigateur, session, contrôleur de l'espace parent, données de la page…
 */
public final class Vues {

    /** Une vue chargée : sa racine (à afficher) et son contrôleur. */
    public record Vue<C>(Parent racine, C controleur) {
    }

    private Vues() {
    }

    /**
     * @param dependances objets que le constructeur du contrôleur peut recevoir (les valeurs null sont ignorées).
     *                    Le constructeur retenu est celui qui accepte le plus de ces objets.
     */
    public static <C> Vue<C> charger(String nom, Object... dependances) {
        URL fichier = Vues.class.getResource("/sn/sunusante/fxml/" + nom + ".fxml");
        if (fichier == null) {
            throw new IllegalArgumentException("Vue introuvable : " + nom + ".fxml");
        }
        Object[] disponibles = Arrays.stream(dependances).filter(Objects::nonNull).toArray();
        FXMLLoader loader = new FXMLLoader(fichier);
        loader.setControllerFactory(type -> creer(type, disponibles));
        try {
            Parent racine = loader.load();
            return new Vue<>(racine, loader.getController());
        } catch (IOException e) {
            throw new UncheckedIOException("Chargement impossible de " + nom + ".fxml", e);
        }
    }

    private static Object creer(Class<?> type, Object[] disponibles) {
        Constructor<?> choisi = Arrays.stream(type.getDeclaredConstructors())
                .filter(c -> arguments(c, disponibles) != null)
                .max(Comparator.comparingInt(Constructor::getParameterCount))
                .orElseThrow(() -> new IllegalStateException("Aucun constructeur utilisable pour " + type.getSimpleName()));
        try {
            choisi.setAccessible(true);
            return choisi.newInstance(arguments(choisi, disponibles));
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Impossible de créer le contrôleur " + type.getSimpleName(), e);
        }
    }

    /** Arguments du constructeur pris dans l'ordre de ses paramètres, ou null s'il en manque un. */
    private static Object[] arguments(Constructor<?> c, Object[] disponibles) {
        Class<?>[] types = c.getParameterTypes();
        Object[] args = new Object[types.length];
        for (int i = 0; i < types.length; i++) {
            Class<?> t = types[i];
            args[i] = Arrays.stream(disponibles).filter(t::isInstance).findFirst().orElse(null);
            if (args[i] == null) {
                return null;
            }
        }
        return args;
    }
}
