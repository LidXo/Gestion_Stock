package com.gestionstock.model;

import java.time.LocalDateTime;

public class AlerteRupture {
    public enum StatutAlerte {
        ACTIVE, RESOLUE
    }

    private int idAlerte;
    private Produit produit;
    private int quantiteActuelle;
    private int seuilDeclenche;
    private StatutAlerte statut;
    private String message;
    private LocalDateTime dateDeclenchement;
    private LocalDateTime dateResolution;

    public AlerteRupture() {}

    public AlerteRupture(int idAlerte, Produit produit, int quantiteActuelle, int seuilDeclenche, StatutAlerte statut, String message, LocalDateTime dateDeclenchement, LocalDateTime dateResolution) {
        this.idAlerte = idAlerte;
        this.produit = produit;
        this.quantiteActuelle = quantiteActuelle;
        this.seuilDeclenche = seuilDeclenche;
        this.statut = statut;
        this.message = message;
        this.dateDeclenchement = dateDeclenchement;
        this.dateResolution = dateResolution;
    }

    // Getters and Setters
    public int getIdAlerte() { return idAlerte; }
    public void setIdAlerte(int idAlerte) { this.idAlerte = idAlerte; }

    public Produit getProduit() { return produit; }
    public void setProduit(Produit produit) { this.produit = produit; }

    public int getQuantiteActuelle() { return quantiteActuelle; }
    public void setQuantiteActuelle(int quantiteActuelle) { this.quantiteActuelle = quantiteActuelle; }

    public int getSeuilDeclenche() { return seuilDeclenche; }
    public void setSeuilDeclenche(int seuilDeclenche) { this.seuilDeclenche = seuilDeclenche; }

    public StatutAlerte getStatut() { return statut; }
    public void setStatut(StatutAlerte statut) { this.statut = statut; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public LocalDateTime getDateDeclenchement() { return dateDeclenchement; }
    public void setDateDeclenchement(LocalDateTime dateDeclenchement) { this.dateDeclenchement = dateDeclenchement; }

    public LocalDateTime getDateResolution() { return dateResolution; }
    public void setDateResolution(LocalDateTime dateResolution) { this.dateResolution = dateResolution; }
}
