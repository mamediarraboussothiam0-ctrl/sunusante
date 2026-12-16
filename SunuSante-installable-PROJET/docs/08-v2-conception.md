# 08 — Conception de la V2 (abandonnée)

> **Version non retenue** — remplacée par la version finale « JavaFX seul, parcours par l'accueil » (ADR-010).
> Le code correspondant est conservé sous l'étiquette Git `v2-web` et peut être présenté comme **perspective**.

## 1. Objectif
Permettre au patient de **prendre rendez-vous depuis chez lui** (téléphone ou ordinateur), sans jamais exposer la base
de données sur Internet ni sur les postes. Choix validés par le porteur du projet (28/09/2026) :

| Sujet | Choix |
|---|---|
| Patients | **Site web mobile** (navigateur, sans installation) |
| Médecins / administration | **JavaFX conservé**, mais passant par le serveur |
| Ajouts | **Double authentification** (médecins, admin), **personnes à charge**, **rappels SMS** (fournisseur à brancher) |
| Reportés | Application Android, interface en wolof |

## 2. Architecture cible (3-tiers, ADR-001 accompli)

```
 Téléphone / PC du patient           Postes de l'hôpital (JavaFX)
        │ HTTPS (cookie de session)          │ HTTPS (jeton Bearer)
        ▼                                    ▼
 ┌──────────────────────── Serveur SunuSanté (Java 21) ────────────────────────┐
 │  Javalin (Jetty) : /api/** (JSON)  +  /  (site web patient, fichiers statiques) │
 │  Filtres : session → SessionCourante (par requête), limitation de débit,      │
 │            en-têtes de sécurité, CSRF, journalisation                          │
 │  Services V1 réutilisés tels quels (règles métier, autorisations, audit)     │
 │  Worker de notifications (email + SMS) et tâches quotidiennes                 │
 └───────────────────────────────┬───────────────────────────────────────────────┘
                                 │ JDBC (réseau privé / localhost)
                          MySQL / MariaDB
```

Principe : **les services de la V1 ne changent pas**. Le serveur les expose ; le client JavaFX les appelle via HTTP à
travers des implémentations « distantes » des mêmes interfaces. Les règles métier restent écrites une seule fois.

## 3. Décisions V2 (à revoir par le conseil de 3 agents)

### ADR-V2-01 — Serveur HTTP : Javalin
- Options : Spring Boot ; Javalin (Jetty) ; `com.sun.net.httpserver` du JDK.
- Choix : **Javalin 6** + Jackson. Léger (quelques Mo), explicite, cohérent avec l'ADR-008 (pas de framework lourd),
  s'appuie sur Jetty (robuste). Le JDK HttpServer manque de fonctions (cookies, multipart, sécurité) ; Spring Boot
  apporterait injection, ORM et configuration implicites contraires aux choix V1.

### ADR-V2-02 — Session côté serveur, jeton opaque
- Jeton aléatoire de 256 bits ; **seul son SHA-256 est stocké** (table `session_api`) avec compte, expiration,
  dernière activité, IP, navigateur. Révocable (déconnexion, suspension du compte, réinitialisation du mot de passe).
- Web : cookie `HttpOnly; Secure; SameSite=Strict` + en-tête anti-CSRF obligatoire sur les requêtes qui modifient.
- JavaFX : en-tête `Authorization: Bearer`.
- Expiration : 15 min d'inactivité (paramètre existant), 12 h maximum.
- `SessionCourante` devient **par requête** (ThreadLocal) côté serveur ; le mode poste unique V1 reste possible.
- Rejeté : JWT (non révocable sans liste noire, plus complexe, aucun avantage pour un seul serveur).

### ADR-V2-03 — Double authentification (médecins, administrateurs)
- Après le mot de passe : code à 6 chiffres par email (mécanisme `code_verification`, objet `DOUBLE_FACTEUR`),
  5 minutes, 5 essais. La session n'est créée qu'après le code.
- Option « faire confiance à ce poste 30 jours » : jeton d'appareil haché en base, révocable.
- Patients : 2FA non imposée (ADR-003 : sécurité proportionnée), disponible plus tard.

### ADR-V2-04 — Client web patient sans framework
- HTML + CSS + JavaScript (modules ES) servis par le serveur, **sans CDN ni étape de compilation** : fonctionne sur
  réseau hospitalier fermé, aucune donnée envoyée à un tiers, pas de chaîne Node.js à maintenir.
- Mobile d'abord (écran de 360 px), texte ≥ 16 px, gros boutons, mêmes parcours que JavaFX.
- Rejeté : React/Vue (outillage lourd pour une équipe Java), Thymeleaf (interactions moins fluides).

### ADR-V2-05 — JavaFX distant par interfaces de service
- Les services utilisés par l'interface deviennent des **interfaces** (`AgendaService`…) avec deux implémentations :
  locale (V1, JDBC) et **distante** (HTTP → serveur). `Contexte` choisit selon `mode=local|serveur`.
- En mode serveur, **aucun identifiant de base** n'est présent sur le poste.
- Les exceptions métier voyagent en JSON (`type`, `message`, `erreurs`) et sont reconstruites à l'identique.

**Révision V2.4 (réalisation) — passerelle typée au lieu d'une route REST par méthode.** Les ~50 méthodes
d'agenda, de consultation et d'administration passent par `POST /api/rpc/{service}/{méthode}` (arguments en tableau
JSON) ; côté poste, un proxy Java implémente chaque interface (`ServicesDistants`). Avis du conseil :
- *Architecture (Fowler)* : façade distante à gros grain, un seul contrat (l'interface Java) au lieu de deux à tenir
  synchronisés ; le site web patient garde, lui, ses routes REST lisibles.
- *Sécurité (Troy Hunt)* : surface fermée — seules les méthodes **déclarées par les interfaces** enregistrées sont
  appelables, moins une liste d'exclusion (`genererPourTous`, tâche système sans contrôle de rôle) ; surcharges
  refusées au démarrage ; arguments convertis vers les types déclarés **sans typage polymorphe** (aucune classe
  arbitraire instanciable) ; réservé aux sessions CLIENT (jeton Bearer) : inatteignable depuis un navigateur.
  Chaque méthode contrôle la permission comme en V1 (session reconstruite depuis la base à chaque requête).
- *Métier (Evans)* : le langage des services reste celui des écrans ; aucune règle ne migre dans le transport.
- Poste client : `client.mode=serveur`, `client.serveur_url=https://…` (HTTP refusé hors `localhost`, sauf
  `client.http_autorise=true` explicite) ; jeton en mémoire seulement ; patient connecté → renvoyé vers le site web.

### ADR-V2-06 — Personnes à charge
- Table `acces_dossier(compte_id, patient_id, lien, cree_le, revoque_le)` : un compte gère **son** dossier et ceux de
  personnes à charge (enfant, parent âgé, conjoint…). Une personne à charge est un `patient` sans compte.
- Toute action sur un dossier vérifie : c'est le dossier du titulaire **ou** un accès actif. Quotas (3 RDV actifs,
  1 par médecin) appliqués **par dossier**. Emails et SMS partent vers le titulaire.
- Anti-doublon identique à l'inscription (signalement à l'administrateur).
- Accès tracé ; révocable par le titulaire ; un dossier à charge devient autonome si la personne crée son compte
  (fusion via l'administrateur).

### ADR-V2-07 — SMS
- Interface `CanalSms` ; implémentations **console** (dev) et **Orange SMS API** (OAuth2 client-credentials),
  sélection par `sms.mode=desactive|console|orange`. Identifiants en variables d'environnement.
- Le patient **choisit** de recevoir les rappels par SMS (consentement, case dans le profil). Texte court, sans
  spécialité sensible, sans contenu clinique : « SunuSanté : RDV demain 09h00, Hôpital St Jean de Dieu. Réf K7M2QX9A ».
- Limite : l'adaptateur Orange ne peut être validé qu'avec un compte fournisseur.

### ADR-V2-08 — Déploiement et durcissement
- Serveur derrière un **reverse proxy TLS** (Caddy/Nginx, certificat Let's Encrypt) ou HTTPS intégré (keystore).
  En développement : `http://localhost:8080` uniquement.
- En-têtes : `Content-Security-Policy` stricte (aucun script externe), `X-Frame-Options: DENY`, `Referrer-Policy`,
  `Strict-Transport-Security` (en HTTPS).
- **Limitation de débit** : connexion, inscription, codes (par IP et par compte), 429 au-delà.
- Taille des requêtes limitée ; journal d'accès sans données personnelles dans les URL (aucun identifiant sensible
  en paramètre GET).
- MySQL non exposé : écoute locale ou réseau privé ; seul le serveur possède l'utilisateur `sunusante_app`.

## 3 bis. Révision après le conseil de 3 agents (sécurité, architecture/métier, UX) — 28/09/2026

| Point soulevé | Gravité | Décision |
|---|---|---|
| 2FA par email annulée par « mot de passe oublié » (même boîte mail) | Bloquant (sécurité) | **ADR-V2-03 révisé** : 2FA par **TOTP** (application d'authentification, secret chiffré AES-GCM, anti-rejeu). « Mot de passe oublié » **désactivé** pour médecins/admin une fois activés : réinitialisation par un administrateur, qui efface mot de passe + TOTP, révoque sessions et appareils. |
| Session unique partagée entre requêtes | Bloquant (archi + sécu) | `SessionCourante` en mode serveur = **ThreadLocal par requête**, posé/retiré dans un `try/finally` qui enveloppe chaque requête ; **handlers asynchrones interdits** ; la session est **reconstruite depuis la base à chaque requête** (statut, rôle, permissions à jour). |
| `AuthService.connecter` ouvre la session tout de suite | Bloquant (archi) | Scindé : `authentifier` (mot de passe + état 2FA) puis ouverture ; hachage bcrypt **hors transaction** ; limitation de débit **avant** le service. |
| Personnes à charge sans destinataire (compte_id NULL) | Bloquant (archi) | Destinataires résolus via **acces_dossier → titulaire** ; gabarits « Bonjour {titulaire}, rendez-vous de {prénom} ». |
| IDOR sur dossierId/patientId | Bloquant (sécu) | Contrôle **unique dans les services** `dossierAutorise(session, patientId)` ; réponse **404** si non autorisé ; tests d'IDOR HTTP. Aucun rattachement à un patient existant sans l'administrateur. |
| Droits sur le dossier médical d'un adulte à charge | Important | `acces_dossier.droits` = `RDV` par défaut ; `RDV_DOSSIER` seulement après vérification au guichet. Plafond : 6 personnes à charge, 10 RDV actifs par compte. |
| Session figée / fixation / CSRF | Important (sécu) | Jeton opaque créé **après** la 2FA ; cookie `HttpOnly`, `SameSite=Lax` (liens des emails, revue UX), `Secure` en HTTPS, préfixe `__Host-` en HTTPS ; **jeton CSRF** par session + contrôle `Origin` + JSON obligatoire sur les écritures. |
| Erreurs JSON | Important (archi) | Catalogue : `type` = classe exacte ; `SessionExpireeException` → 401, refus → 403/404, validation → 400 avec `erreurs`, règle métier → 409, autre → 500 **générique** (jamais le message interne). DTO de présentation avec libellés. |
| Audit côté serveur | Important | IP et navigateur de la requête dans le journal (au lieu du nom du serveur). |
| Réseau coupé pendant la confirmation | Indispensable (UX) | **Clé d'idempotence** (`rendez_vous.cle_client`) : un renvoi ne crée jamais un second RDV. |
| Bouton Retour Android, claviers, dates, accessibilité | Indispensable (UX) | Petit routeur commun (`history.pushState`), `inputmode="numeric"`, `autocomplete="one-time-code"`, date en 3 champs, texte 18 px, zones tactiles 48 px, `aria-live`, zoom jamais bloqué, aucune `innerHTML`. |
| SMS | Mineur/Important | Consentement explicite (case non cochée), **numéro vérifié par code SMS**, plafond quotidien, texte **GSM-7 sans accents** ≤ 160 caractères, prénom seulement, rien sur une spécialité sensible. |
| Déploiement | Important | CSP `default-src 'self'; script-src 'self'; style-src 'self'; object-src 'none'; base-uri 'none'; frame-ancestors 'none'; form-action 'self'` ; `nosniff`, `no-referrer`, `Cache-Control: no-store` sur `/api` ; `X-Forwarded-For` lu seulement derrière un proxy de confiance ; reverse proxy Caddy recommandé. |

Avis du conseil : ADR-V2-01, 04 **acceptés** ; 02, 05, 06, 07, 08 **acceptés sous les conditions ci-dessus** ;
03 **refusé en l'état → révisé (TOTP)**.

## 4. Plan de réalisation

| Étape | Contenu | Critère de fin | État |
|---|---|---|---|
| V2.1 | Serveur Javalin, sessions opaques, `SessionCourante` par requête, API auth + patient, limitation de débit, en-têtes | Tests d'API (HTTP réel) verts | ✅ |
| V2.2 | Site web patient mobile : inscription, code, connexion, prise de RDV, mes RDV, dossier, notifications | Parcours complet dans un navigateur mobile | ✅ |
| V2.3 | 2FA médecins/admin (+ appareil de confiance) | Tests + connexion JavaFX avec code | ✅ |
| V2.4 | API médecin/admin + JavaFX distant (interfaces, client HTTP) | JavaFX fonctionne sans identifiant MySQL | ✅ |
| V2.5 | Personnes à charge (base, services, web) | Un parent réserve pour son enfant | ✅ |
| V2.6 | SMS (préférence patient, canal, console + Orange) | Rappels SMS en console | ✅ |
| V2.7 | Déploiement : lancement serveur, HTTPS, guide | Documentation d'installation serveur | ✅ |
