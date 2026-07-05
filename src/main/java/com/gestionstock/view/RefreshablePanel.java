package com.gestionstock.view;

/**
 * Interface pour les panneaux Swing nécessitant un rafraîchissement des données
 * lors de leur affichage à l'écran.
 */
public interface RefreshablePanel {
    void refreshData();
}
