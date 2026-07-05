package com.gestionstock.util;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Utilitaire pour le hachage sécurisé des mots de passe avec BCrypt.
 */
public class HashUtil {

    /**
     * Hache le mot de passe en utilisant BCrypt.
     * @param password Le mot de passe en clair
     * @return Le mot de passe haché
     */
    public static String hashPassword(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt(10));
    }

    /**
     * Vérifie si un mot de passe en clair correspond à sa version hachée.
     * @param password Le mot de passe en clair
     * @param hashed Le mot de passe haché
     * @return true si valide, false sinon
     */
    public static boolean checkPassword(String password, String hashed) {
        if (hashed == null || !hashed.startsWith("$2a$")) {
            return false;
        }
        try {
            return BCrypt.checkpw(password, hashed);
        } catch (IllegalArgumentException e) {
            e.printStackTrace();
            return false;
        }
    }
}
