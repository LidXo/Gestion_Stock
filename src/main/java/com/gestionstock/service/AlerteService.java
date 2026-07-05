package com.gestionstock.service;

import com.gestionstock.dao.AlerteRuptureDAO;
import com.gestionstock.dao.impl.AlerteRuptureDAOImpl;
import com.gestionstock.model.AlerteRupture;
import com.gestionstock.model.Produit;
import com.gestionstock.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Service pour la gestion des alertes de rupture de stock.
 */
public class AlerteService {
    private final AlerteRuptureDAO alerteDAO = new AlerteRuptureDAOImpl();

    /**
     * Déclenche une alerte de rupture de stock pour un produit.
     */
    public boolean declencherAlerte(Connection conn, Produit produit, int quantiteActuelle) throws SQLException {
        AlerteRupture alerte = new AlerteRupture();
        alerte.setProduit(produit);
        alerte.setQuantiteActuelle(quantiteActuelle);
        alerte.setSeuilDeclenche(produit.getSeuilAlerte());
        alerte.setStatut(AlerteRupture.StatutAlerte.ACTIVE);
        
        String typeAlerte = (quantiteActuelle <= 0) ? "RUPTURE TOTALE" : "SEUIL CRITIQUE ATTEINT";
        alerte.setMessage("Alerte de type [" + typeAlerte + "] pour le produit " + produit.getNom() + 
                          " (Réf: " + produit.getReference() + "). Stock actuel: " + quantiteActuelle + 
                          " (Seuil: " + produit.getSeuilAlerte() + ")");

        return alerteDAO.insert(conn, alerte);
    }

    /**
     * Résout les alertes actives pour un produit donné.
     */
    public boolean resoudreAlerte(Connection conn, int idProduit) throws SQLException {
        return alerteDAO.resolveAlertesForProduit(conn, idProduit);
    }

    /**
     * Obtient la liste des alertes actives.
     */
    public List<AlerteRupture> getActiveAlertes() throws SQLException {
        return alerteDAO.findActiveAlertes();
    }

    /**
     * Obtient toutes les alertes (historique).
     */
    public List<AlerteRupture> getAllAlertes() throws SQLException {
        return alerteDAO.findAll();
    }
}
