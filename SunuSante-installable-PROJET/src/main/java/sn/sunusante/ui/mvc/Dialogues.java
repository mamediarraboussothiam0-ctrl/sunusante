package sn.sunusante.ui.mvc;

import java.util.Optional;

/**
 * Boîtes de dialogue demandées par les contrôleurs. Dans l'application : de vraies fenêtres JavaFX
 * ({@link sn.sunusante.ui.DialoguesFx}) ; dans les tests : des réponses préparées (une boîte modale bloquerait le test).
 */
public interface Dialogues {

    /** @return vrai si l'utilisateur clique sur {@code boutonOui} */
    boolean confirmer(String titre, String texte, String boutonOui);

    /**
     * Demande un texte (ex. motif). Vide si l'utilisateur renonce ; une chaîne (éventuellement vide) s'il confirme.
     */
    Optional<String> saisirTexte(String titre, String question, String libelle, String boutonOui, String boutonNon);
}
