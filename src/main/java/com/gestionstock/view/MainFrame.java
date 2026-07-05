package com.gestionstock.view;

import com.gestionstock.util.SessionManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

/**
 * Fenêtre principale de l'application avec menu latéral et zone de contenu dynamique.
 */
public class MainFrame extends JFrame {
    private CardLayout cardLayout;
    private JPanel contentPanel;
    
    // Boutons de navigation
    private JButton btnDashboard;
    private JButton btnProduits;
    private JButton btnCategories;
    private JButton btnMouvements;
    private JButton btnHistorique;
    private JButton btnInventaires;
    private JButton btnLogout;

    public MainFrame() {
        setTitle("Gestion de Stock d'Entreprise");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setMinimumSize(new Dimension(1000, 700));
        setLocationRelativeTo(null);

        // Panneau principal avec BorderLayout
        JPanel mainPanel = new JPanel(new BorderLayout());
        setContentPane(mainPanel);

        // 1. MENU LATÉRAL (Sidebar)
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(Theme.SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(240, getHeight()));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 15, 20, 15));

        // En-tête Sidebar
        JLabel lblAppName = new JLabel("STOCKS ADMIN");
        lblAppName.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblAppName.setForeground(Color.WHITE);
        lblAppName.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(lblAppName);

        JLabel lblUser = new JLabel("Connecté en tant que " + 
                (SessionManager.isLoggedIn() ? SessionManager.getCurrentAdmin().getPrenom() : "Admin"));
        lblUser.setFont(Theme.FONT_SMALL);
        lblUser.setForeground(Theme.TEXT_MUTED);
        lblUser.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(Box.createVerticalStrut(5));
        sidebar.add(lblUser);
        sidebar.add(Box.createVerticalStrut(40));

        // Ajout des boutons de navigation dans la Sidebar
        btnDashboard = createSidebarButton("Tableau de bord");
        btnProduits = createSidebarButton("Gestion Produits");
        btnCategories = createSidebarButton("Gestion Catégories");
        btnMouvements = createSidebarButton("Entrées / Sorties");
        btnHistorique = createSidebarButton("Historique Stock");
        btnInventaires = createSidebarButton("Inventaires");
        
        sidebar.add(btnDashboard);
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(btnProduits);
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(btnCategories);
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(btnMouvements);
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(btnHistorique);
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(btnInventaires);

        // Espacement et bouton de déconnexion
        sidebar.add(Box.createVerticalGlue());
        btnLogout = createSidebarButton("Déconnexion");
        btnLogout.setForeground(Theme.DANGER);
        sidebar.add(btnLogout);

        mainPanel.add(sidebar, BorderLayout.WEST);

        // 2. ZONE DE CONTENU (CardLayout)
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(Theme.BG_LIGHT);

        // Instanciation des différents écrans
        contentPanel.add(new DashboardPanel(this), "DASHBOARD");
        contentPanel.add(new ProduitPanel(), "PRODUITS");
        contentPanel.add(new CategoriePanel(), "CATEGORIES");
        contentPanel.add(new MouvementPanel(this), "MOUVEMENTS");
        contentPanel.add(new HistoriquePanel(), "HISTORIQUE");
        contentPanel.add(new InventairePanel(), "INVENTAIRES");

        mainPanel.add(contentPanel, BorderLayout.CENTER);

        // Actions de navigation
        btnDashboard.addActionListener(e -> showPanel("DASHBOARD"));
        btnProduits.addActionListener(e -> showPanel("PRODUITS"));
        btnCategories.addActionListener(e -> showPanel("CATEGORIES"));
        btnMouvements.addActionListener(e -> showPanel("MOUVEMENTS"));
        btnHistorique.addActionListener(e -> showPanel("HISTORIQUE"));
        btnInventaires.addActionListener(e -> showPanel("INVENTAIRES"));
        btnLogout.addActionListener(this::handleLogout);

        // Afficher l'écran par défaut
        showPanel("DASHBOARD");
    }

    public void showPanel(String name) {
        cardLayout.show(contentPanel, name);
        // Mettre à jour l'état actif des boutons
        updateSidebarSelection(name);
        
        // Rafraîchir les données du panel affiché si nécessaire
        Component[] components = contentPanel.getComponents();
        for (Component comp : components) {
            if (comp.isVisible()) {
                if (comp instanceof RefreshablePanel) {
                    ((RefreshablePanel) comp).refreshData();
                }
            }
        }
    }

    private void updateSidebarSelection(String panelName) {
        resetSidebarButtons();
        switch (panelName) {
            case "DASHBOARD" -> highlightButton(btnDashboard);
            case "PRODUITS" -> highlightButton(btnProduits);
            case "CATEGORIES" -> highlightButton(btnCategories);
            case "MOUVEMENTS" -> highlightButton(btnMouvements);
            case "HISTORIQUE" -> highlightButton(btnHistorique);
            case "INVENTAIRES" -> highlightButton(btnInventaires);
        }
    }

    private void highlightButton(JButton btn) {
        btn.setBackground(Theme.PRIMARY);
        btn.setForeground(Color.WHITE);
    }

    private void resetSidebarButtons() {
        Color bg = Theme.SIDEBAR_BG;
        Color fg = Theme.SIDEBAR_TEXT;
        btnDashboard.setBackground(bg);
        btnDashboard.setForeground(fg);
        btnProduits.setBackground(bg);
        btnProduits.setForeground(fg);
        btnCategories.setBackground(bg);
        btnCategories.setForeground(fg);
        btnMouvements.setBackground(bg);
        btnMouvements.setForeground(fg);
        btnHistorique.setBackground(bg);
        btnHistorique.setForeground(fg);
        btnInventaires.setBackground(bg);
        btnInventaires.setForeground(fg);
    }

    private JButton createSidebarButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(Theme.FONT_BODY_BOLD);
        btn.setForeground(Theme.SIDEBAR_TEXT);
        btn.setBackground(Theme.SIDEBAR_BG);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(210, 45));
        btn.setPreferredSize(new Dimension(210, 45));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (btn.getBackground() != Theme.PRIMARY) {
                    btn.setBackground(Theme.SIDEBAR_HOVER);
                    btn.setForeground(Color.WHITE);
                }
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                if (btn.getBackground() != Theme.PRIMARY) {
                    btn.setBackground(Theme.SIDEBAR_BG);
                    btn.setForeground(Theme.SIDEBAR_TEXT);
                }
            }
        });

        return btn;
    }

    private void handleLogout(ActionEvent e) {
        int choice = JOptionPane.showConfirmDialog(this, 
                "Êtes-vous sûr de vouloir vous déconnecter ?", 
                "Déconnexion", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            SessionManager.logout();
            SwingUtilities.invokeLater(() -> {
                new LoginFrame().setVisible(true);
                dispose();
            });
        }
    }
}
