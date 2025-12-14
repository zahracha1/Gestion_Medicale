package com.gestionmedicale.services;

import com.gestionmedicale.dao.ConsultationDAO;
import com.gestionmedicale.dao.MedicamentDAO;
import com.gestionmedicale.exceptions.PatientNotFoundException;
import com.gestionmedicale.models.Consultation;
import com.gestionmedicale.models.Medicament;
import com.gestionmedicale.models.Patient;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

public class ConsultationService {
    private ConsultationDAO consultationDAO;
    private MedicamentDAO medicamentDAO;
    private AuthService authService;
    
    public ConsultationService() {
        this.consultationDAO = new ConsultationDAO();
        this.medicamentDAO = new MedicamentDAO();
        this.authService = new AuthService();
    }
    
    
    /**
     * Créer une nouvelle consultation
     */
    public boolean creerConsultation(Consultation consultation) {
        return consultationDAO.create(consultation);
    }
    
    /**
     * Créer une consultation avec médicaments
     */
    public boolean creerConsultationAvecMedicaments(Consultation consultation, 
                                                    List<Medicament> medicaments) {
        consultation.setMedicaments(medicaments);
        return consultationDAO.create(consultation);
    }
    
    /**
     * Créer une consultation pour un patient par CIN
     */
    public boolean creerConsultationParCin(String cin, Consultation consultation) 
            throws PatientNotFoundException {
        
        Patient patient = authService.findPatientByCinOrThrow(cin);
        consultation.setPatientId(patient.getId());
        return consultationDAO.create(consultation);
    }
    
    
    /**
     * Récupérer une consultation par ID
     */
    public Optional<Consultation> getConsultationById(int id) {
        return consultationDAO.findById(id);
    }
    
    /**
     * Récupérer toutes les consultations d'un patient
     */
    public List<Consultation> getConsultationsByPatient(int patientId) {
        return consultationDAO.findByPatientId(patientId);
    }
    
    /**
     * Récupérer les consultations d'un patient par CIN
     */
    public List<Consultation> getConsultationsByPatientCin(String cin) 
            throws PatientNotFoundException {
        
        Patient patient = authService.findPatientByCinOrThrow(cin);
        return consultationDAO.findByPatientId(patient.getId());
    }
    
    /**
     * Récupérer toutes les consultations
     */
    public List<Consultation> getAllConsultations() {
        return consultationDAO.findAll();
    }
    
    /**
     * Récupérer les consultations par année
     */
    public List<Consultation> getConsultationsByYear(int year) {
        return consultationDAO.findByYear(year);
    }
    
    /**
     * Recherche avancée de consultations
     */
    public List<Consultation> searchConsultations(String keyword, Date startDate, Date endDate) {
        // Convertir java.util.Date en java.sql.Date
        java.sql.Date sqlStartDate = new java.sql.Date(startDate.getTime());
        java.sql.Date sqlEndDate = new java.sql.Date(endDate.getTime());
        return consultationDAO.search(keyword, sqlStartDate, sqlEndDate);
    }
    
    /**
     * Mettre à jour une consultation
     */
    public boolean updateConsultation(Consultation consultation) {
        return consultationDAO.update(consultation);
    }
    
    /**
     * Ajouter un médicament à une consultation
     */
    public boolean ajouterMedicament(int consultationId, Medicament medicament) {
        medicament.setConsultationId(consultationId);
        return medicamentDAO.create(medicament);
    }
    
    
    /**
     * Supprimer une consultation
     */
    public boolean supprimerConsultation(int id) {
        return consultationDAO.delete(id);
    }
    
    /**
     * Supprimer les consultations d'un patient
     */
    public boolean supprimerConsultationsPatient(int patientId) {
        return consultationDAO.deleteByPatientId(patientId);
    }
    
   
    /**
     * Statistiques des consultations
     */
    public Map<String, Object> getStatistiques() {
        return consultationDAO.getStatistics();
    }
    
    /**
     * Revenus par mois
     */
    public Map<String, Double> getRevenusParMois() {
        return consultationDAO.getRevenueByMonth();
    }
    
    /**
     * Total des revenus
     */
    public double getTotalRevenus() {
        Map<String, Object> stats = consultationDAO.getStatistics();
        Object totalFrais = stats.get("totalFrais");
        if (totalFrais instanceof Double) {
            return (Double) totalFrais;
        } else if (totalFrais instanceof Integer) {
            return ((Integer) totalFrais).doubleValue();
        }
        return 0.0;
    }
    
    /**
     * Nombre total de consultations
     */
    public int getNombreTotalConsultations() {
        return consultationDAO.countAll();
    }
    
    /**
     * Nombre de consultations cette année
     */
    public int getNombreConsultationsCetteAnnee() {
        Calendar cal = Calendar.getInstance();
        int currentYear = cal.get(Calendar.YEAR);
        return consultationDAO.findByYear(currentYear).size();
    }
    
    /**
     * Top 5 des motifs de consultation
     */
    public Map<String, Long> getTopMotifs() {
        Map<String, Object> stats = consultationDAO.getStatistics();
        Object topMotifsObj = stats.get("topMotifs");
        if (topMotifsObj instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Long> topMotifs = (Map<String, Long>) topMotifsObj;
            return topMotifs != null ? topMotifs : new HashMap<>();
        }
        return new HashMap<>();
    }
    
    
    /**
     * Calculer le coût total des médicaments d'une consultation
     */
    public double calculerCoutMedicaments(int consultationId) {
        List<Medicament> medicaments = medicamentDAO.findByConsultationId(consultationId);
        return medicaments.size() * 15.0;
    }
    
    /**
     * Générer une ordonnance formatée
     */
    public String genererOrdonnance(int consultationId) {
        Optional<Consultation> consultationOpt = getConsultationById(consultationId);
        if (consultationOpt.isEmpty()) {
            return "Aucune consultation trouvée.";
        }
        
        Consultation consultation = consultationOpt.get();
        
        // Si l'ordonnance existe déjà, la retourner
        if (consultation.hasOrdonnance()) {
            return consultation.getOrdonnance();
        }
        
        // Sinon, générer une nouvelle ordonnance
        StringBuilder ordonnance = new StringBuilder();
        
        ordonnance.append("ORDONNANCE MÉDICALE\n");
        ordonnance.append("===================\n\n");
        ordonnance.append("Date: ").append(formatDate(consultation.getDateConsultation())).append("\n");
        
        if (consultation.getPatient() != null) {
            ordonnance.append("Patient: ").append(consultation.getPatient().getNomComplet()).append("\n");
        }
        
        ordonnance.append("Motif: ").append(consultation.getMotif()).append("\n\n");
        ordonnance.append("MÉDICAMENTS PRESCRITS:\n");
        ordonnance.append("--------------------\n");
        
        // Charger les médicaments
        List<Medicament> medicaments = medicamentDAO.findByConsultationId(consultationId);
        if (medicaments.isEmpty()) {
            ordonnance.append("Aucun médicament prescrit.\n");
        } else {
            for (int i = 0; i < medicaments.size(); i++) {
                Medicament med = medicaments.get(i);
                ordonnance.append(i + 1).append(". ").append(med.getNom()).append("\n");
                ordonnance.append("   Posologie: ").append(med.getPosologie() != null ? med.getPosologie() : "Non spécifiée").append("\n");
                ordonnance.append("   Quantité: ").append(med.getQuantite() != null ? med.getQuantite() : "Non spécifiée").append("\n\n");
            }
        }
        
        ordonnance.append("Instructions: ").append(consultation.getDescription() != null ? consultation.getDescription() : "").append("\n");
        ordonnance.append("\nSignature: ___________________\n");
        
        return ordonnance.toString();
    }

    private String formatDate(Date date) {
        if (date == null) return "";
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        return sdf.format(date);
    }
    
    /**
     * Obtenir l'historique médical d'un patient
     */
    public String getHistoriqueMedical(int patientId) {
        List<Consultation> consultations = consultationDAO.findByPatientId(patientId);
        
        if (consultations.isEmpty()) {
            return "Aucun historique médical trouvé.";
        }
        
        StringBuilder historique = new StringBuilder();
        historique.append("HISTORIQUE MÉDICAL\n");
        historique.append("===================\n\n");
        
        for (Consultation consult : consultations) {
            historique.append("Date: ").append(consult.getDateFormatted()).append("\n");
            historique.append("Motif: ").append(consult.getMotif()).append("\n");
            historique.append("Frais: ").append(consult.getFraisFormatted()).append("\n");
            
            List<Medicament> medicaments = medicamentDAO.findByConsultationId(consult.getId());
            if (!medicaments.isEmpty()) {
                historique.append("Médicaments: ");
                historique.append(medicaments.stream()
                    .map(Medicament::getNom)
                    .collect(Collectors.joining(", ")));
                historique.append("\n");
            }
            
            historique.append("---\n");
        }
        
        return historique.toString();
    }
}