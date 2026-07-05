package com.gestionstock.view;

import com.gestionstock.model.AlerteRupture;
import com.gestionstock.model.Produit;
import com.gestionstock.service.AlerteService;
import com.gestionstock.service.ProduitService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class DashboardPanel extends JPanel implements RefreshablePanel {
    private final MainFrame mainFrame;
    private final ProduitService produitService = new ProduitService();
    private final AlerteService alerteService = new AlerteService();

    private JLabel lblTotalProducts;
    private JLabel lblTotalAlerts;
    private JLabel lblTotalStockValue;

    private JTable tblStockStatus;
    private DefaultTableModel modelStockStatus;

    private JTable tblActiveAlerts;
    private DefaultTableModel modelActiveAlerts;

    public DashboardPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout(20, 20));
        setBackground(Theme.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        // 1. En-tête du Dashboard
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Theme.BG_LIGHT);
        JLabel title = new JLabel("Tableau de Bord");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.TEXT_DARK);
        headerPanel.add(title, BorderLayout.WEST);

        JButton btnQuickMvt = Theme.createModernButton("+ Mouvement Stock", Theme.PRIMARY, Color.WHITE);
        btnQuickMvt.addActionListener(e -> mainFrame.showPanel("MOUVEMENTS"));
        headerPanel.add(btnQuickMvt, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // 2. Grille de Cartes KPI (3 colonnes)
        JPanel kpiPanel = new JPanel(new GridLayout(1, 3, 20, 0));
        kpiPanel.setBackground(Theme.BG_LIGHT);

        kpiPanel.add(createKPICard("Produits Actifs", lblTotalProducts = new JLabel("0"), Theme.PRIMARY));
        kpiPanel.add(createKPICard("Alertes Actives", lblTotalAlerts = new JLabel("0"), Theme.DANGER));
        kpiPanel.add(createKPICard("Valeur Totale Stock", lblTotalStockValue = new JLabel("0.00 €"), Theme.SUCCESS));

        // 3. Zone Centrale : Alertes et Statut des Stocks (2 colonnes)
        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        centerPanel.setBackground(Theme.BG_LIGHT);

        // Colonne Gauche : Criticité des stocks
        JPanel pnlStockStatus = Theme.createCardPanel();
        pnlStockStatus.setLayout(new BorderLayout(10, 10));
        JLabel lblStockTitle = new JLabel("Niveaux de Stock Critiques");
        lblStockTitle.setFont(Theme.FONT_SUBTITLE);
        lblStockTitle.setForeground(Theme.TEXT_DARK);
        pnlStockStatus.add(lblStockTitle, BorderLayout.NORTH);

        modelStockStatus = new DefaultTableModel(
                new Object[]{"Référence", "Produit", "Stock", "Seuil", "Statut"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        tblStockStatus = new JTable(modelStockStatus);
        Theme.styleTable(tblStockStatus);
        
        // Custom cell renderer pour colorer le statut
        tblStockStatus.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (value != null) {
                    String status = value.toString();
                    setFont(Theme.FONT_BODY_BOLD);
                    if (status.equals("RUPTURE")) {
                        setForeground(Theme.DANGER);
                    } else if (status.equals("ALERTE")) {
                        setForeground(Theme.WARNING);
                    } else {
                        setForeground(Theme.SUCCESS);
                    }
                }
                return c;
            }
        });

        pnlStockStatus.add(new JScrollPane(tblStockStatus), BorderLayout.CENTER);
        centerPanel.add(pnlStockStatus);

        // Colonne Droite : Alertes de Rupture Récentes
        JPanel pnlActiveAlerts = Theme.createCardPanel();
        pnlActiveAlerts.setLayout(new BorderLayout(10, 10));
        JLabel lblAlertTitle = new JLabel("Historique des Alertes Actives");
        lblAlertTitle.setFont(Theme.FONT_SUBTITLE);
        lblAlertTitle.setForeground(Theme.TEXT_DARK);
        pnlActiveAlerts.add(lblAlertTitle, BorderLayout.NORTH);

        modelActiveAlerts = new DefaultTableModel(
                new Object[]{"Produit", "Stock", "Seuil", "Date déclenchement"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        tblActiveAlerts = new JTable(modelActiveAlerts);
        Theme.styleTable(tblActiveAlerts);
        pnlActiveAlerts.add(new JScrollPane(tblActiveAlerts), BorderLayout.CENTER);
        centerPanel.add(pnlActiveAlerts);

        // Assemblage final de la zone centrale
        JPanel finalCenter = new JPanel(new BorderLayout(0, 20));
        finalCenter.setBackground(Theme.BG_LIGHT);
        finalCenter.add(kpiPanel, BorderLayout.NORTH);
        finalCenter.add(centerPanel, BorderLayout.CENTER);

        add(finalCenter, BorderLayout.CENTER);

        refreshData();
    }

    private JPanel createKPICard(String title, JLabel lblValue, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(Theme.CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(20, 25, 20, 25)
        ));

        // Petite bande de couleur sur le côté gauche de la carte
        JPanel indicator = new JPanel();
        indicator.setBackground(accentColor);
        indicator.setPreferredSize(new Dimension(5, 50));
        card.add(indicator, BorderLayout.WEST);

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setBackground(Theme.CARD_BG);

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(Theme.FONT_SMALL_BOLD);
        lblTitle.setForeground(Theme.TEXT_MUTED);
        textPanel.add(lblTitle);
        textPanel.add(Box.createVerticalStrut(5));

        lblValue.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblValue.setForeground(Theme.TEXT_DARK);
        textPanel.add(lblValue);

        card.add(textPanel, BorderLayout.CENTER);
        return card;
    }

    @Override
    public void refreshData() {
        // SwingWorker pour exécuter les requêtes en tâche de fond et garder l'interface fluide
        new SwingWorker<Void, Void>() {
            private int totalProducts = 0;
            private int activeAlertsCount = 0;
            private double totalStockValue = 0.0;
            private List<Produit> listProduits;
            private List<AlerteRupture> listAlertes;

            @Override
            protected Void doInBackground() throws Exception {
                listProduits = produitService.getAllProduits();
                listAlertes = alerteService.getActiveAlertes();

                for (Produit p : listProduits) {
                    if (p.isActif()) {
                        totalProducts++;
                        totalStockValue += p.getPrixUnitaire().doubleValue() * p.getQuantiteStock();
                    }
                }
                activeAlertsCount = listAlertes.size();
                return null;
            }

            @Override
            protected void done() {
                try {
                    get(); // Lève l'exception si doInBackground a planté
                    
                    lblTotalProducts.setText(String.valueOf(totalProducts));
                    lblTotalAlerts.setText(String.valueOf(activeAlertsCount));
                    lblTotalStockValue.setText(String.format("%,.2f €", totalStockValue));

                    // Mettre à jour la table des stocks critiques
                    modelStockStatus.setRowCount(0);
                    int count = 0;
                    for (Produit p : listProduits) {
                        if (!p.isActif()) continue;
                        
                        String status = "NORMAL";
                        if (p.getQuantiteStock() <= 0) {
                            status = "RUPTURE";
                        } else if (p.getQuantiteStock() < p.getSeuilAlerte()) {
                            status = "ALERTE";
                        }

                        if (status.equals("RUPTURE") || status.equals("ALERTE")) {
                            modelStockStatus.addRow(new Object[]{
                                    p.getReference(),
                                    p.getNom(),
                                    p.getQuantiteStock() + " " + p.getUniteMesure(),
                                    p.getSeuilAlerte(),
                                    status
                            });
                            count++;
                            if (count >= 15) break; // Limiter aux 15 premiers pour l'affichage
                        }
                    }

                    // Mettre à jour la table des alertes
                    modelActiveAlerts.setRowCount(0);
                    for (AlerteRupture a : listAlertes) {
                        modelActiveAlerts.addRow(new Object[]{
                                a.getProduit().getNom(),
                                a.getQuantiteActuelle(),
                                a.getSeuilDeclenche(),
                                a.getDateDeclenchement() != null ? a.getDateDeclenchement().toString().replace("T", " ") : ""
                        });
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }.execute();
    }
}
