package com.gestionstock.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Utilitaire de gestion de la connexion à la base de données MySQL.
 */
public class DatabaseConnection {
    private static String url;
    private static String user;
    private static String password;

    static {
        Properties props = new Properties();
        try (InputStream input = DatabaseConnection.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (input != null) {
                props.load(input);
                url = props.getProperty("db.url");
                user = props.getProperty("db.user");
                password = props.getProperty("db.password");
            } else {
                // Valeurs par défaut si le fichier n'est pas trouvé
                url = "jdbc:mysql://127.0.0.1:3306/gestion_stock?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
                user = "root";
                password = "";
            }
            // Charger explicitement le driver JDBC MySQL
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        }
    }

    /**
     * Retourne une nouvelle connexion à la base de données.
     * @return Connection JDBC
     * @throws SQLException Si la connexion échoue
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }
}
