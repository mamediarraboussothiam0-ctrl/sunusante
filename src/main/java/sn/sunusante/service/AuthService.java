package sn.sunusante.service;

import sn.sunusante.util.TransactionManager;
import sn.sunusante.model.Compte;
import sn.sunusante.model.Enumerations.ObjetCode;
import sn.sunusante.model.Enumerations.ResultatAudit;
import sn.sunusante.model.Enumerations.StatutCompte;
import sn.sunusante.model.Exceptions.AuthentificationException;
import sn.sunusante.model.Exceptions.RegleMetierException;
import sn.sunusante.model.Exceptions.ValidationException;
import sn.sunusante.notification.Gabarits;
import sn.sunusante.notification.NotificationService;
import sn.sunusante.dao.CompteRepository;
import sn.sunusante.util.PasswordHasher;
import sn.sunusante.util.Permission;
import sn.sunusante.util.PolitiqueMotDePasse;
import sn.sunusante.util.Session;
import sn.sunusante.util.SessionCourante;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

/**
 * Connexion du personnel (médecins, agents d'accueil, administrateurs), mot de passe oublié, déconnexion.
 * Les patients n'ont pas de compte. Tous les échecs renvoient le même message (pas d'énumération de comptes) ; les
 * compteurs d'échecs sont validés en base AVANT que l'erreur soit levée, pour qu'un rollback ne les efface pas.
 */
public final class AuthService {

    public static final String ECHEC_CONNEXION =
            "Email ou mot de passe incorrect. Après plusieurs erreurs, patientez quelques minutes avant de réessayer.";
    public static final String CODE_INVALIDE = "Code incorrect ou expiré. Vérifiez l'email reçu ou demandez un nouveau code.";

    private final TransactionManager tx;
    private final CompteRepository comptes;
    private final CodeService codes;
    private final NotificationService notifications;
    private final PasswordHasher hasher;
    private final PolitiqueMotDePasse politique;
    private final ParametreService parametres;
    private final SessionCourante sessionCourante;
    private final AuditService audit;
    private final Clock horloge;

    public AuthService(TransactionManager tx, CompteRepository comptes, CodeService codes, NotificationService notifications,
                       PasswordHasher hasher, PolitiqueMotDePasse politique, ParametreService parametres,
                       SessionCourante sessionCourante, AuditService audit, Clock horloge) {
        this.tx = tx;
        this.comptes = comptes;
        this.codes = codes;
        this.notifications = notifications;
        this.hasher = hasher;
        this.politique = politique;
        this.parametres = parametres;
        this.sessionCourante = sessionCourante;
        this.audit = audit;
        this.horloge = horloge;
    }

    // --- Connexion ---------------------------------------------------------------------------------

    private enum IssueConnexion { SUCCES, ECHEC, INDISPONIBLE, PREMIER_ACCES }

    private record Tentative(IssueConnexion issue, Compte compte) {
    }

    public Session connecter(String emailSaisi, String motDePasse) {
        String email = normaliserEmail(emailSaisi);
        LocalDateTime maintenant = LocalDateTime.now(horloge);

        // bcrypt (volontairement lent) HORS transaction : des tentatives en rafale ne bloquent pas la base.
        Compte lu = tx.executer(() -> comptes.parEmail(email).orElse(null));
        boolean motDePasseOk;
        if (lu == null || lu.estVerrouille(maintenant) || lu.motDePasseHash() == null) {
            motDePasseOk = hasher.verifierFactice(motDePasse); // même durée qu'un vrai contrôle ; toujours faux
        } else {
            motDePasseOk = hasher.verifier(motDePasse, lu.motDePasseHash());
        }

        Tentative t = tx.executer(() -> {
            Compte c = lu == null ? null : comptes.parEmailPourMiseAJour(email).orElse(null);
            if (c == null) {
                return new Tentative(IssueConnexion.ECHEC, null);
            }
            if (c.estVerrouille(maintenant) || c.motDePasseHash() == null) {
                return new Tentative(IssueConnexion.ECHEC, c);
            }
            // Mot de passe faux, ou changé entre la lecture et maintenant : échec compté
            if (!motDePasseOk || !c.motDePasseHash().equals(lu.motDePasseHash())) {
                int echecs = echecsApres(c, maintenant);
                comptes.enregistrerEchec(c.id(), echecs, finVerrouillage(echecs, maintenant));
                return new Tentative(IssueConnexion.ECHEC, c);
            }
            // Mot de passe provisoire correct : le titulaire doit d'abord choisir le sien
            if (c.statut() == StatutCompte.EN_ATTENTE_VERIFICATION) {
                return new Tentative(IssueConnexion.PREMIER_ACCES, c);
            }
            if (c.statut() != StatutCompte.ACTIF) {
                return new Tentative(IssueConnexion.INDISPONIBLE, c);
            }
            comptes.enregistrerConnexion(c.id(), maintenant);
            return new Tentative(IssueConnexion.SUCCES, c);
        });

        Compte c = t.compte();
        Long compteId = c == null ? null : c.id();
        switch (t.issue()) {
            case ECHEC -> {
                audit.tracerPour(compteId, c == null ? null : c.role(), "CONNEXION", "compte_utilisateur", compteId,
                        ResultatAudit.ECHEC, c != null && c.estVerrouille(maintenant) ? "compte verrouille" : null);
                throw new AuthentificationException(ECHEC_CONNEXION);
            }
            case PREMIER_ACCES -> {
                audit.tracerPour(compteId, c.role(), "CONNEXION", "compte_utilisateur", compteId, ResultatAudit.REFUS,
                        "mot de passe provisoire : changement demande");
                throw new sn.sunusante.model.Exceptions.ChangementMotDePasseRequisException();
            }
            case INDISPONIBLE -> {
                audit.tracerPour(compteId, c.role(), "CONNEXION", "compte_utilisateur", compteId, ResultatAudit.REFUS, c.statut().name());
                throw new AuthentificationException("Ce compte n'est pas disponible. Contactez l'administration de l'hôpital.");
            }
            default -> {
                return ouvrirSession(c);
            }
        }
    }

    /**
     * Premier accès : le titulaire remplace le mot de passe provisoire donné par l'administrateur par le sien,
     * puis sa session s'ouvre. Le compte devient actif ; l'administrateur ne connaît pas le nouveau mot de passe.
     */
    public Session premierAcces(String emailSaisi, String motDePasseProvisoire, String nouveauMotDePasse) {
        String email = normaliserEmail(emailSaisi);
        if (nouveauMotDePasse != null && nouveauMotDePasse.equals(motDePasseProvisoire)) {
            throw ValidationException.surChamp("motDePasse", "Choisissez un mot de passe différent du mot de passe provisoire.");
        }
        politique.verifier(nouveauMotDePasse, List.of(email)).ifPresent(m -> {
            throw ValidationException.surChamp("motDePasse", m);
        });
        Compte lu = tx.executer(() -> comptes.parEmail(email).orElse(null));
        boolean ok = lu != null && lu.motDePasseHash() != null && lu.statut() == StatutCompte.EN_ATTENTE_VERIFICATION
                && !lu.estVerrouille(LocalDateTime.now(horloge)) && hasher.verifier(motDePasseProvisoire, lu.motDePasseHash());
        if (!ok) {
            audit.tracerPour(lu == null ? null : lu.id(), lu == null ? null : lu.role(), "PREMIER_ACCES", "compte_utilisateur",
                    lu == null ? null : lu.id(), ResultatAudit.ECHEC, null);
            throw new AuthentificationException(ECHEC_CONNEXION);
        }
        String hash = hasher.hacher(nouveauMotDePasse);
        LocalDateTime maintenant = LocalDateTime.now(horloge);
        tx.executer(() -> {
            comptes.changerMotDePasse(lu.id(), hash);
            comptes.activer(lu.id(), maintenant);
            comptes.enregistrerConnexion(lu.id(), maintenant);
        });
        audit.tracerPour(lu.id(), lu.role(), "PREMIER_ACCES", "compte_utilisateur", lu.id(), ResultatAudit.SUCCES, null);
        return ouvrirSession(lu);
    }

    /**
     * Verrouillage du compte : au bout de N erreurs (paramètre securite.max_tentatives, 5 par défaut), le compte est
     * bloqué pendant une durée fixe (securite.verrouillage_minutes, 5 par défaut). Même règle que l'écran de connexion.
     */
    LocalDateTime finVerrouillage(int echecs, LocalDateTime maintenant) {
        int seuil = parametres.entier(ParametreService.MAX_TENTATIVES, 5);
        int duree = parametres.entier(ParametreService.VERROUILLAGE_MIN, 5);
        if (echecs < seuil) {
            return null;
        }
        return maintenant.plusMinutes(Math.max(1, duree));
    }

    /** Erreurs comptées : on repart de 1 quand un verrouillage précédent est terminé (5 nouveaux essais). */
    static int echecsApres(Compte c, LocalDateTime maintenant) {
        boolean verrouTermine = c.verrouilleJusqua() != null && !c.estVerrouille(maintenant);
        return verrouTermine ? 1 : c.tentativesEchouees() + 1;
    }

    private Session ouvrirSession(Compte c) {
        Session s = sessionPour(c.id())
                .orElseThrow(() -> new AuthentificationException("Profil introuvable pour ce compte. Contactez l'administration."));
        sessionCourante.ouvrir(s);
        audit.tracer("CONNEXION", "compte_utilisateur", c.id(), ResultatAudit.SUCCES, null);
        return s;
    }

    /** Session d'un compte actif : profil (médecin, agent ou administrateur) et permissions de son rôle. */
    private Optional<Session> sessionPour(long compteId) {
        return tx.executer(() -> comptes.parId(compteId)
                .filter(c -> c.statut() == StatutCompte.ACTIF)
                .flatMap(c -> comptes.profil(c.id(), c.role()).map(p -> {
                    Set<Permission> permissions = comptes.permissions(c.role());
                    return new Session(c.id(), c.email(), c.role(), p.id(), p.nomAffiche(), Set.copyOf(permissions),
                            horloge.instant());
                })));
    }

    public void deconnecter() {
        sessionCourante.session().ifPresent(s ->
                audit.tracer("DECONNEXION", "compte_utilisateur", s.compteId(), ResultatAudit.SUCCES, null));
        sessionCourante.fermer();
    }

    // --- Mot de passe oublié (et premier mot de passe d'un compte créé par l'administrateur) ---------

    /** Réponse identique que le compte existe ou non. */
    public void demanderReinitialisation(String emailSaisi) {
        String email = normaliserEmail(emailSaisi);
        tx.executer(() -> comptes.parEmail(email)
                .filter(c -> c.statut() == StatutCompte.ACTIF || c.statut() == StatutCompte.EN_ATTENTE_VERIFICATION)
                .ifPresent(c -> {
                    String code = codes.emettre(c.id(), ObjetCode.REINITIALISATION_MDP);
                    notifications.emailer(c.id(), null, c.email(), Gabarits.codeReinitialisation(code, codes.validiteMinutes()), null);
                }));
        audit.tracerPour(null, null, "DEMANDE_REINITIALISATION", null, null, ResultatAudit.SUCCES, null);
        notifications.envoyerSansAttendre();
    }

    public void reinitialiser(String emailSaisi, String code, String nouveauMotDePasse) {
        String email = normaliserEmail(emailSaisi);
        politique.verifier(nouveauMotDePasse, List.of(email)).ifPresent(m -> {
            throw ValidationException.surChamp("motDePasse", m);
        });
        String hash = hasher.hacher(nouveauMotDePasse);
        LocalDateTime maintenant = LocalDateTime.now(horloge);
        Compte c = tx.executer(() -> {
            Compte compte = comptes.parEmailPourMiseAJour(email).orElse(null);
            if (compte == null || !codes.consommer(compte.id(), ObjetCode.REINITIALISATION_MDP, code)) {
                return null;
            }
            comptes.changerMotDePasse(compte.id(), hash);
            // Recevoir le code prouve la maîtrise de l'adresse : un compte en attente devient actif.
            comptes.activer(compte.id(), maintenant);
            return compte;
        });
        if (c == null) {
            audit.tracerPour(null, null, "REINITIALISATION_MDP", "compte_utilisateur", null, ResultatAudit.ECHEC, null);
            throw new AuthentificationException(CODE_INVALIDE);
        }
        audit.tracerPour(c.id(), c.role(), "REINITIALISATION_MDP", "compte_utilisateur", c.id(), ResultatAudit.SUCCES, null);
    }

    private static String normaliserEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new RegleMetierException("Veuillez saisir votre adresse email.");
        }
        return email.strip().toLowerCase(Locale.ROOT);
    }
}
