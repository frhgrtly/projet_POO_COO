package service;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * Fournit les connexions JDBC.
 * Par défaut : base H2 embarquée (dossier data/), créée automatiquement, rien à installer.
 * Si config/db.properties existe : on utilise la base indiquée (ex. MySQL).
 */
public final class DatabaseConnection {

    private static final String CONFIG_FILE = "config/db.properties";
    private static final String H2_URL = "jdbc:h2:./data/parkgreen;MODE=MySQL;DATABASE_TO_LOWER=TRUE;AUTO_SERVER=TRUE";
    private static Properties props;
    private static boolean initialisee;

    private DatabaseConnection() {}

    private static synchronized Properties config() throws SQLException {
        if (props == null) {
            Properties p = new Properties();
            if (Files.exists(Path.of(CONFIG_FILE))) {
                try (FileInputStream in = new FileInputStream(CONFIG_FILE)) {
                    p.load(in);
                } catch (IOException e) {
                    throw new SQLException("Impossible de lire " + CONFIG_FILE, e);
                }
            } else {
                p.setProperty("db.url", H2_URL);
                p.setProperty("db.user", "sa");
            }
            props = p;
        }
        return props;
    }

    /** Ouvre une nouvelle connexion. À fermer par l'appelant (try-with-resources). */
    public static Connection getConnection() throws SQLException {
        Properties p = config();
        String url = p.getProperty("db.url");
        Connection c = DriverManager.getConnection(
                url, p.getProperty("db.user"), p.getProperty("db.password", ""));
        if (url.startsWith("jdbc:h2:")) {
            try {
                initialiser(c);
            } catch (SQLException e) {
                c.close();
                throw e;
            }
        }
        return c;
    }

    /** Au premier accès : crée les tables, puis les données de démonstration si la base est vide. */
    private static synchronized void initialiser(Connection c) throws SQLException {
        if (initialisee) {
            return;
        }
        try (Statement st = c.createStatement()) {
            st.execute("RUNSCRIPT FROM 'classpath:/db/schema.sql' CHARSET 'UTF-8'");
            boolean vide;
            try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM utilisateur")) {
                rs.next();
                vide = rs.getInt(1) == 0;
            }
            if (vide) {
                st.execute("RUNSCRIPT FROM 'classpath:/db/data.sql' CHARSET 'UTF-8'");
            }
        }
        initialisee = true;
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