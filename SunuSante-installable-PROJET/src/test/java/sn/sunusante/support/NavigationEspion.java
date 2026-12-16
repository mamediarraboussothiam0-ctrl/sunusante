package sn.sunusante.support;

import sn.sunusante.security.Session;
import sn.sunusante.ui.mvc.Navigation;

/** Navigation factice : retient le dernier écran demandé par un contrôleur. */
public final class NavigationEspion implements Navigation {

    public String ecran;
    public String information;
    public Session session;

    @Override
    public void connexion(String information) {
        this.ecran = "connexion";
        this.information = information;
    }

    @Override
    public void motDePasseOublie() {
        this.ecran = "motDePasseOublie";
    }

    @Override
    public void espace(Session session) {
        this.ecran = "espace";
        this.session = session;
    }

    @Override
    public void deconnecter() {
        this.ecran = "deconnexion";
    }
}
