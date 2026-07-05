package com.gestionstock.view;

import com.gestionstock.model.Categorie;
import com.gestionstock.model.Produit;
import com.gestionstock.service.CategorieService;
import com.gestionstock.service.ProduitService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProduitPanel extends JPanel implements RefreshablePanel {
    private final ProduitService produitService = new ProduitService();
    private final CategorieService categorieService = new CategorieService();

    private JTable tblProduits;
    private DefaultTableModel modelProduits;
    private List<Produit> currentProducts = new ArrayList<>();

    // Éléments du formulaire
    private JTextField txtReference;
    private JTextField txtNom;
    private JTextArea txtDescription;
    private JComboBox<Categorie> cbCategorie;
    private JTextField txtUnite;
    private JTextField txtPrix;
    private JTextField txtSeuil;
    private JCheckBox chkActif;

    private JButton btnSave;
    private JButton btnNew;
    private JButton btnToggleActif;

    private Produit selectedProduit = null;

    public ProduitPanel() {
        setLayout(new BorderLayout(20, 20));
        setBackground(Theme.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        // En-tête
        JLabel title = new JLabel("Gestion des Produits");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.TEXT_DARK);
        add(title, BorderLayout.NORTH);

        // Layout séparé (SplitPane) pour Liste et Formulaire
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(650);
        splitPane.setResizeWeight(0.7);
        splitPane.setBorder(null);
        splitPane.setBackground(Theme.BG_LIGHT);

        // --- PARTIE GAUCHE : LISTE & RECHERCHE ---
        JPanel pnlLeft = new JPanel(new BorderLayout(10, 10));
        pnlLeft.setBackground(Theme.BG_LIGHT);

        // Barre de recherche
        JPanel pnlSearch = new JPanel(new BorderLayout(10, 10));
        pnlSearch.setBackground(Theme.BG_LIGHT);
        JTextField txtSearch = new JTextField();
        txtSearch.setFont(Theme.FONT_BODY);
        txtSearch.setPreferredSize(new Dimension(200, 35));
        txtSearch.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        txtSearch.putClientProperty("JTextField.placeholderText", "Rechercher par nom ou référence...");
        txtSearch.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                filterProducts(txtSearch.getText().trim());
            }
        });
        pnlSearch.add(new JLabel("Recherche :"), BorderLayout.WEST);
        pnlSearch.add(txtSearch, BorderLayout.CENTER);
        pnlLeft.add(pnlSearch, BorderLayout.NORTH);

        // Table
        modelProduits = new DefaultTableModel(
                new Object[]{"ID", "Référence", "Désignation", "Catégorie", "Prix U.", "Stock", "Seuil", "Statut"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        tblProduits = new JTable(modelProduits);
        Theme.styleTable(tblProduits);
        
        // Cacher la colonne ID
        tblProduits.getColumnModel().getColumn(0).setMinWidth(0);
        tblProduits.getColumnModel().getColumn(0).setMaxWidth(0);
        tblProduits.getColumnModel().getColumn(0).setWidth(0);

        tblProduits.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tblProduits.getSelectedRow();
                if (row != -1) {
                    int id = (int) modelProduits.getValueAt(row, 0);
                    loadProductToForm(id);
                }
            }
        });

        pnlLeft.add(new JScrollPane(tblProduits), BorderLayout.CENTER);
        splitPane.setLeftComponent(pnlLeft);

        // --- PARTIE DROITE : FORMULAIRE DE DETAIL ---
        JPanel pnlRight = Theme.createCardPanel();
        pnlRight.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.weightx = 1.0;

        // Titre Formulaire
        JLabel lblFormTitle = new JLabel("Détails du Produit");
        lblFormTitle.setFont(Theme.FONT_SUBTITLE);
        lblFormTitle.setForeground(Theme.PRIMARY);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        pnlRight.add(lblFormTitle, gbc);
        gbc.gridwidth = 1;

        // Référence
        gbc.gridx = 0; gbc.gridy = 1;
        pnlRight.add(new JLabel("Référence *"), gbc);
        txtReference = new JTextField();
        txtReference.setFont(Theme.FONT_BODY);
        txtReference.setPreferredSize(new Dimension(150, 32));
        gbc.gridx = 1;
        pnlRight.add(txtReference, gbc);

        // Nom / Désignation
        gbc.gridx = 0; gbc.gridy = 2;
        pnlRight.add(new JLabel("Nom Produit *"), gbc);
        txtNom = new JTextField();
        txtNom.setFont(Theme.FONT_BODY);
        txtNom.setPreferredSize(new Dimension(150, 32));
        gbc.gridx = 1;
        pnlRight.add(txtNom, gbc);

        // Catégorie
        gbc.gridx = 0; gbc.gridy = 3;
        pnlRight.add(new JLabel("Catégorie"), gbc);
        cbCategorie = new JComboBox<>();
        cbCategorie.setFont(Theme.FONT_BODY);
        cbCategorie.setPreferredSize(new Dimension(150, 32));
        gbc.gridx = 1;
        pnlRight.add(cbCategorie, gbc);

        // Unité de mesure
        gbc.gridx = 0; gbc.gridy = 4;
        pnlRight.add(new JLabel("Unité de Mesure"), gbc);
        txtUnite = new JTextField();
        txtUnite.setFont(Theme.FONT_BODY);
        txtUnite.setPreferredSize(new Dimension(150, 32));
        gbc.gridx = 1;
        pnlRight.add(txtUnite, gbc);

        // Prix Unitaire
        gbc.gridx = 0; gbc.gridy = 5;
        pnlRight.add(new JLabel("Prix Unitaire (€) *"), gbc);
        txtPrix = new JTextField();
        txtPrix.setFont(Theme.FONT_BODY);
        txtPrix.setPreferredSize(new Dimension(150, 32));
        gbc.gridx = 1;
        pnlRight.add(txtPrix, gbc);

        // Seuil Alerte
        gbc.gridx = 0; gbc.gridy = 6;
        pnlRight.add(new JLabel("Seuil d'Alerte *"), gbc);
        txtSeuil = new JTextField();
        txtSeuil.setFont(Theme.FONT_BODY);
        txtSeuil.setPreferredSize(new Dimension(150, 32));
        gbc.gridx = 1;
        pnlRight.add(txtSeuil, gbc);

        // Actif
        gbc.gridx = 0; gbc.gridy = 7;
        pnlRight.add(new JLabel("Actif"), gbc);
        chkActif = new JCheckBox("", true);
        chkActif.setFont(Theme.FONT_BODY);
        gbc.gridx = 1;
        pnlRight.add(chkActif, gbc);

        // Description
        gbc.gridx = 0; gbc.gridy = 8;
        pnlRight.add(new JLabel("Description"), gbc);
        txtDescription = new JTextArea(3, 15);
        txtDescription.setFont(Theme.FONT_BODY);
        txtDescription.setLineWrap(true);
        txtDescription.setBorder(BorderFactory.createLineBorder(Theme.BORDER_COLOR, 1));
        gbc.gridx = 1;
        pnlRight.add(new JScrollPane(txtDescription), gbc);

        // Boutons actions formulaire
        JPanel pnlButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pnlButtons.setBackground(Theme.CARD_BG);
        
        btnNew = Theme.createModernButton("Nouveau", Theme.TEXT_MUTED, Color.WHITE);
        btnNew.setPreferredSize(new Dimension(90, 35));
        btnNew.addActionListener(e -> clearForm());
        pnlButtons.add(btnNew);

        btnSave = Theme.createModernButton("Enregistrer", Theme.PRIMARY, Color.WHITE);
        btnSave.setPreferredSize(new Dimension(110, 35));
        btnSave.addActionListener(e -> saveProduct());
        pnlButtons.add(btnSave);

        btnToggleActif = Theme.createModernButton("Activer/Désact.", Theme.WARNING, Color.WHITE);
        btnToggleActif.setPreferredSize(new Dimension(140, 35));
        btnToggleActif.addActionListener(e -> toggleProductActif());
        pnlButtons.add(btnToggleActif);

        gbc.gridx = 0; gbc.gridy = 9; gbc.gridwidth = 2;
        gbc.weighty = 1.0;
        gbc.anchor = GridBagConstraints.SOUTH;
        pnlRight.add(pnlButtons, gbc);

        splitPane.setRightComponent(pnlRight);
        add(splitPane, BorderLayout.CENTER);

        refreshData();
    }

    private void loadProductToForm(int id) {
        selectedProduit = currentProducts.stream().filter(p -> p.getIdProduit() == id).findFirst().orElse(null);
        if (selectedProduit != null) {
            txtReference.setText(selectedProduit.getReference());
            txtNom.setText(selectedProduit.getNom());
            txtDescription.setText(selectedProduit.getDescription());
            txtUnite.setText(selectedProduit.getUniteMesure());
            txtPrix.setText(selectedProduit.getPrixUnitaire().toString());
            txtSeuil.setText(String.valueOf(selectedProduit.getSeuilAlerte()));
            chkActif.setSelected(selectedProduit.isActif());

            // Sélectionner la catégorie dans le ComboBox
            if (selectedProduit.getCategorie() != null) {
                for (int i = 0; i < cbCategorie.getItemCount(); i++) {
                    Categorie c = cbCategorie.getItemAt(i);
                    if (c != null && c.getIdCategorie() == selectedProduit.getCategorie().getIdCategorie()) {
                        cbCategorie.setSelectedIndex(i);
                        break;
                    }
                }
            } else {
                cbCategorie.setSelectedIndex(0);
            }
        }
    }

    private void clearForm() {
        selectedProduit = null;
        txtReference.setText("");
        txtNom.setText("");
        txtDescription.setText("");
        txtUnite.setText("unité");
        txtPrix.setText("0.00");
        txtSeuil.setText("5");
        chkActif.setSelected(true);
        if (cbCategorie.getItemCount() > 0) {
            cbCategorie.setSelectedIndex(0);
        }
        tblProduits.clearSelection();
    }

    private void saveProduct() {
        String ref = txtReference.getText().trim();
        String nom = txtNom.getText().trim();
        String desc = txtDescription.getText().trim();
        String unite = txtUnite.getText().trim();
        String prixStr = txtPrix.getText().trim();
        String seuilStr = txtSeuil.getText().trim();
        Categorie cat = (Categorie) cbCategorie.getSelectedItem();

        if (ref.isEmpty() || nom.isEmpty() || prixStr.isEmpty() || seuilStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veuillez remplir les champs obligatoires (*).", "Erreur de validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        BigDecimal prix;
        int seuil;
        try {
            prix = new BigDecimal(prixStr);
            seuil = Integer.parseInt(seuilStr);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Prix ou seuil invalides.", "Erreur de format", JOptionPane.ERROR_MESSAGE);
            return;
        }

        boolean isNew = (selectedProduit == null);
        Produit p = isNew ? new Produit() : selectedProduit;
        p.setReference(ref);
        p.setNom(nom);
        p.setDescription(desc);
        p.setUniteMesure(unite);
        p.setPrixUnitaire(prix);
        p.setSeuilAlerte(seuil);
        p.setActif(chkActif.isSelected());
        
        // Gérer la valeur par défaut pour "Pas de catégorie"
        if (cat != null && cat.getIdCategorie() == 0) {
            p.setCategorie(null);
        } else {
            p.setCategorie(cat);
        }

        new SwingWorker<Boolean, Void>() {
            private String errorMsg = null;

            @Override
            protected Boolean doInBackground() throws Exception {
                try {
                    if (isNew) {
                        return produitService.createProduit(p);
                    } else {
                        return produitService.updateProduit(p);
                    }
                } catch (IllegalArgumentException e) {
                    errorMsg = e.getMessage();
                    return false;
                }
            }

            @Override
            protected void done() {
                try {
                    boolean success = get();
                    if (success) {
                        JOptionPane.showMessageDialog(ProduitPanel.this, "Produit enregistré avec succès !", "Succès", JOptionPane.INFORMATION_MESSAGE);
                        clearForm();
                        refreshData();
                    } else {
                        JOptionPane.showMessageDialog(ProduitPanel.this, errorMsg != null ? errorMsg : "Erreur lors de l'enregistrement.", "Erreur", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }.execute();
    }

    private void toggleProductActif() {
        if (selectedProduit == null) {
            JOptionPane.showMessageDialog(this, "Sélectionnez d'abord un produit.", "Avertissement", JOptionPane.WARNING_MESSAGE);
            return;
        }

        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                return produitService.setProduitActif(selectedProduit.getIdProduit(), !selectedProduit.isActif());
            }

            @Override
            protected void done() {
                try {
                    if (get()) {
                        JOptionPane.showMessageDialog(ProduitPanel.this, "Statut du produit modifié !", "Succès", JOptionPane.INFORMATION_MESSAGE);
                        clearForm();
                        refreshData();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }.execute();
    }

    private void filterProducts(String query) {
        modelProduits.setRowCount(0);
        for (Produit p : currentProducts) {
            if (p.getNom().toLowerCase().contains(query.toLowerCase()) || 
                p.getReference().toLowerCase().contains(query.toLowerCase())) {
                
                modelProduits.addRow(new Object[]{
                        p.getIdProduit(),
                        p.getReference(),
                        p.getNom(),
                        p.getCategorie() != null ? p.getCategorie().getNomCategorie() : "Non classé",
                        p.getPrixUnitaire() + " €",
                        p.getQuantiteStock() + " " + p.getUniteMesure(),
                        p.getSeuilAlerte(),
                        p.isActif() ? "ACTIF" : "INACTIF"
                });
            }
        }
    }

    @Override
    public void refreshData() {
        new SwingWorker<Void, Void>() {
            private List<Produit> list;
            private List<Categorie> categories;

            @Override
            protected Void doInBackground() throws Exception {
                list = produitService.getAllProduits();
                categories = categorieService.getAllCategories();
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    currentProducts = list;

                    // Mettre à jour le tableau
                    filterProducts("");

                    // Mettre à jour le ComboBox des catégories
                    cbCategorie.removeAllItems();
                    cbCategorie.addItem(new Categorie(0, "Aucune catégorie", "", null));
                    for (Categorie c : categories) {
                        cbCategorie.addItem(c);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }.execute();
    }
}
