package sn.sunusante.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import sn.sunusante.Contexte;
import sn.sunusante.domain.Enumerations.CouvertureType;
import sn.sunusante.domain.Enumerations.PrecisionNaissance;
import sn.sunusante.domain.Enumerations.PreferenceContact;
import sn.sunusante.domain.Enumerations.Sexe;
import sn.sunusante.domain.Enumerations.StatutDossier;
import sn.sunusante.domain.Exceptions.AccesRefuseException;
import sn.sunusante.domain.Exceptions.RegleMetierException;
import sn.sunusante.domain.Exceptions.ValidationException;
import sn.sunusante.domain.NumeroDossier;
import sn.sunusante.notification.ConsoleEmailSender;
import sn.sunusante.notification.NotificationWorker;
import sn.sunusante.repository.PatientRepository.Trouve;
import sn.sunusante.service.PatientService.Demande;
import sn.sunusante.service.PatientService.Fiche;
import sn.sunusante.support.BaseDeTest;
import sn.sunusante.support.HorlogeTest;
import sn.sunusante.support.JeuDeDonnees;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Dossiers créés à l'accueil lors de la première visite. Horloge : lundi 5 octobre 2026, 09h00. */
class PatientServiceTest {

    private HorlogeTest horloge;
    private ConsoleEmailSender boite;
    private Contexte ctx;

    @BeforeEach
    void preparer() throws Exception {
        horloge = BaseDeTest.horloge();
        boite = new ConsoleEmailSender();
        ctx = BaseDeTest.nouveauContexte(horloge, boite);
        JeuDeDonnees.installer(ctx);
        JeuDeDonnees.connecter(ctx, "accueil@test.sn");
    }

    @AfterEach
    void fermer() {
        ctx.close();
    }

    private static Demande demande(String prenom, String nom, LocalDate naissance, String telephone, String email,
                                   PreferenceContact preference, boolean identiteVue) {
        return new Demande(prenom, nom, naissance, PrecisionNaissance.JOUR, Sexe.F, telephone, email, preference, "thiès",
                "Randoulène", null, CouvertureType.IPM, "IPM Sococim", "Mamadou Sow", "77 400 00 01", identiteVue);
    }

    @Test
    void premiereVisiteDossierValideNumeroEtEmailDeBienvenue() throws Exception {
        Fiche f = ctx.patientsAccueil.creer(demande("aminata", "DIOP", LocalDate.of(1978, 5, 2), "77 600 00 01",
                "Aminata.Diop@Gmail.com", PreferenceContact.EMAIL, true), false);
        assertEquals("Aminata", f.patient().prenom());
        assertEquals("Diop", f.patient().nom());
        assertEquals("Thiès", f.patient().commune());
        assertEquals("+221776000001", f.patient().telephone());
        assertEquals("aminata.diop@gmail.com", f.patient().email());
        assertEquals(StatutDossier.VALIDE, f.dossier().statut(), "pièce d'identité vue par l'agent");
        assertTrue(NumeroDossier.estValide(f.dossier().numeroDossier()), f.dossier().numeroDossier());
        assertEquals(3, BaseDeTest.compter("SELECT identite_verifiee_par FROM dossier_patient WHERE id = " + f.dossier().id()),
                "tracé : l'agent qui a vu la pièce");

        new NotificationWorker(ctx.tx, ctx.notificationsRepo, boite, horloge, null).cycle();
        var email = boite.envoyes().get(0);
        assertEquals("aminata.diop@gmail.com", email.destinataire());
        assertTrue(email.texte().contains(f.dossier().numeroDossier()));
        assertEquals(1, BaseDeTest.compter("SELECT COUNT(*) FROM journal_audit WHERE action = 'CREATION_DOSSIER'"));
    }

    @Test
    void sansPieceDIdentiteLeDossierResteProvisoireJusquAValidation() {
        Fiche f = ctx.patientsAccueil.creer(demande("Ndeye", "Sarr", LocalDate.of(2001, 1, 9), "771112233", null,
                PreferenceContact.APPEL, false), false);
        assertEquals(StatutDossier.PROVISOIRE, f.dossier().statut());
        ctx.patientsAccueil.validerIdentite(f.patient().id());
        assertEquals(StatutDossier.VALIDE, ctx.patientsAccueil.fiche(f.patient().id()).dossier().statut());
        assertThrows(RegleMetierException.class, () -> ctx.patientsAccueil.validerIdentite(f.patient().id()));
    }

    @Test
    void homonymeMontreAvantCreationPuisSignaleALAdministrateur() throws Exception {
        // Awa Fall, née le 01/01/1990, existe déjà (jeu de données)
        Demande d = demande("Awa", "FALL", LocalDate.of(1990, 1, 1), "76 000 00 09", null, PreferenceContact.SMS, true);
        List<Fiche> homonymes = ctx.patientsAccueil.homonymes(d.prenom(), d.nom(), d.dateNaissance(), d.precisionNaissance());
        assertEquals(1, homonymes.size());
        assertEquals("SS-000001-8", homonymes.get(0).dossier().numeroDossier());
        assertThrows(RegleMetierException.class, () -> ctx.patientsAccueil.creer(d, false), "l'agent doit d'abord vérifier");
        assertEquals(2, BaseDeTest.compter("SELECT COUNT(*) FROM patient"));

        ctx.patientsAccueil.creer(d, true); // « personne différente : créer quand même »
        assertEquals(3, BaseDeTest.compter("SELECT COUNT(*) FROM patient"));
        assertEquals(1, BaseDeTest.compter("SELECT COUNT(*) FROM doublon_suspect WHERE statut = 'A_TRAITER'"));
    }

    @Test
    void dateApproximativeRapprocheeParAnnee() {
        List<Fiche> h = ctx.patientsAccueil.homonymes("Modou", "Ba", LocalDate.of(1985, 1, 1), PrecisionNaissance.ANNEE);
        assertEquals(1, h.size(), "« né vers 1985 » ressemble à Modou Ba né le 01/01/1985");
    }

    @Test
    void validationChampParChamp() {
        ValidationException e = assertThrows(ValidationException.class, () -> ctx.patientsAccueil.creer(
                new Demande("", "Fall", LocalDate.now(horloge).plusDays(1), null, null, "79 000 00 00", "pas-un-email",
                        PreferenceContact.EMAIL, "", null, "12", null, null, null, "123", true), false));
        assertTrue(e.erreurs().keySet().containsAll(List.of("prenom", "dateNaissance", "sexe", "telephone", "email",
                "commune", "nin", "contactUrgenceTel")), e.erreurs().toString());
        ValidationException sansEmail = assertThrows(ValidationException.class, () -> ctx.patientsAccueil.creer(
                demande("Coumba", "Gaye", LocalDate.of(1995, 2, 2), "771000000", null, PreferenceContact.EMAIL, true), false));
        assertTrue(sansEmail.erreurs().containsKey("email"), "prévenir par email exige une adresse");
    }

    @Test
    void rechercheParNomTelephoneOuNumeroDeDossier() {
        List<Trouve> parNom = ctx.patientsAccueil.rechercher("fall awa");
        assertEquals(1, parNom.size());
        assertEquals("SS-000001-8", parNom.get(0).numeroDossier());
        assertEquals(JeuDeDonnees.MODOU, ctx.patientsAccueil.rechercher("77 123 45 68").get(0).patientId());
        assertEquals(JeuDeDonnees.MODOU, ctx.patientsAccueil.rechercher("ss-000002").get(0).patientId());
        assertEquals(2, ctx.patientsAccueil.rechercher("7712345").size());
        assertTrue(ctx.patientsAccueil.rechercher("a").isEmpty(), "trop court");
        assertTrue(ctx.patientsAccueil.rechercher("' OR 1=1 -- ").isEmpty(), "injection SQL sans effet");
    }

    @Test
    void changementDeCoordonneesEtDePreference() {
        Fiche f = ctx.patientsAccueil.modifierContact(JeuDeDonnees.MODOU, "70 999 88 77", null, PreferenceContact.APPEL,
                "Grand Thiès", "Thiès");
        assertEquals(PreferenceContact.APPEL, f.patient().preferenceContact());
        assertEquals("+221709998877", f.patient().telephone());
        ValidationException e = assertThrows(ValidationException.class, () -> ctx.patientsAccueil.modifierContact(
                JeuDeDonnees.MODOU, "70 999 88 77", "", PreferenceContact.EMAIL, null, "Thiès"));
        assertTrue(e.erreurs().containsKey("email"));
    }

    @Test
    void seulLAccueilCreeDesDossiers() {
        JeuDeDonnees.connecter(ctx, "dr1@test.sn");
        assertThrows(AccesRefuseException.class, () -> ctx.patientsAccueil.creer(
                demande("Test", "Test", LocalDate.of(1990, 1, 1), "771111111", null, PreferenceContact.APPEL, true), false));
        JeuDeDonnees.connecter(ctx, "admin@test.sn");
        assertThrows(AccesRefuseException.class, () -> ctx.patientsAccueil.modifierContact(JeuDeDonnees.AWA, "771111111",
                null, PreferenceContact.APPEL, null, "Thiès"));
    }
}
