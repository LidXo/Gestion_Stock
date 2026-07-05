package com.gestionstock.service;

import com.gestionstock.dao.InventaireDAO;
import com.gestionstock.dao.LigneInventaireDAO;
import com.gestionstock.dao.ProduitDAO;
import com.gestionstock.dao.impl.InventaireDAOImpl;
import com.gestionstock.dao.impl.LigneInventaireDAOImpl;
import com.gestionstock.dao.impl.ProduitDAOImpl;
import com.gestionstock.model.Administrateur;
import com.gestionstock.model.Inventaire;
import com.gestionstock.model.LigneInventaire;
import com.gestionstock.model.Produit;
import com.gestionstock.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Service pour la gestion des inventaires physiques.
 */
public class InventaireService {
    private final InventaireDAO inventaireDAO = new InventaireDAOImpl();
    private final LigneInventaireDAO ligneDAO = new LigneInventaireDAOImpl();
    private final ProduitDAO produitDAO = new ProduitDAOImpl();
    private final StockService stockService = new StockService();

    public int lancerSessionInventaire(String intitule, int idAdmin, LocalDate date, String observation) throws SQLException {
        Inventaire inv = new Inventaire();
        inv.setIntitule(intitule);
        
        Administrateur admin = new Administrateur();
        admin.setIdAdmin(idAdmin);
        inv.setAdministrateur(admin);
        
        inv.setStatut(Inventaire.StatutInventaire.EN_COURS);
        inv.setObservation(observation);
        inv.setDateInventaire(date);
        
        return inventaireDAO.insert(inv);
    }

    public List<Inventaire> getAllInventaires() throws SQLException {
        return inventaireDAO.findAll();
    }

    public Inventaire getInventaireById(int id) throws SQLException {
        return inventaireDAO.findById(id);
    }

    public List<LigneInventaire> getLignesByInventaire(int idInventaire) throws SQLException {
        return ligneDAO.findByInventaire(idInventaire);
    }

    /**
     * Enregistre une ligne d'inventaire.
     */
    public boolean ajouterLigneInventaire(int idInventaire, int idProduit, int quantiteReelle, String observation) throws SQLException {
        Produit p = produitDAO.findById(idProduit);
        if (p == null) {
            throw new IllegalArgumentException("Produit introuvable.");
        }

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            LigneInventaire ligne = new LigneInventaire();
            ligne.setIdInventaire(idInventaire);
            ligne.setProduit(p);
            ligne.setQuantiteTheorique(p.getQuantiteStock());
            ligne.setQuantiteReelle(quantiteReelle);
            ligne.setObservation(observation);

            boolean result = ligneDAO.insert(conn, ligne);
            conn.commit();
            return result;
        } catch (SQLException e) {
            if (conn != null) {
                conn.rollback();
            }
            throw e;
        } finally {
            if (conn != null) {
                conn.close();
            }
        }
    }

    /**
     * Clôture la session d'inventaire et ajuste les stocks réels.
     */
    public void cloturerInventaire(int idInventaire, String observation) throws SQLException {
        Inventaire inv = inventaireDAO.findById(idInventaire);
        if (inv == null) {
            throw new IllegalArgumentException("Inventaire introuvable.");
        }
        if (inv.getStatut() == Inventaire.StatutInventaire.CLOS) {
            throw new IllegalStateException("Cet inventaire est déjà clôturé.");
        }

        List<LigneInventaire> lignes = ligneDAO.findByInventaire(idInventaire);
        
        // Appliquer les ajustements de stock pour chaque ligne
        for (LigneInventaire ligne : lignes) {
            int ecart = ligne.getEcart();
            int idProd = ligne.getProduit().getIdProduit();
            int idAdmin = inv.getAdministrateur().getIdAdmin();
            
            if (ecart > 0) {
                // Ecart positif -> Entrée de stock d'ajustement
                stockService.enregistrerEntree(idProd, idAdmin, ecart, "Ajustement Inventaire #" + idInventaire, "INV-" + idInventaire);
            } else if (ecart < 0) {
                // Ecart négatif -> Sortie de stock d'ajustement
                stockService.enregistrerSortie(idProd, idAdmin, Math.abs(ecart), "Ajustement Inventaire #" + idInventaire, "INV-" + idInventaire);
            }
        }

        // Mettre à jour le statut de l'inventaire à CLOS
        inventaireDAO.updateStatut(idInventaire, Inventaire.StatutInventaire.CLOS.name(), observation);
    }
}
