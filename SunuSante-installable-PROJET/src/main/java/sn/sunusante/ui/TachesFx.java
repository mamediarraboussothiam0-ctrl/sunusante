package sn.sunusante.ui;

import sn.sunusante.ui.mvc.Taches;

import java.util.concurrent.Callable;
import java.util.function.Consumer;

/** Exécution réelle des tâches des contrôleurs : {@code javafx.concurrent.Task} hors du thread JavaFX (voir {@link Async}). */
public final class TachesFx implements Taches {

    public static final TachesFx INSTANCE = new TachesFx();

    private TachesFx() {
    }

    @Override
    public <T> void executer(Callable<T> travail, Consumer<T> succes, Consumer<Throwable> echec) {
        Async.executer(null, travail, succes, echec);
    }
}
