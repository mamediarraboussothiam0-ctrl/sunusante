package sn.sunusante.domain;

import java.time.LocalDateTime;
import java.util.List;

/** Contexte « Consultation » et contenu médical du dossier. Jamais lu par le rôle ADMIN. */
public final class Medical {

    private Medical() {
    }

    public enum Severite {
        LEGERE("Légère"), MODEREE("Modérée"), SEVERE("Sévère");

        public final String libelle;

        Severite(String libelle) {
            this.libelle = libelle;
        }

        @Override
        public String toString() {
            return libelle;
        }
    }

    public enum TypeAntecedent {
        MEDICAL("Médical"), CHIRURGICAL("Chirurgical"), FAMILIAL("Familial"), GYNECO_OBSTETRICAL("Gynéco-obstétrical"),
        MODE_DE_VIE("Mode de vie");

        public final String libelle;

        TypeAntecedent(String libelle) {
            this.libelle = libelle;
        }

        @Override
        public String toString() {
            return libelle;
        }
    }

    public record Allergie(long id, String substance, String reaction, Severite severite) {
    }

    public record Antecedent(long id, TypeAntecedent type, String libelle, String details, Integer annee) {
    }

    public record Prescription(String medicament, String posologie, String duree, String remarques) {
    }

    /** Ligne de la journée du médecin. */
    public record PatientDuJour(long rendezVousId, String reference, LocalDateTime debut, LocalDateTime fin,
                                RendezVous.Statut statut, RendezVous.Type type, long dossierId, String patient,
                                String numeroDossier, boolean identiteVerifiee, String motif, Long consultationId,
                                String statutConsultation) {
    }

    /** Consultation d'un historique (résumé). */
    public record ConsultationResume(long id, LocalDateTime debut, String medecin, String specialite, String motif,
                                     String diagnostic, String recommandations, boolean cloturee) {
    }

    /** Ce que le médecin saisit. */
    public record Saisie(String motif, String observations, String diagnostic, String traitement, String conclusion,
                         String recommandations, boolean suiviNecessaire, List<Prescription> prescriptions) {
    }

    public record Addendum(LocalDateTime date, String medecin, String texte) {
    }

    /** Consultation complète (vue médecin). */
    public record Consultation(long id, Long rendezVousId, long dossierId, long medecinId, String medecin,
                               LocalDateTime debut, LocalDateTime fin, boolean cloturee, Saisie saisie,
                               List<Addendum> addenda, LocalDateTime brouillonMajLe, boolean modifiable) {
    }

    /** Dossier médical tel que le voit un médecin autorisé. */
    public record DossierMedical(Patient patient, Dossier dossier, List<Allergie> allergies,
                                 List<Antecedent> antecedents, List<ConsultationResume> consultations) {
    }

    /** Patient suivi par un médecin (liste « Mes patients »). */
    public record PatientSuivi(long dossierId, String numeroDossier, String nom, LocalDateTime dernierRendezVous,
                               LocalDateTime prochainRendezVous) {
    }
}
