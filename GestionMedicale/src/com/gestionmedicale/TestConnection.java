package com.gestionmedicale;

import com.gestionmedicale.config.DatabaseConnection;

public class TestConnection {
    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("   TEST CONNEXION BASE DE DONNÉES");
        System.out.println("========================================");
        
        DatabaseConnection.testConnection();
        
        System.out.println("\n✅ Test terminé!");
        System.out.println("Si vous voyez 'SUCCÈS', vous pouvez continuer.");
        System.out.println("Si vous voyez 'ÉCHEC', vérifiez:");
        System.out.println("1. MySQL est démarré");
        System.out.println("2. La base 'gestion_medicale' existe");
        System.out.println("3. Le driver MySQL est dans lib/");
    }
}