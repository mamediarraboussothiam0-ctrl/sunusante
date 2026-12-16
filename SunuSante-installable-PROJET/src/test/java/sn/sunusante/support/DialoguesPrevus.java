package sn.sunusante.support;

import sn.sunusante.ui.mvc.Dialogues;

import java.util.Optional;

/** Boîtes de dialogue factices : réponses préparées par le test, et mémoire du dernier texte montré. */
public final class DialoguesPrevus implements Dialogues {

    public boolean reponse = true;
    public String texteSaisi = "";
    public String dernierTitre;
    public String dernierTexte;

    @Override
    public boolean confirmer(String titre, String texte, String boutonOui) {
        dernierTitre = titre;
        dernierTexte = texte;
        return reponse;
    }

    @Override
    public Optional<String> saisirTexte(String titre, String question, String libelle, String boutonOui, String boutonNon) {
        dernierTitre = titre;
        dernierTexte = question;
        return reponse ? Optional.of(texteSaisi) : Optional.empty();
    }
}
