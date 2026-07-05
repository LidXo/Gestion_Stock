package com.gestionstock.dao.impl;

import com.gestionstock.dao.AlerteRuptureDAO;
import com.gestionstock.model.AlerteRupture;
import com.gestionstock.model.Produit;
import com.gestionstock.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class AlerteRuptureDAOImpl implements AlerteRuptureDAO {

    @Override
    public boolean insert(Connection conn, AlerteRupture alerte) throws SQLException {
        // Enregistrer une nouvelle alerte. Si une alerte active existe déjà pour ce produit, on ne la recrée pas
        String checkSql = "SELECT id_alerte FROM ALERTE_RUPTURE WHERE id_produit = ? AND statut = 'ACTIVE'";
        try (PreparedStatement checkPs = conn.prepareStatement(checkSql)) {
            checkPs.setInt(1, alerte.getProduit().getIdProduit());
            try (ResultSet rs = checkPs.executeQuery()) {
                if (rs.next()) {
                    return false; // Alerte déjà active
                }
            }
        }

        String sql = "INSERT INTO ALERTE_RUPTURE (id_produit, quantite_actuelle, seuil_declenche, statut, message) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, alerte.getProduit().getIdProduit());
            ps.setInt(2, alerte.getQuantiteActuelle());
            ps.setInt(3, alerte.getSeuilDeclenche());
            ps.setString(4, alerte.getStatut().name());
            ps.setString(5, alerte.getMessage());
            
            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        alerte.setIdAlerte(rs.getInt(1));
                    }
                }
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean resolveAlertesForProduit(Connection conn, int idProduit) throws SQLException {
        String sql = "UPDATE ALERTE_RUPTURE SET statut = 'RESOLUE', date_resolution = CURRENT_TIMESTAMP WHERE id_produit = ? AND statut = 'ACTIVE'";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idProduit);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public List<AlerteRupture> findActiveAlertes() throws SQLException {
        return findAlertes("SELECT a.*, p.reference, p.nom FROM ALERTE_RUPTURE a JOIN PRODUIT p ON a.id_produit = p.id_produit WHERE a.statut = 'ACTIVE' ORDER BY a.date_declenchement DESC");
    }

    @Override
    public List<AlerteRupture> findAll() throws SQLException {
        return findAlertes("SELECT a.*, p.reference, p.nom FROM ALERTE_RUPTURE a JOIN PRODUIT p ON a.id_produit = p.id_produit ORDER BY a.date_declenchement DESC");
    }

    private List<AlerteRupture> findAlertes(String sql) throws SQLException {
        List<AlerteRupture> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                AlerteRupture alerte = new AlerteRupture();
                alerte.setIdAlerte(rs.getInt("id_alerte"));
                alerte.setQuantiteActuelle(rs.getInt("quantite_actuelle"));
                alerte.setSeuilDeclenche(rs.getInt("seuil_declenche"));
                alerte.setStatut(AlerteRupture.StatutAlerte.valueOf(rs.getString("statut")));
                alerte.setMessage(rs.getString("message"));
                
                Timestamp decTs = rs.getTimestamp("date_declenchement");
                if (decTs != null) {
                    alerte.setDateDeclenchement(decTs.toLocalDateTime());
                }
                
                Timestamp resTs = rs.getTimestamp("date_resolution");
                if (resTs != null) {
                    alerte.setDateResolution(resTs.toLocalDateTime());
                }

                Produit p = new Produit();
                p.setIdProduit(rs.getInt("id_produit"));
                p.setReference(rs.getString("reference"));
                p.setNom(rs.getString("nom"));
                alerte.setProduit(p);

                list.add(alerte);
            }
        }
        return list;
    }
}
