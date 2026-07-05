package com.gestionstock.model;

import java.time.LocalDateTime;

public class MouvementStock {
    public enum TypeMouvement {
        ENTREE, SORTIE
    }

    private int idMouvement;
    private Produit produit;
    private Administrateur administrateur;
    private TypeMouvement typeMouvement;
    private int quantite;
    private int quantiteAvant;
    private int quantiteApres;
    private String motif;
    private LocalDateTime dateMouvement;
    private String referenceDoc;

    public MouvementStock() {}

    public MouvementStock(int idMouvement, Produit produit, Administrateur administrateur, TypeMouvement typeMouvement, int quantite, int quantiteAvant, int quantiteApres, String motif, LocalDateTime dateMouvement, String referenceDoc) {
        this.idMouvement = idMouvement;
        this.produit = produit;
        this.administrateur = administrateur;
        this.typeMouvement = typeMouvement;
        this.quantite = quantite;
        this.quantiteAvant = quantiteAvant;
        this.quantiteApres = quantiteApres;
        this.motif = motif;
        this.dateMouvement = dateMouvement;
        this.referenceDoc = referenceDoc;
    }

    // Getters and Setters
    public int getIdMouvement() { return idMouvement; }
    public void setIdMouvement(int idMouvement) { this.idMouvement = idMouvement; }

    public Produit getProduit() { return produit; }
    public void setProduit(Produit produit) { this.produit = produit; }

    public Administrateur getAdministrateur() { return administrateur; }
    public void setAdministrateur(Administrateur administrateur) { this.administrateur = administrateur; }

    public TypeMouvement getTypeMouvement() { return typeMouvement; }
    public void setTypeMouvement(TypeMouvement typeMouvement) { this.typeMouvement = typeMouvement; }

    public int getQuantite() { return quantite; }
    public void setQuantite(int quantite) { this.quantite = quantite; }

    public int getQuantiteAvant() { return quantiteAvant; }
    public void setQuantiteAvant(int quantiteAvant) { this.quantiteAvant = quantiteAvant; }

    public int getQuantiteApres() { return quantiteApres; }
    public void setQuantiteApres(int quantiteApres) { this.quantiteApres = quantiteApres; }

    public String getMotif() { return motif; }
    public void setMotif(String motif) { this.motif = motif; }

    public LocalDateTime getDateMouvement() { return dateMouvement; }
    public void setDateMouvement(LocalDateTime dateMouvement) { this.dateMouvement = dateMouvement; }

    public String getReferenceDoc() { return referenceDoc; }
    public void setReferenceDoc(String referenceDoc) { this.referenceDoc = referenceDoc; }
}
