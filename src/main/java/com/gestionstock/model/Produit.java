package com.gestionstock.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Produit {
    private int idProduit;
    private String reference;
    private String nom;
    private String description;
    private Categorie categorie; // FK id_categorie represented as object
    private String uniteMesure;
    private BigDecimal prixUnitaire;
    private int seuilAlerte;
    private int quantiteStock;
    private boolean actif;
    private LocalDateTime dateCreation;
    private LocalDateTime derniereModification;

    public Produit() {
        this.prixUnitaire = BigDecimal.ZERO;
        this.seuilAlerte = 0;
        this.quantiteStock = 0;
        this.actif = true;
    }

    public Produit(int idProduit, String reference, String nom, String description, Categorie categorie, String uniteMesure, BigDecimal prixUnitaire, int seuilAlerte, int quantiteStock, boolean actif, LocalDateTime dateCreation, LocalDateTime derniereModification) {
        this.idProduit = idProduit;
        this.reference = reference;
        this.nom = nom;
        this.description = description;
        this.categorie = categorie;
        this.uniteMesure = uniteMesure;
        this.prixUnitaire = prixUnitaire;
        this.seuilAlerte = seuilAlerte;
        this.quantiteStock = quantiteStock;
        this.actif = actif;
        this.dateCreation = dateCreation;
        this.derniereModification = derniereModification;
    }

    public int getIdProduit() { return idProduit; }
    public void setIdProduit(int idProduit) { this.idProduit = idProduit; }

    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Categorie getCategorie() { return categorie; }
    public void setCategorie(Categorie categorie) { this.categorie = categorie; }

    public String getUniteMesure() { return uniteMesure; }
    public void setUniteMesure(String uniteMesure) { this.uniteMesure = uniteMesure; }

    public BigDecimal getPrixUnitaire() { return prixUnitaire; }
    public void setPrixUnitaire(BigDecimal prixUnitaire) { this.prixUnitaire = prixUnitaire; }

    public int getSeuilAlerte() { return seuilAlerte; }
    public void setSeuilAlerte(int seuilAlerte) { this.seuilAlerte = seuilAlerte; }

    public int getQuantiteStock() { return quantiteStock; }
    public void setQuantiteStock(int quantiteStock) { this.quantiteStock = quantiteStock; }

    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }

    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }

    public LocalDateTime getDerniereModification() { return derniereModification; }
    public void setDerniereModification(LocalDateTime derniereModification) { this.derniereModification = derniereModification; }

    @Override
    public String toString() {
        return nom + " (" + reference + ")";
    }
}
