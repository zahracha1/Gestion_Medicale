package com.gestionmedicale.dao;

import com.gestionmedicale.config.DatabaseConnection;
import com.gestionmedicale.models.Consultation;
import com.gestionmedicale.models.Medicament;
import com.gestionmedicale.models.Patient;
import java.sql.*;
import java.sql.Date;
import java.util.*;
import java.util.stream.Collectors;

public class ConsultationDAO {
    private PatientDAO patientDAO = new PatientDAO();
    
    // Créer une consultation
    public boolean create(Consultation consultation) {
    	 String sql = "INSERT INTO consultation (patient_id, date_consultation, motif, description, frais, ordonnance) " +
                 "VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, consultation.getPatientId());
            stmt.setDate(2, new java.sql.Date(consultation.getDateConsultation().getTime()));
            stmt.setString(3, consultation.getMotif());
            stmt.setString(4, consultation.getDescription());
            stmt.setDouble(5, consultation.getFrais());
            stmt.setString(6, consultation.getOrdonnance());
            
            int rows = stmt.executeUpdate();
            
            if (rows > 0) {
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    consultation.setId(rs.getInt(1));
                    return true;
                }
            }
            return false;
            
        } catch (SQLException e) {
            System.err.println("Erreur création consultation: " + e.getMessage());
            return false;
        }
    }
   
    public Optional<Consultation> findById(int id) {
        String sql = "SELECT c.*, p.*, u.* FROM consultation c " +
                    "JOIN patient p ON c.patient_id = p.id " +
                    "JOIN utilisateur u ON p.utilisateur_id = u.id " +
                    "WHERE c.id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return Optional.of(mapResultSetToConsultation(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Erreur recherche consultation: " + e.getMessage());
        }
        
        return Optional.empty();
    }

    public List<Consultation> findByPatientId(int patientId) {
        String sql = "SELECT c.*, p.*, u.* FROM consultation c " +
                    "JOIN patient p ON c.patient_id = p.id " +
                    "JOIN utilisateur u ON p.utilisateur_id = u.id " +
                    "WHERE c.patient_id = ? " +
                    "ORDER BY c.date_consultation DESC";
        
        List<Consultation> consultations = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, patientId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                consultations.add(mapResultSetToConsultation(rs));
            }
            
            // Tri bl streams
            return consultations.stream()
                .sorted(Comparator.comparing(Consultation::getDateConsultation).reversed())
                .collect(Collectors.toList());
            
        } catch (SQLException e) {
            System.err.println("Erreur consultations patient: " + e.getMessage());
            return Collections.emptyList();
        }
    }
    
    public List<Consultation> findAll() {
        String sql = "SELECT c.*, p.*, u.* FROM consultation c " +
                    "JOIN patient p ON c.patient_id = p.id " +
                    "JOIN utilisateur u ON p.utilisateur_id = u.id " +
                    "ORDER BY c.date_consultation DESC";
        
        List<Consultation> consultations = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            
            ResultSet rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                consultations.add(mapResultSetToConsultation(rs));
            }
            
            return consultations;
            
        } catch (SQLException e) {
            System.err.println("Erreur toutes consultations: " + e.getMessage());
            return Collections.emptyList();
        }
    }
    
    public List<Consultation> search(String keyword, Date dateFrom, Date dateTo) {
        List<Consultation> allConsultations = findAll();
        
        return allConsultations.stream()
            .filter(consult -> {
                boolean matches = true;
                
               
                if (keyword != null && !keyword.trim().isEmpty()) {
                    String lowerKeyword = keyword.toLowerCase();
                    matches = (consult.getMotif() != null && 
                               consult.getMotif().toLowerCase().contains(lowerKeyword)) ||
                             (consult.getDescription() != null && 
                               consult.getDescription().toLowerCase().contains(lowerKeyword)) ||
                             (consult.getOrdonnance() != null && 
                               consult.getOrdonnance().toLowerCase().contains(lowerKeyword)) ||
                             (consult.getPatient() != null && 
                               consult.getPatient().getNomComplet().toLowerCase().contains(lowerKeyword));
                }
                
          
                if (dateFrom != null) {
                    matches = matches && !consult.getDateConsultation().before(dateFrom);
                }
                
                if (dateTo != null) {
                    matches = matches && !consult.getDateConsultation().after(dateTo);
                }
                
                return matches;
            })
            .sorted(Comparator.comparing(Consultation::getDateConsultation).reversed())
            .collect(Collectors.toList());
    }

    public Map<String, Object> getStatistics() {
        List<Consultation> consultations = findAll();
        
        Map<String, Object> stats = new HashMap<>();
        
        double totalFrais = consultations.stream()
            .mapToDouble(Consultation::getFrais)//
            .sum();
        stats.put("totalFrais", totalFrais);
        
        stats.put("nombreConsultations", (long) consultations.size());
        
        double moyenneFrais = consultations.isEmpty() ? 0 : totalFrais / consultations.size();
        stats.put("moyenneFrais", moyenneFrais);
        
        Map<String, Long> consultationsParMois = consultations.stream()
            .collect(Collectors.groupingBy(
                consult -> {
                    java.util.Calendar cal = java.util.Calendar.getInstance();
                    cal.setTime(consult.getDateConsultation());
                    return String.format("%d-%02d", 
                        cal.get(java.util.Calendar.YEAR),
                        cal.get(java.util.Calendar.MONTH) + 1);
                },
                Collectors.counting()
            ));
        stats.put("consultationsParMois", consultationsParMois);

        Map<String, Long> topMotifs = consultations.stream()
            .filter(c -> c.getMotif() != null)
            .collect(Collectors.groupingBy(
                Consultation::getMotif,
                Collectors.counting()
            ))
            .entrySet().stream()
            .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
            .limit(5)
            .collect(Collectors.toMap(
                Map.Entry::getKey,
                Map.Entry::getValue,
                (e1, e2) -> e1,
                LinkedHashMap::new
            ));
        stats.put("topMotifs", topMotifs);
        
        return stats;
    }
    
    public Map<Integer, List<Consultation>> getConsultationsByYear() {
        return findAll().stream()
            .collect(Collectors.groupingBy(consult -> {
                java.util.Calendar cal = java.util.Calendar.getInstance();
                cal.setTime(consult.getDateConsultation());
                return cal.get(java.util.Calendar.YEAR);
            }));
    }
    

    public boolean update(Consultation consultation) {
        String sql = "UPDATE consultation SET motif = ?, description = ?, " +
                    "frais = ?, ordonnance = ? WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, consultation.getMotif());
            stmt.setString(2, consultation.getDescription());
            stmt.setDouble(3, consultation.getFrais());
            stmt.setString(4, consultation.getOrdonnance());
            stmt.setInt(5, consultation.getId());
            
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Erreur mise à jour consultation: " + e.getMessage());
            return false;
        }
    }
    
    // Supprimer une consultation
    public boolean delete(int id) {
        String sql = "DELETE FROM consultation WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Erreur suppression consultation: " + e.getMessage());
            return false;
        }
    }
    
    public int countAll() {
        String sql = "SELECT COUNT(*) FROM consultation";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            
            ResultSet rs = stmt.executeQuery(sql);
            if (rs.next()) {
                return rs.getInt(1);
            }
            
        } catch (SQLException e) {
            System.err.println("Erreur comptage consultations: " + e.getMessage());
        }
        
        return 0;
    }
    public List<Consultation> findByYear(int year) {
        return findAll().stream()
            .filter(consult -> {
                Calendar cal = Calendar.getInstance();
                cal.setTime(consult.getDateConsultation());
                return cal.get(Calendar.YEAR) == year;
            })
            .collect(Collectors.toList());
    }

    public Map<String, Double> getRevenueByMonth() {
        return findAll().stream()
            .collect(Collectors.groupingBy(
                consult -> {
                    Calendar cal = Calendar.getInstance();
                    cal.setTime(consult.getDateConsultation());
                    return String.format("%d-%02d", 
                        cal.get(Calendar.YEAR),
                        cal.get(Calendar.MONTH) + 1);
                },
                Collectors.summingDouble(Consultation::getFrais)
            ));
    }

    public boolean deleteByPatientId(int patientId) {
        // Trouver toutes les consultations
        List<Consultation> consultations = findByPatientId(patientId);
        
        // Supprimer chaque consultation
        boolean allDeleted = true;
        for (Consultation consult : consultations) {
            if (!delete(consult.getId())) {
                allDeleted = false;
            }
        }
        
        return allDeleted;
    }

  
    public List<Consultation> searchWithUtilDate(String keyword, java.util.Date startDate, java.util.Date endDate) {
      
        java.sql.Date sqlStartDate = startDate != null ? new java.sql.Date(startDate.getTime()) : null;
        java.sql.Date sqlEndDate = endDate != null ? new java.sql.Date(endDate.getTime()) : null;
        
        return search(keyword, sqlStartDate, sqlEndDate);
    }

    private Consultation mapResultSetToConsultation(ResultSet rs) throws SQLException {
        Consultation consultation = new Consultation();
        consultation.setId(rs.getInt("c.id"));
        consultation.setPatientId(rs.getInt("patient_id"));
        consultation.setDateConsultation(rs.getDate("date_consultation"));
        consultation.setMotif(rs.getString("motif"));
        consultation.setDescription(rs.getString("description"));
        consultation.setFrais(rs.getDouble("frais"));
        consultation.setOrdonnance(rs.getString("ordonnance")); // IMPORTANT: Charger l'ordonnance
        
        // Créer le patient
        Patient patient = new Patient();
        patient.setId(rs.getInt("p.id"));
        patient.setUtilisateurId(rs.getInt("utilisateur_id"));
        patient.setDossierMedical(rs.getString("dossier_medical"));
 
        String nom = rs.getString("nom");
        String prenom = rs.getString("prenom");
        if (nom != null && prenom != null) {
           
            com.gestionmedicale.models.Utilisateur utilisateur = new com.gestionmedicale.models.Utilisateur.Builder()
                .nom(nom)
                .prenom(prenom)
                .cin(rs.getString("cin"))
                .build();
            patient.setUtilisateur(utilisateur);
        }
        
        consultation.setPatient(patient);
        
        return consultation;
    }
    
    public Optional<Consultation> findByIdWithMedicaments(int id) {
        Optional<Consultation> consultationOpt = findById(id);
        if (consultationOpt.isPresent()) {
            Consultation consultation = consultationOpt.get();
            
            // Charger les médicaments
            MedicamentDAO medicamentDAO = new MedicamentDAO();
            List<Medicament> medicaments = medicamentDAO.findByConsultationId(id);
            consultation.setMedicaments(medicaments);
            
            return Optional.of(consultation);
        }
        return Optional.empty();
    }
}