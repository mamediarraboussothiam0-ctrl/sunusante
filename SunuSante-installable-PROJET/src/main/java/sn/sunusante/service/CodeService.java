package sn.sunusante.service;

import sn.sunusante.domain.Enumerations.ObjetCode;
import sn.sunusante.domain.Exceptions.RegleMetierException;
import sn.sunusante.repository.CodeVerificationRepository;
import sn.sunusante.repository.CodeVerificationRepository.CodeActif;
import sn.sunusante.security.CodesUsageUnique;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Codes à usage unique (activation, réinitialisation). Règles : 6 chiffres, validité paramétrable (15 min),
 * 5 essais par code, 3 codes par heure et par objet, un nouveau code invalide les précédents.
 * À appeler à l'intérieur d'une transaction.
 */
public final class CodeService {

    public static final int ESSAIS_MAX = 5;
    public static final int CODES_PAR_HEURE = 3;

    private final CodeVerificationRepository depot;
    private final CodesUsageUnique codes;
    private final ParametreService parametres;
    private final Clock horloge;

    public CodeService(CodeVerificationRepository depot, CodesUsageUnique codes, ParametreService parametres, Clock horloge) {
        this.depot = depot;
        this.codes = codes;
        this.parametres = parametres;
        this.horloge = horloge;
    }

    public int validiteMinutes() {
        return parametres.entier(ParametreService.VALIDITE_CODE_MIN, 15);
    }

    /** @return le code en clair, à placer uniquement dans le message destiné au titulaire. */
    public String emettre(long compteId, ObjetCode objet) {
        LocalDateTime maintenant = LocalDateTime.now(horloge);
        if (depot.nombreDepuis(compteId, objet, maintenant.minusHours(1)) >= CODES_PAR_HEURE) {
            throw new RegleMetierException("Trop de codes ont été demandés. Réessayez dans une heure.");
        }
        depot.invaliderPrecedents(compteId, objet, maintenant);
        String code = codes.nouveauCode();
        depot.creer(compteId, objet, codes.empreinte(compteId, objet.name(), code), maintenant,
                maintenant.plusMinutes(validiteMinutes()));
        return code;
    }

    /** Vérifie et consomme le code. Faux si absent, expiré, épuisé ou incorrect. */
    public boolean consommer(long compteId, ObjetCode objet, String saisie) {
        String code = saisie == null ? "" : saisie.replaceAll("\\s", "");
        Optional<CodeActif> actif = depot.dernierActif(compteId, objet);
        if (actif.isEmpty()) {
            return false;
        }
        CodeActif c = actif.get();
        LocalDateTime maintenant = LocalDateTime.now(horloge);
        if (c.expireLe().isBefore(maintenant) || c.tentatives() >= ESSAIS_MAX) {
            return false;
        }
        depot.incrementerTentatives(c.id());
        if (!CodesUsageUnique.egales(c.codeHmac(), codes.empreinte(compteId, objet.name(), code))) {
            return false;
        }
        depot.marquerUtilise(c.id(), maintenant);
        return true;
    }
}
