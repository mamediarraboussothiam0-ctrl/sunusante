package sn.sunusante.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import sn.sunusante.Contexte;
import sn.sunusante.domain.Agenda;
import sn.sunusante.domain.Agenda.CaseAgenda;
import sn.sunusante.domain.Agenda.StatutCreneau;
import sn.sunusante.domain.Agenda.TypeIndisponibilite;
import sn.sunusante.domain.Exceptions.AccesRefuseException;
import sn.sunusante.domain.Exceptions.RegleMetierException;
import sn.sunusante.notification.ConsoleEmailSender;
import sn.sunusante.notification.NotificationWorker;
import sn.sunusante.security.PasswordHasher;
import sn.sunusante.support.BaseDeTest;
import sn.sunusante.support.HorlogeTest;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Sprint 2 — agenda du médecin (horloge fixée au lundi 5 octobre 2026, 09h00). */
class AgendaServiceTest {

    private static final String MDP = "stethoscope du lundi matin";
    private static final LocalDate LUNDI = LocalDate.of(2026, 10, 5);

    private HorlogeTest horloge;
    private ConsoleEmailSender boite;
    private Contexte ctx;
    private long lieu;

    @BeforeEach
    void preparer() throws Exception {
        horloge = BaseDeTest.horloge();
        boite = new ConsoleEmailSender();
        ctx = BaseDeTest.nouveauContexte(horloge, boite);
        String hash = new PasswordHasher(4).hacher(MDP);
        BaseDeTest.sql(
                "INSERT INTO etablissement (code, nom, ville) VALUES ('HSJD', 'Hôpital Saint Jean de Dieu', 'Thiès')",
                "INSERT INTO service (etablissement_id, nom, localisation) VALUES (1, 'Cardiologie', 'Bâtiment B')",
                "INSERT INTO service (etablissement_id, nom) VALUES (1, 'Consultations externes')",
                "INSERT INTO compte_utilisateur (email, mot_de_passe_hash, role_id, statut) VALUES ('dr1@test.sn', '" + hash + "', 2, 'ACTIF')",
                "INSERT INTO compte_utilisateur (email, mot_de_passe_hash, role_id, statut) VALUES ('dr2@test.sn', '" + hash + "', 2, 'ACTIF')",
                "INSERT INTO compte_utilisateur (email, mot_de_passe_hash, role_id, statut) VALUES ('accueil@test.sn', '" + hash + "', 4, 'ACTIF')",
                "INSERT INTO administrateur (compte_id, nom, prenom) VALUES (3, 'Sow', 'Khady')",
                "INSERT INTO medecin (compte_id, nom, prenom, specialite_id, service_id) VALUES (1, 'Diallo', 'Cheikh', 1, 1)",
                "INSERT INTO medecin (compte_id, nom, prenom, specialite_id, service_id) VALUES (2, 'Sy', 'Aïssatou', 2, 1)",
                "INSERT INTO patient (nom, prenom, nom_normalise, prenom_normalise, date_naissance, sexe, telephone, commune, email, preference_contact) "
                        + "VALUES ('Fall', 'Awa', 'FALL', 'AWA', '1990-01-01', 'F', '+221771234567', 'Thiès', 'patiente@test.sn', 'EMAIL')",
                "INSERT INTO dossier_patient (patient_id, origine, numero_dossier) VALUES (1, 'ACCUEIL', 'SS-000001-8')");
        lieu = 1;
        ctx.auth.connecter("dr1@test.sn", MDP);
    }

    @AfterEach
    void fermer() {
        ctx.close();
    }

    private long creneau(String debut) throws Exception {
        return BaseDeTest.compter("SELECT id FROM creneau WHERE medecin_id = 1 AND debut = '" + debut + "' AND statut <> 'SUPPRIME'");
    }

    /** Réservation posée directement en base (le service de réservation est testé à part). */
    private void reserver(long creneauId) throws Exception {
        BaseDeTest.sql("UPDATE creneau SET statut = 'RESERVE' WHERE id = " + creneauId,
                "INSERT INTO rendez_vous (reference, dossier_id, medecin_id, creneau_id, creneau_actif_id, debut, fin, origine, cree_par) "
                        + "SELECT CONCAT('T', LPAD(" + creneauId + ", 7, '0')), 1, 1, id, id, debut, fin, 'ACCUEIL', 3 FROM creneau WHERE id = " + creneauId);
    }

    @Test
    void decoupageNeGardeQueLesCreneauxEntiers() {
        assertEquals(8, Agenda.decouper(LUNDI, LocalTime.of(8, 0), LocalTime.of(12, 0), 30).size());
        assertEquals(LocalTime.of(11, 30), Agenda.decouper(LUNDI, LocalTime.of(8, 0), LocalTime.of(12, 0), 30).get(7).debut().toLocalTime());
        assertEquals(2, Agenda.decouper(LUNDI, LocalTime.of(8, 0), LocalTime.of(9, 10), 30).size(), "08h00, 08h30 ; 09h00-09h30 dépasse");
    }

    @Test
    void plageGenereLesCreneauxSurLHorizonSansPasse() throws Exception {
        var r = ctx.agenda.ajouterPlage(DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(12, 0), 30, lieu, null, null);
        // Aujourd'hui (lundi 09h00) : 09h30…11h30 = 5 ; puis 7 lundis complets de 8 créneaux sur 56 jours
        assertEquals(5 + 7 * 8, r.creneauxGeneres());
        assertEquals(0, BaseDeTest.compter("SELECT COUNT(*) FROM creneau WHERE debut <= '2026-10-05 09:00'"));
        assertEquals(0, ctx.agenda.genererPourTous(), "idempotent : aucun doublon");
        List<CaseAgenda> semaine = ctx.agenda.agenda(LUNDI.plusWeeks(1), LUNDI.plusWeeks(2));
        assertEquals(8, semaine.size());
        assertTrue(semaine.stream().allMatch(c -> c.statut() == StatutCreneau.LIBRE && "Cardiologie".equals(c.lieu())));
    }

    @Test
    void plagesChevauchantesRefuseesMaisAutresJoursAcceptes() {
        ctx.agenda.ajouterPlage(DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(12, 0), 30, lieu, null, null);
        assertThrows(RegleMetierException.class, () ->
                ctx.agenda.ajouterPlage(DayOfWeek.MONDAY, LocalTime.of(11, 0), LocalTime.of(13, 0), 20, lieu, null, null));
        ctx.agenda.ajouterPlage(DayOfWeek.MONDAY, LocalTime.of(14, 0), LocalTime.of(17, 0), 20, 2, null, null);
        ctx.agenda.ajouterPlage(DayOfWeek.TUESDAY, LocalTime.of(8, 0), LocalTime.of(12, 0), 30, lieu, null, null);
        assertEquals(3, ctx.agenda.mesPlages().size());
    }

    @Test
    void plageTropCourteOuDureeInterditeRefusee() {
        assertThrows(RegleMetierException.class, () ->
                ctx.agenda.ajouterPlage(DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(8, 20), 30, lieu, null, null));
        assertThrows(RuntimeException.class, () ->
                ctx.agenda.ajouterPlage(DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(12, 0), 7, lieu, null, null));
    }

    @Test
    void desactiverUnePlageGardeLesCreneauxReservesEtPermetUneNouvelleDuree() throws Exception {
        var p = ctx.agenda.ajouterPlage(DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(12, 0), 30, lieu, null, null);
        long reserve = creneau("2026-10-12 08:30:00");
        reserver(reserve);

        var d = ctx.agenda.desactiverPlage(p.plageId());
        assertEquals(1, d.rendezVousConserves());
        assertEquals(5 + 7 * 8 - 1, d.creneauxRetires());
        assertEquals("RESERVE", BaseDeTest.texte("SELECT statut FROM creneau WHERE id = " + reserve));

        // Nouvelle plage en 20 min : régénère aux mêmes heures (créneaux supprimés non bloquants),
        // sans chevaucher le créneau réservé 08h30-09h00
        ctx.agenda.ajouterPlage(DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(12, 0), 20, lieu, null, null);
        List<CaseAgenda> lundi = ctx.agenda.agenda(LocalDate.of(2026, 10, 12), LocalDate.of(2026, 10, 13));
        assertTrue(lundi.stream().anyMatch(c -> c.debut().toLocalTime().equals(LocalTime.of(8, 0)) && c.statut() == StatutCreneau.LIBRE));
        for (int i = 0; i < lundi.size(); i++) {
            for (int j = i + 1; j < lundi.size(); j++) {
                CaseAgenda a = lundi.get(i), b = lundi.get(j);
                assertTrue(!a.debut().isBefore(b.fin()) || !b.debut().isBefore(a.fin()), "chevauchement " + a + " / " + b);
            }
        }
        assertTrue(lundi.stream().anyMatch(c -> c.creneauId() == reserve && c.patient().equals("Awa Fall")));
    }

    @Test
    void bloquerEtDebloquerUnCreneau() throws Exception {
        ctx.agenda.ajouterPlage(DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(12, 0), 30, lieu, null, null);
        long id = creneau("2026-10-12 10:00:00");
        ctx.agenda.bloquerCreneau(id, "Réunion de service");
        assertEquals("BLOQUE", BaseDeTest.texte("SELECT statut FROM creneau WHERE id = " + id));
        assertThrows(RegleMetierException.class, () -> ctx.agenda.bloquerCreneau(id, null), "déjà bloqué");
        ctx.agenda.debloquerCreneau(id);
        assertEquals("LIBRE", BaseDeTest.texte("SELECT statut FROM creneau WHERE id = " + id));

        long reserve = creneau("2026-10-12 10:30:00");
        reserver(reserve);
        RegleMetierException e = assertThrows(RegleMetierException.class, () -> ctx.agenda.bloquerCreneau(reserve, null));
        assertTrue(e.getMessage().contains("réservé"));
    }

    @Test
    void unMedecinNeTouchePasALAgendaDUnAutre() throws Exception {
        ctx.agenda.ajouterPlage(DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(12, 0), 30, lieu, null, null);
        long id = creneau("2026-10-12 10:00:00");
        ctx.auth.deconnecter();
        ctx.auth.connecter("dr2@test.sn", MDP);
        assertThrows(AccesRefuseException.class, () -> ctx.agenda.bloquerCreneau(id, null));
        assertEquals(0, ctx.agenda.agenda(LUNDI, LUNDI.plusWeeks(2)).size());
    }

    @Test
    void lAccueilNeModifiePasLAgendaDesMedecins() {
        ctx.auth.deconnecter();
        ctx.auth.connecter("accueil@test.sn", MDP);
        assertThrows(AccesRefuseException.class, () -> ctx.agenda.mesPlages());
    }

    @Test
    void creneauExceptionnelSansChevauchement() throws Exception {
        ctx.agenda.ajouterPlage(DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(12, 0), 30, lieu, null, null);
        assertThrows(RegleMetierException.class, () ->
                ctx.agenda.ouvrirCreneauExceptionnel(LocalDate.of(2026, 10, 12), LocalTime.of(11, 45), 30, lieu), "chevauche 11h30");
        long id = ctx.agenda.ouvrirCreneauExceptionnel(LocalDate.of(2026, 10, 12), LocalTime.of(12, 0), 30, lieu);
        assertTrue(ctx.agenda.agenda(LocalDate.of(2026, 10, 12), LocalDate.of(2026, 10, 13)).stream()
                .anyMatch(c -> c.creneauId() == id && c.exceptionnel()));
        assertThrows(RegleMetierException.class, () ->
                ctx.agenda.ouvrirCreneauExceptionnel(LUNDI, LocalTime.of(8, 0), 30, lieu), "passé");
    }

    @Test
    void creneauxExceptionnelsSimultanesUnSeulPasse() throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch depart = new CountDownLatch(1);
        Callable<Boolean> essai = () -> {
            depart.await();
            try {
                ctx.agenda.ouvrirCreneauExceptionnel(LocalDate.of(2026, 10, 14), LocalTime.of(15, 0), 30, lieu);
                return true;
            } catch (RegleMetierException e) {
                return false;
            }
        };
        Future<Boolean> a = pool.submit(essai);
        Future<Boolean> b = pool.submit(() -> {
            depart.await();
            try {
                ctx.agenda.ouvrirCreneauExceptionnel(LocalDate.of(2026, 10, 14), LocalTime.of(15, 15), 30, lieu);
                return true;
            } catch (RegleMetierException e) {
                return false;
            }
        });
        depart.countDown();
        assertEquals(1, (a.get() ? 1 : 0) + (b.get() ? 1 : 0), "le verrou médecin sérialise : un seul créneau");
        pool.shutdown();
        assertEquals(1, BaseDeTest.compter("SELECT COUNT(*) FROM creneau WHERE debut >= '2026-10-14 15:00' AND debut < '2026-10-14 16:00'"));
    }

    @Test
    void absenceBloqueLesCreneauxEtReprogrammeLesRendezVous() throws Exception {
        ctx.agenda.ajouterPlage(DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(12, 0), 30, lieu, null, null);
        long reserve = creneau("2026-10-12 09:00:00");
        reserver(reserve);

        LocalDateTime debut = LocalDate.of(2026, 10, 12).atStartOfDay();
        LocalDateTime fin = LocalDate.of(2026, 10, 13).atStartOfDay();
        var apercu = ctx.agenda.apercuIndisponibilite(debut, fin);
        assertEquals(7, apercu.creneauxLibres());
        assertEquals(1, apercu.rendezVous().size());

        var r = ctx.agenda.declarerIndisponibilite(debut, fin, TypeIndisponibilite.MISSION, "Congrès à Dakar");
        assertEquals(1, r.rendezVousAReprogrammer());
        assertEquals(8, r.creneauxBloques());
        assertEquals("A_REPROGRAMMER", BaseDeTest.texte("SELECT statut FROM rendez_vous"));
        assertEquals(null, BaseDeTest.texte("SELECT creneau_actif_id FROM rendez_vous"));
        assertEquals("2026-10-27 00:00:00", BaseDeTest.texte("SELECT prioritaire_jusqua FROM rendez_vous"));
        assertEquals(8, BaseDeTest.compter("SELECT COUNT(*) FROM creneau WHERE statut = 'BLOQUE' AND debut >= '2026-10-12' AND debut < '2026-10-13'"));

        // Le patient est prévenu par email (sa préférence), sans le motif interne
        new NotificationWorker(ctx.tx, ctx.notificationsRepo, boite, horloge, null).cycle();
        var email = boite.envoyes().stream().filter(m -> m.destinataire().equals("patiente@test.sn")).findFirst().orElseThrow();
        assertTrue(email.texte().contains("Ne vous déplacez pas"));
        assertTrue(!email.texte().contains("Congrès"), "le motif de l'absence reste interne");

        // Les créneaux ne sont pas débloquables un par un ; annuler l'absence les rouvre
        assertThrows(RegleMetierException.class, () -> ctx.agenda.debloquerCreneau(reserve));
        assertEquals(8, ctx.agenda.annulerIndisponibilite(r.indisponibiliteId()));
        assertEquals(8, BaseDeTest.compter("SELECT COUNT(*) FROM creneau WHERE statut = 'LIBRE' AND debut >= '2026-10-12' AND debut < '2026-10-13'"));
    }

    @Test
    void generationRespecteLesAbsencesDejaDeclarees() throws Exception {
        ctx.agenda.declarerIndisponibilite(LocalDate.of(2026, 10, 19).atStartOfDay(), LocalDate.of(2026, 10, 20).atStartOfDay(),
                TypeIndisponibilite.CONGE, null);
        ctx.agenda.ajouterPlage(DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(12, 0), 30, lieu, null, null);
        assertEquals(8, BaseDeTest.compter("SELECT COUNT(*) FROM creneau WHERE statut = 'BLOQUE' AND debut >= '2026-10-19' AND debut < '2026-10-20'"));
    }

    @Test
    void lesJoursPassentLaGenerationAvance() throws Exception {
        ctx.agenda.ajouterPlage(DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(12, 0), 30, lieu, null, null);
        horloge.avancer(Duration.ofDays(7));
        assertEquals(8, ctx.agenda.genererPourTous(), "un nouveau lundi entre dans l'horizon");
    }
}
