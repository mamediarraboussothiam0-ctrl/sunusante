package sn.sunusante.domain;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/** Objets du contexte « Agenda » : plage (la règle), créneau (l'instance), indisponibilité (l'exception). */
public final class Agenda {

    private Agenda() {
    }

    public enum StatutCreneau { LIBRE, RESERVE, BLOQUE, SUPPRIME }

    public enum TypeIndisponibilite {
        CONGE("Congé"), MISSION("Mission"), FORMATION("Formation"), MALADIE("Maladie"), URGENCE("Urgence"), AUTRE("Autre");

        public final String libelle;

        TypeIndisponibilite(String libelle) {
            this.libelle = libelle;
        }

        @Override
        public String toString() {
            return libelle;
        }
    }

    /** Lieu de consultation (service d'un établissement). */
    public record Lieu(long id, String service, String localisation, String etablissement) {
        @Override
        public String toString() {
            return service + " — " + etablissement;
        }
    }

    /** « Le lundi de 08h00 à 12h00, créneaux de 30 min, au service X, à partir du … ». */
    public record Plage(long id, long medecinId, Lieu lieu, DayOfWeek jour, LocalTime debut, LocalTime fin,
                        int dureeMinutes, LocalDate valideDu, LocalDate valideAu, boolean active) {

        public boolean couvre(LocalDate date) {
            return active && date.getDayOfWeek() == jour && !date.isBefore(valideDu)
                    && (valideAu == null || !date.isAfter(valideAu));
        }

        /** Créneaux de cette plage pour une date : seuls ceux qui tiennent ENTIÈREMENT dans la plage (R-DIS-2). */
        public List<Intervalle> decouper(LocalDate date) {
            return Agenda.decouper(date, debut, fin, dureeMinutes);
        }

        public int nombreParJour() {
            return decouper(LocalDate.of(2026, 1, 5)).size();
        }
    }

    public record Intervalle(LocalDateTime debut, LocalDateTime fin) {
        public boolean chevauche(LocalDateTime autreDebut, LocalDateTime autreFin) {
            return debut.isBefore(autreFin) && fin.isAfter(autreDebut);
        }
    }

    public static List<Intervalle> decouper(LocalDate date, LocalTime debut, LocalTime fin, int dureeMinutes) {
        List<Intervalle> resultat = new ArrayList<>();
        LocalDateTime courant = date.atTime(debut);
        LocalDateTime limite = date.atTime(fin);
        while (!courant.plusMinutes(dureeMinutes).isAfter(limite)) {
            resultat.add(new Intervalle(courant, courant.plusMinutes(dureeMinutes)));
            courant = courant.plusMinutes(dureeMinutes);
        }
        return resultat;
    }

    public record Indisponibilite(long id, long medecinId, LocalDateTime debut, LocalDateTime fin,
                                  TypeIndisponibilite type, String motif, LocalDateTime annuleeLe) {
    }

    /** Une case de l'agenda du médecin : le créneau et, s'il est occupé, le rendez-vous. */
    public record CaseAgenda(long creneauId, LocalDateTime debut, LocalDateTime fin, StatutCreneau statut,
                             String lieu, String motifBlocage, boolean exceptionnel,
                             Long rendezVousId, String patient, String numeroDossier, String statutRendezVous) {
    }
}
