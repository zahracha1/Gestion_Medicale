package com.gestionmedicale.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    
    private static final String URL = "jdbc:mysql://localhost:3307/gestion_medicale";
    private static final String USER = "root";
    private static final String PASSWORD = "";
    
  
    private static Connection connection = null;
    

    static {
        try {
       
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("✅ Driver MySQL chargé avec succès");
            
        
        } catch (ClassNotFoundException e) {
            System.err.println("❌ ERREUR: Driver MySQL non trouvé !");
            System.err.println("Veuillez ajouter mysql-connector-java.jar au classpath");
            e.printStackTrace();
        }
    }
      
    public static Connection getConnection() {
        try {
 
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("✅ Connexion MySQL établie");
            }
            return connection;
            
        } catch (SQLException e) {
            System.err.println("❌ ERREUR de connexion à MySQL:");
            showConnectionDetails();
            showDetailedError(e);
            return null;
        }
    }
    
    
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("✅ Connexion MySQL fermée");
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la fermeture:");
            e.printStackTrace();
        }
    }

    public static void testConnection() {
        System.out.println("=== TEST DE CONNEXION MySQL ===");
        System.out.println("URL: " + URL);
        System.out.println("User: " + USER);
        
        Connection conn = getConnection();
        if (conn != null) {
            try {
           
                if (conn.isValid(2)) {
                    System.out.println("✅ SUCCÈS: Connexion établie!");
                    
                
                    var stmt = conn.createStatement();
                    var rs = stmt.executeQuery("SELECT DATABASE() as db");
                    if (rs.next()) {
                        System.out.println("📊 Base connectée: " + rs.getString("db"));
                    }
                    
                 
                    rs = stmt.executeQuery("SHOW TABLES");
                    System.out.println("📋 Tables disponibles:");
                    while (rs.next()) {
                        System.out.println("   - " + rs.getString(1));
                    }
                    
                } else {
                    System.out.println("❌ ÉCHEC: Connexion invalide");
                }
                
            } catch (SQLException e) {
                System.err.println("❌ ERREUR lors du test:");
                e.printStackTrace();
            } finally {
                closeConnection();
            }
        }
    }
    
  
    private static void showDetailedError(SQLException e) {
        System.err.println("🔍 Détails de l'erreur SQL:");
        System.err.println("   Code: " + e.getErrorCode());
        System.err.println("   État: " + e.getSQLState());
        System.err.println("   Message: " + e.getMessage());
        
   
        System.err.println("\n💡 Suggestions:");
        if (e.getMessage().contains("Access denied")) {
            System.err.println("   → Vérifiez le nom d'utilisateur/mot de passe");
            System.err.println("   → Essayez avec: USER='root', PASSWORD='' (vide)");
        } else if (e.getMessage().contains("Unknown database")) {
            System.err.println("   → La base 'gestion_medicale' n'existe pas");
            System.err.println("   → Créez-la dans MySQL Workbench");
        } else if (e.getMessage().contains("Communications link failure")) {
            System.err.println("   → MySQL n'est pas démarré");
            System.err.println("   → Lancez MySQL via XAMPP/WAMP ou le service Windows");
        }
    }
    
 
    private static void showConnectionDetails() {
        System.out.println("\n🔧 Configuration actuelle:");
        System.out.println("   URL: " + URL);
        System.out.println("   USER: " + USER);
        System.out.println("   PASSWORD: " + (PASSWORD.isEmpty() ? "(vide)" : "********"));
        
        System.out.println("\n📝 Pour modifier la configuration:");
        System.out.println("   1. Ouvrez DatabaseConnection.java");
        System.out.println("   2. Modifiez les constantes en haut du fichier");
        System.out.println("   3. Ex: private static final String PASSWORD = \"votre_mot_de_passe\";");
    }
}