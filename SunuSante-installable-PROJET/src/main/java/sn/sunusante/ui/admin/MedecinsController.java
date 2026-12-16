package sn.sunusante.ui.admin;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import sn.sunusante.domain.Exceptions.ValidationException;
import sn.sunusante.repository.AdminRepository.MedecinAdmin;
import sn.sunusante.repository.AdminRepository.ServiceAdmin;
import sn.sunusante.repository.AdminRepository.SpecialiteAdmin;
import sn.sunusante.service.AdminService;
import sn.sunusante.service.AgendaService;
import sn.sunusante.ui.Composants;
import sn.sunusante.ui.composants.Bandeau;
import sn.sunusante.ui.mvc.ControleurFx;
import sn.sunusante.ui.mvc.MessagesErreur;
import sn.sunusante.ui.mvc.Taches;

import java.util.List;

/**
 * Contrôleur « Médecins » : l'administration crée le compte, le médecin reçoit un email et choisit lui-même son mot
 * de passe ; désactiver un médecin le retire de la prise de rendez-vous. Vue : Medecins.fxml.
 */
public final class MedecinsController extends ControleurFx {

    private record Referentiels(List<SpecialiteAdmin> specialites, List<ServiceAdmin> services) {
    }

    @FXML
    Bandeau bandeau;
    @FXML
    VBox liste;
    @FXML
    ComboBox<String> titre;
    @FXML
    TextField prenom, nom, email, telephone, ordre;
    @FXML
    ComboBox<SpecialiteAdmin> specialite;
    @FXML
    ComboBox<ServiceAdmin> service;
    @FXML
    ComboBox<Integer> duree;

    private final AdminService admin;
    private final Taches taches;

    public MedecinsController(AdminService admin, Taches taches) {
        this.admin = admin;
        this.taches = taches;
        charger("Medecins.fxml");
        titre.getItems().setAll("Dr", "Pr");
        titre.setValue("Dr");
        specialite.setConverter(Lignes.convertisseur(SpecialiteAdmin::libelle));
        duree.getItems().setAll(AgendaService.DUREES_AUTORISEES.stream().sorted().toList());
        duree.setValue(30);
        taches.executer(() -> new Referentiels(admin.specialites(), admin.services()), r -> {
            specialite.getItems().setAll(r.specialites().stream().filter(SpecialiteAdmin::active).toList());
            service.getItems().setAll(r.services().stream().filter(ServiceAdmin::actif).toList());
        }, this::echec);
        charger();
    }

    private void charger() {
        taches.executer(admin::medecins, this::afficher, this::echec);
    }

    private void afficher(List<MedecinAdmin> medecins) {
        liste.getChildren().clear();
        for (MedecinAdmin m : medecins) {
            VBox infos = new VBox(2, Composants.titreCarte(m.titre() + " " + m.nom()),
                    Composants.discret(m.specialite() + " · " + m.service()),
                    Composants.discret(m.email() + (m.telephone() != null ? " · " + m.telephone() : "") + " · "
                            + m.rdvAVenir() + " RDV à venir"));
            HBox.setHgrow(infos, Priority.ALWAYS);
            Label etat = "EN_ATTENTE_VERIFICATION".equals(m.statutCompte())
                    ? Composants.pastille("Compte non activé", "pastille-attention")
                    : m.actif() ? Composants.pastille("Actif", "pastille-succes") : Composants.pastille("Inactif", "pastille-neutre");
            Button bascule = Composants.lien(m.actif() ? "Désactiver" : "Réactiver");
            bascule.setOnAction(e -> basculer(m, bascule));
            HBox h = new HBox(16, infos, etat, bascule);
            h.setAlignment(Pos.CENTER_LEFT);
            liste.getChildren().add(Composants.carte(h));
        }
    }

    @FXML
    void creer() {
        if (specialite.getValue() == null || service.getValue() == null) {
            bandeau.erreur("Choisissez la spécialité et le service.");
            return;
        }
        AdminService.DemandeMedecin d = new AdminService.DemandeMedecin(titre.getValue(), prenom.getText(), nom.getText(),
                email.getText(), telephone.getText(), ordre.getText(), specialite.getValue().id(), service.getValue().id(),
                duree.getValue() == null ? 30 : duree.getValue());
        taches.executer(() -> admin.creerMedecin(d), id -> {
            bandeau.succes("Compte créé. Le médecin a reçu un email pour choisir lui-même son mot de passe.");
            List.of(prenom, nom, email, telephone, ordre).forEach(TextField::clear);
            charger();
        }, this::echec);
    }

    /** Désactiver (ou réactiver) un médecin ; ses rendez-vous déjà pris sont conservés. */
    private void basculer(MedecinAdmin m, Button bouton) {
        bouton.setDisable(true);
        taches.executer(() -> admin.activerMedecin(m.id(), !m.actif()), () -> {
            bandeau.succes(m.actif() ? "Médecin désactivé : il n'est plus proposé aux patients"
                    + (m.rdvAVenir() > 0 ? " (ses " + m.rdvAVenir() + " rendez-vous déjà pris sont conservés)." : ".")
                    : "Médecin réactivé.");
            charger();
        }, this::echec);
    }

    private void echec(Throwable e) {
        bandeau.erreur(e instanceof ValidationException v ? String.join(" ", v.erreurs().values()) : MessagesErreur.message(e));
    }
}
