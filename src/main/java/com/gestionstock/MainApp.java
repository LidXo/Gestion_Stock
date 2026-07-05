package com.gestionstock;

import com.gestionstock.view.LoginFrame;
import javax.swing.*;

/**
 * Point d'entrée principal de l'application.
 */
public class MainApp {
    public static void main(String[] args) {
        // Appliquer un Look and Feel moderne et flat
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            // Repli sur le look and feel système par défaut
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }

        // Lancement de l'application graphique
        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }
}
