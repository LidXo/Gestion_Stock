package com.gestionstock.dao;

import com.gestionstock.model.Categorie;
import java.sql.SQLException;
import java.util.List;

public interface CategorieDAO {
    Categorie findById(int id) throws SQLException;
    List<Categorie> findAll() throws SQLException;
    boolean insert(Categorie categorie) throws SQLException;
    boolean update(Categorie categorie) throws SQLException;
    boolean delete(int id) throws SQLException;
}
