package com.gestionstock.view;

import com.gestionstock.model.MouvementStock;
import com.gestionstock.model.Produit;
import com.gestionstock.service.ProduitService;
import com.gestionstock.service.StockService;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class HistoriquePanel extends JPanel implements RefreshablePanel {
    private final ProduitService produitService = new ProduitService();
    private final StockService stockService = new StockService();

    private JComboBox<Object> cbProduitFilter;
    private JComboBox<String> cbTypeFilter;
    private JTextField txtDateDebut;
    private JTextField txtDateFin;

    private JTable tblHistorique;
    private DefaultTableModel modelHistorique;
    private List<MouvementStock> currentMouvements = new ArrayList<>();

    public HistoriquePanel() {
        setLayout(new BorderLayout(20, 20));
        setBackground(Theme.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        // En-tête
        JLabel title = new JLabel("Historique des Mouvements de Stock");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.TEXT_DARK);
        add(title, BorderLayout.NORTH);

        // --- SECTION FILTRES ---
        JPanel pnlFilters = Theme.createCardPanel();
        pnlFilters.setLayout(new FlowLayout(FlowLayout.LEFT, 15, 10));
        pnlFilters.setPreferredSize(new Dimension(1150, 65)); // Conserver la largeur élargie pour éviter les retours à la ligne

        pnlFilters.add(new JLabel("Produit :"));
        cbProduitFilter = new JComboBox<>();
        cbProduitFilter.setFont(Theme.FONT_BODY);
        cbProduitFilter.setPreferredSize(new Dimension(180, 32));
        pnlFilters.add(cbProduitFilter);

        pnlFilters.add(new JLabel("Type :"));
        cbTypeFilter = new JComboBox<>(new String[]{"TOUS", "ENTREE", "SORTIE"});
        cbTypeFilter.setFont(Theme.FONT_BODY);
        cbTypeFilter.setPreferredSize(new Dimension(100, 32));
        pnlFilters.add(cbTypeFilter);

        pnlFilters.add(new JLabel("Du :"));
        txtDateDebut = new JTextField(8);
        txtDateDebut.setFont(Theme.FONT_BODY);
        txtDateDebut.setPreferredSize(new Dimension(85, 32));
        txtDateDebut.setToolTipText("Format: AAAA-MM-JJ");
        pnlFilters.add(txtDateDebut);

        pnlFilters.add(new JLabel("Au :"));
        txtDateFin = new JTextField(8);
        txtDateFin.setFont(Theme.FONT_BODY);
        txtDateFin.setPreferredSize(new Dimension(85, 32));
        txtDateFin.setToolTipText("Format: AAAA-MM-JJ");
        pnlFilters.add(txtDateFin);

        JButton btnFiltrer = Theme.createModernButton("Filtrer", Theme.PRIMARY, Color.WHITE);
        btnFiltrer.setPreferredSize(new Dimension(90, 32));
        btnFiltrer.addActionListener(e -> filterMouvements());
        pnlFilters.add(btnFiltrer);

        JButton btnExport = Theme.createModernButton("Exporter CSV", Theme.SUCCESS, Color.WHITE);
        btnExport.setPreferredSize(new Dimension(120, 32));
        btnExport.addActionListener(e -> exportToCSV());
        pnlFilters.add(btnExport);

        // --- SECTION TABLEAU ---
        modelHistorique = new DefaultTableModel(
                new Object[]{"Date", "Référence", "Produit", "Type", "Quantité", "Stock Avant", "Stock Après", "Motif", "Réf. Doc", "Opérateur"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        tblHistorique = new JTable(modelHistorique);
        Theme.styleTable(tblHistorique);

        // Custom Renderer pour colorer les types de mouvement
        tblHistorique.getColumnModel().getColumn(3).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                java.awt.Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (value != null) {
                    String type = value.toString();
                    setFont(Theme.FONT_BODY_BOLD);
                    if (type.equals("ENTREE")) {
                        setForeground(Theme.SUCCESS);
                    } else {
                        setForeground(Theme.DANGER);
                    }
                }
                return c;
            }
        });

        JPanel pnlCenter = new JPanel(new BorderLayout(0, 15));
        pnlCenter.setBackground(Theme.BG_LIGHT);
        pnlCenter.add(pnlFilters, BorderLayout.NORTH);
        pnlCenter.add(new JScrollPane(tblHistorique), BorderLayout.CENTER);

        add(pnlCenter, BorderLayout.CENTER);

        refreshData();
    }

    private void filterMouvements() {
        Object item = cbProduitFilter.getSelectedItem();
        Integer idProduit = null;
        if (item instanceof Produit) {
            idProduit = ((Produit) item).getIdProduit();
        }

        String typeMvt = cbTypeFilter.getSelectedItem().toString();
        if (typeMvt.equals("TOUS")) typeMvt = null;

        String dateDebut = txtDateDebut.getText().trim();
        String dateFin = txtDateFin.getText().trim();
        
        // Regex de validation basique AAAA-MM-JJ
        String dateRegex = "^\\d{4}-\\d{2}-\\d{2}$";
        if (!dateDebut.isEmpty() && !dateDebut.matches(dateRegex)) {
            JOptionPane.showMessageDialog(this, "Format de date de début invalide (attendu: AAAA-MM-JJ).", "Format incorrect", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!dateFin.isEmpty() && !dateFin.matches(dateRegex)) {
            JOptionPane.showMessageDialog(this, "Format de date de fin invalide (attendu: AAAA-MM-JJ).", "Format incorrect", JOptionPane.WARNING_MESSAGE);
            return;
        }

        final Integer finalIdProduit = idProduit;
        final String finalTypeMvt = typeMvt;
        final String finalDateDebut = dateDebut.isEmpty() ? null : dateDebut;
        final String finalDateFin = dateFin.isEmpty() ? null : dateFin;

        new SwingWorker<List<MouvementStock>, Void>() {
            @Override
            protected List<MouvementStock> doInBackground() throws Exception {
                return stockService.getMouvementsFiltrés(finalIdProduit, finalDateDebut, finalDateFin, finalTypeMvt);
            }

            @Override
            protected void done() {
                try {
                    currentMouvements = get();
                    modelHistorique.setRowCount(0);
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                    
                    for (MouvementStock m : currentMouvements) {
                        modelHistorique.addRow(new Object[]{
                                m.getDateMouvement() != null ? m.getDateMouvement().format(formatter) : "",
                                m.getProduit().getReference(),
                                m.getProduit().getNom(),
                                m.getTypeMouvement().name(),
                                m.getQuantite(),
                                m.getQuantiteAvant(),
                                m.getQuantiteApres(),
                                m.getMotif(),
                                m.getReferenceDoc() != null ? m.getReferenceDoc() : "",
                                m.getAdministrateur().getPrenom() + " " + m.getAdministrateur().getNom()
                        });
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }.execute();
    }

    private void exportToCSV() {
        if (currentMouvements.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Aucune donnée à exporter.", "Export CSV", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Enregistrer l'export CSV");
        fileChooser.setSelectedFile(new File("historique_mouvements.csv"));
        
        int userSelection = fileChooser.showSaveDialog(this);
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            
            try (FileWriter csvWriter = new FileWriter(fileToSave)) {
                // Écriture de l'en-tête (UTF-8 avec BOM pour compatibilité Excel automatique)
                csvWriter.write('\ufeff');
                csvWriter.write("Date;Référence;Produit;Type;Quantité;Stock Avant;Stock Après;Motif;Document;Opérateur\n");
                
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                for (MouvementStock m : currentMouvements) {
                    csvWriter.write(String.format("%s;%s;%s;%s;%d;%d;%d;%s;%s;%s\n",
                            m.getDateMouvement() != null ? m.getDateMouvement().format(formatter) : "",
                            m.getProduit().getReference(),
                            m.getProduit().getNom().replace(";", ","),
                            m.getTypeMouvement().name(),
                            m.getQuantite(),
                            m.getQuantiteAvant(),
                            m.getQuantiteApres(),
                            m.getMotif() != null ? m.getMotif().replace(";", ",") : "",
                            m.getReferenceDoc() != null ? m.getReferenceDoc().replace(";", ",") : "",
                            m.getAdministrateur().getPrenom() + " " + m.getAdministrateur().getNom()
                    ));
                }
                
                JOptionPane.showMessageDialog(this, "Export CSV réalisé avec succès !", "Export réussi", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Erreur d'écriture du fichier : " + e.getMessage(), "Erreur d'export", JOptionPane.ERROR_MESSAGE);
            }
        }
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
                    
                    // Sauvegarder la sélection actuelle pour la restaurer
                    Object prevProd = cbProduitFilter.getSelectedItem();

                    // Remplir les produits
                    cbProduitFilter.removeAllItems();
                    cbProduitFilter.addItem("Tous les produits");
                    for (Produit p : list) {
                        cbProduitFilter.addItem(p);
                    }

                    // Restaurer les sélections
                    if (prevProd != null) cbProduitFilter.setSelectedItem(prevProd);

                    filterMouvements(); // Recharger les données d'historique
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }.execute();
    }
}
