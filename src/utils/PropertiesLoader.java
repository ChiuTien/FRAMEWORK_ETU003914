package utils;

import java.io.InputStream;
import java.util.Properties;

public class PropertiesLoader {
    private static PropertiesLoader propertiesLoader;
    private Properties properties;

    private PropertiesLoader() {
        try {
            this.properties = new Properties();
            InputStream input = Thread.currentThread().getContextClassLoader().getResourceAsStream("application.properties");
            if(input == null) {
                throw new IllegalStateException("Fichier de propriete non trouver");
            }
            try (InputStream fichier = input) {
                this.properties.load(fichier);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static PropertiesLoader getInstance() {
        if(propertiesLoader == null) {
            propertiesLoader = new PropertiesLoader();
        }
        return propertiesLoader;
    }

    public Properties getProperties() {
        return this.properties;
    }
}
