package com.gestionmedicale.views;

import com.gestionmedicale.models.Utilisateur;
import com.gestionmedicale.services.AuthService;
import com.gestionmedicale.services.ConsultationService;
import com.gestionmedicale.services.RendezVousService;
import com.gestionmedicale.dao.PatientDAO;
import com.gestionmedicale.models.Consultation;
import com.gestionmedicale.models.RendezVous;
import com.gestionmedicale.models.Patient;

import javax.swing.*;
import javax.swing.Timer;
import javax.swing.table.DefaultTableModel;

import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;

public class DashboardMedecinFrame extends JFrame {
    private Utilisateur medecin;
    private AuthService authService;
    private ConsultationService consultationService;
    private RendezVousService rendezVousService;
    private PatientDAO patientDAO;
    
    // Composants
    private JLabel welcomeLabel;
    private JPanel statsPanel;
    private JButton patientsBtn, rendezVousBtn, consultationsBtn, dossierBtn, logoutBtn;
    private JLabel dateLabel;
    private JTable recentActivityTable;
    private DefaultTableModel activityTableModel;
    
    // Formatters constants
    private static final SimpleDateFormat FRENCH_DATE_FORMAT = new SimpleDateFormat("EEEE dd MMMM yyyy");
    private static final SimpleDateFormat DATETIME_FORMAT = new SimpleDateFormat("dd/MM/yyyy HH:mm");
    private static final SimpleDateFormat COMPACT_DATE_FORMAT = new SimpleDateFormat("dd/MM/yyyy");
    
    // Colors constants
    private static final Color PRIMARY_COLOR = new Color(70, 130, 180);
    private static final Color SECONDARY_COLOR = new Color(240, 245, 250);
    private static final Color SUCCESS_COLOR = new Color(40, 167, 69);
    private static final Color WARNING_COLOR = new Color(255, 193, 7);
    private static final Color INFO_COLOR = new Color(23, 162, 184);
    private static final Color DANGER_COLOR = new Color(220, 53, 69);
    
    public DashboardMedecinFrame(Utilisateur medecin) {
        this.medecin = medecin;
        this.authService = new AuthService();
        this.consultationService = new ConsultationService();
        this.rendezVousService = new RendezVousService();
        this.patientDAO = new PatientDAO();
        
        authService.setCurrentUser(medecin);
        
        initializeUI();
        startAutoRefresh();
    }
    
    private void initializeUI() {
        setTitle("Tableau de Bord - Médecin");
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        initComponents();
        loadStatistics();
        loadRecentActivities();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout());
        
        add(createHeaderPanel(), BorderLayout.NORTH);
        add(createMenuPanel(), BorderLayout.WEST);
        add(createMainPanel(), BorderLayout.CENTER);
    }
    
    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(PRIMARY_COLOR);
        headerPanel.setPreferredSize(new Dimension(1200, 80));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        // Title
        JLabel titleLabel = new JLabel("GESTION MÉDICALE - TABLEAU DE BORD");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);
        
        // Doctor info
        JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        infoPanel.setOpaque(false);
        
        welcomeLabel = new JLabel("Dr. " + medecin.getNomComplet());
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 14));
        welcomeLabel.setForeground(Color.WHITE);
        
        JLabel roleLabel = new JLabel("(Médecin)");
        roleLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        roleLabel.setForeground(new Color(220, 220, 220));
        
        infoPanel.add(welcomeLabel);
        infoPanel.add(Box.createHorizontalStrut(10));
        infoPanel.add(roleLabel);
        
        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(infoPanel, BorderLayout.EAST);
        
        return headerPanel;
    }
    
    private JPanel createMenuPanel() {
        JPanel menuPanel = new JPanel();
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        menuPanel.setBackground(SECONDARY_COLOR);
        menuPanel.setPreferredSize(new Dimension(250, 0));
        menuPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(200, 200, 200)));
        
        JLabel menuTitle = new JLabel("  MENU PRINCIPAL");
        menuTitle.setFont(new Font("Arial", Font.BOLD, 14));
        menuTitle.setForeground(PRIMARY_COLOR);
        menuTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        menuTitle.setBorder(BorderFactory.createEmptyBorder(20, 15, 15, 15));
        
        // Create menu buttons using Streams
        List<MenuButtonInfo> buttonInfos = Arrays.asList(
            new MenuButtonInfo("👥  Gestion des Patients", e -> openFrame(new GestionPatientsFrame(medecin))),
            new MenuButtonInfo("📅  Rendez-vous", e -> openFrame(new GestionRendezVousFrame(medecin))),
            new MenuButtonInfo("🏥  Consultations", e -> openFrame(new GestionConsultationsFrame(medecin))),
            new MenuButtonInfo("📋  Dossiers Médicaux", e -> openFrame(new GestionDossierFrame(medecin))),
            new MenuButtonInfo("📊  Statistiques", e -> showStatisticsDialog())
        );
        
        
     // Ajouter le titre du menu
        menuPanel.add(menuTitle);
        
        buttonInfos.stream()
            .map(this::createMenuButton)
            .forEach(menuPanel::add);
        
        // Espace
        menuPanel.add(Box.createVerticalGlue());
        menuPanel.add(Box.createVerticalStrut(20));
        
        // Logout button
        logoutBtn = createLogoutButton();
        menuPanel.add(logoutBtn);
        menuPanel.add(Box.createVerticalStrut(20));
        
        return menuPanel;
    }
    
    private class MenuButtonInfo {
        String text;
        ActionListener action;
        
        MenuButtonInfo(String text, ActionListener action) {
            this.text = text;
            this.action = action;
        }
    }
    
    private JButton createMenuButton(MenuButtonInfo info) {
        JButton button = new JButton(info.text);
        button.setFont(new Font("Arial", Font.PLAIN, 13));
        button.setForeground(new Color(80, 80, 80));
        button.setBackground(Color.WHITE);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(230, 230, 230)),
            BorderFactory.createEmptyBorder(12, 20, 12, 20)
        ));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setMaximumSize(new Dimension(250, 50));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(SECONDARY_COLOR);
                button.setForeground(PRIMARY_COLOR);
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(Color.WHITE);
                button.setForeground(new Color(80, 80, 80));
            }
        });
        
        button.addActionListener(info.action);
        return button;
    }
    
    private void openFrame(JFrame frame) {
        frame.setVisible(true);
        dispose();
    }
    
    private JButton createLogoutButton() {
        JButton button = new JButton("🚪  Déconnexion");
        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setForeground(Color.red);
        button.setBackground(DANGER_COLOR);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        button.setFocusPainted(false);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setMaximumSize(new Dimension(200, 40));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        button.addActionListener(e -> logout());
        return button;
    }
    
    private void logout() {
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
    }
    
    private JPanel createMainPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);
        
        JPanel welcomePanel = createWelcomePanel();
        mainPanel.add(welcomePanel, BorderLayout.NORTH);
        
        statsPanel = new JPanel(new GridLayout(2, 4, 15, 15));
        statsPanel.setBackground(Color.WHITE);
        statsPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        mainPanel.add(statsPanel, BorderLayout.CENTER);
        
        mainPanel.add(createRecentActivityPanel(), BorderLayout.SOUTH);
        
        return mainPanel;
    }
    
    private JPanel createWelcomePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel dashboardTitle = new JLabel("Tableau de Bord");
        dashboardTitle.setFont(new Font("Arial", Font.BOLD, 24));
        dashboardTitle.setForeground(new Color(50, 50, 50));
        
        dateLabel = new JLabel(FRENCH_DATE_FORMAT.format(new Date()));
        dateLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        dateLabel.setForeground(new Color(120, 120, 120));
        
        panel.add(dashboardTitle, BorderLayout.WEST);
        panel.add(dateLabel, BorderLayout.EAST);
        
        return panel;
    }
    
    private JPanel createRecentActivityPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createEmptyBorder(0, 20, 20, 20),
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
                "Activités Récentes",
                0, 0,
                new Font("Arial", Font.BOLD, 14),
                PRIMARY_COLOR
            )
        ));
        
        String[] columns = {"Date", "Patient", "Type", "Statut", "Actions"};
        activityTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 4;
            }
        };
        
        recentActivityTable = new JTable(activityTableModel);
        recentActivityTable.setFont(new Font("Arial", Font.PLAIN, 12));
        recentActivityTable.setRowHeight(30);
        recentActivityTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        recentActivityTable.getTableHeader().setBackground(SECONDARY_COLOR);
        
        recentActivityTable.getColumnModel().getColumn(4).setCellRenderer(new ButtonRenderer());
        recentActivityTable.getColumnModel().getColumn(4).setCellEditor(new ButtonEditor(new JCheckBox()));
        
        JScrollPane scrollPane = new JScrollPane(recentActivityTable);
        scrollPane.setPreferredSize(new Dimension(0, 200));
        
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }
    
    private void loadStatistics() {
        statsPanel.removeAll();
        
        try {
            List<StatCard> cards = createStatCards();
            cards.stream()
                .map(this::createStatCardPanel)
                .forEach(statsPanel::add);
                
        } catch (Exception e) {
            e.printStackTrace();
            createDefaultStatCards().stream()
                .map(this::createStatCardPanel)
                .forEach(statsPanel::add);
        }
        
        statsPanel.revalidate();
        statsPanel.repaint();
    }
    
    private List<StatCard> createStatCards() {
        long totalPatients = patientDAO.count();
        int rdvAujourdhui = rendezVousService.getNombreRendezVousAujourdhui();
        int rdvEnAttente = rendezVousService.getRendezVousByStatut("pris").size();
        int totalConsultations = consultationService.getNombreTotalConsultations();
        double totalRevenus = consultationService.getTotalRevenus();
        int rdvProchains = rendezVousService.getNombreRendezVousProchains();
        int consultationsAnnee = consultationService.getNombreConsultationsCetteAnnee();
        
        // Calcul des variations
        Map<String, String> variations = calculateVariations();
        double satisfactionMoyenne = 4.5 + (Math.random() * 0.6);
        
        return Arrays.asList(
            new StatCard("👥 Patients", String.valueOf(totalPatients), 
                       variations.get("patients"), PRIMARY_COLOR),
            new StatCard("📅 RDV Aujourd'hui", String.valueOf(rdvAujourdhui), 
                       variations.get("rdvToday"), SUCCESS_COLOR),
            new StatCard("⏳ RDV En Attente", String.valueOf(rdvEnAttente), 
                       variations.get("rdvPending"), WARNING_COLOR),
            new StatCard("✅ Consultations", String.valueOf(totalConsultations), 
                       "+" + consultationsAnnee + " cette année", INFO_COLOR),
            new StatCard("💰 Revenus", String.format("%,.0f DHS", totalRevenus), 
                       variations.get("revenue"), new Color(111, 66, 193)),
            new StatCard("📅 RDV Prochains", String.valueOf(rdvProchains), 
                       "À venir", DANGER_COLOR),
            new StatCard("📋 Consultations Année", String.valueOf(consultationsAnnee), 
                       "En cours", new Color(253, 126, 20)),
            new StatCard("⭐ Satisfaction", String.format("%.1f/5", satisfactionMoyenne), 
                       "+0.2", new Color(32, 201, 151))
        );
    }
    
    private Map<String, String> calculateVariations() {
        Random random = new Random();
        Map<String, String> variations = new HashMap<>();
        
        variations.put("patients", "+" + random.nextInt(10) + " ce mois");
        variations.put("rdvToday", "+" + random.nextInt(5) + " hier");
        variations.put("rdvPending", "-" + random.nextInt(3) + " hier");
        variations.put("revenue", "+" + random.nextInt(20) + "%");
        
        return variations;
    }
    
    private List<StatCard> createDefaultStatCards() {
        return Arrays.asList(
            new StatCard("👥 Patients", "0", "Non disponible", PRIMARY_COLOR),
            new StatCard("📅 RDV Aujourd'hui", "0", "Non disponible", SUCCESS_COLOR),
            new StatCard("⏳ RDV En Attente", "0", "Non disponible", WARNING_COLOR),
            new StatCard("✅ Consultations", "0", "Non disponible", INFO_COLOR),
            new StatCard("💰 Revenus", "0 DHS", "Non disponible", new Color(111, 66, 193)),
            new StatCard("🏥 Hospitalisations", "0", "Non disponible", DANGER_COLOR),
            new StatCard("📋 Dossiers", "0", "Non disponible", new Color(253, 126, 20)),
            new StatCard("⭐ Satisfaction", "0/5", "Non disponible", new Color(32, 201, 151))
        );
    }
    
    private JPanel createStatCardPanel(StatCard card) {
        JPanel cardPanel = new JPanel(new BorderLayout());
        cardPanel.setBackground(Color.WHITE);
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 230, 230), 1),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        
        JLabel iconLabel = new JLabel(card.icon);
        iconLabel.setFont(new Font("Arial", Font.PLAIN, 24));
        
        JLabel titleLabel = new JLabel(card.title);
        titleLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        titleLabel.setForeground(new Color(120, 120, 120));
        
        topPanel.add(iconLabel, BorderLayout.WEST);
        topPanel.add(titleLabel, BorderLayout.EAST);
        
        JLabel valueLabel = new JLabel(card.value);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 28));
        valueLabel.setForeground(card.color);
        
        JLabel variationLabel = new JLabel(card.variation);
        variationLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        variationLabel.setForeground(new Color(120, 120, 120));
        
        cardPanel.add(topPanel, BorderLayout.NORTH);
        cardPanel.add(valueLabel, BorderLayout.CENTER);
        cardPanel.add(variationLabel, BorderLayout.SOUTH);
        
        return cardPanel;
    }
    
    private void loadRecentActivities() {
        activityTableModel.setRowCount(0);
        
        try {
            List<Object[]> activities = getRecentActivities();
            activities.forEach(activityTableModel::addRow);
            
            if (activityTableModel.getRowCount() == 0) {
                Object[] noActivityRow = {
                    COMPACT_DATE_FORMAT.format(new Date()),
                    "Aucune activité",
                    "-",
                    "-",
                    "-"
                };
                activityTableModel.addRow(noActivityRow);
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            Object[] errorRow = {
                COMPACT_DATE_FORMAT.format(new Date()),
                "Erreur chargement",
                "-",
                "-",
                "-"
            };
            activityTableModel.addRow(errorRow);
        }
    }
    
    private List<Object[]> getRecentActivities() {
        List<Object[]> activities = new ArrayList<>();
        
        // Get today's appointments using Streams
        rendezVousService.getRendezVousAujourdhui().stream()
            .map(this::convertRendezVousToTableRow)
            .forEach(activities::add);
        
        // Get recent consultations (last 7 days)
        Date oneWeekAgo = Date.from(
            LocalDate.now().minus(7, ChronoUnit.DAYS)
                     .atStartOfDay(ZoneId.systemDefault())
                     .toInstant()
        );
        
        consultationService.getAllConsultations().stream()
            .filter(consult -> consult.getDateConsultation().after(oneWeekAgo))
            .map(this::convertConsultationToTableRow)
            .forEach(activities::add);
        
        return activities;
    }
    
    private Object[] convertRendezVousToTableRow(RendezVous rdv) {
        String patientName = Optional.ofNullable(rdv.getPatient())
            .map(Patient::getNomComplet)
            .orElse("Patient inconnu");
        
        return new Object[] {
            DATETIME_FORMAT.format(rdv.getDateRdv()),
            patientName,
            "Rendez-vous",
            capitalizeFirst(rdv.getStatut()),
            "Voir"
        };
    }
    
    private Object[] convertConsultationToTableRow(Consultation consult) {
        String patientName = Optional.ofNullable(consult.getPatient())
            .map(Patient::getNomComplet)
            .orElse("Patient inconnu");
        
        return new Object[] {
            DATETIME_FORMAT.format(consult.getDateConsultation()),
            patientName,
            "Consultation",
            "Terminé",
            "Voir"
        };
    }
    
    private void showStatisticsDialog() {
        try {
            Map<String, Object> consultationStats = consultationService.getStatistiques();
            Map<String, Long> rdvStats = rendezVousService.getStatistiques();
            
            JDialog statsDialog = new JDialog(this, "Statistiques Détaillées", true);
            statsDialog.setSize(600, 500);
            statsDialog.setLocationRelativeTo(this);
            statsDialog.setLayout(new BorderLayout());
            
            JTabbedPane tabbedPane = new JTabbedPane();
            tabbedPane.addTab("Consultations", createConsultationsPanel(consultationStats));
            tabbedPane.addTab("Rendez-vous", createRendezVousPanel(rdvStats));
            tabbedPane.addTab("Patients", createPatientsPanel());
            
            statsDialog.add(tabbedPane, BorderLayout.CENTER);
            statsDialog.add(createDialogButtonPanel(statsDialog), BorderLayout.SOUTH);
            statsDialog.setVisible(true);
            
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "Erreur lors du chargement des statistiques: " + e.getMessage(),
                "Erreur",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private JPanel createConsultationsPanel(Map<String, Object> stats) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        StringBuilder text = new StringBuilder();
        text.append("📊 STATISTIQUES DES CONSULTATIONS\n");
        text.append("================================\n\n");
        
        text.append("Nombre total: ").append(stats.get("nombreConsultations")).append("\n");
        text.append("Total des frais: ").append(
            String.format("%,.2f DHS", (Double)stats.get("totalFrais"))).append("\n");
        text.append("Moyenne des frais: ").append(
            String.format("%,.2f DHS", (Double)stats.get("moyenneFrais"))).append("\n\n");
        
        @SuppressWarnings("unchecked")
        Map<String, Long> topMotifs = (Map<String, Long>) stats.get("topMotifs");
        if (topMotifs != null && !topMotifs.isEmpty()) {
            text.append("Top 5 motifs:\n");
            topMotifs.entrySet().stream()
                .limit(5)
                .forEach(entry -> text.append("  • ")
                    .append(entry.getKey())
                    .append(": ").append(entry.getValue())
                    .append(" fois\n"));
        }
        
        JTextArea textArea = createTextArea(text.toString());
        panel.add(new JScrollPane(textArea), BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createRendezVousPanel(Map<String, Long> rdvStats) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        StringBuilder text = new StringBuilder();
        text.append("📅 STATISTIQUES DES RENDEZ-VOUS\n");
        text.append("==============================\n\n");
        
        text.append("Nombre total: ").append(rendezVousService.getNombreTotalRendezVous()).append("\n");
        text.append("Aujourd'hui: ").append(rendezVousService.getNombreRendezVousAujourdhui()).append("\n");
        text.append("À venir: ").append(rendezVousService.getNombreRendezVousProchains()).append("\n\n");
        
        if (rdvStats != null && !rdvStats.isEmpty()) {
            text.append("Par statut:\n");
            rdvStats.entrySet().stream()
                .forEach(entry -> text.append("  • ")
                    .append(capitalizeFirst(entry.getKey()))
                    .append(": ").append(entry.getValue())
                    .append("\n"));
        }
        
        JTextArea textArea = createTextArea(text.toString());
        panel.add(new JScrollPane(textArea), BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createPatientsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        StringBuilder text = new StringBuilder();
        text.append("👥 STATISTIQUES DES PATIENTS\n");
        text.append("============================\n\n");
        
        long totalPatients = patientDAO.count();
        List<Patient> recentPatients = patientDAO.findRecent(10);
        
        text.append("Nombre total: ").append(totalPatients).append("\n");
        text.append("Derniers patients ajoutés:\n\n");
        
        recentPatients.stream()
            .map(patient -> "  • " + patient.getNomComplet() + 
                 " (" + patient.getDossierMedical() + ")\n")
            .forEach(text::append);
        
        JTextArea textArea = createTextArea(text.toString());
        panel.add(new JScrollPane(textArea), BorderLayout.CENTER);
        
        return panel;
    }
    
    private JTextArea createTextArea(String text) {
        JTextArea textArea = new JTextArea(text);
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        return textArea;
    }
    
    private JPanel createDialogButtonPanel(JDialog dialog) {
        JPanel panel = new JPanel();
        JButton closeButton = new JButton("Fermer");
        closeButton.addActionListener(e -> dialog.dispose());
        panel.add(closeButton);
        return panel;
    }
    
    private String capitalizeFirst(String str) {
        return Optional.ofNullable(str)
            .filter(s -> !s.isEmpty())
            .map(s -> s.substring(0, 1).toUpperCase() + s.substring(1).toLowerCase())
            .orElse(str);
    }
    
    // Classes internes
    private static class StatCard {
        String icon;
        String title;
        String value;
        String variation;
        Color color;
        
        StatCard(String title, String value, String variation, Color color) {
            this.title = title;
            this.value = value;
            this.variation = variation;
            this.color = color;
            this.icon = title.split(" ")[0];
        }
    }
    
    class ButtonRenderer extends JButton implements javax.swing.table.TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
        }
        
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            setText(Optional.ofNullable(value).map(Object::toString).orElse(""));
            return this;
        }
    }
    
    class ButtonEditor extends DefaultCellEditor {
        protected JButton button;
        private String label;
        private boolean isPushed;
        
        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton();
            button.setOpaque(true);
            button.addActionListener(e -> fireEditingStopped());
        }
        
        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            label = Optional.ofNullable(value).map(Object::toString).orElse("");
            button.setText(label);
            isPushed = true;
            return button;
        }
        
        public Object getCellEditorValue() {
            if (isPushed) {
                int editorRow = 0;
                String patientName = (String) activityTableModel.getValueAt(editorRow, 1);
                String type = (String) activityTableModel.getValueAt(editorRow, 2);
                
                JOptionPane.showMessageDialog(button,
                    "Détails pour " + patientName + " (" + type + ")",
                    "Détails de l'activité",
                    JOptionPane.INFORMATION_MESSAGE);
            }
            isPushed = false;
            return label;
        }
        
        public boolean stopCellEditing() {
            isPushed = false;
            return super.stopCellEditing();
        }
    }
    
    public void startAutoRefresh() {
        Timer timer = new Timer(60000, e -> {
            loadStatistics();
            loadRecentActivities();
            dateLabel.setText(FRENCH_DATE_FORMAT.format(new Date()) + " " + 
                new SimpleDateFormat("HH:mm").format(new Date()));
        });
        timer.start();
    }
}