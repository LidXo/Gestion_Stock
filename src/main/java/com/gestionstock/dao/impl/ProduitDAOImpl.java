package com.gestionstock.dao.impl;

import com.gestionstock.dao.ProduitDAO;
import com.gestionstock.model.Categorie;
import com.gestionstock.model.Produit;
import com.gestionstock.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProduitDAOImpl implements ProduitDAO {

    @Override
    public Produit findById(int id) throws SQLException {
        String sql = "SELECT p.*, c.nom_categorie, c.description as cat_desc, c.date_creation as cat_created " +
                     "FROM PRODUIT p LEFT JOIN CATEGORIE c ON p.id_categorie = c.id_categorie " +
                     "WHERE p.id_produit = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToProduit(rs);
                }
            }
        }
        return null;
    }

    @Override
    public Produit findByReference(String reference) throws SQLException {
        String sql = "SELECT p.*, c.nom_categorie, c.description as cat_desc, c.date_creation as cat_created " +
                     "FROM PRODUIT p LEFT JOIN CATEGORIE c ON p.id_categorie = c.id_categorie " +
                     "WHERE p.reference = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, reference);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToProduit(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<Produit> findAll() throws SQLException {
        List<Produit> list = new ArrayList<>();
        String sql = "SELECT p.*, c.nom_categorie, c.description as cat_desc, c.date_creation as cat_created " +
                     "FROM PRODUIT p LEFT JOIN CATEGORIE c ON p.id_categorie = c.id_categorie " +
                     "ORDER BY p.nom";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapResultSetToProduit(rs));
            }
        }
        return list;
    }

    @Override
    public boolean insert(Produit produit) throws SQLException {
        String sql = "INSERT INTO PRODUIT (reference, nom, description, id_categorie, unite_mesure, prix_unitaire, seuil_alerte, quantite_stock, actif) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, produit.getReference());
            ps.setString(2, produit.getNom());
            ps.setString(3, produit.getDescription());
            if (produit.getCategorie() != null) {
                ps.setInt(4, produit.getCategorie().getIdCategorie());
            } else {
                ps.setNull(4, java.sql.Types.INTEGER);
            }
            ps.setString(5, produit.getUniteMesure());
            ps.setBigDecimal(6, produit.getPrixUnitaire());
            ps.setInt(7, produit.getSeuilAlerte());
            ps.setInt(8, produit.getQuantiteStock());
            ps.setBoolean(9, produit.isActif());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean update(Produit produit) throws SQLException {
        String sql = "UPDATE PRODUIT SET reference = ?, nom = ?, description = ?, id_categorie = ?, unite_mesure = ?, " +
                     "prix_unitaire = ?, seuil_alerte = ?, actif = ? WHERE id_produit = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, produit.getReference());
            ps.setString(2, produit.getNom());
            ps.setString(3, produit.getDescription());
            if (produit.getCategorie() != null) {
                ps.setInt(4, produit.getCategorie().getIdCategorie());
            } else {
                ps.setNull(4, java.sql.Types.INTEGER);
            }
            ps.setString(5, produit.getUniteMesure());
            ps.setBigDecimal(6, produit.getPrixUnitaire());
            ps.setInt(7, produit.getSeuilAlerte());
            ps.setBoolean(8, produit.isActif());
            ps.setInt(9, produit.getIdProduit());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean updateQuantite(Connection conn, int idProduit, int nouvelleQuantite) throws SQLException {
        String sql = "UPDATE PRODUIT SET quantite_stock = ? WHERE id_produit = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, nouvelleQuantite);
            ps.setInt(2, idProduit);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean setActif(int id, boolean actif) throws SQLException {
        String sql = "UPDATE PRODUIT SET actif = ? WHERE id_produit = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, actif);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Produit mapResultSetToProduit(ResultSet rs) throws SQLException {
        Produit prod = new Produit();
        prod.setIdProduit(rs.getInt("id_produit"));
        prod.setReference(rs.getString("reference"));
        prod.setNom(rs.getString("nom"));
        prod.setDescription(rs.getString("description"));
        prod.setUniteMesure(rs.getString("unite_mesure"));
        prod.setPrixUnitaire(rs.getBigDecimal("prix_unitaire"));
        prod.setSeuilAlerte(rs.getInt("seuil_alerte"));
        prod.setQuantiteStock(rs.getInt("quantite_stock"));
        prod.setActif(rs.getBoolean("actif"));
        
        Timestamp createdTs = rs.getTimestamp("date_creation");
        if (createdTs != null) {
            prod.setDateCreation(createdTs.toLocalDateTime());
        }
        Timestamp modifiedTs = rs.getTimestamp("derniere_modification");
        if (modifiedTs != null) {
            prod.setDerniereModification(modifiedTs.toLocalDateTime());
        }

        int catId = rs.getInt("id_categorie");
        if (!rs.wasNull()) {
            Categorie cat = new Categorie();
            cat.setIdCategorie(catId);
            cat.setNomCategorie(rs.getString("nom_categorie"));
            cat.setDescription(rs.getString("cat_desc"));
            Timestamp catCreated = rs.getTimestamp("cat_created");
            if (catCreated != null) {
                cat.setDateCreation(catCreated.toLocalDateTime());
            }
            prod.setCategorie(cat);
        }
        
        return prod;
    }
}
