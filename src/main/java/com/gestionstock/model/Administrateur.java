package com.gestionstock.model;

import java.time.LocalDateTime;

public class Administrateur {
    private int idAdmin;
    private String nom;
    private String prenom;
    private String email;
    private String motDePasse;
    private boolean actif;
    private LocalDateTime dateCreation;
    private LocalDateTime derniereConnexion;

    public Administrateur() {}

    public Administrateur(int idAdmin, String nom, String prenom, String email, String motDePasse, boolean actif, LocalDateTime dateCreation, LocalDateTime derniereConnexion) {
        this.idAdmin = idAdmin;
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.motDePasse = motDePasse;
        this.actif = actif;
        this.dateCreation = dateCreation;
        this.derniereConnexion = derniereConnexion;
    }

    // Getters and Setters
    public int getIdAdmin() { return idAdmin; }
    public void setIdAdmin(int idAdmin) { this.idAdmin = idAdmin; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }

    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }

    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }

    public LocalDateTime getDerniereConnexion() { return derniereConnexion; }
    public void setDerniereConnexion(LocalDateTime derniereConnexion) { this.derniereConnexion = derniereConnexion; }

    @Override
    public String toString() {
        return prenom + " " + nom;
    }
}
