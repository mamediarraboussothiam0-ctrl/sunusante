package sn.sunusante.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import sn.sunusante.Contexte;
import sn.sunusante.model.Exceptions.AccesRefuseException;
import sn.sunusante.model.Exceptions.RegleMetierException;
import sn.sunusante.model.Medical.Prescription;
import sn.sunusante.model.Medical.Saisie;
import sn.sunusante.model.Medical.Severite;
import sn.sunusante.model.Medical.TypeAntecedent;
import sn.sunusante.model.RendezVous.Statut;
import sn.sunusante.model.RendezVous.Type;
import sn.sunusante.model.RendezVous.Vue;
import sn.sunusante.notification.ConsoleEmailSender;
import sn.sunusante.notification.NotificationWorker;
import sn.sunusante.support.BaseDeTest;
import sn.sunusante.support.HorlogeTest;
import sn.sunusante.support.JeuDeDonnees;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Sprint 5 — journée du médecin, dossier médical, consultation et suivi. Lundi 5 octobre 2026, 09h00. */
class ConsultationServiceTest {

    private static final LocalDate AUJOURDHUI = LocalDate.of(2026, 10, 5);

    private HorlogeTest horloge;
    private ConsoleEmailSender boite;
    private Contexte ctx;
    private Vue rdvAwa;

    @BeforeEach
    void preparer() throws Exception {
        horloge = BaseDeTest.horloge();
        boite = new ConsoleEmailSender();
        ctx = BaseDeTest.nouveauContexte(horloge, boite);
        JeuDeDonnees.installer(ctx);
        JeuDeDonnees.connecter(ctx, "accueil@test.sn");
        rdvAwa = ctx.reservation.reserver(JeuDeDonnees.AWA, JeuDeDonnees.creneau(1, AUJOURDHUI.atTime(11, 0)), "Palpitations");
        JeuDeDonnees.connecter(ctx, "dr1@test.sn");
    }

    @AfterEach
    void fermer() {
        ctx.close();
    }

    private static Saisie saisie(boolean suivi) {
        return new Saisie("Palpitations", "TA 16/9, auscultation normale", "Hypertension artérielle grade 1",
                "Amlodipine", "Contrôle dans 1 mois", "Réduire le sel, marcher 30 min par jour",
                suivi,
                List.of(new Prescription("Amlodipine 5 mg", "1 comprimé le matin", "30 jours", null),
                        new Prescription("  ", "", null, null)));
    }

    @Test
    void parcoursCompletJourneeConsultationSuivi() throws Exception {
        var journee = ctx.consultations.journee(AUJOURDHUI);
        assertEquals(1, journee.size());
        assertEquals("Awa Fall", journee.get(0).patient());
        assertFalse(journee.get(0).identiteVerifiee());

        ctx.consultations.marquerArrivee(rdvAwa.id());
        assertEquals("ARRIVE", BaseDeTest.texte("SELECT statut FROM rendez_vous WHERE id = " + rdvAwa.id()));
        long cid = ctx.consultations.demarrer(rdvAwa.id());
        assertEquals(cid, ctx.consultations.demarrer(rdvAwa.id()), "reprendre la même consultation");
        assertEquals("EN_CONSULTATION", BaseDeTest.texte("SELECT statut FROM rendez_vous WHERE id = " + rdvAwa.id()));
        assertEquals("Palpitations", ctx.consultations.consultation(cid).saisie().motif(), "motif pré-rempli");

        ctx.consultations.validerIdentite(1); // dossier d'Awa
        assertEquals("VALIDE", BaseDeTest.texte("SELECT statut FROM dossier_patient WHERE id = 1"));
        ctx.consultations.ajouterAllergie(1, "Pénicilline", "Urticaire", Severite.SEVERE);
        assertThrows(RegleMetierException.class, () -> ctx.consultations.ajouterAllergie(1, "pénicilline", null, Severite.LEGERE));
        ctx.consultations.ajouterAntecedent(1, TypeAntecedent.FAMILIAL, "Père diabétique", null, null);

        ctx.consultations.enregistrer(cid, saisie(true));
        var c = ctx.consultations.consultation(cid);
        assertTrue(c.modifiable());
        assertEquals(1, c.saisie().prescriptions().size(), "ligne vide ignorée");
        assertNotNull(c.brouillonMajLe());

        long creneauSuivi = JeuDeDonnees.creneau(1, LocalDate.of(2026, 11, 3).atTime(9, 0));
        assertTrue(ctx.consultations.creneauxPourSuivi(60).stream().anyMatch(x -> x.id() == creneauSuivi));
        Long suivi = ctx.consultations.cloturer(cid, saisie(true), creneauSuivi);
        assertNotNull(suivi);
        assertEquals("TERMINE", BaseDeTest.texte("SELECT statut FROM rendez_vous WHERE id = " + rdvAwa.id()));
        assertEquals("CLOTUREE", BaseDeTest.texte("SELECT statut FROM consultation WHERE id = " + cid));
        assertEquals("SUIVI", BaseDeTest.texte("SELECT type FROM rendez_vous WHERE id = " + suivi));
        assertEquals("MEDECIN", BaseDeTest.texte("SELECT origine FROM rendez_vous WHERE id = " + suivi));
        assertEquals(cid, BaseDeTest.compter("SELECT consultation_origine_id FROM rendez_vous WHERE id = " + suivi));
        assertEquals("RESERVE", BaseDeTest.texte("SELECT statut FROM creneau WHERE id = " + creneauSuivi));

        // Clôturée : non modifiable (service ET base), addendum possible
        assertFalse(ctx.consultations.consultation(cid).modifiable());
        assertThrows(RegleMetierException.class, () -> ctx.consultations.enregistrer(cid, saisie(false)));
        assertThrows(SQLException.class, () -> BaseDeTest.sql("UPDATE consultation SET diagnostic = 'x' WHERE id = " + cid));
        ctx.consultations.ajouterAddendum(cid, "Résultat ECG normal reçu le lendemain.");
        assertEquals(1, ctx.consultations.consultation(cid).addenda().size());

        // Le patient (préférence email) est prévenu du suivi, sans aucune donnée clinique
        new NotificationWorker(ctx.tx, ctx.notificationsRepo, boite, horloge, null).cycle();
        var email = boite.envoyes().stream().filter(m -> m.sujet().startsWith("Rendez-vous de suivi")).findFirst().orElseThrow();
        assertFalse(email.texte().contains("Hypertension") || email.texte().contains("Amlodipine"), email.texte());
        // L'accueil voit le rendez-vous de suivi sur la fiche du patient
        JeuDeDonnees.connecter(ctx, "accueil@test.sn");
        assertTrue(ctx.reservation.rendezVousDuPatient(JeuDeDonnees.AWA).stream()
                .anyMatch(v -> v.id() == suivi && v.statut() == Statut.CONFIRME));
        // … mais jamais le contenu médical
        assertThrows(AccesRefuseException.class, () -> ctx.consultations.dossier(1));
    }

    @Test
    void suiviDansTroisMoisFixeToutDeSuiteParLeMedecin() throws Exception {
        long cid = ctx.consultations.demarrer(rdvAwa.id());
        assertThrows(RegleMetierException.class, () -> ctx.consultations.cloturer(cid, saisie(true), null, null),
                "suivi nécessaire : un créneau ou un délai");
        // « Dans 3 mois » : l'agenda est ouvert jusque-là et le premier créneau libre est réservé tout de suite
        Long suivi = ctx.consultations.cloturer(cid, saisie(true), null, 13);
        assertNotNull(suivi, "le rendez-vous de suivi est fixé immédiatement");
        assertEquals("SUIVI", BaseDeTest.texte("SELECT type FROM rendez_vous WHERE id = " + suivi));
        assertEquals("CONFIRME", BaseDeTest.texte("SELECT statut FROM rendez_vous WHERE id = " + suivi));
        assertEquals(cid, BaseDeTest.compter("SELECT consultation_origine_id FROM rendez_vous WHERE id = " + suivi));
        String jour = BaseDeTest.texte("SELECT DATE(debut) FROM rendez_vous WHERE id = " + suivi);
        assertTrue(jour.compareTo("2027-01-04") >= 0 && jour.compareTo("2027-02-01") < 0,
                "pas avant 5 octobre + 13 semaines, dans les 4 semaines qui suivent : " + jour);
        assertEquals(ctx.consultations.debutSuivi(suivi).toLocalDate().toString(), jour);
        assertEquals(0, BaseDeTest.compter("SELECT COUNT(*) FROM suivi_a_programmer"), "rien à programmer pour l'accueil");
    }

    @Test
    void accesAuDossierLimiteALaRelationDeSoins() throws Exception {
        assertNotNull(ctx.consultations.dossier(1), "RDV confirmé aujourd'hui : accès pour préparer la consultation");
        assertEquals(1, BaseDeTest.compter("SELECT COUNT(*) FROM journal_audit WHERE action = 'LECTURE_DOSSIER_MEDICAL' AND resultat = 'SUCCES'"));
        // Modou n'a jamais eu de rendez-vous avec le Dr Diallo
        assertThrows(AccesRefuseException.class, () -> ctx.consultations.dossier(2));
        assertEquals(1, BaseDeTest.compter("SELECT COUNT(*) FROM journal_audit WHERE action = 'LECTURE_DOSSIER_MEDICAL' AND resultat = 'REFUS'"));
        // Un autre médecin n'a pas accès au dossier d'Awa
        JeuDeDonnees.connecter(ctx, "dr2@test.sn");
        assertThrows(AccesRefuseException.class, () -> ctx.consultations.dossier(1));
        // L'administrateur n'a aucune permission médicale
        JeuDeDonnees.connecter(ctx, "admin@test.sn");
        assertThrows(AccesRefuseException.class, () -> ctx.consultations.dossier(1));
        // Un rendez-vous annulé ne donne aucun accès
        JeuDeDonnees.connecter(ctx, "accueil@test.sn");
        ctx.reservation.annuler(rdvAwa.id(), null);
        JeuDeDonnees.connecter(ctx, "dr1@test.sn");
        assertThrows(AccesRefuseException.class, () -> ctx.consultations.dossier(1));
    }

    @Test
    void unAutreMedecinNeModifiePasLaConsultation() throws Exception {
        long cid = ctx.consultations.demarrer(rdvAwa.id());
        JeuDeDonnees.connecter(ctx, "dr2@test.sn");
        assertThrows(AccesRefuseException.class, () -> ctx.consultations.enregistrer(cid, saisie(false)));
        assertThrows(AccesRefuseException.class, () -> ctx.consultations.marquerArrivee(rdvAwa.id()));
    }

    @Test
    void reglesDeLaJournee() throws Exception {
        assertThrows(RegleMetierException.class, () -> ctx.consultations.marquerAbsent(rdvAwa.id()), "pas encore commencé");
        assertThrows(RegleMetierException.class, () -> ctx.consultations.cloturer(
                ctx.consultations.demarrer(rdvAwa.id()), new Saisie(" ", null, null, null, null, null, false, List.of()), null),
                "motif obligatoire");
        // Un rendez-vous d'un autre jour ne se démarre pas aujourd'hui
        JeuDeDonnees.connecter(ctx, "accueil@test.sn");
        Vue demain = ctx.reservation.reserver(JeuDeDonnees.MODOU, JeuDeDonnees.creneau(1, AUJOURDHUI.plusDays(1).atTime(9, 0)), null);
        JeuDeDonnees.connecter(ctx, "dr1@test.sn");
        assertThrows(RegleMetierException.class, () -> ctx.consultations.demarrer(demain.id()));
        assertThrows(RegleMetierException.class, () -> ctx.consultations.marquerArrivee(demain.id()));
    }

    @Test
    void absenceDuPatient() throws Exception {
        horloge.avancer(java.time.Duration.ofHours(2).plusMinutes(15)); // 11h15
        ctx.consultations.marquerAbsent(rdvAwa.id());
        assertEquals("ABSENT", BaseDeTest.texte("SELECT statut FROM rendez_vous WHERE id = " + rdvAwa.id()));
        assertThrows(RegleMetierException.class, () -> ctx.consultations.demarrer(rdvAwa.id()));
    }

    @Test
    void mesPatients() throws Exception {
        assertEquals(1, ctx.consultations.mesPatients(null).size());
        assertEquals(1, ctx.consultations.mesPatients("fall").size());
        assertEquals(0, ctx.consultations.mesPatients("modou").size());
    }
}
