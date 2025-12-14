package com.gestionmedicale.views;

import com.gestionmedicale.models.RendezVous;
import com.gestionmedicale.models.Utilisateur;
import com.gestionmedicale.services.RendezVousService;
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

public class GestionRendezVousFrame extends JFrame {
    private Utilisateur medecin;
    private RendezVousService rendezVousService;
    private AuthService authService;

    // Composants
    private JTable rendezVousTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JComboBox<String> filterCombo;
    
    // Composants des statistiques
    private JLabel totalValueLabel;
    private JLabel todayValueLabel;
    private JLabel upcomingValueLabel;
    private JLabel confirmedValueLabel;
    private JPanel totalCard;
    private JPanel todayCard;
    private JPanel upcomingCard;
    private JPanel confirmedCard;
    
    // Couleurs originales des cartes
    private Color totalColor = new Color(52, 152, 219);    // Bleu
    private Color todayColor = new Color(46, 204, 113);    // Vert
    private Color upcomingColor = new Color(241, 196, 15); // Jaune
    private Color confirmedColor = new Color(155, 89, 182); // Violet
    
    // Formats de date
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("dd/MM/yyyy HH:mm");
    private static final SimpleDateFormat DATE_ONLY_FORMAT = new SimpleDateFormat("dd/MM/yyyy");

    public GestionRendezVousFrame(Utilisateur medecin) {
        this.medecin = medecin;
        this.rendezVousService = new RendezVousService();
        this.authService = new AuthService();

        initializeUI();
        loadRendezVous();
        updateStatistics();
    }

    @Override
    public void setVisible(boolean visible) {
        super.setVisible(visible);
        
        if (visible) {
            // Réinitialiser les couleurs quand la fenêtre devient visible
            SwingUtilities.invokeLater(() -> {
                resetAllColors();
                loadRendezVous();
                updateStatistics();
                revalidate();
                repaint();
            });
        }
    }

    private void initializeUI() {
        setTitle("Gestion des Rendez-vous");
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

        JLabel titleLabel = new JLabel("📅 GESTION DES RENDEZ-VOUS");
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

        // ========== PANEL PRINCIPAL (CENTER) ==========
        JPanel mainPanel = new JPanel(new BorderLayout(0, 10));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));

        // ========== PANEL STATISTIQUES EN HAUT ==========
        JPanel statsPanel = createStatsPanel();
        mainPanel.add(statsPanel, BorderLayout.NORTH);

        // ========== PANEL RECHERCHE ET FILTRES ==========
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
        searchField.setToolTipText("Rechercher par patient, maladie, description...");
        searchFilterPanel.add(searchField, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        JButton searchBtn = createIconButton("🔍 Rechercher", new Color(70, 130, 180));
        searchBtn.setForeground(Color.black);
        searchBtn.addActionListener(e -> {
            searchRendezVous();
            updateStatistics();
        });
        searchFilterPanel.add(searchBtn, gbc);

        // Filtres
        gbc.gridx = 0; gbc.gridy = 1;
        searchFilterPanel.add(new JLabel("Filtrer par:"), gbc);
        
        gbc.gridx = 1; gbc.weightx = 1.0;
        filterCombo = new JComboBox<>(new String[]{
            "Tous", "Aujourd'hui", "À venir", "Passés", 
            "Confirmés", "Annulés", "Terminés", "Pris"
        });
        filterCombo.setFont(new Font("Arial", Font.PLAIN, 14));
        filterCombo.addActionListener(e -> {
            applyFilter();
            updateStatistics();
        });
        searchFilterPanel.add(filterCombo, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        JButton clearBtn = createIconButton("🔄 Effacer", new Color(108, 117, 125));
        clearBtn .setForeground(Color.black);
        clearBtn.addActionListener(e -> {
            searchField.setText("");
            filterCombo.setSelectedIndex(0);
            loadRendezVous();
            updateStatistics();
        });
        searchFilterPanel.add(clearBtn, gbc);

        mainPanel.add(searchFilterPanel, BorderLayout.CENTER);

        // ========== TABLEAU DES RENDEZ-VOUS ==========
        String[] columns = {
            "ID", "Patient", "Date RV", "Maladie", 
            "Description", "Statut", "Date Prise", "Actions"
        };
        
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 7;
            }
            
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return columnIndex == 0 ? Integer.class : String.class;
            }
        };

        rendezVousTable = new JTable(tableModel);
        rendezVousTable.setFont(new Font("Arial", Font.PLAIN, 12));
        rendezVousTable.setRowHeight(45);
        rendezVousTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        rendezVousTable.getTableHeader().setBackground(new Color(240, 245, 250));
        rendezVousTable.getTableHeader().setForeground(new Color(51, 51, 51));
        rendezVousTable.setShowGrid(true);
        rendezVousTable.setGridColor(new Color(230, 230, 230));
        
        javax.swing.table.DefaultTableCellRenderer centerRenderer = new javax.swing.table.DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < rendezVousTable.getColumnCount(); i++) {
            if (i != 1 && i != 4) {
                rendezVousTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
            }
        }
        
        rendezVousTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        rendezVousTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        rendezVousTable.getColumnModel().getColumn(2).setPreferredWidth(150);
        rendezVousTable.getColumnModel().getColumn(3).setPreferredWidth(120);
        rendezVousTable.getColumnModel().getColumn(4).setPreferredWidth(200);
        rendezVousTable.getColumnModel().getColumn(5).setPreferredWidth(100);
        rendezVousTable.getColumnModel().getColumn(6).setPreferredWidth(150);
        rendezVousTable.getColumnModel().getColumn(7).setPreferredWidth(200);

        // Colonne Actions
        rendezVousTable.getColumnModel().getColumn(7).setCellRenderer(new TableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, 
                                                           int row, int column) {
                
                int rdvId = (int) tableModel.getValueAt(row, 0);
                String statut = (String) tableModel.getValueAt(row, 5);
                
                JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
                buttonPanel.setBackground(isSelected ? new Color(240, 248, 255) : Color.WHITE);

                JButton editBtn = createActionButton("✏️", new Color(255, 193, 7), "Modifier");
                editBtn.addActionListener(e -> SwingUtilities.invokeLater(() -> editRendezVous(rdvId)));
                buttonPanel.add(editBtn);

                if ("pris".equalsIgnoreCase(statut)) {
                    JButton confirmBtn = createActionButton("✓", new Color(40, 167, 69), "Confirmer");
                    confirmBtn.addActionListener(e -> {
                        confirmRendezVous(rdvId);
                        updateStatistics();
                    });
                    buttonPanel.add(confirmBtn);
                }
                
                if (!"annule".equalsIgnoreCase(statut) && !"termine".equalsIgnoreCase(statut)) {
                    JButton cancelBtn = createActionButton("✗", new Color(220, 53, 69), "Annuler");
                    cancelBtn.addActionListener(e -> {
                        cancelRendezVous(rdvId);
                        updateStatistics();
                    });
                    buttonPanel.add(cancelBtn);
                }
                
                if ("confirme".equalsIgnoreCase(statut)) {
                    JButton finishBtn = createActionButton("🏁", new Color(32, 201, 151), "Terminer");
                    finishBtn.addActionListener(e -> {
                        finishRendezVous(rdvId);
                        updateStatistics();
                    });
                    buttonPanel.add(finishBtn);
                }

                JButton deleteBtn = createActionButton("🗑️", new Color(108, 117, 125), "Supprimer");
                deleteBtn.addActionListener(e -> {
                    deleteRendezVous(rdvId);
                    updateStatistics();
                });
                buttonPanel.add(deleteBtn);

                return buttonPanel;
            }
        });

        rendezVousTable.getColumnModel().getColumn(7).setCellEditor(new DefaultCellEditor(new JTextField()) {
            @Override
            public Component getTableCellEditorComponent(JTable table, Object value,
                                                         boolean isSelected, int row, int column) {
                return (Component) rendezVousTable.getColumnModel().getColumn(column).getCellRenderer()
                        .getTableCellRendererComponent(table, value, isSelected, true, row, column);
            }

            @Override
            public Object getCellEditorValue() {
                return "";
            }
        });

        JScrollPane scrollPane = new JScrollPane(rendezVousTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220), 1));
        scrollPane.getViewport().setBackground(Color.WHITE);

        // ========== PANEL BOUTONS D'ACTION ==========
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15));
        actionPanel.setBackground(Color.WHITE);
        actionPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        JButton addBtn = createLargeButton("➕ Ajouter RDV", new Color(40, 167, 69), new Dimension(180, 45));
        JButton refreshBtn = createLargeButton("🔄 Actualiser", new Color(108, 117, 125), new Dimension(150, 45));
        JButton statsBtn = createLargeButton("📊 Statistiques détaillées", new Color(23, 162, 184), new Dimension(220, 45));

        addBtn.addActionListener(e -> prendreRendezVous());
        refreshBtn.addActionListener(e -> {
            loadRendezVous();
            updateStatistics();
        });
        statsBtn.addActionListener(e -> showStatistics());

        actionPanel.add(addBtn);
        actionPanel.add(refreshBtn);
        actionPanel.add(statsBtn);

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

        totalCard = createStatCard("Total RDV", "0", totalColor, "📋");
        todayCard = createStatCard("Aujourd'hui", "0", todayColor, "📅");
        upcomingCard = createStatCard("À venir", "0", upcomingColor, "⏰");
        confirmedCard = createStatCard("Confirmés", "0", confirmedColor, "✅");

        statsPanel.add(totalCard);
        statsPanel.add(todayCard);
        statsPanel.add(upcomingCard);
        statsPanel.add(confirmedCard);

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
        valueLabel.setFont(new Font("Arial", Font.BOLD, 28));
        valueLabel.setForeground(color.RED); 
        valueLabel.setHorizontalAlignment(SwingConstants.LEFT);
        
        switch (title) {
            case "Total RDV":
                totalValueLabel = valueLabel;
                break;
            case "Aujourd'hui":
                todayValueLabel = valueLabel;
                break;
            case "À venir":
                upcomingValueLabel = valueLabel;
                break;
            case "Confirmés":
                confirmedValueLabel = valueLabel;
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
                    case "Total RDV":
                        filterCombo.setSelectedItem("Tous");
                        break;
                    case "Aujourd'hui":
                        filterCombo.setSelectedItem("Aujourd'hui");
                        break;
                    case "À venir":
                        filterCombo.setSelectedItem("À venir");
                        break;
                    case "Confirmés":
                        filterCombo.setSelectedItem("Confirmés");
                        break;
                }
                updateStatistics();
            }
        });

        return card;
    }


    private void resetAllColors() {
        SwingUtilities.invokeLater(() -> {
            // Réappliquer les couleurs originales aux labels
            if (totalValueLabel != null) totalValueLabel.setForeground(totalColor);
            if (todayValueLabel != null) todayValueLabel.setForeground(todayColor);
            if (upcomingValueLabel != null) upcomingValueLabel.setForeground(upcomingColor);
            if (confirmedValueLabel != null) confirmedValueLabel.setForeground(confirmedColor);
            
            // Réinitialiser les bordures des cartes
            resetCardBorder(totalCard, totalColor);
            resetCardBorder(todayCard, todayColor);
            resetCardBorder(upcomingCard, upcomingColor);
            resetCardBorder(confirmedCard, confirmedColor);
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
            // Récupérer les données actuelles
            List<RendezVous> currentList = getCurrentRendezVousList();
            
            // Calculer les statistiques
            int total = currentList.size();
            int aujourdhui = (int) currentList.stream()
                .filter(rdv -> isToday(rdv.getDateRdv()))
                .count();
            int prochains = (int) currentList.stream()
                .filter(rdv -> rdv.getDateRdv() != null && rdv.getDateRdv().after(new Date()))
                .count();
            long confirmes = currentList.stream()
                .filter(rdv -> "confirme".equalsIgnoreCase(rdv.getStatut()))
                .count();
            
            // Mettre à jour les labels SANS changer leurs couleurs définitivement
            updateLabelValue(totalValueLabel, total);
            updateLabelValue(todayValueLabel, aujourdhui);
            updateLabelValue(upcomingValueLabel, prochains);
            updateLabelValue(confirmedValueLabel, (int) confirmes);
            
            // Réappliquer les couleurs originales APRÈS la mise à jour
            resetAllColors();
            
            // Mettre à jour temporairement les bordures
            updateCardBorderTemporarily(totalCard, total, totalColor);
            updateCardBorderTemporarily(todayCard, aujourdhui, todayColor);
            updateCardBorderTemporarily(upcomingCard, prochains, upcomingColor);
            updateCardBorderTemporarily(confirmedCard, (int) confirmes, confirmedColor);
        });
    }

    private void updateLabelValue(JLabel label, int newValue) {
        if (label != null) {
            label.setText(String.valueOf(newValue));
        }
    }

    private List<RendezVous> getCurrentRendezVousList() {
        String filter = (String) filterCombo.getSelectedItem();
        String searchText = searchField.getText().trim();
        
        if (!searchText.isEmpty()) {
            List<RendezVous> allRendezVous = rendezVousService.getAllRendezVous();
            return allRendezVous.stream()
                .filter(rdv -> matchesSearch(rdv, searchText.toLowerCase()))
                .toList();
        } else {
            switch (filter) {
                case "Aujourd'hui":
                    return rendezVousService.getRendezVousAujourdhui();
                case "À venir":
                    return rendezVousService.getRendezVousProchains();
                case "Passés":
                    return rendezVousService.getRendezVousPasses();
                case "Confirmés":
                    return rendezVousService.getRendezVousByStatut("confirme");
                case "Annulés":
                    return rendezVousService.getRendezVousByStatut("annule");
                case "Terminés":
                    return rendezVousService.getRendezVousByStatut("termine");
                case "Pris":
                    return rendezVousService.getRendezVousByStatut("pris");
                default:
                    return rendezVousService.getAllRendezVous();
            }
        }
    }

    private boolean isToday(Date date) {
        if (date == null) return false;
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
        return sdf.format(date).equals(sdf.format(new Date()));
    }

    private void updateCardBorderTemporarily(JPanel card, int value, Color baseColor) {
        if (card != null) {
            // Utiliser un Timer pour que la bordure revienne à la normale
            if (value == 0) {
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(baseColor.darker().darker(), 1),
                    BorderFactory.createEmptyBorder(15, 15, 15, 15)
                ));
                
                // Réinitialiser après 500ms
                Timer timer = new Timer(500, e -> {
                    resetCardBorder(card, baseColor);
                    ((Timer)e.getSource()).stop();
                });
                timer.setRepeats(false);
                timer.start();
            } else if (value > 10) {
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(baseColor, 2),
                    BorderFactory.createEmptyBorder(14, 14, 14, 14)
                ));
            } else {
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(baseColor.brighter(), 1),
                    BorderFactory.createEmptyBorder(15, 15, 15, 15)
                ));
            }
        }
    }

    private JButton createIconButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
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

    private void loadRendezVous() {
        tableModel.setRowCount(0);
        List<RendezVous> rendezVousList = getCurrentRendezVousList();
        
        for (RendezVous rdv : rendezVousList) {
            addRendezVousToTable(rdv);
        }
        
        updateStatistics();
        
        // Réappliquer les couleurs après le chargement
        SwingUtilities.invokeLater(() -> {
            resetAllColors();
            revalidate();
            repaint();
        });
    }

    private void addRendezVousToTable(RendezVous rdv) {
        String dateRdvStr = rdv.getDateRdv() != null ? DATE_FORMAT.format(rdv.getDateRdv()) : "";
        String datePriseStr = rdv.getDatePrise() != null ? DATE_FORMAT.format(rdv.getDatePrise()) : "";
        
        Object[] row = {
            rdv.getId(),
            rdv.getNomPatient(),
            dateRdvStr,
            rdv.getTypeMaladie(),
            rdv.getDescription(),
            getStatutLabel(rdv.getStatut()),
            datePriseStr,
            "Actions"
        };
        tableModel.addRow(row);
    }

    private String getStatutLabel(String statut) {
        switch (statut.toLowerCase()) {
            case "pris": return "🟡 Pris";
            case "confirme": return "🟢 Confirmé";
            case "annule": return "🔴 Annulé";
            case "termine": return "🔵 Terminé";
            default: return statut;
        }
    }

    private void searchRendezVous() {
        String keyword = searchField.getText().trim().toLowerCase();
        if (keyword.isEmpty()) {
            loadRendezVous();
            return;
        }

        tableModel.setRowCount(0);
        List<RendezVous> allRendezVous = rendezVousService.getAllRendezVous();
        
        for (RendezVous rdv : allRendezVous) {
            if (matchesSearch(rdv, keyword)) {
                addRendezVousToTable(rdv);
            }
        }
    }

    private boolean matchesSearch(RendezVous rdv, String keyword) {
        String patientName = rdv.getNomPatient().toLowerCase();
        String maladie = rdv.getTypeMaladie().toLowerCase();
        String description = rdv.getDescription().toLowerCase();
        String statut = rdv.getStatut().toLowerCase();
        
        return patientName.contains(keyword) ||
               maladie.contains(keyword) ||
               description.contains(keyword) ||
               statut.contains(keyword);
    }

    private void applyFilter() {
        String filter = (String) filterCombo.getSelectedItem();
        tableModel.setRowCount(0);
        
        List<RendezVous> filteredList;
        
        switch (filter) {
            case "Aujourd'hui":
                filteredList = rendezVousService.getRendezVousAujourdhui();
                break;
            case "À venir":
                filteredList = rendezVousService.getRendezVousProchains();
                break;
            case "Passés":
                filteredList = rendezVousService.getRendezVousPasses();
                break;
            case "Confirmés":
                filteredList = rendezVousService.getRendezVousByStatut("confirme");
                break;
            case "Annulés":
                filteredList = rendezVousService.getRendezVousByStatut("annule");
                break;
            case "Terminés":
                filteredList = rendezVousService.getRendezVousByStatut("termine");
                break;
            case "Pris":
                filteredList = rendezVousService.getRendezVousByStatut("pris");
                break;
            default:
                filteredList = rendezVousService.getAllRendezVous();
                break;
        }
        
        for (RendezVous rdv : filteredList) {
            addRendezVousToTable(rdv);
        }
    }

    private void prendreRendezVous() {
        JDialog dialog = new JDialog(this, "Prendre un Rendez-vous", true);
        dialog.setSize(500, 500);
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

        // Date et heure du rendez-vous
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1;
        mainPanel.add(new JLabel("Date RDV *:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        JTextField dateField = new JTextField(20);
        dateField.setToolTipText("Format: JJ/MM/AAAA HH:mm (ex: 25/12/2023 14:30)");
        mainPanel.add(dateField, gbc);

        // Type de maladie
        gbc.gridx = 0; gbc.gridy = 2;
        mainPanel.add(new JLabel("Type maladie *:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        JTextField maladieField = new JTextField(20);
        mainPanel.add(maladieField, gbc);

        // Description
        gbc.gridx = 0; gbc.gridy = 3;
        mainPanel.add(new JLabel("Description:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        JTextArea descriptionArea = new JTextArea(4, 20);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(descriptionArea);
        mainPanel.add(scrollPane, gbc);

        // Boutons
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 3;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weighty = 1.0;
        mainPanel.add(Box.createVerticalStrut(20), gbc);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weighty = 0.0;

        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 3;
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 15));
        buttonPanel.setBackground(Color.WHITE);
        
        JButton annulerBtn = new JButton("Annuler");
        annulerBtn.setPreferredSize(new Dimension(120, 35));
        annulerBtn.setFont(new Font("Arial", Font.BOLD, 12));
        annulerBtn.addActionListener(e -> dialog.dispose());
        
        JButton validerBtn = new JButton("Ajouter RDV");
        validerBtn.setPreferredSize(new Dimension(120, 35));
        validerBtn.setFont(new Font("Arial", Font.BOLD, 12));
        validerBtn.setBackground(new Color(40, 167, 69));
        validerBtn.setForeground(Color.BLACK);
        validerBtn.addActionListener(e -> {
            if (validerRendezVousForm(cinField, dateField, maladieField, descriptionArea)) {
                dialog.dispose();
                loadRendezVous();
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

    private boolean validerRendezVousForm(JTextField cinField, JTextField dateField, 
                                         JTextField maladieField, JTextArea descriptionArea) {
        String cin = cinField.getText().trim();
        if (cin.isEmpty()) {
            showMessage("Le CIN du patient est obligatoire", "Champ manquant", JOptionPane.WARNING_MESSAGE);
            cinField.requestFocus();
            return false;
        }

        try {
            authService.findPatientByCinOrThrow(cin);
        } catch (PatientNotFoundException e) {
            showMessage("Aucun patient trouvé avec le CIN: " + cin, "Patient introuvable", JOptionPane.ERROR_MESSAGE);
            cinField.requestFocus();
            return false;
        }

        String dateText = dateField.getText().trim();
        if (dateText.isEmpty()) {
            showMessage("La date du rendez-vous est obligatoire", "Champ manquant", JOptionPane.WARNING_MESSAGE);
            dateField.requestFocus();
            return false;
        }

        Date dateRdv;
        try {
            dateRdv = DATE_FORMAT.parse(dateText);
            
            Date now = new Date();
            if (dateRdv.before(now)) {
                showMessage("La date du rendez-vous ne peut pas être dans le passé", 
                           "Date invalide", JOptionPane.ERROR_MESSAGE);
                dateField.requestFocus();
                return false;
            }
        } catch (Exception e) {
            showMessage("Format de date invalide. Utilisez JJ/MM/AAAA HH:mm", 
                       "Format invalide", JOptionPane.ERROR_MESSAGE);
            dateField.requestFocus();
            return false;
        }

        String maladie = maladieField.getText().trim();
        if (maladie.isEmpty()) {
            showMessage("Le type de maladie est obligatoire", "Champ manquant", JOptionPane.WARNING_MESSAGE);
            maladieField.requestFocus();
            return false;
        }

        try {
            boolean success = rendezVousService.prendreRendezVousParCin(cin, dateRdv, maladie, descriptionArea.getText());
            
            if (success) {
                showMessage("Rendez-vous pris avec succès!", "Succès", JOptionPane.INFORMATION_MESSAGE);
                return true;
            } else {
                showMessage("Erreur lors de la prise du rendez-vous", "Erreur", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        } catch (PatientNotFoundException e) {
            showMessage("Patient non trouvé: " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            return false;
        } catch (Exception e) {
            showMessage("Erreur: " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private void editRendezVous(int rdvId) {
        Optional<RendezVous> rdvOpt = rendezVousService.getRendezVousById(rdvId);
        if (rdvOpt.isEmpty()) {
            showMessage("Rendez-vous non trouvé", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        RendezVous rdv = rdvOpt.get();
        
        JDialog dialog = new JDialog(this, "Modifier Rendez-vous", true);
        dialog.setSize(500, 500);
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
        gbc.gridx = 1; gbc.gridwidth = 2;
        JTextField patientField = new JTextField(rdv.getNomPatient());
        patientField.setEditable(false);
        mainPanel.add(patientField, gbc);

        // Date du rendez-vous
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1;
        mainPanel.add(new JLabel("Date RDV *:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        JTextField dateField = new JTextField(DATE_FORMAT.format(rdv.getDateRdv()));
        dateField.setToolTipText("Format: JJ/MM/AAAA HH:mm");
        mainPanel.add(dateField, gbc);

        // Type de maladie
        gbc.gridx = 0; gbc.gridy = 2;
        mainPanel.add(new JLabel("Type maladie *:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        JTextField maladieField = new JTextField(rdv.getTypeMaladie());
        mainPanel.add(maladieField, gbc);

        // Description
        gbc.gridx = 0; gbc.gridy = 3;
        mainPanel.add(new JLabel("Description:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        JTextArea descriptionArea = new JTextArea(rdv.getDescription(), 4, 20);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(descriptionArea);
        mainPanel.add(scrollPane, gbc);

        // Statut
        gbc.gridx = 0; gbc.gridy = 4;
        mainPanel.add(new JLabel("Statut:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        String[] statuts = {"pris", "confirme", "annule", "termine"};
        JComboBox<String> statutCombo = new JComboBox<>(statuts);
        statutCombo.setSelectedItem(rdv.getStatut());
        mainPanel.add(statutCombo, gbc);

        // Boutons
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 3;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weighty = 1.0;
        mainPanel.add(Box.createVerticalStrut(20), gbc);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weighty = 0.0;

        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 3;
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
            if (validerModification(rdv, dateField, maladieField, descriptionArea, statutCombo)) {
                dialog.dispose();
                loadRendezVous();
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

    private boolean validerModification(RendezVous rdv, JTextField dateField, 
                                       JTextField maladieField, JTextArea descriptionArea,
                                       JComboBox<String> statutCombo) {
        String dateText = dateField.getText().trim();
        if (dateText.isEmpty()) {
            showMessage("La date du rendez-vous est obligatoire", "Champ manquant", JOptionPane.WARNING_MESSAGE);
            dateField.requestFocus();
            return false;
        }

        try {
            Date newDate = DATE_FORMAT.parse(dateText);
            rdv.setDateRdv(newDate);
        } catch (Exception e) {
            showMessage("Format de date invalide. Utilisez JJ/MM/AAAA HH:mm", 
                       "Format invalide", JOptionPane.ERROR_MESSAGE);
            dateField.requestFocus();
            return false;
        }

        String maladie = maladieField.getText().trim();
        if (maladie.isEmpty()) {
            showMessage("Le type de maladie est obligatoire", "Champ manquant", JOptionPane.WARNING_MESSAGE);
            maladieField.requestFocus();
            return false;
        }
        rdv.setTypeMaladie(maladie);

        rdv.setDescription(descriptionArea.getText());
        rdv.setStatut((String) statutCombo.getSelectedItem());

        try {
            boolean success = rendezVousService.updateRendezVous(rdv);
            if (success) {
                showMessage("Rendez-vous modifié avec succès!", "Succès", JOptionPane.INFORMATION_MESSAGE);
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

    private void confirmRendezVous(int rdvId) {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Confirmer ce rendez-vous?",
                "Confirmation",
                JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = rendezVousService.confirmerRendezVous(rdvId);
            if (success) {
                showMessage("Rendez-vous confirmé avec succès!", "Succès", JOptionPane.INFORMATION_MESSAGE);
                loadRendezVous();
                updateStatistics();
            } else {
                showMessage("Erreur lors de la confirmation", "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void cancelRendezVous(int rdvId) {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Êtes-vous sûr de vouloir annuler ce rendez-vous?",
                "Confirmation d'annulation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = rendezVousService.annulerRendezVous(rdvId);
            if (success) {
                showMessage("Rendez-vous annulé avec succès!", "Succès", JOptionPane.INFORMATION_MESSAGE);
                loadRendezVous();
                updateStatistics();
            } else {
                showMessage("Erreur lors de l'annulation", "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void finishRendezVous(int rdvId) {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Marquer ce rendez-vous comme terminé?",
                "Confirmation",
                JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = rendezVousService.terminerRendezVous(rdvId);
            if (success) {
                showMessage("Rendez-vous marqué comme terminé!", "Succès", JOptionPane.INFORMATION_MESSAGE);
                loadRendezVous();
                updateStatistics();
            } else {
                showMessage("Erreur", "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void deleteRendezVous(int rdvId) {
        Optional<RendezVous> rdvOpt = rendezVousService.getRendezVousById(rdvId);
        if (rdvOpt.isPresent()) {
            RendezVous rdv = rdvOpt.get();
            
            int confirm = JOptionPane.showConfirmDialog(this,
                    "<html><div style='text-align: center; padding: 15px;'>"
                            + "<h3 style='margin-top: 0; color: #dc3545;'>Confirmation de suppression</h3>"
                            + "<p>Voulez-vous vraiment supprimer ce rendez-vous:</p>"
                            + "<p style='font-size: 16px; font-weight: bold;'>"
                            + rdv.getNomPatient() + " - " + DATE_FORMAT.format(rdv.getDateRdv())
                            + "</p>"
                            + "<p><small>Cette action est irréversible</small></p>"
                            + "</div></html>",
                    "Confirmation",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);

            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    boolean success = rendezVousService.supprimerRendezVous(rdvId);
                    if (success) {
                        showMessage("Rendez-vous supprimé avec succès!", "Suppression réussie", 
                                   JOptionPane.INFORMATION_MESSAGE);
                        loadRendezVous();
                        updateStatistics();
                    } else {
                        showMessage("Erreur lors de la suppression", "Erreur", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception e) {
                    showMessage("Erreur lors de la suppression: " + e.getMessage(), "Erreur", 
                               JOptionPane.ERROR_MESSAGE);
                }
            }
        } else {
            showMessage("Rendez-vous non trouvé", "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showStatistics() {
        Map<String, Long> statsByMonth = rendezVousService.getStatistiquesParMois();
        Map<String, Long> statsByStatus = rendezVousService.getStatistiques();
        
        JDialog statsDialog = new JDialog(this, "📊 Statistiques détaillées", true);
        statsDialog.setSize(500, 400);
        statsDialog.setLocationRelativeTo(this);
        statsDialog.setLayout(new BorderLayout(0, 0));
        
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(52, 152, 219));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        
        JLabel titleLabel = new JLabel("Statistiques des Rendez-vous");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel);
        
        JPanel contentPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            "Répartition par statut"
        ));
        
        JTextArea statusArea = new JTextArea();
        statusArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        statusArea.setEditable(false);
        statusArea.setBackground(new Color(250, 250, 250));
        
        StringBuilder statusText = new StringBuilder();
        long total = statsByStatus.values().stream().mapToLong(Long::longValue).sum();
        for (Map.Entry<String, Long> entry : statsByStatus.entrySet()) {
            String status = getStatutLabel(entry.getKey()).replace("🟡 ", "")
                                                           .replace("🟢 ", "")
                                                           .replace("🔴 ", "")
                                                           .replace("🔵 ", "");
            double percentage = total > 0 ? (entry.getValue() * 100.0 / total) : 0;
            statusText.append(String.format("%-12s: %3d (%.1f%%)\n", 
                status, entry.getValue(), percentage));
        }
        statusArea.setText(statusText.toString());
        statusPanel.add(new JScrollPane(statusArea), BorderLayout.CENTER);
        
        JPanel monthPanel = new JPanel(new BorderLayout());
        monthPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            "Répartition par mois"
        ));
        
        JTextArea monthArea = new JTextArea();
        monthArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        monthArea.setEditable(false);
        monthArea.setBackground(new Color(250, 250, 250));
        
        StringBuilder monthText = new StringBuilder();
        for (Map.Entry<String, Long> entry : statsByMonth.entrySet()) {
            monthText.append(String.format("%-7s: %3d RDV\n", 
                entry.getKey(), entry.getValue()));
        }
        monthArea.setText(monthText.toString());
        monthPanel.add(new JScrollPane(monthArea), BorderLayout.CENTER);
        
        contentPanel.add(statusPanel);
        contentPanel.add(monthPanel);
        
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

    private void showMessage(String message, String title, int messageType) {
        JOptionPane.showMessageDialog(this,
                "<html><div style='padding: 10px; font-family: Arial;'>" + message + "</div></html>",
                title,
                messageType);
    }
}