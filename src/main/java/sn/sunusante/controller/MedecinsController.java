package sn.sunusante.controller;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import sn.sunusante.Contexte;
import sn.sunusante.dao.AdminRepository.MedecinAdmin;
import sn.sunusante.dao.AdminRepository.ServiceAdmin;
import sn.sunusante.dao.AdminRepository.SpecialiteAdmin;
import sn.sunusante.model.Exceptions.ValidationException;
import sn.sunusante.service.AdminService;
import sn.sunusante.service.AgendaService;

import java.util.List;

/** Contrôleur de Medecins.fxml : médecins de l'établissement et création d'un compte médecin. */
public final class MedecinsController {

    private final Contexte ctx;
    private final EspaceAdminController espace;

    @FXML private Bandeau bandeau;
    @FXML private FlowPane liste;
    @FXML private Label resume;
    @FXML private VBox formulaire;
    @FXML private Button ouvrir;
    @FXML private ComboBox<String> titre;
    @FXML private TextField prenom;
    @FXML private TextField nom;
    @FXML private TextField email;
    @FXML private TextField tel;
    @FXML private TextField ordre;
    @FXML private javafx.scene.control.PasswordField motDePasse;
    @FXML private ComboBox<SpecialiteAdmin> specialite;
    @FXML private ComboBox<ServiceAdmin> service;
    @FXML private ComboBox<Integer> duree;
    @FXML private Button creer;
    @FXML private Label titreFormulaire;
    @FXML private Label aideFormulaire;
    @FXML private VBox blocMotDePasse;
    @FXML private Label libelleMotDePasse;

    /** Médecin en cours de modification, ou null quand le formulaire sert à créer un compte. */
    private Long enModification;

    public MedecinsController(Contexte ctx, EspaceAdminController espace) {
        this.ctx = ctx;
        this.espace = espace;
    }

    @FXML
    private void initialize() {
        titre.getItems().setAll("Dr", "Pr");
        titre.setValue("Dr");
        specialite.setConverter(new StringConverter<>() {
            @Override
            public String toString(SpecialiteAdmin s) {
                return s == null ? "" : s.libelle();
            }

            @Override
            public SpecialiteAdmin fromString(String s) {
                return null;
            }
        });
        duree.getItems().setAll(AgendaService.DUREES_AUTORISEES.stream().sorted().toList());
        duree.setValue(30);
        Async.executer(null, () -> List.of(ctx.admin.specialites(), ctx.admin.services()), l -> {
            @SuppressWarnings("unchecked") List<SpecialiteAdmin> s = (List<SpecialiteAdmin>) l.get(0);
            @SuppressWarnings("unchecked") List<ServiceAdmin> sv = (List<ServiceAdmin>) l.get(1);
            specialite.getItems().setAll(s.stream().filter(SpecialiteAdmin::active).toList());
            service.getItems().setAll(sv.stream().filter(ServiceAdmin::actif).toList());
        }, e -> bandeau.erreur(Async.message(e)));
        charger();
    }

    private void charger() {
        Async.executer(null, ctx.admin::medecins, medecins -> {
            liste.getChildren().clear();
            long actifs = medecins.stream().filter(MedecinAdmin::actif).count();
            resume.setText(medecins.size() + " médecin(s)  ·  " + actifs + " actif(s), proposé(s) aux patients");
            for (MedecinAdmin m : medecins) {
                Label nomMedecin = new Label(m.titre() + " " + m.nom());
                nomMedecin.getStyleClass().add("titre-carte");
                // Nom long : passe à la ligne au lieu d'être coupé par « … »
                nomMedecin.setWrapText(true);
                nomMedecin.setMinHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
                Label specialiteMedecin = new Label(m.specialite());
                specialiteMedecin.getStyleClass().add("specialite-medecin");
                VBox identite = new VBox(2, nomMedecin, specialiteMedecin);
                HBox.setHgrow(identite, Priority.ALWAYS);
                HBox haut = new HBox(12, Tableaux.avatar(m.nom()), identite);
                haut.setAlignment(Pos.CENTER_LEFT);
                VBox details = new VBox(4, Composants.discret(m.service()),
                        Composants.discret(m.email() + (m.telephone() != null ? "  ·  " + m.telephone() : "")));
                Label rdv = new Label(m.rdvAVenir() + " rendez-vous à venir");
                rdv.getStyleClass().add("libelle");
                Label etat;
                if ("EN_ATTENTE_VERIFICATION".equals(m.statutCompte())) {
                    etat = Composants.pastille("Non activé", "pastille-attention");
                    etat.setTooltip(new javafx.scene.control.Tooltip("Compte non activé : le médecin ne s'est pas encore connecté."));
                } else {
                    etat = m.actif() ? Composants.pastille("Actif", "pastille-succes") : Composants.pastille("Inactif", "pastille-neutre");
                }
                Button bascule = Composants.lien(m.actif() ? "Désactiver" : "Réactiver");
                bascule.setOnAction(e -> Async.executer(bascule, () -> {
                    ctx.admin.activerMedecin(m.id(), !m.actif());
                    return null;
                }, ok -> {
                    bandeau.succes(m.actif() ? "Médecin désactivé : il n'est plus proposé aux patients"
                            + (m.rdvAVenir() > 0 ? " (ses " + m.rdvAVenir() + " rendez-vous déjà pris sont conservés)." : ".")
                            : "Médecin réactivé.");
                    espace.afficherMedecins();
                }, err -> bandeau.erreur(Async.message(err))));
                Button modifier = Composants.lien("Modifier");
                modifier.setOnAction(e -> modifier(m.id(), modifier));
                // Les deux actions gardent toujours leur texte entier (jamais « Mo… » ni « Désa… »)
                modifier.setMinWidth(javafx.scene.layout.Region.USE_PREF_SIZE);
                bascule.setMinWidth(javafx.scene.layout.Region.USE_PREF_SIZE);
                HBox bas = new HBox(10, etat, Composants.ressort(), modifier, bascule);
                bas.setAlignment(Pos.CENTER_LEFT);
                VBox carte = Composants.carte(haut, details, rdv, bas);
                carte.setSpacing(12);
                carte.setPrefWidth(300);
                carte.getStyleClass().add("carte-medecin");
                liste.getChildren().add(carte);
            }
        }, e -> bandeau.erreur(Async.message(e)));
    }

    @FXML
    private void ouvrirFormulaire() {
        enModification = null;
        viderFormulaire();
        titreFormulaire.setText("Nouveau médecin");
        aideFormulaire.setText("Donnez au médecin un mot de passe provisoire : à sa première connexion, il le remplacera par "
                + "son propre mot de passe, que l'administration ne connaîtra jamais.");
        libelleMotDePasse.setText("Mot de passe provisoire");
        afficherMotDePasse(true);
        creer.setText("Créer le compte");
        montrerFormulaire();
    }

    /** Ouvre le même formulaire, pré-rempli avec le médecin choisi, pour corriger une erreur de saisie. */
    private void modifier(long medecinId, Button bouton) {
        Async.executer(bouton, () -> ctx.admin.ficheMedecin(medecinId), f -> {
            enModification = f.id();
            viderFormulaire();
            titre.setValue(f.titre());
            prenom.setText(f.prenom());
            nom.setText(f.nom());
            email.setText(f.email());
            tel.setText(f.telephone() == null ? "" : f.telephone());
            ordre.setText(f.numeroOrdre() == null ? "" : f.numeroOrdre());
            specialite.setValue(specialite.getItems().stream().filter(s -> s.id() == f.specialiteId()).findFirst().orElse(null));
            service.setValue(service.getItems().stream().filter(s -> s.id() == f.serviceId()).findFirst().orElse(null));
            duree.setValue(f.duree());
            titreFormulaire.setText("Modifier le médecin");
            if (f.jamaisConnecte()) {
                aideFormulaire.setText("Corrigez les champs erronés. Ce médecin ne s'est encore jamais connecté : vous pouvez "
                        + "aussi lui donner un nouveau mot de passe provisoire (laissez vide pour garder l'actuel).");
                libelleMotDePasse.setText("Nouveau mot de passe provisoire (facultatif)");
            } else {
                aideFormulaire.setText("Corrigez les champs erronés. Ce médecin a déjà choisi son mot de passe, qui lui "
                        + "appartient : en cas d'oubli, utilisez « Réinitialiser l'accès » dans la page Comptes.");
            }
            afficherMotDePasse(f.jamaisConnecte());
            creer.setText("Enregistrer les modifications");
            montrerFormulaire();
        }, err -> bandeau.erreur(Async.message(err)));
    }

    private void montrerFormulaire() {
        formulaire.setVisible(true);
        formulaire.setManaged(true);
        ouvrir.setDisable(true);
        prenom.requestFocus();
        // Le bouton « Modifier » est souvent plus bas dans la page : on remonte jusqu'au formulaire
        for (javafx.scene.Node n = formulaire.getParent(); n != null; n = n.getParent()) {
            if (n instanceof javafx.scene.control.ScrollPane sp) {
                sp.setVvalue(0);
                break;
            }
        }
    }

    private void afficherMotDePasse(boolean visible) {
        blocMotDePasse.setVisible(visible);
        blocMotDePasse.setManaged(visible);
    }

    private void viderFormulaire() {
        motDePasse.clear();
        for (TextField t : List.of(prenom, nom, email, tel, ordre)) {
            t.clear();
        }
        titre.setValue("Dr");
        duree.setValue(30);
    }

    @FXML
    private void fermerFormulaire() {
        formulaire.setVisible(false);
        formulaire.setManaged(false);
        ouvrir.setDisable(false);
        enModification = null;
    }

    @FXML
    private void creer() {
        if (specialite.getValue() == null || service.getValue() == null) {
            bandeau.erreur("Choisissez la spécialité et le service.");
            return;
        }
        AdminService.DemandeMedecin demande = new AdminService.DemandeMedecin(titre.getValue(), prenom.getText(),
                nom.getText(), email.getText(), tel.getText(), ordre.getText(), specialite.getValue().id(),
                service.getValue().id(), duree.getValue(), motDePasse.getText());
        Long id = enModification;
        Async.executer(creer, () -> {
                    if (id == null) {
                        ctx.admin.creerMedecin(demande);
                    } else {
                        ctx.admin.modifierMedecin(id, demande);
                    }
                    return null;
                },
                ok -> {
                    bandeau.succes(id == null
                            ? "Compte créé. Remettez le mot de passe provisoire au médecin : il choisira le sien à sa première connexion."
                            : "Médecin modifié.");
                    viderFormulaire();
                    fermerFormulaire();
                    charger();
                }, err -> bandeau.erreur(err instanceof ValidationException v ? String.join(" ", v.erreurs().values())
                        : Async.message(err)));
    }
}
