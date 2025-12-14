package com.gestionmedicale.dao;

import com.gestionmedicale.config.DatabaseConnection;
import com.gestionmedicale.models.Patient;
import com.gestionmedicale.models.Utilisateur;
import java.sql.*;
import java.util.*;
import java.util.stream.Collectors;

public class PatientDAO {
    private UtilisateurDAO utilisateurDAO = new UtilisateurDAO();
    
    public boolean create(Patient patient) {
        String sql = "INSERT INTO patient (utilisateur_id, dossier_medical) VALUES (?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, patient.getUtilisateurId());
            stmt.setString(2, patient.getDossierMedical());
            
            int rows = stmt.executeUpdate();
            
            if (rows > 0) {
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    patient.setId(rs.getInt(1));
                    return true;
                }
            }
            return false;
            
        } catch (SQLException e) {
            System.err.println("Erreur création patient: " + e.getMessage());
            return false;
        }
    }

    public Optional<Patient> findById(int id) {
        String sql = "SELECT p.*, u.* FROM patient p " +
                    "JOIN utilisateur u ON p.utilisateur_id = u.id " +
                    "WHERE p.id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return Optional.of(mapResultSetToPatient(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Erreur recherche patient: " + e.getMessage());
        }
        
        return Optional.empty();
    }
    
    // Trouver par user ID
    public Optional<Patient> findByUserId(int userId) {
        String sql = "SELECT p.*, u.* FROM patient p " +
                    "JOIN utilisateur u ON p.utilisateur_id = u.id " +
                    "WHERE p.utilisateur_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return Optional.of(mapResultSetToPatient(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Erreur recherche patient par user ID: " + e.getMessage());
        }
        
        return Optional.empty();
    }
    

    public Optional<Patient> findByDossierMedical(String dossier) {
        String sql = "SELECT p.*, u.* FROM patient p " +
                    "JOIN utilisateur u ON p.utilisateur_id = u.id " +
                    "WHERE p.dossier_medical = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, dossier);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return Optional.of(mapResultSetToPatient(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Erreur recherche dossier: " + e.getMessage());
        }
        
        return Optional.empty();
    }
    
    // Trouver par CIN
    public Optional<Patient> findByCin(String cin) {
        String sql = "SELECT p.*, u.* FROM patient p " +
                    "JOIN utilisateur u ON p.utilisateur_id = u.id " +
                    "WHERE u.cin = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, cin);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return Optional.of(mapResultSetToPatient(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Erreur recherche patient par CIN: " + e.getMessage());
        }
        
        return Optional.empty();
    }

    public List<Patient> findAll() {
        List<Patient> patients = new ArrayList<>();
        String sql = "SELECT p.*, u.* FROM patient p " +
                    "JOIN utilisateur u ON p.utilisateur_id = u.id " +
                    "ORDER BY u.nom, u.prenom";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                patients.add(mapResultSetToPatient(rs));
            }
            
            return patients;
            
        } catch (SQLException e) {
            System.err.println("Erreur liste patients: " + e.getMessage());
            return Collections.emptyList();
        }
    }
    
    public List<Patient> searchPatients(String keyword) {
        List<Patient> patients = new ArrayList<>();
        String sql = "SELECT p.*, u.* FROM patient p " +
                    "JOIN utilisateur u ON p.utilisateur_id = u.id " +
                    "WHERE LOWER(u.nom) LIKE LOWER(?) OR " +
                    "LOWER(u.prenom) LIKE LOWER(?) OR " +
                    "LOWER(u.cin) LIKE LOWER(?) OR " +
                    "LOWER(u.email) LIKE LOWER(?) OR " +
                    "LOWER(u.telephone) LIKE LOWER(?) OR " +
                    "LOWER(p.dossier_medical) LIKE LOWER(?) " +
                    "ORDER BY u.nom, u.prenom";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            String searchPattern = "%" + (keyword != null ? keyword : "") + "%";
            for (int i = 1; i <= 6; i++) {
                stmt.setString(i, searchPattern);
            }
            
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                patients.add(mapResultSetToPatient(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Erreur recherche patients: " + e.getMessage());
        }
        
        return patients;
    }
    
 
    public List<Patient> advancedSearch(String nom, String prenom, String cin, 
                                       String dossierMedical, String telephone) {
        List<Patient> patients = new ArrayList<>();
        StringBuilder sqlBuilder = new StringBuilder(
            "SELECT p.*, u.* FROM patient p " +
            "JOIN utilisateur u ON p.utilisateur_id = u.id " +
            "WHERE 1=1"
        );
        
        List<String> parameters = new ArrayList<>();
        
        if (nom != null && !nom.trim().isEmpty()) {
            sqlBuilder.append(" AND LOWER(u.nom) LIKE LOWER(?)");
            parameters.add("%" + nom.trim() + "%");
        }
        
        if (prenom != null && !prenom.trim().isEmpty()) {
            sqlBuilder.append(" AND LOWER(u.prenom) LIKE LOWER(?)");
            parameters.add("%" + prenom.trim() + "%");
        }
        
        if (cin != null && !cin.trim().isEmpty()) {
            sqlBuilder.append(" AND u.cin LIKE ?");
            parameters.add("%" + cin.trim() + "%");
        }
        
        if (dossierMedical != null && !dossierMedical.trim().isEmpty()) {
            sqlBuilder.append(" AND p.dossier_medical LIKE ?");
            parameters.add("%" + dossierMedical.trim() + "%");
        }
        
        if (telephone != null && !telephone.trim().isEmpty()) {
            sqlBuilder.append(" AND u.telephone LIKE ?");
            parameters.add("%" + telephone.trim() + "%");
        }
        
        sqlBuilder.append(" ORDER BY u.nom, u.prenom");
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sqlBuilder.toString())) {
            
            for (int i = 0; i < parameters.size(); i++) {
                stmt.setString(i + 1, parameters.get(i));
            }
            
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                patients.add(mapResultSetToPatient(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Erreur recherche avancée: " + e.getMessage());
        }
        
        return patients;
    }
    

    public boolean update(Patient patient) {
        String sql = "UPDATE patient SET dossier_medical = ?, utilisateur_id = ? WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, patient.getDossierMedical());
            stmt.setInt(2, patient.getUtilisateurId());
            stmt.setInt(3, patient.getId());
            
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Erreur mise à jour patient: " + e.getMessage());
            return false;
        }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM patient WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Erreur suppression patient: " + e.getMessage());
            return false;
        }
    }

    public long count() {
        String sql = "SELECT COUNT(*) FROM patient";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                return rs.getLong(1);
            }
            
        } catch (SQLException e) {
            System.err.println("Erreur comptage patients: " + e.getMessage());
        }
        
        return 0;
    }

    public List<Patient> findRecent(int limit) {
        List<Patient> patients = new ArrayList<>();
        String sql = "SELECT p.*, u.* FROM patient p " +
                    "JOIN utilisateur u ON p.utilisateur_id = u.id " +
                    "ORDER BY u.date_inscription DESC " +
                    "LIMIT ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, limit);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                patients.add(mapResultSetToPatient(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Erreur recherche patients récents: " + e.getMessage());
        }
        
        return patients;
    }
    

    public boolean updateDossierMedical(int patientId, String nouveauDossier) {
        String sql = "UPDATE patient SET dossier_medical = ? WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, nouveauDossier);
            stmt.setInt(2, patientId);
            
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Erreur mise à jour dossier: " + e.getMessage());
            return false;
        }
    }

    public Map<String, Long> getStatistics() {
        Map<String, Long> stats = new HashMap<>();
        
 
        stats.put("total", count());
        

        String sqlSexe = "SELECT u.sexe, COUNT(*) as count FROM patient p " +
                        "JOIN utilisateur u ON p.utilisateur_id = u.id " +
                        "GROUP BY u.sexe";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sqlSexe)) {
            
            while (rs.next()) {
                String sexe = rs.getString("sexe");
                long count = rs.getLong("count");
                stats.put("sexe_" + (sexe != null ? sexe.toLowerCase() : "inconnu"), count);
            }
            
        } catch (SQLException e) {
            System.err.println("Erreur statistiques par sexe: " + e.getMessage());
        }
        
        return stats;
    }
    

    public Map<String, List<Patient>> groupBySexe() {
        Map<String, List<Patient>> grouped = new HashMap<>();
        
        for (Patient patient : findAll()) {
            String sexe = patient.getUtilisateur().getSexe();
            if (sexe == null) sexe = "Inconnu";
            
            grouped.computeIfAbsent(sexe, k -> new ArrayList<>()).add(patient);
        }
        
        return grouped;
    }
    
    // Grouper 
    public Map<String, List<Patient>> groupByAgeGroup() {
        Map<String, List<Patient>> grouped = new HashMap<>();
        
        for (Patient patient : findAll()) {
            int age = patient.getAge();
            String group;
            
            if (age < 18) group = "Mineur";
            else if (age < 30) group = "18-29";
            else if (age < 50) group = "30-49";
            else group = "50+";
            
            grouped.computeIfAbsent(group, k -> new ArrayList<>()).add(patient);
        }
        
        return grouped;
    }
    
   
    private Patient mapResultSetToPatient(ResultSet rs) throws SQLException {
        Patient patient = new Patient();
        patient.setId(rs.getInt("p.id"));
        patient.setUtilisateurId(rs.getInt("utilisateur_id"));
        patient.setDossierMedical(rs.getString("dossier_medical"));
        
        // Créer l'utilisateur
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setId(rs.getInt("u.id"));
        utilisateur.setCin(rs.getString("cin"));
        utilisateur.setNom(rs.getString("nom"));
        utilisateur.setPrenom(rs.getString("prenom"));
        utilisateur.setEmail(rs.getString("email"));
        utilisateur.setTelephone(rs.getString("telephone"));
        utilisateur.setDateNaissance(rs.getDate("date_naissance"));
        utilisateur.setSexe(rs.getString("sexe"));
        utilisateur.setMotDePasse(rs.getString("mot_de_passe"));
        utilisateur.setRole(rs.getString("role"));
        utilisateur.setDateInscription(rs.getTimestamp("date_inscription"));
        
        patient.setUtilisateur(utilisateur);
        
        return patient;
    }
}