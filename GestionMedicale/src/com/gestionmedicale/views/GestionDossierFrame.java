package com.gestionmedicale.views;

import com.gestionmedicale.models.Utilisateur;
import com.gestionmedicale.models.Patient;
import com.gestionmedicale.models.Consultation;
import com.gestionmedicale.models.RendezVous;
import com.gestionmedicale.dao.PatientDAO;
import com.gestionmedicale.services.ConsultationService;
import com.gestionmedicale.services.RendezVousService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import java.util.regex.Pattern;
import java.util.Date;
import java.text.SimpleDateFormat;
import java.util.stream.Collectors;

public class GestionDossierFrame extends JFrame {
    private Utilisateur medecin;
    private PatientDAO patientDAO;
    private ConsultationService consultationService;
    private RendezVousService rendezVousService;
    
    // Collections pour le cache des données
    private List<Patient> allPatients;
    private Map<Integer, List<Consultation>> consultationsCache;
    private Map<Integer, List<RendezVous>> rendezVousCache;
    
    // Composants
    private JTable patientsTable;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> tableSorter;
    private JTextField searchField;
    private JButton searchBtn, refreshBtn, viewDossierBtn, viewConsultationsBtn, 
                    viewRendezVousBtn, backBtn;
    private JTextArea dossierDetailsArea;
    private JTabbedPane detailsTabbedPane;
    private JComboBox<String> filterComboBox;
    private JComboBox<String> sortComboBox;
    
    // Colonnes de la table
    private final String[] COLUMNS = {"ID", "Nom Complet", "CIN", "Dossier Médical", 
                                     "Âge", "Sexe", "Téléphone", "Date Inscription"};
    
    public GestionDossierFrame(Utilisateur medecin) {
        this.medecin = medecin;
        this.patientDAO = new PatientDAO();
        this.consultationService = new ConsultationService();
        this.rendezVousService = new RendezVousService();
        
        // Initialiser les caches
        this.consultationsCache = new HashMap<>();
        this.rendezVousCache = new HashMap<>();
        
        initializeUI();
        loadPatients();
    }
    
    private void initializeUI() {
        setTitle("Gestion des Dossiers Médicaux");
        setSize(1200, 700); // Taille réduite
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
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
        
        // ========== PANEL DE RECHERCHE ET FILTRES ==========
        JPanel controlPanel = createControlPanel();
        
        // ========== TABLE DES PATIENTS ==========
        JPanel tablePanel = createTablePanel();
        
        // ========== DÉTAILS DU DOSSIER ==========
        JPanel detailsPanel = createDetailsPanel();
        
        // ========== PANEL PRINCIPAL ==========
        JSplitPane mainSplitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT); // Split vertical
        mainSplitPane.setTopComponent(createTopPanel(controlPanel, tablePanel));
        mainSplitPane.setBottomComponent(detailsPanel);
        mainSplitPane.setDividerLocation(400); // Position initiale du séparateur
        mainSplitPane.setResizeWeight(0.5);
        
        // ========== AJOUT DES COMPOSANTS ==========
        add(headerPanel, BorderLayout.NORTH);
        add(mainSplitPane, BorderLayout.CENTER);
    }
    
    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(70, 130, 180));
        headerPanel.setPreferredSize(new Dimension(1200, 70));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        // Titre
        JLabel titleLabel = new JLabel("📋 GESTION DES DOSSIERS MÉDICAUX");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);
        
        // Info médecin
        JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        infoPanel.setOpaque(false);
        
        JLabel welcomeLabel = new JLabel("Dr. " + medecin.getNomComplet());
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 12));
        welcomeLabel.setForeground(Color.WHITE);
        
        JLabel dateLabel = new JLabel(new SimpleDateFormat("dd/MM/yyyy").format(new Date()));
        dateLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        dateLabel.setForeground(new Color(220, 220, 220));
        
        infoPanel.add(welcomeLabel);
        infoPanel.add(Box.createHorizontalStrut(15));
        infoPanel.add(dateLabel);
        
        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(infoPanel, BorderLayout.EAST);
        
        return headerPanel;
    }
    
    private JPanel createControlPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(240, 245, 250));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Recherche
        JLabel searchLabel = new JLabel("🔍 Recherche:");
        searchLabel.setFont(new Font("Arial", Font.BOLD, 12));
        
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(searchLabel, gbc);
        
        searchField = new JTextField(20);
        searchField.setFont(new Font("Arial", Font.PLAIN, 12));
        
        gbc.gridx = 1;
        gbc.gridy = 0;
        panel.add(searchField, gbc);
        
        searchBtn = new JButton("Rechercher");
        searchBtn.setFont(new Font("Arial", Font.BOLD, 11));
        searchBtn.setBackground(new Color(70, 130, 180));
        searchBtn.setForeground(Color.BLACK);
        searchBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        gbc.gridx = 2;
        gbc.gridy = 0;
        panel.add(searchBtn, gbc);
        
        // Filtres
        JLabel filterLabel = new JLabel("Filtrer par:");
        filterLabel.setFont(new Font("Arial", Font.BOLD, 12));
        
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(filterLabel, gbc);
        
        String[] filterOptions = {"Tous", "Homme", "Femme"};
        filterComboBox = new JComboBox<>(filterOptions);
        filterComboBox.setFont(new Font("Arial", Font.PLAIN, 12));
        filterComboBox.addActionListener(e -> applyFilters());
        
        gbc.gridx = 1;
        gbc.gridy = 1;
        panel.add(filterComboBox, gbc);
        
        // Tri
        JLabel sortLabel = new JLabel("Trier par:");
        sortLabel.setFont(new Font("Arial", Font.BOLD, 12));
        
        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(sortLabel, gbc);
        
        String[] sortOptions = {"Nom", "Âge", "Date d'inscription", "Dossier"};
        sortComboBox = new JComboBox<>(sortOptions);
        sortComboBox.setFont(new Font("Arial", Font.PLAIN, 12));
        sortComboBox.addActionListener(e -> applySorting());
        
        gbc.gridx = 1;
        gbc.gridy = 2;
        panel.add(sortComboBox, gbc);
        
        // Boutons
        refreshBtn = new JButton("🔄 Actualiser");
        refreshBtn.setFont(new Font("Arial", Font.BOLD, 11));
        refreshBtn.setBackground(new Color(40, 167, 69));
        refreshBtn.setForeground(Color.BLACK);
        refreshBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        gbc.gridx = 2;
        gbc.gridy = 1;
        panel.add(refreshBtn, gbc);
        
        backBtn = new JButton("← Retour");
        backBtn.setFont(new Font("Arial", Font.BOLD, 11));
        backBtn.setBackground(new Color(108, 117, 125));
        backBtn.setForeground(Color.black);
        backBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        gbc.gridx = 2;
        gbc.gridy = 2;
        panel.add(backBtn, gbc);
        
        // Ajout des actions
        searchBtn.addActionListener(e -> searchPatients());
        searchField.addActionListener(e -> searchPatients());
        refreshBtn.addActionListener(e -> refreshAllData());
        backBtn.addActionListener(e -> {
            new DashboardMedecinFrame(medecin).setVisible(true);
            dispose();
        });
        
        return panel;
    }
    
    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            "Liste des Patients",
            0, 0,
            new Font("Arial", Font.BOLD, 13),
            new Color(70, 130, 180)
        ));
        
        // Modèle de table
        tableModel = new DefaultTableModel(COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
            
            @Override
            public Class<?> getColumnClass(int column) {
                switch (column) {
                    case 0: return Integer.class; // ID
                    case 4: return Integer.class; // Âge
                    default: return String.class;
                }
            }
        };
        
        patientsTable = new JTable(tableModel);
        patientsTable.setFont(new Font("Arial", Font.PLAIN, 11));
        patientsTable.setRowHeight(25);
        patientsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        patientsTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 11));
        patientsTable.getTableHeader().setBackground(new Color(240, 245, 250));
        patientsTable.getTableHeader().setReorderingAllowed(false);
        
        // Configurer le RowSorter pour le tri
        tableSorter = new TableRowSorter<>(tableModel);
        patientsTable.setRowSorter(tableSorter);
        
        // Ajouter un écouteur de sélection
        patientsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = patientsTable.getSelectedRow();
                if (selectedRow >= 0) {
                    int modelRow = patientsTable.convertRowIndexToModel(selectedRow);
                    loadPatientDossier(modelRow);
                }
            }
        });
        
        // Double-clic pour voir le dossier
        patientsTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int selectedRow = patientsTable.getSelectedRow();
                    if (selectedRow >= 0) {
                        int modelRow = patientsTable.convertRowIndexToModel(selectedRow);
                        showFullDossier(modelRow);
                    }
                }
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(patientsTable);
        scrollPane.setPreferredSize(new Dimension(0, 250)); // Hauteur réduite
        
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createTopPanel(JPanel controlPanel, JPanel tablePanel) {
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(controlPanel, BorderLayout.NORTH);
        topPanel.add(tablePanel, BorderLayout.CENTER);
        return topPanel;
    }
    
    private JPanel createDetailsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            "Détails du Dossier Médical",
            0, 0,
            new Font("Arial", Font.BOLD, 13),
            new Color(70, 130, 180)
        ));
        
        // Panel des boutons d'action
        JPanel buttonPanel = createDetailButtonsPanel();
        
        // Panneau à onglets pour différents détails
        detailsTabbedPane = new JTabbedPane(JTabbedPane.TOP, JTabbedPane.SCROLL_TAB_LAYOUT);
        detailsTabbedPane.setFont(new Font("Arial", Font.BOLD, 12));
        
        // Onglet Informations Patient
        JPanel infoPanel = new JPanel(new BorderLayout());
        dossierDetailsArea = new JTextArea();
        dossierDetailsArea.setFont(new Font("Arial", Font.PLAIN, 12));
        dossierDetailsArea.setEditable(false);
        dossierDetailsArea.setLineWrap(true);
        dossierDetailsArea.setWrapStyleWord(true);
        dossierDetailsArea.setBackground(new Color(248, 249, 250));
        dossierDetailsArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JScrollPane infoScrollPane = new JScrollPane(dossierDetailsArea);
        infoScrollPane.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        infoPanel.add(infoScrollPane, BorderLayout.CENTER);
        
        // Onglet Résumé Médical
        JPanel summaryPanel = createMedicalSummaryPanel();
        
        detailsTabbedPane.addTab("📋 Informations Patient", infoPanel);
        detailsTabbedPane.addTab("📊 Résumé Médical", summaryPanel);
        
        // Organisation des composants
        panel.add(buttonPanel, BorderLayout.NORTH);
        panel.add(detailsTabbedPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createDetailButtonsPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        panel.setBackground(new Color(240, 245, 250));
        panel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        
        // Bouton Voir Dossier Complet
        viewDossierBtn = createDetailButton("📄 Dossier Complet", new Color(70, 130, 180));
        viewDossierBtn.addActionListener(e -> {
            int selectedRow = patientsTable.getSelectedRow();
            if (selectedRow >= 0) {
                int modelRow = patientsTable.convertRowIndexToModel(selectedRow);
                showFullDossier(modelRow);
            } else {
                JOptionPane.showMessageDialog(this,
                    "Veuillez sélectionner un patient",
                    "Aucune sélection",
                    JOptionPane.WARNING_MESSAGE);
            }
        });
        
        // Bouton Voir Consultations
        viewConsultationsBtn = createDetailButton("🏥 Consultations", new Color(23, 162, 184));
        viewConsultationsBtn.addActionListener(e -> {
            int selectedRow = patientsTable.getSelectedRow();
            if (selectedRow >= 0) {
                int modelRow = patientsTable.convertRowIndexToModel(selectedRow);
                showPatientConsultations(modelRow);
            }
        });
        
        // Bouton Voir Rendez-vous
        viewRendezVousBtn = createDetailButton("📅 Rendez-vous", new Color(40, 167, 69));
        viewRendezVousBtn.addActionListener(e -> {
            int selectedRow = patientsTable.getSelectedRow();
            if (selectedRow >= 0) {
                int modelRow = patientsTable.convertRowIndexToModel(selectedRow);
                showPatientRendezVous(modelRow);
            }
        });
        
        panel.add(viewDossierBtn);
        panel.add(viewConsultationsBtn);
        panel.add(viewRendezVousBtn);
        
        return panel;
    }
    
    private JButton createDetailButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 11));
       
        button.setForeground(Color.black);
        button.setBackground(new Color(108, 117, 125));
        button.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }
    
    private JPanel createMedicalSummaryPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JTextArea summaryArea = new JTextArea();
        summaryArea.setFont(new Font("Arial", Font.PLAIN, 12));
        summaryArea.setEditable(false);
        summaryArea.setLineWrap(true);
        summaryArea.setWrapStyleWord(true);
        summaryArea.setBackground(new Color(248, 249, 250));
        
        summaryArea.setText("Sélectionnez un patient pour voir son résumé médical...");
        
        JScrollPane scrollPane = new JScrollPane(summaryArea);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private void refreshAllData() {
        // Effacer les caches
        consultationsCache.clear();
        rendezVousCache.clear();
        
        // Recharger les patients
        loadPatients();
        
        // Réinitialiser les filtres
        filterComboBox.setSelectedIndex(0);
        sortComboBox.setSelectedIndex(0);
        searchField.setText("");
        
        // Réappliquer le tri par défaut
        applySorting();
        
        JOptionPane.showMessageDialog(this,
            "Données actualisées avec succès",
            "Actualisation",
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void loadPatients() {
        try {
            // Nettoyer la table
            tableModel.setRowCount(0);
            
            // Récupérer tous les patients
            allPatients = patientDAO.findAll();
            
            if (allPatients.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "Aucun patient trouvé dans la base de données",
                    "Information",
                    JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            
            // Utiliser Stream pour formater et ajouter les données
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            
            allPatients.stream()
                .sorted(Comparator.comparing(p -> p.getUtilisateur().getNom()))
                .forEach(patient -> {
                    Object[] row = {
                        patient.getId(),
                        patient.getNomComplet(),
                        patient.getUtilisateur() != null ? patient.getUtilisateur().getCin() : "",
                        patient.getDossierMedical(),
                        patient.getAge(),
                        patient.getUtilisateur() != null ? patient.getUtilisateur().getSexe() : "",
                        patient.getUtilisateur() != null ? patient.getUtilisateur().getTelephone() : "",
                        patient.getUtilisateur() != null && patient.getUtilisateur().getDateInscription() != null ? 
                            sdf.format(patient.getUtilisateur().getDateInscription()) : ""
                    };
                    tableModel.addRow(row);
                });
            
            // Effacer les détails
            dossierDetailsArea.setText("Sélectionnez un patient pour voir son dossier...");
            
            // Mettre à jour les statistiques affichées
            updateStatisticsLabel();
            
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "Erreur lors du chargement des patients: " + e.getMessage(),
                "Erreur",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void updateStatisticsLabel() {
        if (allPatients == null || allPatients.isEmpty()) return;
        
        // Calculer des statistiques avec Stream
        long totalPatients = allPatients.size();
        long hommes = allPatients.stream()
            .filter(p -> "Homme".equalsIgnoreCase(p.getUtilisateur().getSexe()))
            .count();
        long femmes = allPatients.stream()
            .filter(p -> "Femme".equalsIgnoreCase(p.getUtilisateur().getSexe()))
            .count();
        long mineurs = allPatients.stream()
            .filter(p -> p.getAge() < 18)
            .count();
        
        // Mettre à jour le titre de la table
        String statsText = String.format("Liste des Patients (%d total - H: %d, F: %d, Mineurs: %d)", 
            totalPatients, hommes, femmes, mineurs);
        
        BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            statsText,
            0, 0,
            new Font("Arial", Font.BOLD, 13),
            new Color(70, 130, 180)
        );
    }
    
    private void searchPatients() {
        String keyword = searchField.getText().trim();
        
        if (keyword.isEmpty()) {
            // Afficher tous les patients
            tableSorter.setRowFilter(null);
            return;
        }
        
        try {
            // Créer un filtre avec regex
            RowFilter<DefaultTableModel, Integer> rowFilter = RowFilter.regexFilter(
                "(?i)" + Pattern.quote(keyword), 1, 2, 3, 5, 6); // Colonnes: Nom, CIN, Dossier, Sexe, Téléphone
            
            tableSorter.setRowFilter(rowFilter);
            
            // Compter les résultats
            int rowCount = tableSorter.getViewRowCount();
            
            if (rowCount == 0) {
                JOptionPane.showMessageDialog(this,
                    "Aucun patient ne correspond à la recherche: " + keyword,
                    "Recherche",
                    JOptionPane.INFORMATION_MESSAGE);
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "Erreur lors de la recherche: " + e.getMessage(),
                "Erreur",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void applyFilters() {
        String filter = (String) filterComboBox.getSelectedItem();
        
        RowFilter<DefaultTableModel, Integer> rowFilter = null;
        
        switch (filter) {
            case "Homme":
                rowFilter = RowFilter.regexFilter("Homme", 5); // Colonne Sexe
                break;
            case "Femme":
                rowFilter = RowFilter.regexFilter("Femme", 5); // Colonne Sexe
                break;
            case "Mineurs":
                // Filtre personnalisé pour l'âge < 18
                rowFilter = new RowFilter<DefaultTableModel, Integer>() {
                    @Override
                    public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> entry) {
                        try {
                            String ageStr = (String) entry.getValue(4);
                            int age = Integer.parseInt(ageStr);
                            return age < 18;
                        } catch (Exception e) {
                            return false;
                        }
                    }
                };
                break;
            case "Adultes":
                // Filtre personnalisé pour l'âge >= 18
                rowFilter = new RowFilter<DefaultTableModel, Integer>() {
                    @Override
                    public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> entry) {
                        try {
                            String ageStr = (String) entry.getValue(4);
                            int age = Integer.parseInt(ageStr);
                            return age >= 18;
                        } catch (Exception e) {
                            return false;
                        }
                    }
                };
                break;
        }
        
        tableSorter.setRowFilter(rowFilter);
    }
    
    private void applySorting() {
        String sortBy = (String) sortComboBox.getSelectedItem();
        List<RowSorter.SortKey> sortKeys = new ArrayList<>();
        
        switch (sortBy) {
            case "Nom":
                sortKeys.add(new RowSorter.SortKey(1, SortOrder.ASCENDING));
                break;
            case "Âge":
                sortKeys.add(new RowSorter.SortKey(4, SortOrder.DESCENDING));
                break;
            case "Date d'inscription":
                // Pour le tri par date, on utilise la colonne 7
                sortKeys.add(new RowSorter.SortKey(7, SortOrder.DESCENDING));
                break;
            case "Dossier":
                sortKeys.add(new RowSorter.SortKey(3, SortOrder.ASCENDING));
                break;
        }
        
        tableSorter.setSortKeys(sortKeys);
    }
    
    private void loadPatientDossier(int modelRow) {
        try {
            // Récupérer l'ID du patient
            int patientId = (int) tableModel.getValueAt(modelRow, 0);
            
            // Récupérer le patient complet depuis la liste
            Patient patient = allPatients.stream()
                .filter(p -> p.getId() == patientId)
                .findFirst()
                .orElse(null);
            
            if (patient == null) {
                dossierDetailsArea.setText("Patient non trouvé");
                return;
            }
            
            // Utiliser Stream pour formater les informations
            StringBuilder dossierText = new StringBuilder();
            
            // Informations personnelles
            dossierText.append("=== INFORMATIONS PERSONNELLES ===\n\n");
            
            Map<String, String> infos = new LinkedHashMap<>();
            infos.put("Nom complet", patient.getNomComplet());
            infos.put("CIN", patient.getUtilisateur().getCin());
            infos.put("Dossier médical", patient.getDossierMedical());
            infos.put("Âge", patient.getAge() + " ans");
            infos.put("Sexe", patient.getUtilisateur().getSexe());
            infos.put("Date de naissance", 
                new SimpleDateFormat("dd/MM/yyyy").format(patient.getUtilisateur().getDateNaissance()));
            infos.put("Téléphone", patient.getUtilisateur().getTelephone());
            infos.put("Email", patient.getUtilisateur().getEmail());
            infos.put("Date d'inscription", 
                new SimpleDateFormat("dd/MM/yyyy").format(patient.getUtilisateur().getDateInscription()));
            
            // Formater avec Stream
            infos.entrySet().stream()
                .filter(entry -> entry.getValue() != null && !entry.getValue().isEmpty())
                .forEach(entry -> dossierText.append("• ")
                    .append(entry.getKey())
                    .append(": ")
                    .append(entry.getValue())
                    .append("\n"));
            
            // Mettre à jour l'aire de texte
            dossierDetailsArea.setText(dossierText.toString());
            
            // Charger le résumé médical
            loadMedicalSummary(patient);
            
            // Précharger les données dans le cache
            preloadPatientData(patientId);
            
        } catch (Exception e) {
            e.printStackTrace();
            dossierDetailsArea.setText("Erreur lors du chargement du dossier");
        }
    }
    
    private void preloadPatientData(int patientId) {
        // Précharger les consultations si pas déjà en cache
        if (!consultationsCache.containsKey(patientId)) {
            List<Consultation> consultations = consultationService.getConsultationsByPatient(patientId);
            consultationsCache.put(patientId, consultations);
        }
        
        // Précharger les rendez-vous si pas déjà en cache
        if (!rendezVousCache.containsKey(patientId)) {
            List<RendezVous> rendezVous = rendezVousService.getRendezVousByPatient(patientId);
            rendezVousCache.put(patientId, rendezVous);
        }
    }
    
    private void loadMedicalSummary(Patient patient) {
        try {
            JTextArea summaryArea = (JTextArea) ((JScrollPane) ((JScrollPane) detailsTabbedPane
                .getComponentAt(1)).getComponent(0)).getViewport().getView();
            
            // Utiliser Stream pour générer le résumé
            List<Consultation> consultations = getConsultationsFromCache(patient.getId());
            List<RendezVous> rendezVous = getRendezVousFromCache(patient.getId());
            
            StringBuilder summary = new StringBuilder();
            summary.append("=== RÉSUMÉ MÉDICAL ===\n\n");
            
            // Statistiques générales
            summary.append("📊 STATISTIQUES\n");
            summary.append("---------------\n");
            
            Map<String, Long> stats = new LinkedHashMap<>();
            stats.put("Nombre total de consultations", (long) consultations.size());
            stats.put("Nombre total de rendez-vous", (long) rendezVous.size());
            
            // Calculer avec Stream
            double totalFrais = consultations.stream()
                .mapToDouble(Consultation::getFrais)
                .sum();
            stats.put("Total des frais (DHS)", Math.round(totalFrais));
            
            long rdvTermines = rendezVous.stream()
                .filter(r -> "termine".equalsIgnoreCase(r.getStatut()))
                .count();
            stats.put("Rendez-vous terminés", rdvTermines);
            
            // Afficher les statistiques
            stats.forEach((key, value) -> 
                summary.append("• ").append(key).append(": ").append(value).append("\n"));
            
            summary.append("\n");
            
            // Dernières activités
            summary.append("🕐 DERNIÈRES ACTIVITÉS\n");
            summary.append("-------------------\n");
            
            // Dernière consultation
            consultations.stream()
                .max(Comparator.comparing(Consultation::getDateConsultation))
                .ifPresent(lastConsult -> 
                    summary.append("• Dernière consultation: ")
                        .append(new SimpleDateFormat("dd/MM/yyyy").format(lastConsult.getDateConsultation()))
                        .append(" - ").append(lastConsult.getMotif())
                        .append("\n"));
            
            // Prochain rendez-vous
            rendezVous.stream()
                .filter(r -> r.getDateRdv().after(new Date()))
                .filter(r -> !"annule".equalsIgnoreCase(r.getStatut()))
                .min(Comparator.comparing(RendezVous::getDateRdv))
                .ifPresent(nextRdv -> 
                    summary.append("• Prochain rendez-vous: ")
                        .append(new SimpleDateFormat("dd/MM/yyyy HH:mm").format(nextRdv.getDateRdv()))
                        .append(" - ").append(nextRdv.getTypeMaladie())
                        .append("\n"));
            
            summaryArea.setText(summary.toString());
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private List<Consultation> getConsultationsFromCache(int patientId) {
        if (!consultationsCache.containsKey(patientId)) {
            List<Consultation> consultations = consultationService.getConsultationsByPatient(patientId);
            consultationsCache.put(patientId, consultations);
        }
        return consultationsCache.get(patientId);
    }
    
    private List<RendezVous> getRendezVousFromCache(int patientId) {
        if (!rendezVousCache.containsKey(patientId)) {
            List<RendezVous> rendezVous = rendezVousService.getRendezVousByPatient(patientId);
            rendezVousCache.put(patientId, rendezVous);
        }
        return rendezVousCache.get(patientId);
    }
    
    private void showFullDossier(int modelRow) {
        try {
            int patientId = (int) tableModel.getValueAt(modelRow, 0);
            Patient patient = allPatients.stream()
                .filter(p -> p.getId() == patientId)
                .findFirst()
                .orElse(null);
            
            if (patient == null) return;
            
            // Récupérer les données
            List<Consultation> consultations = getConsultationsFromCache(patientId);
            List<RendezVous> rendezVous = getRendezVousFromCache(patientId);
            
            // Créer le contenu avec Stream
            StringBuilder dossier = new StringBuilder();
            dossier.append("=".repeat(60)).append("\n");
            dossier.append("DOSSIER MÉDICAL COMPLET\n");
            dossier.append("=".repeat(60)).append("\n\n");
            
            // Informations patient
            dossier.append("INFORMATIONS PATIENT\n");
            dossier.append("-".repeat(30)).append("\n");
            
            Map<String, String> patientInfos = Map.of(
                "Nom", patient.getNomComplet(),
                "CIN", patient.getUtilisateur().getCin(),
                "Dossier", patient.getDossierMedical(),
                "Âge", patient.getAge() + " ans",
                "Sexe", patient.getUtilisateur().getSexe(),
                "Téléphone", patient.getUtilisateur().getTelephone(),
                "Email", patient.getUtilisateur().getEmail()
            );
            
            patientInfos.forEach((key, value) -> 
                dossier.append(key).append(": ").append(value).append("\n"));
            
            dossier.append("\n");
            
            // Consultations
            dossier.append("CONSULTATIONS (").append(consultations.size()).append(")\n");
            dossier.append("-".repeat(30)).append("\n");
            
            consultations.stream()
                .sorted(Comparator.comparing(Consultation::getDateConsultation).reversed())
                .forEach(consult -> 
                    dossier.append("• ")
                        .append(new SimpleDateFormat("dd/MM/yyyy").format(consult.getDateConsultation()))
                        .append(" - ").append(consult.getMotif())
                        .append(" (").append(String.format("%.2f", consult.getFrais())).append(" DHS)\n"));
            
            dossier.append("\n");
            
            // Rendez-vous
            dossier.append("RENDEZ-VOUS (").append(rendezVous.size()).append(")\n");
            dossier.append("-".repeat(30)).append("\n");
            
            rendezVous.stream()
                .sorted(Comparator.comparing(RendezVous::getDateRdv).reversed())
                .forEach(rdv -> 
                    dossier.append("• ")
                        .append(new SimpleDateFormat("dd/MM/yyyy HH:mm").format(rdv.getDateRdv()))
                        .append(" - ").append(rdv.getTypeMaladie())
                        .append(" [").append(rdv.getStatut()).append("]\n"));
            
            // Afficher dans une fenêtre
            JTextArea dossierArea = new JTextArea(dossier.toString());
            dossierArea.setFont(new Font("Monospaced", Font.PLAIN, 11));
            dossierArea.setEditable(false);
            
            JScrollPane scrollPane = new JScrollPane(dossierArea);
            scrollPane.setPreferredSize(new Dimension(700, 500));
            
            JOptionPane.showMessageDialog(this, scrollPane,
                "Dossier Médical - " + patient.getNomComplet(),
                JOptionPane.INFORMATION_MESSAGE);
            
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "Erreur: " + e.getMessage(),
                "Erreur",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void showPatientConsultations(int modelRow) {
        try {
            int patientId = (int) tableModel.getValueAt(modelRow, 0);
            Patient patient = allPatients.stream()
                .filter(p -> p.getId() == patientId)
                .findFirst()
                .orElse(null);
            
            if (patient == null) return;
            
            List<Consultation> consultations = getConsultationsFromCache(patientId);
            
            // Utiliser Stream pour créer le tableau
            String[] columns = {"Date", "Motif", "Description", "Frais", "Ordonnance"};
            DefaultTableModel model = new DefaultTableModel(columns, 0);
            
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            consultations.stream()
                .sorted(Comparator.comparing(Consultation::getDateConsultation).reversed())
                .forEach(consult -> 
                    model.addRow(new Object[]{
                        sdf.format(consult.getDateConsultation()),
                        consult.getMotif(),
                        consult.getDescription() != null && consult.getDescription().length() > 30 ? 
                            consult.getDescription().substring(0, 27) + "..." : consult.getDescription(),
                        String.format("%.2f DHS", consult.getFrais()),
                        consult.hasOrdonnance() ? "✓" : "✗"
                    }));
            
            JTable table = new JTable(model);
            table.setFont(new Font("Arial", Font.PLAIN, 11));
            table.setRowHeight(25);
            
            JScrollPane scrollPane = new JScrollPane(table);
            scrollPane.setPreferredSize(new Dimension(600, 300));
            
            JOptionPane.showMessageDialog(this, scrollPane,
                "Consultations - " + patient.getNomComplet(),
                JOptionPane.INFORMATION_MESSAGE);
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void showPatientRendezVous(int modelRow) {
        try {
            int patientId = (int) tableModel.getValueAt(modelRow, 0);
            Patient patient = allPatients.stream()
                .filter(p -> p.getId() == patientId)
                .findFirst()
                .orElse(null);
            
            if (patient == null) return;
            
            List<RendezVous> rendezVous = getRendezVousFromCache(patientId);
            
            // Grouper par statut avec Stream
            Map<String, List<RendezVous>> rdvByStatus = rendezVous.stream()
                .collect(Collectors.groupingBy(RendezVous::getStatut));
            
            // Créer l'interface
            JTabbedPane rdvTabs = new JTabbedPane();
            rdvTabs.setFont(new Font("Arial", Font.BOLD, 11));
            
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
            
            // Pour chaque statut
            rdvByStatus.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(entry -> {
                    String status = entry.getKey();
                    List<RendezVous> rdvList = entry.getValue();
                    
                    String[] columns = {"Date", "Type", "Description"};
                    DefaultTableModel model = new DefaultTableModel(columns, 0);
                    
                    rdvList.stream()
                        .sorted(Comparator.comparing(RendezVous::getDateRdv))
                        .forEach(rdv -> 
                            model.addRow(new Object[]{
                                sdf.format(rdv.getDateRdv()),
                                rdv.getTypeMaladie(),
                                rdv.getDescription() != null && rdv.getDescription().length() > 30 ? 
                                    rdv.getDescription().substring(0, 27) + "..." : rdv.getDescription()
                            }));
                    
                    JTable table = new JTable(model);
                    table.setFont(new Font("Arial", Font.PLAIN, 11));
                    
                    JScrollPane scrollPane = new JScrollPane(table);
                    scrollPane.setPreferredSize(new Dimension(550, 250));
                    
                    // Icône selon le statut
                    String icon = switch (status.toLowerCase()) {
                        case "confirme" -> "✅";
                        case "pris" -> "⏳";
                        case "termine" -> "✓";
                        case "annule" -> "✗";
                        default -> "📅";
                    };
                    
                    rdvTabs.addTab(icon + " " + status + " (" + rdvList.size() + ")", scrollPane);
                });
            
            JOptionPane.showMessageDialog(this, rdvTabs,
                "Rendez-vous - " + patient.getNomComplet(),
                JOptionPane.INFORMATION_MESSAGE);
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}