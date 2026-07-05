package com.gestionstock.dao.impl;

import com.gestionstock.dao.LigneInventaireDAO;
import com.gestionstock.model.LigneInventaire;
import com.gestionstock.model.Produit;
import com.gestionstock.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LigneInventaireDAOImpl implements LigneInventaireDAO {

    @Override
    public boolean insert(Connection conn, LigneInventaire ligne) throws SQLException {
        String sql = "INSERT INTO LIGNE_INVENTAIRE (id_inventaire, id_produit, quantite_theorique, quantite_reelle, observation) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, ligne.getIdInventaire());
            ps.setInt(2, ligne.getProduit().getIdProduit());
            ps.setInt(3, ligne.getQuantiteTheorique());
            ps.setInt(4, ligne.getQuantiteReelle());
            ps.setString(5, ligne.getObservation());
            
            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        ligne.setIdLigne(rs.getInt(1));
                    }
                }
                // Fetch the generated ecart from database
                String selectEcart = "SELECT ecart FROM LIGNE_INVENTAIRE WHERE id_ligne = ?";
                try (PreparedStatement selectPs = conn.prepareStatement(selectEcart)) {
                    selectPs.setInt(1, ligne.getIdLigne());
                    try (ResultSet rs = selectPs.executeQuery()) {
                        if (rs.next()) {
                            ligne.setEcart(rs.getInt("ecart"));
                        }
                    }
                }
                return true;
            }
        }
        return false;
    }

    @Override
    public List<LigneInventaire> findByInventaire(int idInventaire) throws SQLException {
        List<LigneInventaire> list = new ArrayList<>();
        String sql = "SELECT l.*, p.reference, p.nom FROM LIGNE_INVENTAIRE l JOIN PRODUIT p ON l.id_produit = p.id_produit WHERE l.id_inventaire = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idInventaire);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LigneInventaire l = new LigneInventaire();
                    l.setIdLigne(rs.getInt("id_ligne"));
                    l.setIdInventaire(rs.getInt("id_inventaire"));
                    l.setQuantiteTheorique(rs.getInt("quantite_theorique"));
                    l.setQuantiteReelle(rs.getInt("quantite_reelle"));
                    l.setEcart(rs.getInt("ecart"));
                    l.setObservation(rs.getString("observation"));

                    Produit p = new Produit();
                    p.setIdProduit(rs.getInt("id_produit"));
                    p.setReference(rs.getString("reference"));
                    p.setNom(rs.getString("nom"));
                    l.setProduit(p);

                    list.add(l);
                }
            }
        }
        return list;
    }
}
