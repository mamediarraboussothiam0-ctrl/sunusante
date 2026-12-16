package sn.sunusante;

import sn.sunusante.config.Configuration;
import sn.sunusante.db.BaseDeDonnees;
import sn.sunusante.db.Sql;
import sn.sunusante.db.TransactionManager;
import sn.sunusante.notification.CanalEmail;
import sn.sunusante.notification.CanalSms;
import sn.sunusante.notification.ConsoleEmailSender;
import sn.sunusante.notification.ConsoleSmsSender;
import sn.sunusante.notification.NotificationService;
import sn.sunusante.notification.NotificationWorker;
import sn.sunusante.notification.OrangeSmsSender;
import sn.sunusante.notification.SmtpEmailSender;
import sn.sunusante.repository.AdminRepository;
import sn.sunusante.repository.AgendaRepository;
import sn.sunusante.repository.AuditRepository;
import sn.sunusante.repository.CodeVerificationRepository;
import sn.sunusante.repository.CompteRepository;
import sn.sunusante.repository.ConsultationRepository;
import sn.sunusante.repository.DossierRepository;
import sn.sunusante.repository.NotificationRepository;
import sn.sunusante.repository.ParametreRepository;
import sn.sunusante.repository.PatientRepository;
import sn.sunusante.repository.RendezVousRepository;
import sn.sunusante.security.CodesUsageUnique;
import sn.sunusante.security.ControleAcces;
import sn.sunusante.security.PasswordHasher;
import sn.sunusante.security.PolitiqueMotDePasse;
import sn.sunusante.security.SessionCourante;
import sn.sunusante.service.AdminService;
import sn.sunusante.service.AgendaService;
import sn.sunusante.service.AppelsService;
import sn.sunusante.service.AuditService;
import sn.sunusante.service.AuthService;
import sn.sunusante.service.CodeService;
import sn.sunusante.service.ConsultationService;
import sn.sunusante.service.ParametreService;
import sn.sunusante.service.PatientService;
import sn.sunusante.service.RappelService;
import sn.sunusante.service.ReservationService;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;

/**
 * Assemblage de l'application (injection de dépendances manuelle, sans framework). Toute la construction
 * des objets est ici : les écrans reçoivent les services dont ils ont besoin, rien de plus.
 */
public final class Contexte implements AutoCloseable {

    public static final ZoneId DAKAR = ZoneId.of("Africa/Dakar");

    public final Configuration config;
    public final Clock horloge;
    public final BaseDeDonnees base;
    public final TransactionManager tx;
    public final SessionCourante session = new SessionCourante();
    public final CanalEmail canalEmail;
    public final CanalSms canalSms;

    public final CompteRepository comptes;
    public final PatientRepository patients;
    public final DossierRepository dossiers;
    public final NotificationRepository notificationsRepo;

    public final AuditService audit;
    public final ControleAcces controle;
    public final ParametreService parametres;
    public final NotificationService notifications;
    public final PolitiqueMotDePasse politique;
    public final CodeService codes;
    public final AuthService auth;
    public final PatientService patientsAccueil;
    public final AgendaService agenda;
    public final ReservationService reservation;
    public final AppelsService appels;
    public final RappelService rappels;
    public final ConsultationService consultations;
    public final AdminService admin;

    private volatile LocalDate derniereTacheQuotidienne;

    private NotificationWorker worker;

    public Contexte(Configuration config, Clock horloge, BaseDeDonnees base, CanalEmail canalEmail) {
        this.config = config;
        this.horloge = horloge;
        this.base = base;
        this.canalEmail = canalEmail;
        this.canalSms = canalSms(config);
        this.tx = new TransactionManager(base.source());
        Sql sql = new Sql(tx);

        this.comptes = new CompteRepository(sql);
        this.patients = new PatientRepository(sql);
        this.dossiers = new DossierRepository(sql);
        this.notificationsRepo = new NotificationRepository(sql);
        RendezVousRepository rendezVous = new RendezVousRepository(sql);
        ConsultationRepository consultationsRepo = new ConsultationRepository(sql);

        this.audit = new AuditService(new AuditRepository(base.source()), session);
        this.controle = new ControleAcces(session, audit);
        this.parametres = new ParametreService(tx, new ParametreRepository(sql));
        this.notifications = new NotificationService(notificationsRepo, horloge,
                () -> parametres.entier(ParametreService.SMS_MAX_JOUR, 3));
        this.politique = new PolitiqueMotDePasse();
        PasswordHasher hasher = new PasswordHasher(config.entier("securite.bcrypt.cout", 12));
        this.codes = new CodeService(new CodeVerificationRepository(sql),
                new CodesUsageUnique(config.obligatoire("securite.cle_hmac")), parametres, horloge);
        this.auth = new AuthService(tx, comptes, codes, notifications, hasher, politique, parametres, session, audit, horloge);
        this.patientsAccueil = new PatientService(tx, patients, dossiers, notifications, controle, audit, horloge);
        this.agenda = new AgendaService(tx, new AgendaRepository(sql), notifications, parametres, controle, audit, horloge);
        this.reservation = new ReservationService(tx, rendezVous, notifications, parametres, controle, audit, horloge);
        this.appels = new AppelsService(tx, notificationsRepo, controle, audit, horloge);
        this.rappels = new RappelService(tx, rendezVous, notifications, parametres, horloge);
        this.consultations = new ConsultationService(tx, consultationsRepo, rendezVous, patients, dossiers,
                notifications, parametres, controle, audit, horloge);
        this.admin = new AdminService(tx, new AdminRepository(sql), comptes, notifications, parametres, controle, audit, horloge);
    }

    /** Contexte de production : configuration des fichiers, horloge de Dakar, canaux email et SMS configurés. */
    public static Contexte demarrer() {
        Configuration config = Configuration.charger();
        return new Contexte(config, Clock.system(DAKAR), BaseDeDonnees.depuis(config), canalEmail(config));
    }

    /** Minutes d'inactivité avant déconnexion automatique (paramètre securite.inactivite_minutes). */
    public int inactiviteMinutes() {
        try {
            return parametres.entier(ParametreService.INACTIVITE_MIN, 15);
        } catch (RuntimeException e) {
            return 15;
        }
    }

    public static CanalEmail canalEmail(Configuration config) {
        String mode = config.texte("email.mode", "console");
        if ("smtp".equalsIgnoreCase(mode)) {
            return new SmtpEmailSender(config);
        }
        if ("production".equalsIgnoreCase(config.texte("app.environnement", "developpement"))) {
            throw new IllegalStateException("email.mode=console est interdit en production (les codes seraient affichés).");
        }
        return new ConsoleEmailSender();
    }

    /**
     * {@code sms.mode} : console (par défaut : les SMS sont écrits dans le journal, idéal pour une démonstration),
     * orange (envoi réel par l'API SMS d'Orange Sénégal) ou desactive.
     */
    public static CanalSms canalSms(Configuration config) {
        String mode = config.texte("sms.mode", "console");
        if ("orange".equalsIgnoreCase(mode)) {
            return new OrangeSmsSender(config);
        }
        if ("desactive".equalsIgnoreCase(mode)) {
            return CanalSms.DESACTIVE;
        }
        return new ConsoleSmsSender();
    }

    public NotificationWorker demarrerWorker() {
        worker = new NotificationWorker(tx, notificationsRepo, canalEmail, canalSms, horloge, this::tachesSysteme);
        notifications.brancherWorker(worker);
        worker.demarrer(config.entier("notification.worker.intervalle.secondes", 30));
        return worker;
    }

    /**
     * Travaux système une fois par jour (au premier cycle du worker puis à chaque changement de date) :
     * génération des créneaux sur l'horizon. Idempotent : plusieurs postes peuvent l'exécuter sans doublon.
     */
    void tacheQuotidienne() {
        LocalDate aujourdhui = LocalDate.now(horloge);
        if (aujourdhui.equals(derniereTacheQuotidienne)) {
            return;
        }
        agenda.genererPourTous();
        rappels.marquerAbsences();
        derniereTacheQuotidienne = aujourdhui;
    }

    /** Avant chaque cycle d'envoi : travaux quotidiens puis planification des rappels. */
    public void tachesSysteme() {
        tacheQuotidienne();
        rappels.planifier();
    }

    @Override
    public void close() {
        if (worker != null) {
            worker.close();
        }
        base.close();
    }
}
