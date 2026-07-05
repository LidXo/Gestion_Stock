package com.gestionstock.dao;

import com.gestionstock.model.LigneInventaire;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public interface LigneInventaireDAO {
    boolean insert(Connection conn, LigneInventaire ligne) throws SQLException;
    List<LigneInventaire> findByInventaire(int idInventaire) throws SQLException;
}
