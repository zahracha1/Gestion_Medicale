package com.gestionmedicale.dao;

import com.gestionmedicale.config.DatabaseConnection;
import com.gestionmedicale.models.Utilisateur;
import java.sql.*;
import java.util.*;
import java.util.stream.Collectors;

public class UtilisateurDAO {

    public boolean create(Utilisateur utilisateur) {
        String sql = "INSERT INTO utilisateur (cin, nom, prenom, email, telephone, " +
                    "date_naissance, sexe, mot_de_passe, role) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, utilisateur.getCin().toUpperCase());
            stmt.setString(2, utilisateur.getNom());
            stmt.setString(3, utilisateur.getPrenom());
            stmt.setString(4, utilisateur.getEmail().toLowerCase());
            stmt.setString(5, utilisateur.getTelephone());
            stmt.setDate(6, new java.sql.Date(utilisateur.getDateNaissance().getTime()));
            stmt.setString(7, utilisateur.getSexe());
            stmt.setString(8, utilisateur.getMotDePasse());
            stmt.setString(9, utilisateur.getRole());
            
            int rows = stmt.executeUpdate();
            
            if (rows > 0) {
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    utilisateur.setId(rs.getInt(1));
                    return true;
                }
            }
            return false;
            
        } catch (SQLException e) {
            System.err.println("Erreur création utilisateur: " + e.getMessage());
            return false;
        }
    }
    

    public Optional<Utilisateur> findById(int id) {
        String sql = "SELECT * FROM utilisateur WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return Optional.of(mapResultSetToUtilisateur(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Erreur recherche par ID: " + e.getMessage());
        }
        
        return Optional.empty();
    }

    public Optional<Utilisateur> findByEmail(String email) {
        String sql = "SELECT * FROM utilisateur WHERE email = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, email.toLowerCase());
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return Optional.of(mapResultSetToUtilisateur(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Erreur recherche email: " + e.getMessage());
        }
        
        return Optional.empty();
    }

    public Optional<Utilisateur> findByCin(String cin) {
        String sql = "SELECT * FROM utilisateur WHERE cin = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, cin.toUpperCase());
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return Optional.of(mapResultSetToUtilisateur(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Erreur recherche par CIN: " + e.getMessage());
        }
        
        return Optional.empty();
    }
    //
    public Optional<Utilisateur> authenticate(String email, String password) {
        String sql = "SELECT * FROM utilisateur WHERE email = ? AND mot_de_passe = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, email.toLowerCase());
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return Optional.of(mapResultSetToUtilisateur(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Erreur authentification: " + e.getMessage());
        }
        
        return Optional.empty();
    }
    
    // v
    
    public boolean emailExists(String email) {
        return findByEmail(email).isPresent();
    }

    public boolean cinExists(String cin) {
        return findByCin(cin).isPresent();
    }
    


    public List<Utilisateur> findAllMedecins() {
        return findAllByRole("medecin");
    }

    public List<Utilisateur> findAllPatients() {
        return findAllByRole("patient");
    }
    

    private List<Utilisateur> findAllByRole(String role) {
        List<Utilisateur> utilisateurs = new ArrayList<>();
        String sql = "SELECT * FROM utilisateur WHERE role = ? ORDER BY nom, prenom";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, role);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                utilisateurs.add(mapResultSetToUtilisateur(rs));
            }
            
            // Tri avec Streams
            return utilisateurs.stream()
                .sorted(Comparator.comparing(Utilisateur::getNom)
                                 .thenComparing(Utilisateur::getPrenom))
                .collect(Collectors.toList());
            
        } catch (SQLException e) {
            System.err.println("Erreur recherche par rôle: " + e.getMessage());
            return Collections.emptyList();
        }
    }
    

    public List<Utilisateur> findAll() {
        List<Utilisateur> utilisateurs = new ArrayList<>();
        String sql = "SELECT * FROM utilisateur ORDER BY role, nom, prenom";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            
            ResultSet rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                utilisateurs.add(mapResultSetToUtilisateur(rs));
            }
            
            return utilisateurs;
            
        } catch (SQLException e) {
            System.err.println("Erreur liste utilisateurs: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    public List<Utilisateur> search(String keyword) {
        List<Utilisateur> result = new ArrayList<>();
        String sql = "SELECT * FROM utilisateur WHERE " +
                    "LOWER(nom) LIKE ? OR " +
                    "LOWER(prenom) LIKE ? OR " +
                    "LOWER(email) LIKE ? OR " +
                    "cin LIKE ? OR " +
                    "telephone LIKE ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            String searchTerm = "%" + keyword.toLowerCase() + "%";
            stmt.setString(1, searchTerm);
            stmt.setString(2, searchTerm);
            stmt.setString(3, searchTerm);
            stmt.setString(4, "%" + keyword + "%");
            stmt.setString(5, "%" + keyword + "%");
            
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                result.add(mapResultSetToUtilisateur(rs));
            }
            
            // Filtrage et tri avec Stream
            return result.stream()
                .distinct() // Éliminer les doublons
                .sorted(Comparator.comparing(Utilisateur::getNomComplet))
                .collect(Collectors.toList());
            
        } catch (SQLException e) {
            System.err.println("Erreur recherche: " + e.getMessage());
            return Collections.emptyList();
        }
    }
    
    public List<Utilisateur> searchByRoleAndName(String role, String name) {
        List<Utilisateur> utilisateurs = findAllByRole(role);
        
        if (name == null || name.trim().isEmpty()) {
            return utilisateurs;
        }
        
        String lowerName = name.toLowerCase();
        return utilisateurs.stream()
            .filter(u -> u.getNom().toLowerCase().contains(lowerName) ||
                        u.getPrenom().toLowerCase().contains(lowerName) ||
                        u.getNomComplet().toLowerCase().contains(lowerName))
            .collect(Collectors.toList());
    }
    

    

    public boolean update(Utilisateur utilisateur) {
        String sql = "UPDATE utilisateur SET cin = ?, nom = ?, prenom = ?, email = ?, " +
                    "telephone = ?, date_naissance = ?, sexe = ?, role = ? WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, utilisateur.getCin().toUpperCase());
            stmt.setString(2, utilisateur.getNom());
            stmt.setString(3, utilisateur.getPrenom());
            stmt.setString(4, utilisateur.getEmail().toLowerCase());
            stmt.setString(5, utilisateur.getTelephone());
         // Gestion sécurité pour éviter NullPointerException
            if (utilisateur.getDateNaissance() != null) {
                stmt.setDate(6, new java.sql.Date(utilisateur.getDateNaissance().getTime()));
            } else {
                stmt.setNull(6, java.sql.Types.DATE);
            }

            stmt.setString(7, utilisateur.getSexe());
            stmt.setString(8, utilisateur.getRole());

            // L’ID DOIT être défini
            stmt.setInt(9, utilisateur.getId());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("❌ Erreur mise à jour utilisateur: " + e.getMessage());
            return false;
        }
    }
    
    
    /**
     * Mettre à jour le mot de passe
     */
    public boolean updatePassword(int userId, String newPassword) {
        String sql = "UPDATE utilisateur SET mot_de_passe = ? WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, newPassword);
            stmt.setInt(2, userId);
            
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Erreur mise à jour mot de passe: " + e.getMessage());
            return false;
        }
    }
    
    

    
    /**
     * Supprimer un utilisateur
     */
    public boolean delete(int id) {
        String sql = "DELETE FROM utilisateur WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Erreur suppression: " + e.getMessage());
            return false;
        }
    }
    
    // ========== STATISTIQUES ==========
    
    /**
     * Compter les utilisateurs par rôle
     */
    public long countByRole(String role) {
        return findAllByRole(role).stream().count();
    }
    
    /**
     * Compter tous les utilisateurs
     */
    public int countAll() {
        String sql = "SELECT COUNT(*) FROM utilisateur";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            
            ResultSet rs = stmt.executeQuery(sql);
            if (rs.next()) {
                return rs.getInt(1);
            }
            
        } catch (SQLException e) {
            System.err.println("Erreur comptage: " + e.getMessage());
        }
        
        return 0;
    }
    
    /**
     * Obtenir les statistiques par sexe
     */
    public Map<String, Long> getStatisticsBySexe() {
        List<Utilisateur> utilisateurs = findAll();
        
        return utilisateurs.stream()
            .collect(Collectors.groupingBy(
                Utilisateur::getSexe,
                Collectors.counting()
            ));
    }
    
    /**
     * Obtenir les statistiques par rôle
     */
    public Map<String, Long> getStatisticsByRole() {
        List<Utilisateur> utilisateurs = findAll();
        
        return utilisateurs.stream()
            .collect(Collectors.groupingBy(
                Utilisateur::getRole,
                Collectors.counting()
            ));
    }
    
    
    /**
     * Mapper ResultSet vers Utilisateur
     */
    private Utilisateur mapResultSetToUtilisateur(ResultSet rs) throws SQLException {
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setId(rs.getInt("id"));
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
        
        return utilisateur;
    }
}