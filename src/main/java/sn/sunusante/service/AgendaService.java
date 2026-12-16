package sn.sunusante.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import sn.sunusante.util.TransactionManager;
import sn.sunusante.model.Agenda;
import sn.sunusante.model.Agenda.CaseAgenda;
import sn.sunusante.model.Agenda.Indisponibilite;
import sn.sunusante.model.Agenda.Intervalle;
import sn.sunusante.model.Agenda.Lieu;
import sn.sunusante.model.Agenda.Plage;
import sn.sunusante.model.Agenda.StatutCreneau;
import sn.sunusante.model.Agenda.TypeIndisponibilite;
import sn.sunusante.model.Enumerations.ResultatAudit;
import sn.sunusante.model.Exceptions.AccesRefuseException;
import sn.sunusante.model.Exceptions.RegleMetierException;
import sn.sunusante.notification.Gabarits;
import sn.sunusante.notification.NotificationService;
import sn.sunusante.dao.AgendaRepository;
import sn.sunusante.dao.AgendaRepository.CreneauBrut;
import sn.sunusante.dao.AgendaRepository.RdvImpacte;
import sn.sunusante.util.ControleAcces;
import sn.sunusante.util.Permission;
import sn.sunusante.util.Session;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Agenda du médecin connecté (R-DIS-1 à R-DIS-6). Le médecin est TOUJOURS celui de la session : l'écran ne peut
 * pas désigner l'agenda d'un autre. Chaque modification verrouille la ligne du médecin, ce qui rend fiables les
 * contrôles de chevauchement même si deux postes modifient le même agenda au même moment.
 */
public final class AgendaService {

    public static final java.util.Set<Integer> DUREES_AUTORISEES = java.util.Set.of(10, 15, 20, 30, 45, 60, 90, 120);

    public record ResultatPlage(long plageId, int creneauxGeneres) {
    }

    public record ResultatDesactivation(int creneauxRetires, long rendezVousConserves) {
    }

    public record ApercuIndisponibilite(int creneauxLibres, List<RdvImpacte> rendezVous) {
    }

    public record ResultatIndisponibilite(long indisponibiliteId, int creneauxBloques, int rendezVousAReprogrammer) {
    }

    private static final Logger LOG = LoggerFactory.getLogger(AgendaService.class);
    private static final int PRIORITE_REPROGRAMMATION_JOURS = 14;


    private final TransactionManager tx;
    private final AgendaRepository depot;
    private final NotificationService notifications;
    private final ParametreService parametres;
    private final ControleAcces controle;
    private final AuditService audit;
    private final Clock horloge;

    public AgendaService(TransactionManager tx, AgendaRepository depot, NotificationService notifications,
                         ParametreService parametres, ControleAcces controle, AuditService audit, Clock horloge) {
        this.tx = tx;
        this.depot = depot;
        this.notifications = notifications;
        this.parametres = parametres;
        this.controle = controle;
        this.audit = audit;
        this.horloge = horloge;
    }

    private Session medecin() {
        Session s = controle.exiger(Permission.AGENDA_GERER);
        if (s.role() != sn.sunusante.model.Enumerations.Role.MEDECIN) {
            throw new AccesRefuseException("Seul un médecin gère son agenda.");
        }
        return s;
    }

    private LocalDateTime maintenant() {
        return LocalDateTime.now(horloge).withSecond(0).withNano(0);
    }

    // --- Lecture ----------------------------------------------------------------------------------

    public List<Plage> mesPlages() {
        Session s = medecin();
        return tx.executer(() -> depot.plages(s.profilId(), false));
    }

    public List<Lieu> lieux() {
        medecin();
        return tx.executer(depot::lieux);
    }

    public Lieu monLieuPrincipal() {
        Session s = medecin();
        return tx.executer(() -> depot.lieuPrincipal(s.profilId()).orElseThrow());
    }

    /** Cases de l'agenda entre deux dates (incluse, exclue). */
    public List<CaseAgenda> agenda(LocalDate du, LocalDate au) {
        Session s = medecin();
        return tx.executer(() -> depot.agenda(s.profilId(), du.atStartOfDay(), au.atStartOfDay()));
    }

    public List<Indisponibilite> mesIndisponibilites() {
        Session s = medecin();
        return tx.executer(() -> depot.indisponibilitesAVenir(s.profilId(), maintenant()));
    }

    // --- Plages -----------------------------------------------------------------------------------

    public ResultatPlage ajouterPlage(DayOfWeek jour, LocalTime debut, LocalTime fin, int duree, long lieuId,
                                      LocalDate valideDu, LocalDate valideAu) {
        Session s = medecin();
        LocalDate aujourdhui = LocalDate.now(horloge);
        LocalDate du = valideDu == null || valideDu.isBefore(aujourdhui) ? aujourdhui : valideDu;
        Validation v = new Validation()
                .verifier(jour != null, "jour", "Choisissez un jour.")
                .verifier(debut != null && fin != null && fin.isAfter(debut), "heures", "L'heure de fin doit être après l'heure de début.")
                .verifier(DUREES_AUTORISEES.contains(duree), "duree", "Durée de consultation non autorisée.")
                .verifier(valideAu == null || !valideAu.isBefore(du), "valideAu", "La date de fin est avant la date de début.");
        v.lever();
        if (Agenda.decouper(aujourdhui, debut, fin, duree).isEmpty()) {
            throw new RegleMetierException("La plage est plus courte qu'une consultation : aucun créneau ne peut y tenir.");
        }
        ResultatPlage r = tx.executer(() -> {
            depot.verrouillerMedecin(s.profilId());
            if (!depot.lieuExiste(lieuId)) {
                throw new RegleMetierException("Lieu de consultation inconnu.");
            }
            if (depot.plagesChevauchantes(s.profilId(), jour, debut, fin, du, valideAu) > 0) {
                throw new RegleMetierException("Cette plage chevauche une plage existante le même jour. "
                        + "Désactivez l'ancienne plage ou choisissez d'autres heures.");
            }
            long id = depot.creerPlage(s.profilId(), lieuId, jour, debut, fin, duree, du, valideAu);
            return new ResultatPlage(id, genererPourMedecin(s.profilId(), finHorizon()));
        });
        audit.tracer("AJOUT_PLAGE", "plage_disponibilite", r.plageId(), ResultatAudit.SUCCES,
                jour + " " + debut + "-" + fin + " / " + duree + " min");
        return r;
    }

    /** Désactive une plage : ses créneaux libres futurs disparaissent, les créneaux réservés restent (R-DIS-4). */
    public ResultatDesactivation desactiverPlage(long plageId) {
        Session s = medecin();
        ResultatDesactivation r = tx.executer(() -> {
            depot.verrouillerMedecin(s.profilId());
            Plage p = depot.plage(plageId).filter(x -> x.medecinId() == s.profilId())
                    .orElseThrow(() -> new AccesRefuseException("Plage introuvable dans votre agenda."));
            if (!p.active()) {
                return new ResultatDesactivation(0, 0);
            }
            depot.desactiverPlage(plageId);
            LocalDateTime maintenant = maintenant();
            return new ResultatDesactivation(depot.supprimerLibresDeLaPlage(plageId, maintenant),
                    depot.reservesFutursDeLaPlage(plageId, maintenant));
        });
        audit.tracer("DESACTIVATION_PLAGE", "plage_disponibilite", plageId, ResultatAudit.SUCCES, null);
        return r;
    }

    // --- Génération -------------------------------------------------------------------------------

    /**
     * Génère les créneaux manquants de tous les médecins actifs sur l'horizon (tâche système : démarrage et une
     * fois par jour). Idempotent : un créneau déjà présent ou qui chevaucherait un créneau existant n'est pas recréé.
     */
    public int genererPourTous() {
        int total = 0;
        for (long medecinId : tx.executer(depot::medecinsActifs)) {
            total += tx.executer(() -> {
                depot.verrouillerMedecin(medecinId);
                return genererPourMedecin(medecinId, finHorizon());
            });
        }
        if (total > 0) {
            LOG.info("{} créneau(x) généré(s)", total);
        }
        return total;
    }

    private LocalDate finHorizon() {
        return maintenant().toLocalDate().plusDays(parametres.entier(ParametreService.HORIZON_GENERATION_J, 56));
    }

    /**
     * Ouvre l'agenda d'un médecin jusqu'à une date (créneaux générés à partir de ses plages, absences respectées),
     * par exemple pour fixer un rendez-vous de suivi dans 3 mois. Rejoint la transaction en cours.
     */
    public int ouvrirAgendaJusqua(long medecinId, LocalDate fin) {
        return tx.executer(() -> {
            depot.verrouillerMedecin(medecinId);
            return genererPourMedecin(medecinId, fin);
        });
    }

    /** À appeler dans une transaction, après {@link AgendaRepository#verrouillerMedecin}. */
    private int genererPourMedecin(long medecinId, LocalDate fin) {
        LocalDateTime maintenant = maintenant();
        LocalDate debut = maintenant.toLocalDate();
        List<Plage> plages = depot.plages(medecinId, true);
        if (plages.isEmpty()) {
            return 0;
        }
        List<Intervalle> occupes = new ArrayList<>(depot.intervallesOccupes(medecinId, debut.atStartOfDay(), fin.atStartOfDay()));
        List<Indisponibilite> absences = depot.indisponibilitesActives(medecinId, debut.atStartOfDay(), fin.atStartOfDay());
        int crees = 0;
        for (LocalDate date = debut; date.isBefore(fin); date = date.plusDays(1)) {
            for (Plage p : plages) {
                if (!p.couvre(date)) {
                    continue;
                }
                for (Intervalle i : p.decouper(date)) {
                    if (!i.debut().isAfter(maintenant)
                            || occupes.stream().anyMatch(o -> o.chevauche(i.debut(), i.fin()))) {
                        continue;
                    }
                    Indisponibilite absence = absences.stream()
                            .filter(a -> i.chevauche(a.debut(), a.fin())).findFirst().orElse(null);
                    depot.creerCreneau(medecinId, p.lieu().id(), p.id(), i.debut(), i.fin(),
                            absence == null ? StatutCreneau.LIBRE : StatutCreneau.BLOQUE,
                            absence == null ? null : absence.id(), absence == null ? null : absence.type().libelle);
                    occupes.add(i);
                    crees++;
                }
            }
        }
        return crees;
    }

    // --- Créneaux ---------------------------------------------------------------------------------

    public void bloquerCreneau(long creneauId, String motif) {
        changerCreneau(creneauId, StatutCreneau.LIBRE, StatutCreneau.BLOQUE,
                motif == null || motif.isBlank() ? "Bloqué par le médecin" : motif.strip(), "BLOCAGE_CRENEAU");
    }

    public void debloquerCreneau(long creneauId) {
        changerCreneau(creneauId, StatutCreneau.BLOQUE, StatutCreneau.LIBRE, null, "DEBLOCAGE_CRENEAU");
    }

    private void changerCreneau(long creneauId, StatutCreneau attendu, StatutCreneau nouveau, String motif, String action) {
        Session s = medecin();
        tx.executer(() -> {
            depot.verrouillerMedecin(s.profilId());
            CreneauBrut c = depot.creneauPourMiseAJour(creneauId).filter(x -> x.medecinId() == s.profilId())
                    .orElseThrow(() -> new AccesRefuseException("Créneau introuvable dans votre agenda."));
            if (!c.debut().isAfter(maintenant())) {
                throw new RegleMetierException("Ce créneau est déjà passé.");
            }
            if (nouveau == StatutCreneau.LIBRE && c.indisponibiliteId() != null) {
                throw new RegleMetierException("Ce créneau est fermé par une absence déclarée : annulez l'absence pour le rouvrir.");
            }
            if (!depot.changerStatut(creneauId, attendu, nouveau, motif)) {
                throw new RegleMetierException(c.statut() == StatutCreneau.RESERVE
                        ? "Ce créneau est réservé par un patient : déclarez une absence pour le reprogrammer."
                        : "Le créneau a changé entre-temps. Actualisez l'agenda.");
            }
        });
        audit.tracer(action, "creneau", creneauId, ResultatAudit.SUCCES, null);
    }

    /** Ouvre un créneau hors plage (R-DIS-5), sans chevauchement. */
    public long ouvrirCreneauExceptionnel(LocalDate date, LocalTime heure, int duree, long lieuId) {
        Session s = medecin();
        if (date == null || heure == null || !DUREES_AUTORISEES.contains(duree)) {
            throw new RegleMetierException("Indiquez la date, l'heure et la durée du créneau.");
        }
        LocalDateTime debut = date.atTime(heure);
        LocalDateTime fin = debut.plusMinutes(duree);
        if (!debut.isAfter(maintenant())) {
            throw new RegleMetierException("On ne peut pas ouvrir un créneau dans le passé.");
        }
        long id = tx.executer(() -> {
            depot.verrouillerMedecin(s.profilId());
            if (!depot.lieuExiste(lieuId)) {
                throw new RegleMetierException("Lieu de consultation inconnu.");
            }
            if (!depot.intervallesOccupes(s.profilId(), debut, fin).isEmpty()) {
                throw new RegleMetierException("Ce créneau chevauche un créneau existant de votre agenda.");
            }
            if (!depot.indisponibilitesActives(s.profilId(), debut, fin).isEmpty()) {
                throw new RegleMetierException("Vous avez déclaré une absence sur cette période.");
            }
            return depot.creerCreneau(s.profilId(), lieuId, null, debut, fin, StatutCreneau.LIBRE, null, null);
        });
        audit.tracer("CRENEAU_EXCEPTIONNEL", "creneau", id, ResultatAudit.SUCCES, debut.toString());
        return id;
    }

    // --- Indisponibilités (R-DIS-6) ---------------------------------------------------------------

    public ApercuIndisponibilite apercuIndisponibilite(LocalDateTime debut, LocalDateTime fin) {
        Session s = medecin();
        verifierPeriode(debut, fin);
        return tx.executer(() -> {
            List<CaseAgenda> cases = depot.agenda(s.profilId(), debut, fin);
            int libres = (int) cases.stream().filter(c -> c.statut() == StatutCreneau.LIBRE
                    && c.fin().isAfter(debut) && c.debut().isBefore(fin)).count();
            return new ApercuIndisponibilite(libres, depot.rdvConfirmesSurPeriode(s.profilId(), debut, fin, false));
        });
    }

    /**
     * Déclare une absence : créneaux libres → bloqués ; rendez-vous confirmés → à reprogrammer (créneau libéré du
     * rendez-vous puis bloqué), avec priorité de 14 jours et notification email + application au patient.
     */
    public ResultatIndisponibilite declarerIndisponibilite(LocalDateTime debut, LocalDateTime fin,
                                                           TypeIndisponibilite type, String motif) {
        Session s = medecin();
        verifierPeriode(debut, fin);
        if (type == null) {
            throw new RegleMetierException("Choisissez le type d'absence.");
        }
        LocalDateTime maintenant = maintenant();
        ResultatIndisponibilite r = tx.executer(() -> {
            depot.verrouillerMedecin(s.profilId());
            long id = depot.creerIndisponibilite(s.profilId(), debut, fin, type, Validation.nettoyer(motif), s.compteId(), maintenant);
            List<RdvImpacte> impactes = depot.rdvConfirmesSurPeriode(s.profilId(), debut, fin, true);
            for (RdvImpacte rdv : impactes) {
                depot.marquerAReprogrammer(rdv.rendezVousId(), fin.plusDays(PRIORITE_REPROGRAMMATION_JOURS), s.compteId(), maintenant);
                depot.bloquerCreneau(rdv.creneauId(), id, type.libelle);
                notifications.annulerRappels(rdv.rendezVousId());
                prevenir(rdv);
            }
            int bloques = depot.bloquerLibres(s.profilId(), debut, fin, id, type.libelle);
            return new ResultatIndisponibilite(id, bloques + impactes.size(), impactes.size());
        });
        audit.tracer("INDISPONIBILITE", "indisponibilite", r.indisponibiliteId(), ResultatAudit.SUCCES,
                type + " " + debut + " -> " + fin + ", RDV impactés : " + r.rendezVousAReprogrammer());
        notifications.envoyerSansAttendre();
        return r;
    }

    private void prevenir(RdvImpacte rdv) {
        Gabarits.Contenu c = Gabarits.rdvAReprogrammer(rdv.prenom(), rdv.debut(), rdv.medecin(), rdv.specialite(),
                rdv.specialiteSensible(), rdv.lieu());
        notifications.prevenirPatient(rdv.preference(), rdv.email(), rdv.telephone(), rdv.rendezVousId(), c,
                "Rendez-vous annulé par l'hôpital (médecin indisponible) : proposer une nouvelle date, patient prioritaire",
                "A_REPROGRAMMER:" + rdv.rendezVousId());
    }

    /** Annule une absence : ses créneaux encore bloqués et futurs redeviennent libres. */
    public int annulerIndisponibilite(long indisponibiliteId) {
        Session s = medecin();
        int liberes = tx.executer(() -> {
            depot.verrouillerMedecin(s.profilId());
            Indisponibilite i = depot.indisponibilite(indisponibiliteId).filter(x -> x.medecinId() == s.profilId())
                    .orElseThrow(() -> new AccesRefuseException("Absence introuvable dans votre agenda."));
            if (i.annuleeLe() != null) {
                return 0;
            }
            depot.annulerIndisponibilite(indisponibiliteId, maintenant());
            return depot.liberer(indisponibiliteId, maintenant());
        });
        audit.tracer("ANNULATION_INDISPONIBILITE", "indisponibilite", indisponibiliteId, ResultatAudit.SUCCES, null);
        return liberes;
    }

    private void verifierPeriode(LocalDateTime debut, LocalDateTime fin) {
        if (debut == null || fin == null || !fin.isAfter(debut)) {
            throw new RegleMetierException("La fin de l'absence doit être après son début.");
        }
        if (!fin.isAfter(maintenant())) {
            throw new RegleMetierException("Cette période est déjà passée.");
        }
        if (debut.isAfter(maintenant().plusYears(1))) {
            throw new RegleMetierException("Une absence se déclare au plus un an à l'avance.");
        }
    }
}
