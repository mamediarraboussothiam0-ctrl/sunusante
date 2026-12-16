package sn.sunusante.model;

import sn.sunusante.model.Enumerations.CouvertureType;
import sn.sunusante.model.Enumerations.PreferenceContact;
import sn.sunusante.model.Enumerations.PrecisionNaissance;
import sn.sunusante.model.Enumerations.Sexe;

import java.time.LocalDate;
import java.time.Period;

/** La personne (identité administrative), enregistrée par l'accueil. Distincte de son dossier. */
public record Patient(
        long id,
        String nom,
        String prenom,
        LocalDate dateNaissance,
        PrecisionNaissance precisionNaissance,
        Sexe sexe,
        String telephone,
        String email,
        PreferenceContact preferenceContact,
        String adresse,
        String commune,
        String nin,
        String contactUrgenceNom,
        String contactUrgenceTel,
        String contactUrgenceLien,
        CouvertureType couvertureType,
        String couvertureOrganisme,
        String couvertureNumero) {

    public String nomComplet() {
        return prenom + " " + nom;
    }

    public int age(LocalDate aujourdhui) {
        return Period.between(dateNaissance, aujourdhui).getYears();
    }
}
