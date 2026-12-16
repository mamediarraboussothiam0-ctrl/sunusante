package sn.sunusante.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import sn.sunusante.Contexte;
import sn.sunusante.domain.RendezVous.Vue;
import sn.sunusante.notification.ConsoleEmailSender;
import sn.sunusante.notification.NotificationWorker;
import sn.sunusante.support.BaseDeTest;
import sn.sunusante.support.HorlogeTest;
import sn.sunusante.support.JeuDeDonnees;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Sprint 4 — rappels J-1 / H-3 et absences. Horloge de départ : lundi 5 octobre 2026, 09h00. */
class RappelServiceTest {

    private static final LocalDate LUNDI_PROCHAIN = LocalDate.of(2026, 10, 12);

    private HorlogeTest horloge;
    private ConsoleEmailSender boite;
    private Contexte ctx;
    private NotificationWorker worker;

    @BeforeEach
    void preparer() throws Exception {
        horloge = BaseDeTest.horloge();
        boite = new ConsoleEmailSender();
        ctx = BaseDeTest.nouveauContexte(horloge, boite);
        JeuDeDonnees.installer(ctx);
        JeuDeDonnees.connecter(ctx, "accueil@test.sn");
        worker = new NotificationWorker(ctx.tx, ctx.notificationsRepo, boite, ctx.canalSms, horloge, null);
    }

    @AfterEach
    void fermer() {
        worker.close();
        ctx.close();
    }

    private void allerA(LocalDateTime cible) {
        horloge.avancer(Duration.between(LocalDateTime.now(horloge), cible));
    }

    private long rappels(int numero) throws Exception {
        return BaseDeTest.compter("SELECT COUNT(*) FROM notification WHERE canal = 'EMAIL' AND type = 'RAPPEL_" + numero + "'");
    }

    @Test
    void rappelLaVeillePuisLeJourMemeSansDoublon() throws Exception {
        ctx.reservation.reserver(JeuDeDonnees.AWA, JeuDeDonnees.creneau(1, LUNDI_PROCHAIN.atTime(9, 0)), null);
        assertEquals(0, ctx.rappels.planifier(), "trop tôt");

        allerA(LocalDateTime.of(2026, 10, 11, 9, 30)); // 23 h 30 avant
        assertEquals(1, ctx.rappels.planifier());
        assertEquals(0, ctx.rappels.planifier(), "pas de doublon");
        worker.cycle();
        var veille = boite.envoyes().stream().filter(m -> m.sujet().startsWith("Rappel")).findFirst().orElseThrow();
        assertTrue(veille.sujet().contains("demain à 09h00"), veille.sujet());
        assertTrue(veille.texte().contains("Dr Cheikh Diallo"));

        allerA(LocalDateTime.of(2026, 10, 12, 6, 30)); // 2 h 30 avant
        assertEquals(1, ctx.rappels.planifier());
        worker.cycle();
        assertTrue(boite.envoyes().stream().anyMatch(m -> m.sujet().contains("aujourd'hui à 09h00")));
        assertEquals(1, rappels(1));
        assertEquals(1, rappels(2));
    }

    @Test
    void rappelParSmsPourUnPatientQuiLAChoisi() throws Exception {
        ctx.reservation.reserver(JeuDeDonnees.MODOU, JeuDeDonnees.creneau(1, LUNDI_PROCHAIN.atTime(9, 0)), null);
        allerA(LocalDateTime.of(2026, 10, 11, 9, 30));
        assertEquals(1, ctx.rappels.planifier());
        worker.cycle();
        var sms = ((sn.sunusante.notification.ConsoleSmsSender) ctx.canalSms).envoyes();
        var rappel = sms.get(sms.size() - 1);
        assertEquals("+221771234568", rappel.numero());
        assertTrue(rappel.texte().startsWith("SunuSante : RDV demain a 09h00"), rappel.texte());
        assertTrue(rappel.texte().length() <= 160 && !rappel.texte().contains("Diallo"), rappel.texte());
    }

    @Test
    void patientAAppelerApparaitDansLaListeDeLAccueilLaVeilleSeulement() throws Exception {
        BaseDeTest.sql("UPDATE patient SET preference_contact = 'APPEL' WHERE id = " + JeuDeDonnees.AWA);
        ctx.reservation.reserver(JeuDeDonnees.AWA, JeuDeDonnees.creneau(1, LUNDI_PROCHAIN.atTime(9, 0)), null);
        allerA(LocalDateTime.of(2026, 10, 11, 9, 30));
        assertEquals(1, ctx.rappels.planifier());
        worker.cycle();
        assertTrue(boite.envoyes().isEmpty(), "rien d'automatique : c'est un appel");
        var appels = ctx.appels.aFaire();
        assertEquals(1, appels.size());
        assertEquals("Awa Fall", appels.get(0).patient());
        assertEquals("+221771234567", appels.get(0).telephone());
        assertEquals(LUNDI_PROCHAIN.atTime(9, 0), appels.get(0).debut());

        // Pas de réponse : l'appel revient une heure plus tard ; au 3e échec il sort de la liste
        ctx.appels.noter(appels.get(0).id(), appels.get(0).tentatives(), AppelsService.Resultat.PAS_DE_REPONSE);
        assertTrue(ctx.appels.aFaire().isEmpty());
        allerA(LocalDateTime.of(2026, 10, 11, 10, 31));
        var encore = ctx.appels.aFaire().get(0);
        assertEquals(1, encore.tentatives());
        ctx.appels.noter(encore.id(), encore.tentatives(), AppelsService.Resultat.JOINT);
        assertTrue(ctx.appels.aFaire().isEmpty());
        assertEquals("ENVOYEE", BaseDeTest.texte("SELECT statut FROM notification WHERE canal = 'APPEL'"));
        assertEquals(3, BaseDeTest.compter("SELECT traite_par FROM notification WHERE canal = 'APPEL'"));
        assertThrows(sn.sunusante.domain.Exceptions.RegleMetierException.class,
                () -> ctx.appels.noter(encore.id(), 2, AppelsService.Resultat.JOINT), "déjà traité");

        // Le matin même, pas de second appel
        allerA(LocalDateTime.of(2026, 10, 12, 6, 30));
        ctx.rappels.planifier();
        assertTrue(ctx.appels.aFaire().isEmpty());
    }

    @Test
    void rendezVousAnnuleParLHopitalAppelerLePatientPuisReprogrammer() throws Exception {
        BaseDeTest.sql("UPDATE patient SET preference_contact = 'APPEL' WHERE id = " + JeuDeDonnees.AWA);
        ctx.reservation.reserver(JeuDeDonnees.AWA, JeuDeDonnees.creneau(1, LUNDI_PROCHAIN.atTime(9, 0)), null);
        JeuDeDonnees.connecter(ctx, "dr1@test.sn");
        ctx.agenda.declarerIndisponibilite(LUNDI_PROCHAIN.atStartOfDay(), LUNDI_PROCHAIN.plusDays(1).atStartOfDay(),
                sn.sunusante.domain.Agenda.TypeIndisponibilite.MISSION, null);
        JeuDeDonnees.connecter(ctx, "accueil@test.sn");
        var appels = ctx.appels.aFaire();
        assertEquals(1, appels.size());
        assertEquals("RDV_A_REPROGRAMMER", appels.get(0).type());
        // L'agent appelle et reprend rendez-vous pendant l'appel : l'appel sort de la liste
        long mardi = ctx.reservation.creneauxDuJour(1, LUNDI_PROCHAIN.plusDays(1)).get(0).id();
        ctx.reservation.reserver(JeuDeDonnees.AWA, mardi, null);
        assertTrue(ctx.appels.aFaire().isEmpty());
    }

    @Test
    void pasDeRappelVeillePourUneReservationDeDerniereMinute() throws Exception {
        allerA(LocalDateTime.of(2026, 10, 11, 20, 0));
        ctx.reservation.reserver(JeuDeDonnees.AWA, JeuDeDonnees.creneau(1, LUNDI_PROCHAIN.atTime(10, 0)), null);
        assertEquals(0, ctx.rappels.planifier(), "réservé il y a 0 min : la confirmation suffit");
        allerA(LocalDateTime.of(2026, 10, 12, 7, 30));
        assertEquals(1, ctx.rappels.planifier(), "le rappel du jour reste utile");
        assertEquals(0, rappels(1));
    }

    @Test
    void jamaisDeRappelPourUnRendezVousAnnule() throws Exception {
        Vue v = ctx.reservation.reserver(JeuDeDonnees.AWA, JeuDeDonnees.creneau(1, LUNDI_PROCHAIN.atTime(9, 0)), null);
        allerA(LocalDateTime.of(2026, 10, 11, 9, 30));
        assertEquals(1, ctx.rappels.planifier());
        // Annulé alors que le rappel est encore en file : il ne part pas
        ctx.reservation.annuler(v.id(), null);
        assertEquals("ANNULEE", BaseDeTest.texte("SELECT statut FROM notification WHERE type = 'RAPPEL_1' AND canal = 'EMAIL'"));
        worker.cycle();
        assertTrue(boite.envoyes().stream().noneMatch(m -> m.sujet().startsWith("Rappel")));
        allerA(LocalDateTime.of(2026, 10, 12, 6, 30));
        assertEquals(0, ctx.rappels.planifier());
    }

    @Test
    void leWorkerRevérifieAvantDEnvoyer() throws Exception {
        Vue v = ctx.reservation.reserver(JeuDeDonnees.AWA, JeuDeDonnees.creneau(1, LUNDI_PROCHAIN.atTime(9, 0)), null);
        allerA(LocalDateTime.of(2026, 10, 11, 9, 30));
        ctx.rappels.planifier();
        // Modification directe en base (hors application) : le worker ne doit pas envoyer
        BaseDeTest.sql("UPDATE rendez_vous SET statut = 'ANNULE_MEDECIN', creneau_actif_id = NULL WHERE id = " + v.id());
        worker.cycle();
        assertTrue(boite.envoyes().stream().noneMatch(m -> m.sujet().startsWith("Rappel")));
        assertEquals("ANNULEE", BaseDeTest.texte("SELECT statut FROM notification WHERE type = 'RAPPEL_1' AND canal = 'EMAIL'"));
    }

    @Test
    void rendezVousNonHonoreMarqueAbsentLeLendemain() throws Exception {
        Vue v = ctx.reservation.reserver(JeuDeDonnees.AWA, JeuDeDonnees.creneau(1, LUNDI_PROCHAIN.atTime(9, 0)), null);
        allerA(LocalDateTime.of(2026, 10, 12, 18, 0));
        assertEquals(0, ctx.rappels.marquerAbsences(), "pas avant la fin de la journée");
        allerA(LocalDateTime.of(2026, 10, 13, 0, 5));
        assertEquals(1, ctx.rappels.marquerAbsences());
        assertEquals("ABSENT", BaseDeTest.texte("SELECT statut FROM rendez_vous WHERE id = " + v.id()));
    }
}
