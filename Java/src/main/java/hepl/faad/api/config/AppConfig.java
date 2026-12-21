package hepl.faad.api.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class AppConfig {
    private final Properties properties = new Properties();

    public AppConfig(String resourceName) {
        try (InputStream input = Thread.currentThread()
                .getContextClassLoader()
                .getResourceAsStream(resourceName)) {
            if (input == null) {
                throw new IllegalStateException("Fichier de configuration introuvable : " + resourceName);
            } properties.load(input);
        } catch (IOException e) {
            throw new IllegalStateException("Impossible de lire le fichier de configuration", e);
        }
    }

    public String getDbUrl()
    {
        return required("db.url");
    }

    public String getDbUser()
    {
        return required("db.user");
    }

    public String getDbPassword()
    {
        return required("db.password");
    }

    public int getHttpPort()
    {
        return positiveInt("http.port");
    }
    public int getHttpsPort()
    {
        return positiveInt("https.port");
    }

    public int getDbConnectionPoolSize()
    {
        return positiveInt("db.connectionPoolSize");
    }

    public int getHttpThreadPoolSize()
    {
        return positiveInt("http.threadPoolSize");
    }

    private String required(String key)
    {
        String value = properties.getProperty(key);

        if (value == null || value.isBlank())
        {
            throw new IllegalStateException("Propriete manquante : " + key);
        }

        return value.trim();
    }

    private int positiveInt(String key)
    {
        String value = required(key);

        try
        {
            int parsed = Integer.parseInt(value);

            if (parsed <= 0)
            {
                throw new IllegalStateException("La propriete " + key + " doit etre strictement positive");
            }

            return parsed;
        }
        catch (NumberFormatException e)
        {
            throw new IllegalStateException("La propriete " + key + " doit etre un entier", e);
        }
    }
}
