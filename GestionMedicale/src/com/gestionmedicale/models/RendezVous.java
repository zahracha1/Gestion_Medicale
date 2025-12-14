package com.gestionmedicale.models;

import java.util.Date;
import java.util.Objects;

public class RendezVous {
    private int id;
    private int patientId;
    private Date datePrise;
    private Date dateRdv;
    private String typeMaladie;
    private String description;
    private String statut;
    private Patient patient;
    
    // Constructeurs
    public RendezVous() {}
    
    public RendezVous(int patientId, Date dateRdv, String typeMaladie, 
                     String description, String statut) {
        this.patientId = patientId;
        this.dateRdv = dateRdv;
        this.typeMaladie = typeMaladie;
        this.description = description;
        this.statut = statut;
        this.datePrise = new Date();
    }
    
    // Getters
    public int getId() { return id; }
    public int getPatientId() { return patientId; }
    public Date getDatePrise() { return datePrise; }
    public Date getDateRdv() { return dateRdv; }
    public String getTypeMaladie() { return typeMaladie; }
    public String getDescription() { return description; }
    public String getStatut() { return statut; }
    public Patient getPatient() { return patient; }
    
    // Setters
    public void setId(int id) { this.id = id; }
    public void setPatientId(int patientId) { this.patientId = patientId; }
    public void setDatePrise(Date datePrise) { this.datePrise = datePrise; }
    public void setDateRdv(Date dateRdv) { this.dateRdv = dateRdv; }
    public void setTypeMaladie(String typeMaladie) { this.typeMaladie = typeMaladie; }
    public void setDescription(String description) { this.description = description; }
    public void setStatut(String statut) { this.statut = statut; }
    public void setPatient(Patient patient) { this.patient = patient; }
    
    // Méthodes utilitaires
    public boolean isPasse() {
        return dateRdv != null && dateRdv.before(new Date());
    }
    
    public boolean isProchain() {
        return dateRdv != null && dateRdv.after(new Date());
    }
    
    public boolean isConfirme() {
        return "confirme".equalsIgnoreCase(statut);
    }
    
    public boolean isAnnule() {
        return "annule".equalsIgnoreCase(statut);
    }
    
    public String getNomPatient() {
        return patient != null ? patient.getNomComplet() : "";
    }
    
    // equals et hashCode
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        RendezVous that = (RendezVous) o;
        return Objects.equals(dateRdv, that.dateRdv) && 
               patientId == that.patientId;
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(dateRdv, patientId);
    }
    
    @Override
    public String toString() {
        return String.format("RDV[%s - %s]", 
            new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm").format(dateRdv),
            typeMaladie);
    }
}