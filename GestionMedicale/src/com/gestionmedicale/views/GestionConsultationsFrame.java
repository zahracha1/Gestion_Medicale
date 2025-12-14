package com.gestionmedicale.views;

import com.gestionmedicale.models.Consultation;
import com.gestionmedicale.models.Medicament;
import com.gestionmedicale.models.Patient;
import com.gestionmedicale.models.Utilisateur;
import com.gestionmedicale.services.ConsultationService;
import com.gestionmedicale.services.AuthService;
import com.gestionmedicale.exceptions.PatientNotFoundException;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;

public class GestionConsultationsFrame extends JFrame {
    private Utilisateur medecin;
    private ConsultationService consultationService;
    private AuthService authService;

    // Composants
    private JTable consultationsTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JComboBox<String> filterCombo;
    private JSpinner yearSpinner;
    
    // Composants des statistiques
    private JLabel totalValueLabel;
    private JLabel todayValueLabel;
    private JLabel revenuValueLabel;
    private JLabel avgValueLabel;
    private JPanel totalCard;
    private JPanel todayCard;
    private JPanel revenuCard;
    private JPanel avgCard;
    
    // Couleurs des cartes
    private Color totalColor = new Color(52, 152, 219);    // Bleu
    private Color todayColor = new Color(46, 204, 113);    // Vert
    private Color revenuColor = new Color(241, 196, 15);   // Jaune
    private Color avgColor = new Color(155, 89, 182);      // Violet
    
    // Formats de date
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("dd/MM/yyyy HH:mm");
    private static final SimpleDateFormat DATE_ONLY_FORMAT = new SimpleDateFormat("dd/MM/yyyy");

    public GestionConsultationsFrame(Utilisateur medecin) {
        this.medecin = medecin;
        this.consultationService = new ConsultationService();
        this.authService = new AuthService();

        initializeUI();
        loadConsultations();
        updateStatistics();
    }

    @Override
    public void setVisible(boolean visible) {
        super.setVisible(visible);
        
        if (visible) {
            SwingUtilities.invokeLater(() -> {
                resetAllColors();
                loadConsultations();
                updateStatistics();
                revalidate();
                repaint();
            });
        }
    }

    private void initializeUI() {
        setTitle("Gestion des Consultations");
        setSize(1400, 850);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // ========== EN-TÊTE ==========
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(70, 130, 180));
        headerPanel.setPreferredSize(new Dimension(1400, 70));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));

        JLabel titleLabel = new JLabel("🏥 GESTION DES CONSULTATIONS");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);

        JButton backBtn = new JButton("← Retour");
        backBtn.setFont(new Font("Arial", Font.BOLD, 12));
        backBtn.setBackground(Color.WHITE);
        backBtn.setForeground(new Color(70, 130, 180));
        backBtn.setFocusPainted(false);
        backBtn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(70, 130, 180), 1),
            BorderFactory.createEmptyBorder(8, 20, 8, 20)
        ));
        backBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backBtn.addActionListener(e -> {
            new DashboardMedecinFrame(medecin).setVisible(true);
            dispose();
        });

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(backBtn, BorderLayout.EAST);

  
        JPanel mainPanel = new JPanel(new BorderLayout(0, 10));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));


        JPanel statsPanel = createStatsPanel();
        mainPanel.add(statsPanel, BorderLayout.NORTH);

        JPanel searchFilterPanel = new JPanel(new GridBagLayout());
        searchFilterPanel.setBackground(Color.WHITE);
        searchFilterPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        // Recherche
        gbc.gridx = 0; gbc.gridy = 0;
        searchFilterPanel.add(new JLabel("Rechercher:"), gbc);
        
        gbc.gridx = 1; gbc.weightx = 1.0;
        searchField = new JTextField();
        searchField.setFont(new Font("Arial", Font.PLAIN, 14));
        searchField.setToolTipText("Rechercher par patient, motif, description...");
        searchFilterPanel.add(searchField, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        JButton searchBtn = createIconButton("🔍 Rechercher", new Color(70, 130, 180));
        searchBtn.addActionListener(e -> {
            searchConsultations();
            updateStatistics();
        });
        searchFilterPanel.add(searchBtn, gbc);

        // Filtres
        gbc.gridx = 0; gbc.gridy = 1;
        searchFilterPanel.add(new JLabel("Filtrer par:"), gbc);
        
        gbc.gridx = 1; gbc.weightx = 1.0;
        filterCombo = new JComboBox<>(new String[]{
            "Toutes", "Aujourd'hui", "Ce mois", "Cette année", 
            "Avec ordonnance", "Sans ordonnance", "Par année"
        });
        filterCombo.setFont(new Font("Arial", Font.PLAIN, 14));
        filterCombo.addActionListener(e -> {
            applyFilter();
            updateStatistics();
        });
        searchFilterPanel.add(filterCombo, gbc);

        // Sélecteur d'année
        gbc.gridx = 2; gbc.weightx = 0;
        SpinnerNumberModel yearModel = new SpinnerNumberModel(
            2024, 2020, 2030, 1);
        yearSpinner = new JSpinner(yearModel);
        yearSpinner.setPreferredSize(new Dimension(80, 30));
        yearSpinner.setVisible(false);
        searchFilterPanel.add(yearSpinner, gbc);

        // Boutons
        gbc.gridx = 3; gbc.weightx = 0;
        JButton filterBtn = createIconButton("📊 Filtrer année", new Color(23, 162, 184));
        filterBtn.addActionListener(e -> {
            if (filterCombo.getSelectedItem().equals("Par année")) {
                int year = (int) yearSpinner.getValue();
                filterByYear(year);
                updateStatistics();
            }
        });
        filterBtn.setVisible(false);
        searchFilterPanel.add(filterBtn, gbc);

        gbc.gridx = 4; gbc.weightx = 0;
        JButton clearBtn = createIconButton("🔄 Effacer", new Color(108, 117, 125));
        clearBtn.addActionListener(e -> {
            searchField.setText("");
            filterCombo.setSelectedIndex(0);
            yearSpinner.setVisible(false);
            filterBtn.setVisible(false);
            loadConsultations();
            updateStatistics();
        });
        searchFilterPanel.add(clearBtn, gbc);

        // Écouteur pour afficher/masquer le sélecteur d'année
        filterCombo.addActionListener(e -> {
            boolean showYear = filterCombo.getSelectedItem().equals("Par année");
            yearSpinner.setVisible(showYear);
            filterBtn.setVisible(showYear);
        });

        mainPanel.add(searchFilterPanel, BorderLayout.CENTER);

    
        String[] columns = {
            "ID", "Patient", "Date", "Motif", 
            "Description", "Frais (DT)", "Ordonnance", "Actions"
        };
        
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 7;
            }
            
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0) return Integer.class;
                if (columnIndex == 5) return Double.class;
                return String.class;
            }
        };

        consultationsTable = new JTable(tableModel);
        consultationsTable.setFont(new Font("Arial", Font.PLAIN, 12));
        consultationsTable.setRowHeight(45);
        consultationsTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        consultationsTable.getTableHeader().setBackground(new Color(240, 245, 250));
        consultationsTable.getTableHeader().setForeground(new Color(51, 51, 51));
        consultationsTable.setShowGrid(true);
        consultationsTable.setGridColor(new Color(230, 230, 230));
        
        javax.swing.table.DefaultTableCellRenderer centerRenderer = new javax.swing.table.DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < consultationsTable.getColumnCount(); i++) {
            if (i != 1 && i != 4) {
                consultationsTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
            }
        }
        
        consultationsTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        consultationsTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        consultationsTable.getColumnModel().getColumn(2).setPreferredWidth(150);
        consultationsTable.getColumnModel().getColumn(3).setPreferredWidth(120);
        consultationsTable.getColumnModel().getColumn(4).setPreferredWidth(200);
        consultationsTable.getColumnModel().getColumn(5).setPreferredWidth(100);
        consultationsTable.getColumnModel().getColumn(6).setPreferredWidth(100);
        consultationsTable.getColumnModel().getColumn(7).setPreferredWidth(250);

        // Colonne Actions
        consultationsTable.getColumnModel().getColumn(7).setCellRenderer(new TableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, 
                                                           int row, int column) {
                
                int consultationId = (int) tableModel.getValueAt(row, 0);
                String ordonnanceStatus = (String) tableModel.getValueAt(row, 6);
                
                JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
                buttonPanel.setBackground(isSelected ? new Color(240, 248, 255) : Color.WHITE);

                // Bouton Voir Détails
                JButton viewBtn = createActionButton("👁️", new Color(52, 152, 219), "Voir détails");
                viewBtn.addActionListener(e -> SwingUtilities.invokeLater(() -> viewConsultation(consultationId)));
                buttonPanel.add(viewBtn);

                // Bouton Modifier
                JButton editBtn = createActionButton("✏️", new Color(255, 193, 7), "Modifier");
                editBtn.addActionListener(e -> SwingUtilities.invokeLater(() -> editConsultation(consultationId)));
                buttonPanel.add(editBtn);

                // Bouton Ordonnance
                if ("✅".equals(ordonnanceStatus)) {
                    JButton ordonnanceBtn = createActionButton("📄", new Color(40, 167, 69), "Voir ordonnance complète");
                    ordonnanceBtn.addActionListener(e -> {
                        // CORRECTION ICI : Appel direct sans SwingUtilities.invokeLater
                        showOrdonnanceComplete(consultationId);
                    });
                    buttonPanel.add(ordonnanceBtn);
                } else {
                    JButton ordonnanceBtn = createActionButton("📝", new Color(108, 117, 125), "Créer ordonnance");
                    ordonnanceBtn.addActionListener(e -> addOrdonnance(consultationId));
                    buttonPanel.add(ordonnanceBtn);
                }

                // Bouton Supprimer
                JButton deleteBtn = createActionButton("🗑️", new Color(220, 53, 69), "Supprimer");
                deleteBtn.addActionListener(e -> deleteConsultation(consultationId));
                buttonPanel.add(deleteBtn);

                return buttonPanel;
            }
        });

        consultationsTable.getColumnModel().getColumn(7).setCellEditor(new DefaultCellEditor(new JTextField()) {
            @Override
            public Component getTableCellEditorComponent(JTable table, Object value,
                                                         boolean isSelected, int row, int column) {
                return (Component) consultationsTable.getColumnModel().getColumn(column).getCellRenderer()
                        .getTableCellRendererComponent(table, value, isSelected, true, row, column);
            }

            @Override
            public Object getCellEditorValue() {
                return "";
            }
        });

        JScrollPane scrollPane = new JScrollPane(consultationsTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220), 1));
        scrollPane.getViewport().setBackground(Color.WHITE);

        // ========== PANEL BOUTONS D'ACTION ==========
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15));
        actionPanel.setBackground(Color.WHITE);
        actionPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        JButton addBtn = createLargeButton("➕ Nouvelle Consultation", new Color(40, 167, 69), new Dimension(200, 45));
        JButton refreshBtn = createLargeButton("🔄 Actualiser", new Color(108, 117, 125), new Dimension(150, 45));
        JButton statsBtn = createLargeButton("📊 Statistiques détaillées", new Color(23, 162, 184), new Dimension(220, 45));
        // SUPPRIMÉ: Le bouton "Gestion médicaments" en violet
        
        addBtn.addActionListener(e -> addNewConsultation());
        refreshBtn.addActionListener(e -> {
            loadConsultations();
            updateStatistics();
        });
        statsBtn.addActionListener(e -> showStatistics());
        // SUPPRIMÉ: L'action listener du bouton "Gestion médicaments"

        actionPanel.add(addBtn);
        actionPanel.add(refreshBtn);
        actionPanel.add(statsBtn);
        // SUPPRIMÉ: actionPanel.add(medicamentsBtn);

        // ========== AJOUT DES COMPOSANTS ==========
        JPanel contentPanel = new JPanel(new BorderLayout(0, 15));
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(0, 25, 25, 25));
        
        contentPanel.add(mainPanel, BorderLayout.NORTH);
        contentPanel.add(scrollPane, BorderLayout.CENTER);
        contentPanel.add(actionPanel, BorderLayout.SOUTH);

        add(headerPanel, BorderLayout.NORTH);
        add(contentPanel, BorderLayout.CENTER);
    }

    private JPanel createStatsPanel() {
        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 15, 0));
        statsPanel.setBackground(Color.WHITE);
        statsPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));

        totalCard = createStatCard("Total Consultations", "0", totalColor, "📋");
        todayCard = createStatCard("Aujourd'hui", "0", todayColor, "📅");
        revenuCard = createStatCard("Revenus totaux", "0 DT", revenuColor, "💰");
        avgCard = createStatCard("Moyenne/consult", "0 DT", avgColor, "📊");

        statsPanel.add(totalCard);
        statsPanel.add(todayCard);
        statsPanel.add(revenuCard);
        statsPanel.add(avgCard);

        return statsPanel;
    }

    private JPanel createStatCard(String title, String initialValue, Color color, String icon) {
        JPanel card = new JPanel(new BorderLayout(10, 5));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(color.brighter(), 1),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        card.setPreferredSize(new Dimension(200, 100));

        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));
        iconLabel.setHorizontalAlignment(SwingConstants.CENTER);
        iconLabel.setPreferredSize(new Dimension(50, 50));

        JPanel contentPanel = new JPanel(new BorderLayout(0, 5));
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setOpaque(false);

        JLabel valueLabel = new JLabel(initialValue);
        valueLabel.setFont(new Font("Arial", Font.BOLD, title.contains("Revenus") ? 20 : 28));
        valueLabel.setForeground(color);
        valueLabel.setHorizontalAlignment(SwingConstants.LEFT);
        
        switch (title) {
            case "Total Consultations":
                totalValueLabel = valueLabel;
                break;
            case "Aujourd'hui":
                todayValueLabel = valueLabel;
                break;
            case "Revenus totaux":
                revenuValueLabel = valueLabel;
                break;
            case "Moyenne/consult":
                avgValueLabel = valueLabel;
                break;
        }

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        titleLabel.setForeground(new Color(100, 100, 100));
        titleLabel.setHorizontalAlignment(SwingConstants.LEFT);

        contentPanel.add(valueLabel, BorderLayout.CENTER);
        contentPanel.add(titleLabel, BorderLayout.SOUTH);

        card.add(iconLabel, BorderLayout.WEST);
        card.add(contentPanel, BorderLayout.CENTER);

        final Color baseColor = color;
        
        card.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(baseColor.darker(), 2),
                    BorderFactory.createEmptyBorder(14, 14, 14, 14)
                ));
                card.setCursor(new Cursor(Cursor.HAND_CURSOR));
            }
            
            public void mouseExited(java.awt.event.MouseEvent evt) {
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(baseColor.brighter(), 1),
                    BorderFactory.createEmptyBorder(15, 15, 15, 15)
                ));
            }
            
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                switch (title) {
                    case "Total Consultations":
                        filterCombo.setSelectedItem("Toutes");
                        break;
                    case "Aujourd'hui":
                        filterCombo.setSelectedItem("Aujourd'hui");
                        break;
                    case "Revenus totaux":
                        // Ne rien faire pour les cartes de revenus
                        break;
                }
                updateStatistics();
            }
        });

        return card;
    }

    private void resetAllColors() {
        SwingUtilities.invokeLater(() -> {
            if (totalValueLabel != null) totalValueLabel.setForeground(totalColor);
            if (todayValueLabel != null) todayValueLabel.setForeground(todayColor);
            if (revenuValueLabel != null) revenuValueLabel.setForeground(revenuColor);
            if (avgValueLabel != null) avgValueLabel.setForeground(avgColor);
            
            resetCardBorder(totalCard, totalColor);
            resetCardBorder(todayCard, todayColor);
            resetCardBorder(revenuCard, revenuColor);
            resetCardBorder(avgCard, avgColor);
        });
    }

    private void resetCardBorder(JPanel card, Color color) {
        if (card != null && color != null) {
            card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color.brighter(), 1),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
            ));
        }
    }

    private void updateStatistics() {
        SwingUtilities.invokeLater(() -> {
            List<Consultation> currentList = getCurrentConsultationsList();
            
            int total = currentList.size();
            int aujourdhui = (int) currentList.stream()
                .filter(cons -> isToday(cons.getDateConsultation()))
                .count();
            double revenus = currentList.stream()
                .mapToDouble(Consultation::getFrais)
                .sum();
            double moyenne = total > 0 ? revenus / total : 0;
            
            updateLabelValue(totalValueLabel, String.valueOf(total));
            updateLabelValue(todayValueLabel, String.valueOf(aujourdhui));
            updateLabelValue(revenuValueLabel, String.format("%.2f DT", revenus));
            updateLabelValue(avgValueLabel, String.format("%.2f DT", moyenne));
            
            resetAllColors();
        });
    }

    private void updateLabelValue(JLabel label, String newValue) {
        if (label != null) {
            label.setText(newValue);
        }
    }

    private List<Consultation> getCurrentConsultationsList() {
        String filter = (String) filterCombo.getSelectedItem();
        String searchText = searchField.getText().trim();
        
        List<Consultation> allConsultations = consultationService.getAllConsultations();
        
        if (!searchText.isEmpty()) {
            allConsultations = allConsultations.stream()
                .filter(cons -> matchesSearch(cons, searchText.toLowerCase()))
                .toList();
        }
        
        switch (filter) {
            case "Aujourd'hui":
                return allConsultations.stream()
                    .filter(cons -> isToday(cons.getDateConsultation()))
                    .toList();
            case "Ce mois":
                return allConsultations.stream()
                    .filter(cons -> isThisMonth(cons.getDateConsultation()))
                    .toList();
            case "Cette année":
                return allConsultations.stream()
                    .filter(cons -> isThisYear(cons.getDateConsultation()))
                    .toList();
            case "Avec ordonnance":
                return allConsultations.stream()
                    .filter(Consultation::hasOrdonnance)
                    .toList();
            case "Sans ordonnance":
                return allConsultations.stream()
                    .filter(cons -> !cons.hasOrdonnance())
                    .toList();
            default:
                return allConsultations;
        }
    }

    private boolean isToday(Date date) {
        if (date == null) return false;
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
        return sdf.format(date).equals(sdf.format(new Date()));
    }

    private boolean isThisMonth(Date date) {
        if (date == null) return false;
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMM");
        return sdf.format(date).equals(sdf.format(new Date()));
    }

    private boolean isThisYear(Date date) {
        if (date == null) return false;
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy");
        return sdf.format(date).equals(sdf.format(new Date()));
    }

    private boolean matchesSearch(Consultation cons, String keyword) {
        if (cons.getPatient() != null) {
            String patientName = cons.getPatient().getNomComplet().toLowerCase();
            if (patientName.contains(keyword)) return true;
        }
        
        String motif = cons.getMotif().toLowerCase();
        String description = cons.getDescription().toLowerCase();
        
        return motif.contains(keyword) || description.contains(keyword);
    }

    private JButton createIconButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setBackground(color);
        button.setForeground(Color.BLACK);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(color.darker(), 1),
            BorderFactory.createEmptyBorder(8, 15, 8, 15)
        ));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(color.darker());
            }
            
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(color);
            }
        });
        
        return button;
    }

    private JButton createLargeButton(String text, Color color, Dimension size) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setBackground(color);
        button.setForeground(Color.BLACK);
        button.setFocusPainted(false);
        button.setPreferredSize(size);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(color.darker(), 1),
            BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(color.darker());
                button.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(color.darker().darker(), 1),
                    BorderFactory.createEmptyBorder(10, 20, 10, 20)
                ));
            }
            
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(color);
                button.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(color.darker(), 1),
                    BorderFactory.createEmptyBorder(10, 20, 10, 20)
                ));
            }
        });
        
        return button;
    }

    private JButton createActionButton(String icon, Color color, String tooltip) {
        JButton button = new JButton(icon);
        button.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
        button.setBackground(color);
        button.setForeground(Color.BLACK);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(color.darker(), 1),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setToolTipText(tooltip);
        
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(color.darker());
            }
            
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(color);
            }
        });
        
        return button;
    }

    private void loadConsultations() {
        tableModel.setRowCount(0);
        List<Consultation> consultations = getCurrentConsultationsList();
        
        for (Consultation cons : consultations) {
            addConsultationToTable(cons);
        }
        
        updateStatistics();
        
        SwingUtilities.invokeLater(() -> {
            resetAllColors();
            revalidate();
            repaint();
        });
    }

    private void addConsultationToTable(Consultation cons) {
        String dateStr = cons.getDateConsultation() != null ? DATE_FORMAT.format(cons.getDateConsultation()) : "";
        String patientName = cons.getPatient() != null ? cons.getPatient().getNomComplet() : "N/A";
        String ordonnanceStatus = cons.hasOrdonnance() ? "✅" : "❌";
        
        Object[] row = {
            cons.getId(),
            patientName,
            dateStr,
            cons.getMotif(),
            cons.getDescription(),
            String.format("%.2f", cons.getFrais()),
            ordonnanceStatus,
            "Actions"
        };
        tableModel.addRow(row);
    }

    private void searchConsultations() {
        String keyword = searchField.getText().trim().toLowerCase();
        if (keyword.isEmpty()) {
            loadConsultations();
            return;
        }

        tableModel.setRowCount(0);
        List<Consultation> allConsultations = consultationService.getAllConsultations();
        
        for (Consultation cons : allConsultations) {
            if (matchesSearch(cons, keyword)) {
                addConsultationToTable(cons);
            }
        }
    }

    private void applyFilter() {
        String filter = (String) filterCombo.getSelectedItem();
        tableModel.setRowCount(0);
        
        List<Consultation> filteredList;
        
        switch (filter) {
            case "Aujourd'hui":
                filteredList = consultationService.getAllConsultations().stream()
                    .filter(cons -> isToday(cons.getDateConsultation()))
                    .toList();
                break;
            case "Ce mois":
                filteredList = consultationService.getAllConsultations().stream()
                    .filter(cons -> isThisMonth(cons.getDateConsultation()))
                    .toList();
                break;
            case "Cette année":
                filteredList = consultationService.getAllConsultations().stream()
                    .filter(cons -> isThisYear(cons.getDateConsultation()))
                    .toList();
                break;
            case "Avec ordonnance":
                filteredList = consultationService.getAllConsultations().stream()
                    .filter(Consultation::hasOrdonnance)
                    .toList();
                break;
            case "Sans ordonnance":
                filteredList = consultationService.getAllConsultations().stream()
                    .filter(cons -> !cons.hasOrdonnance())
                    .toList();
                break;
            default:
                filteredList = consultationService.getAllConsultations();
                break;
        }
        
        for (Consultation cons : filteredList) {
            addConsultationToTable(cons);
        }
    }

    private void filterByYear(int year) {
        tableModel.setRowCount(0);
        List<Consultation> consultations = consultationService.getConsultationsByYear(year);
        
        for (Consultation cons : consultations) {
            addConsultationToTable(cons);
        }
    }

    private void addNewConsultation() {
        JDialog dialog = new JDialog(this, "Nouvelle Consultation", true);
        dialog.setSize(500, 600);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        dialog.setResizable(false);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new GridBagLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        mainPanel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 8, 8, 8);

        // CIN du patient
        gbc.gridx = 0; gbc.gridy = 0;
        mainPanel.add(new JLabel("CIN Patient *:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        JTextField cinField = new JTextField(20);
        mainPanel.add(cinField, gbc);

        // Date de consultation
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1;
        mainPanel.add(new JLabel("Date consultation *:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        JTextField dateField = new JTextField(20);
        dateField.setText(DATE_FORMAT.format(new Date()));
        mainPanel.add(dateField, gbc);

        // Motif
        gbc.gridx = 0; gbc.gridy = 2;
        mainPanel.add(new JLabel("Motif *:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        JTextField motifField = new JTextField(20);
        mainPanel.add(motifField, gbc);

        // Description
        gbc.gridx = 0; gbc.gridy = 3;
        mainPanel.add(new JLabel("Description:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        JTextArea descriptionArea = new JTextArea(4, 20);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(descriptionArea);
        mainPanel.add(scrollPane, gbc);

        // Frais
        gbc.gridx = 0; gbc.gridy = 4;
        mainPanel.add(new JLabel("Frais (DHS) *:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        JTextField fraisField = new JTextField(20);
        fraisField.setText("200.00");
        mainPanel.add(fraisField, gbc);

        // Ordonnance
        gbc.gridx = 0; gbc.gridy = 5;
        mainPanel.add(new JLabel("Ordonnance:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        JTextArea ordonnanceArea = new JTextArea(3, 20);
        ordonnanceArea.setLineWrap(true);
        ordonnanceArea.setWrapStyleWord(true);
        JScrollPane ordonnanceScroll = new JScrollPane(ordonnanceArea);
        mainPanel.add(ordonnanceScroll, gbc);

        // Boutons
        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 3;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weighty = 1.0;
        mainPanel.add(Box.createVerticalStrut(20), gbc);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weighty = 0.0;

        gbc.gridx = 0; gbc.gridy = 7; gbc.gridwidth = 3;
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 15));
        buttonPanel.setBackground(Color.WHITE);
        
        JButton annulerBtn = new JButton("Annuler");
        annulerBtn.setPreferredSize(new Dimension(120, 35));
        annulerBtn.setFont(new Font("Arial", Font.BOLD, 12));
        annulerBtn.addActionListener(e -> dialog.dispose());
        
        JButton validerBtn = new JButton("Enregistrer");
        validerBtn.setPreferredSize(new Dimension(120, 35));
        validerBtn.setFont(new Font("Arial", Font.BOLD, 12));
        validerBtn.setBackground(new Color(40, 167, 69));
        validerBtn.setForeground(Color.black);
        validerBtn.addActionListener(e -> {
            if (validerConsultationForm(cinField, dateField, motifField, 
                                       descriptionArea, fraisField, ordonnanceArea)) {
                dialog.dispose();
                loadConsultations();
                updateStatistics();
            }
        });
        
        buttonPanel.add(annulerBtn);
        buttonPanel.add(validerBtn);
        
        gbc.anchor = GridBagConstraints.CENTER;
        mainPanel.add(buttonPanel, gbc);

        dialog.add(mainPanel, BorderLayout.CENTER);
        dialog.getRootPane().setDefaultButton(validerBtn);
        dialog.setVisible(true);
    }

    private boolean validerConsultationForm(JTextField cinField, JTextField dateField, 
                                           JTextField motifField, JTextArea descriptionArea,
                                           JTextField fraisField, JTextArea ordonnanceArea) {
        String cin = cinField.getText().trim();
        if (cin.isEmpty()) {
            showMessage("Le CIN du patient est obligatoire", "Champ manquant", JOptionPane.WARNING_MESSAGE);
            cinField.requestFocus();
            return false;
        }

        Patient patient;
        try {
            patient = authService.findPatientByCinOrThrow(cin);
        } catch (PatientNotFoundException e) {
            showMessage("Aucun patient trouvé avec le CIN: " + cin, "Patient introuvable", JOptionPane.ERROR_MESSAGE);
            cinField.requestFocus();
            return false;
        }

        String dateText = dateField.getText().trim();
        if (dateText.isEmpty()) {
            showMessage("La date de consultation est obligatoire", "Champ manquant", JOptionPane.WARNING_MESSAGE);
            dateField.requestFocus();
            return false;
        }

        Date dateConsultation;
        try {
            dateConsultation = DATE_FORMAT.parse(dateText);
        } catch (Exception e) {
            showMessage("Format de date invalide. Utilisez JJ/MM/AAAA HH:mm", 
                       "Format invalide", JOptionPane.ERROR_MESSAGE);
            dateField.requestFocus();
            return false;
        }

        String motif = motifField.getText().trim();
        if (motif.isEmpty()) {
            showMessage("Le motif est obligatoire", "Champ manquant", JOptionPane.WARNING_MESSAGE);
            motifField.requestFocus();
            return false;
        }

        String fraisText = fraisField.getText().trim();
        if (fraisText.isEmpty()) {
            showMessage("Les frais sont obligatoires", "Champ manquant", JOptionPane.WARNING_MESSAGE);
            fraisField.requestFocus();
            return false;
        }

        double frais;
        try {
            frais = Double.parseDouble(fraisText);
            if (frais < 0) {
                showMessage("Les frais doivent être positifs", "Valeur invalide", JOptionPane.ERROR_MESSAGE);
                fraisField.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            showMessage("Valeur numérique invalide pour les frais", "Format invalide", JOptionPane.ERROR_MESSAGE);
            fraisField.requestFocus();
            return false;
        }

        try {
            Consultation consultation = new Consultation(
                patient.getId(),
                dateConsultation,
                motif,
                descriptionArea.getText(),
                frais,
                ordonnanceArea.getText()
            );

            boolean success = consultationService.creerConsultation(consultation);
            if (success) {
                showMessage("Consultation créée avec succès!", "Succès", JOptionPane.INFORMATION_MESSAGE);
                return true;
            } else {
                showMessage("Erreur lors de la création", "Erreur", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        } catch (Exception e) {
            showMessage("Erreur: " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private void viewConsultation(int consultationId) {
        Optional<Consultation> consOpt = consultationService.getConsultationById(consultationId);
        if (consOpt.isEmpty()) {
            showMessage("Consultation non trouvée", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Consultation consultation = consOpt.get();
        
        JDialog dialog = new JDialog(this, "Détails de la Consultation", true);
        dialog.setSize(600, 700);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(Color.WHITE);

        // En-tête
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        headerPanel.setBackground(new Color(240, 248, 255));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JLabel titleLabel = new JLabel("📋 DÉTAILS DE LA CONSULTATION");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setForeground(new Color(70, 130, 180));
        headerPanel.add(titleLabel);
        
        // Contenu
        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setBackground(Color.WHITE);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(8, 8, 8, 8);
        
        // Informations patient
        addInfoRow(contentPanel, gbc, 0, "Patient:", consultation.getPatient().getNomComplet());
        
        addInfoRow(contentPanel, gbc, 2, "ID:", String.valueOf(consultation.getPatient().getId()));
        
        // Informations consultation
        addInfoRow(contentPanel, gbc, 2, "Date:", DATE_FORMAT.format(consultation.getDateConsultation()));
        addInfoRow(contentPanel, gbc, 3, "Motif:", consultation.getMotif());
        addInfoRow(contentPanel, gbc, 4, "Frais:", String.format("%.2f DHS", consultation.getFrais()));
        
        // Description
        gbc.gridx = 0; gbc.gridy = 5;
        contentPanel.add(new JLabel("Description:"), gbc);
        
        gbc.gridx = 1; gbc.gridwidth = 2; gbc.fill = GridBagConstraints.BOTH; gbc.weightx = 1.0;
        JTextArea descArea = new JTextArea(consultation.getDescription(), 4, 30);
        descArea.setEditable(false);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setBackground(new Color(250, 250, 250));
        JScrollPane descScroll = new JScrollPane(descArea);
        contentPanel.add(descScroll, gbc);
        
        // Ordonnance
        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 1; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        contentPanel.add(new JLabel("Ordonnance:"), gbc);
        
        gbc.gridx = 1; gbc.gridwidth = 2; gbc.fill = GridBagConstraints.BOTH; gbc.weightx = 1.0;
        JTextArea ordonnanceArea = new JTextArea(consultation.getOrdonnance(), 4, 30);
        ordonnanceArea.setEditable(false);
        ordonnanceArea.setLineWrap(true);
        ordonnanceArea.setWrapStyleWord(true);
        ordonnanceArea.setBackground(new Color(250, 250, 250));
        JScrollPane ordScroll = new JScrollPane(ordonnanceArea);
        contentPanel.add(ordScroll, gbc);
        
        // Boutons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setBackground(Color.WHITE);
        
        JButton closeBtn = new JButton("Fermer");
        closeBtn.setPreferredSize(new Dimension(120, 35));
        closeBtn.addActionListener(e -> dialog.dispose());
        
        JButton printBtn = new JButton("📄 Imprimer");
        printBtn.setPreferredSize(new Dimension(120, 35));
        printBtn.setBackground(new Color(52, 152, 219));
        printBtn.setForeground(Color.WHITE);
        printBtn.addActionListener(e -> {
            showMessage("Fonctionnalité d'impression à implémenter", "Information", JOptionPane.INFORMATION_MESSAGE);
        });
        
        buttonPanel.add(printBtn);
        buttonPanel.add(closeBtn);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        dialog.add(mainPanel);
        dialog.setVisible(true);
    }

    private void addInfoRow(JPanel panel, GridBagConstraints gbc, int row, String label, String value) {
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1; gbc.fill = GridBagConstraints.NONE;
        panel.add(new JLabel(label), gbc);
        
        gbc.gridx = 1; gbc.gridwidth = 2; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        panel.add(valueLabel, gbc);
    }

    private void editConsultation(int consultationId) {
        Optional<Consultation> consOpt = consultationService.getConsultationById(consultationId);
        if (consOpt.isEmpty()) {
            showMessage("Consultation non trouvée", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Consultation consultation = consOpt.get();
        
        JDialog dialog = new JDialog(this, "Modifier Consultation", true);
        dialog.setSize(500, 600);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new GridBagLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        mainPanel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 8, 8, 8);

        // Patient (lecture seule)
        gbc.gridx = 0; gbc.gridy = 0;
        mainPanel.add(new JLabel("Patient:"), gbc);
        gbc.gridx = 2; gbc.gridwidth = 1;
        JTextField patientField = new JTextField(consultation.getPatient().getNomComplet());
        patientField.setEditable(false);
        mainPanel.add(patientField, gbc);

        // Date de consultation
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1;
        mainPanel.add(new JLabel("Date *:"), gbc);
        gbc.gridx = 2; gbc.gridwidth = 1;
        JTextField dateField = new JTextField(DATE_FORMAT.format(consultation.getDateConsultation()));
        mainPanel.add(dateField, gbc);

        // Type de maladie
        gbc.gridx = 0; gbc.gridy = 2;
        mainPanel.add(new JLabel("Motif *:"), gbc);
        gbc.gridx = 2; gbc.gridwidth = 1;
        JTextField motifField = new JTextField(consultation.getMotif());
        mainPanel.add(motifField, gbc);

        // Description
        gbc.gridx = 0; gbc.gridy = 3;
        mainPanel.add(new JLabel("Description:"), gbc);
        gbc.gridx = 2; gbc.gridwidth = 1;
        JTextArea descriptionArea = new JTextArea(consultation.getDescription(), 4, 20);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(descriptionArea);
        mainPanel.add(scrollPane, gbc);

        // Frais
        gbc.gridx = 0; gbc.gridy = 4;
        mainPanel.add(new JLabel("Frais (DHS) *:"), gbc);
        gbc.gridx = 2; gbc.gridwidth = 1;
        JTextField fraisField = new JTextField(String.valueOf(consultation.getFrais()));
        mainPanel.add(fraisField, gbc);

        // Ordonnance
        gbc.gridx = 0; gbc.gridy = 5;
        mainPanel.add(new JLabel("Ordonnance:"), gbc);
        gbc.gridx = 2; gbc.gridwidth = 1;
        JTextArea ordonnanceArea = new JTextArea(consultation.getOrdonnance(), 3, 20);
        ordonnanceArea.setLineWrap(true);
        ordonnanceArea.setWrapStyleWord(true);
        JScrollPane ordonnanceScroll = new JScrollPane(ordonnanceArea);
        mainPanel.add(ordonnanceScroll, gbc);

        // Boutons
        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 3;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weighty = 1.0;
        mainPanel.add(Box.createVerticalStrut(20), gbc);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weighty = 0.0;

        gbc.gridx = 0; gbc.gridy = 7; gbc.gridwidth = 3;
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 15));
        buttonPanel.setBackground(Color.WHITE);
        
        JButton annulerBtn = new JButton("Annuler");
        annulerBtn.setPreferredSize(new Dimension(120, 35));
        annulerBtn.setFont(new Font("Arial", Font.BOLD, 12));
        annulerBtn.addActionListener(e -> dialog.dispose());
        
        JButton validerBtn = new JButton("Enregistrer");
        validerBtn.setPreferredSize(new Dimension(120, 35));
        validerBtn.setFont(new Font("Arial", Font.BOLD, 12));
        validerBtn.setBackground(new Color(40, 167, 69));
        validerBtn.setForeground(Color.WHITE);
        validerBtn.addActionListener(e -> {
            if (validerModification(consultation, dateField, motifField, 
                                  descriptionArea, fraisField, ordonnanceArea)) {
                dialog.dispose();
                loadConsultations();
                updateStatistics();
            }
        });
        
        buttonPanel.add(annulerBtn);
        buttonPanel.add(validerBtn);
        
        gbc.anchor = GridBagConstraints.CENTER;
        mainPanel.add(buttonPanel, gbc);

        dialog.add(mainPanel, BorderLayout.CENTER);
        dialog.getRootPane().setDefaultButton(validerBtn);
        dialog.setVisible(true);
    }

    private boolean validerModification(Consultation consultation, JTextField dateField, 
                                       JTextField motifField, JTextArea descriptionArea,
                                       JTextField fraisField, JTextArea ordonnanceArea) {
        String dateText = dateField.getText().trim();
        if (dateText.isEmpty()) {
            showMessage("La date est obligatoire", "Champ manquant", JOptionPane.WARNING_MESSAGE);
            dateField.requestFocus();
            return false;
        }

        try {
            Date newDate = DATE_FORMAT.parse(dateText);
            consultation.setDateConsultation(newDate);
        } catch (Exception e) {
            showMessage("Format de date invalide", "Erreur", JOptionPane.ERROR_MESSAGE);
            dateField.requestFocus();
            return false;
        }

        String motif = motifField.getText().trim();
        if (motif.isEmpty()) {
            showMessage("Le motif est obligatoire", "Champ manquant", JOptionPane.WARNING_MESSAGE);
            motifField.requestFocus();
            return false;
        }
        consultation.setMotif(motif);

        consultation.setDescription(descriptionArea.getText());

        String fraisText = fraisField.getText().trim();
        if (fraisText.isEmpty()) {
            showMessage("Les frais sont obligatoires", "Champ manquant", JOptionPane.WARNING_MESSAGE);
            fraisField.requestFocus();
            return false;
        }

        try {
            double frais = Double.parseDouble(fraisText);
            if (frais < 0) {
                showMessage("Les frais doivent être positifs", "Valeur invalide", JOptionPane.ERROR_MESSAGE);
                fraisField.requestFocus();
                return false;
            }
            consultation.setFrais(frais);
        } catch (NumberFormatException e) {
            showMessage("Valeur numérique invalide pour les frais", "Format invalide", JOptionPane.ERROR_MESSAGE);
            fraisField.requestFocus();
            return false;
        }

        consultation.setOrdonnance(ordonnanceArea.getText());

        try {
            boolean success = consultationService.updateConsultation(consultation);
            if (success) {
                showMessage("Consultation modifiée avec succès!", "Succès", JOptionPane.INFORMATION_MESSAGE);
                return true;
            } else {
                showMessage("Erreur lors de la modification", "Erreur", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        } catch (Exception e) {
            showMessage("Erreur: " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    // CORRECTION ICI : Méthode simplifiée pour afficher l'ordonnance complète
    private void showOrdonnanceComplete(int consultationId) {
        try {
            Optional<Consultation> consOpt = consultationService.getConsultationById(consultationId);
            if (consOpt.isEmpty()) {
                showMessage("Consultation non trouvée", "Erreur", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Consultation consultation = consOpt.get();
            
            // Créer le dialogue
            JDialog dialog = new JDialog(this, "📄 ORDONNANCE MÉDICALE", true);
            dialog.setSize(850, 700);
            dialog.setLocationRelativeTo(this);
            dialog.setLayout(new BorderLayout());
            
            // Panel principal
            JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
            mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            mainPanel.setBackground(Color.WHITE);
            
            // Titre
            JLabel titleLabel = new JLabel("ORDONNANCE MÉDICALE");
            titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
            titleLabel.setForeground(new Color(0, 100, 180));
            titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
            titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
            
            // Panel d'informations
            JPanel infoPanel = new JPanel(new GridLayout(0, 2, 10, 10));
            infoPanel.setBackground(Color.WHITE);
            infoPanel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));
            
            // Ajouter les informations
            addInfoRowSimple(infoPanel, "Patient:", consultation.getPatient().getNomComplet());
            addInfoRowSimple(infoPanel, "Date:", DATE_FORMAT.format(consultation.getDateConsultation()));
            addInfoRowSimple(infoPanel, "Motif:", consultation.getMotif());
            
            // Panel pour l'ordonnance
            JPanel ordonnancePanel = new JPanel(new BorderLayout());
            ordonnancePanel.setBackground(Color.WHITE);
            ordonnancePanel.setBorder(BorderFactory.createTitledBorder("Ordonnance"));
            
            JTextArea ordonnanceArea = new JTextArea(10, 60);
            ordonnanceArea.setText(consultation.getOrdonnance());
            ordonnanceArea.setEditable(false);
            ordonnanceArea.setLineWrap(true);
            ordonnanceArea.setWrapStyleWord(true);
            ordonnanceArea.setFont(new Font("Arial", Font.PLAIN, 14));
            ordonnanceArea.setBackground(new Color(248, 248, 248));
            
            JScrollPane scrollPane = new JScrollPane(ordonnanceArea);
            ordonnancePanel.add(scrollPane, BorderLayout.CENTER);
            
            // Panel des boutons
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
            buttonPanel.setBackground(Color.WHITE);
            
            JButton closeBtn = new JButton("Fermer");
            closeBtn.setPreferredSize(new Dimension(120, 35));
            closeBtn.addActionListener(e -> dialog.dispose());
            
            JButton printBtn = new JButton("Imprimer");
            printBtn.setPreferredSize(new Dimension(120, 35));
            printBtn.setBackground(new Color(52, 152, 219));
            printBtn.setForeground(Color.WHITE);
            printBtn.addActionListener(e -> {
                showMessage("Fonctionnalité d'impression à implémenter", "Information", JOptionPane.INFORMATION_MESSAGE);
            });
            
            buttonPanel.add(printBtn);
            buttonPanel.add(closeBtn);
            
            // Assembler le tout
            JPanel contentPanel = new JPanel(new BorderLayout(20, 20));
            contentPanel.setBackground(Color.WHITE);
            contentPanel.add(infoPanel, BorderLayout.NORTH);
            contentPanel.add(ordonnancePanel, BorderLayout.CENTER);
            
            mainPanel.add(titleLabel, BorderLayout.NORTH);
            mainPanel.add(contentPanel, BorderLayout.CENTER);
            mainPanel.add(buttonPanel, BorderLayout.SOUTH);
            
            dialog.add(mainPanel);
            
            // CORRECTION IMPORTANTE : Assurez-vous que le dialogue est modal et visible
            dialog.setModal(true);
            dialog.setVisible(true);
            
        } catch (Exception e) {
            e.printStackTrace();
            showMessage("Erreur lors de l'affichage de l'ordonnance: " + e.getMessage(), 
                       "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addInfoRowSimple(JPanel panel, String label, String value) {
        JPanel rowPanel = new JPanel(new BorderLayout());
        rowPanel.setBackground(Color.WHITE);
        
        JLabel labelComp = new JLabel(label);
        labelComp.setFont(new Font("Arial", Font.BOLD, 12));
        labelComp.setPreferredSize(new Dimension(100, 25));
        
        JLabel valueComp = new JLabel(value != null ? value : "Non spécifié");
        valueComp.setFont(new Font("Arial", Font.PLAIN, 12));
        
        rowPanel.add(labelComp, BorderLayout.WEST);
        rowPanel.add(valueComp, BorderLayout.CENTER);
        
        panel.add(rowPanel);
    }

    private void addOrdonnanceInfoRow(JPanel panel, String label, String value) {
        JPanel rowPanel = new JPanel(new BorderLayout(10, 0));
        rowPanel.setBackground(Color.WHITE);
        
        JLabel labelComp = new JLabel(label);
        labelComp.setFont(new Font("Arial", Font.BOLD, 12));
        labelComp.setPreferredSize(new Dimension(150, 25));
        
        JLabel valueComp = new JLabel(value != null ? value : "Non spécifié");
        valueComp.setFont(new Font("Arial", Font.PLAIN, 12));
        
        rowPanel.add(labelComp, BorderLayout.WEST);
        rowPanel.add(valueComp, BorderLayout.CENTER);
        
        panel.add(rowPanel);
    }

    private void addOrdonnance(int consultationId) {
        // La méthode existante pour créer une ordonnance
        Optional<Consultation> consOpt = consultationService.getConsultationById(consultationId);
        if (consOpt.isEmpty()) {
            showMessage("Consultation non trouvée", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Consultation consultation = consOpt.get();
        
        JDialog dialog = new JDialog(this, "Gestion de l'Ordonnance", true);
        dialog.setSize(900, 700);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(Color.WHITE);

        // Titre
        JLabel titleLabel = new JLabel("📝 CRÉER UNE ORDONNANCE - Consultation #" + consultationId);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        // Panneau avec onglets
        JTabbedPane tabbedPane = new JTabbedPane();
        
        // Onglet 1: Texte libre de l'ordonnance
        JPanel textePanel = new JPanel(new BorderLayout());
        textePanel.setBackground(Color.WHITE);
        
        JLabel texteLabel = new JLabel("Texte de l'ordonnance:");
        texteLabel.setFont(new Font("Arial", Font.BOLD, 12));
        texteLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        
        JTextArea ordonnanceArea = new JTextArea(15, 50);
        ordonnanceArea.setLineWrap(true);
        ordonnanceArea.setWrapStyleWord(true);
        ordonnanceArea.setFont(new Font("Arial", Font.PLAIN, 12));
        
        if (consultation.getOrdonnance() != null && !consultation.getOrdonnance().trim().isEmpty()) {
            ordonnanceArea.setText(consultation.getOrdonnance());
        } else {
            ordonnanceArea.setText("ORDONNANCE MÉDICALE\n" +
                                  "===================\n\n" +
                                  "Patient: " + consultation.getPatient().getNomComplet() + "\n" +
                                  "Date: " + DATE_FORMAT.format(consultation.getDateConsultation()) + "\n" +
                                  "Motif: " + consultation.getMotif() + "\n\n" +
                                  "MÉDICAMENTS PRESCRITS:\n" +
                                  "--------------------\n" +
                                  "\n\n" +
                                  "Instructions: \n" +
                                  "\nSignature: ___________________\n");
        }
        
        JScrollPane texteScroll = new JScrollPane(ordonnanceArea);
        texteScroll.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1));
        
        textePanel.add(texteLabel, BorderLayout.NORTH);
        textePanel.add(texteScroll, BorderLayout.CENTER);
        
        // Onglet 2: Médicaments
        JPanel medicamentsPanel = new JPanel(new BorderLayout(10, 10));
        medicamentsPanel.setBackground(Color.WHITE);
        
        // Tableau des médicaments
        String[] columns = {"Nom", "Posologie", "Quantité", "Actions"};
        DefaultTableModel medicamentsModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 3; // Seule la colonne Actions est éditable
            }
        };
        
        JTable medicamentsTable = new JTable(medicamentsModel);
        medicamentsTable.setRowHeight(35);
        
        // Charger les médicaments existants depuis la consultation
        if (consultation.getMedicaments() != null && !consultation.getMedicaments().isEmpty()) {
            for (Medicament med : consultation.getMedicaments()) {
                medicamentsModel.addRow(new Object[]{
                    med.getNom(),
                    med.getPosologie(),
                    med.getQuantite(),
                    "✏️🗑️"
                });
            }
        }
        
        JScrollPane medScroll = new JScrollPane(medicamentsTable);
        medScroll.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1));
        
        // Boutons pour les médicaments
        JPanel medButtonsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        medButtonsPanel.setBackground(Color.WHITE);
        
        JButton addMedBtn = createActionButton("➕ Ajouter", new Color(40, 167, 69), "Ajouter un médicament");
        addMedBtn.addActionListener(e -> {
            // Ouvrir dialogue pour ajouter un médicament
            JDialog medDialog = new JDialog(dialog, "Ajouter Médicament", true);
            medDialog.setSize(400, 300);
            medDialog.setLocationRelativeTo(dialog);
            medDialog.setLayout(new BorderLayout());
            
            JPanel medFormPanel = new JPanel(new GridLayout(4, 2, 10, 10));
            medFormPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            medFormPanel.setBackground(Color.WHITE);
            
            medFormPanel.add(new JLabel("Nom:"));
            JTextField medNomField = new JTextField();
            medFormPanel.add(medNomField);
            
            medFormPanel.add(new JLabel("Posologie (ex: 1 cp 3x/jour):"));
            JTextField medPosologieField = new JTextField();
            medFormPanel.add(medPosologieField);
            
            medFormPanel.add(new JLabel("Quantité (ex: 20 comprimés):"));
            JTextField medQuantiteField = new JTextField();
            medFormPanel.add(medQuantiteField);
            
            JPanel medFormButtons = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
            medFormButtons.setBackground(Color.WHITE);
            
            JButton medCancelBtn = new JButton("Annuler");
            medCancelBtn.addActionListener(ev -> medDialog.dispose());
            
            JButton medSaveBtn = new JButton("Ajouter");
            medSaveBtn.setBackground(new Color(40, 167, 69));
            medSaveBtn.setForeground(Color.WHITE);
            medSaveBtn.addActionListener(ev -> {
                String nom = medNomField.getText().trim();
                String posologie = medPosologieField.getText().trim();
                String quantite = medQuantiteField.getText().trim();
                
                if (nom.isEmpty()) {
                    showMessage("Le nom du médicament est obligatoire", "Erreur", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                medicamentsModel.addRow(new Object[]{
                    nom,
                    posologie.isEmpty() ? "1 comprimé 3 fois/jour" : posologie,
                    quantite.isEmpty() ? "20 comprimés" : quantite,
                    "✏️🗑️"
                });
                medDialog.dispose();
            });
            
            medFormButtons.add(medCancelBtn);
            medFormButtons.add(medSaveBtn);
            
            medDialog.add(medFormPanel, BorderLayout.CENTER);
            medDialog.add(medFormButtons, BorderLayout.SOUTH);
            medDialog.setVisible(true);
        });
        
        JButton removeMedBtn = createActionButton("🗑️ Supprimer", new Color(220, 53, 69), "Supprimer le médicament sélectionné");
        removeMedBtn.addActionListener(e -> {
            int selectedRow = medicamentsTable.getSelectedRow();
            if (selectedRow >= 0) {
                int confirm = JOptionPane.showConfirmDialog(dialog,
                        "Voulez-vous vraiment supprimer ce médicament?",
                        "Confirmation",
                        JOptionPane.YES_NO_OPTION);
                
                if (confirm == JOptionPane.YES_OPTION) {
                    medicamentsModel.removeRow(selectedRow);
                }
            } else {
                showMessage("Veuillez sélectionner un médicament à supprimer", "Aucune sélection", JOptionPane.WARNING_MESSAGE);
            }
        });
        
        medButtonsPanel.add(addMedBtn);
        medButtonsPanel.add(removeMedBtn);
        
        medicamentsPanel.add(new JLabel("Médicaments prescrits:"), BorderLayout.NORTH);
        medicamentsPanel.add(medScroll, BorderLayout.CENTER);
        medicamentsPanel.add(medButtonsPanel, BorderLayout.SOUTH);
        
        // Ajouter les onglets
        tabbedPane.addTab("📝 Texte", textePanel);
        tabbedPane.addTab("💊 Médicaments", medicamentsPanel);
        
        // Boutons de la fenêtre principale
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setBackground(Color.WHITE);
        
        JButton annulerBtn = new JButton("Annuler");
        annulerBtn.setPreferredSize(new Dimension(120, 35));
        annulerBtn.addActionListener(e -> dialog.dispose());
        
        JButton genererBtn = new JButton("🔄 Générer depuis médicaments");
        genererBtn.setPreferredSize(new Dimension(220, 35));
        genererBtn.addActionListener(e -> {
            // Générer le texte à partir des médicaments
            StringBuilder ordonnanceTexte = new StringBuilder();
            ordonnanceTexte.append("ORDONNANCE MÉDICALE\n");
            ordonnanceTexte.append("===================\n\n");
            ordonnanceTexte.append("Patient: ").append(consultation.getPatient().getNomComplet()).append("\n");
            ordonnanceTexte.append("Date: ").append(DATE_FORMAT.format(consultation.getDateConsultation())).append("\n");
            ordonnanceTexte.append("Motif: ").append(consultation.getMotif()).append("\n\n");
            ordonnanceTexte.append("MÉDICAMENTS PRESCRITS:\n");
            ordonnanceTexte.append("--------------------\n");
            
            if (medicamentsModel.getRowCount() == 0) {
                ordonnanceTexte.append("Aucun médicament prescrit.\n");
            } else {
                for (int i = 0; i < medicamentsModel.getRowCount(); i++) {
                    ordonnanceTexte.append(i + 1).append(". ")
                        .append(medicamentsModel.getValueAt(i, 0)).append("\n")
                        .append("   Posologie: ").append(medicamentsModel.getValueAt(i, 1)).append("\n")
                        .append("   Quantité: ").append(medicamentsModel.getValueAt(i, 2)).append("\n\n");
                }
            }
            
            ordonnanceTexte.append("Instructions: ").append(consultation.getDescription()).append("\n");
            ordonnanceTexte.append("\nSignature: ___________________\n");
            
            ordonnanceArea.setText(ordonnanceTexte.toString());
            tabbedPane.setSelectedIndex(0); // Basculer vers l'onglet texte
        });
        
        JButton validerBtn = new JButton("💾 Enregistrer");
        validerBtn.setPreferredSize(new Dimension(120, 35));
        validerBtn.setBackground(new Color(40, 167, 69));
        validerBtn.setForeground(Color.WHITE);
        validerBtn.addActionListener(e -> {
            // Sauvegarder l'ordonnance dans la consultation
            consultation.setOrdonnance(ordonnanceArea.getText());
            
            // Sauvegarder les médicaments
            List<Medicament> medicaments = new ArrayList<>();
            for (int i = 0; i < medicamentsModel.getRowCount(); i++) {
                Medicament med = new Medicament(
                    consultationId,
                    (String) medicamentsModel.getValueAt(i, 0),
                    (String) medicamentsModel.getValueAt(i, 1),
                    (String) medicamentsModel.getValueAt(i, 2)
                );
                medicaments.add(med);
            }
            consultation.setMedicaments(medicaments);
            
            // Mettre à jour la consultation dans la base de données
            if (consultationService.updateConsultation(consultation)) {
                // Si des médicaments ont été ajoutés, les sauvegarder
                if (!medicaments.isEmpty()) {
                    for (Medicament med : medicaments) {
                        consultationService.ajouterMedicament(consultationId, med);
                    }
                }
                
                showMessage("Ordonnance enregistrée avec succès!", "Succès", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
                loadConsultations();
                updateStatistics();
            } else {
                showMessage("Erreur lors de l'enregistrement", "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        buttonPanel.add(annulerBtn);
        buttonPanel.add(genererBtn);
        buttonPanel.add(validerBtn);

        mainPanel.add(titleLabel, BorderLayout.NORTH);
        mainPanel.add(tabbedPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        dialog.add(mainPanel);
        dialog.setVisible(true);
    }

    private void deleteConsultation(int consultationId) {
        Optional<Consultation> consOpt = consultationService.getConsultationById(consultationId);
        if (consOpt.isEmpty()) {
            showMessage("Consultation non trouvée", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Consultation consultation = consOpt.get();
        
        int confirm = JOptionPane.showConfirmDialog(this,
                "<html><div style='text-align: center; padding: 15px;'>"
                        + "<h3 style='margin-top: 0; color: #dc3545;'>Confirmation de suppression</h3>"
                        + "<p>Voulez-vous vraiment supprimer cette consultation:</p>"
                        + "<p style='font-size: 16px; font-weight: bold;'>"
                        + consultation.getPatient().getNomComplet() + " - " 
                        + DATE_FORMAT.format(consultation.getDateConsultation())
                        + "</p>"
                        + "<p><small>Cette action supprimera également l'ordonnance associée</small></p>"
                        + "</div></html>",
                "Confirmation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                boolean success = consultationService.supprimerConsultation(consultationId);
                if (success) {
                    showMessage("Consultation supprimée avec succès!", "Suppression réussie", 
                               JOptionPane.INFORMATION_MESSAGE);
                    loadConsultations();
                    updateStatistics();
                } else {
                    showMessage("Erreur lors de la suppression", "Erreur", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception e) {
                showMessage("Erreur lors de la suppression: " + e.getMessage(), "Erreur", 
                           JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showStatistics() {
        Map<String, Object> stats = consultationService.getStatistiques();
        Map<String, Double> revenusParMois = consultationService.getRevenusParMois();
        
        JDialog statsDialog = new JDialog(this, "📊 Statistiques détaillées", true);
        statsDialog.setSize(600, 500);
        statsDialog.setLocationRelativeTo(this);
        statsDialog.setLayout(new BorderLayout(0, 0));
        
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(52, 152, 219));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        
        JLabel titleLabel = new JLabel("Statistiques des Consultations");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel);
        
        JPanel contentPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Panel statistiques générales
        JPanel generalPanel = new JPanel(new BorderLayout());
        generalPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            "Statistiques générales"
        ));
        
        JTextArea generalArea = new JTextArea();
        generalArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        generalArea.setEditable(false);
        generalArea.setBackground(new Color(250, 250, 250));
        
        StringBuilder generalText = new StringBuilder();
        int totalConsults = consultationService.getNombreTotalConsultations();
        int cetteAnnee = consultationService.getNombreConsultationsCetteAnnee();
        double totalRevenus = consultationService.getTotalRevenus();
        
        generalText.append(String.format("Total consultations: %d\n", totalConsults));
        generalText.append(String.format("Cette année: %d\n", cetteAnnee));
        generalText.append(String.format("Revenus totaux: %.2f DT\n", totalRevenus));
        generalText.append(String.format("Moyenne/consultation: %.2f DT\n", 
            totalConsults > 0 ? totalRevenus / totalConsults : 0));
        
        generalArea.setText(generalText.toString());
        generalPanel.add(new JScrollPane(generalArea), BorderLayout.CENTER);
        
        // Panel revenus par mois
        JPanel revenusPanel = new JPanel(new BorderLayout());
        revenusPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            "Revenus par mois"
        ));
        
        JTextArea revenusArea = new JTextArea();
        revenusArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        revenusArea.setEditable(false);
        revenusArea.setBackground(new Color(250, 250, 250));
        
        StringBuilder revenusText = new StringBuilder();
        double totalAnnuel = 0;
        for (Map.Entry<String, Double> entry : revenusParMois.entrySet()) {
            revenusText.append(String.format("%-10s: %8.2f DT\n", 
                entry.getKey(), entry.getValue()));
            totalAnnuel += entry.getValue();
        }
        revenusText.append("\n").append(String.format("Total annuel: %.2f DT", totalAnnuel));
        revenusArea.setText(revenusText.toString());
        revenusPanel.add(new JScrollPane(revenusArea), BorderLayout.CENTER);
        
        contentPanel.add(generalPanel);
        contentPanel.add(revenusPanel);
        
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footerPanel.setBackground(Color.WHITE);
        footerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 15, 20));
        
        JButton closeBtn = new JButton("Fermer");
        closeBtn.setFont(new Font("Arial", Font.PLAIN, 12));
        closeBtn.addActionListener(e -> statsDialog.dispose());
        footerPanel.add(closeBtn);
        
        statsDialog.add(headerPanel, BorderLayout.NORTH);
        statsDialog.add(contentPanel, BorderLayout.CENTER);
        statsDialog.add(footerPanel, BorderLayout.SOUTH);
        statsDialog.setVisible(true);
    }

    // SUPPRIMÉ: La méthode showMedicamentsManagement
    // SUPPRIMÉ: La méthode showMedicamentsForConsultation

    private void showMessage(String message, String title, int messageType) {
        JOptionPane.showMessageDialog(this,
                "<html><div style='padding: 10px; font-family: Arial;'>" + message + "</div></html>",
                title,
                messageType);
    }
}