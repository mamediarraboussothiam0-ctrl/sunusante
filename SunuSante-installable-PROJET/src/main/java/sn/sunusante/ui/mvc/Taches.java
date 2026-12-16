package sn.sunusante.ui.mvc;

import java.util.concurrent.Callable;
import java.util.function.Consumer;

/**
 * Comment un contrôleur fait exécuter un appel de service.
 * <ul>
 *   <li>dans l'application ({@link sn.sunusante.ui.TachesFx}) : en arrière-plan dans une {@code javafx.concurrent.Task},
 *       le résultat revenant sur le thread JavaFX — l'écran ne se fige jamais ;</li>
 *   <li>dans les tests : immédiatement, sur le thread du test — le contrôleur se teste sans attendre.</li>
 * </ul>
 * Dans les tests, les appels au Modèle sont ainsi synchrones.
 */
public interface Taches {

    <T> void executer(Callable<T> travail, Consumer<T> succes, Consumer<Throwable> echec);

    /** Variante pour un travail sans résultat. */
    default void executer(Travail travail, Runnable succes, Consumer<Throwable> echec) {
        executer(() -> {
            travail.executer();
            return Boolean.TRUE;
        }, ok -> succes.run(), echec);
    }

    @FunctionalInterface
    interface Travail {
        void executer() throws Exception;
    }
}
