package sn.sunusante.domain;

import sn.sunusante.domain.Enumerations.Role;
import sn.sunusante.domain.Enumerations.StatutCompte;

import java.time.LocalDateTime;

/** Compte de connexion. Ne contient ni état civil ni donnée médicale. */
public record Compte(
        long id,
        String email,
        String telephone,
        String motDePasseHash,
        Role role,
        StatutCompte statut,
        LocalDateTime emailVerifieLe,
        int tentativesEchouees,
        LocalDateTime verrouilleJusqua,
        LocalDateTime dernierLoginLe) {

    public boolean estVerrouille(LocalDateTime maintenant) {
        return verrouilleJusqua != null && verrouilleJusqua.isAfter(maintenant);
    }
}
