package com.gestionstock;

import com.gestionstock.util.DatabaseConnection;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Classe utilitaire pour tester la connexion à la base de données
 * et afficher l'erreur exacte en cas d'échec.
 */
public class ConnectionTest {
    public static void main(String[] args) {
        System.out.println("Tentative de connexion à la base de données...");
        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn != null && !conn.isClosed()) {
                System.out.println("=========================================");
                System.out.println("SUCCÈS : Connexion établie avec succès !");
                System.out.println("=========================================");
            }
        } catch (SQLException e) {
            System.err.println("=========================================");
            System.err.println("ÉCHEC DE LA CONNEXION !");
            System.err.println("Code d'erreur SQL : " + e.getErrorCode());
            System.err.println("État SQL : " + e.getSQLState());
            System.err.println("Message d'erreur : " + e.getMessage());
            System.err.println("=========================================");
            e.printStackTrace();
        }
    }
}
