package com.gestionstock.view;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;

/**
 * Design System de l'application. Contient les constantes de couleurs,
 * polices et styles pour garantir une interface premium et moderne.
 */
public class Theme {
    // Couleurs de base
    public static final Color BG_LIGHT = new Color(248, 250, 252); // Gris très clair (slate-50)
    public static final Color CARD_BG = Color.WHITE;
    public static final Color PRIMARY = new Color(79, 70, 229); // Violet/Bleu royal (indigo-600)
    public static final Color PRIMARY_HOVER = new Color(67, 56, 202);
    public static final Color TEXT_DARK = new Color(15, 23, 42); // Slate-900
    public static final Color TEXT_MUTED = new Color(100, 116, 139); // Slate-500
    public static final Color BORDER_COLOR = new Color(226, 232, 240); // Slate-200

    // Couleurs sémantiques
    public static final Color SUCCESS = new Color(16, 185, 129); // Vert émeraude
    public static final Color WARNING = new Color(245, 158, 11); // Ambre/Orange
    public static final Color DANGER = new Color(239, 68, 68); // Rouge rose
    
    // Sidebar
    public static final Color SIDEBAR_BG = new Color(15, 23, 42); // Noir ardoise (slate-900)
    public static final Color SIDEBAR_HOVER = new Color(30, 41, 59); // Slate-800
    public static final Color SIDEBAR_TEXT = new Color(203, 213, 225); // Slate-300

    // Polices
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_BODY_BOLD = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_SMALL_BOLD = new Font("Segoe UI", Font.BOLD, 12);

    /**
     * Applique un style moderne aux JTable (en-tête plat, police, sélection, hauteur des lignes).
     */
    public static void styleTable(JTable table) {
        table.setFont(FONT_BODY);
        table.setRowHeight(35);
        table.setGridColor(BORDER_COLOR);
        table.setSelectionBackground(new Color(238, 242, 255)); // Indigo-50
        table.setSelectionForeground(PRIMARY);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_BODY_BOLD);
        header.setBackground(Color.WHITE);
        header.setForeground(TEXT_DARK);
        header.setPreferredSize(new Dimension(100, 40));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, BORDER_COLOR));

        // Aligner le texte de l'en-tête à gauche
        DefaultTableCellRenderer headerRenderer = (DefaultTableCellRenderer) header.getDefaultRenderer();
        headerRenderer.setHorizontalAlignment(JLabel.LEFT);
    }

    /**
     * Crée un bouton moderne avec effet de survol.
     */
    public static JButton createModernButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BODY_BOLD);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(150, 40));

        // Coins arrondis légers via UI
        btn.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (bg.equals(PRIMARY)) {
                    btn.setBackground(PRIMARY_HOVER);
                } else {
                    btn.setBackground(bg.darker());
                }
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(bg);
            }
        });

        return btn;
    }

    /**
     * Crée un panneau de type "Carte" avec bordure discrète.
     */
    public static JPanel createCardPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(CARD_BG);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        return panel;
    }
}
