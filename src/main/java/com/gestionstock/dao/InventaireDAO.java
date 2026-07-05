package com.gestionstock.dao;

import com.gestionstock.model.Inventaire;
import java.sql.SQLException;
import java.util.List;

public interface InventaireDAO {
    int insert(Inventaire inventaire) throws SQLException;
    boolean update(Inventaire inventaire) throws SQLException;
    boolean updateStatut(int idInventaire, String statut, String observation) throws SQLException;
    Inventaire findById(int id) throws SQLException;
    List<Inventaire> findAll() throws SQLException;
}
