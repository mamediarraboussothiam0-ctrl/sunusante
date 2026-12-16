# Dossier d'analyse et de conception — SunuSanté

| # | Livrable demandé | Document |
|---|---|---|
| 1–8 | Compréhension, synthèse des enquêtes, problèmes, objectifs, acteurs, fonctionnalités, règles métier, parcours | [01-analyse-metier.md](01-analyse-metier.md) |
| 9, 11 | Modèle de données (conceptuel, logique, cardinalités, clés, contraintes, index), architecture MySQL | [02-modele-donnees.md](02-modele-donnees.md) · [../database/01_schema.sql](../database/01_schema.sql) |
| 10, 12, 13 | Architecture JavaFX, notifications, sécurité (+ cadre réglementaire à vérifier) | [03-architecture.md](03-architecture.md) |
| 14 | Proposition UI/UX | [04-ux-ui.md](04-ux-ui.md) |
| 15–17 | Réflexion des experts, débat, synthèse | [05-conseil-experts.md](05-conseil-experts.md) |
| 17, 23 | Décisions documentées + revue par 3 agents | [decisions/ADR.md](decisions/ADR.md) |
| 18–22 | Roadmap, structure, plan de tests, dépendances, organisation en agents | [06-plan-projet.md](06-plan-projet.md) |
| 10 | **Interface JavaFX en MVC** (Vue FXML, Contrôleur, Modèle, tests des contrôleurs, notions JavaFX) | [10-mvc-javafx.md](10-mvc-javafx.md) |
| — | Guide d'utilisation (patient, médecin, administrateur, exploitation) | [07-guide-utilisateur.md](07-guide-utilisateur.md) |
| — | **Version finale : décision de recentrage** (JavaFX seul, accueil, suivi par email/SMS/appel) | [decisions/ADR.md](decisions/ADR.md) — ADR-010 |
| — | Conception V2 abandonnée (serveur, site web, 2FA…) — perspectives | [08-v2-conception.md](08-v2-conception.md) |

État d'avancement : **version finale livrée** (ADR-010) — voir le README.

> Les documents 01 à 06 décrivent la **version finale** (ADR-010) : le patient n'a pas de compte, l'agent d'accueil
> crée son dossier et gère ses rendez-vous, le médecin fixe le suivi. Les débats du conseil (05) gardent l'historique
> des choix, y compris l'analyse initiale avec comptes patients.
