package sn.sunusante.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

/** Objets du parcours de réservation, vus par le patient. */
public final class RendezVous {

    private RendezVous() {
    }

    public enum Statut {
        CONFIRME("Confirmé"), ARRIVE("Arrivé"), EN_CONSULTATION("En consultation"), TERMINE("Terminé"),
        ANNULE_PATIENT("Annulé par vous"), ANNULE_MEDECIN("Annulé par l'hôpital"), REPORTE("Reporté"),
        A_REPROGRAMMER("À reprogrammer"), ABSENT("Absent");

        public final String libelle;

        Statut(String libelle) {
            this.libelle = libelle;
        }

        /** Statuts qui occupent un créneau (cf. CHECK ck_rdv_statut_creneau). */
        public static final Set<Statut> ACTIFS = Set.of(CONFIRME, ARRIVE, EN_CONSULTATION, TERMINE, ABSENT);
    }

    public enum Type { PREMIERE_CONSULTATION, SUIVI, CONTROLE }

    /** Spécialité proposée au patient, avec le nombre de médecins qui la pratiquent. */
    public record SpecialiteOffre(long id, String libelle, String description, String motsCles, int nombreMedecins) {
    }

    /** Médecin proposé au patient, avec sa prochaine disponibilité réservable. */
    public record MedecinOffre(long id, String nomComplet, String specialite, String presentation, String lieu,
                               LocalDateTime prochaineDisponibilite) {
    }

    /** Créneau réservable. */
    public record CreneauLibre(long id, LocalDateTime debut, LocalDateTime fin, String lieu) {
    }

    /** Nombre de créneaux réservables par jour (bandeau de dates). */
    public record JourDisponible(LocalDate date, int creneaux) {
    }

    /** Rendez-vous tel que le patient le voit : aucune donnée clinique. */
    public record Vue(long id, String reference, LocalDateTime debut, LocalDateTime fin, Statut statut, Type type,
                      long medecinId, String medecin, String specialite, String lieu, String localisation,
                      String etablissement, String motif, LocalDateTime prioritaireJusqua, boolean peutAnnuler) {

        public boolean aVenir(LocalDateTime maintenant) {
            return fin.isAfter(maintenant) && (statut == Statut.CONFIRME || statut == Statut.ARRIVE);
        }
    }
}
