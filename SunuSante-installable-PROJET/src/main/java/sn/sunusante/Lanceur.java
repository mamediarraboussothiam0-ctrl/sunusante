package sn.sunusante;

import javafx.application.Application;

import java.util.Locale;
import java.util.TimeZone;

/**
 * Point d'entrée. Classe distincte de {@link App} : nécessaire pour lancer JavaFX depuis un JAR
 * exécutable sans module-info ({@code java -jar sunusante.jar}).
 */
public final class Lanceur {

    private Lanceur() {
    }

    public static void main(String[] args) {
        TimeZone.setDefault(TimeZone.getTimeZone(Contexte.DAKAR));
        Locale.setDefault(Locale.FRANCE);
        Application.launch(App.class, args);
    }
}
