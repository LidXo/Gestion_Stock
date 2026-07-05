package com.gestionstock.dao.impl;

import com.gestionstock.dao.CategorieDAO;
import com.gestionstock.model.Categorie;
import com.gestionstock.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CategorieDAOImpl implements CategorieDAO {

    @Override
    public Categorie findById(int id) throws SQLException {
        String sql = "SELECT * FROM CATEGORIE WHERE id_categorie = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToCategorie(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<Categorie> findAll() throws SQLException {
        List<Categorie> list = new ArrayList<>();
        String sql = "SELECT * FROM CATEGORIE ORDER BY nom_categorie";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapResultSetToCategorie(rs));
            }
        }
        return list;
    }

    @Override
    public boolean insert(Categorie categorie) throws SQLException {
        String sql = "INSERT INTO CATEGORIE (nom_categorie, description) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, categorie.getNomCategorie());
            ps.setString(2, categorie.getDescription());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean update(Categorie categorie) throws SQLException {
        String sql = "UPDATE CATEGORIE SET nom_categorie = ?, description = ? WHERE id_categorie = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, categorie.getNomCategorie());
            ps.setString(2, categorie.getDescription());
            ps.setInt(3, categorie.getIdCategorie());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM CATEGORIE WHERE id_categorie = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Categorie mapResultSetToCategorie(ResultSet rs) throws SQLException {
        Categorie cat = new Categorie();
        cat.setIdCategorie(rs.getInt("id_categorie"));
        cat.setNomCategorie(rs.getString("nom_categorie"));
        cat.setDescription(rs.getString("description"));
        Timestamp ts = rs.getTimestamp("date_creation");
        if (ts != null) {
            cat.setDateCreation(ts.toLocalDateTime());
        }
        return cat;
    }
}
