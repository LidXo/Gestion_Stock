package com.gestionstock.model;

public class LigneInventaire {
    private int idLigne;
    private int idInventaire;
    private Produit produit;
    private int quantiteTheorique;
    private int quantiteReelle;
    private int ecart; // generated in DB, but represented in Java object
    private String observation;

    public LigneInventaire() {}

    public LigneInventaire(int idLigne, int idInventaire, Produit produit, int quantiteTheorique, int quantiteReelle, int ecart, String observation) {
        this.idLigne = idLigne;
        this.idInventaire = idInventaire;
        this.produit = produit;
        this.quantiteTheorique = quantiteTheorique;
        this.quantiteReelle = quantiteReelle;
        this.ecart = ecart;
        this.observation = observation;
    }

    // Getters and Setters
    public int getIdLigne() { return idLigne; }
    public void setIdLigne(int idLigne) { this.idLigne = idLigne; }

    public int getIdInventaire() { return idInventaire; }
    public void setIdInventaire(int idInventaire) { this.idInventaire = idInventaire; }

    public Produit getProduit() { return produit; }
    public void setProduit(Produit produit) { this.produit = produit; }

    public int getQuantiteTheorique() { return quantiteTheorique; }
    public void setQuantiteTheorique(int quantiteTheorique) { this.quantiteTheorique = quantiteTheorique; }

    public int getQuantiteReelle() { return quantiteReelle; }
    public void setQuantiteReelle(int quantiteReelle) { this.quantiteReelle = quantiteReelle; }

    public int getEcart() { return ecart; }
    public void setEcart(int ecart) { this.ecart = ecart; }

    public String getObservation() { return observation; }
    public void setObservation(String observation) { this.observation = observation; }
}
