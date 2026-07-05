-- Script de création de la base de données de Gestion de Stock
CREATE DATABASE IF NOT EXISTS gestion_stock CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE gestion_stock;

-- 1. Table ADMINISTRATEUR
CREATE TABLE IF NOT EXISTS administrateur (
    id_admin INT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100) NOT NULL,
    email VARCHAR(191) UNIQUE NOT NULL,
    mot_de_passe VARCHAR(255) NOT NULL,
    actif TINYINT(1) DEFAULT 1,
    date_creation DATETIME DEFAULT CURRENT_TIMESTAMP,
    derniere_connexion DATETIME NULL
) ENGINE=InnoDB;

-- 2. Table CATEGORIE
CREATE TABLE IF NOT EXISTS categorie (
    id_categorie INT AUTO_INCREMENT PRIMARY KEY,
    nom_categorie VARCHAR(150) UNIQUE NOT NULL,
    description TEXT,
    date_creation DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 3. Table PRODUIT
CREATE TABLE IF NOT EXISTS produit (
    id_produit INT AUTO_INCREMENT PRIMARY KEY,
    reference VARCHAR(50) UNIQUE NOT NULL,
    nom VARCHAR(200) NOT NULL,
    description TEXT,
    id_categorie INT,
    unite_mesure VARCHAR(30),
    prix_unitaire DECIMAL(10,2) DEFAULT 0.00,
    seuil_alerte INT UNSIGNED DEFAULT 0,
    quantite_stock INT DEFAULT 0,
    actif TINYINT(1) DEFAULT 1,
    date_creation DATETIME DEFAULT CURRENT_TIMESTAMP,
    derniere_modification DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (id_categorie) REFERENCES categorie(id_categorie) ON DELETE SET NULL
) ENGINE=InnoDB;

-- 4. Table MOUVEMENT_STOCK
CREATE TABLE IF NOT EXISTS mouvement_stock (
    id_mouvement INT AUTO_INCREMENT PRIMARY KEY,
    id_produit INT NOT NULL,
    id_admin INT NOT NULL,
    type_mouvement ENUM('ENTREE', 'SORTIE') NOT NULL,
    quantite INT UNSIGNED NOT NULL,
    quantite_avant INT NOT NULL,
    quantite_apres INT NOT NULL,
    motif VARCHAR(255),
    date_mouvement DATETIME DEFAULT CURRENT_TIMESTAMP,
    reference_doc VARCHAR(100),
    FOREIGN KEY (id_produit) REFERENCES produit(id_produit) ON DELETE CASCADE,
    FOREIGN KEY (id_admin) REFERENCES administrateur(id_admin)
) ENGINE=InnoDB;

-- 5. Table ALERTE_RUPTURE
CREATE TABLE IF NOT EXISTS alerte_rupture (
    id_alerte INT AUTO_INCREMENT PRIMARY KEY,
    id_produit INT NOT NULL,
    quantite_actuelle INT NOT NULL,
    seuil_declenche INT NOT NULL,
    statut ENUM('ACTIVE', 'RESOLUE') DEFAULT 'ACTIVE',
    message TEXT,
    date_declenchement DATETIME DEFAULT CURRENT_TIMESTAMP,
    date_resolution DATETIME NULL,
    FOREIGN KEY (id_produit) REFERENCES produit(id_produit) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 6. Table INVENTAIRE
CREATE TABLE IF NOT EXISTS inventaire (
    id_inventaire INT AUTO_INCREMENT PRIMARY KEY,
    intitule VARCHAR(200) NOT NULL,
    id_admin INT NOT NULL,
    statut ENUM('EN_COURS', 'CLOS') DEFAULT 'EN_COURS',
    observation TEXT,
    date_inventaire DATE NOT NULL,
    FOREIGN KEY (id_admin) REFERENCES administrateur(id_admin)
) ENGINE=InnoDB;

-- 7. Table LIGNE_INVENTAIRE
CREATE TABLE IF NOT EXISTS ligne_inventaire (
    id_ligne INT AUTO_INCREMENT PRIMARY KEY,
    id_inventaire INT NOT NULL,
    id_produit INT NOT NULL,
    quantite_theorique INT NOT NULL,
    quantite_reelle INT NOT NULL,
    ecart INT GENERATED ALWAYS AS (quantite_reelle - quantite_theorique) STORED,
    observation TEXT,
    FOREIGN KEY (id_inventaire) REFERENCES inventaire(id_inventaire) ON DELETE CASCADE,
    FOREIGN KEY (id_produit) REFERENCES produit(id_produit) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Insertion de l'administrateur par défaut (mot de passe: "admin123", hashé par BCrypt)
-- Hash de "admin123" avec bcrypt: $2a$10$R9h/lIPzNgb.O7gC3z.SVu.yG2YQ3aP380d.U6c55r57Mey4c.Nye
INSERT INTO administrateur (nom, prenom, email, mot_de_passe, actif) 
VALUES ('Lidao', 'Admin', 'admin@gestionstock.com', '$2a$10$R9h/lIPzNgb.O7gC3z.SVu.yG2YQ3aP380d.U6c55r57Mey4c.Nye', 1)
ON DUPLICATE KEY UPDATE email=email;
