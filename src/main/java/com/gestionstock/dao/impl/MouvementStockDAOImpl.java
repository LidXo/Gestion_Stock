package com.gestionstock.dao.impl;

import com.gestionstock.model.MouvementStock;
import com.gestionstock.dao.MouvementStockDAO;
import com.gestionstock.model.Administrateur;
import com.gestionstock.model.Categorie;
import com.gestionstock.model.Produit;
import com.gestionstock.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class MouvementStockDAOImpl implements MouvementStockDAO {

    @Override
    public boolean insert(Connection conn, MouvementStock mouvement) throws SQLException {
        String sql = "INSERT INTO MOUVEMENT_STOCK (id_produit, id_admin, type_mouvement, quantite, quantite_avant, quantite_apres, motif, reference_doc) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, mouvement.getProduit().getIdProduit());
            ps.setInt(2, mouvement.getAdministrateur().getIdAdmin());
            ps.setString(3, mouvement.getTypeMouvement().name());
            ps.setInt(4, mouvement.getQuantite());
            ps.setInt(5, mouvement.getQuantiteAvant());
            ps.setInt(6, mouvement.getQuantiteApres());
            ps.setString(7, mouvement.getMotif());
            ps.setString(8, mouvement.getReferenceDoc());
            
            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        mouvement.setIdMouvement(rs.getInt(1));
                    }
                }
                return true;
            }
        }
        return false;
    }

    @Override
    public List<MouvementStock> findAll() throws SQLException {
        return findByFilters(null, null, null, null);
    }

    @Override
    public List<MouvementStock> findByFilters(Integer idProduit, String dateDebut, String dateFin, String typeMvt) throws SQLException {
        List<MouvementStock> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT m.*, p.reference, p.nom as prod_nom, p.quantite_stock, p.seuil_alerte, p.prix_unitaire, p.unite_mesure, " +
            "a.nom as adm_nom, a.prenom as adm_prenom " +
            "FROM MOUVEMENT_STOCK m " +
            "JOIN PRODUIT p ON m.id_produit = p.id_produit " +
            "JOIN ADMINISTRATEUR a ON m.id_admin = a.id_admin WHERE 1=1 "
        );

        if (idProduit != null) {
            sql.append("AND m.id_produit = ? ");
        }
        if (dateDebut != null && !dateDebut.trim().isEmpty()) {
            sql.append("AND m.date_mouvement >= ? ");
        }
        if (dateFin != null && !dateFin.trim().isEmpty()) {
            sql.append("AND m.date_mouvement <= ? ");
        }
        if (typeMvt != null && !typeMvt.trim().isEmpty()) {
            sql.append("AND m.type_mouvement = ? ");
        }
        
        sql.append("ORDER BY m.date_mouvement DESC");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            
            int index = 1;
            if (idProduit != null) {
                ps.setInt(index++, idProduit);
            }
            if (dateDebut != null && !dateDebut.trim().isEmpty()) {
                ps.setString(index++, dateDebut + " 00:00:00");
            }
            if (dateFin != null && !dateFin.trim().isEmpty()) {
                ps.setString(index++, dateFin + " 23:59:59");
            }
            if (typeMvt != null && !typeMvt.trim().isEmpty()) {
                ps.setString(index++, typeMvt);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    MouvementStock m = new MouvementStock();
                    m.setIdMouvement(rs.getInt("id_mouvement"));
                    m.setQuantite(rs.getInt("quantite"));
                    m.setQuantiteAvant(rs.getInt("quantite_avant"));
                    m.setQuantiteApres(rs.getInt("quantite_apres"));
                    m.setMotif(rs.getString("motif"));
                    m.setReferenceDoc(rs.getString("reference_doc"));
                    m.setTypeMouvement(MouvementStock.TypeMouvement.valueOf(rs.getString("type_mouvement")));
                    
                    Timestamp ts = rs.getTimestamp("date_mouvement");
                    if (ts != null) {
                        m.setDateMouvement(ts.toLocalDateTime());
                    }

                    Produit p = new Produit();
                    p.setIdProduit(rs.getInt("id_produit"));
                    p.setReference(rs.getString("reference"));
                    p.setNom(rs.getString("prod_nom"));
                    p.setQuantiteStock(rs.getInt("quantite_stock"));
                    p.setSeuilAlerte(rs.getInt("seuil_alerte"));
                    p.setPrixUnitaire(rs.getBigDecimal("prix_unitaire"));
                    p.setUniteMesure(rs.getString("unite_mesure"));
                    m.setProduit(p);

                    Administrateur a = new Administrateur();
                    a.setIdAdmin(rs.getInt("id_admin"));
                    a.setNom(rs.getString("adm_nom"));
                    a.setPrenom(rs.getString("adm_prenom"));
                    m.setAdministrateur(a);

                    list.add(m);
                }
            }
        }
        return list;
    }

    @Override
    public List<String> findDistinctDates() throws SQLException {
        List<String> dates = new ArrayList<>();
        String sql = "SELECT DISTINCT DATE_FORMAT(date_mouvement, '%Y-%m-%d') as date_mvt FROM MOUVEMENT_STOCK ORDER BY date_mvt DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                dates.add(rs.getString("date_mvt"));
            }
        }
        return dates;
    }
}
