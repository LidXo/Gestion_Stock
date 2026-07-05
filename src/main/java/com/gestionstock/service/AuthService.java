package com.gestionstock.service;

import com.gestionstock.dao.AdministrateurDAO;
import com.gestionstock.dao.impl.AdministrateurDAOImpl;
import com.gestionstock.model.Administrateur;
import com.gestionstock.util.HashUtil;
import com.gestionstock.util.SessionManager;

import java.sql.SQLException;

/**
 * Service gérant l'authentification des administrateurs.
 */
public class AuthService {
    private final AdministrateurDAO adminDAO = new AdministrateurDAOImpl();

    /**
     * Authentifie un administrateur par son email et son mot de passe.
     * @param email Email de l'administrateur
     * @param password Mot de passe en clair
     * @return true si l'authentification est réussie, false sinon
     * @throws SQLException En cas d'erreur de base de données
     */
    public boolean login(String email, String password) throws SQLException {
        initDefaultAdmin(); // S'assurer que le compte par défaut est initialisé en BDD
        Administrateur admin = adminDAO.findByEmail(email);
        if (admin != null && admin.isActif() && HashUtil.checkPassword(password, admin.getMotDePasse())) {
            adminDAO.updateDerniereConnexion(admin.getIdAdmin());
            SessionManager.login(admin);
            return true;
        }
        return false;
    }

    /**
     * Initialise un administrateur par défaut si aucun compte n'existe.
     */
    public void initDefaultAdmin() {
        try {
            if (adminDAO.findByEmail("lidao") == null) {
                Administrateur admin = new Administrateur();
                admin.setNom("Admin");
                admin.setPrenom("Lidao");
                admin.setEmail("lidao");
                admin.setMotDePasse(HashUtil.hashPassword("lidao123"));
                admin.setActif(true);
                adminDAO.insert(admin);
                System.out.println("Compte administrateur par défaut initialisé (lidao / lidao123)");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Déconnecte l'administrateur actuellement connecté.
     */
    public void logout() {
        SessionManager.logout();
    }
}
