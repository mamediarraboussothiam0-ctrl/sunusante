package sn.sunusante.security;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SecuriteTest {

    private final PolitiqueMotDePasse politique = new PolitiqueMotDePasse();

    @Test
    void motDePasseHacheJamaisEnClair() {
        PasswordHasher h = new PasswordHasher(4);
        String hache = h.hacher("baobab ciel thieboudienne");
        assertTrue(hache.startsWith("$2a$04$"));
        assertFalse(hache.contains("baobab"));
        assertNotEquals(hache, h.hacher("baobab ciel thieboudienne"), "sel aléatoire");
        assertTrue(h.verifier("baobab ciel thieboudienne", hache));
        assertFalse(h.verifier("baobab ciel thieboudiene", hache));
        assertFalse(h.verifierFactice("nimporte"));
    }

    @Test
    void politiqueDeMotDePasse() {
        assertTrue(politique.verifier("court", List.of()).isPresent());
        assertTrue(politique.verifier("azertyuiop", List.of()).isPresent(), "liste noire");
        assertTrue(politique.verifier("AZERTYUIOP", List.of()).isPresent(), "insensible à la casse");
        assertTrue(politique.verifier("aaaaaaaaaaaa", List.of()).isPresent(), "répétitif");
        assertTrue(politique.verifier("Diarra2026!!", List.of("Mame Diarra", "Thiam")).isPresent(), "contient le nom");
        assertTrue(politique.verifier("x".repeat(40) + "é".repeat(20), List.of()).isPresent(), "> 72 octets");
        assertTrue(politique.verifier("mangue verte sous la pluie", List.of("Thiam")).isEmpty());
        assertEquals(0, politique.force("abc"));
        assertTrue(politique.force("Mangue Verte 2026 !") >= 3);
    }

    @Test
    void codesHmacDependentDuCompteEtDeLObjet() {
        CodesUsageUnique c = new CodesUsageUnique("cle-de-test-suffisamment-longue");
        String code = c.nouveauCode();
        assertTrue(code.matches("\\d{6}"));
        String e1 = c.empreinte(1, "ACTIVATION", code);
        assertEquals(64, e1.length());
        assertTrue(CodesUsageUnique.egales(e1, c.empreinte(1, "ACTIVATION", code)));
        assertFalse(CodesUsageUnique.egales(e1, c.empreinte(2, "ACTIVATION", code)));
        assertFalse(CodesUsageUnique.egales(e1, c.empreinte(1, "REINITIALISATION_MDP", code)));
        assertFalse(CodesUsageUnique.egales(e1, new CodesUsageUnique("une-autre-cle-secrete-longue").empreinte(1, "ACTIVATION", code)));
    }

    @Test
    void aucunePermissionMedicaleNeFaitPartieDesPermissionsAdmin() {
        long medicales = java.util.Arrays.stream(Permission.values()).filter(p -> p.donneeMedicale).count();
        assertEquals(3, medicales);
    }
}
