package com.gestionstock.dao.impl;

import com.gestionstock.dao.AdministrateurDAO;
import com.gestionstock.model.Administrateur;
import com.gestionstock.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class AdministrateurDAOImpl implements AdministrateurDAO {

    @Override
    public Administrateur findById(int id) throws SQLException {
        String sql = "SELECT * FROM ADMINISTRATEUR WHERE id_admin = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToAdmin(rs);
                }
            }
        }
        return null;
    }

    @Override
    public Administrateur findByEmail(String email) throws SQLException {
        String sql = "SELECT * FROM ADMINISTRATEUR WHERE email = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToAdmin(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<Administrateur> findAll() throws SQLException {
        List<Administrateur> list = new ArrayList<>();
        String sql = "SELECT * FROM ADMINISTRATEUR";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapResultSetToAdmin(rs));
            }
        }
        return list;
    }

    @Override
    public boolean insert(Administrateur admin) throws SQLException {
        String sql = "INSERT INTO ADMINISTRATEUR (nom, prenom, email, mot_de_passe, actif) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, admin.getNom());
            ps.setString(2, admin.getPrenom());
            ps.setString(3, admin.getEmail());
            ps.setString(4, admin.getMotDePasse());
            ps.setBoolean(5, admin.isActif());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean update(Administrateur admin) throws SQLException {
        String sql = "UPDATE ADMINISTRATEUR SET nom = ?, prenom = ?, email = ?, mot_de_passe = ?, actif = ? WHERE id_admin = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, admin.getNom());
            ps.setString(2, admin.getPrenom());
            ps.setString(3, admin.getEmail());
            ps.setString(4, admin.getMotDePasse());
            ps.setBoolean(5, admin.isActif());
            ps.setInt(6, admin.getIdAdmin());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean updateDerniereConnexion(int idAdmin) throws SQLException {
        String sql = "UPDATE ADMINISTRATEUR SET derniere_connexion = CURRENT_TIMESTAMP WHERE id_admin = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idAdmin);
            return ps.executeUpdate() > 0;
        }
    }

    private Administrateur mapResultSetToAdmin(ResultSet rs) throws SQLException {
        Administrateur admin = new Administrateur();
        admin.setIdAdmin(rs.getInt("id_admin"));
        admin.setNom(rs.getString("nom"));
        admin.setPrenom(rs.getString("prenom"));
        admin.setEmail(rs.getString("email"));
        admin.setMotDePasse(rs.getString("mot_de_passe"));
        admin.setActif(rs.getBoolean("actif"));
        
        Timestamp creationTs = rs.getTimestamp("date_creation");
        if (creationTs != null) {
            admin.setDateCreation(creationTs.toLocalDateTime());
        }
        
        Timestamp connexionTs = rs.getTimestamp("derniere_connexion");
        if (connexionTs != null) {
            admin.setDerniereConnexion(connexionTs.toLocalDateTime());
        }
        return admin;
    }
}
