package sn.sunusante.ui.mvc;

import sn.sunusante.db.AccesDonneesException;
import sn.sunusante.domain.Exceptions.AccesRefuseException;
import sn.sunusante.domain.Exceptions.AuthentificationException;
import sn.sunusante.domain.Exceptions.RegleMetierException;
import sn.sunusante.domain.Exceptions.ValidationException;

/** Traduit une erreur en message affichable. Sans JavaFX : utilisable partout, y compris dans les tests. */
public final class MessagesErreur {

    private MessagesErreur() {
    }

    public static String message(Throwable e) {
        if (e instanceof AccesDonneesException) {
            return "Connexion à la base de données impossible. Vérifiez que MySQL (XAMPP) est démarré, puis réessayez.";
        }
        if (estAttendue(e)) {
            return e.getMessage();
        }
        return "Une erreur inattendue est survenue. Réessayez ; si le problème persiste, contactez l'administrateur.";
    }

    /** Erreur prévue par les règles (saisie, droit, règle métier, base arrêtée) : pas une anomalie à journaliser. */
    public static boolean estAttendue(Throwable e) {
        return e instanceof RegleMetierException || e instanceof ValidationException
                || e instanceof AuthentificationException || e instanceof AccesRefuseException
                || e instanceof AccesDonneesException;
    }
}
