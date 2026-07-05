package com.gestionstock.view;

import com.gestionstock.model.MouvementStock;
import com.gestionstock.model.Produit;
import com.gestionstock.service.ProduitService;
import com.gestionstock.service.StockService;
import com.gestionstock.util.SessionManager;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class MouvementPanel extends JPanel implements RefreshablePanel {
    private final MainFrame mainFrame;
    private final ProduitService produitService = new ProduitService();
    private final StockService stockService = new StockService();

    private JComboBox<Produit> cbProduits;
    private JLabel lblInfoStock;
    private JLabel lblInfoSeuil;
    private JLabel lblInfoPrix;

    // Champs Entrée
    private JTextField txtQteEntree;
    private JTextField txtMotifEntree;
    private JTextField txtDocEntree;
    private JButton btnValiderEntree;

    // Champs Sortie
    private JTextField txtQteSortie;
    private JTextField txtMotifSortie;
    private JTextField txtDocSortie;
    private JButton btnValiderSortie;

    public MouvementPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout(20, 20));
        setBackground(Theme.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        // En-tête
        JLabel title = new JLabel("Mouvements de Stock (Entrées / Sorties)");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.TEXT_DARK);
        add(title, BorderLayout.NORTH);

        // Grid principale
        JPanel mainGrid = new JPanel(new GridBagLayout());
        mainGrid.setBackground(Theme.BG_LIGHT);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.weightx = 1.0;

        // 1. CARTE DE SÉLECTION DU PRODUIT & INFOS STOCK (S'applique aux deux opérations)
        JPanel pnlProductSelection = Theme.createCardPanel();
        pnlProductSelection.setLayout(new GridBagLayout());
        GridBagConstraints gbcInfo = new GridBagConstraints();
        gbcInfo.fill = GridBagConstraints.HORIZONTAL;
        gbcInfo.insets = new Insets(8, 8, 8, 8);
        gbcInfo.weightx = 1.0;

        JLabel lblSelTitle = new JLabel("1. Sélectionner le Produit");
        lblSelTitle.setFont(Theme.FONT_SUBTITLE);
        lblSelTitle.setForeground(Theme.PRIMARY);
        gbcInfo.gridx = 0; gbcInfo.gridy = 0; gbcInfo.gridwidth = 2;
        pnlProductSelection.add(lblSelTitle, gbcInfo);
        gbcInfo.gridwidth = 1;

        gbcInfo.gridx = 0; gbcInfo.gridy = 1;
        pnlProductSelection.add(new JLabel("Produit :"), gbcInfo);

        cbProduits = new JComboBox<>();
        cbProduits.setFont(Theme.FONT_BODY);
        cbProduits.setPreferredSize(new Dimension(300, 35));
        cbProduits.addActionListener(e -> updateProductInfo());
        gbcInfo.gridx = 1;
        pnlProductSelection.add(cbProduits, gbcInfo);

        // Panel Informations Stock
        JPanel pnlInfoValues = new JPanel(new GridLayout(1, 3, 10, 0));
        pnlInfoValues.setBackground(Theme.CARD_BG);
        pnlInfoValues.setBorder(BorderFactory.createTitledBorder("État actuel en base"));

        JPanel pnlStockVal = new JPanel(new BorderLayout());
        pnlStockVal.setBackground(Theme.CARD_BG);
        lblInfoStock = new JLabel("0", SwingConstants.CENTER);
        lblInfoStock.setFont(new Font("Segoe UI", Font.BOLD, 18));
        pnlStockVal.add(new JLabel("Stock physique", SwingConstants.CENTER), BorderLayout.NORTH);
        pnlStockVal.add(lblInfoStock, BorderLayout.CENTER);

        JPanel pnlSeuilVal = new JPanel(new BorderLayout());
        pnlSeuilVal.setBackground(Theme.CARD_BG);
        lblInfoSeuil = new JLabel("0", SwingConstants.CENTER);
        lblInfoSeuil.setFont(new Font("Segoe UI", Font.BOLD, 18));
        pnlSeuilVal.add(new JLabel("Seuil alerte", SwingConstants.CENTER), BorderLayout.NORTH);
        pnlSeuilVal.add(lblInfoSeuil, BorderLayout.CENTER);

        JPanel pnlPrixVal = new JPanel(new BorderLayout());
        pnlPrixVal.setBackground(Theme.CARD_BG);
        lblInfoPrix = new JLabel("0.00 €", SwingConstants.CENTER);
        lblInfoPrix.setFont(new Font("Segoe UI", Font.BOLD, 18));
        pnlPrixVal.add(new JLabel("Prix unitaire", SwingConstants.CENTER), BorderLayout.NORTH);
        pnlPrixVal.add(lblInfoPrix, BorderLayout.CENTER);

        pnlInfoValues.add(pnlStockVal);
        pnlInfoValues.add(pnlSeuilVal);
        pnlInfoValues.add(pnlPrixVal);

        gbcInfo.gridx = 0; gbcInfo.gridy = 2; gbcInfo.gridwidth = 2;
        pnlProductSelection.add(pnlInfoValues, gbcInfo);

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        mainGrid.add(pnlProductSelection, gbc);
        gbc.gridwidth = 1;

        // 2. FORMULAIRE D'ENTREE (Gauche)
        JPanel pnlEntree = Theme.createCardPanel();
        pnlEntree.setLayout(new GridBagLayout());
        GridBagConstraints gbcE = new GridBagConstraints();
        gbcE.fill = GridBagConstraints.HORIZONTAL;
        gbcE.insets = new Insets(8, 8, 8, 8);
        gbcE.weightx = 1.0;

        JLabel lblEntreeTitle = new JLabel("Entrée de Stock (+)");
        lblEntreeTitle.setFont(Theme.FONT_SUBTITLE);
        lblEntreeTitle.setForeground(Theme.SUCCESS);
        gbcE.gridx = 0; gbcE.gridy = 0; gbcE.gridwidth = 2;
        pnlEntree.add(lblEntreeTitle, gbcE);
        gbcE.gridwidth = 1;

        gbcE.gridx = 0; gbcE.gridy = 1;
        pnlEntree.add(new JLabel("Quantité *"), gbcE);
        txtQteEntree = new JTextField();
        txtQteEntree.setFont(Theme.FONT_BODY);
        txtQteEntree.setPreferredSize(new Dimension(150, 32));
        gbcE.gridx = 1;
        pnlEntree.add(txtQteEntree, gbcE);

        gbcE.gridx = 0; gbcE.gridy = 2;
        pnlEntree.add(new JLabel("Motif *"), gbcE);
        txtMotifEntree = new JTextField("Livraison Fournisseur");
        txtMotifEntree.setFont(Theme.FONT_BODY);
        txtMotifEntree.setPreferredSize(new Dimension(150, 32));
        gbcE.gridx = 1;
        pnlEntree.add(txtMotifEntree, gbcE);

        gbcE.gridx = 0; gbcE.gridy = 3;
        pnlEntree.add(new JLabel("N° Bon Livraison"), gbcE);
        txtDocEntree = new JTextField();
        txtDocEntree.setFont(Theme.FONT_BODY);
        txtDocEntree.setPreferredSize(new Dimension(150, 32));
        gbcE.gridx = 1;
        pnlEntree.add(txtDocEntree, gbcE);

        btnValiderEntree = Theme.createModernButton("Enregistrer Entrée", Theme.SUCCESS, Color.WHITE);
        btnValiderEntree.addActionListener(e -> processEntree());
        gbcE.gridx = 0; gbcE.gridy = 4; gbcE.gridwidth = 2;
        gbcE.insets = new Insets(15, 8, 8, 8);
        pnlEntree.add(btnValiderEntree, gbcE);

        gbc.gridx = 0; gbc.gridy = 1;
        mainGrid.add(pnlEntree, gbc);

        // 3. FORMULAIRE DE SORTIE (Droite)
        JPanel pnlSortie = Theme.createCardPanel();
        pnlSortie.setLayout(new GridBagLayout());
        GridBagConstraints gbcS = new GridBagConstraints();
        gbcS.fill = GridBagConstraints.HORIZONTAL;
        gbcS.insets = new Insets(8, 8, 8, 8);
        gbcS.weightx = 1.0;

        JLabel lblSortieTitle = new JLabel("Sortie de Stock (-)");
        lblSortieTitle.setFont(Theme.FONT_SUBTITLE);
        lblSortieTitle.setForeground(Theme.DANGER);
        gbcS.gridx = 0; gbcS.gridy = 0; gbcS.gridwidth = 2;
        pnlSortie.add(lblSortieTitle, gbcS);
        gbcS.gridwidth = 1;

        gbcS.gridx = 0; gbcS.gridy = 1;
        pnlSortie.add(new JLabel("Quantité *"), gbcS);
        txtQteSortie = new JTextField();
        txtQteSortie.setFont(Theme.FONT_BODY);
        txtQteSortie.setPreferredSize(new Dimension(150, 32));
        gbcS.gridx = 1;
        pnlSortie.add(txtQteSortie, gbcS);

        gbcS.gridx = 0; gbcS.gridy = 2;
        pnlSortie.add(new JLabel("Motif *"), gbcS);
        txtMotifSortie = new JTextField("Vente client");
        txtMotifSortie.setFont(Theme.FONT_BODY);
        txtMotifSortie.setPreferredSize(new Dimension(150, 32));
        gbcS.gridx = 1;
        pnlSortie.add(txtMotifSortie, gbcS);

        gbcS.gridx = 0; gbcS.gridy = 3;
        pnlSortie.add(new JLabel("N° Facture / BL"), gbcS);
        txtDocSortie = new JTextField();
        txtDocSortie.setFont(Theme.FONT_BODY);
        txtDocSortie.setPreferredSize(new Dimension(150, 32));
        gbcS.gridx = 1;
        pnlSortie.add(txtDocSortie, gbcS);

        btnValiderSortie = Theme.createModernButton("Enregistrer Sortie", Theme.DANGER, Color.WHITE);
        btnValiderSortie.addActionListener(e -> processSortie());
        gbcS.gridx = 0; gbcS.gridy = 4; gbcS.gridwidth = 2;
        gbcS.insets = new Insets(15, 8, 8, 8);
        pnlSortie.add(btnValiderSortie, gbcS);

        gbc.gridx = 1; gbc.gridy = 1;
        mainGrid.add(pnlSortie, gbc);

        add(mainGrid, BorderLayout.CENTER);

        refreshData();
    }

    private void updateProductInfo() {
        Produit p = (Produit) cbProduits.getSelectedItem();
        if (p != null) {
            lblInfoStock.setText(p.getQuantiteStock() + " " + p.getUniteMesure());
            lblInfoSeuil.setText(String.valueOf(p.getSeuilAlerte()));
            lblInfoPrix.setText(String.format("%,.2f €", p.getPrixUnitaire()));

            // Alerte couleur sur le stock actuel
            if (p.getQuantiteStock() <= 0) {
                lblInfoStock.setForeground(Theme.DANGER);
            } else if (p.getQuantiteStock() < p.getSeuilAlerte()) {
                lblInfoStock.setForeground(Theme.WARNING);
            } else {
                lblInfoStock.setForeground(Theme.SUCCESS);
            }
        } else {
            lblInfoStock.setText("0");
            lblInfoSeuil.setText("0");
            lblInfoPrix.setText("0.00 €");
            lblInfoStock.setForeground(Theme.TEXT_DARK);
        }
    }

    private void processEntree() {
        Produit p = (Produit) cbProduits.getSelectedItem();
        if (p == null) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un produit.", "Erreur", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String qteStr = txtQteEntree.getText().trim();
        String motif = txtMotifEntree.getText().trim();
        String doc = txtDocEntree.getText().trim();

        if (qteStr.isEmpty() || motif.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veuillez renseigner la quantité et le motif.", "Champs obligatoires", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int qte;
        try {
            qte = Integer.parseInt(qteStr);
            if (qte <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "La quantité doit être un entier positif.", "Erreur de format", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int idAdmin = SessionManager.isLoggedIn() ? SessionManager.getCurrentAdmin().getIdAdmin() : 1;

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                stockService.enregistrerEntree(p.getIdProduit(), idAdmin, qte, motif, doc);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    JOptionPane.showMessageDialog(MouvementPanel.this, "Entrée de stock enregistrée avec succès !", "Succès", JOptionPane.INFORMATION_MESSAGE);
                    txtQteEntree.setText("");
                    txtDocEntree.setText("");
                    refreshData();
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(MouvementPanel.this, "Erreur : " + e.getCause().getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void processSortie() {
        Produit p = (Produit) cbProduits.getSelectedItem();
        if (p == null) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un produit.", "Erreur", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String qteStr = txtQteSortie.getText().trim();
        String motif = txtMotifSortie.getText().trim();
        String doc = txtDocSortie.getText().trim();

        if (qteStr.isEmpty() || motif.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veuillez renseigner la quantité et le motif.", "Champs obligatoires", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int qte;
        try {
            qte = Integer.parseInt(qteStr);
            if (qte <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "La quantité doit être un entier positif.", "Erreur de format", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int idAdmin = SessionManager.isLoggedIn() ? SessionManager.getCurrentAdmin().getIdAdmin() : 1;

        // Contrôle de disponibilité avant exécution (Règle métier)
        try {
            if (!stockService.verifierDisponibilite(p.getIdProduit(), qte)) {
                JOptionPane.showMessageDialog(this, "Action rejetée : Stock disponible insuffisant (" + p.getQuantiteStock() + " disponible pour " + qte + " demandé).", 
                                              "Rejet de sortie", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            return;
        }

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                stockService.enregistrerSortie(p.getIdProduit(), idAdmin, qte, motif, doc);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    JOptionPane.showMessageDialog(MouvementPanel.this, "Sortie de stock enregistrée avec succès !", "Succès", JOptionPane.INFORMATION_MESSAGE);
                    txtQteSortie.setText("");
                    txtDocSortie.setText("");
                    refreshData();
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(MouvementPanel.this, "Erreur : " + e.getCause().getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    @Override
    public void refreshData() {
        new SwingWorker<List<Produit>, Void>() {
            @Override
            protected List<Produit> doInBackground() throws Exception {
                return produitService.getAllProduits();
            }

            @Override
            protected void done() {
                try {
                    List<Produit> list = get();
                    Produit selected = (Produit) cbProduits.getSelectedItem();
                    
                    cbProduits.removeAllItems();
                    for (Produit p : list) {
                        if (p.isActif()) {
                            cbProduits.addItem(p);
                        }
                    }

                    // Restaurer la sélection si possible
                    if (selected != null) {
                        for (int i = 0; i < cbProduits.getItemCount(); i++) {
                            if (cbProduits.getItemAt(i).getIdProduit() == selected.getIdProduit()) {
                                cbProduits.setSelectedIndex(i);
                                break;
                            }
                        }
                    }
                    updateProductInfo();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }.execute();
    }
}
