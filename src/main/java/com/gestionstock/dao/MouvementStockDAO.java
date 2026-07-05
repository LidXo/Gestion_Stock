package com.gestionstock.dao;

import com.gestionstock.model.MouvementStock;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public interface MouvementStockDAO {
    boolean insert(Connection conn, MouvementStock mouvement) throws SQLException;
    List<MouvementStock> findAll() throws SQLException;
    List<MouvementStock> findByFilters(Integer idProduit, String dateDebut, String dateFin, String typeMvt) throws SQLException;
    List<String> findDistinctDates() throws SQLException;
}
