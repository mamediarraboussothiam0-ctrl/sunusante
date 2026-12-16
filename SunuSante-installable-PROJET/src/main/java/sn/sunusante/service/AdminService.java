package sn.sunusante.service;

import sn.sunusante.db.AccesDonneesException;
import sn.sunusante.db.TransactionManager;
import sn.sunusante.domain.Enumerations.ResultatAudit;
import sn.sunusante.domain.Enumerations.Role;
import sn.sunusante.domain.Enumerations.StatutCompte;
import sn.sunusante.domain.Exceptions.AccesRefuseException;
import sn.sunusante.domain.Exceptions.RegleMetierException;
import sn.sunusante.domain.Noms;
import sn.sunusante.domain.Telephone;
import sn.sunusante.notification.Gabarits;
import sn.sunusante.notification.NotificationService;
import sn.sunusante.repository.AdminRepository;
import sn.sunusante.repository.AdminRepository.CompteAdmin;
import sn.sunusante.repository.AdminRepository.DelaiSpecialite;
import sn.sunusante.repository.AdminRepository.Doublon;
import sn.sunusante.repository.AdminRepository.DoublonBrut;
import sn.sunusante.repository.AdminRepository.Etablissement;
import sn.sunusante.repository.AdminRepository.LigneAudit;
import sn.sunusante.repository.AdminRepository.MedecinAdmin;
import sn.sunusante.repository.AdminRepository.Parametre;
import sn.sunusante.repository.AdminRepository.ServiceAdmin;
import sn.sunusante.repository.AdminRepository.SpecialiteAdmin;
import sn.sunusante.repository.CompteRepository;
import sn.sunusante.security.ControleAcces;
import sn.sunusante.security.Permission;
import sn.sunusante.security.Session;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Administration du système (F-A1 à F-A8). Moindre privilège : aucune méthode ne lit de contenu médical, et le
 * rôle ADMIN n'a aucune permission médicale (garanti aussi par trigger).
 */
public final class AdminService {

    public record Statistiques(long rdvAujourdhui, long rdvSemaine, double tauxAbsence30j, long patients,
                               long comptesEnAttente, long notificationsEnEchec, long doublonsATraiter,
                               List<DelaiSpecialite> delais) {
    }

    public record DemandeMedecin(String titre, String prenom, String nom, String email, String telephone,
                                 String numeroOrdre, long specialiteId, long serviceId, int dureeConsultation) {
    }

    /** Export CSV (séparateur « ; » pour Excel en français). */
    public static String enCsv(List<LigneAudit> lignes) {
        StringBuilder b = new StringBuilder("\uFEFFdate;compte;role;action;entite;id;resultat;details;poste\n");
        for (LigneAudit l : lignes) {
            b.append(String.join(";", cellule(l.horodatage().toString()), cellule(l.compte()), cellule(l.role()),
                    cellule(l.action()), cellule(l.entite()), cellule(l.entiteId()), cellule(l.resultat()),
                    cellule(l.details()), cellule(l.poste()))).append('\n');
        }
        return b.toString();
    }

    private static String cellule(String v) {
        if (v == null) {
            return "";
        }
        String s = v.replace("\"", "\"\"");
        // Neutralise les formules (injection CSV dans Excel)
        if (!s.isEmpty() && "=+-@".indexOf(s.charAt(0)) >= 0) {
            s = "'" + s;
        }
        return "\"" + s + "\"";
    }

    /** Bornes acceptées pour les paramètres numériques. */
    private static final Map<String, int[]> BORNES = Map.ofEntries(
            Map.entry(ParametreService.DELAI_MIN_RESERVATION_H, new int[]{0, 72}),
            Map.entry(ParametreService.HORIZON_RESERVATION_J, new int[]{7, 365}),
            Map.entry(ParametreService.MAX_RDV_ACTIFS, new int[]{1, 20}),
            Map.entry(ParametreService.HORIZON_GENERATION_J, new int[]{7, 180}),
            Map.entry(ParametreService.RAPPEL_1_H, new int[]{1, 168}),
            Map.entry(ParametreService.RAPPEL_2_H, new int[]{0, 48}),
            Map.entry(ParametreService.MAX_TENTATIVES, new int[]{3, 20}),
            Map.entry(ParametreService.VERROUILLAGE_MIN, new int[]{1, 120}),
            Map.entry(ParametreService.INACTIVITE_MIN, new int[]{2, 120}),
            Map.entry(ParametreService.VALIDITE_CODE_MIN, new int[]{5, 60}));


    private final TransactionManager tx;
    private final AdminRepository depot;
    private final CompteRepository comptes;
    private final NotificationService notifications;
    private final ParametreService parametres;
    private final ControleAcces controle;
    private final AuditService audit;
    private final Clock horloge;

    public AdminService(TransactionManager tx, AdminRepository depot, CompteRepository comptes,
                        NotificationService notifications, ParametreService parametres, ControleAcces controle,
                        AuditService audit, Clock horloge) {
        this.tx = tx;
        this.depot = depot;
        this.comptes = comptes;
        this.notifications = notifications;
        this.parametres = parametres;
        this.controle = controle;
        this.audit = audit;
        this.horloge = horloge;
    }

    private LocalDateTime maintenant() {
        return LocalDateTime.now(horloge).withNano(0);
    }

    // --- Tableau de bord --------------------------------------------------------------------------

    public Statistiques statistiques() {
        controle.exiger(Permission.STATS_VOIR);
        LocalDate aujourdhui = LocalDate.now(horloge);
        LocalDate lundi = aujourdhui.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        return tx.executer(() -> {
            long rdvJour = depot.compter("SELECT COUNT(*) FROM rendez_vous WHERE debut >= ? AND debut < ? "
                    + "AND statut IN ('CONFIRME','ARRIVE','EN_CONSULTATION','TERMINE','ABSENT')", aujourdhui.atStartOfDay(), aujourdhui.plusDays(1).atStartOfDay());
            long rdvSemaine = depot.compter("SELECT COUNT(*) FROM rendez_vous WHERE debut >= ? AND debut < ? "
                    + "AND statut IN ('CONFIRME','ARRIVE','EN_CONSULTATION','TERMINE','ABSENT')", lundi.atStartOfDay(), lundi.plusDays(7).atStartOfDay());
            long absents = depot.compter("SELECT COUNT(*) FROM rendez_vous WHERE statut = 'ABSENT' AND debut >= ?", maintenant().minusDays(30));
            long honores = depot.compter("SELECT COUNT(*) FROM rendez_vous WHERE statut = 'TERMINE' AND debut >= ?", maintenant().minusDays(30));
            double taux = absents + honores == 0 ? 0 : 100.0 * absents / (absents + honores);
            return new Statistiques(rdvJour, rdvSemaine, taux,
                    depot.compter("SELECT COUNT(*) FROM dossier_patient WHERE statut IN ('PROVISOIRE','VALIDE')"),
                    depot.compter("SELECT COUNT(*) FROM compte_utilisateur WHERE statut = 'EN_ATTENTE_VERIFICATION'"),
                    depot.compter("SELECT COUNT(*) FROM notification WHERE statut = 'ECHEC'"),
                    depot.compter("SELECT COUNT(*) FROM doublon_suspect WHERE statut = 'A_TRAITER'"),
                    depot.delais(maintenant().minusDays(90)));
        });
    }

    // --- Médecins ---------------------------------------------------------------------------------

    public List<MedecinAdmin> medecins() {
        controle.exiger(Permission.MEDECIN_GERER);
        return tx.executer(() -> depot.medecins(maintenant()));
    }

    /** Crée le compte (sans mot de passe) et le profil ; le médecin active lui-même son compte. */
    public long creerMedecin(DemandeMedecin d) {
        Session s = controle.exiger(Permission.MEDECIN_GERER);
        String prenom = Noms.capitaliser(Validation.nettoyer(d.prenom()));
        String nom = Noms.capitaliser(Validation.nettoyer(d.nom()));
        String email = d.email() == null ? null : d.email().strip().toLowerCase(Locale.ROOT);
        String tel = d.telephone() == null || d.telephone().isBlank() ? null : Telephone.normaliser(d.telephone()).orElse("");
        String ordre = Validation.nettoyer(d.numeroOrdre());
        Validation v = new Validation()
                .exiger("prenom", prenom, "Le prénom").nomPropre("prenom", prenom, "Le prénom")
                .exiger("nom", nom, "Le nom").nomPropre("nom", nom, "Le nom")
                .exiger("email", email, "L'email").email("email", email)
                .verifier(!"".equals(tel), "telephone", "Numéro sénégalais invalide.")
                .verifier("Dr".equals(d.titre()) || "Pr".equals(d.titre()), "titre", "Titre invalide.")
                .verifier(AgendaService.DUREES_AUTORISEES.contains(d.dureeConsultation()), "duree", "Durée invalide.");
        v.lever();
        long id = tx.executer(() -> {
            if (comptes.emailExiste(email)) {
                throw new RegleMetierException("Un compte existe déjà avec cette adresse email.");
            }
            if (ordre != null && depot.numeroOrdreExiste(ordre)) {
                throw new RegleMetierException("Ce numéro d'inscription à l'Ordre est déjà utilisé.");
            }
            long compteId = comptes.creer(email, tel, null, Role.MEDECIN, StatutCompte.EN_ATTENTE_VERIFICATION);
            long medecinId;
            try {
                medecinId = depot.creerMedecin(compteId, d.titre(), nom, prenom, ordre, d.specialiteId(), d.serviceId(),
                        d.dureeConsultation());
            } catch (AccesDonneesException e) {
                throw new RegleMetierException("Spécialité ou service invalide.");
            }
            notifications.emailer(compteId, null, email, Gabarits.compteCree(d.titre() + " " + prenom + " " + nom, email), null);
            return medecinId;
        });
        audit.tracer("CREATION_MEDECIN", "medecin", id, ResultatAudit.SUCCES, email);
        notifications.envoyerSansAttendre();
        return id;
    }

    public void activerMedecin(long medecinId, boolean actif) {
        controle.exiger(Permission.MEDECIN_GERER);
        tx.executer(() -> depot.activerMedecin(medecinId, actif));
        audit.tracer(actif ? "ACTIVATION_MEDECIN" : "DESACTIVATION_MEDECIN", "medecin", medecinId, ResultatAudit.SUCCES, null);
    }

    // --- Agents d'accueil ---------------------------------------------------------------------------

    /** Crée le compte d'un agent d'accueil (sans mot de passe) ; l'agent l'active lui-même par email. */
    public long creerAgentAccueil(String prenomSaisi, String nomSaisi, String emailSaisi, String telephone) {
        controle.exiger(Permission.COMPTE_GERER);
        String prenom = Noms.capitaliser(Validation.nettoyer(prenomSaisi));
        String nom = Noms.capitaliser(Validation.nettoyer(nomSaisi));
        String email = emailSaisi == null ? null : emailSaisi.strip().toLowerCase(Locale.ROOT);
        String tel = telephone == null || telephone.isBlank() ? null : Telephone.normaliser(telephone).orElse("");
        new Validation()
                .exiger("prenom", prenom, "Le prénom").nomPropre("prenom", prenom, "Le prénom")
                .exiger("nom", nom, "Le nom").nomPropre("nom", nom, "Le nom")
                .exiger("email", email, "L'email").email("email", email)
                .verifier(!"".equals(tel), "telephone", "Numéro sénégalais invalide.")
                .lever();
        long compteId = tx.executer(() -> {
            if (comptes.emailExiste(email)) {
                throw new RegleMetierException("Un compte existe déjà avec cette adresse email.");
            }
            long id = comptes.creer(email, tel, null, Role.ACCUEIL, StatutCompte.EN_ATTENTE_VERIFICATION);
            depot.creerAdministrateur(id, nom, prenom, "Agent d'accueil");
            notifications.emailer(id, null, email, Gabarits.compteCree(prenom + " " + nom, email), null);
            return id;
        });
        audit.tracer("CREATION_AGENT_ACCUEIL", "compte_utilisateur", compteId, ResultatAudit.SUCCES, email);
        notifications.envoyerSansAttendre();
        return compteId;
    }

    // --- Référentiels -----------------------------------------------------------------------------

    public List<SpecialiteAdmin> specialites() {
        controle.exiger(Permission.REFERENTIEL_GERER);
        return tx.executer(depot::specialites);
    }

    public long creerSpecialite(String libelle, String description, String motsCles, boolean sensible) {
        controle.exiger(Permission.REFERENTIEL_GERER);
        String lib = Validation.nettoyer(libelle);
        if (lib == null || lib.length() > 100) {
            throw new RegleMetierException("Le libellé est obligatoire (100 caractères maximum).");
        }
        String code = Noms.normaliser(lib);
        code = code.substring(0, Math.min(code.length(), 30));
        String c = code;
        long id;
        try {
            id = tx.executer(() -> depot.creerSpecialite(c, lib, Validation.nettoyer(description), Validation.nettoyer(motsCles), sensible));
        } catch (AccesDonneesException e) {
            throw e.estDoublon() ? new RegleMetierException("Cette spécialité existe déjà.") : e;
        }
        audit.tracer("CREATION_SPECIALITE", "specialite", id, ResultatAudit.SUCCES, lib);
        return id;
    }

    public void modifierSpecialite(long id, boolean active, boolean sensible) {
        controle.exiger(Permission.REFERENTIEL_GERER);
        tx.executer(() -> depot.modifierSpecialite(id, active, sensible));
        audit.tracer("MODIFICATION_SPECIALITE", "specialite", id, ResultatAudit.SUCCES, "active=" + active + " sensible=" + sensible);
    }

    public List<Etablissement> etablissements() {
        controle.exiger(Permission.REFERENTIEL_GERER);
        return tx.executer(depot::etablissements);
    }

    public List<ServiceAdmin> services() {
        controle.exiger(Permission.REFERENTIEL_GERER);
        return tx.executer(depot::services);
    }

    public long creerService(long etablissementId, String nom, String localisation) {
        controle.exiger(Permission.REFERENTIEL_GERER);
        String n = Validation.nettoyer(nom);
        if (n == null || n.length() > 120) {
            throw new RegleMetierException("Le nom du service est obligatoire (120 caractères maximum).");
        }
        long id;
        try {
            id = tx.executer(() -> depot.creerService(etablissementId, n, Validation.nettoyer(localisation)));
        } catch (AccesDonneesException e) {
            throw e.estDoublon() ? new RegleMetierException("Ce service existe déjà dans cet établissement.") : e;
        }
        audit.tracer("CREATION_SERVICE", "service", id, ResultatAudit.SUCCES, n);
        return id;
    }

    // --- Comptes ----------------------------------------------------------------------------------

    public List<CompteAdmin> comptes(String recherche) {
        controle.exiger(Permission.COMPTE_GERER);
        return tx.executer(() -> depot.comptes(recherche));
    }

    public void suspendre(long compteId) {
        Session s = controle.exiger(Permission.COMPTE_GERER);
        if (s.compteId() == compteId) {
            throw new RegleMetierException("Vous ne pouvez pas suspendre votre propre compte.");
        }
        if (!tx.executer(() -> depot.changerStatutCompte(compteId, "ACTIF", "SUSPENDU"))) {
            throw new RegleMetierException("Seul un compte actif peut être suspendu.");
        }
        audit.tracer("SUSPENSION_COMPTE", "compte_utilisateur", compteId, ResultatAudit.SUCCES, null);
    }

    /**
     * Réinitialise l'accès d'un membre du personnel (ex. adresse email compromise) : mot de passe effacé ; le titulaire
     * reçoit les instructions pour en choisir un nouveau.
     */
    public void reinitialiserAcces(long compteId) {
        Session s = controle.exiger(Permission.COMPTE_GERER);
        if (s.compteId() == compteId) {
            throw new RegleMetierException("Demandez à un autre administrateur de réinitialiser votre accès.");
        }
        tx.executer(() -> {
            var c = comptes.parId(compteId).orElseThrow(() -> new RegleMetierException("Compte introuvable."));
            comptes.effacerMotDePasse(compteId);
            notifications.emailer(compteId, null, c.email(), Gabarits.compteCree(c.email(), c.email()), null);
        });
        audit.tracer("REINITIALISATION_ACCES", "compte_utilisateur", compteId, ResultatAudit.SUCCES, null);
        notifications.envoyerSansAttendre();
    }

    public void reactiver(long compteId) {
        controle.exiger(Permission.COMPTE_GERER);
        if (!tx.executer(() -> depot.changerStatutCompte(compteId, "SUSPENDU", "ACTIF"))) {
            throw new RegleMetierException("Seul un compte suspendu peut être réactivé.");
        }
        audit.tracer("REACTIVATION_COMPTE", "compte_utilisateur", compteId, ResultatAudit.SUCCES, null);
    }

    // --- Doublons (F-A7) --------------------------------------------------------------------------

    public List<Doublon> doublons() {
        controle.exiger(Permission.DOSSIER_FUSIONNER);
        return tx.executer(depot::doublonsATraiter);
    }

    public void ecarterDoublon(long id) {
        Session s = controle.exiger(Permission.DOSSIER_FUSIONNER);
        tx.executer(() -> {
            DoublonBrut d = depot.doublonPourMiseAJour(id).filter(x -> "A_TRAITER".equals(x.statut()))
                    .orElseThrow(() -> new RegleMetierException("Ce signalement est déjà traité."));
            depot.traiterDoublon(d.id(), "ECARTE", s.compteId(), maintenant());
        });
        audit.tracer("DOUBLON_ECARTE", "doublon_suspect", id, ResultatAudit.SUCCES, null);
    }

    /**
     * Fusion prudente : seulement si le dossier récent n'a encore aucun rendez-vous. Il est marqué FUSIONNÉ vers le
     * dossier existant ; rien n'est supprimé.
     */
    public void fusionnerDoublon(long id) {
        Session s = controle.exiger(Permission.DOSSIER_FUSIONNER);
        tx.executer(() -> {
            DoublonBrut d = depot.doublonPourMiseAJour(id).filter(x -> "A_TRAITER".equals(x.statut()))
                    .orElseThrow(() -> new RegleMetierException("Ce signalement est déjà traité."));
            if (depot.rendezVousDuDossier(d.dossierId()) > 0) {
                throw new RegleMetierException("Le dossier récent a déjà des rendez-vous : la fusion doit être faite "
                        + "manuellement avec le service informatique.");
            }
            depot.fusionner(d.dossierId(), d.similaireId());
            depot.traiterDoublon(d.id(), "FUSIONNE", s.compteId(), maintenant());
        });
        audit.tracer("DOUBLON_FUSIONNE", "doublon_suspect", id, ResultatAudit.SUCCES, null);
    }

    // --- Paramètres -------------------------------------------------------------------------------

    public List<Parametre> parametres() {
        controle.exiger(Permission.PARAMETRE_GERER);
        return tx.executer(depot::parametres);
    }

    public void modifierParametre(String cle, String valeur) {
        Session s = controle.exiger(Permission.PARAMETRE_GERER);
        String v = valeur == null ? "" : valeur.strip();
        int[] bornes = BORNES.get(cle);
        if (bornes != null) {
            int n;
            try {
                n = Integer.parseInt(v);
            } catch (NumberFormatException e) {
                throw new RegleMetierException("Saisissez un nombre entier.");
            }
            if (n < bornes[0] || n > bornes[1]) {
                throw new RegleMetierException("Valeur hors limites (entre " + bornes[0] + " et " + bornes[1] + ").");
            }
        } else if (v.isEmpty() || v.length() > 255) {
            throw new RegleMetierException("Le texte est obligatoire (255 caractères maximum).");
        }
        if (!tx.executer(() -> depot.modifierParametre(cle, v, s.compteId()))) {
            throw new RegleMetierException("Paramètre inconnu.");
        }
        parametres.recharger();
        audit.tracer("MODIFICATION_PARAMETRE", "parametre", cle, ResultatAudit.SUCCES, cle + " = " + v);
    }

    // --- Audit ------------------------------------------------------------------------------------

    public List<LigneAudit> journal(LocalDate du, LocalDate au, String action, String compte, String resultat) {
        controle.exiger(Permission.AUDIT_VOIR);
        if (du == null || au == null || au.isBefore(du)) {
            throw new RegleMetierException("Période invalide.");
        }
        List<LigneAudit> l = tx.executer(() -> depot.audit(du.atStartOfDay(), au.plusDays(1).atStartOfDay(), action, compte,
                resultat == null || resultat.isBlank() ? null : resultat, 1000));
        audit.tracer("CONSULTATION_AUDIT", "journal_audit", null, ResultatAudit.SUCCES, du + " -> " + au);
        return l;
    }

    public void verifierRole() {
        Session s = controle.exiger(Permission.STATS_VOIR);
        if (s.role() != Role.ADMIN) {
            throw new AccesRefuseException("Réservé à l'administration.");
        }
    }
}
