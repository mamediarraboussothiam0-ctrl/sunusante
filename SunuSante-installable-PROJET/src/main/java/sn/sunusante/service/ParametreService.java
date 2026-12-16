package sn.sunusante.service;

import sn.sunusante.db.TransactionManager;
import sn.sunusante.repository.ParametreRepository;

import java.util.Map;

/** Paramètres métier modifiables par l'administrateur (table {@code parametre}), mis en cache. */
public final class ParametreService {

    public static final String DELAI_MIN_RESERVATION_H = "rdv.delai_min_reservation_heures";
    public static final String HORIZON_RESERVATION_J = "rdv.horizon_reservation_jours";
    public static final String MAX_RDV_ACTIFS = "rdv.max_actifs_par_patient";
    public static final String MAX_RDV_ACTIFS_COMPTE = "rdv.max_actifs_par_compte";
    public static final String SMS_MAX_JOUR = "sms.max_par_jour";
    public static final String HORIZON_GENERATION_J = "agenda.horizon_generation_jours";
    public static final String RAPPEL_1_H = "rappel.premier_heures";
    public static final String RAPPEL_2_H = "rappel.second_heures";
    public static final String MAX_TENTATIVES = "securite.max_tentatives";
    public static final String VERROUILLAGE_MIN = "securite.verrouillage_minutes";
    public static final String INACTIVITE_MIN = "securite.inactivite_minutes";
    public static final String VALIDITE_CODE_MIN = "code.validite_minutes";
    public static final String MESSAGE_JOUR_J = "message.jour_j";

    private final TransactionManager tx;
    private final ParametreRepository depot;
    private volatile Map<String, String> cache;

    public ParametreService(TransactionManager tx, ParametreRepository depot) {
        this.tx = tx;
        this.depot = depot;
    }

    public int entier(String cle, int defaut) {
        String v = valeurs().get(cle);
        try {
            return v == null ? defaut : Integer.parseInt(v.strip());
        } catch (NumberFormatException e) {
            return defaut;
        }
    }

    public String texte(String cle, String defaut) {
        return valeurs().getOrDefault(cle, defaut);
    }

    public void recharger() {
        cache = null;
    }

    private Map<String, String> valeurs() {
        Map<String, String> c = cache;
        if (c == null) {
            c = tx.executer(depot::tous);
            cache = c;
        }
        return c;
    }
}
