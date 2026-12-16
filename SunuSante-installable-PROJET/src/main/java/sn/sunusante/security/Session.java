package sn.sunusante.security;

import sn.sunusante.domain.Enumerations.Role;

import java.time.Instant;
import java.util.Set;

/**
 * Utilisateur connecté. {@code profilId} désigne le patient, le médecin ou l'administrateur
 * correspondant au compte, selon le rôle.
 */
public record Session(
        long compteId,
        String email,
        Role role,
        long profilId,
        String nomAffiche,
        Set<Permission> permissions,
        Instant ouverteLe) {

    public boolean peut(Permission p) {
        return permissions.contains(p);
    }
}
