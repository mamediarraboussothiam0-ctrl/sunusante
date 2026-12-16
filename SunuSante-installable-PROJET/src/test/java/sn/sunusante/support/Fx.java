package sn.sunusante.support;

import javafx.application.Platform;
import org.junit.jupiter.api.Assumptions;

import java.awt.GraphicsEnvironment;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Démarre JavaFX pour les tests d'écran et exécute du code sur le thread JavaFX (obligatoire pour créer une Vue FXML
 * et toucher à ses contrôles). Sans écran (serveur d'intégration), ces tests sont ignorés.
 */
public final class Fx {

    @FunctionalInterface
    public interface Action {
        void executer() throws Exception;
    }

    private Fx() {
    }

    public static void demarrer() throws InterruptedException {
        Assumptions.assumeFalse(GraphicsEnvironment.isHeadless(), "pas d'écran : tests JavaFX ignorés");
        CountDownLatch pret = new CountDownLatch(1);
        try {
            Platform.startup(pret::countDown);
        } catch (IllegalStateException dejaDemarre) {
            pret.countDown();
        }
        pret.await(10, TimeUnit.SECONDS);
        Platform.setImplicitExit(false);
    }

    /** Exécute l'action sur le thread JavaFX et attend la fin ; les erreurs et échecs d'assertion remontent au test. */
    public static void sur(Action action) throws Exception {
        sur(() -> {
            action.executer();
            return null;
        });
    }

    public static <T> T sur(Callable<T> travail) throws Exception {
        AtomicReference<T> resultat = new AtomicReference<>();
        AtomicReference<Throwable> erreur = new AtomicReference<>();
        CountDownLatch fini = new CountDownLatch(1);
        Platform.runLater(() -> {
            try {
                resultat.set(travail.call());
            } catch (Throwable t) {
                erreur.set(t);
            } finally {
                fini.countDown();
            }
        });
        if (!fini.await(60, TimeUnit.SECONDS)) {
            throw new AssertionError("Délai dépassé sur le thread JavaFX");
        }
        if (erreur.get() instanceof Exception e) {
            throw e;
        }
        if (erreur.get() instanceof Error e) {
            throw e;
        }
        return resultat.get();
    }
}
