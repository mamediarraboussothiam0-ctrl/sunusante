package sn.sunusante.support;

import org.junit.jupiter.api.Assumptions;
import sn.sunusante.Contexte;
import sn.sunusante.config.Configuration;
import sn.sunusante.db.BaseDeDonnees;
import sn.sunusante.db.ScriptSql;
import sn.sunusante.notification.ConsoleEmailSender;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.Properties;

/**
 * Base MySQL de test {@code sunusante_test}, recréée à partir des scripts de {@code database/}.
 * Si MySQL n'est pas démarré, les tests d'intégration sont IGNORÉS (pas en échec).
 * Connexion administrateur : variables SUNU_TEST_DB_URL / SUNU_TEST_DB_USER / SUNU_TEST_DB_PASSWORD
 * (par défaut, root sans mot de passe de XAMPP en local).
 */
public final class BaseDeTest {

    public static final String BASE = "sunusante_test";
    private static final String SERVEUR = env("SUNU_TEST_DB_URL", "jdbc:mysql://localhost:3306/");
    private static final String UTILISATEUR = env("SUNU_TEST_DB_USER", "root");
    private static final String MOT_DE_PASSE = env("SUNU_TEST_DB_PASSWORD", "");
    private static final String OPTIONS = "?serverTimezone=Africa/Dakar&characterEncoding=UTF-8&useSSL=false&allowPublicKeyRetrieval=true";

    private BaseDeTest() {
    }

    /** Recrée la base et retourne un contexte applicatif complet branché dessus. */
    public static Contexte nouveauContexte(HorlogeTest horloge, ConsoleEmailSender email) {
        recreer();
        return contexteSansRecreer(horloge, email);
    }

    /** Second « poste » branché sur la même base (tests de concurrence entre utilisateurs). */
    public static Contexte contexteSansRecreer(HorlogeTest horloge, ConsoleEmailSender email) {
        return contexteSansRecreer(horloge, email, new Properties());
    }

    /** @param supplement propriétés de configuration propres à un test (ex. securite.2fa.obligatoire=true) */
    public static Contexte contexteSansRecreer(HorlogeTest horloge, ConsoleEmailSender email, Properties supplement) {
        Properties p = new Properties();
        p.setProperty("db.url", SERVEUR + BASE + OPTIONS);
        p.setProperty("db.user", UTILISATEUR);
        p.setProperty("db.password", MOT_DE_PASSE);
        p.setProperty("db.pool.taille", "5");
        p.setProperty("securite.cle_hmac", "cle-hmac-de-test-non-secrete-123456");
        p.setProperty("securite.bcrypt.cout", "4"); // rapide en test ; 12 en production
        p.setProperty("sms.mode", "console");
        p.putAll(supplement);
        Configuration config = Configuration.depuis(p);
        BaseDeDonnees base = BaseDeDonnees.depuis(config);
        return new Contexte(config, horloge, base, email);
    }

    public static void recreer() {
        try (Connection c = DriverManager.getConnection(SERVEUR + OPTIONS, UTILISATEUR, MOT_DE_PASSE);
             Statement st = c.createStatement()) {
            st.execute("DROP DATABASE IF EXISTS " + BASE);
            st.execute("CREATE DATABASE " + BASE + " CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
            c.setCatalog(BASE);
            ScriptSql.executer(c, lire("database/01_schema.sql"));
            ScriptSql.executer(c, lire("database/02_donnees_reference.sql"));
        } catch (SQLException e) {
            Assumptions.abort("MySQL indisponible (" + e.getMessage() + ") : tests d'intégration ignorés. Démarrer XAMPP.");
        }
    }

    /** Exécute du SQL brut en administrateur (préparation de données, vérifications). */
    public static void sql(String... instructions) throws SQLException {
        try (Connection c = DriverManager.getConnection(SERVEUR + BASE + OPTIONS, UTILISATEUR, MOT_DE_PASSE);
             Statement st = c.createStatement()) {
            for (String i : instructions) {
                st.execute(i);
            }
        }
    }

    public static long compter(String requete) throws SQLException {
        try (Connection c = DriverManager.getConnection(SERVEUR + BASE + OPTIONS, UTILISATEUR, MOT_DE_PASSE);
             Statement st = c.createStatement();
             var rs = st.executeQuery(requete)) {
            rs.next();
            return rs.getLong(1);
        }
    }

    public static String texte(String requete) throws SQLException {
        try (Connection c = DriverManager.getConnection(SERVEUR + BASE + OPTIONS, UTILISATEUR, MOT_DE_PASSE);
             Statement st = c.createStatement();
             var rs = st.executeQuery(requete)) {
            return rs.next() ? rs.getString(1) : null;
        }
    }

    public static HorlogeTest horloge() {
        return new HorlogeTest(LocalDateTime.of(2026, 10, 5, 9, 0));
    }

    private static String lire(String chemin) {
        try {
            return Files.readString(Path.of(chemin), StandardCharsets.UTF_8);
        } catch (java.io.IOException e) {
            throw new IllegalStateException("Script introuvable : " + chemin, e);
        }
    }

    private static String env(String cle, String defaut) {
        String v = System.getenv(cle);
        return v == null || v.isBlank() ? defaut : v;
    }
}
