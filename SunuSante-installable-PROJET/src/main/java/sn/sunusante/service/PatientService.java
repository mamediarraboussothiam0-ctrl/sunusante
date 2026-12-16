package sn.sunusante.service;

import sn.sunusante.db.TransactionManager;
import sn.sunusante.domain.Dossier;
import sn.sunusante.domain.Enumerations.CouvertureType;
import sn.sunusante.domain.Enumerations.OrigineDossier;
import sn.sunusante.domain.Enumerations.PrecisionNaissance;
import sn.sunusante.domain.Enumerations.PreferenceContact;
import sn.sunusante.domain.Enumerations.ResultatAudit;
import sn.sunusante.domain.Enumerations.Sexe;
import sn.sunusante.domain.Exceptions.IntrouvableException;
import sn.sunusante.domain.Exceptions.RegleMetierException;
import sn.sunusante.domain.Noms;
import sn.sunusante.domain.Patient;
import sn.sunusante.domain.Telephone;
import sn.sunusante.notification.Gabarits;
import sn.sunusante.notification.NotificationService;
import sn.sunusante.repository.DossierRepository;
import sn.sunusante.repository.PatientRepository;
import sn.sunusante.repository.PatientRepository.Trouve;
import sn.sunusante.security.ControleAcces;
import sn.sunusante.security.Permission;
import sn.sunusante.security.Session;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

/**
 * Dossiers patients à l'accueil (R-DOS-1 à R-DOS-4) : à sa première visite, le patient présente sa pièce d'identité
 * et l'agent crée son dossier ; ensuite l'agent le retrouve par nom, téléphone ou numéro de dossier.
 * Anti-doublon : avant de créer, l'agent voit les patients de même nom nés à la même date et confirme.
 */
public final class PatientService {

    public record Demande(String prenom, String nom, LocalDate dateNaissance, PrecisionNaissance precisionNaissance,
                          Sexe sexe, String telephone, String email, PreferenceContact preference, String commune,
                          String adresse, String nin, CouvertureType couverture, String couvertureOrganisme,
                          String contactUrgenceNom, String contactUrgenceTel, boolean identiteVerifiee) {
    }

    /** Ce que l'accueil voit d'un patient : identité, coordonnées, dossier. */
    public record Fiche(Patient patient, Dossier dossier) {
    }

    private final TransactionManager tx;
    private final PatientRepository patients;
    private final DossierRepository dossiers;
    private final NotificationService notifications;
    private final ControleAcces controle;
    private final AuditService audit;
    private final Clock horloge;

    public PatientService(TransactionManager tx, PatientRepository patients, DossierRepository dossiers,
                          NotificationService notifications, ControleAcces controle, AuditService audit, Clock horloge) {
        this.tx = tx;
        this.patients = patients;
        this.dossiers = dossiers;
        this.notifications = notifications;
        this.controle = controle;
        this.audit = audit;
        this.horloge = horloge;
    }

    public List<Trouve> rechercher(String saisie) {
        controle.exiger(Permission.DOSSIER_ADMIN_LIRE);
        return tx.executer(() -> patients.rechercher(saisie, 30));
    }

    public Fiche fiche(long patientId) {
        controle.exiger(Permission.DOSSIER_ADMIN_LIRE);
        return tx.executer(() -> {
            Patient p = patients.parId(patientId).orElseThrow(() -> new IntrouvableException("Patient introuvable."));
            return new Fiche(p, dossiers.parPatient(patientId).orElseThrow());
        });
    }

    /** Patients déjà enregistrés sous ce nom et cette date de naissance (affichés avant la création). */
    public List<Fiche> homonymes(String prenom, String nom, LocalDate naissance, PrecisionNaissance precision) {
        controle.exiger(Permission.PATIENT_GERER);
        if (naissance == null || Noms.normaliser(nom == null ? "" : nom).isEmpty() || Noms.normaliser(prenom == null ? "" : prenom).isEmpty()) {
            return List.of();
        }
        return tx.executer(() -> patients.homonymes(nom, prenom, naissance, precision == null ? PrecisionNaissance.JOUR : precision)
                .stream().map(p -> new Fiche(p, dossiers.parPatient(p.id()).orElseThrow())).toList());
    }

    /**
     * Crée le patient et son dossier. Dossier VALIDE si l'agent a vu la pièce d'identité, sinon PROVISOIRE.
     * @param malgreHomonymes l'agent a vu les homonymes et confirme qu'il s'agit d'une autre personne
     */
    public Fiche creer(Demande d, boolean malgreHomonymes) {
        Session s = controle.exiger(Permission.PATIENT_GERER);
        Demande n = valider(d);
        LocalDateTime maintenant = LocalDateTime.now(horloge);
        Fiche f = tx.executer(() -> {
            if (n.nin() != null && patients.ninExiste(n.nin())) {
                throw new RegleMetierException("Ce numéro de pièce d'identité est déjà enregistré : recherchez le patient.");
            }
            List<Patient> homonymes = patients.homonymes(n.nom(), n.prenom(), n.dateNaissance(), n.precisionNaissance());
            if (!homonymes.isEmpty() && !malgreHomonymes) {
                throw new RegleMetierException("Un patient du même nom, né à la même date, existe déjà. "
                        + "Vérifiez qu'il ne s'agit pas de la même personne avant de créer un nouveau dossier.");
            }
            long patientId = patients.creer(new Patient(0, n.nom(), n.prenom(), n.dateNaissance(), n.precisionNaissance(),
                    n.sexe(), n.telephone(), n.email(), n.preference(), n.adresse(), n.commune(), n.nin(),
                    n.contactUrgenceNom(), n.contactUrgenceTel(), null, n.couverture(), n.couvertureOrganisme(), null));
            Dossier dossier = dossiers.creer(patientId, OrigineDossier.ACCUEIL);
            if (n.identiteVerifiee()) {
                dossiers.validerIdentite(dossier.id(), s.compteId(), maintenant);
            }
            for (Patient h : homonymes) {
                // L'agent a confirmé qu'il s'agit d'une autre personne : l'administrateur garde la décision finale.
                dossiers.parPatient(h.id()).ifPresent(autre ->
                        dossiers.signalerDoublon(dossier.id(), autre.id(), "NOM+PRENOM+DATE_NAISSANCE"));
            }
            if (n.preference() == PreferenceContact.EMAIL) {
                notifications.emailer(null, null, n.email(), Gabarits.bienvenue(n.prenom(), dossier.numeroDossier()), null);
            }
            return new Fiche(patients.parId(patientId).orElseThrow(), dossiers.parId(dossier.id()).orElseThrow());
        });
        audit.tracer("CREATION_DOSSIER", "dossier_patient", f.dossier().id(), ResultatAudit.SUCCES,
                f.dossier().statut().name());
        notifications.envoyerSansAttendre();
        return f;
    }

    /** Nouveau téléphone, nouvelle adresse email, autre façon d'être prévenu. */
    public Fiche modifierContact(long patientId, String telephone, String email, PreferenceContact preference,
                                 String adresse, String commune) {
        controle.exiger(Permission.PATIENT_GERER);
        String tel = Telephone.normaliser(telephone).orElse(null);
        String mail = email == null || email.isBlank() ? null : email.strip().toLowerCase(Locale.ROOT);
        String com = Noms.capitaliser(Validation.nettoyer(commune));
        Validation v = new Validation().exiger("commune", com, "La commune").email("email", mail)
                .verifier(preference != null, "preference", "Indiquez comment prévenir le patient.")
                .verifier(preference != PreferenceContact.EMAIL || mail != null, "email",
                        "Une adresse email est nécessaire pour prévenir le patient par email.");
        if (tel == null) {
            v.erreur("telephone", "Numéro sénégalais invalide (exemple : 77 123 45 67).");
        }
        v.lever();
        tx.executer(() -> {
            patients.parId(patientId).orElseThrow(() -> new IntrouvableException("Patient introuvable."));
            patients.modifierContact(patientId, tel, mail, preference, Validation.nettoyer(adresse), com);
        });
        audit.tracer("MODIFICATION_CONTACT", "patient", patientId, ResultatAudit.SUCCES, preference.name());
        return fiche(patientId);
    }

    /** Le patient présente sa pièce d'identité : son dossier provisoire devient validé. */
    public void validerIdentite(long patientId) {
        Session s = controle.exiger(Permission.IDENTITE_VERIFIER);
        long dossierId = tx.executer(() -> {
            Dossier d = dossiers.parPatient(patientId).orElseThrow(() -> new IntrouvableException("Patient introuvable."));
            if (!dossiers.validerIdentite(d.id(), s.compteId(), LocalDateTime.now(horloge))) {
                throw new RegleMetierException("Ce dossier est déjà validé.");
            }
            return d.id();
        });
        audit.tracer("VALIDATION_IDENTITE", "dossier_patient", dossierId, ResultatAudit.SUCCES, "accueil");
    }

    private Demande valider(Demande d) {
        String prenom = Noms.capitaliser(Validation.nettoyer(d.prenom()));
        String nom = Noms.capitaliser(Validation.nettoyer(d.nom()));
        String email = d.email() == null || d.email().isBlank() ? null : d.email().strip().toLowerCase(Locale.ROOT);
        String telephone = Telephone.normaliser(d.telephone()).orElse(null);
        String commune = Noms.capitaliser(Validation.nettoyer(d.commune()));
        String nin = Validation.nettoyer(d.nin());
        String urgenceTel = d.contactUrgenceTel() == null || d.contactUrgenceTel().isBlank() ? null
                : Telephone.normaliser(d.contactUrgenceTel()).orElse("");
        LocalDate aujourdhui = LocalDate.now(horloge);

        Validation v = new Validation()
                .exiger("prenom", prenom, "Le prénom").nomPropre("prenom", prenom, "Le prénom")
                .exiger("nom", nom, "Le nom").nomPropre("nom", nom, "Le nom")
                .email("email", email)
                .exiger("commune", commune, "La commune").longueurMax("commune", commune, 80, "La commune")
                .longueurMax("adresse", d.adresse(), 255, "L'adresse")
                .verifier(d.sexe() != null, "sexe", "Veuillez indiquer le sexe.")
                .verifier(d.preference() != null, "preference", "Indiquez comment prévenir le patient.")
                .verifier(d.preference() != PreferenceContact.EMAIL || email != null, "email",
                        "Une adresse email est nécessaire pour prévenir le patient par email.")
                .verifier(!"".equals(urgenceTel), "contactUrgenceTel", "Numéro de la personne à prévenir invalide.");
        if (d.telephone() == null || d.telephone().isBlank()) {
            v.erreur("telephone", "Le téléphone est obligatoire (celui d'un proche si le patient n'en a pas).");
        } else if (telephone == null) {
            v.erreur("telephone", "Numéro sénégalais invalide (exemple : 77 123 45 67).");
        }
        if (d.dateNaissance() == null) {
            v.erreur("dateNaissance", "La date de naissance est obligatoire.");
        } else if (d.dateNaissance().isAfter(aujourdhui) || d.dateNaissance().isBefore(aujourdhui.minusYears(120))) {
            v.erreur("dateNaissance", "La date de naissance n'est pas plausible.");
        }
        if (nin != null && !nin.matches("[0-9A-Za-z]{8,20}")) {
            v.erreur("nin", "Le numéro de la pièce d'identité est invalide.");
        }
        v.lever();

        PrecisionNaissance precision = d.precisionNaissance() == null ? PrecisionNaissance.JOUR : d.precisionNaissance();
        LocalDate naissance = precision == PrecisionNaissance.ANNEE ? d.dateNaissance().withDayOfYear(1) : d.dateNaissance();
        return new Demande(prenom, nom, naissance, precision, d.sexe(), telephone, email, d.preference(), commune,
                Validation.nettoyer(d.adresse()), nin, d.couverture() == null ? CouvertureType.AUCUNE : d.couverture(),
                Validation.nettoyer(d.couvertureOrganisme()), Noms.capitaliser(Validation.nettoyer(d.contactUrgenceNom())),
                urgenceTel, d.identiteVerifiee());
    }
}
