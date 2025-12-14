package com.gestionmedicale.models;

import java.util.Objects;

public class Medicament {
    private int id;
    private int consultationId;
    private String nom;
    private String posologie;
    private String quantite;
    private Consultation consultation;
    
    // Constructeurs
    public Medicament() {}
    
    public Medicament(int consultationId, String nom, String posologie, String quantite) {
        this.consultationId = consultationId;
        this.nom = nom;
        this.posologie = posologie;
        this.quantite = quantite;
    }
    
    // Getters
    public int getId() { return id; }
    public int getConsultationId() { return consultationId; }
    public String getNom() { return nom; }
    public String getPosologie() { return posologie; }
    public String getQuantite() { return quantite; }
    public Consultation getConsultation() { return consultation; }
    
    // Setters
    public void setId(int id) { this.id = id; }
    public void setConsultationId(int consultationId) { this.consultationId = consultationId; }
    public void setNom(String nom) { this.nom = nom; }
    public void setPosologie(String posologie) { this.posologie = posologie; }
    public void setQuantite(String quantite) { this.quantite = quantite; }
    public void setConsultation(Consultation consultation) { this.consultation = consultation; }
    
    // Méthodes utilitaires
    public String getInfoComplete() {
        return String.format("%s - %s (%s)", nom, posologie, quantite);
    }
    
    public boolean isAntibiotique() {
        return nom != null && 
              (nom.toLowerCase().contains("amox") ||
               nom.toLowerCase().contains("cycline") ||
               nom.toLowerCase().contains("pénicilline"));
    }
    
    public boolean isAntiInflammatoire() {
        return nom != null && 
              (nom.toLowerCase().contains("ibuprofène") ||
               nom.toLowerCase().contains("diclofenac") ||
               nom.toLowerCase().contains("naproxène"));
    }
    
    // equals et hashCode
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Medicament that = (Medicament) o;
        return consultationId == that.consultationId && 
               Objects.equals(nom, that.nom);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(consultationId, nom);
    }
    
    @Override
    public String toString() {
        return String.format("Medicament[%s - %s]", nom, quantite);
    }
    
    // Builder Pattern
    public static class Builder {
        private int consultationId;
        private String nom;
        private String posologie;
        private String quantite;
        
        public Builder consultationId(int consultationId) {
            this.consultationId = consultationId;
            return this;
        }
        
        public Builder nom(String nom) {
            this.nom = nom;
            return this;
        }
        
        public Builder posologie(String posologie) {
            this.posologie = posologie;
            return this;
        }
        
        public Builder quantite(String quantite) {
            this.quantite = quantite;
            return this;
        }
        
        public Medicament build() {
            return new Medicament(consultationId, nom, posologie, quantite);
        }
    }
}