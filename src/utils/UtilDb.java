package utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;

public class UtilDb {
    public static Connection getConnect() throws Exception {
        Connection connection = null;
        try {
            PropertiesLoader loader = PropertiesLoader.getInstance();
            Properties properties = loader.getProperties();

            String pasw = properties.getProperty("properties.password");
            String user = properties.getProperty("properties.user");
            String url  = properties.getProperty("properties.url");

            if (url != null) {
                url = url.trim();
            }
            if (user != null) {
                user = user.trim();
            }
            if (pasw != null) {
                pasw = pasw.trim();
            }

            Class.forName("org.postgresql.Driver");

            connection = DriverManager.getConnection(url,user,pasw);

        } catch (Exception e) {
            throw e;
        }
        return connection;
    }
}
