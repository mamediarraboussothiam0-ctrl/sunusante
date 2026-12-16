package sn.sunusante.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.scene.layout.VBox;
import sn.sunusante.Contexte;
import sn.sunusante.model.Medical.Antecedent;
import sn.sunusante.model.Medical.ConsultationResume;
import sn.sunusante.model.Medical.DossierMedical;
import sn.sunusante.model.Medical.Severite;
import sn.sunusante.model.Medical.TypeAntecedent;

import java.util.List;
import java.util.function.Consumer;

/** Contrôleur de DossierColonne.fxml : antécédents, allergies (ajout) et historique des consultations. */
public final class DossierColonneController {

    private final Contexte ctx;
    private DossierMedical dossier;
    private Runnable recharger;
    private Bandeau messages;

    @FXML private TitledPane panneauAntecedents;
    @FXML private VBox antecedents;
    @FXML private ComboBox<TypeAntecedent> typeAntecedent;
    @FXML private TextField libelleAntecedent;
    @FXML private Button ajouterAntecedent;
    @FXML private TextField substance;
    @FXML private ComboBox<Severite> severite;
    @FXML private Button ajouterAllergie;
    @FXML private TitledPane panneauHistorique;
    @FXML private VBox historique;

    public DossierColonneController(Contexte ctx) {
        this.ctx = ctx;
    }

    @FXML
    private void initialize() {
        typeAntecedent.getItems().setAll(TypeAntecedent.values());
        severite.getItems().setAll(Severite.values());
    }

    /**
     * @param ouvrirConsultation ouverture d'une consultation passée, ou null (pas de lien « Ouvrir »)
     * @param recharger          rechargement de la page après un ajout
     * @param messages           bandeau de la page, pour les erreurs
     */
    void afficher(DossierMedical d, Consumer<Long> ouvrirConsultation, Runnable recharger, Bandeau messages) {
        this.dossier = d;
        this.recharger = recharger;
        this.messages = messages;

        antecedents.getChildren().clear();
        if (d.antecedents().isEmpty()) {
            antecedents.getChildren().add(Composants.discret("Aucun antécédent renseigné."));
        }
        for (Antecedent a : d.antecedents()) {
            antecedents.getChildren().add(Composants.texte("• " + a.type().libelle + " : " + a.libelle()
                    + (a.annee() != null ? " (" + a.annee() + ")" : "") + (a.details() != null ? " — " + a.details() : "")));
        }
        typeAntecedent.setValue(TypeAntecedent.MEDICAL);
        libelleAntecedent.clear();
        substance.clear();
        severite.setValue(Severite.MODEREE);

        historique.getChildren().clear();
        // Seules les consultations clôturées : celle en cours est à droite de l'écran
        List<ConsultationResume> passees = d.consultations().stream().filter(ConsultationResume::cloturee).toList();
        if (passees.isEmpty()) {
            historique.getChildren().add(Composants.discret("Première consultation dans l'établissement."));
        }
        for (ConsultationResume c : passees) {
            Label titre = new Label(Formats.DATE_COURTE.format(c.debut()) + " — " + c.specialite() + " — " + c.medecin());
            titre.getStyleClass().add("libelle");
            VBox bloc = new VBox(2, titre, Composants.texte("Motif : " + c.motif()));
            if (c.diagnostic() != null) {
                bloc.getChildren().add(Composants.texte("Diagnostic : " + c.diagnostic()));
            }
            if (c.recommandations() != null) {
                bloc.getChildren().add(Composants.discret("Conduite : " + c.recommandations()));
            }
            if (ouvrirConsultation != null) {
                Button ouvrir = Composants.lien("Ouvrir");
                ouvrir.setOnAction(e -> ouvrirConsultation.accept(c.id()));
                bloc.getChildren().add(ouvrir);
            }
            bloc.getStyleClass().add("ligne-liste");
            historique.getChildren().add(bloc);
        }
        panneauAntecedents.setText("Antécédents (" + d.antecedents().size() + ")");
        panneauHistorique.setText("Consultations précédentes (" + passees.size() + ")");
    }

    @FXML
    private void ajouterAntecedent() {
        Async.executer(ajouterAntecedent, () -> {
            ctx.consultations.ajouterAntecedent(dossier.dossier().id(), typeAntecedent.getValue(), libelleAntecedent.getText(),
                    null, null);
            return null;
        }, ok -> recharger.run(), err -> messages.erreur(Async.message(err)));
    }

    @FXML
    private void ajouterAllergie() {
        Async.executer(ajouterAllergie, () -> {
            ctx.consultations.ajouterAllergie(dossier.dossier().id(), substance.getText(), null, severite.getValue());
            return null;
        }, ok -> recharger.run(), err -> messages.erreur(Async.message(err)));
    }
}
