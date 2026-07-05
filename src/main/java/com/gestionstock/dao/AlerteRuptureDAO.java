package com.gestionstock.dao;

import com.gestionstock.model.AlerteRupture;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public interface AlerteRuptureDAO {
    boolean insert(Connection conn, AlerteRupture alerte) throws SQLException;
    boolean resolveAlertesForProduit(Connection conn, int idProduit) throws SQLException;
    List<AlerteRupture> findActiveAlertes() throws SQLException;
    List<AlerteRupture> findAll() throws SQLException;
}
