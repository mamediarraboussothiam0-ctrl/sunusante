package sn.sunusante.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import sn.sunusante.Contexte;
import sn.sunusante.domain.Agenda.TypeIndisponibilite;
import sn.sunusante.domain.Exceptions.AccesRefuseException;
import sn.sunusante.domain.Exceptions.RegleMetierException;
import sn.sunusante.domain.RendezVous.CreneauLibre;
import sn.sunusante.domain.RendezVous.Statut;
import sn.sunusante.domain.RendezVous.Type;
import sn.sunusante.domain.RendezVous.Vue;
import sn.sunusante.notification.ConsoleEmailSender;
import sn.sunusante.notification.ConsoleSmsSender;
import sn.sunusante.notification.NotificationWorker;
import sn.sunusante.repository.RendezVousRepository.RdvDuJour;
import sn.sunusante.support.BaseDeTest;
import sn.sunusante.support.HorlogeTest;
import sn.sunusante.support.JeuDeDonnees;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Rendez-vous pris par l'agent d'accueil pour un patient. Horloge : lundi 5 octobre 2026, 09h00.
 * Dr Diallo (cardiologie) : lundi et mardi 08h–12h / 30 min. Dr Kane (psychiatrie, spécialité sensible) : mardi.
 * Awa est prévenue par email, Modou par SMS.
 */
class ReservationServiceTest {

    private static final LocalDate LUNDI_PROCHAIN = LocalDate.of(2026, 10, 12);
    private static final long AWA = JeuDeDonnees.AWA;
    private static final long MODOU = JeuDeDonnees.MODOU;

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

    private static long creneau(long medecin, LocalDateTime debut) throws Exception {
        return JeuDeDonnees.creneau(medecin, debut);
    }

    private void envoyer() {
        new NotificationWorker(ctx.tx, ctx.notificationsRepo, boite, ctx.canalSms, horloge, null).cycle();
    }

    @Test
    void catalogueEtRechercheParSymptome() throws Exception {
        assertEquals(2, ctx.reservation.specialites(null).size(), "seules les spécialités avec un médecin");
        assertEquals("Cardiologie", ctx.reservation.specialites("mal au coeur").get(0).libelle());
        assertEquals("Cardiologie", ctx.reservation.specialites("TENSION").get(0).libelle());
        assertTrue(ctx.reservation.specialites("xyzzy").isEmpty());

        long cardio = BaseDeTest.compter("SELECT id FROM specialite WHERE code = 'CARDIO'");
        var medecins = ctx.reservation.medecins(cardio);
        assertEquals(1, medecins.size());
        // Délai minimal de 2 h : aujourd'hui 09h00 → premier créneau réservable à 11h00
        assertEquals(LocalDateTime.of(2026, 10, 5, 11, 0), medecins.get(0).prochaineDisponibilite());

        var jours = ctx.reservation.joursDisponibles(1);
        assertEquals(LocalDate.of(2026, 10, 5), jours.get(0).date());
        assertEquals(2, jours.get(0).creneaux(), "11h00 et 11h30");
        assertEquals(8, jours.get(1).creneaux(), "mardi complet");
        assertEquals(8, ctx.reservation.creneauxDuJour(1, LUNDI_PROCHAIN).size());
    }

    @Test
    void reservationAuGuichetEtConfirmationParEmail() throws Exception {
        long c = creneau(1, LUNDI_PROCHAIN.atTime(9, 0));
        Vue v = ctx.reservation.reserver(AWA, c, "  Douleurs dans la poitrine  ");
        assertEquals(Statut.CONFIRME, v.statut());
        assertEquals(Type.PREMIERE_CONSULTATION, v.type());
        assertTrue(v.reference().matches("[A-HJ-NP-Z2-9]{8}"), v.reference());
        assertTrue(v.peutAnnuler());
        assertEquals("RESERVE", BaseDeTest.texte("SELECT statut FROM creneau WHERE id = " + c));
        assertEquals("ACCUEIL", BaseDeTest.texte("SELECT origine FROM rendez_vous"));
        assertEquals(3, BaseDeTest.compter("SELECT cree_par FROM rendez_vous"), "tracé : l'agent qui a réservé");
        assertEquals("Douleurs dans la poitrine", BaseDeTest.texte("SELECT motif_patient FROM rendez_vous"));

        envoyer();
        var email = boite.envoyes().get(0);
        assertEquals("awa@test.sn", email.destinataire());
        assertTrue(email.texte().contains("Dr Cheikh Diallo") && email.texte().contains("Bâtiment B, porte 4")
                && email.texte().contains(v.reference()) && email.texte().contains("lundi 12 octobre 2026 à 09h00"), email.texte());
        assertFalse(email.texte().contains("poitrine"), "le motif (donnée clinique) n'apparaît jamais dans un email");
        assertEquals(v.id(), ctx.reservation.rendezVousDuPatient(AWA).get(0).id());
    }

    @Test
    void confirmationParSmsPourUnPatientSansEmail() throws Exception {
        Vue v = ctx.reservation.reserver(MODOU, creneau(1, LUNDI_PROCHAIN.atTime(9, 0)), null);
        envoyer();
        assertTrue(boite.envoyes().isEmpty());
        var sms = ((ConsoleSmsSender) ctx.canalSms).envoyes();
        assertEquals(1, sms.size());
        assertEquals("+221771234568", sms.get(0).numero());
        assertTrue(sms.get(0).texte().contains("12/10 a 09h00") && sms.get(0).texte().contains(v.reference()), sms.get(0).texte());
        assertTrue(sms.get(0).texte().length() <= 160);
    }

    @Test
    void patientPrevenuParAppelRienNestEnvoye() throws Exception {
        BaseDeTest.sql("UPDATE patient SET preference_contact = 'APPEL' WHERE id = " + AWA);
        ctx.reservation.reserver(AWA, creneau(1, LUNDI_PROCHAIN.atTime(9, 0)), null);
        envoyer();
        assertTrue(boite.envoyes().isEmpty(), "l'agent a informé le patient de vive voix");
        assertEquals(0, BaseDeTest.compter("SELECT COUNT(*) FROM notification"));
    }

    @Test
    void specialiteSensibleAnonymiseeDansLEmail() throws Exception {
        ctx.reservation.reserver(AWA, creneau(2, LocalDate.of(2026, 10, 6).atTime(14, 0)), null);
        envoyer();
        String texte = boite.envoyes().get(0).texte();
        assertTrue(texte.contains("consultation spécialisée"));
        assertFalse(texte.contains("Psychiatrie") || texte.contains("Kane"), texte);
    }

    @Test
    void reglesDeReservation() throws Exception {
        // Trop tôt (délai minimal de 2 h)
        assertThrows(RegleMetierException.class, () -> ctx.reservation.reserver(AWA, creneau(1, LocalDate.of(2026, 10, 5).atTime(10, 30)), null));
        // Créneau bloqué
        long bloque = creneau(1, LUNDI_PROCHAIN.atTime(8, 0));
        BaseDeTest.sql("UPDATE creneau SET statut = 'BLOQUE' WHERE id = " + bloque);
        assertThrows(RegleMetierException.class, () -> ctx.reservation.reserver(AWA, bloque, null));
        // Un seul rendez-vous à venir par médecin
        ctx.reservation.reserver(AWA, creneau(1, LUNDI_PROCHAIN.atTime(9, 0)), null);
        RegleMetierException e = assertThrows(RegleMetierException.class,
                () -> ctx.reservation.reserver(AWA, creneau(1, LUNDI_PROCHAIN.atTime(10, 0)), null));
        assertTrue(e.getMessage().contains("Déplacer"));
        // Au-delà de l'horizon (60 jours)
        BaseDeTest.sql("INSERT INTO creneau (medecin_id, service_id, debut, fin, debut_actif) "
                + "VALUES (2, 2, '2027-01-05 14:00', '2027-01-05 14:30', '2027-01-05 14:00')");
        assertThrows(RegleMetierException.class, () -> ctx.reservation.reserver(AWA, creneau(2, LocalDateTime.of(2027, 1, 5, 14, 0)), null));
        // Dossier fusionné : plus de rendez-vous dessus
        BaseDeTest.sql("UPDATE dossier_patient SET statut = 'FUSIONNE', fusionne_vers_id = 1 WHERE id = 2");
        assertThrows(RegleMetierException.class, () -> ctx.reservation.reserver(MODOU, creneau(1, LUNDI_PROCHAIN.atTime(11, 0)), null));
    }

    @Test
    void pasDeChevauchementNiPlusDeTroisRendezVous() throws Exception {
        BaseDeTest.sql("INSERT INTO compte_utilisateur (email, mot_de_passe_hash, role_id, statut) VALUES ('dr3@test.sn', 'x', 2, 'ACTIF'), ('dr4@test.sn', 'x', 2, 'ACTIF')",
                "INSERT INTO medecin (compte_id, nom, prenom, specialite_id, service_id) VALUES (5, 'Sow', 'Ali', 1, 1), (6, 'Ndiaye', 'Rama', 1, 1)",
                "INSERT INTO creneau (medecin_id, service_id, debut, fin, debut_actif) VALUES "
                        + "(3, 1, '2026-10-12 09:15', '2026-10-12 09:45', '2026-10-12 09:15'), "
                        + "(3, 1, '2026-10-20 09:00', '2026-10-20 09:30', '2026-10-20 09:00'), "
                        + "(4, 1, '2026-10-21 09:00', '2026-10-21 09:30', '2026-10-21 09:00')");
        ctx.reservation.reserver(AWA, creneau(1, LUNDI_PROCHAIN.atTime(9, 0)), null);
        assertThrows(RegleMetierException.class, () -> ctx.reservation.reserver(AWA, creneau(3, LUNDI_PROCHAIN.atTime(9, 15)), null),
                "chevauche 09h00-09h30");
        ctx.reservation.reserver(AWA, creneau(3, LocalDateTime.of(2026, 10, 20, 9, 0)), null);
        ctx.reservation.reserver(AWA, creneau(2, LocalDate.of(2026, 10, 6).atTime(14, 0)), null);
        RegleMetierException e = assertThrows(RegleMetierException.class,
                () -> ctx.reservation.reserver(AWA, creneau(4, LocalDateTime.of(2026, 10, 21, 9, 0)), null));
        assertTrue(e.getMessage().contains("maximum 3"));
    }

    @Test
    void deuxGuichetsSurLeMemeCreneauUnSeulReussit() throws Exception {
        long c = creneau(1, LUNDI_PROCHAIN.atTime(9, 0));
        Contexte autrePoste = BaseDeTest.contexteSansRecreer(horloge, new ConsoleEmailSender());
        autrePoste.auth.connecter("accueil@test.sn", JeuDeDonnees.MDP);
        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch depart = new CountDownLatch(1);
        Future<Boolean> a = pool.submit(() -> essayer(depart, () -> ctx.reservation.reserver(AWA, c, null)));
        Future<Boolean> b = pool.submit(() -> essayer(depart, () -> autrePoste.reservation.reserver(MODOU, c, null)));
        depart.countDown();
        assertEquals(1, (a.get() ? 1 : 0) + (b.get() ? 1 : 0));
        assertEquals(1, BaseDeTest.compter("SELECT COUNT(*) FROM rendez_vous"));
        pool.shutdown();
        autrePoste.close();
    }

    private static boolean essayer(CountDownLatch depart, Runnable r) throws InterruptedException {
        depart.await();
        try {
            r.run();
            return true;
        } catch (RegleMetierException e) {
            assertEquals(ReservationService.CRENEAU_PRIS, e.getMessage());
            return false;
        }
    }

    @Test
    void annulationLibereLeCreneauEtPrevientLePatient() throws Exception {
        long c = creneau(1, LUNDI_PROCHAIN.atTime(9, 0));
        Vue v = ctx.reservation.reserver(AWA, c, null);
        ctx.reservation.annuler(v.id(), "Empêchement");
        assertEquals("ANNULE_PATIENT", BaseDeTest.texte("SELECT statut FROM rendez_vous"));
        assertEquals("LIBRE", BaseDeTest.texte("SELECT statut FROM creneau WHERE id = " + c));
        envoyer();
        assertTrue(boite.envoyes().stream().anyMatch(m -> m.sujet().equals("Rendez-vous annulé")));
        // Le créneau est de nouveau réservable (par un autre patient)
        assertNotNull(ctx.reservation.reserver(MODOU, c, null));
        assertThrows(RegleMetierException.class, () -> ctx.reservation.annuler(v.id(), null), "déjà annulé");
    }

    @Test
    void unRendezVousCommenceNeSAnnulePlus() throws Exception {
        Vue v = ctx.reservation.reserver(AWA, creneau(1, LocalDate.of(2026, 10, 5).atTime(11, 30)), null);
        horloge.avancer(Duration.ofMinutes(160)); // 11h40
        RegleMetierException e = assertThrows(RegleMetierException.class, () -> ctx.reservation.annuler(v.id(), null));
        assertTrue(e.getMessage().contains("déjà commencé"));
    }

    @Test
    void deplacementEnUneTransaction() throws Exception {
        long ancien = creneau(1, LUNDI_PROCHAIN.atTime(9, 0));
        long nouveau = creneau(1, LUNDI_PROCHAIN.atTime(10, 0));
        Vue v = ctx.reservation.reserver(AWA, ancien, null);
        Vue r = ctx.reservation.reporter(v.id(), nouveau);
        assertEquals(LUNDI_PROCHAIN.atTime(10, 0), r.debut());
        assertEquals("REPORTE", BaseDeTest.texte("SELECT statut FROM rendez_vous WHERE id = " + v.id()));
        assertEquals(v.id(), BaseDeTest.compter("SELECT remplace_rdv_id FROM rendez_vous WHERE id = " + r.id()));
        assertEquals("LIBRE", BaseDeTest.texte("SELECT statut FROM creneau WHERE id = " + ancien));
        assertEquals("RESERVE", BaseDeTest.texte("SELECT statut FROM creneau WHERE id = " + nouveau));
        // Déplacement vers un créneau indisponible : rien ne change (transaction annulée)
        BaseDeTest.sql("UPDATE creneau SET statut = 'BLOQUE' WHERE id = " + ancien);
        assertThrows(RegleMetierException.class, () -> ctx.reservation.reporter(r.id(), ancien));
        assertEquals("CONFIRME", BaseDeTest.texte("SELECT statut FROM rendez_vous WHERE id = " + r.id()));
    }

    @Test
    void reprogrammationApresAbsenceDuMedecin() throws Exception {
        Vue v = ctx.reservation.reserver(AWA, creneau(1, LUNDI_PROCHAIN.atTime(9, 0)), null);
        JeuDeDonnees.connecter(ctx, "dr1@test.sn");
        ctx.agenda.declarerIndisponibilite(LUNDI_PROCHAIN.atStartOfDay(), LUNDI_PROCHAIN.plusDays(1).atStartOfDay(),
                TypeIndisponibilite.FORMATION, null);
        JeuDeDonnees.connecter(ctx, "accueil@test.sn");

        List<Vue> rdv = ctx.reservation.rendezVousDuPatient(AWA);
        assertEquals(Statut.A_REPROGRAMMER, rdv.get(0).statut());
        assertNotNull(rdv.get(0).prioritaireJusqua());
        // L'agent reprend un rendez-vous avec ce médecin ; le nouveau remplace l'ancien
        List<CreneauLibre> mardi = ctx.reservation.creneauxDuJour(1, LUNDI_PROCHAIN.plusDays(1));
        Vue nouveau = ctx.reservation.reserver(AWA, mardi.get(0).id(), null);
        assertEquals(v.id(), BaseDeTest.compter("SELECT remplace_rdv_id FROM rendez_vous WHERE id = " + nouveau.id()));
    }

    @Test
    void journeeDuGuichetEtArrivee() throws Exception {
        Vue v = ctx.reservation.reserver(AWA, creneau(1, LocalDate.of(2026, 10, 5).atTime(11, 30)), null);
        ctx.reservation.reserver(MODOU, creneau(1, LocalDate.of(2026, 10, 6).atTime(9, 0)), null);
        List<RdvDuJour> jour = ctx.reservation.journee(LocalDate.of(2026, 10, 5));
        assertEquals(1, jour.size());
        assertEquals("Awa Fall", jour.get(0).patient());
        assertEquals("SS-000001-8", jour.get(0).numeroDossier());
        ctx.reservation.marquerArrivee(v.id());
        assertEquals(Statut.ARRIVE, ctx.reservation.journee(LocalDate.of(2026, 10, 5)).get(0).statut());
        assertThrows(RegleMetierException.class, () -> ctx.reservation.marquerArrivee(v.id()), "déjà arrivé");
    }

    @Test
    void seulLAccueilPrendDesRendezVous() {
        JeuDeDonnees.connecter(ctx, "dr1@test.sn");
        assertThrows(AccesRefuseException.class, () -> ctx.reservation.specialites(null));
        JeuDeDonnees.connecter(ctx, "admin@test.sn");
        assertThrows(AccesRefuseException.class, () -> ctx.reservation.reserver(AWA, 1, null));
    }

    @Test
    void typeControleSiDejaConsulte() throws Exception {
        BaseDeTest.sql("INSERT INTO creneau (medecin_id, service_id, debut, fin, debut_actif, statut) "
                        + "VALUES (1, 1, '2026-09-07 08:00', '2026-09-07 08:30', '2026-09-07 08:00', 'RESERVE')",
                "INSERT INTO rendez_vous (reference, dossier_id, medecin_id, creneau_id, creneau_actif_id, debut, fin, origine, statut, cree_par) "
                        + "SELECT 'PASSE001', 1, 1, id, id, debut, fin, 'ACCUEIL', 'TERMINE', 3 FROM creneau WHERE debut = '2026-09-07 08:00'");
        Vue v = ctx.reservation.reserver(AWA, creneau(1, LUNDI_PROCHAIN.atTime(9, 0)), null);
        assertEquals(Type.CONTROLE, v.type());
        assertEquals(2, ctx.reservation.rendezVousDuPatient(AWA).size());
    }
}
