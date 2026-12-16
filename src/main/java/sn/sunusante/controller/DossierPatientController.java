package sn.sunusante.controller;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.layout.VBox;
import sn.sunusante.Contexte;

/** Contrôleur de DossierPatient.fxml : le dossier médical d'un patient, vu par son médecin. */
public final class DossierPatientController {

    private final Contexte ctx;
    private final EspaceMedecinController espace;
    private long dossierId;

    @FXML private Button retour;
    @FXML private Bandeau messages;
    @FXML private VBox contenu;
    @FXML private ProgressIndicator chargement;

    public DossierPatientController(Contexte ctx, EspaceMedecinController espace) {
        this.ctx = ctx;
        this.espace = espace;
    }

    void ouvrir(long dossierId) {
        this.dossierId = dossierId;
        charger();
    }

    private void charger() {
        Async.executer(null, () -> ctx.consultations.dossier(dossierId), d -> {
            Vues.Vue<DossierBandeauController> bandeau = Vues.charger("DossierBandeau", ctx);
            bandeau.controleur().afficher(d, this::charger, messages);
            Vues.Vue<DossierColonneController> colonne = Vues.charger("DossierColonne", ctx);
            colonne.controleur().afficher(d,
                    id -> espace.ouvrirConsultation(id, () -> espace.ouvrirDossier(dossierId)), this::charger, messages);
            contenu.getChildren().setAll(bandeau.racine(), colonne.racine());
            montrer(retour, true);
            montrer(contenu, true);
            montrer(chargement, false);
        }, e -> {
            montrer(retour, false);
            montrer(contenu, false);
            montrer(chargement, false);
            messages.erreur(Async.message(e));
        });
    }

    @FXML
    private void retour() {
        espace.afficherMesPatients();
    }

    private static void montrer(Node noeud, boolean visible) {
        noeud.setVisible(visible);
        noeud.setManaged(visible);
    }
}
