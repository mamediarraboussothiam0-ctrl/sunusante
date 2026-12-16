package sn.sunusante.ui.mvc;

import sn.sunusante.security.Session;

/**
 * Ce que les contrôleurs peuvent demander pour changer d'écran principal. Implémentée par
 * {@link sn.sunusante.ui.Navigateur} ; un contrôleur de page ne remplace jamais la scène lui-même.
 */
public interface Navigation {

    /** Écran de connexion, avec un message d'information facultatif (null = aucun). */
    void connexion(String information);

    void motDePasseOublie();

    /** Ouvre l'espace correspondant au rôle de la personne connectée. */
    void espace(Session session);

    void deconnecter();
}
