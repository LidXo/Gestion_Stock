package com.gestionstock.view;

import com.gestionstock.model.Categorie;
import com.gestionstock.service.CategorieService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CategoriePanel extends JPanel implements RefreshablePanel {
    private final CategorieService categorieService = new CategorieService();

    private JTable tblCategories;
    private DefaultTableModel modelCategories;
    private List<Categorie> currentCategories = new ArrayList<>();

    private JTextField txtNom;
    private JTextArea txtDescription;

    private JButton btnSave;
    private JButton btnNew;
    private JButton btnDelete;

    private Categorie selectedCategorie = null;

    public CategoriePanel() {
        setLayout(new BorderLayout(20, 20));
        setBackground(Theme.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        // En-tête
        JLabel title = new JLabel("Gestion des Catégories");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.TEXT_DARK);
        add(title, BorderLayout.NORTH);

        // Layout séparé (SplitPane)
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(650);
        splitPane.setResizeWeight(0.7);
        splitPane.setBorder(null);
        splitPane.setBackground(Theme.BG_LIGHT);

        // --- GAUCHE : TABLE ---
        JPanel pnlLeft = new JPanel(new BorderLayout(10, 10));
        pnlLeft.setBackground(Theme.BG_LIGHT);

        modelCategories = new DefaultTableModel(
                new Object[]{"ID", "Nom Catégorie", "Description", "Date création"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        tblCategories = new JTable(modelCategories);
        Theme.styleTable(tblCategories);

        // Cacher la colonne ID
        tblCategories.getColumnModel().getColumn(0).setMinWidth(0);
        tblCategories.getColumnModel().getColumn(0).setMaxWidth(0);
        tblCategories.getColumnModel().getColumn(0).setWidth(0);

        tblCategories.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tblCategories.getSelectedRow();
                if (row != -1) {
                    int id = (int) modelCategories.getValueAt(row, 0);
                    loadCategorieToForm(id);
                }
            }
        });

        pnlLeft.add(new JScrollPane(tblCategories), BorderLayout.CENTER);
        splitPane.setLeftComponent(pnlLeft);

        // --- DROITE : FORMULAIRE ---
        JPanel pnlRight = Theme.createCardPanel();
        pnlRight.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.weightx = 1.0;

        JLabel lblFormTitle = new JLabel("Détails de la Catégorie");
        lblFormTitle.setFont(Theme.FONT_SUBTITLE);
        lblFormTitle.setForeground(Theme.PRIMARY);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        pnlRight.add(lblFormTitle, gbc);
        gbc.gridwidth = 1;

        // Nom Catégorie
        gbc.gridx = 0; gbc.gridy = 1;
        pnlRight.add(new JLabel("Nom Catégorie *"), gbc);
        txtNom = new JTextField();
        txtNom.setFont(Theme.FONT_BODY);
        txtNom.setPreferredSize(new Dimension(150, 32));
        gbc.gridx = 1;
        pnlRight.add(txtNom, gbc);

        // Description
        gbc.gridx = 0; gbc.gridy = 2;
        pnlRight.add(new JLabel("Description"), gbc);
        txtDescription = new JTextArea(4, 15);
        txtDescription.setFont(Theme.FONT_BODY);
        txtDescription.setLineWrap(true);
        txtDescription.setBorder(BorderFactory.createLineBorder(Theme.BORDER_COLOR, 1));
        gbc.gridx = 1;
        pnlRight.add(new JScrollPane(txtDescription), gbc);

        // Boutons actions
        JPanel pnlButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pnlButtons.setBackground(Theme.CARD_BG);

        btnNew = Theme.createModernButton("Nouveau", Theme.TEXT_MUTED, Color.WHITE);
        btnNew.setPreferredSize(new Dimension(90, 35));
        btnNew.addActionListener(e -> clearForm());
        pnlButtons.add(btnNew);

        btnSave = Theme.createModernButton("Enregistrer", Theme.PRIMARY, Color.WHITE);
        btnSave.setPreferredSize(new Dimension(110, 35));
        btnSave.addActionListener(e -> saveCategorie());
        pnlButtons.add(btnSave);

        btnDelete = Theme.createModernButton("Supprimer", Theme.DANGER, Color.WHITE);
        btnDelete.setPreferredSize(new Dimension(110, 35));
        btnDelete.addActionListener(e -> deleteCategorie());
        pnlButtons.add(btnDelete);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        gbc.weighty = 1.0;
        gbc.anchor = GridBagConstraints.SOUTH;
        pnlRight.add(pnlButtons, gbc);

        splitPane.setRightComponent(pnlRight);
        add(splitPane, BorderLayout.CENTER);

        refreshData();
    }

    private void loadCategorieToForm(int id) {
        selectedCategorie = currentCategories.stream().filter(c -> c.getIdCategorie() == id).findFirst().orElse(null);
        if (selectedCategorie != null) {
            txtNom.setText(selectedCategorie.getNomCategorie());
            txtDescription.setText(selectedCategorie.getDescription());
        }
    }

    private void clearForm() {
        selectedCategorie = null;
        txtNom.setText("");
        txtDescription.setText("");
        tblCategories.clearSelection();
    }

    private void saveCategorie() {
        String nom = txtNom.getText().trim();
        String desc = txtDescription.getText().trim();

        if (nom.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Le nom de la catégorie est requis.", "Erreur", JOptionPane.WARNING_MESSAGE);
            return;
        }

        boolean isNew = (selectedCategorie == null);
        Categorie c = isNew ? new Categorie() : selectedCategorie;
        c.setNomCategorie(nom);
        c.setDescription(desc);

        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                if (isNew) {
                    return categorieService.createCategorie(c);
                } else {
                    return categorieService.updateCategorie(c);
                }
            }

            @Override
            protected void done() {
                try {
                    if (get()) {
                        JOptionPane.showMessageDialog(CategoriePanel.this, "Catégorie enregistrée !", "Succès", JOptionPane.INFORMATION_MESSAGE);
                        clearForm();
                        refreshData();
                    } else {
                        JOptionPane.showMessageDialog(CategoriePanel.this, "Impossible d'enregistrer la catégorie (doublon possible).", "Erreur", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }.execute();
    }

    private void deleteCategorie() {
        if (selectedCategorie == null) {
            JOptionPane.showMessageDialog(this, "Sélectionnez d'abord une catégorie.", "Avertissement", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int choice = JOptionPane.showConfirmDialog(this, 
                "Voulez-vous vraiment supprimer cette catégorie ? (Les produits associés deviendront non classés)", 
                "Confirmation de suppression", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        
        if (choice == JOptionPane.YES_OPTION) {
            new SwingWorker<Boolean, Void>() {
                @Override
                protected Boolean doInBackground() throws Exception {
                    return categorieService.deleteCategorie(selectedCategorie.getIdCategorie());
                }

                @Override
                protected void done() {
                    try {
                        if (get()) {
                            JOptionPane.showMessageDialog(CategoriePanel.this, "Catégorie supprimée avec succès !", "Succès", JOptionPane.INFORMATION_MESSAGE);
                            clearForm();
                            refreshData();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }.execute();
        }
    }

    @Override
    public void refreshData() {
        new SwingWorker<List<Categorie>, Void>() {
            @Override
            protected List<Categorie> doInBackground() throws Exception {
                return categorieService.getAllCategories();
            }

            @Override
            protected void done() {
                try {
                    currentCategories = get();
                    modelCategories.setRowCount(0);
                    for (Categorie c : currentCategories) {
                        modelCategories.addRow(new Object[]{
                                c.getIdCategorie(),
                                c.getNomCategorie(),
                                c.getDescription() != null ? c.getDescription() : "",
                                c.getDateCreation() != null ? c.getDateCreation().toString().replace("T", " ") : ""
                        });
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }.execute();
    }
}
