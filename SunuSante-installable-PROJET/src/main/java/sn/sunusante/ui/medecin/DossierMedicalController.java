package sn.sunusante.ui.medecin;

import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import sn.sunusante.domain.Enumerations.PrecisionNaissance;
import sn.sunusante.domain.Medical.Allergie;
import sn.sunusante.domain.Medical.Antecedent;
import sn.sunusante.domain.Medical.ConsultationResume;
import sn.sunusante.domain.Medical.DossierMedical;
import sn.sunusante.domain.Medical.Severite;
import sn.sunusante.domain.Medical.TypeAntecedent;
import sn.sunusante.domain.Patient;
import sn.sunusante.domain.Telephone;
import sn.sunusante.service.ConsultationService;
import sn.sunusante.ui.Composants;
import sn.sunusante.ui.mvc.ControleurFx;
import sn.sunusante.ui.mvc.MessagesErreur;
import sn.sunusante.ui.mvc.Taches;
import sn.sunusante.ui.mvc.Textes;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.function.LongConsumer;

/**
 * Contrôleur du composant « dossier médical », réutilisé dans la consultation et dans « Mes patients ». Il est le
 * contrôleur de DEUX fichiers FXML : le bandeau patient ({@link #bandeau()}) et la colonne du dossier
 * ({@link #racine()}), que la page hôte place où elle veut.
 */
public final class DossierMedicalController extends ControleurFx {

    /** Ce que la page hôte fournit au composant. */
    public interface Hote {
        /** Recharger la page (le dossier a changé). */
        void recharger();

        void succes(String message);

        void erreur(String message);
    }

    // BandeauPatient.fxml
    @FXML
    Label nomPatient, infosPatient;
    @FXML
    HBox identite;
    @FXML
    FlowPane allergies;

    // DossierColonne.fxml
    @FXML
    TitledPane paneAntecedents, paneHistorique;
    @FXML
    VBox listeAntecedents, historique;
    @FXML
    ComboBox<TypeAntecedent> typeAntecedent;
    @FXML
    TextField libelleAntecedent, substance;
    @FXML
    ComboBox<Severite> severite;

    private final Parent bandeau;
    private final ConsultationService consultations;
    private final Taches taches;
    private final Clock horloge;
    private final Hote hote;
    /** Ouvre une consultation précédente, ou null si ce n'est pas proposé sur cette page. */
    private final LongConsumer ouvrirConsultation;
    private DossierMedical dossier;

    public DossierMedicalController(ConsultationService consultations, Taches taches, Clock horloge, Hote hote,
                                    LongConsumer ouvrirConsultation) {
        this.consultations = consultations;
        this.taches = taches;
        this.horloge = horloge;
        this.hote = hote;
        this.ouvrirConsultation = ouvrirConsultation;
        bandeau = chargerFxml(this, "BandeauPatient.fxml");
        charger("DossierColonne.fxml");
        typeAntecedent.getItems().setAll(TypeAntecedent.values());
        typeAntecedent.setValue(TypeAntecedent.MEDICAL);
        severite.getItems().setAll(Severite.values());
        severite.setValue(Severite.MODEREE);
    }

    /** Bandeau patient (identité, allergies en rouge), à placer en haut de la page. */
    public Parent bandeau() {
        return bandeau;
    }

    public void afficher(DossierMedical d) {
        dossier = d;
        Patient p = d.patient();
        nomPatient.setText(p.nomComplet());
        String age = p.age(LocalDate.now(horloge)) + " ans" + (p.precisionNaissance() == PrecisionNaissance.ANNEE ? " (environ)" : "");
        infosPatient.setText(p.sexe().libelle + " · " + age + " · Dossier " + d.dossier().numeroDossier() + " · "
                + Telephone.formater(p.telephone()) + " · " + p.couvertureType().libelle);
        identite.getChildren().clear();
        if (d.dossier().identiteVerifiee()) {
            identite.getChildren().add(Composants.pastille("Identité vérifiée", "pastille-succes"));
        } else {
            Button valider = Composants.lien("J'ai vu sa pièce d'identité → valider le dossier");
            valider.setOnAction(e -> validerIdentite(valider));
            identite.getChildren().addAll(Composants.pastille("Identité non vérifiée", "pastille-attention"), valider);
        }
        allergies.getChildren().clear();
        if (d.allergies().isEmpty()) {
            allergies.getChildren().add(Composants.discret("Aucune allergie connue"));
        }
        for (Allergie a : d.allergies()) {
            allergies.getChildren().add(Composants.pastille("⚠ " + a.substance() + (a.reaction() != null ? " (" + a.reaction() + ")" : ""),
                    a.severite() == Severite.LEGERE ? "pastille-attention" : "pastille-danger"));
        }

        paneAntecedents.setText("Antécédents (" + d.antecedents().size() + ")");
        listeAntecedents.getChildren().clear();
        if (d.antecedents().isEmpty()) {
            listeAntecedents.getChildren().add(Composants.discret("Aucun antécédent renseigné."));
        }
        for (Antecedent a : d.antecedents()) {
            listeAntecedents.getChildren().add(Composants.texte("• " + a.type().libelle + " : " + a.libelle()
                    + (a.annee() != null ? " (" + a.annee() + ")" : "") + (a.details() != null ? " — " + a.details() : "")));
        }

        // Seules les consultations clôturées : celle en cours est à droite de l'écran
        List<ConsultationResume> passees = d.consultations().stream().filter(ConsultationResume::cloturee).toList();
        paneHistorique.setText("Consultations précédentes (" + passees.size() + ")");
        historique.getChildren().clear();
        if (passees.isEmpty()) {
            historique.getChildren().add(Composants.discret("Première consultation dans l'établissement."));
        }
        for (ConsultationResume c : passees) {
            Label titre = new Label(Textes.DATE_COURTE.format(c.debut()) + " — " + c.specialite() + " — " + c.medecin());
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
    }

    private void validerIdentite(Button bouton) {
        bouton.setDisable(true);
        taches.executer(() -> consultations.validerIdentite(dossier.dossier().id()), () -> {
            hote.succes("Dossier validé : l'identité du patient a été vérifiée.");
            hote.recharger();
        }, this::echec);
    }

    @FXML
    void ajouterAntecedent() {
        taches.executer(() -> consultations.ajouterAntecedent(dossier.dossier().id(), typeAntecedent.getValue(),
                libelleAntecedent.getText(), null, null), this::apresAjout, this::echec);
    }

    @FXML
    void ajouterAllergie() {
        taches.executer(() -> consultations.ajouterAllergie(dossier.dossier().id(), substance.getText(), null,
                severite.getValue()), this::apresAjout, this::echec);
    }

    private void apresAjout() {
        libelleAntecedent.clear();
        substance.clear();
        hote.recharger();
    }

    private void echec(Throwable e) {
        hote.erreur(MessagesErreur.message(e));
    }
}
