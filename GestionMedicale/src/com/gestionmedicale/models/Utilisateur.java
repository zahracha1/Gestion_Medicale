package com.gestionmedicale.models;

import java.util.Date;
import java.util.Objects;

public class Utilisateur {
    private int id;
    private String cin;
    private String nom;
    private String prenom;
    private String email;
    private String telephone;
    private Date dateNaissance;
    private String sexe;
    private String motDePasse;
    private String role;
    private Date dateInscription;
    
    // Constructeurs
    public Utilisateur() {}
    
    public Utilisateur(String cin, String nom, String prenom, String email, 
                      String telephone, Date dateNaissance, String sexe, 
                      String motDePasse, String role) {
        this.cin = cin;
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.telephone = telephone;
        this.dateNaissance = dateNaissance;
        this.sexe = sexe;
        this.motDePasse = motDePasse;
        this.role = role;
        this.dateInscription = new Date();
    }
    
    // Getters
    public int getId() { return id; }
    public String getCin() { return cin; }
    public String getNom() { return nom; }
    public String getPrenom() { return prenom; }
    public String getEmail() { return email; }
    public String getTelephone() { return telephone; }
    public Date getDateNaissance() { return dateNaissance; }
    public String getSexe() { return sexe; }
    public String getMotDePasse() { return motDePasse; }
    public String getRole() { return role; }
    public Date getDateInscription() { return dateInscription; }
    
    // Setters
    public void setId(int id) { this.id = id; }
    public void setCin(String cin) { this.cin = cin; }
    public void setNom(String nom) { this.nom = nom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public void setEmail(String email) { this.email = email; }
    public void setTelephone(String telephone) { this.telephone = telephone; }
    public void setDateNaissance(Date dateNaissance) { this.dateNaissance = dateNaissance; }
    public void setSexe(String sexe) { this.sexe = sexe; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }
    public void setRole(String role) { this.role = role; }
    public void setDateInscription(Date dateInscription) { this.dateInscription = dateInscription; }
    
    // Méthodes utilitaires
    public String getNomComplet() {
        return (prenom != null ? prenom : "") + " " + (nom != null ? nom : "");
    }
    
    public int getAge() {
        if (dateNaissance == null) return 0;
        Date now = new Date();
        long diff = now.getTime() - dateNaissance.getTime();
        return (int) (diff / (1000L * 60 * 60 * 24 * 365));
    }
    
    public boolean isAdult() {
        return getAge() >= 18;
    }
    
    public boolean isMedecin() {
        return "medecin".equalsIgnoreCase(role);
    }
    
    public boolean isPatient() {
        return "patient".equalsIgnoreCase(role);
    }
    
    // Builder Pattern
    public static class Builder {
        private String cin;
        private String nom;
        private String prenom;
        private String email;
        private String telephone;
        private Date dateNaissance;
        private String sexe;
        private String motDePasse;
        private String role;
        
        public Builder cin(String cin) {
            this.cin = cin;
            return this;
        }
        
        public Builder nom(String nom) {
            this.nom = nom;
            return this;
        }
        
        public Builder prenom(String prenom) {
            this.prenom = prenom;
            return this;
        }
        
        public Builder email(String email) {
            this.email = email;
            return this;
        }
        
        public Builder telephone(String telephone) {
            this.telephone = telephone;
            return this;
        }
        
        public Builder dateNaissance(Date dateNaissance) {
            this.dateNaissance = dateNaissance;
            return this;
        }
        
        public Builder sexe(String sexe) {
            this.sexe = sexe;
            return this;
        }
        
        public Builder motDePasse(String motDePasse) {
            this.motDePasse = motDePasse;
            return this;
        }
        
        public Builder role(String role) {
            this.role = role;
            return this;
        }
        
        public Utilisateur build() {
            return new Utilisateur(cin, nom, prenom, email, telephone, 
                                 dateNaissance, sexe, motDePasse, role);
        }
    }
    
    // equals et hashCode pour Collections
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Utilisateur that = (Utilisateur) o;
        return Objects.equals(cin, that.cin) && 
               Objects.equals(email, that.email);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(cin, email);
    }
    
    @Override
    public String toString() {
        return String.format("%s %s (%s)", prenom, nom, role);
    }
}