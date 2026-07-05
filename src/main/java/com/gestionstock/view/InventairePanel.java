package com.gestionstock.view;

import com.gestionstock.model.Inventaire;
import com.gestionstock.model.LigneInventaire;
import com.gestionstock.model.Produit;
import com.gestionstock.service.InventaireService;
import com.gestionstock.service.ProduitService;
import com.gestionstock.util.SessionManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class InventairePanel extends JPanel implements RefreshablePanel {
    private final InventaireService inventaireService = new InventaireService();
    private final ProduitService produitService = new ProduitService();

    private JTable tblInventaires;
    private DefaultTableModel modelInventaires;
    private List<Inventaire> currentInventaires = new ArrayList<>();

    // Section Détails Session
    private JPanel pnlDetailContainer;
    private JLabel lblSessionTitle;
    private JTable tblLignesInventaire;
    private DefaultTableModel modelLignesInventaire;
    private List<LigneInventaire> currentLignes = new ArrayList<>();

    private JComboBox<Produit> cbAddLineProduct;
    private JTextField txtAddLineQteReelle;
    private JTextField txtAddLineObs;
    private JButton btnAddLine;
    private JButton btnCloturer;

    private Inventaire selectedInventaire = null;

    public InventairePanel() {
        setLayout(new BorderLayout(20, 20));
        setBackground(Theme.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        // En-tête
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Theme.BG_LIGHT);
        JLabel title = new JLabel("Gestion des Sessions d'Inventaire");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.TEXT_DARK);
        headerPanel.add(title, BorderLayout.WEST);

        JButton btnLancer = Theme.createModernButton("Nouvel Inventaire", Theme.PRIMARY, Color.WHITE);
        btnLancer.addActionListener(e -> showCreateInventaireDialog());
        headerPanel.add(btnLancer, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // Layout principal scindé en 2 (Liste en haut ou à gauche, Détails à droite)
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(500);
        splitPane.setResizeWeight(0.4);
        splitPane.setBorder(null);
        splitPane.setBackground(Theme.BG_LIGHT);

        // --- GAUCHE : LISTE DES SESSIONS ---
        JPanel pnlLeft = Theme.createCardPanel();
        pnlLeft.setLayout(new BorderLayout(10, 10));
        JLabel lblLeftTitle = new JLabel("Sessions d'inventaire");
        lblLeftTitle.setFont(Theme.FONT_SUBTITLE);
        lblLeftTitle.setForeground(Theme.TEXT_DARK);
        pnlLeft.add(lblLeftTitle, BorderLayout.NORTH);

        modelInventaires = new DefaultTableModel(
                new Object[]{"ID", "Intitulé", "Date", "Statut", "Observations"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        tblInventaires = new JTable(modelInventaires);
        Theme.styleTable(tblInventaires);

        // Cacher la colonne ID
        tblInventaires.getColumnModel().getColumn(0).setMinWidth(0);
        tblInventaires.getColumnModel().getColumn(0).setMaxWidth(0);
        tblInventaires.getColumnModel().getColumn(0).setWidth(0);

        tblInventaires.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tblInventaires.getSelectedRow();
                if (row != -1) {
                    int id = (int) modelInventaires.getValueAt(row, 0);
                    loadInventaireDetails(id);
                }
            }
        });

        pnlLeft.add(new JScrollPane(tblInventaires), BorderLayout.CENTER);
        splitPane.setLeftComponent(pnlLeft);

        // --- DROITE : SAISIE & CONSULTATION DES LIGNES ---
        pnlDetailContainer = Theme.createCardPanel();
        pnlDetailContainer.setLayout(new BorderLayout(15, 15));
        
        lblSessionTitle = new JLabel("Sélectionnez une session pour voir les détails");
        lblSessionTitle.setFont(Theme.FONT_SUBTITLE);
        lblSessionTitle.setForeground(Theme.PRIMARY);
        pnlDetailContainer.add(lblSessionTitle, BorderLayout.NORTH);

        // Table des lignes d'inventaire
        modelLignesInventaire = new DefaultTableModel(
                new Object[]{"Produit", "Théorique", "Réel", "Écart", "Observations"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        tblLignesInventaire = new JTable(modelLignesInventaire);
        Theme.styleTable(tblLignesInventaire);

        // Custom renderer pour l'écart
        tblLignesInventaire.getColumnModel().getColumn(3).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (value != null) {
                    try {
                        int ecart = Integer.parseInt(value.toString());
                        setFont(Theme.FONT_BODY_BOLD);
                        if (ecart == 0) {
                            setForeground(Theme.SUCCESS);
                        } else {
                            setForeground(Theme.DANGER);
                        }
                    } catch (NumberFormatException e) {
                        setForeground(Theme.TEXT_DARK);
                    }
                }
                return c;
            }
        });

        pnlDetailContainer.add(new JScrollPane(tblLignesInventaire), BorderLayout.CENTER);

        // Formulaire d'ajout de ligne physique (uniquement si statut == EN_COURS)
        JPanel pnlAddLine = new JPanel(new GridBagLayout());
        pnlAddLine.setBackground(Theme.CARD_BG);
        pnlAddLine.setBorder(BorderFactory.createTitledBorder("Saisie d'une quantité réelle"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.weightx = 1.0;

        gbc.gridx = 0; gbc.gridy = 0;
        pnlAddLine.add(new JLabel("Produit :"), gbc);
        cbAddLineProduct = new JComboBox<>();
        cbAddLineProduct.setFont(Theme.FONT_BODY);
        gbc.gridx = 1; gbc.weightx = 2.0;
        pnlAddLine.add(cbAddLineProduct, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 1.0;
        pnlAddLine.add(new JLabel("Qté Réelle :"), gbc);
        txtAddLineQteReelle = new JTextField();
        txtAddLineQteReelle.setFont(Theme.FONT_BODY);
        gbc.gridx = 1;
        pnlAddLine.add(txtAddLineQteReelle, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        pnlAddLine.add(new JLabel("Observation :"), gbc);
        txtAddLineObs = new JTextField();
        txtAddLineObs.setFont(Theme.FONT_BODY);
        gbc.gridx = 1;
        pnlAddLine.add(txtAddLineObs, gbc);

        btnAddLine = Theme.createModernButton("Enregistrer Ligne", Theme.PRIMARY, Color.WHITE);
        btnAddLine.addActionListener(e -> ajouterLignePhysique());
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        pnlAddLine.add(btnAddLine, gbc);

        // Actions globales de session
        JPanel pnlSessionActions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pnlSessionActions.setBackground(Theme.CARD_BG);
        btnCloturer = Theme.createModernButton("Clôturer la Session (Ajuster Stocks)", Theme.DANGER, Color.WHITE);
        btnCloturer.setPreferredSize(new Dimension(280, 40));
        btnCloturer.addActionListener(e -> cloturerSession());
        pnlSessionActions.add(btnCloturer);

        JPanel pnlSouth = new JPanel(new BorderLayout(10, 10));
        pnlSouth.setBackground(Theme.CARD_BG);
        pnlSouth.add(pnlAddLine, BorderLayout.CENTER);
        pnlSouth.add(pnlSessionActions, BorderLayout.SOUTH);

        pnlDetailContainer.add(pnlSouth, BorderLayout.SOUTH);
        pnlDetailContainer.setVisible(false); // Caché par défaut tant qu'aucun inventaire n'est sélectionné

        splitPane.setRightComponent(pnlDetailContainer);
        add(splitPane, BorderLayout.CENTER);

        refreshData();
    }

    private void showCreateInventaireDialog() {
        JTextField txtIntitule = new JTextField();
        txtIntitule.setFont(Theme.FONT_BODY);
        JTextField txtDate = new JTextField(LocalDate.now().toString());
        txtDate.setFont(Theme.FONT_BODY);
        JTextArea txtObs = new JTextArea(3, 10);
        txtObs.setFont(Theme.FONT_BODY);

        Object[] message = {
                "Intitulé de la session *:", txtIntitule,
                "Date de l'inventaire (AAAA-MM-JJ) *:", txtDate,
                "Observations (facultatif) :", new JScrollPane(txtObs)
        };

        int option = JOptionPane.showConfirmDialog(this, message, "Lancer un nouvel inventaire", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            String intitule = txtIntitule.getText().trim();
            String dateStr = txtDate.getText().trim();
            String obs = txtObs.getText().trim();

            if (intitule.isEmpty() || dateStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Veuillez renseigner tous les champs obligatoires (*).", "Erreur", JOptionPane.WARNING_MESSAGE);
                return;
            }

            LocalDate date;
            try {
                date = LocalDate.parse(dateStr);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Format de date invalide (AAAA-MM-JJ).", "Erreur", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int idAdmin = SessionManager.isLoggedIn() ? SessionManager.getCurrentAdmin().getIdAdmin() : 1;

            new SwingWorker<Integer, Void>() {
                @Override
                protected Integer doInBackground() throws Exception {
                    return inventaireService.lancerSessionInventaire(intitule, idAdmin, date, obs);
                }

                @Override
                protected void done() {
                    try {
                        int id = get();
                        if (id > 0) {
                            JOptionPane.showMessageDialog(InventairePanel.this, "Session d'inventaire lancée avec succès !", "Succès", JOptionPane.INFORMATION_MESSAGE);
                            refreshData();
                            loadInventaireDetails(id);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }.execute();
        }
    }

    private void loadInventaireDetails(int id) {
        new SwingWorker<Void, Void>() {
            private List<LigneInventaire> lignes;
            private List<Produit> produits;

            @Override
            protected Void doInBackground() throws Exception {
                selectedInventaire = inventaireService.getInventaireById(id);
                lignes = inventaireService.getLignesByInventaire(id);
                produits = produitService.getAllProduits();
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    if (selectedInventaire == null) return;

                    currentLignes = lignes;

                    // Mettre à jour l'en-tête détails
                    lblSessionTitle.setText("Session : " + selectedInventaire.getIntitule() + 
                                            " (" + selectedInventaire.getStatut().name() + ")");
                    
                    if (selectedInventaire.getStatut() == Inventaire.StatutInventaire.CLOS) {
                        lblSessionTitle.setForeground(Theme.SUCCESS);
                        btnAddLine.setEnabled(false);
                        btnCloturer.setEnabled(false);
                    } else {
                        lblSessionTitle.setForeground(Theme.PRIMARY);
                        btnAddLine.setEnabled(true);
                        btnCloturer.setEnabled(true);
                    }

                    // Remplir la table des lignes
                    modelLignesInventaire.setRowCount(0);
                    for (LigneInventaire l : currentLignes) {
                        modelLignesInventaire.addRow(new Object[]{
                                l.getProduit().getNom() + " (" + l.getProduit().getReference() + ")",
                                l.getQuantiteTheorique(),
                                l.getQuantiteReelle(),
                                l.getEcart(),
                                l.getObservation() != null ? l.getObservation() : ""
                        });
                    }

                    // Charger les produits dans le combobox de saisie
                    cbAddLineProduct.removeAllItems();
                    for (Produit p : produits) {
                        if (p.isActif()) {
                            cbAddLineProduct.addItem(p);
                        }
                    }

                    pnlDetailContainer.setVisible(true);
                    pnlDetailContainer.revalidate();
                    pnlDetailContainer.repaint();

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }.execute();
    }

    private void ajouterLignePhysique() {
        if (selectedInventaire == null || selectedInventaire.getStatut() == Inventaire.StatutInventaire.CLOS) return;

        Produit p = (Produit) cbAddLineProduct.getSelectedItem();
        if (p == null) {
            JOptionPane.showMessageDialog(this, "Sélectionnez un produit.", "Erreur", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String qteStr = txtAddLineQteReelle.getText().trim();
        String obs = txtAddLineObs.getText().trim();

        if (qteStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veuillez renseigner la quantité réelle.", "Erreur", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int qteReelle;
        try {
            qteReelle = Integer.parseInt(qteStr);
            if (qteReelle < 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Quantité réelle invalide (doit être >= 0).", "Erreur de format", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Vérifier si le produit est déjà saisi dans cette session
        boolean exists = currentLignes.stream().anyMatch(l -> l.getProduit().getIdProduit() == p.getIdProduit());
        if (exists) {
            JOptionPane.showMessageDialog(this, "Ce produit a déjà fait l'objet d'une saisie physique dans cette session.", 
                                          "Saisie doublon", JOptionPane.WARNING_MESSAGE);
            return;
        }

        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                return inventaireService.ajouterLigneInventaire(selectedInventaire.getIdInventaire(), p.getIdProduit(), qteReelle, obs);
            }

            @Override
            protected void done() {
                try {
                    if (get()) {
                        txtAddLineQteReelle.setText("");
                        txtAddLineObs.setText("");
                        loadInventaireDetails(selectedInventaire.getIdInventaire());
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }.execute();
    }

    private void cloturerSession() {
        if (selectedInventaire == null || selectedInventaire.getStatut() == Inventaire.StatutInventaire.CLOS) return;

        int choice = JOptionPane.showConfirmDialog(this, 
                "Voulez-vous vraiment clôturer cette session d'inventaire ?\n" +
                "Cette opération va ajuster les stocks physiques en base de données et générer les mouvements correspondants.",
                "Confirmation de clôture", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (choice == JOptionPane.YES_OPTION) {
            String obs = JOptionPane.showInputDialog(this, "Observations de clôture (facultatif) :");
            
            new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() throws Exception {
                    inventaireService.cloturerInventaire(selectedInventaire.getIdInventaire(), obs);
                    return null;
                }

                @Override
                protected void done() {
                    try {
                        get();
                        JOptionPane.showMessageDialog(InventairePanel.this, "Session d'inventaire clôturée et stocks mis à jour !", "Clôture validée", JOptionPane.INFORMATION_MESSAGE);
                        refreshData();
                        loadInventaireDetails(selectedInventaire.getIdInventaire());
                    } catch (Exception e) {
                        e.printStackTrace();
                        JOptionPane.showMessageDialog(InventairePanel.this, "Erreur de clôture : " + e.getCause().getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }.execute();
        }
    }

    @Override
    public void refreshData() {
        new SwingWorker<List<Inventaire>, Void>() {
            @Override
            protected List<Inventaire> doInBackground() throws Exception {
                return inventaireService.getAllInventaires();
            }

            @Override
            protected void done() {
                try {
                    currentInventaires = get();
                    modelInventaires.setRowCount(0);
                    for (Inventaire inv : currentInventaires) {
                        modelInventaires.addRow(new Object[]{
                                inv.getIdInventaire(),
                                inv.getIntitule(),
                                inv.getDateInventaire().toString(),
                                inv.getStatut().name(),
                                inv.getObservation() != null ? inv.getObservation() : ""
                        });
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }.execute();
    }
}
