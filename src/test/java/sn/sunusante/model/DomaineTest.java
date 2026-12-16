package sn.sunusante.model;

import org.junit.jupiter.api.Test;
import sn.sunusante.util.ScriptSql;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DomaineTest {

    @Test
    void numeroDeDossierFormateAvecCleDeLuhn() {
        NumeroDossier n = NumeroDossier.depuisIdentifiant(123);
        assertEquals("SS-000123-0", n.valeur()); // 3→6, 2→2, 1→2 ... somme 10 → clé 0
        assertTrue(NumeroDossier.estValide("ss-000123-0 "));
        assertTrue(NumeroDossier.estValide(NumeroDossier.depuisIdentifiant(1_234_567).valeur()), "au-delà de 6 chiffres");
    }

    @Test
    void numeroDeDossierDetecteLesFautesDeFrappe() {
        for (long id = 1; id < 2000; id++) {
            String v = NumeroDossier.depuisIdentifiant(id).valeur();
            assertTrue(NumeroDossier.estValide(v));
            String corps = v.substring(3, 9);
            // Toute modification d'un seul chiffre est détectée
            for (int pos = 0; pos < corps.length(); pos++) {
                char[] c = corps.toCharArray();
                c[pos] = (char) ('0' + (c[pos] - '0' + 1) % 10);
                assertFalse(NumeroDossier.estValide("SS-" + new String(c) + v.substring(9)), v + " pos " + pos);
            }
        }
        assertThrows(IllegalArgumentException.class, () -> new NumeroDossier("SS-000123-1"));
        assertFalse(NumeroDossier.estValide("SS-12-3"));
        assertFalse(NumeroDossier.estValide(null));
    }

    @Test
    void telephoneSenegalaisNormalise() {
        assertEquals("+221771234567", Telephone.normaliser("77 123 45 67").orElseThrow());
        assertEquals("+221771234567", Telephone.normaliser("+221 77-123-45-67").orElseThrow());
        assertEquals("+221781234567", Telephone.normaliser("00221781234567").orElseThrow());
        assertEquals("+221339511234", Telephone.normaliser("33 951 12 34").orElseThrow());
        assertEquals("+221701234567", Telephone.normaliser("221701234567").orElseThrow());
        assertTrue(Telephone.normaliser("79 123 45 67").isEmpty(), "préfixe inexistant");
        assertTrue(Telephone.normaliser("77 123 45").isEmpty(), "trop court");
        assertTrue(Telephone.normaliser("+33 6 12 34 56 78").isEmpty(), "numéro étranger");
        assertEquals("+221 77 123 45 67", Telephone.formater("+221771234567"));
    }

    @Test
    void nomsNormalisesPourLesDoublons() {
        assertEquals(Noms.normaliser("N'Diaye"), Noms.normaliser("Ndiaye"));
        assertEquals(Noms.normaliser("N’DIAYE"), Noms.normaliser("ndiaye"));
        assertEquals("SEYDOUNOUROUTALL", Noms.normaliser("Seydou Nourou Tall"));
        assertEquals("AMINATAFAYE", Noms.normaliser("Aminata Fayé"));
        assertEquals("Mame Diarra", Noms.capitaliser("  mame   DIARRA "));
        assertEquals("Sow-Ba", Noms.capitaliser("sow-ba"));
    }

    @Test
    void scriptSqlGereCommentairesEtDelimiteur() {
        String script = """
                -- entête ; avec point-virgule
                CREATE TABLE a (id INT); -- fin
                DELIMITER $$
                CREATE TRIGGER t BEFORE INSERT ON a
                FOR EACH ROW
                BEGIN
                    SET NEW.id = 1;
                END$$
                DELIMITER ;
                INSERT INTO a VALUES (1);
                """;
        List<String> instr = ScriptSql.decouper(script);
        assertEquals(3, instr.size(), instr.toString());
        assertTrue(instr.get(1).contains("SET NEW.id = 1;"));
        assertTrue(instr.get(1).endsWith("END"));
    }
}
