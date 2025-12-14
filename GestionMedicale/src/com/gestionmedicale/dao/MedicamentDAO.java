package com.gestionmedicale.dao;

import com.gestionmedicale.config.DatabaseConnection;
import com.gestionmedicale.models.Medicament;
import java.sql.*;
import java.util.*;

public class MedicamentDAO {
    public boolean create(Medicament medicament) {
        String sql = "INSERT INTO medicament (consultation_id, nom, posologie, quantite) " +
                    "VALUES (?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, medicament.getConsultationId());
            stmt.setString(2, medicament.getNom());
            stmt.setString(3, medicament.getPosologie());
            stmt.setString(4, medicament.getQuantite());
            
            int rows = stmt.executeUpdate();
            
            if (rows > 0) {
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    medicament.setId(rs.getInt(1));
                    return true;
                }
            }
            return false;
            
        } catch (SQLException e) {
            System.err.println("Erreur création médicament: " + e.getMessage());
            return false;
        }
    }

    public List<Medicament> findByConsultationId(int consultationId) {
        List<Medicament> medicaments = new ArrayList<>();
        String sql = "SELECT * FROM medicament WHERE consultation_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, consultationId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                medicaments.add(mapResultSetToMedicament(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Erreur médicaments par consultation: " + e.getMessage());
        }
        
        return medicaments;
    }

    public boolean deleteByConsultationId(int consultationId) {
        String sql = "DELETE FROM medicament WHERE consultation_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, consultationId);
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Erreur suppression médicaments: " + e.getMessage());
            return false;
        }
    }
    
    private Medicament mapResultSetToMedicament(ResultSet rs) throws SQLException {
        Medicament medicament = new Medicament();
        medicament.setId(rs.getInt("id"));
        medicament.setConsultationId(rs.getInt("consultation_id"));
        medicament.setNom(rs.getString("nom"));
        medicament.setPosologie(rs.getString("posologie"));
        medicament.setQuantite(rs.getString("quantite"));
        return medicament;
    }
}