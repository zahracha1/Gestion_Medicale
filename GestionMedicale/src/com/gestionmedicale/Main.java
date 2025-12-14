package com.gestionmedicale;

import com.gestionmedicale.config.DatabaseConnection;
import com.gestionmedicale.models.Utilisateur;
import com.gestionmedicale.views.LoginFrame;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
      
        if (DatabaseConnection.getConnection() == null) {
            JOptionPane.showMessageDialog(null,
                "Impossible de se connecter à MySQL!\n" +
                "Vérifiez que MySQL est démarré.",
                "Erreur Connexion",
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
      
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());

            
                new LoginFrame().setVisible(true);
                
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null,
                    "Erreur: " + e.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}