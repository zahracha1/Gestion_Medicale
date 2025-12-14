package com.gestionmedicale.services;

import com.gestionmedicale.dao.RendezVousDAO;
import com.gestionmedicale.exceptions.PatientNotFoundException;
import com.gestionmedicale.models.RendezVous;
import com.gestionmedicale.models.Patient;

import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class RendezVousService {
    private RendezVousDAO rendezVousDAO;
    private AuthService authService;
    
    public RendezVousService() {
        this.rendezVousDAO = new RendezVousDAO();
        this.authService = new AuthService();
    }
    
    // ========== CRÉATION ==========
    
    /**
     * Prendre un nouveau rendez-vous
     */
    public boolean prendreRendezVous(int patientId, Date dateRdv, 
                                     String typeMaladie, String description) {
        RendezVous rdv = new RendezVous(patientId, dateRdv, typeMaladie, description, "pris");
        return rendezVousDAO.create(rdv);
    }
    
    /**
     * Prendre rendez-vous pour un patient par CIN
     */
    public boolean prendreRendezVousParCin(String cin, Date dateRdv, 
                                          String typeMaladie, String description) 
            throws PatientNotFoundException {
        
        Patient patient = authService.findPatientByCinOrThrow(cin);
        return prendreRendezVous(patient.getId(), dateRdv, typeMaladie, description);
    }
    
    // ========== RECHERCHE ==========
    
    /**
     * Récupérer un rendez-vous par ID
     */
    public Optional<RendezVous> getRendezVousById(int id) {
        return rendezVousDAO.findById(id);
    }
    
    /**
     * Récupérer tous les rendez-vous d'un patient
     */
    public List<RendezVous> getRendezVousByPatient(int patientId) {
        return rendezVousDAO.findByPatientId(patientId);
    }
    
    /**
     * Récupérer les rendez-vous d'un patient par CIN
     */
    public List<RendezVous> getRendezVousByPatientCin(String cin) throws PatientNotFoundException {
        Patient patient = authService.findPatientByCinOrThrow(cin);
        return rendezVousDAO.findByPatientId(patient.getId());
    }
    
    /**
     * Récupérer tous les rendez-vous
     */
    public List<RendezVous> getAllRendezVous() {
        return rendezVousDAO.findAll();
    }
    
    /**
     * Récupérer les rendez-vous d'aujourd'hui
     */
    public List<RendezVous> getRendezVousAujourdhui() {
        return rendezVousDAO.findToday();
    }
    
    /**
     * Récupérer les rendez-vous à venir
     */
    public List<RendezVous> getRendezVousProchains() {
        return rendezVousDAO.findUpcoming();
    }
    
    /**
     * Récupérer les rendez-vous passés
     */
    public List<RendezVous> getRendezVousPasses() {
        return rendezVousDAO.findPast();
    }
    
    /**
     * Récupérer les rendez-vous par statut
     */
    public List<RendezVous> getRendezVousByStatut(String statut) {
        return rendezVousDAO.findByStatut(statut);
    }
    
    // ========== MISE À JOUR ==========
    
    /**
     * Mettre à jour un rendez-vous
     */
    public boolean updateRendezVous(RendezVous rendezVous) {
        return rendezVousDAO.update(rendezVous);
    }
    
    /**
     * Confirmer un rendez-vous
     */
    public boolean confirmerRendezVous(int rdvId) {
        return rendezVousDAO.updateStatut(rdvId, "confirme");
    }
    
    /**
     * Annuler un rendez-vous
     */
    public boolean annulerRendezVous(int rdvId) {
        return rendezVousDAO.updateStatut(rdvId, "annule");
    }
    
    /**
     * Marquer un rendez-vous comme terminé
     */
    public boolean terminerRendezVous(int rdvId) {
        return rendezVousDAO.updateStatut(rdvId, "termine");
    }
    
    // ========== SUPPRESSION ==========
    
    /**
     * Supprimer un rendez-vous
     */
    public boolean supprimerRendezVous(int id) {
        return rendezVousDAO.delete(id);
    }
    
    // ========== STATISTIQUES ==========
    
    /**
     * Statistiques des rendez-vous
     */
    public Map<String, Long> getStatistiques() {
        return rendezVousDAO.countByStatut();
    }
    
    /**
     * Statistiques par mois
     */
    public Map<String, Long> getStatistiquesParMois() {
        return rendezVousDAO.countByMonth();
    }
    
    /**
     * Nombre total de rendez-vous
     */
    public int getNombreTotalRendezVous() {
        return rendezVousDAO.countAll();
    }
    
    /**
     * Nombre de rendez-vous aujourd'hui
     */
    public int getNombreRendezVousAujourdhui() {
        return rendezVousDAO.findToday().size();
    }
    
    /**
     * Nombre de rendez-vous à venir
     */
    public int getNombreRendezVousProchains() {
        return rendezVousDAO.findUpcoming().size();
    }
    
    // ========== VALIDATIONS ==========
    
    /**
     * Vérifier si un patient a déjà un rendez-vous à une date donnée
     */
    public boolean hasRendezVousAtDate(int patientId, Date date) {
        // Créer les dates de début et fin de journée
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        Date startOfDay = cal.getTime();
        
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        Date endOfDay = cal.getTime();
        
        List<RendezVous> rdvs = rendezVousDAO.findBetweenDates(startOfDay, endOfDay);
        
        return rdvs.stream()
            .filter(rdv -> rdv.getPatientId() == patientId && 
                          !rdv.getStatut().equals("annule"))
            .findFirst()
            .isPresent();
    }
}