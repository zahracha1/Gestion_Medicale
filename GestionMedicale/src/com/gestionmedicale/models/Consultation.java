package com.gestionmedicale.models;

import java.util.Date;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class Consultation {
    private int id;
    private int patientId;
    private Date dateConsultation;
    private String motif;
    private String description;
    private double frais;
    private String ordonnance;
    private Patient patient;
    private List<Medicament> medicaments = new ArrayList<>();
    

    public Consultation() {}
    
    public Consultation(int patientId, Date dateConsultation, String motif, 
                       String description, double frais, String ordonnance) {
        this.patientId = patientId;
        this.dateConsultation = dateConsultation;
        this.motif = motif;
        this.description = description;
        this.frais = frais;
        this.ordonnance = ordonnance;
    }

    public int getId() { return id; }
    public int getPatientId() { return patientId; }
    public Date getDateConsultation() { return dateConsultation; }
    public String getMotif() { return motif; }
    public String getDescription() { return description; }
    public double getFrais() { return frais; }
    public String getOrdonnance() { return ordonnance; }
    public Patient getPatient() { return patient; }
    public List<Medicament> getMedicaments() { return medicaments; }

    public void setId(int id) { this.id = id; }
    public void setPatientId(int patientId) { this.patientId = patientId; }
    public void setDateConsultation(Date dateConsultation) { this.dateConsultation = dateConsultation; }
    public void setMotif(String motif) { this.motif = motif; }
    public void setDescription(String description) { this.description = description; }
    public void setFrais(double frais) { this.frais = frais; }
    public void setOrdonnance(String ordonnance) { this.ordonnance = ordonnance; }
    public void setPatient(Patient patient) { this.patient = patient; }
    public void setMedicaments(List<Medicament> medicaments) { 
        this.medicaments = medicaments != null ? medicaments : new ArrayList<>(); 
    }
    

    public String getDateFormatted() {
        if (dateConsultation == null) return "";
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd/MM/yyyy");
        return sdf.format(dateConsultation);
    }
    
    public String getFraisFormatted() {
        return String.format("%.2f DT", frais);
    }
    

    public boolean hasOrdonnance() {
        return ordonnance != null && !ordonnance.trim().isEmpty();
    }
    
 
    public boolean hasMedicaments() {
        return medicaments != null && !medicaments.isEmpty();
    }

    public List<String> getNomsMedicaments() {
        return medicaments.stream()
            .map(Medicament::getNom)
            .filter(Objects::nonNull)
            .collect(Collectors.toList());
    }
    

    public double getCoutTotalMedicaments() {
        // Ici on pourrait avoir un prix par médicament
        // Pour l'exemple, on utilise un calcul simple
        return medicaments.stream()
            .mapToDouble(m -> {
                // Exemple: 10 DT par médicament
                return 10.0;
            })
            .sum();
    }
    
    // Calculer le coût total (consultation + médicaments)
    public double getCoutTotal() {
        return frais + getCoutTotalMedicaments();
    }
    
    // Ajouter un médicament
    public void addMedicament(Medicament medicament) {
        if (medicament != null) {
            medicament.setConsultationId(this.id);
            medicaments.add(medicament);
        }
    }
    
    // Supprimer un médicament par nom
    public boolean removeMedicamentByName(String nom) {
        return medicaments.removeIf(m -> m.getNom().equalsIgnoreCase(nom));
    }
    
    // Rechercher des médicaments par mot-clé
    public List<Medicament> searchMedicaments(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return new ArrayList<>(medicaments);
        }
        
        String lowerKeyword = keyword.toLowerCase();
        return medicaments.stream()
            .filter(m -> m.getNom().toLowerCase().contains(lowerKeyword) ||
                        (m.getPosologie() != null && 
                         m.getPosologie().toLowerCase().contains(lowerKeyword)))
            .collect(Collectors.toList());
    }
    
    // Grouper les médicaments par posologie (exemple)
    public java.util.Map<String, List<Medicament>> groupMedicamentsByPosologie() {
        return medicaments.stream()
            .collect(Collectors.groupingBy(
                m -> m.getPosologie() != null ? m.getPosologie() : "Non spécifié"
            ));
    }
    
    // equals et hashCode
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Consultation that = (Consultation) o;
        return patientId == that.patientId && 
               Objects.equals(dateConsultation, that.dateConsultation);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(patientId, dateConsultation);
    }
    
    @Override
    public String toString() {
        return String.format("Consultation[%s - %s - %.2f DHS]", 
            getDateFormatted(), motif, frais);
    }
    
    // Builder Pattern
    public static class Builder {
        private int patientId;
        private Date dateConsultation;
        private String motif;
        private String description;
        private double frais;
        private String ordonnance;
        
        public Builder patientId(int patientId) {
            this.patientId = patientId;
            return this;
        }
        
        public Builder dateConsultation(Date dateConsultation) {
            this.dateConsultation = dateConsultation;
            return this;
        }
        
        public Builder motif(String motif) {
            this.motif = motif;
            return this;
        }
        
        public Builder description(String description) {
            this.description = description;
            return this;
        }
        
        public Builder frais(double frais) {
            this.frais = frais;
            return this;
        }
        
        public Builder ordonnance(String ordonnance) {
            this.ordonnance = ordonnance;
            return this;
        }
        
        public Consultation build() {
            return new Consultation(patientId, dateConsultation, motif, 
                                  description, frais, ordonnance);
        }
    }
}