package com.gestionstock.dao;

import com.gestionstock.model.Administrateur;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public interface AdministrateurDAO {
    Administrateur findById(int id) throws SQLException;
    Administrateur findByEmail(String email) throws SQLException;
    List<Administrateur> findAll() throws SQLException;
    boolean insert(Administrateur admin) throws SQLException;
    boolean update(Administrateur admin) throws SQLException;
    boolean updateDerniereConnexion(int idAdmin) throws SQLException;
}
