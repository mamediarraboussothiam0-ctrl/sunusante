package sn.sunusante.service;

import sn.sunusante.util.TransactionManager;
import sn.sunusante.model.Dossier;
import sn.sunusante.model.Enumerations.ResultatAudit;
import sn.sunusante.model.Enumerations.Role;
import sn.sunusante.model.Exceptions.AccesRefuseException;
import sn.sunusante.model.Exceptions.RegleMetierException;
import sn.sunusante.model.Medical.Allergie;
import sn.sunusante.model.Medical.Consultation;
import sn.sunusante.model.Medical.DossierMedical;
import sn.sunusante.model.Medical.PatientDuJour;
import sn.sunusante.model.Medical.PatientSuivi;
import sn.sunusante.model.Medical.Prescription;
import sn.sunusante.model.Medical.Saisie;
import sn.sunusante.model.Medical.Severite;
import sn.sunusante.model.Medical.TypeAntecedent;
import sn.sunusante.model.Patient;
import sn.sunusante.model.RendezVous.CreneauLibre;
import sn.sunusante.model.RendezVous.Statut;
import sn.sunusante.model.RendezVous.Type;
import sn.sunusante.notification.Gabarits;
import sn.sunusante.notification.NotificationService;
import sn.sunusante.dao.ConsultationRepository;
import sn.sunusante.dao.ConsultationRepository.LigneConsultation;
import sn.sunusante.dao.DossierRepository;
import sn.sunusante.dao.PatientRepository;
import sn.sunusante.dao.RendezVousRepository;
import sn.sunusante.dao.RendezVousRepository.CreneauReservable;
import sn.sunusante.dao.RendezVousRepository.RdvActif;
import sn.sunusante.dao.RendezVousRepository.RdvModifiable;
import sn.sunusante.dao.RendezVousRepository.VueBrute;
import sn.sunusante.util.ControleAcces;
import sn.sunusante.util.Permission;
import sn.sunusante.util.Session;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Journée du médecin, dossier médical et consultation (R-CON-1 à R-CON-4, R-ACC-1, R-ACC-4).
 * Le médecin est toujours celui de la session ; chaque lecture de dossier médical est tracée.
 */
public final class ConsultationService {


    private static final int TEXTE_MAX = 20_000;
    private static final String ALPHABET = "ABCDEFGHJKMNPQRSTUVWXYZ23456789";

    private final TransactionManager tx;
    private final ConsultationRepository depot;
    private final RendezVousRepository rendezVous;
    private final PatientRepository patients;
    private final DossierRepository dossiers;
    private final NotificationService notifications;
    private final ParametreService parametres;
    private final ControleAcces controle;
    private final AuditService audit;
    private final Clock horloge;
    private final SecureRandom aleatoire = new SecureRandom();

    /** Un suivi « dans N semaines » est fixé sur le premier créneau libre de cette fenêtre (en jours) à partir de la date. */
    private static final int FENETRE_SUIVI_J = 28;
    private final AgendaService agenda;

    public ConsultationService(TransactionManager tx, ConsultationRepository depot, RendezVousRepository rendezVous,
                               PatientRepository patients, DossierRepository dossiers, NotificationService notifications,
                               ParametreService parametres, ControleAcces controle, AuditService audit, Clock horloge,
                               AgendaService agenda) {
        this.agenda = agenda;
        this.tx = tx;
        this.depot = depot;
        this.rendezVous = rendezVous;
        this.patients = patients;
        this.dossiers = dossiers;
        this.notifications = notifications;
        this.parametres = parametres;
        this.controle = controle;
        this.audit = audit;
        this.horloge = horloge;
    }

    private LocalDateTime maintenant() {
        return LocalDateTime.now(horloge).withNano(0);
    }

    private Session medecin(Permission p) {
        Session s = controle.exiger(p);
        if (s.role() != Role.MEDECIN) {
            throw new AccesRefuseException("Réservé aux médecins.");
        }
        return s;
    }

    // --- Journée ----------------------------------------------------------------------------------

    public List<PatientDuJour> journee(LocalDate jour) {
        Session s = medecin(Permission.RDV_VOIR_MEDECIN);
        return tx.executer(() -> depot.journee(s.profilId(), jour.atStartOfDay(), jour.plusDays(1).atStartOfDay()));
    }

    public void marquerArrivee(long rdvId) {
        Session s = medecin(Permission.RDV_MARQUER_PRESENCE);
        tx.executer(() -> {
            RdvModifiable r = rdvDuMedecin(s, rdvId);
            if (!r.debut().toLocalDate().equals(LocalDate.now(horloge))) {
                throw new RegleMetierException("On ne marque l'arrivée que le jour du rendez-vous.");
            }
            if (!depot.changerStatutRdv(rdvId, Statut.CONFIRME, Statut.ARRIVE, maintenant())) {
                throw new RegleMetierException("Ce rendez-vous n'est plus en attente d'arrivée.");
            }
        });
        audit.tracer("ARRIVEE_PATIENT", "rendez_vous", rdvId, ResultatAudit.SUCCES, null);
    }

    public void marquerAbsent(long rdvId) {
        Session s = medecin(Permission.RDV_MARQUER_PRESENCE);
        tx.executer(() -> {
            RdvModifiable r = rdvDuMedecin(s, rdvId);
            if (r.debut().isAfter(maintenant())) {
                throw new RegleMetierException("Le rendez-vous n'a pas encore commencé.");
            }
            if (!depot.changerStatutRdv(rdvId, Statut.CONFIRME, Statut.ABSENT, null)) {
                throw new RegleMetierException("Seul un patient attendu peut être marqué absent.");
            }
            notifications.annulerRappels(rdvId);
        });
        audit.tracer("ABSENCE_PATIENT", "rendez_vous", rdvId, ResultatAudit.SUCCES, null);
    }

    /** Démarre (ou reprend) la consultation d'un rendez-vous du jour. Marque l'arrivée si besoin (un clic de moins). */
    public long demarrer(long rdvId) {
        Session s = medecin(Permission.CONSULTATION_ECRIRE);
        long id = tx.executer(() -> {
            RdvModifiable r = rdvDuMedecin(s, rdvId);
            var existante = depot.parRendezVous(rdvId);
            if (existante.isPresent()) {
                return existante.get();
            }
            if (!r.debut().toLocalDate().equals(LocalDate.now(horloge))) {
                throw new RegleMetierException("La consultation se démarre le jour du rendez-vous.");
            }
            if (r.statut() == Statut.CONFIRME) {
                depot.changerStatutRdv(rdvId, Statut.CONFIRME, Statut.ARRIVE, maintenant());
            } else if (r.statut() != Statut.ARRIVE) {
                throw new RegleMetierException("Ce rendez-vous ne peut pas donner lieu à une consultation ("
                        + r.statut().libelle.toLowerCase() + ").");
            }
            depot.changerStatutRdv(rdvId, Statut.ARRIVE, Statut.EN_CONSULTATION, maintenant());
            String motif = rendezVous.vue(rdvId).map(v -> v.vue().motif()).filter(m -> m != null && !m.isBlank())
                    .orElse("Consultation");
            return depot.creer(rdvId, r.dossierId(), s.profilId(), maintenant(), motif);
        });
        audit.tracer("DEBUT_CONSULTATION", "consultation", id, ResultatAudit.SUCCES, "rdv " + rdvId);
        return id;
    }

    private RdvModifiable rdvDuMedecin(Session s, long rdvId) {
        return rendezVous.pourMiseAJour(rdvId).filter(r -> r.medecinId() == s.profilId())
                .orElseThrow(() -> new AccesRefuseException("Rendez-vous introuvable dans votre agenda."));
    }

    // --- Dossier médical --------------------------------------------------------------------------

    /** R-ACC-1 : lecture autorisée seulement en cas de relation de soins ; toujours tracée (R-ACC-4). */
    public DossierMedical dossier(long dossierId) {
        Session s = medecin(Permission.DOSSIER_MEDICAL_LIRE);
        DossierMedical d = tx.executer(() -> {
            exigerRelation(s, dossierId);
            Dossier dossier = dossiers.parId(dossierId).orElseThrow();
            Patient p = patients.parId(dossier.patientId()).orElseThrow();
            return new DossierMedical(p, dossier, depot.allergies(dossierId), depot.antecedents(dossierId),
                    depot.historique(dossierId));
        });
        audit.tracer("LECTURE_DOSSIER_MEDICAL", "dossier_patient", dossierId, ResultatAudit.SUCCES, null);
        return d;
    }

    private void exigerRelation(Session s, long dossierId) {
        if (!depot.relationDeSoins(s.profilId(), dossierId, maintenant())) {
            audit.tracer("LECTURE_DOSSIER_MEDICAL", "dossier_patient", dossierId, ResultatAudit.REFUS, "hors relation de soins");
            throw new AccesRefuseException("Vous n'avez pas accès à ce dossier : il est réservé aux médecins qui "
                    + "suivent ce patient.");
        }
    }

    public List<PatientSuivi> mesPatients(String recherche) {
        Session s = medecin(Permission.DOSSIER_MEDICAL_LIRE);
        return tx.executer(() -> depot.mesPatients(s.profilId(), recherche, maintenant()));
    }

    public void ajouterAllergie(long dossierId, String substance, String reaction, Severite severite) {
        Session s = medecin(Permission.DOSSIER_MEDICAL_ECRIRE);
        String sub = Validation.nettoyer(substance);
        if (sub == null || sub.length() > 150 || severite == null) {
            throw new RegleMetierException("Indiquez la substance (150 caractères maximum) et la sévérité.");
        }
        tx.executer(() -> {
            exigerRelation(s, dossierId);
            if (depot.allergies(dossierId).stream().anyMatch(a -> a.substance().equalsIgnoreCase(sub))) {
                throw new RegleMetierException("Cette allergie est déjà enregistrée.");
            }
            depot.ajouterAllergie(dossierId, sub, Validation.nettoyer(reaction), severite, s.profilId());
        });
        audit.tracer("AJOUT_ALLERGIE", "dossier_patient", dossierId, ResultatAudit.SUCCES, null);
    }

    public void ajouterAntecedent(long dossierId, TypeAntecedent type, String libelle, String details, Integer annee) {
        Session s = medecin(Permission.DOSSIER_MEDICAL_ECRIRE);
        String lib = Validation.nettoyer(libelle);
        if (lib == null || lib.length() > 200 || type == null) {
            throw new RegleMetierException("Indiquez le type et l'intitulé de l'antécédent (200 caractères maximum).");
        }
        if (annee != null && (annee < 1900 || annee > LocalDate.now(horloge).getYear())) {
            throw new RegleMetierException("Année invalide.");
        }
        tx.executer(() -> {
            exigerRelation(s, dossierId);
            depot.ajouterAntecedent(dossierId, type, lib, Validation.nettoyer(details), annee, s.profilId());
        });
        audit.tracer("AJOUT_ANTECEDENT", "dossier_patient", dossierId, ResultatAudit.SUCCES, null);
    }

    /** Validation de l'identité sur pièce, à la première visite : le dossier passe de PROVISOIRE à VALIDÉ. */
    public void validerIdentite(long dossierId) {
        Session s = medecin(Permission.IDENTITE_VERIFIER);
        tx.executer(() -> {
            exigerRelation(s, dossierId);
            if (!depot.validerIdentite(dossierId, s.compteId(), maintenant())) {
                throw new RegleMetierException("Ce dossier est déjà validé.");
            }
        });
        audit.tracer("VALIDATION_IDENTITE", "dossier_patient", dossierId, ResultatAudit.SUCCES, null);
    }

    // --- Consultation -----------------------------------------------------------------------------

    public Consultation consultation(long id) {
        Session s = medecin(Permission.DOSSIER_MEDICAL_LIRE);
        Consultation c = tx.executer(() -> {
            LigneConsultation l = depot.consultation(id, false)
                    .orElseThrow(() -> new AccesRefuseException("Consultation introuvable."));
            exigerRelation(s, l.dossierId());
            Saisie saisie = l.saisie();
            Saisie complete = new Saisie(saisie.motif(), saisie.observations(), saisie.diagnostic(), saisie.traitement(),
                    saisie.conclusion(), saisie.recommandations(), saisie.suiviNecessaire(), depot.prescriptions(id));
            return new Consultation(l.id(), l.rendezVousId(), l.dossierId(), l.medecinId(), l.medecin(), l.debut(), l.fin(),
                    l.cloturee(), complete, depot.addenda(id), l.brouillonMajLe(),
                    !l.cloturee() && l.medecinId() == s.profilId());
        });
        audit.tracer("LECTURE_CONSULTATION", "consultation", id, ResultatAudit.SUCCES, null);
        return c;
    }

    /** Enregistre le brouillon (manuel ou automatique toutes les 30 s). */
    public LocalDateTime enregistrer(long id, Saisie saisie) {
        Session s = medecin(Permission.CONSULTATION_ECRIRE);
        Saisie propre = valider(saisie);
        LocalDateTime quand = maintenant();
        tx.executer(() -> {
            consultationModifiable(s, id);
            depot.enregistrer(id, propre, quand);
        });
        return quand;
    }

    /**
     * Clôture (R-CON-2) : la consultation devient non modifiable (garanti par la base), le rendez-vous passe TERMINÉ.
     * Si {@code creneauSuivi} est fourni, le rendez-vous de suivi est créé dans la même transaction (R-CON-4).
     * @return identifiant du rendez-vous de suivi, ou null
     */
    public Long cloturer(long id, Saisie saisie, Long creneauSuivi) {
        return cloturer(id, saisie, creneauSuivi, null);
    }

    /**
     * Clôture la consultation. Suivi nécessaire : soit le médecin choisit tout de suite un créneau de son agenda
     * ({@code creneauSuivi}), soit il indique un délai ({@code suiviDansSemaines}, ex. 13 pour « dans 3 mois ») et
     * l'accueil programmera le rendez-vous quand l'agenda sera ouvert à cette date.
     * @return le rendez-vous de suivi créé, ou null
     */
    public Long cloturer(long id, Saisie saisie, Long creneauSuivi, Integer suiviDansSemaines) {
        Session s = medecin(Permission.CONSULTATION_ECRIRE);
        Saisie propre = valider(saisie);
        if ((creneauSuivi != null || suiviDansSemaines != null) && !propre.suiviNecessaire()) {
            throw new RegleMetierException("Cochez « Suivi nécessaire » pour programmer un rendez-vous de suivi.");
        }
        if (propre.suiviNecessaire() && creneauSuivi == null && (suiviDansSemaines == null || suiviDansSemaines < 1)) {
            throw new RegleMetierException("Suivi nécessaire : choisissez un créneau de votre agenda, ou un délai "
                    + "(le rendez-vous sera fixé sur votre premier créneau libre à partir de cette date).");
        }
        LocalDateTime quand = maintenant();
        Long suivi = tx.executer(() -> {
            LigneConsultation l = consultationModifiable(s, id);
            depot.enregistrer(id, propre, quand);
            depot.cloturer(id, quand);
            if (l.rendezVousId() != null) {
                depot.changerStatutRdv(l.rendezVousId(), Statut.EN_CONSULTATION, Statut.TERMINE, null);
            }
            if (creneauSuivi == null && suiviDansSemaines != null) {
                // Le médecin fixe lui-même le suivi : premier créneau libre de son agenda à partir de cette date
                return programmerSuiviAPartirDu(s, l, quand.toLocalDate().plusWeeks(suiviDansSemaines));
            }
            return creneauSuivi == null ? null : programmerSuivi(s, l, creneauSuivi);
        });
        audit.tracer("CLOTURE_CONSULTATION", "consultation", id, ResultatAudit.SUCCES,
                suivi != null ? "suivi rdv " + suivi + (suiviDansSemaines != null ? " (dans " + suiviDansSemaines
                        + " semaine(s))" : "") : null);
        notifications.envoyerSansAttendre();
        return suivi;
    }

    /**
     * Suivi à une date donnée : l'agenda du médecin est ouvert jusque-là si besoin, puis le premier créneau libre à
     * partir de cette date (sans chevaucher un autre rendez-vous du patient) est réservé tout de suite.
     */
    private Long programmerSuiviAPartirDu(Session s, LigneConsultation l, LocalDate cible) {
        LocalDate limite = cible.plusDays(FENETRE_SUIVI_J);
        agenda.ouvrirAgendaJusqua(s.profilId(), limite);
        List<RdvActif> actifs = rendezVous.actifsAVenir(l.dossierId(), maintenant());
        LocalDateTime des = cible.atStartOfDay().isAfter(maintenant()) ? cible.atStartOfDay() : maintenant().plusMinutes(1);
        for (CreneauLibre c : rendezVous.creneauxLibres(s.profilId(), des, limite.atStartOfDay())) {
            if (actifs.stream().noneMatch(r -> r.debut().isBefore(c.fin()) && r.fin().isAfter(c.debut()))) {
                return programmerSuivi(s, l, c.id());
            }
        }
        throw new RegleMetierException("Aucun créneau libre dans votre agenda dans les " + (FENETRE_SUIVI_J / 7)
                + " semaines qui suivent cette date : ajoutez des disponibilités, ou choisissez un créneau.");
    }

    /** Date et heure d'un rendez-vous de suivi qui vient d'être fixé (pour la donner au patient). */
    public LocalDateTime debutSuivi(long rdvId) {
        medecin(Permission.CONSULTATION_ECRIRE);
        return tx.executer(() -> rendezVous.vue(rdvId).orElseThrow().vue().debut());
    }

    /**
     * Suivis encore « à programmer » (demandés avant que le médecin ne fixe lui-même la date) : chacun est fixé sur le
     * premier créneau libre du médecin connecté à partir de la date prévue. @return nombre de suivis fixés
     */
    public int fixerSuivisEnAttente() {
        Session s = medecin(Permission.CONSULTATION_ECRIRE);
        int n = 0;
        for (var suivi : tx.executer(rendezVous::suivisAProgrammer)) {
            if (suivi.medecinId() != s.profilId()) {
                continue;
            }
            Long rdv = tx.executer(() -> {
                long consultationId = rendezVous.consultationDuSuivi(suivi.id());
                LigneConsultation l = depot.consultation(consultationId, false).orElseThrow();
                long id = programmerSuiviAPartirDu(s, l, suivi.aPartirDu());
                rendezVous.rattacherSuivi(l.dossierId(), s.profilId(), id, maintenant());
                return id;
            });
            audit.tracer("CLOTURE_CONSULTATION", "suivi_a_programmer", suivi.id(), ResultatAudit.SUCCES, "suivi fixé : rdv " + rdv);
            n++;
        }
        notifications.envoyerSansAttendre();
        return n;
    }

    private Long programmerSuivi(Session s, LigneConsultation l, long creneauId) {
        CreneauReservable c = rendezVous.creneauPourMiseAJour(creneauId)
                .filter(x -> x.medecinId() == s.profilId())
                .orElseThrow(() -> new RegleMetierException("Créneau de suivi introuvable dans votre agenda."));
        if (!"LIBRE".equals(c.statut()) || !c.debut().isAfter(maintenant())) {
            throw new RegleMetierException("Ce créneau n'est plus disponible. Choisissez-en un autre.");
        }
        List<RdvActif> actifs = rendezVous.actifsAVenir(l.dossierId(), maintenant());
        if (actifs.stream().anyMatch(r -> r.debut().isBefore(c.fin()) && r.fin().isAfter(c.debut()))) {
            throw new RegleMetierException("Le patient a déjà un rendez-vous à cette heure-là.");
        }
        if (!rendezVous.occuperCreneau(c.id())) {
            throw new RegleMetierException("Ce créneau vient d'être réservé. Choisissez-en un autre.");
        }
        String reference;
        do {
            StringBuilder b = new StringBuilder(8);
            for (int i = 0; i < 8; i++) {
                b.append(ALPHABET.charAt(aleatoire.nextInt(ALPHABET.length())));
            }
            reference = b.toString();
        } while (rendezVous.referenceExiste(reference));
        long rdv = rendezVous.creer(reference, l.dossierId(), c, Type.SUIVI, "MEDECIN", null, null, l.id(),
                s.compteId(), maintenant());
        prevenirSuivi(rdv);
        return rdv;
    }

    private void prevenirSuivi(long rdvId) {
        VueBrute vb = rendezVous.vue(rdvId).orElseThrow();
        var dest = rendezVous.destinataire(rdvId);
        var v = vb.vue();
        Gabarits.Contenu c = Gabarits.suiviRdv(new Gabarits.DetailsRdv(dest.prenom(), v.debut(), v.medecin(), v.specialite(),
                vb.specialiteSensible(), v.lieu(), v.localisation(), v.etablissement(), v.reference(),
                parametres.texte(ParametreService.MESSAGE_JOUR_J, "Présentez-vous 15 minutes avant l'heure.")));
        // Le patient est devant le médecin : pas d'appel ; un email garde une trace de la date
        notifications.prevenirPatient(dest.preference(), dest.email(), dest.telephone(), rdvId, c, null, "SUIVI:" + rdvId);
    }

    public void ajouterAddendum(long id, String texte) {
        Session s = medecin(Permission.CONSULTATION_ECRIRE);
        String t = Validation.nettoyer(texte);
        if (t == null || t.length() > 5000) {
            throw new RegleMetierException("Saisissez le texte de l'addendum (5000 caractères maximum).");
        }
        tx.executer(() -> {
            LigneConsultation l = depot.consultation(id, true).filter(x -> x.medecinId() == s.profilId())
                    .orElseThrow(() -> new AccesRefuseException("Seul l'auteur de la consultation peut la compléter."));
            if (!l.cloturee()) {
                throw new RegleMetierException("La consultation est encore modifiable : complétez-la directement.");
            }
            depot.ajouterAddendum(id, s.profilId(), t, maintenant());
        });
        audit.tracer("ADDENDUM", "consultation", id, ResultatAudit.SUCCES, null);
    }

    /** Créneaux libres du médecin connecté pour un suivi (sans délai minimal : c'est le médecin qui choisit). */
    public List<CreneauLibre> creneauxPourSuivi(int jours) {
        Session s = medecin(Permission.RDV_CREER_SUIVI);
        return tx.executer(() -> rendezVous.creneauxLibres(s.profilId(), maintenant().plusMinutes(1),
                maintenant().plusDays(jours)));
    }

    private LigneConsultation consultationModifiable(Session s, long id) {
        LigneConsultation l = depot.consultation(id, true).filter(x -> x.medecinId() == s.profilId())
                .orElseThrow(() -> new AccesRefuseException("Seul l'auteur de la consultation peut la modifier."));
        if (l.cloturee()) {
            throw new RegleMetierException("Cette consultation est clôturée : ajoutez un addendum pour la compléter.");
        }
        return l;
    }

    private static Saisie valider(Saisie s) {
        String motif = Validation.nettoyer(s.motif());
        if (motif == null) {
            throw new RegleMetierException("Le motif de la consultation est obligatoire.");
        }
        if (motif.length() > 255) {
            throw new RegleMetierException("Le motif ne doit pas dépasser 255 caractères.");
        }
        List<Prescription> lignes = s.prescriptions() == null ? List.of() : s.prescriptions().stream()
                .filter(p -> p.medicament() != null && !p.medicament().isBlank())
                .map(p -> {
                    if (p.posologie() == null || p.posologie().isBlank()) {
                        throw new RegleMetierException("Indiquez la posologie de « " + p.medicament().strip() + " ».");
                    }
                    return new Prescription(tronquer(p.medicament(), 150), tronquer(p.posologie(), 255),
                            tronquer(p.duree(), 60), tronquer(p.remarques(), 255));
                }).toList();
        return new Saisie(motif, texte(s.observations()), texte(s.diagnostic()), texte(s.traitement()),
                texte(s.conclusion()), texte(s.recommandations()), s.suiviNecessaire(), lignes);
    }

    private static String texte(String t) {
        if (t == null || t.isBlank()) {
            return null;
        }
        if (t.length() > TEXTE_MAX) {
            throw new RegleMetierException("Un des textes dépasse " + TEXTE_MAX + " caractères.");
        }
        return t.strip();
    }

    private static String tronquer(String t, int max) {
        if (t == null || t.isBlank()) {
            return null;
        }
        String s = t.strip();
        return s.length() > max ? s.substring(0, max) : s;
    }
}
