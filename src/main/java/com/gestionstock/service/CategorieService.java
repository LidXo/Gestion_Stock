package com.gestionstock.service;

import com.gestionstock.dao.CategorieDAO;
import com.gestionstock.dao.impl.CategorieDAOImpl;
import com.gestionstock.model.Categorie;

import java.sql.SQLException;
import java.util.List;

/**
 * Service pour la gestion des catégories de produits.
 */
public class CategorieService {
    private final CategorieDAO categorieDAO = new CategorieDAOImpl();

    public List<Categorie> getAllCategories() throws SQLException {
        return categorieDAO.findAll();
    }

    public Categorie getCategorieById(int id) throws SQLException {
        return categorieDAO.findById(id);
    }

    public boolean createCategorie(Categorie categorie) throws SQLException {
        return categorieDAO.insert(categorie);
    }

    public boolean updateCategorie(Categorie categorie) throws SQLException {
        return categorieDAO.update(categorie);
    }

    public boolean deleteCategorie(int id) throws SQLException {
        return categorieDAO.delete(id);
    }
}
