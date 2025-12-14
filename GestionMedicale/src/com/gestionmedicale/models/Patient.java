package com.gestionmedicale.models;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Patient {
    private int id;
    private int utilisateurId;
    private String dossierMedical;
    private Utilisateur utilisateur;
    private List<RendezVous> rendezVous = new ArrayList<>();
    private List<Consultation> consultations = new ArrayList<>();
    
    // Constructeurs
    public Patient() {}
    
    public Patient(int utilisateurId, String dossierMedical) {
        this.utilisateurId = utilisateurId;
        this.dossierMedical = dossierMedical;
    }
    
    // Getters
    public int getId() { return id; }
    public int getUtilisateurId() { return utilisateurId; }
    public String getDossierMedical() { return dossierMedical; }
    public Utilisateur getUtilisateur() { return utilisateur; }
    public List<RendezVous> getRendezVous() { return rendezVous; }
    public List<Consultation> getConsultations() { return consultations; }
    
    // Setters
    public void setId(int id) { this.id = id; }
    public void setUtilisateurId(int utilisateurId) { this.utilisateurId = utilisateurId; }
    public void setDossierMedical(String dossierMedical) { this.dossierMedical = dossierMedical; }
    public void setUtilisateur(Utilisateur utilisateur) { this.utilisateur = utilisateur; }
    public void setRendezVous(List<RendezVous> rendezVous) { 
        this.rendezVous = rendezVous != null ? rendezVous : new ArrayList<>(); 
    }
    public void setConsultations(List<Consultation> consultations) { 
        this.consultations = consultations != null ? consultations : new ArrayList<>(); 
    }
    
    // Méthodes utilitaires avec Streams
    public String getNomComplet() {
        return utilisateur != null ? utilisateur.getNomComplet() : "";
    }
    
    public String getEmail() {
        return utilisateur != null ? utilisateur.getEmail() : "";
    }
    
    public String getTelephone() {
        return utilisateur != null ? utilisateur.getTelephone() : "";
    }
    
    public int getAge() {
        return utilisateur != null ? utilisateur.getAge() : 0;
    }
    
    // Calculer le total des frais avec Stream
    public double getTotalFraisConsultations() {
        return consultations.stream()
            .mapToDouble(Consultation::getFrais)
            .sum();
    }
    
    // Compter les rendez-vous par statut avec Stream
    public long countRendezVousByStatut(String statut) {
        return rendezVous.stream()
            .filter(rdv -> rdv.getStatut().equalsIgnoreCase(statut))
            .count();
    }
    
    // Filtrer les consultations par année avec Stream
    public List<Consultation> getConsultationsByYear(int year) {
        return consultations.stream()
            .filter(consult -> {
                if (consult.getDateConsultation() == null) return false;
                java.util.Calendar cal = java.util.Calendar.getInstance();
                cal.setTime(consult.getDateConsultation());
                return cal.get(java.util.Calendar.YEAR) == year;
            })
            .toList();
    }
    
    // Obtenir le dernier rendez-vous
    public RendezVous getDernierRendezVous() {
        return rendezVous.stream()
            .max((rdv1, rdv2) -> rdv1.getDateRdv().compareTo(rdv2.getDateRdv()))
            .orElse(null);
    }
    
    // Ajouter des éléments aux listes
    public void addRendezVous(RendezVous rdv) {
        if (rdv != null) {
            rdv.setPatientId(this.id);
            rendezVous.add(rdv);
        }
    }
    
    public void addConsultation(Consultation consultation) {
        if (consultation != null) {
            consultation.setPatientId(this.id);
            consultations.add(consultation);
        }
    }
    
    // equals et hashCode
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Patient patient = (Patient) o;
        return Objects.equals(dossierMedical, patient.dossierMedical);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(dossierMedical);
    }
    
    @Override
    public String toString() {
        return String.format("Patient[%s - %s]", dossierMedical, getNomComplet());
    }
}