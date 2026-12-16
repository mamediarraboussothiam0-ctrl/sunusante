package sn.sunusante.notification;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Textes des notifications (emails, SMS, motifs d'appel). Règle R-NOT-3 : AUCUN contenu clinique (motif, diagnostic,
 * traitement) ne figure jamais dans un email ou un SMS, canaux non confidentiels. Pour une spécialité sensible,
 * ni le médecin ni la spécialité n'apparaissent.
 */
public final class Gabarits {

    public record Contenu(String type, String sujet, String corps) {
    }

    private static final String SIGNATURE = """

            —
            SunuSanté · Hôpital
            Cet email est automatique, merci de ne pas y répondre. Pour toute question, appelez l'accueil.
            """;
    private static final DateTimeFormatter DATE_HEURE = DateTimeFormatter.ofPattern("EEEE d MMMM yyyy 'à' HH'h'mm", Locale.FRENCH);
    private static final DateTimeFormatter SMS_JOUR = DateTimeFormatter.ofPattern("dd/MM");
    private static final DateTimeFormatter SMS_HEURE = DateTimeFormatter.ofPattern("HH'h'mm");

    private Gabarits() {
    }

    // --- Personnel -----------------------------------------------------------------------------------

    public static Contenu codeReinitialisation(String code, int validiteMinutes) {
        return new Contenu("CODE_REINITIALISATION", "Votre code SunuSanté pour choisir un mot de passe", """
                Bonjour,

                Voici votre code pour choisir votre mot de passe :

                    %s

                Il est valable %d minutes. Si vous n'avez rien demandé, ignorez cet email :
                votre mot de passe actuel reste valable.
                """.formatted(code, validiteMinutes) + SIGNATURE);
    }

    /** Compte créé par l'administrateur : le titulaire choisit lui-même son mot de passe (l'admin ne le connaît jamais). */
    public static Contenu compteCree(String nomAffiche, String email) {
        return new Contenu("COMPTE_CREE", "Votre accès à SunuSanté", """
                Bonjour %s,

                Un compte SunuSanté vient d'être créé pour vous par l'administration de l'hôpital.

                Pour l'activer et choisir votre mot de passe :
                  1. ouvrez SunuSanté ;
                  2. cliquez sur « Mot de passe oublié ? » ;
                  3. saisissez votre adresse : %s ;
                  4. entrez le code reçu par email et choisissez votre mot de passe.

                Personne d'autre que vous ne connaîtra ce mot de passe, pas même l'administrateur.
                """.formatted(nomAffiche, email) + SIGNATURE);
    }

    // --- Patients : emails ---------------------------------------------------------------------------

    /** Dossier créé à l'accueil (préférence email) : le patient garde son numéro de dossier. */
    public static Contenu bienvenue(String prenom, String numeroDossier) {
        return new Contenu("BIENVENUE", "Votre dossier à l'hôpital — numéro " + numeroDossier, """
                Bonjour %s,

                Votre dossier patient a été créé à l'accueil de l'hôpital.

                    Numéro de dossier : %s

                Notez-le sur votre carnet de santé et donnez-le à l'accueil à chaque visite.
                Vous recevrez à cette adresse la confirmation et le rappel de vos rendez-vous.
                """.formatted(prenom, numeroDossier) + SIGNATURE);
    }

    /** Détails d'un rendez-vous pour les emails. Spécialité sensible : seul l'établissement apparaît. */
    public record DetailsRdv(String prenom, LocalDateTime debut, String medecin, String specialite, boolean sensible,
                             String service, String localisation, String etablissement, String reference,
                             String consigneJourJ) {

        String bloc() {
            StringBuilder b = new StringBuilder();
            b.append("    Date       : ").append(DATE_HEURE.format(debut)).append('\n');
            if (sensible) {
                b.append("    Objet      : consultation spécialisée\n");
                b.append("    Lieu       : ").append(etablissement).append(" (présentez-vous à l'accueil)\n");
            } else {
                b.append("    Médecin    : ").append(medecin).append('\n');
                b.append("    Spécialité : ").append(specialite).append('\n');
                b.append("    Lieu       : ").append(service).append(", ").append(etablissement).append('\n');
                if (localisation != null && !localisation.isBlank()) {
                    b.append("                 ").append(localisation).append('\n');
                }
            }
            b.append("    Référence  : ").append(reference).append('\n');
            return b.toString();
        }
    }

    public static Contenu confirmationRdv(DetailsRdv d) {
        return new Contenu("CONFIRMATION_RDV", "Rendez-vous confirmé — " + DATE_HEURE.format(d.debut()), """
                Bonjour %s,

                Votre rendez-vous est confirmé :

                %s
                %s

                Un rappel vous sera envoyé la veille. Si vous ne pouvez pas venir, appelez l'accueil
                pour libérer la place pour un autre patient.
                """.formatted(d.prenom(), d.bloc(), d.consigneJourJ()) + SIGNATURE);
    }

    /** Rappel avant le rendez-vous ({@code numero} 1 = la veille, 2 = le jour même). */
    public static Contenu rappelRdv(DetailsRdv d, int numero, LocalDate aujourdhui) {
        String quand = quand(d.debut(), aujourdhui);
        String heure = SMS_HEURE.format(d.debut());
        return new Contenu("RAPPEL_" + numero, "Rappel : rendez-vous " + quand + " à " + heure, """
                Bonjour %s,

                Nous vous rappelons votre rendez-vous %s à %s :

                %s
                %s

                Vous ne pouvez pas venir ? Appelez l'accueil : la place pourra être donnée
                à un autre patient qui attend.
                """.formatted(d.prenom(), quand, heure, d.bloc(), d.consigneJourJ()) + SIGNATURE);
    }

    public static Contenu suiviRdv(DetailsRdv d) {
        return new Contenu("SUIVI_RDV", "Rendez-vous de suivi programmé — " + DATE_HEURE.format(d.debut()), """
                Bonjour %s,

                À l'issue de votre consultation, votre médecin a programmé un rendez-vous de suivi :

                %s
                %s

                Si la date ne vous convient pas, appelez l'accueil pour la changer.
                """.formatted(d.prenom(), d.bloc(), d.consigneJourJ()) + SIGNATURE);
    }

    public static Contenu reportRdv(DetailsRdv d) {
        return new Contenu("REPORT_RDV", "Rendez-vous déplacé au " + DATE_HEURE.format(d.debut()), """
                Bonjour %s,

                Votre rendez-vous a été déplacé. Nouvelle date :

                %s
                %s
                """.formatted(d.prenom(), d.bloc(), d.consigneJourJ()) + SIGNATURE);
    }

    public static Contenu annulationRdv(DetailsRdv d) {
        return new Contenu("ANNULATION_RDV", "Rendez-vous annulé", """
                Bonjour %s,

                Nous confirmons l'annulation de votre rendez-vous :

                %s
                Pour reprendre rendez-vous, appelez ou passez à l'accueil de l'hôpital.
                """.formatted(d.prenom(), d.bloc()) + SIGNATURE);
    }

    /** Rendez-vous annulé par une indisponibilité du médecin. */
    public static Contenu rdvAReprogrammer(String prenom, LocalDateTime debut, String medecin, String specialite,
                                           boolean sensible, String lieu) {
        String quoi = sensible ? "votre consultation spécialisée"
                : "votre consultation de " + specialite.toLowerCase(Locale.FRENCH) + " avec " + medecin + " (" + lieu + ")";
        return new Contenu("RDV_A_REPROGRAMMER", "Votre rendez-vous doit être reprogrammé", """
                Bonjour %s,

                Le médecin ne pourra malheureusement pas assurer %s
                prévue le %s.

                Ne vous déplacez pas à cette date. Appelez l'accueil pour choisir un nouveau créneau :
                vous êtes prioritaire pendant 14 jours.

                Nous vous prions de nous excuser pour ce désagrément.
                """.formatted(prenom, quoi, DATE_HEURE.format(debut)) + SIGNATURE);
    }

    // --- Patients : SMS (160 caractères GSM-7 après conversion : ni médecin, ni spécialité) --------

    public static String smsConfirmation(LocalDateTime debut, String etablissement, String reference) {
        return "SunuSante : RDV confirme le " + SMS_JOUR.format(debut) + " a " + SMS_HEURE.format(debut) + ", "
                + etablissement + ". Ref " + reference + ". Empeche ? Appelez l'accueil.";
    }

    public static String smsRappel(LocalDateTime debut, String etablissement, String reference, LocalDate aujourdhui) {
        return "SunuSante : RDV " + quand(debut, aujourdhui) + " a " + SMS_HEURE.format(debut) + ", " + etablissement
                + ". Ref " + reference + ". Empeche ? Appelez l'accueil pour liberer la place.";
    }

    public static String smsAnnulation(LocalDateTime debut) {
        return "SunuSante : votre RDV du " + SMS_JOUR.format(debut) + " a " + SMS_HEURE.format(debut)
                + " est annule. Pour un nouveau RDV, appelez l'accueil.";
    }

    public static String smsAReprogrammer(LocalDateTime debut) {
        return "SunuSante : le RDV du " + SMS_JOUR.format(debut) + " a " + SMS_HEURE.format(debut)
                + " est annule par l'hopital. Ne vous deplacez pas. Appelez l'accueil : vous etes prioritaire.";
    }

    private static String quand(LocalDateTime debut, LocalDate aujourdhui) {
        return debut.toLocalDate().equals(aujourdhui) ? "aujourd'hui"
                : debut.toLocalDate().equals(aujourdhui.plusDays(1)) ? "demain"
                : "le " + DateTimeFormatter.ofPattern("EEEE d MMMM", Locale.FRENCH).format(debut);
    }
}
