package sn.sunusante.notification;

import java.text.Normalizer;

/**
 * Transport d'un SMS (V2.6). Implémentations : {@link OrangeSmsSender} (API SMS d'Orange Sénégal),
 * {@link ConsoleSmsSender} (développement) et {@link #DESACTIVE} (par défaut : aucun SMS ne part).
 * Règles du conseil (ADR-V2-07) : texte GSM-7 sans accents, 160 caractères au plus, prénom seulement, jamais de
 * spécialité ni de contenu médical.
 */
public interface CanalSms {

    void envoyer(String numero, String texte) throws CanalEmail.EchecEnvoiException;

    /** Canal par défaut ({@code sms.mode=desactive}) : les patients ne peuvent pas activer les SMS. */
    CanalSms DESACTIVE = (numero, texte) -> {
        throw new CanalEmail.EchecEnvoiException("Canal SMS désactivé (sms.mode)", null, true);
    };

    /**
     * Texte envoyable en un seul SMS GSM-7 : sans accents (un seul caractère accentué ferait passer le message en
     * UCS-2, limité à 70 caractères), caractères non transmissibles retirés, 160 caractères au plus.
     */
    static String gsm7(String texte) {
        String s = Normalizer.normalize(texte, Normalizer.Form.NFD).replaceAll("\\p{M}", "")
                .replace("œ", "oe").replace("Œ", "OE").replace('’', '\'').replace('«', '"').replace('»', '"')
                .replace('—', '-').replace('–', '-').replace(' ', ' ').replace(' ', ' ');
        s = s.replaceAll("[^A-Za-z0-9 @$_!\"#%&'()*+,\\-./:;<=>?\\n]", "");
        return s.length() <= 160 ? s : s.substring(0, 157) + "...";
    }
}
