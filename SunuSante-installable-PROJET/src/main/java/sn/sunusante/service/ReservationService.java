package sn.sunusante.service;

import sn.sunusante.db.AccesDonneesException;
import sn.sunusante.db.TransactionManager;
import sn.sunusante.domain.Enumerations.ResultatAudit;
import sn.sunusante.domain.Exceptions.IntrouvableException;
import sn.sunusante.domain.Exceptions.RegleMetierException;
import sn.sunusante.domain.Noms;
import sn.sunusante.domain.RendezVous.CreneauLibre;
import sn.sunusante.domain.RendezVous.JourDisponible;
import sn.sunusante.domain.RendezVous.MedecinOffre;
import sn.sunusante.domain.RendezVous.SpecialiteOffre;
import sn.sunusante.domain.RendezVous.Statut;
import sn.sunusante.domain.RendezVous.Type;
import sn.sunusante.domain.RendezVous.Vue;
import sn.sunusante.notification.Gabarits;
import sn.sunusante.notification.NotificationService;
import sn.sunusante.repository.RendezVousRepository;
import sn.sunusante.repository.RendezVousRepository.CreneauReservable;
import sn.sunusante.repository.RendezVousRepository.Destinataire;
import sn.sunusante.repository.RendezVousRepository.DossierPatient;
import sn.sunusante.repository.RendezVousRepository.RdvActif;
import sn.sunusante.repository.RendezVousRepository.RdvDuJour;
import sn.sunusante.repository.RendezVousRepository.RdvModifiable;
import sn.sunusante.repository.RendezVousRepository.VueBrute;
import sn.sunusante.security.ControleAcces;
import sn.sunusante.security.Permission;
import sn.sunusante.security.Session;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

/**
 * Rendez-vous pris par l'agent d'accueil pour un patient, au guichet ou au téléphone (R-RDV-1 à R-RDV-7).
 * Défense en profondeur contre la double réservation : contrôles métier → verrous (dossier, créneau) →
 * passage conditionnel LIBRE→RÉSERVÉ → index unique {@code creneau_actif_id} en base.
 * Le patient est prévenu selon sa préférence (email, SMS ; rien pour « appel » : l'agent l'a informé de vive voix).
 */
public final class ReservationService {

    public static final String CRENEAU_PRIS = "Ce créneau vient d'être réservé par un autre poste. "
            + "Choisissez une autre heure : la liste a été mise à jour.";
    private static final String ALPHABET = "ABCDEFGHJKMNPQRSTUVWXYZ23456789"; // sans 0/O, 1/I/L : dictable
    private static final int MOTIF_MAX = 255;

    private final TransactionManager tx;
    private final RendezVousRepository depot;
    private final NotificationService notifications;
    private final ParametreService parametres;
    private final ControleAcces controle;
    private final AuditService audit;
    private final Clock horloge;
    private final SecureRandom aleatoire = new SecureRandom();

    public ReservationService(TransactionManager tx, RendezVousRepository depot, NotificationService notifications,
                              ParametreService parametres, ControleAcces controle, AuditService audit, Clock horloge) {
        this.tx = tx;
        this.depot = depot;
        this.notifications = notifications;
        this.parametres = parametres;
        this.controle = controle;
        this.audit = audit;
        this.horloge = horloge;
    }

    private LocalDateTime maintenant() {
        return LocalDateTime.now(horloge).withNano(0);
    }

    /** Premier instant réservable (R-RDV-1 : délai minimal, le temps de se rendre au service). */
    private LocalDateTime premierInstant() {
        return maintenant().plusHours(parametres.entier(ParametreService.DELAI_MIN_RESERVATION_H, 2));
    }

    private LocalDateTime dernierInstant() {
        return maintenant().plusDays(parametres.entier(ParametreService.HORIZON_RESERVATION_J, 60));
    }

    private Session agent() {
        return controle.exiger(Permission.RDV_RESERVER_POUR_AUTRUI);
    }

    // --- Catalogue --------------------------------------------------------------------------------

    /** Spécialités ayant au moins un médecin ; filtre sur libellé, description et symptômes (sans accents). */
    public List<SpecialiteOffre> specialites(String recherche) {
        agent();
        List<SpecialiteOffre> toutes = tx.executer(depot::specialites);
        if (recherche == null || recherche.isBlank()) {
            return toutes;
        }
        String[] mots = recherche.toLowerCase(Locale.ROOT).trim().split("\\s+");
        return toutes.stream().filter(s -> {
            String texte = Noms.normaliser(s.libelle() + " " + s.description() + " " + s.motsCles());
            for (String mot : mots) {
                String m = Noms.normaliser(mot);
                if (m.length() >= 2 && texte.contains(m)) {
                    return true;
                }
            }
            return false;
        }).toList();
    }

    public List<MedecinOffre> medecins(long specialiteId) {
        agent();
        return tx.executer(() -> depot.medecins(specialiteId, premierInstant(), dernierInstant()));
    }

    public List<JourDisponible> joursDisponibles(long medecinId) {
        agent();
        return tx.executer(() -> depot.joursDisponibles(medecinId, premierInstant(), dernierInstant()));
    }

    public List<CreneauLibre> creneauxDuJour(long medecinId, LocalDate jour) {
        agent();
        LocalDateTime des = max(premierInstant(), jour.atStartOfDay());
        LocalDateTime jusqua = min(dernierInstant(), jour.plusDays(1).atStartOfDay().minusSeconds(1));
        return des.isAfter(jusqua) ? List.of() : tx.executer(() -> depot.creneauxLibres(medecinId, des, jusqua));
    }

    // --- Réservation, report, annulation ----------------------------------------------------------

    public Vue reserver(long patientId, long creneauId, String motif) {
        Session s = agent();
        Vue v = tx.executer(() -> {
            DossierPatient d = dossierDuPatient(patientId);
            long rdvId = reserverInterne(s, d, creneauId, motif, null);
            // Suivi demandé par ce médecin lors d'une consultation : ce rendez-vous devient le suivi. Le patient
            // n'est souvent pas au guichet : s'il préfère le téléphone, l'accueil l'appellera pour l'informer.
            VueBrute brute = depot.vue(rdvId).orElseThrow();
            boolean suivi = depot.rattacherSuivi(d.dossierId(), brute.vue().medecinId(), rdvId, maintenant());
            VueBrute vb = suivi ? depot.vue(rdvId).orElseThrow() : brute;
            prevenir(vb, false, suivi ? "Annoncer au patient la date de son rendez-vous de suivi" : null);
            return vb.vue();
        });
        audit.tracer("RESERVATION", "rendez_vous", v.id(), ResultatAudit.SUCCES, "creneau " + creneauId);
        notifications.envoyerSansAttendre();
        return avecDroits(v);
    }

    /** Report (R-RDV-6) : l'ancien passe REPORTÉ, le nouveau le remplace, en une seule transaction. */
    public Vue reporter(long rdvId, long nouveauCreneauId) {
        Session s = agent();
        Vue v = tx.executer(() -> {
            DossierPatient d = dossierDuRendezVous(rdvId);
            RdvModifiable ancien = rdvDuDossier(d, rdvId);
            verifierModifiable(ancien);
            if (!depot.terminerSansConsultation(ancien.id(), Statut.REPORTE, "Report demandé par le patient", s.compteId(), maintenant())) {
                throw new RegleMetierException("Ce rendez-vous a changé entre-temps. Actualisez la page.");
            }
            depot.libererCreneau(ancien.creneauId());
            notifications.annulerRappels(ancien.id());
            long nouveau = reserverInterne(s, d, nouveauCreneauId, null, ancien.id());
            VueBrute vb = depot.vue(nouveau).orElseThrow();
            prevenir(vb, true, null);
            return vb.vue();
        });
        audit.tracer("REPORT", "rendez_vous", v.id(), ResultatAudit.SUCCES, "remplace " + rdvId);
        notifications.envoyerSansAttendre();
        return avecDroits(v);
    }

    /** Annulation à la demande du patient (au guichet ou par téléphone) : le créneau est libéré (R-RDV-5). */
    public void annuler(long rdvId, String motif) {
        Session s = agent();
        tx.executer(() -> {
            DossierPatient d = dossierDuRendezVous(rdvId);
            RdvModifiable r = rdvDuDossier(d, rdvId);
            verifierModifiable(r);
            String m = Validation.nettoyer(motif);
            if (!depot.terminerSansConsultation(r.id(), Statut.ANNULE_PATIENT,
                    m == null ? "Annulé à la demande du patient" : m.substring(0, Math.min(m.length(), MOTIF_MAX)),
                    s.compteId(), maintenant())) {
                throw new RegleMetierException("Ce rendez-vous a changé entre-temps. Actualisez la page.");
            }
            depot.libererCreneau(r.creneauId());
            notifications.annulerRappels(r.id());
            notifications.annulerAppels(r.id());
            VueBrute vb = depot.vue(r.id()).orElseThrow();
            Destinataire dest = depot.destinataire(r.id());
            notifications.prevenirPatient(dest.preference(), dest.email(), dest.telephone(), r.id(),
                    Gabarits.annulationRdv(details(vb, dest)), Gabarits.smsAnnulation(r.debut()), null, "ANNULATION:" + r.id());
        });
        audit.tracer("ANNULATION", "rendez_vous", rdvId, ResultatAudit.SUCCES, null);
        notifications.envoyerSansAttendre();
    }

    /**
     * Toutes les règles de réservation. À appeler dans une transaction, dossier déjà verrouillé.
     * @param remplace rendez-vous remplacé (report) ou null
     */
    private long reserverInterne(Session s, DossierPatient d, long creneauId, String motif, Long remplace) {
        LocalDateTime maintenant = maintenant();
        CreneauReservable c = depot.creneauPourMiseAJour(creneauId)
                .orElseThrow(() -> new RegleMetierException("Ce créneau n'existe plus. Choisissez une autre heure."));
        if (!"LIBRE".equals(c.statut())) {
            throw new RegleMetierException(CRENEAU_PRIS);
        }
        if (!c.medecinActif()) {
            throw new RegleMetierException("Ce médecin ne reçoit plus de rendez-vous.");
        }
        if (c.debut().isBefore(premierInstant())) {
            throw new RegleMetierException("Ce créneau est trop proche : il faut au moins "
                    + parametres.entier(ParametreService.DELAI_MIN_RESERVATION_H, 2) + " heures pour se présenter au service.");
        }
        if (c.debut().isAfter(dernierInstant())) {
            throw new RegleMetierException("Ce créneau est trop lointain pour être réservé maintenant.");
        }
        List<RdvActif> actifs = depot.actifsAVenir(d.dossierId(), maintenant).stream()
                .filter(r -> remplace == null || r.id() != remplace).toList();
        if (actifs.stream().anyMatch(r -> r.medecinId() == c.medecinId())) {
            throw new RegleMetierException("Ce patient a déjà un rendez-vous à venir avec ce médecin. "
                    + "Pour changer de date, utilisez « Déplacer » sur ce rendez-vous.");
        }
        int max = parametres.entier(ParametreService.MAX_RDV_ACTIFS, 3);
        if (actifs.size() >= max) {
            throw new RegleMetierException("Ce patient a déjà " + actifs.size() + " rendez-vous à venir (maximum " + max
                    + "). Annulez-en un pour en prendre un nouveau.");
        }
        if (actifs.stream().anyMatch(r -> r.debut().isBefore(c.fin()) && r.fin().isAfter(c.debut()))) {
            throw new RegleMetierException("Ce patient a déjà un rendez-vous à cette heure-là.");
        }
        if (!depot.occuperCreneau(c.id())) {
            throw new RegleMetierException(CRENEAU_PRIS);
        }
        // Après une absence du médecin : le nouveau rendez-vous remplace celui à reprogrammer (traçabilité).
        Long remplaceEffectif = remplace != null ? remplace
                : depot.aReprogrammer(d.dossierId(), c.medecinId(), maintenant).orElse(null);
        if (remplaceEffectif != null) {
            notifications.annulerAppels(remplaceEffectif); // plus besoin d'appeler le patient
        }
        Type type = depot.aDejaConsulte(d.dossierId(), c.medecinId()) ? Type.CONTROLE : Type.PREMIERE_CONSULTATION;
        String m = Validation.nettoyer(motif);
        m = m == null ? null : m.substring(0, Math.min(m.length(), MOTIF_MAX));
        for (int essai = 0; ; essai++) {
            String reference = nouvelleReference();
            if (depot.referenceExiste(reference) && essai < 5) {
                continue;
            }
            try {
                return depot.creer(reference, d.dossierId(), c, type, "ACCUEIL", m, remplaceEffectif, null, s.compteId(), maintenant);
            } catch (AccesDonneesException e) {
                // Filet de sécurité ultime : l'index unique creneau_actif_id refuse une seconde réservation.
                throw e.estDoublon() ? new RegleMetierException(CRENEAU_PRIS) : e;
            }
        }
    }

    /** Verrouille le dossier du patient : sérialise les réservations d'un même patient (quotas, chevauchements). */
    private DossierPatient dossierDuPatient(long patientId) {
        DossierPatient d = depot.dossierPourMiseAJour(patientId)
                .orElseThrow(() -> new IntrouvableException("Dossier introuvable."));
        if ("FUSIONNE".equals(d.statut()) || "ARCHIVE".equals(d.statut())) {
            throw new RegleMetierException("Ce dossier n'est plus actif (fusionné ou archivé). Recherchez le dossier en cours du patient.");
        }
        return d;
    }

    private DossierPatient dossierDuRendezVous(long rdvId) {
        long patientId = depot.patientDuRendezVous(rdvId)
                .orElseThrow(() -> new IntrouvableException("Rendez-vous introuvable."));
        return depot.dossierPourMiseAJour(patientId).orElseThrow(() -> new IntrouvableException("Dossier introuvable."));
    }

    private RdvModifiable rdvDuDossier(DossierPatient d, long rdvId) {
        return depot.pourMiseAJour(rdvId).filter(r -> r.dossierId() == d.dossierId())
                .orElseThrow(() -> new IntrouvableException("Rendez-vous introuvable."));
    }

    private void verifierModifiable(RdvModifiable r) {
        if (r.statut() != Statut.CONFIRME) {
            throw new RegleMetierException("Ce rendez-vous ne peut plus être modifié (" + r.statut().libelle.toLowerCase() + ").");
        }
        if (!r.debut().isAfter(maintenant())) {
            throw new RegleMetierException("Ce rendez-vous a déjà commencé : il ne peut plus être déplacé ni annulé.");
        }
    }

    /**
     * Confirmation (ou report) selon la préférence du patient. Pour « appel » : rien si l'agent a informé le patient
     * de vive voix ({@code appel} null), sinon une ligne dans la liste d'appels.
     */
    private void prevenir(VueBrute vb, boolean report, String appel) {
        Vue v = vb.vue();
        Destinataire dest = depot.destinataire(v.id());
        Gabarits.DetailsRdv details = details(vb, dest);
        notifications.prevenirPatient(dest.preference(), dest.email(), dest.telephone(), v.id(),
                report ? Gabarits.reportRdv(details) : v.type() == Type.SUIVI ? Gabarits.suiviRdv(details) : Gabarits.confirmationRdv(details),
                Gabarits.smsConfirmation(v.debut(), v.etablissement(), v.reference()), appel,
                (report ? "REPORT:" : "CONFIRMATION:") + v.id());
    }

    /** Suivis demandés par les médecins, à transformer en rendez-vous (les plus urgents d'abord). */
    public List<RendezVousRepository.SuiviAProgrammer> suivisAProgrammer() {
        agent();
        return tx.executer(depot::suivisAProgrammer);
    }

    private Gabarits.DetailsRdv details(VueBrute vb, Destinataire dest) {
        Vue v = vb.vue();
        return new Gabarits.DetailsRdv(dest.prenom(), v.debut(), v.medecin(), v.specialite(), vb.specialiteSensible(),
                v.lieu(), v.localisation(), v.etablissement(), v.reference(), consigneJourJ());
    }

    public String consigneJourJ() {
        return parametres.texte(ParametreService.MESSAGE_JOUR_J,
                "Présentez-vous 15 minutes avant l'heure avec votre pièce d'identité et votre carnet de santé.");
    }

    // --- Lecture ----------------------------------------------------------------------------------

    /** Rendez-vous d'un patient (fiche patient de l'accueil), du plus récent au plus ancien. */
    public List<Vue> rendezVousDuPatient(long patientId) {
        controle.exiger(Permission.DOSSIER_ADMIN_LIRE);
        return tx.executer(() -> {
            DossierPatient d = depot.dossierPourMiseAJour(patientId)
                    .orElseThrow(() -> new IntrouvableException("Dossier introuvable."));
            return depot.duDossier(d.dossierId()).stream().map(vb -> avecDroits(vb.vue())).toList();
        });
    }

    /** Tous les rendez-vous du jour, tous médecins confondus (tableau du guichet). */
    public List<RdvDuJour> journee(LocalDate jour) {
        controle.exiger(Permission.RDV_MARQUER_PRESENCE);
        return tx.executer(() -> depot.journee(jour.atStartOfDay(), jour.plusDays(1).atStartOfDay()));
    }

    /** Le patient est arrivé au guichet : le médecin le voit « arrivé » dans sa journée. */
    public void marquerArrivee(long rdvId) {
        controle.exiger(Permission.RDV_MARQUER_PRESENCE);
        if (!tx.executer(() -> depot.marquerArrivee(rdvId, maintenant()))) {
            throw new RegleMetierException("Seul un rendez-vous confirmé d'aujourd'hui peut être marqué « arrivé ».");
        }
        audit.tracer("ARRIVEE", "rendez_vous", rdvId, ResultatAudit.SUCCES, "accueil");
    }

    /** Déplacer ou annuler reste possible tant que le rendez-vous confirmé n'a pas commencé. */
    private Vue avecDroits(Vue v) {
        boolean peut = v.statut() == Statut.CONFIRME && v.debut().isAfter(maintenant());
        return new Vue(v.id(), v.reference(), v.debut(), v.fin(), v.statut(), v.type(), v.medecinId(), v.medecin(),
                v.specialite(), v.lieu(), v.localisation(), v.etablissement(), v.motif(), v.prioritaireJusqua(), peut);
    }

    private String nouvelleReference() {
        StringBuilder b = new StringBuilder(8);
        for (int i = 0; i < 8; i++) {
            b.append(ALPHABET.charAt(aleatoire.nextInt(ALPHABET.length())));
        }
        return b.toString();
    }

    private static LocalDateTime max(LocalDateTime a, LocalDateTime b) {
        return a.isAfter(b) ? a : b;
    }

    private static LocalDateTime min(LocalDateTime a, LocalDateTime b) {
        return a.isBefore(b) ? a : b;
    }
}
