package com.gestionmedicale.views;

import com.gestionmedicale.models.Utilisateur;
import com.gestionmedicale.models.Patient;
import com.gestionmedicale.models.RendezVous;
import com.gestionmedicale.models.Consultation;
import com.gestionmedicale.services.AuthService;
import com.gestionmedicale.services.RendezVousService;
import com.gestionmedicale.services.ConsultationService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class DashboardPatientFrame extends JFrame {
    private Utilisateur patientUser;
    private Patient patient;
    private AuthService authService;
    private RendezVousService rdvService;
    private ConsultationService consultationService;
    
    // Composants
    private JLabel welcomeLabel;
    private JTable rendezVousTable;
    private JTable consultationsTable;
                                      
    // Formateur de date
    private static final DateTimeFormatter DATE_FORMATTER = 
        DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    
    public DashboardPatientFrame(Utilisateur patientUser) {
        this.patientUser = patientUser;
        this.authService = new AuthService();
        this.rdvService = new RendezVousService();
        this.consultationService = new ConsultationService();
        
        // Récupérer le patient associé
        this.patient = authService.getPatientForUser(patientUser.getId())
            .orElseThrow(() -> new RuntimeException("Patient non trouvé"));
        
        authService.setCurrentUser(patientUser);
        initializeUI();
        loadData();
    }
    
    private void initializeUI() {
        setTitle("Tableau de Bord - Patient");
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        initComponents();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout());
        
        // ========== EN-TÊTE ==========
        JPanel headerPanel = createHeaderPanel();
        
        // ========== MENU LATÉRAL ==========
        JPanel menuPanel = createMenuPanel();
        
        // ========== CONTENU PRINCIPAL ==========
        JPanel mainPanel = createMainPanel();
        
        // Ajout des panels
        add(headerPanel, BorderLayout.NORTH);
        add(menuPanel, BorderLayout.WEST);
        add(mainPanel, BorderLayout.CENTER);
    }
    
    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(91, 155, 213));
        headerPanel.setPreferredSize(new Dimension(1200, 80));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        // Titre
        JLabel titleLabel = new JLabel("ESPACE PATIENT");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);
        
        // Info patient
        JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        infoPanel.setOpaque(false);
        
        welcomeLabel = new JLabel("Bonjour " + patientUser.getPrenom() + " " + patientUser.getNom());
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 14));
        welcomeLabel.setForeground(Color.WHITE);
        
        JLabel dossierLabel = new JLabel("Dossier: " + patient.getDossierMedical());
        dossierLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        dossierLabel.setForeground(new Color(220, 220, 220));
        
        infoPanel.add(welcomeLabel);
        infoPanel.add(Box.createHorizontalStrut(10));
        infoPanel.add(dossierLabel);
        
        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(infoPanel, BorderLayout.EAST);
        
        return headerPanel;
    }
    
    private JPanel createMenuPanel() {
        JPanel menuPanel = new JPanel();
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        menuPanel.setBackground(new Color(240, 245, 250));
        menuPanel.setPreferredSize(new Dimension(250, 0));
        menuPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(200, 200, 200)));
        
        // Titre menu
        JLabel menuTitle = new JLabel("  MENU PATIENT");
        menuTitle.setFont(new Font("Arial", Font.BOLD, 14));
        menuTitle.setForeground(new Color(91, 155, 213));
        menuTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        menuTitle.setBorder(BorderFactory.createEmptyBorder(20, 15, 15, 15));
        
        // Boutons du menu (seulement les 3 requis)
        JButton accueilBtn = createMenuButton("🏠  Accueil", true);
        JButton dossierBtn = createMenuButton("📁  Mon Dossier", false);
        JButton profilBtn = createMenuButton("👤  Mon Profil", false);
        
        // Espace
        Component verticalStrut = Box.createVerticalStrut(20);
        
        // Bouton déconnexion
        JButton logoutBtn = new JButton("🚪  Déconnexion");
        logoutBtn.setFont(new Font("Arial", Font.BOLD, 13));
        logoutBtn.setForeground(Color.red);
        logoutBtn.setBackground(new Color(220, 53, 69));
        logoutBtn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        logoutBtn.setFocusPainted(false);
        logoutBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        logoutBtn.setMaximumSize(new Dimension(200, 40));
        logoutBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Ajout des composants (seulement les 4 boutons requis)
        menuPanel.add(menuTitle);
        menuPanel.add(accueilBtn);
        menuPanel.add(dossierBtn);
        menuPanel.add(profilBtn);
        menuPanel.add(Box.createVerticalGlue());
        menuPanel.add(verticalStrut);
        menuPanel.add(logoutBtn);
        menuPanel.add(Box.createVerticalStrut(20));
        
        // Ajout des actions
        addMenuActions(accueilBtn, dossierBtn, profilBtn, logoutBtn);
        
        return menuPanel;
    }
    
    private JButton createMenuButton(String text, boolean selected) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.PLAIN, 13));
        button.setForeground(selected ? new Color(91, 155, 213) : new Color(80, 80, 80));
        button.setBackground(selected ? new Color(230, 240, 250) : Color.WHITE);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(230, 230, 230)),
            BorderFactory.createEmptyBorder(12, 20, 12, 20)
        ));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setMaximumSize(new Dimension(250, 50));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        // Effet hover
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                if (!selected) {
                    button.setBackground(new Color(240, 245, 250));
                    button.setForeground(new Color(91, 155, 213));
                }
            }
            
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                if (!selected) {
                    button.setBackground(Color.WHITE);
                    button.setForeground(new Color(80, 80, 80));
                }
            }
        });
        
        return button;
    }
    
    private JPanel createMainPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);
        
        // Panel de bienvenue
        JPanel welcomePanel = new JPanel(new BorderLayout());
        welcomePanel.setBackground(Color.WHITE);
        welcomePanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel dashboardTitle = new JLabel("Votre Espace Personnel");
        dashboardTitle.setFont(new Font("Arial", Font.BOLD, 24));
        dashboardTitle.setForeground(new Color(50, 50, 50));
        
        JLabel dateLabel = new JLabel(new java.text.SimpleDateFormat("EEEE dd MMMM yyyy").format(new java.util.Date()));
        dateLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        dateLabel.setForeground(new Color(120, 120, 120));
        
        welcomePanel.add(dashboardTitle, BorderLayout.WEST);
        welcomePanel.add(dateLabel, BorderLayout.EAST);
        
        // Panel des rendez-vous à venir
        JPanel rdvPanel = createRendezVousPanel();
        
        // Panel des consultations récentes
        JPanel consultationsPanel = createConsultationsPanel();
        
        // Panel principal avec onglets
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Arial", Font.BOLD, 14));
        
        // Créer un panel d'aperçu avec seulement les deux sections (RDV et Consultations)
        JPanel overviewPanel = new JPanel(new BorderLayout());
        overviewPanel.add(rdvPanel, BorderLayout.CENTER);
        overviewPanel.add(consultationsPanel, BorderLayout.SOUTH);
        
       
        tabbedPane.addTab("📅  Rendez-vous", new JScrollPane(rendezVousTable));
        tabbedPane.addTab("🏥  Consultations", new JScrollPane(consultationsTable));
        
        // Ajout au main panel
        mainPanel.add(welcomePanel, BorderLayout.NORTH);
        mainPanel.add(tabbedPane, BorderLayout.CENTER);
        
        return mainPanel;
    }
    
    private JPanel createRendezVousPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createEmptyBorder(20, 20, 10, 20), // Augmenté le padding en haut
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
                "📅  Rendez-vous à Venir",
                0, 0,
                new Font("Arial", Font.BOLD, 14),
                new Color(91, 155, 213)
            )
        ));
        
        // Données de test
        String[] columns = {"Date", "Heure", "Type", "Statut"};
        Object[][] data = {};
        
        rendezVousTable = new JTable(data, columns);
        rendezVousTable.setFont(new Font("Arial", Font.PLAIN, 12));
        rendezVousTable.setRowHeight(30);
        rendezVousTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        rendezVousTable.getTableHeader().setBackground(new Color(240, 245, 250));
        
        JScrollPane scrollPane = new JScrollPane(rendezVousTable);
        scrollPane.setPreferredSize(new Dimension(0, 200)); // Augmenté la hauteur
        
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createConsultationsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createEmptyBorder(10, 20, 20, 20), // Ajusté le padding
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
                "🏥  Consultations Récentes",
                0, 0,
                new Font("Arial", Font.BOLD, 14),
                new Color(40, 167, 69)
            )
        ));
        
        // Données de test
        String[] columns = {"Date", "Motif", "Frais", "Ordonnance"};
        Object[][] data = {};
        
        consultationsTable = new JTable(data, columns);
        consultationsTable.setFont(new Font("Arial", Font.PLAIN, 12));
        consultationsTable.setRowHeight(30);
        consultationsTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        consultationsTable.getTableHeader().setBackground(new Color(240, 245, 250));
        
        JScrollPane scrollPane = new JScrollPane(consultationsTable);
        scrollPane.setPreferredSize(new Dimension(0, 200)); // Augmenté la hauteur
        
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private void addMenuActions(JButton accueilBtn, JButton dossierBtn, 
                               JButton profilBtn, JButton logoutBtn) {
        
        // Accueil - actualiser les données
        accueilBtn.addActionListener(e -> {
            loadData();
            JTabbedPane tabbedPane = (JTabbedPane) ((BorderLayout) getContentPane().getLayout())
                .getLayoutComponent(BorderLayout.CENTER);
            if (tabbedPane != null) {
                tabbedPane.setSelectedIndex(0); // Retour à l'onglet Aperçu
            }
        });
        
        // Mon dossier
        dossierBtn.addActionListener(e -> {
            String historique = consultationService.getHistoriqueMedical(patient.getId());
            JTextArea textArea = new JTextArea(historique);
            textArea.setEditable(false);
            textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
            
            JScrollPane scrollPane = new JScrollPane(textArea);
            scrollPane.setPreferredSize(new Dimension(600, 400));
            
            JOptionPane.showMessageDialog(this, scrollPane, 
                "Mon Dossier Médical - " + patient.getDossierMedical(),
                JOptionPane.INFORMATION_MESSAGE);
        });
        
        // Mon profil
        profilBtn.addActionListener(e -> {
            String profil = "INFORMATIONS PERSONNELLES\n" +
                          "=======================\n\n" +
                          "Nom complet: " + patientUser.getNomComplet() + "\n" +
                          "CIN: " + patientUser.getCin() + "\n" +
                          "Email: " + patientUser.getEmail() + "\n" +
                          "Téléphone: " + patientUser.getTelephone() + "\n" +
                          "Date de naissance: " + 
                          new java.text.SimpleDateFormat("dd/MM/yyyy").format(patientUser.getDateNaissance()) + "\n" +
                          "Âge: " + patientUser.getAge() + " ans\n" +
                          "Sexe: " + patientUser.getSexe() + "\n" +
                          "Dossier médical: " + patient.getDossierMedical() + "\n" +
                          "Date d'inscription: " + 
                          new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm").format(patientUser.getDateInscription());
            
            JTextArea textArea = new JTextArea(profil);
            textArea.setEditable(false);
            textArea.setFont(new Font("Arial", Font.PLAIN, 14));
            
            JScrollPane scrollPane = new JScrollPane(textArea);
            scrollPane.setPreferredSize(new Dimension(500, 300));
            
            JOptionPane.showMessageDialog(this, scrollPane, 
                "Mon Profil",
                JOptionPane.INFORMATION_MESSAGE);
        });
        
        // Déconnexion
        logoutBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(
                this,
                "Voulez-vous vraiment vous déconnecter?",
                "Déconnexion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
            );
            
            if (confirm == JOptionPane.YES_OPTION) {
                authService.logout();
                new LoginFrame().setVisible(true);
                dispose();
            }
        });
    }
    
    private void loadData() {
        loadRendezVousData();
        loadConsultationsData();
    }
    
    private void loadRendezVousData() {
        List<RendezVous> rendezVous = rdvService.getRendezVousByPatient(patient.getId());
        
        String[] columns = {"Date", "Heure", "Type", "Statut", "Description"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        
        for (RendezVous rdv : rendezVous) {
            java.text.SimpleDateFormat dateFormat = new java.text.SimpleDateFormat("dd/MM/yyyy");
            java.text.SimpleDateFormat timeFormat = new java.text.SimpleDateFormat("HH:mm");
            
            Object[] row = {
                dateFormat.format(rdv.getDateRdv()),
                timeFormat.format(rdv.getDateRdv()),
                rdv.getTypeMaladie(),
                rdv.getStatut(),
                rdv.getDescription()
            };
            model.addRow(row);
        }
        
        if (rendezVousTable != null) {
            rendezVousTable.setModel(model);
        }
    }
    
    private void loadConsultationsData() {
        List<Consultation> consultations = consultationService.getConsultationsByPatient(patient.getId());
        
        String[] columns = {"Date", "Motif", "Frais", "Ordonnance", "Description"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        
        for (Consultation consult : consultations) {
            Object[] row = {
                consult.getDateFormatted(),
                consult.getMotif(),
                consult.getFraisFormatted(),
                consult.hasOrdonnance() ? "📄 Oui" : "❌ Non",
                consult.getDescription()
            };
            model.addRow(row);
        }
        
        if (consultationsTable != null) {
            consultationsTable.setModel(model);
        }
    }
}