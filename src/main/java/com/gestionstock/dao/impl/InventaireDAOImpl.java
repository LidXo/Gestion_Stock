package com.gestionstock.dao.impl;

import com.gestionstock.dao.InventaireDAO;
import com.gestionstock.model.Administrateur;
import com.gestionstock.model.Inventaire;
import com.gestionstock.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class InventaireDAOImpl implements InventaireDAO {

    @Override
    public int insert(Inventaire inventaire) throws SQLException {
        String sql = "INSERT INTO INVENTAIRE (intitule, id_admin, statut, observation, date_inventaire) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, inventaire.getIntitule());
            ps.setInt(2, inventaire.getAdministrateur().getIdAdmin());
            ps.setString(3, inventaire.getStatut().name());
            ps.setString(4, inventaire.getObservation());
            ps.setDate(5, Date.valueOf(inventaire.getDateInventaire()));
            
            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        int id = rs.getInt(1);
                        inventaire.setIdInventaire(id);
                        return id;
                    }
                }
            }
        }
        return -1;
    }

    @Override
    public boolean update(Inventaire inventaire) throws SQLException {
        String sql = "UPDATE INVENTAIRE SET intitule = ?, observation = ?, date_inventaire = ? WHERE id_inventaire = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, inventaire.getIntitule());
            ps.setString(2, inventaire.getObservation());
            ps.setDate(3, Date.valueOf(inventaire.getDateInventaire()));
            ps.setInt(4, inventaire.getIdInventaire());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean updateStatut(int idInventaire, String statut, String observation) throws SQLException {
        String sql = "UPDATE INVENTAIRE SET statut = ?, observation = ? WHERE id_inventaire = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, statut);
            ps.setString(2, observation);
            ps.setInt(3, idInventaire);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Inventaire findById(int id) throws SQLException {
        String sql = "SELECT i.*, a.nom, a.prenom FROM INVENTAIRE i JOIN ADMINISTRATEUR a ON i.id_admin = a.id_admin WHERE i.id_inventaire = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToInventaire(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<Inventaire> findAll() throws SQLException {
        List<Inventaire> list = new ArrayList<>();
        String sql = "SELECT i.*, a.nom, a.prenom FROM INVENTAIRE i JOIN ADMINISTRATEUR a ON i.id_admin = a.id_admin ORDER BY i.date_inventaire DESC, i.id_inventaire DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapResultSetToInventaire(rs));
            }
        }
        return list;
    }

    private Inventaire mapResultSetToInventaire(ResultSet rs) throws SQLException {
        Inventaire inv = new Inventaire();
        inv.setIdInventaire(rs.getInt("id_inventaire"));
        inv.setIntitule(rs.getString("intitule"));
        inv.setStatut(Inventaire.StatutInventaire.valueOf(rs.getString("statut")));
        inv.setObservation(rs.getString("observation"));
        inv.setDateInventaire(rs.getDate("date_inventaire").toLocalDate());

        Administrateur a = new Administrateur();
        a.setIdAdmin(rs.getInt("id_admin"));
        a.setNom(rs.getString("nom"));
        a.setPrenom(rs.getString("prenom"));
        inv.setAdministrateur(a);

        return inv;
    }
}
