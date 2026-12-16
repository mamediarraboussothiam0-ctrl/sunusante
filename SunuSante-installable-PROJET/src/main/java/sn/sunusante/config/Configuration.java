package sn.sunusante.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;

/**
 * Configuration de l'application. Ordre de priorité (le premier trouvé gagne) :
 * <ol>
 *   <li>variable d'environnement {@code SUNU_<CLE>} (ex. {@code db.password} → {@code SUNU_DB_PASSWORD}) ;</li>
 *   <li>{@code config/application.local.properties} (secrets locaux, ignoré par Git) ;</li>
 *   <li>{@code config/application.properties} (valeurs par défaut, versionné, sans secret).</li>
 * </ol>
 * Le dossier de configuration peut être changé avec {@code -Dsunusante.config=chemin}.
 */
public final class Configuration {

    private final Properties proprietes = new Properties();
    private final Map<String, String> environnement;

    Configuration(Properties base, Map<String, String> environnement) {
        this.proprietes.putAll(base);
        this.environnement = environnement;
    }

    public static Configuration charger() {
        Path dossier = Path.of(System.getProperty("sunusante.config", "config"));
        Properties p = new Properties();
        chargerClasspath(p, "/application.properties");
        chargerFichier(p, dossier.resolve("application.properties"));
        chargerFichier(p, dossier.resolve("application.local.properties"));
        return new Configuration(p, System.getenv());
    }

    /** Pour les tests : configuration explicite, sans environnement. */
    public static Configuration depuis(Properties p) {
        return new Configuration(p, Map.of());
    }

    private static void chargerClasspath(Properties p, String ressource) {
        try (InputStream in = Configuration.class.getResourceAsStream(ressource)) {
            if (in != null) {
                try (Reader r = new java.io.InputStreamReader(in, StandardCharsets.UTF_8)) {
                    p.load(r);
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Lecture impossible de " + ressource, e);
        }
    }

    private static void chargerFichier(Properties p, Path fichier) {
        if (!Files.isRegularFile(fichier)) {
            return;
        }
        try (Reader r = Files.newBufferedReader(fichier, StandardCharsets.UTF_8)) {
            Properties lu = new Properties();
            lu.load(r);
            // Les fichiers écrits par PowerShell commencent parfois par un BOM : on le retire des clés.
            lu.forEach((k, v) -> p.put(k.toString().replace("﻿", "").trim(), v.toString().trim()));
        } catch (IOException e) {
            throw new IllegalStateException("Lecture impossible de " + fichier, e);
        }
    }

    public Optional<String> valeur(String cle) {
        String env = environnement.get("SUNU_" + cle.toUpperCase().replace('.', '_'));
        if (env != null && !env.isBlank()) {
            return Optional.of(env.trim());
        }
        String v = proprietes.getProperty(cle);
        return (v == null || v.isBlank()) ? Optional.empty() : Optional.of(v.trim());
    }

    public String texte(String cle, String defaut) {
        return valeur(cle).orElse(defaut);
    }

    public String obligatoire(String cle) {
        return valeur(cle).orElseThrow(() -> new IllegalStateException(
                "Paramètre de configuration manquant : " + cle + " (fichier config/application.local.properties "
                        + "ou variable d'environnement SUNU_" + cle.toUpperCase().replace('.', '_') + ")"));
    }

    public int entier(String cle, int defaut) {
        return valeur(cle).map(Integer::parseInt).orElse(defaut);
    }

    public boolean booleen(String cle, boolean defaut) {
        return valeur(cle).map(Boolean::parseBoolean).orElse(defaut);
    }
}
