package com.gestionstock.view;

import com.gestionstock.service.AuthService;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.SQLException;

/**
 * Écran d'authentification de l'administrateur.
 */
public class LoginFrame extends JFrame {
    private final AuthService authService = new AuthService();
    private JTextField txtEmail;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private JLabel lblError;

    public LoginFrame() {
        setTitle("Connexion - Gestion de Stock");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(450, 550);
        setLocationRelativeTo(null);
        setResizable(false);
        
        // Composant racine avec un fond dégradé doux ou gris clair
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new GridBagLayout());
        mainPanel.setBackground(Theme.BG_LIGHT);
        setContentPane(mainPanel);

        // Conteneur de login (style Carte)
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Theme.CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(40, 40, 40, 40)
        ));
        card.setPreferredSize(new Dimension(360, 430));

        // Titre
        JLabel lblTitle = new JLabel("AUTHENTIFICATION");
        lblTitle.setFont(Theme.FONT_TITLE);
        lblTitle.setForeground(Theme.PRIMARY);
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(lblTitle);
        card.add(Box.createVerticalStrut(5));

        JLabel lblSub = new JLabel("Gestion de Stock d'Entreprise");
        lblSub.setFont(Theme.FONT_SMALL);
        lblSub.setForeground(Theme.TEXT_MUTED);
        lblSub.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(lblSub);
        card.add(Box.createVerticalStrut(30));

        // Email
        JLabel lblEmail = new JLabel("Adresse Email");
        lblEmail.setFont(Theme.FONT_BODY_BOLD);
        lblEmail.setForeground(Theme.TEXT_DARK);
        lblEmail.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lblEmail);
        card.add(Box.createVerticalStrut(5));

        txtEmail = new JTextField(20);
        txtEmail.setFont(Theme.FONT_BODY);
        txtEmail.setMaximumSize(new Dimension(300, 35));
        txtEmail.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        txtEmail.setText("lidao"); // Pré-remplir pour la démo
        card.add(txtEmail);
        card.add(Box.createVerticalStrut(20));

        // Mot de passe
        JLabel lblPassword = new JLabel("Mot de passe");
        lblPassword.setFont(Theme.FONT_BODY_BOLD);
        lblPassword.setForeground(Theme.TEXT_DARK);
        lblPassword.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lblPassword);
        card.add(Box.createVerticalStrut(5));

        txtPassword = new JPasswordField(20);
        txtPassword.setFont(Theme.FONT_BODY);
        txtPassword.setMaximumSize(new Dimension(300, 35));
        txtPassword.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        txtPassword.setText("lidao123"); // Pré-remplir pour la démo
        card.add(txtPassword);
        card.add(Box.createVerticalStrut(10));

        // Message d'erreur
        lblError = new JLabel(" ");
        lblError.setFont(Theme.FONT_SMALL_BOLD);
        lblError.setForeground(Theme.DANGER);
        lblError.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(lblError);
        card.add(Box.createVerticalStrut(20));

        // Bouton de connexion
        btnLogin = Theme.createModernButton("Se Connecter", Theme.PRIMARY, Color.WHITE);
        btnLogin.setMaximumSize(new Dimension(300, 45));
        btnLogin.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnLogin.addActionListener(this::handleLogin);
        card.add(btnLogin);

        mainPanel.add(card);
        getRootPane().setDefaultButton(btnLogin); // Permet de valider avec "Entrée"
    }

    private void handleLogin(ActionEvent e) {
        String email = txtEmail.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (email.isEmpty() || password.isEmpty()) {
            lblError.setText("Veuillez remplir tous les champs.");
            return;
        }

        btnLogin.setEnabled(false);
        lblError.setText("Connexion en cours...");

        // Exécuter l'authentification dans un thread séparé pour ne pas geler l'UI Swing
        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                return authService.login(email, password);
            }

            @Override
            protected void done() {
                try {
                    boolean success = get();
                    if (success) {
                        lblError.setText(" ");
                        // Ouvrir la fenêtre principale
                        SwingUtilities.invokeLater(() -> {
                            new MainFrame().setVisible(true);
                            dispose();
                        });
                    } else {
                        lblError.setText("Email ou mot de passe incorrect.");
                        btnLogin.setEnabled(true);
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                    lblError.setText("Erreur lors de la connexion.");
                    btnLogin.setEnabled(true);
                }
            }
        }.execute();
    }
}
