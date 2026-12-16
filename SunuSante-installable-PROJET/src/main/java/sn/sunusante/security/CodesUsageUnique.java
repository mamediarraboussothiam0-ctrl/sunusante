package sn.sunusante.security;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.HexFormat;

/**
 * Génère des codes à 6 chiffres et calcule leur empreinte HMAC-SHA256 avec une clé serveur
 * ({@code securite.cle_hmac}, hors base de données) : une copie volée de la table ne permet pas
 * de retrouver les codes par force brute hors ligne.
 */
public final class CodesUsageUnique {

    private final SecureRandom aleatoire = new SecureRandom();
    private final byte[] cle;

    public CodesUsageUnique(String cleSecrete) {
        if (cleSecrete == null || cleSecrete.length() < 16) {
            throw new IllegalStateException("securite.cle_hmac absente ou trop courte (exécuter database/installer-base.ps1)");
        }
        this.cle = cleSecrete.getBytes(StandardCharsets.UTF_8);
    }

    public String nouveauCode() {
        return String.format("%06d", aleatoire.nextInt(1_000_000));
    }

    public String empreinte(long compteId, String objet, String code) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(cle, "HmacSHA256"));
            byte[] h = mac.doFinal((compteId + ":" + objet + ":" + code).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(h);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Comparaison en temps constant. */
    public static boolean egales(String a, String b) {
        if (a == null || b == null) {
            return false;
        }
        return MessageDigest.isEqual(a.getBytes(StandardCharsets.US_ASCII), b.getBytes(StandardCharsets.US_ASCII));
    }
}
