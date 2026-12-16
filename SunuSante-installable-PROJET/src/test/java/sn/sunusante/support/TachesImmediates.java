package sn.sunusante.support;

import sn.sunusante.ui.mvc.Taches;

import java.util.concurrent.Callable;
import java.util.function.Consumer;

/** Tâches exécutées tout de suite, sur le thread du test : le contrôleur appelle le Modèle sans attente. */
public final class TachesImmediates implements Taches {

    @Override
    public <T> void executer(Callable<T> travail, Consumer<T> succes, Consumer<Throwable> echec) {
        T resultat;
        try {
            resultat = travail.call();
        } catch (Exception e) {
            echec.accept(e);
            return;
        }
        succes.accept(resultat);
    }
}
