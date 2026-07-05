package com.gestionstock.util;

import com.gestionstock.model.Administrateur;

/**
 * Gère la session utilisateur (Administrateur connecté).
 */
public class SessionManager {
    private static Administrateur currentAdmin;

    public static void login(Administrateur admin) {
        currentAdmin = admin;
    }

    public static void logout() {
        currentAdmin = null;
    }

    public static Administrateur getCurrentAdmin() {
        return currentAdmin;
    }

    public static boolean isLoggedIn() {
        return currentAdmin != null;
    }
}
