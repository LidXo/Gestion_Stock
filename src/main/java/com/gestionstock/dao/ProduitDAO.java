package com.gestionstock.dao;

import com.gestionstock.model.Produit;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public interface ProduitDAO {
    Produit findById(int id) throws SQLException;
    Produit findByReference(String reference) throws SQLException;
    List<Produit> findAll() throws SQLException;
    boolean insert(Produit produit) throws SQLException;
    boolean update(Produit produit) throws SQLException;
    boolean updateQuantite(Connection conn, int idProduit, int nouvelleQuantite) throws SQLException;
    boolean setActif(int id, boolean actif) throws SQLException;
}
