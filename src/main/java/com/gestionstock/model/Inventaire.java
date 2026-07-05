package com.gestionstock.model;

import java.time.LocalDate;

public class Inventaire {
    public enum StatutInventaire {
        EN_COURS, CLOS
    }

    private int idInventaire;
    private String intitule;
    private Administrateur administrateur;
    private StatutInventaire statut;
    private String observation;
    private LocalDate dateInventaire;

    public Inventaire() {}

    public Inventaire(int idInventaire, String intitule, Administrateur administrateur, StatutInventaire statut, String observation, LocalDate dateInventaire) {
        this.idInventaire = idInventaire;
        this.intitule = intitule;
        this.administrateur = administrateur;
        this.statut = statut;
        this.observation = observation;
        this.dateInventaire = dateInventaire;
    }

    // Getters and Setters
    public int getIdInventaire() { return idInventaire; }
    public void setIdInventaire(int idInventaire) { this.idInventaire = idInventaire; }

    public String getIntitule() { return intitule; }
    public void setIntitule(String intitule) { this.intitule = intitule; }

    public Administrateur getAdministrateur() { return administrateur; }
    public void setAdministrateur(Administrateur administrateur) { this.administrateur = administrateur; }

    public StatutInventaire getStatut() { return statut; }
    public void setStatut(StatutInventaire statut) { this.statut = statut; }

    public String getObservation() { return observation; }
    public void setObservation(String observation) { this.observation = observation; }

    public LocalDate getDateInventaire() { return dateInventaire; }
    public void setDateInventaire(LocalDate dateInventaire) { this.dateInventaire = dateInventaire; }
}
