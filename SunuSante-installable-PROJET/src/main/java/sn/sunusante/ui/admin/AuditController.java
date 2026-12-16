package sn.sunusante.ui.admin;

import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;
import sn.sunusante.repository.AdminRepository.LigneAudit;
import sn.sunusante.service.AdminService;
import sn.sunusante.ui.Formats;
import sn.sunusante.ui.composants.Bandeau;
import sn.sunusante.ui.mvc.ControleurFx;
import sn.sunusante.ui.mvc.MessagesErreur;
import sn.sunusante.ui.mvc.Taches;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.Function;

/**
 * Contrôleur « Journal d'audit » : recherche filtrée (1000 lignes au plus) et export CSV de ce qui est affiché. Les
 * colonnes de la {@link TableView} sont déclarées dans Audit.fxml ; ici on dit seulement quelle valeur chaque colonne
 * affiche (cellValueFactory).
 */
public final class AuditController extends ControleurFx {

    private static final DateTimeFormatter HORODATAGE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    @FXML
    DatePicker du, au;
    @FXML
    ComboBox<String> resultat;
    @FXML
    TextField action, compte;
    @FXML
    Bandeau bandeau;
    @FXML
    TableView<LigneAudit> table;
    @FXML
    TableColumn<LigneAudit, String> colDate, colCompte, colRole, colAction, colObjet, colResultat, colDetails, colPoste;

    private final AdminService admin;
    private final Taches taches;
    private final Clock horloge;

    public AuditController(AdminService admin, Taches taches, Clock horloge) {
        this.admin = admin;
        this.taches = taches;
        this.horloge = horloge;
        charger("Audit.fxml");
        rechercher();
    }

    @FXML
    private void initialize() {
        Formats.configurerDate(du);
        Formats.configurerDate(au);
        LocalDate aujourdhui = LocalDate.now(horloge);
        du.setValue(aujourdhui.minusDays(7));
        au.setValue(aujourdhui);
        resultat.getItems().setAll("", "SUCCES", "REFUS", "ECHEC");
        resultat.setValue("");
        valeur(colDate, l -> HORODATAGE.format(l.horodatage()));
        valeur(colCompte, LigneAudit::compte);
        valeur(colRole, LigneAudit::role);
        valeur(colAction, LigneAudit::action);
        valeur(colObjet, l -> l.entite() == null ? "" : l.entite() + " " + (l.entiteId() == null ? "" : l.entiteId()));
        valeur(colResultat, LigneAudit::resultat);
        valeur(colDetails, LigneAudit::details);
        valeur(colPoste, LigneAudit::poste);
    }

    private static void valeur(TableColumn<LigneAudit, String> colonne, Function<LigneAudit, String> f) {
        colonne.setCellValueFactory(x -> new SimpleStringProperty(f.apply(x.getValue())));
    }

    @FXML
    void rechercher() {
        LocalDate d = Formats.valeur(du);
        LocalDate a = Formats.valeur(au);
        String act = action.getText();
        String cpt = compte.getText();
        String res = resultat.getValue();
        taches.executer(() -> admin.journal(d, a, act, cpt, res), l -> {
            table.getItems().setAll(l);
            bandeau.info(l.size() + " entrée(s)" + (l.size() >= 1000 ? " (1000 au maximum : affinez la recherche)" : "") + ".");
        }, e -> bandeau.erreur(MessagesErreur.message(e)));
    }

    @FXML
    void exporter() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Exporter le journal d'audit");
        fc.setInitialFileName("journal-audit-" + LocalDate.now(horloge) + ".csv");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV", "*.csv"));
        File fichier = fc.showSaveDialog(racine().getScene().getWindow());
        if (fichier == null) {
            return;
        }
        List<LigneAudit> lignes = List.copyOf(table.getItems());
        taches.executer(() -> Files.writeString(fichier.toPath(), AdminService.enCsv(lignes), StandardCharsets.UTF_8),
                p -> bandeau.succes("Export enregistré : " + fichier.getName()),
                e -> bandeau.erreur("Export impossible : " + e.getMessage()));
    }
}
