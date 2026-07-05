package com.gestionstock.service;

import com.gestionstock.dao.ProduitDAO;
import com.gestionstock.dao.impl.ProduitDAOImpl;
import com.gestionstock.model.Produit;

import java.sql.SQLException;
import java.util.List;

/**
 * Service pour la gestion des produits.
 */
public class ProduitService {
    private final ProduitDAO produitDAO = new ProduitDAOImpl();

    public List<Produit> getAllProduits() throws SQLException {
        return produitDAO.findAll();
    }

    public Produit getProduitById(int id) throws SQLException {
        return produitDAO.findById(id);
    }

    public Produit getProduitByReference(String reference) throws SQLException {
        return produitDAO.findByReference(reference);
    }

    public boolean createProduit(Produit produit) throws SQLException {
        // Valider l'unicité de la référence
        if (produitDAO.findByReference(produit.getReference()) != null) {
            throw new IllegalArgumentException("La référence produit '" + produit.getReference() + "' existe déjà.");
        }
        return produitDAO.insert(produit);
    }

    public boolean updateProduit(Produit produit) throws SQLException {
        Produit existing = produitDAO.findByReference(produit.getReference());
        if (existing != null && existing.getIdProduit() != produit.getIdProduit()) {
            throw new IllegalArgumentException("La référence produit '" + produit.getReference() + "' est déjà utilisée par un autre produit.");
        }
        return produitDAO.update(produit);
    }

    public boolean setProduitActif(int id, boolean actif) throws SQLException {
        return produitDAO.setActif(id, actif);
    }
}
