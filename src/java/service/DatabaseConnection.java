package service;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Fournit les connexions JDBC. Les identifiants viennent de config/db.properties (non commité). */
public final class DatabaseConnection {

    private static final String CONFIG_FILE = "config/db.properties";
    private static Properties props;

    private DatabaseConnection() {}

    private static synchronized Properties config() throws SQLException {
        if (props == null) {
            Properties p = new Properties();
            try (FileInputStream in = new FileInputStream(CONFIG_FILE)) {
                p.load(in);
            } catch (IOException e) {
                throw new SQLException("Fichier " + CONFIG_FILE + " introuvable. Copie config/db.properties.example "
                        + "vers " + CONFIG_FILE + " et renseigne tes identifiants.", e);
            }
            props = p;
        }
        return props;
    }

    /** Ouvre une nouvelle connexion. À fermer par l'appelant (try-with-resources). */
    public static Connection getConnection() throws SQLException {
        Properties p = config();
        return DriverManager.getConnection(
                p.getProperty("db.url"),
                p.getProperty("db.user"),
                p.getProperty("db.password", ""));
    }

    /** Test rapide : lance cette classe pour vérifier la connexion. */
    public static void main(String[] args) {
        try (Connection c = getConnection()) {
            System.out.println("Connexion OK : " + c.getMetaData().getURL());
        } catch (SQLException e) {
            System.err.println("Connexion échouée : " + e.getMessage());
        }
    }
}