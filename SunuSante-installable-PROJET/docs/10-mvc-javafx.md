# 10 — Interface JavaFX : le modèle MVC (Modèle – Vue – Contrôleur)

Toute l'interface de SunuSanté suit le modèle **MVC** (ADR-011). Chacun des 26 écrans a trois parties :

- la **Vue** : le fichier **FXML** (mise en page) et la feuille de style CSS ;
- le **Contrôleur** : la classe Java déclarée dans le FXML par `fx:controller`. Il reçoit les événements
  (`onAction="#..."`), appelle le Modèle et met à jour la Vue ;
- le **Modèle** : les services métier et le domaine (`ReservationService`, `ConsultationService`…), avec les
  repositories et MySQL derrière.

```
   utilisateur                         ┌──────────────── Modèle ────────────────┐
       │ clic, saisie                  │ services (règles métier, droits,       │
       ▼                               │ transactions) → repositories → MySQL   │
 ┌──────────── Vue ───────────┐        └───────────────▲───────────┬────────────┘
 │ Xxx.fxml + app.css          │  onAction="#..."      │ appelle   │ données / erreur
 │ (contrôles, fx:id)          │ ───────────┐          │           ▼
 └─────────────▲───────────────┘            ▼   ┌──────┴────────────────────────┐
               │ met à jour (champs @FXML)  └─► │ Contrôleur : XxxController    │
               └────────────────────────────────│ (fx:controller du FXML)       │
                                                └────────────────────────────────┘
```

## 1. Les deux fichiers d'un écran — exemple « Connexion »

| Partie MVC | Fichier | Contenu |
|---|---|---|
| **Vue** | `src/main/resources/sn/sunusante/ui/auth/Connexion.fxml` | Champs email et mot de passe, bouton, `fx:id="email"`, `onAction="#seConnecter"`, `fx:controller="sn.sunusante.ui.auth.ConnexionController"`. S'ouvre dans Scene Builder. |
| **Contrôleur** | `src/main/java/sn/sunusante/ui/auth/ConnexionController.java` | Champs `@FXML` (liés aux `fx:id`), méthode `seConnecter()` appelée par le bouton. |
| **Modèle** | `service/AuthService.java` | `connecter(email, motDePasse)` : vérifie le mot de passe (bcrypt), le verrouillage, trace dans l'audit. |

Déroulé d'un clic sur « Se connecter » :

1. le FXML appelle `ConnexionController.seConnecter()` (`onAction="#seConnecter"`) ;
2. le contrôleur lit la Vue (`email.getText()`, `motDePasse.getText()`), refuse les champs vides
   (`bandeau.erreur(...)`) ;
3. il désactive le bouton et appelle le Modèle **en arrière-plan** : `auth.connecter(...)`, dans une `Task` JavaFX
   (l'écran ne se fige pas) ;
4. succès → ouverture de l'espace du rôle (accueil, médecin ou administration) ; échec → le mot de passe est effacé
   et le message d'erreur s'affiche dans la Vue.

**Comment le contrôleur est créé.** Il est construit par le code avec son Modèle (`new ConnexionController(ctx.auth,
…)`), puis il charge sa Vue (`charger("Connexion.fxml")`). La *fabrique de contrôleurs* du `FXMLLoader` renvoie
cette instance au lieu d'en créer une nouvelle : `ui/mvc/ControleurFx.java`.

## 2. Règles respectées

- **La Vue ne contient que la mise en page**, jamais de logique.
- **Le contrôleur ne contient ni SQL ni règle métier.** Il appelle le Modèle, qui décide : par exemple, c'est
  `ReservationService` qui refuse un créneau déjà pris, pas l'écran.
- **Le Modèle ne connaît pas JavaFX** : services, domaine et repositories s'utilisent et se testent sans écran
  (82 tests).
- **Le Modèle est appelé hors du thread JavaFX**, par `Taches` (`TachesFx` → `javafx.concurrent.Task`), puis le
  résultat est affiché sur le thread JavaFX.

## 3. Organisation du code

```
ui/
├── mvc/            ControleurFx (chargement du FXML), Taches, Navigation, Dialogues, MessagesErreur, Textes
├── composants/     Champ, Bandeau, Jauge : composants JavaFX utilisables dans le FXML
├── auth/           ConnexionController, MotDePasseOublieController
├── accueil/        EspaceAccueilController (menu) + Journee, Patients, NouveauPatient, FichePatient, PrendreRdv,
│                   Suivis, Appels (…Controller)
├── medecin/        EspaceMedecinController (menu) + JourneeMedecin, Agenda, Disponibilites, MesPatients,
│                   DossierPatient, Consultation, DossierMedical (composant réutilisé dans deux pages)
├── admin/          EspaceAdminController (menu) + TableauBord, Medecins, Referentiels, Comptes, Doublons,
│                   Parametres, Audit (…Controller)
├── Navigateur      écrans principaux (connexion, choix de l'espace selon le rôle), déconnexion pour inactivité
└── CadreEspace     base des contrôleurs de menu (barre latérale FXML + zone de contenu)
resources/sn/sunusante/ui/**/*.fxml   28 Vues FXML (26 écrans + menus inclus/partagés)
```

Chaque espace a un **contrôleur de menu** (`EspaceAccueilController`…). Chaque entrée de son menu crée le
contrôleur de la page demandée :

```java
@FXML
public void journee() {                       // onAction="#journee" dans EspaceAccueil.fxml
    selectionner(entreeJournee);
    afficher(new JourneeController(ctx.reservation, this, taches, ctx.horloge).racine());
}
```

## 4. Tests de l'interface

Les contrôleurs sont testés **avec leur vraie Vue FXML** :
1. le test démarre JavaFX ;
2. il remplit les champs et appelle le gestionnaire du bouton ;
3. il lit ce que l'écran affiche.

Deux remplacements rendent cela possible :
- la boîte de confirmation est remplacée par `DialoguesPrevus`, sinon une fenêtre bloquerait le test ;
- le Modèle est appelé immédiatement, par `TachesImmediates`.

```java
Fx.sur(() -> {
    c.email.setText("accueil@test.sn");
    c.motDePasse.setText("pas le bon mot de passe");
    c.seConnecter();                                   // comme un clic sur le bouton
    assertEquals("erreur", c.bandeau.genre());         // message d'erreur affiché
    assertTrue(c.motDePasse.getText().isEmpty());      // mot de passe effacé
});
```

| Test | Ce qu'il prouve |
|---|---|
| `ConnexionControllerTest` (4) | Champs vides, bon et mauvais mot de passe, lien « mot de passe oublié » |
| `NouveauPatientControllerTest` (3) | Champs fautifs en rouge, homonyme montré **avant** toute création, « créer quand même » |
| `PrendreRdvControllerTest` (3) | Assistant complet spécialité → médecin → heure → confirmation ; créneau pris entre-temps ; déplacement |
| `ConsultationControllerTest` (6) | **Suivi « dans 3 mois »** (texte de confirmation, suivi à programmer), suivi sur un créneau, créneau et délai qui s'excluent, renoncement |
| `ChargementFxmlTest` (4) | Les 26 contrôleurs chargent leur FXML et affichent leurs données |

## 5. Notions JavaFX mises en œuvre (où les montrer)

| Notion | Où la voir |
|---|---|
| FXML, `fx:controller`, `fx:id`, `@FXML`, `onAction="#..."`, `initialize()` | Tous les `*.fxml` et `*Controller` ; `ConnexionController` |
| Contrôleur construit par le code (fabrique de contrôleurs du `FXMLLoader`) | `ui/mvc/ControleurFx` |
| `<fx:include>` (réutiliser un morceau de FXML) | `Connexion.fxml` inclut `PanneauMarque.fxml` |
| `<fx:define>` + `ToggleGroup` | Menus des espaces, choix Semaine/Mois (`Agenda.fxml`), sexe F/M (`NouveauPatient.fxml`) |
| Un contrôleur pour **deux** FXML | `DossierMedicalController` (bandeau patient + colonne du dossier) |
| **Composants personnalisés** utilisables en FXML : `@DefaultProperty`, `@NamedArg` | `composants/Champ` (`<Champ libelle="…"><TextField/></Champ>`), `composants/Jauge` (`segments="4"`) |
| Mises en page : `BorderPane`, `VBox`, `HBox`, `GridPane` + `ColumnConstraints`, `FlowPane`, `ScrollPane`, `TitledPane` | `NouveauPatient.fxml`, `Disponibilites.fxml`, `DossierColonne.fxml` |
| `ListView` + **cellule personnalisée** (`ListCell`, `setCellFactory`) | `PatientsController.CellulePatient` |
| `TableView` + `TableColumn` déclarées en FXML, `cellValueFactory` | `Audit.fxml`, `AuditController` |
| **Propriétés et bindings** (`disableProperty().bind`, `Bindings.size/min`, écouteurs `textProperty()`) | `ConsultationController` (suivi), `PatientsController` (hauteur de la liste) |
| `ComboBox` + `StringConverter`, `DatePicker` (saisie jj/mm/aaaa) | `ConsultationController` (délai « 3 mois »), `Formats.configurerDate` |
| **Concurrence** : `Task` hors du thread JavaFX, retour sur le thread JavaFX | `ui/Async`, `ui/TachesFx` |
| `Timeline` (enregistrement auto toutes les 30 s), `PauseTransition` (recherche à la frappe) | `ConsultationController`, `PatientsController` |
| Boîtes de dialogue : `Alert`, `TextInputDialog`, `FileChooser` ; `ContextMenu`, `Tooltip` | `DialoguesFx`, export CSV (`AuditController`), menu d'un créneau (`AgendaController`) |
| CSS (thème AtlantaFX + `app.css`), pseudo-classe `:invalide`, icônes Ikonli en FXML | `app.css`, `composants/Champ`, `<FontIcon iconLiteral="…"/>` |

## 6. Ouvrir les écrans dans Scene Builder

Les FXML utilisent deux sortes de composants hors de JavaFX de base :
- les icônes Ikonli ;
- les composants du projet (`Champ`, `Bandeau`, `Jauge`).

Pour que Scene Builder les affiche, il faut les lui déclarer :
1. Construire le JAR : `mvn package -DskipTests`.
2. Dans Scene Builder : *Library → JAR/FXML Manager → Add Library/FXML from file system*, puis choisir
   `target/sunusante.jar`.
3. Ouvrir un fichier `src/main/resources/sn/sunusante/ui/**/Xxx.fxml`.
