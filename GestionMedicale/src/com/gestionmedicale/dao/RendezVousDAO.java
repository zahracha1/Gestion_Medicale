package com.gestionmedicale.dao;

import com.gestionmedicale.config.DatabaseConnection;
import com.gestionmedicale.models.RendezVous;
import com.gestionmedicale.models.Patient;
import java.sql.*;
import java.util.*;
import java.util.stream.Collectors;

public class RendezVousDAO {
    private PatientDAO patientDAO = new PatientDAO();

    public boolean create(RendezVous rendezVous) {
        String sql = "INSERT INTO rendez_vous (patient_id, date_prise, date_rdv, " +
                    "type_maladie, description, statut) VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, rendezVous.getPatientId());
            

            stmt.setTimestamp(2, new Timestamp(System.currentTimeMillis()));
        
            stmt.setTimestamp(3, new Timestamp(rendezVous.getDateRdv().getTime()));
            
            stmt.setString(4, rendezVous.getTypeMaladie());
            stmt.setString(5, rendezVous.getDescription());
            stmt.setString(6, rendezVous.getStatut());
            
            int rows = stmt.executeUpdate();
            
            if (rows > 0) {
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    rendezVous.setId(rs.getInt(1));
                    return true;
                }
            }
            return false;
            
        } catch (SQLException e) {
            System.err.println("Erreur création rendez-vous: " + e.getMessage());
            return false;
        }
    }
    
    // ========== RECHERCHE ==========
    
    /**
     * Trouver un rendez-vous par ID
     */
    public Optional<RendezVous> findById(int id) {
        String sql = "SELECT r.*, p.*, u.* FROM rendez_vous r " +
                    "JOIN patient p ON r.patient_id = p.id " +
                    "JOIN utilisateur u ON p.utilisateur_id = u.id " +
                    "WHERE r.id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return Optional.of(mapResultSetToRendezVous(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Erreur recherche RDV par ID: " + e.getMessage());
        }
        
        return Optional.empty();
    }
    
    /**
     * Trouver tous les rendez-vous d'un patient
     */
    public List<RendezVous> findByPatientId(int patientId) {
        List<RendezVous> rendezVousList = new ArrayList<>();
        String sql = "SELECT r.*, p.*, u.* FROM rendez_vous r " +
                    "JOIN patient p ON r.patient_id = p.id " +
                    "JOIN utilisateur u ON p.utilisateur_id = u.id " +
                    "WHERE r.patient_id = ? " +
                    "ORDER BY r.date_rdv DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, patientId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                rendezVousList.add(mapResultSetToRendezVous(rs));
            }
            
            return rendezVousList;
            
        } catch (SQLException e) {
            System.err.println("Erreur RDV par patient: " + e.getMessage());
            return Collections.emptyList();
        }
    }
    
    /**
     * Trouver tous les rendez-vous
     */
    public List<RendezVous> findAll() {
        List<RendezVous> rendezVousList = new ArrayList<>();
        String sql = "SELECT r.*, p.*, u.* FROM rendez_vous r " +
                    "JOIN patient p ON r.patient_id = p.id " +
                    "JOIN utilisateur u ON p.utilisateur_id = u.id " +
                    "ORDER BY r.date_rdv DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            
            ResultSet rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                rendezVousList.add(mapResultSetToRendezVous(rs));
            }
            
            return rendezVousList;
            
        } catch (SQLException e) {
            System.err.println("Erreur tous les RDV: " + e.getMessage());
            return Collections.emptyList();
        }
    }
    
    /**
     * Trouver les rendez-vous par statut
     */
    public List<RendezVous> findByStatut(String statut) {
        List<RendezVous> rendezVousList = new ArrayList<>();
        String sql = "SELECT r.*, p.*, u.* FROM rendez_vous r " +
                    "JOIN patient p ON r.patient_id = p.id " +
                    "JOIN utilisateur u ON p.utilisateur_id = u.id " +
                    "WHERE r.statut = ? " +
                    "ORDER BY r.date_rdv DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, statut);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                rendezVousList.add(mapResultSetToRendezVous(rs));
            }
            
            return rendezVousList;
            
        } catch (SQLException e) {
            System.err.println("Erreur RDV par statut: " + e.getMessage());
            return Collections.emptyList();
        }
    }
    
    /**
     * Trouver les rendez-vous entre deux dates
     */
    public List<RendezVous> findBetweenDates(java.util.Date start, java.util.Date end) {
        List<RendezVous> rendezVousList = new ArrayList<>();
        String sql = "SELECT r.*, p.*, u.* FROM rendez_vous r " +
                    "JOIN patient p ON r.patient_id = p.id " +
                    "JOIN utilisateur u ON p.utilisateur_id = u.id " +
                    "WHERE r.date_rdv BETWEEN ? AND ? " +
                    "ORDER BY r.date_rdv";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setTimestamp(1, new Timestamp(start.getTime()));
            stmt.setTimestamp(2, new Timestamp(end.getTime()));
            
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                rendezVousList.add(mapResultSetToRendezVous(rs));
            }
            
            return rendezVousList;
            
        } catch (SQLException e) {
            System.err.println("Erreur RDV entre dates: " + e.getMessage());
            return Collections.emptyList();
        }
    }
    
    /**
     * Trouver les rendez-vous d'aujourd'hui
     */
    public List<RendezVous> findToday() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        java.util.Date startOfDay = cal.getTime();
        
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        java.util.Date endOfDay = cal.getTime();
        
        return findBetweenDates(startOfDay, endOfDay);
    }
    
    /**
     * Trouver les rendez-vous à venir
     */
    public List<RendezVous> findUpcoming() {
        java.util.Date now = new java.util.Date();
        return findAll().stream()
            .filter(rdv -> rdv.getDateRdv().after(now))
            .sorted((rdv1, rdv2) -> rdv1.getDateRdv().compareTo(rdv2.getDateRdv()))
            .collect(Collectors.toList());
    }
    
    /**
     * Trouver les rendez-vous passés
     */
    public List<RendezVous> findPast() {
        java.util.Date now = new java.util.Date();
        return findAll().stream()
            .filter(rdv -> rdv.getDateRdv().before(now))
            .sorted((rdv1, rdv2) -> rdv2.getDateRdv().compareTo(rdv1.getDateRdv()))
            .collect(Collectors.toList());
    }
    
    // ========== MISE À JOUR ==========
    
    /**
     * Mettre à jour un rendez-vous
     */
    public boolean update(RendezVous rendezVous) {
        String sql = "UPDATE rendez_vous SET date_rdv = ?, type_maladie = ?, " +
                    "description = ?, statut = ? WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setTimestamp(1, new Timestamp(rendezVous.getDateRdv().getTime()));
            stmt.setString(2, rendezVous.getTypeMaladie());
            stmt.setString(3, rendezVous.getDescription());
            stmt.setString(4, rendezVous.getStatut());
            stmt.setInt(5, rendezVous.getId());
            
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Erreur mise à jour RDV: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Mettre à jour le statut d'un rendez-vous
     */
    public boolean updateStatut(int rdvId, String newStatut) {
        String sql = "UPDATE rendez_vous SET statut = ? WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, newStatut);
            stmt.setInt(2, rdvId);
            
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Erreur mise à jour statut: " + e.getMessage());
            return false;
        }
    }
    
    // ========== SUPPRESSION ==========
    
    /**
     * Supprimer un rendez-vous
     */
    public boolean delete(int id) {
        String sql = "DELETE FROM rendez_vous WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Erreur suppression RDV: " + e.getMessage());
            return false;
        }
    }
    
    // ========== STATISTIQUES ==========
    
    /**
     * Compter les rendez-vous par statut
     */
    public Map<String, Long> countByStatut() {
        return findAll().stream()
            .collect(Collectors.groupingBy(
                RendezVous::getStatut,
                Collectors.counting()
            ));
    }
    
    /**
     * Compter les rendez-vous par mois
     */
    public Map<String, Long> countByMonth() {
        return findAll().stream()
            .collect(Collectors.groupingBy(
                rdv -> {
                    Calendar cal = Calendar.getInstance();
                    cal.setTime(rdv.getDateRdv());
                    return String.format("%d-%02d", 
                        cal.get(Calendar.YEAR),
                        cal.get(Calendar.MONTH) + 1);
                },
                Collectors.counting()
            ));
    }
    
    /**
     * Compter tous les rendez-vous
     */
    public int countAll() {
        String sql = "SELECT COUNT(*) FROM rendez_vous";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            
            ResultSet rs = stmt.executeQuery(sql);
            if (rs.next()) {
                return rs.getInt(1);
            }
            
        } catch (SQLException e) {
            System.err.println("Erreur comptage RDV: " + e.getMessage());
        }
        
        return 0;
    }
    
    // ========== MÉTHODE UTILITAIRE ==========
    
    /**
     * Mapper ResultSet vers RendezVous
     */
    private RendezVous mapResultSetToRendezVous(ResultSet rs) throws SQLException {
        RendezVous rendezVous = new RendezVous();
        
        // Informations du rendez-vous
        rendezVous.setId(rs.getInt("r.id"));
        rendezVous.setPatientId(rs.getInt("patient_id"));
        
        // Dates
        Timestamp datePrise = rs.getTimestamp("date_prise");
        if (datePrise != null) {
            rendezVous.setDatePrise(new java.util.Date(datePrise.getTime()));
        }
        
        Timestamp dateRdv = rs.getTimestamp("date_rdv");
        if (dateRdv != null) {
            rendezVous.setDateRdv(new java.util.Date(dateRdv.getTime()));
        }
        
        rendezVous.setTypeMaladie(rs.getString("type_maladie"));
        rendezVous.setDescription(rs.getString("description"));
        rendezVous.setStatut(rs.getString("statut"));
        
        // Créer le patient (simplifié)
        Patient patient = new Patient();
        patient.setId(rs.getInt("p.id"));
        patient.setUtilisateurId(rs.getInt("utilisateur_id"));
        patient.setDossierMedical(rs.getString("dossier_medical"));
        
        rendezVous.setPatient(patient);
        
        return rendezVous;
    }
}