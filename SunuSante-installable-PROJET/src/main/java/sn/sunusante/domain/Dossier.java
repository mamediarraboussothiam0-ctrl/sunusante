package sn.sunusante.domain;

import sn.sunusante.domain.Enumerations.OrigineDossier;
import sn.sunusante.domain.Enumerations.StatutDossier;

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
