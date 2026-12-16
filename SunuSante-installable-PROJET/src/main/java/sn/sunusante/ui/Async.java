package sn.sunusante.ui;

import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.scene.Node;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import sn.sunusante.ui.mvc.MessagesErreur;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

/**
 * Exécute les appels de service HORS du thread JavaFX (l'écran ne se fige jamais) et revient sur le thread
 * JavaFX pour afficher le résultat. Les erreurs sont toujours traitées (jamais avalées silencieusement).
 */
public final class Async {

    private static final Logger LOG = LoggerFactory.getLogger(Async.class);
    private static final ExecutorService EXECUTEUR = Executors.newFixedThreadPool(4, r -> {
        Thread t = new Thread(r, "sunusante-travail");
        t.setDaemon(true);
        return t;
    });

    private Async() {
    }

    /**
     * @param occupe noeud désactivé pendant le travail (bouton cliqué) : empêche le double clic.
     */
    public static <T> void executer(Node occupe, Callable<T> travail, Consumer<T> succes, Consumer<Throwable> echec) {
        if (occupe != null) {
            occupe.setDisable(true);
        }
        Task<T> tache = new Task<>() {
            @Override
            protected T call() throws Exception {
                return travail.call();
            }
        };
        tache.setOnSucceeded(e -> {
            if (occupe != null) {
                occupe.setDisable(false);
            }
            succes.accept(tache.getValue());
        });
        tache.setOnFailed(e -> {
            if (occupe != null) {
                occupe.setDisable(false);
            }
            Throwable erreur = tache.getException();
            if (!estAttendue(erreur)) {
                LOG.error("Erreur inattendue", erreur);
            }
            echec.accept(erreur);
        });
        EXECUTEUR.submit(tache);
    }

    /** Message affichable pour une erreur quelconque. */
    public static String message(Throwable e) {
        return MessagesErreur.message(e);
    }

    private static boolean estAttendue(Throwable e) {
        return MessagesErreur.estAttendue(e);
    }

    public static void surFx(Runnable r) {
        if (Platform.isFxApplicationThread()) {
            r.run();
        } else {
            Platform.runLater(r);
        }
    }
}
