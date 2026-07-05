package com.gestionstock.service;

import com.gestionstock.dao.MouvementStockDAO;
import com.gestionstock.dao.ProduitDAO;
import com.gestionstock.dao.impl.MouvementStockDAOImpl;
import com.gestionstock.dao.impl.ProduitDAOImpl;
import com.gestionstock.model.Administrateur;
import com.gestionstock.model.MouvementStock;
import com.gestionstock.model.Produit;
import com.gestionstock.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Service gérant les entrées et sorties de stock, assurant l'atomicité transactionnelle.
 */
public class StockService {
    private final ProduitDAO produitDAO = new ProduitDAOImpl();
    private final MouvementStockDAO mouvementDAO = new MouvementStockDAOImpl();
    private final AlerteService alerteService = new AlerteService();

    /**
     * Vérifie si le stock d'un produit est suffisant pour satisfaire une demande de sortie.
     * @param idProduit ID du produit
     * @param quantiteDemandee Quantité à sortir
     * @return true si disponible, false sinon
     * @throws SQLException En cas d'erreur SQL
     */
    public boolean verifierDisponibilite(int idProduit, int quantiteDemandee) throws SQLException {
        Produit p = produitDAO.findById(idProduit);
        if (p == null) {
            throw new IllegalArgumentException("Produit introuvable.");
        }
        return p.getQuantiteStock() >= quantiteDemandee;
    }

    /**
     * Enregistre une sortie de stock de manière atomique.
     */
    public void enregistrerSortie(int idProduit, int idAdmin, int quantite, String motif, String referenceDoc) throws SQLException {
        if (quantite <= 0) {
            throw new IllegalArgumentException("La quantité doit être supérieure à zéro.");
        }

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Début de la transaction atomique

            // 1. Re-vérifier la disponibilité sous verrouillage (ou simple lecture)
            // Pour garantir la consistance, on récupère le produit dans la transaction
            Produit p = produitDAO.findById(idProduit);
            if (p == null) {
                throw new IllegalArgumentException("Produit introuvable.");
            }
            if (p.getQuantiteStock() < quantite) {
                throw new IllegalArgumentException("Stock insuffisant pour le produit " + p.getNom() + 
                                                   " (Disponible: " + p.getQuantiteStock() + ", Demandé: " + quantite + ").");
            }

            int qteAvant = p.getQuantiteStock();
            int qteApres = qteAvant - quantite;

            // 2. Mettre à jour la quantité du produit
            produitDAO.updateQuantite(conn, idProduit, qteApres);

            // 3. Insérer le mouvement de stock
            MouvementStock mvt = new MouvementStock();
            mvt.setProduit(p);
            
            Administrateur admin = new Administrateur();
            admin.setIdAdmin(idAdmin);
            mvt.setAdministrateur(admin);
            
            mvt.setTypeMouvement(MouvementStock.TypeMouvement.SORTIE);
            mvt.setQuantite(quantite);
            mvt.setQuantiteAvant(qteAvant);
            mvt.setQuantiteApres(qteApres);
            mvt.setMotif(motif);
            mvt.setReferenceDoc(referenceDoc);

            mouvementDAO.insert(conn, mvt);

            // 4. Si stock < seuil_alerte, déclencher automatiquement l'alerte
            if (qteApres < p.getSeuilAlerte()) {
                alerteService.declencherAlerte(conn, p, qteApres);
            }

            conn.commit(); // Validation de la transaction
        } catch (Exception e) {
            if (conn != null) {
                try {
                    conn.rollback(); // Annulation en cas d'erreur
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    /**
     * Enregistre une entrée de stock.
     */
    public void enregistrerEntree(int idProduit, int idAdmin, int quantite, String motif, String referenceDoc) throws SQLException {
        if (quantite <= 0) {
            throw new IllegalArgumentException("La quantité doit être supérieure à zéro.");
        }

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            Produit p = produitDAO.findById(idProduit);
            if (p == null) {
                throw new IllegalArgumentException("Produit introuvable.");
            }

            int qteAvant = p.getQuantiteStock();
            int qteApres = qteAvant + quantite;

            // Mettre à jour la quantité du produit
            produitDAO.updateQuantite(conn, idProduit, qteApres);

            // Insérer le mouvement de stock
            MouvementStock mvt = new MouvementStock();
            mvt.setProduit(p);
            
            Administrateur admin = new Administrateur();
            admin.setIdAdmin(idAdmin);
            mvt.setAdministrateur(admin);
            
            mvt.setTypeMouvement(MouvementStock.TypeMouvement.ENTREE);
            mvt.setQuantite(quantite);
            mvt.setQuantiteAvant(qteAvant);
            mvt.setQuantiteApres(qteApres);
            mvt.setMotif(motif);
            mvt.setReferenceDoc(referenceDoc);

            mouvementDAO.insert(conn, mvt);

            // Résoudre les alertes si la quantité dépasse désormais le seuil
            if (qteApres >= p.getSeuilAlerte()) {
                alerteService.resoudreAlerte(conn, idProduit);
            }

            conn.commit();
        } catch (Exception e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    /**
     * Obtient l'historique des mouvements de stock filtrés.
     */
    public List<MouvementStock> getMouvementsFiltrés(Integer idProduit, String dateDebut, String dateFin, String typeMvt) throws SQLException {
        return mouvementDAO.findByFilters(idProduit, dateDebut, dateFin, typeMvt);
    }

    /**
     * Obtient la liste des dates distinctes où des mouvements ont eu lieu.
     */
    public List<String> getDistinctDatesMouvements() throws SQLException {
        return mouvementDAO.findDistinctDates();
    }
}
