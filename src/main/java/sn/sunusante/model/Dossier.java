package sn.sunusante.model;

import sn.sunusante.model.Enumerations.OrigineDossier;
import sn.sunusante.model.Enumerations.StatutDossier;

import java.time.LocalDateTime;

/** Dossier patient : numéro unique et immuable, statut de vérification d'identité. */
public record Dossier(
        long id,
        String numeroDossier,
        long patientId,
        StatutDossier statut,
        OrigineDossier origine,
        LocalDateTime identiteVerifieeLe,
        LocalDateTime creeLe) {

    public boolean identiteVerifiee() {
        return statut == StatutDossier.VALIDE;
    }
}
