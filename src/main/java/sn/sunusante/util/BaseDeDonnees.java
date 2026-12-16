package sn.sunusante.util;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import sn.sunusante.util.Configuration;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

/** Pool de connexions MySQL (HikariCP). Changer de serveur = changer {@code db.url}. */
public final class BaseDeDonnees implements AutoCloseable {

    private final HikariDataSource source;

    public BaseDeDonnees(String url, String utilisateur, String motDePasse, int taillePool) {
        HikariConfig c = new HikariConfig();
        c.setJdbcUrl(url);
        c.setUsername(utilisateur);
        c.setPassword(motDePasse);
        c.setMaximumPoolSize(taillePool);
        c.setMinimumIdle(1);
        c.setPoolName("sunusante");
        // Échec rapide si MySQL est arrêté : l'interface affiche un message au lieu de se figer 30 s.
        c.setConnectionTimeout(5_000);
        c.setInitializationFailTimeout(-1);
        // Heure de Dakar = UTC+0 toute l'année : même horloge pour l'application et CURRENT_TIMESTAMP.
        c.setConnectionInitSql("SET time_zone = '+00:00'");
        c.addDataSourceProperty("cachePrepStmts", "true");
        c.addDataSourceProperty("useServerPrepStmts", "true");
        this.source = new HikariDataSource(c);
    }

    public static BaseDeDonnees depuis(Configuration config) {
        return new BaseDeDonnees(
                config.obligatoire("db.url"),
                config.obligatoire("db.user"),
                config.texte("db.password", ""),
                config.entier("db.pool.taille", 10));
    }

    public DataSource source() {
        return source;
    }

    /** Vérifie que la base répond (utilisé au démarrage pour un message clair). */
    public void verifierConnexion() throws SQLException {
        try (Connection c = source.getConnection()) {
            if (!c.isValid(3)) {
                throw new SQLException("Connexion MySQL invalide");
            }
        }
    }

    @Override
    public void close() {
        source.close();
    }
}
