package ma.repairflow.repair;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Lit la configuration : variable d'environnement, puis .env, puis .env.example. */
public final class Config {

    private static final Properties FILE = load();

    private Config() {
    }

    private static Properties load() {
        Properties properties = new Properties();
        // Les derniers fichiers lus sont prioritaires.
        for (String name : new String[] { "../.env.example", ".env.example", "../.env", ".env" }) {
            Path path = Path.of(name);
            if (Files.isRegularFile(path)) {
                try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                    properties.load(reader);
                } catch (IOException e) {
                    System.err.println("Fichier illisible : " + path);
                }
            }
        }
        return properties;
    }

    public static String get(String key) {
        String value = System.getenv(key);
        if (value == null || value.isBlank()) {
            value = FILE.getProperty(key);
        }
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Variable manquante : " + key + " (voir .env.example)");
        }
        return value.trim();
    }

    /** DB_URL est fournie par le conteneur "dev" ; sinon elle est construite pour le PC. */
    public static String databaseUrl() {
        String url = System.getenv("DB_URL");
        if (url != null && !url.isBlank()) {
            return url;
        }
        return "jdbc:mysql://" + get("DB_HOST") + ":" + get("DB_PORT") + "/" + get("DB_NAME")
                + "?useSSL=false&allowPublicKeyRetrieval=true";
    }
}
