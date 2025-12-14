package com.gestionmedicale.views;

import com.gestionmedicale.models.Patient;
import com.gestionmedicale.models.Utilisateur;
import com.gestionmedicale.services.AuthService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Enumeration;
import java.util.List;
import java.util.Optional;

public class GestionPatientsFrame extends JFrame {
    private Utilisateur medecin;
    private AuthService authService;

 
    private JTable patientsTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    private static final SimpleDateFormat DISPLAY_DATE_FORMAT = new SimpleDateFormat("dd/MM/yyyy");

    public GestionPatientsFrame(Utilisateur medecin) {
        this.medecin = medecin;
        this.authService = new AuthService();

        initializeUI();
        loadPatients();
    }

    private void initializeUI() {
        setTitle("Gestion des Patients");
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // ========== EN-TÊTE ==========
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(70, 130, 180));
        headerPanel.setPreferredSize(new Dimension(1200, 60));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JLabel titleLabel = new JLabel("📋 GESTION DES PATIENTS");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(Color.WHITE);

        JButton backBtn = new JButton("← Retour");
        backBtn.setFont(new Font("Arial", Font.PLAIN, 12));
        backBtn.setBackground(Color.WHITE);
        backBtn.setForeground(new Color(70, 130, 180));
        backBtn.setFocusPainted(false);
        backBtn.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));
        backBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backBtn.addActionListener(e -> {
            // Retour au dashboard médecin (si existe)
            new DashboardMedecinFrame(medecin).setVisible(true);
            dispose();
        });

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(backBtn, BorderLayout.EAST);

        // ========== PANEL RECHERCHE ==========
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        searchPanel.setBackground(Color.WHITE);
        searchPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel searchLabel = new JLabel("Rechercher:");
        searchLabel.setFont(new Font("Arial", Font.BOLD, 12));

        searchField = new JTextField(25);
        searchField.setFont(new Font("Arial", Font.PLAIN, 14));
        searchField.setToolTipText("Rechercher par nom, prénom, CIN, téléphone...");

        JButton searchBtn = new JButton("🔍 Rechercher");
        searchBtn.setBackground(new Color(70, 130, 180));
        searchBtn.setForeground(Color.black);
        searchBtn.setFocusPainted(false);
        searchBtn.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        searchBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        searchBtn.addActionListener(e -> searchPatients());

        JButton clearBtn = new JButton("Effacer");
        clearBtn.setBackground(new Color(220, 220, 220));
        clearBtn.setFocusPainted(false);
        clearBtn.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        clearBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        clearBtn.addActionListener(e -> {
            searchField.setText("");
            loadPatients();
        });

        searchPanel.add(searchLabel);
        searchPanel.add(searchField);
        searchPanel.add(searchBtn);
        searchPanel.add(clearBtn);

        // ========== TABLEAU DES PATIENTS ==========
        String[] columns = {"ID", "CIN", "Nom", "Prénom", "Téléphone", "Email", "Date Naissance", "Sexe", "Dossier", "Actions"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 9; // Seule la colonne Actions est éditable
            }
        };

        patientsTable = new JTable(tableModel);
        patientsTable.setFont(new Font("Arial", Font.PLAIN, 12));
        patientsTable.setRowHeight(40);
        patientsTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        patientsTable.getTableHeader().setBackground(new Color(240, 245, 250));

        // Créer un renderer personnalisé pour la colonne Actions
        patientsTable.getColumnModel().getColumn(9).setCellRenderer(new TableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {

                // Récupérer l'ID du patient depuis la ligne
                int patientId = (int) tableModel.getValueAt(row, 0);

                // Créer un panel avec des boutons
                JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
                buttonPanel.setBackground(Color.WHITE);

                // Créer bouton Modifier
                JButton editBtn = new JButton("✏️");
                editBtn.setFont(new Font("Arial", Font.PLAIN, 12));
                editBtn.setBackground(new Color(255, 193, 7));
                editBtn.setForeground(Color.black);
                editBtn.setFocusPainted(false);
                editBtn.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
                editBtn.setToolTipText("Modifier");
                // IMPORTANT: utiliser invokeLater pour éviter problèmes d'éditeur de cellule
                editBtn.addActionListener(e -> SwingUtilities.invokeLater(() -> editPatient(patientId)));

                // Créer bouton Supprimer
                JButton deleteBtn = new JButton("🗑️");
                deleteBtn.setFont(new Font("Arial", Font.PLAIN, 12));
                deleteBtn.setBackground(new Color(220, 53, 69));
                deleteBtn.setForeground(Color.black);
                deleteBtn.setFocusPainted(false);
                deleteBtn.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
                deleteBtn.setToolTipText("Supprimer");
                deleteBtn.addActionListener(e -> SwingUtilities.invokeLater(() -> deletePatient(patientId)));

                buttonPanel.add(editBtn);
                buttonPanel.add(deleteBtn);

                return buttonPanel;
            }
        });

        // Créer un éditeur pour la colonne Actions (nécessaire pour que les boutons fonctionnent)
        patientsTable.getColumnModel().getColumn(9).setCellEditor(new DefaultCellEditor(new JTextField()) {
            @Override
            public Component getTableCellEditorComponent(JTable table, Object value,
                                                         boolean isSelected, int row, int column) {
                // Retourner le même composant que le renderer
                return (Component) patientsTable.getColumnModel().getColumn(column).getCellRenderer()
                        .getTableCellRendererComponent(table, value, isSelected, true, row, column);
            }

            @Override
            public Object getCellEditorValue() {
                return ""; // Retourner une valeur vide
            }
        });

        // Rendre la table scrollable
        JScrollPane scrollPane = new JScrollPane(patientsTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        // ========== PANEL BOUTONS ==========
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));

        JButton addBtn = createActionButton("➕ Ajouter Patient", new Color(40, 167, 69));
        JButton refreshBtn = createActionButton("🔄 Actualiser", new Color(108, 117, 125));

        addBtn.addActionListener(e -> addPatient());
        refreshBtn.addActionListener(e -> loadPatients());

        buttonPanel.add(addBtn);
        buttonPanel.add(refreshBtn);

        // ========== AJOUT DES PANELS ==========
        // header en NORTH, search également en NORTH (on empile)
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(headerPanel, BorderLayout.NORTH);
        topPanel.add(searchPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private JButton createActionButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setBackground(color);
        button.setForeground(Color.black);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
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

    private void loadPatients() {
        tableModel.setRowCount(0); // Vider la table

        List<Patient> patients = authService.getAllPatients();

        for (Patient patient : patients) {
            String dateStr = "";
            try {
                if (patient.getUtilisateur() != null && patient.getUtilisateur().getDateNaissance() != null) {
                    dateStr = DISPLAY_DATE_FORMAT.format(patient.getUtilisateur().getDateNaissance());
                }
            } catch (Exception ignored) {}

            String actionsText = "✏️ 🗑️";

            Object[] row = {
                    patient.getId(),
                    patient.getUtilisateur() != null ? patient.getUtilisateur().getCin() : "",
                    patient.getUtilisateur() != null ? patient.getUtilisateur().getNom() : "",
                    patient.getUtilisateur() != null ? patient.getUtilisateur().getPrenom() : "",
                    patient.getUtilisateur() != null ? patient.getUtilisateur().getTelephone() : "",
                    patient.getUtilisateur() != null ? patient.getUtilisateur().getEmail() : "",
                    dateStr,
                    patient.getUtilisateur() != null ? patient.getUtilisateur().getSexe() : "",
                    patient.getDossierMedical(),
                    actionsText
            };
            tableModel.addRow(row);
        }
    }

    private void searchPatients() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            loadPatients();
            return;
        }

        tableModel.setRowCount(0);
        List<Patient> patients = authService.searchPatients(keyword);

        for (Patient patient : patients) {
            String dateStr = "";
            try {
                if (patient.getUtilisateur() != null && patient.getUtilisateur().getDateNaissance() != null) {
                    dateStr = DISPLAY_DATE_FORMAT.format(patient.getUtilisateur().getDateNaissance());
                }
            } catch (Exception ignored) {}

            String actionsText = "✏️ 🗑️";

            Object[] row = {
                    patient.getId(),
                    patient.getUtilisateur() != null ? patient.getUtilisateur().getCin() : "",
                    patient.getUtilisateur() != null ? patient.getUtilisateur().getNom() : "",
                    patient.getUtilisateur() != null ? patient.getUtilisateur().getPrenom() : "",
                    patient.getUtilisateur() != null ? patient.getUtilisateur().getTelephone() : "",
                    patient.getUtilisateur() != null ? patient.getUtilisateur().getEmail() : "",
                    dateStr,
                    patient.getUtilisateur() != null ? patient.getUtilisateur().getSexe() : "",
                    patient.getDossierMedical(),
                    actionsText
            };
            tableModel.addRow(row);
        }
    }

    private void addPatient() {
        // Créer une boîte de dialogue personnalisée
        JDialog dialog = new JDialog(this, "Ajouter un nouveau patient", true);
        dialog.setSize(600, 600);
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

        // CIN
        gbc.gridx = 0; gbc.gridy = 0;
        mainPanel.add(new JLabel("CIN:"), gbc);
        gbc.gridx = 2; gbc.gridwidth = 1;
        JTextField cinField = new JTextField(25);
        mainPanel.add(cinField, gbc);

        // Nom
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1;
        mainPanel.add(new JLabel("Nom *:"), gbc);
        gbc.gridx = 2; gbc.gridwidth = 1;
        JTextField nomField = new JTextField(25);
        mainPanel.add(nomField, gbc);

        // Prénom
        gbc.gridx = 0; gbc.gridy = 2;
        mainPanel.add(new JLabel("Prénom *:"), gbc);
        gbc.gridx = 2; gbc.gridwidth = 1;
        JTextField prenomField = new JTextField(25);
        mainPanel.add(prenomField, gbc);

        // Email
        gbc.gridx = 0; gbc.gridy = 3;
        mainPanel.add(new JLabel("Email *:"), gbc);
        gbc.gridx = 2; gbc.gridwidth = 1;
        JTextField emailField = new JTextField(25);
        mainPanel.add(emailField, gbc);

        // Téléphone
        gbc.gridx = 0; gbc.gridy = 4;
        mainPanel.add(new JLabel("Téléphone:"), gbc);
        gbc.gridx = 2; gbc.gridwidth = 1;
        JTextField telephoneField = new JTextField(25);
        mainPanel.add(telephoneField, gbc);

        // Date de naissance
        gbc.gridx = 0; gbc.gridy = 5;
        mainPanel.add(new JLabel("Date naissance:"), gbc);
        gbc.gridx = 2; gbc.gridwidth = 1;
        JTextField dateField = new JTextField(25);
        dateField.setToolTipText("Format: JJ/MM/AAAA");
        mainPanel.add(dateField, gbc);

        // Sexe - JComboBox comme dans la modification
        gbc.gridx = 0; gbc.gridy = 6;
        mainPanel.add(new JLabel("Sexe:"), gbc);
        gbc.gridx = 2; gbc.gridwidth = 1;
        JComboBox<String> sexeCombo = new JComboBox<>(new String[]{"Homme", "Femme", "Autre"});
        sexeCombo.setPreferredSize(new Dimension(250, 25));
        mainPanel.add(sexeCombo, gbc);

        // Mot de passe
        gbc.gridx = 0; gbc.gridy = 7;
        mainPanel.add(new JLabel("Mot de passe:"), gbc);
        gbc.gridx = 2; gbc.gridwidth = 1;
        JPasswordField passwordField = new JPasswordField(25);
        passwordField.setToolTipText("Mot de passe pour l'authentification");
        mainPanel.add(passwordField, gbc);

        // Confirmation mot de passe
        gbc.gridx = 0; gbc.gridy = 8;
        mainPanel.add(new JLabel("Confirmer mot de passe:"), gbc);
        gbc.gridx = 2; gbc.gridwidth = 1;
        JPasswordField confirmPasswordField = new JPasswordField(25);
        confirmPasswordField.setToolTipText("Confirmer le mot de passe");
        mainPanel.add(confirmPasswordField, gbc);
        
        // Dossier médical
        gbc.gridx = 0; gbc.gridy = 9;
        mainPanel.add(new JLabel("Dossier médical:"), gbc);
        gbc.gridx = 2; gbc.gridwidth = 1;
        JTextField dossierField = new JTextField(25);
        dossierField.setToolTipText("Laissé vide pour générer automatiquement");
        mainPanel.add(dossierField, gbc);

        // Espace vide
        gbc.gridx = 0; gbc.gridy = 10; gbc.gridwidth = 3;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weighty = 1.0;
        mainPanel.add(Box.createVerticalStrut(20), gbc);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weighty = 0.0;

        // Boutons
        gbc.gridx = 0; gbc.gridy = 11; gbc.gridwidth = 3;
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
            if (validerPatientForm(cinField, nomField, prenomField, emailField, telephoneField,
                                 dateField, sexeCombo, passwordField, confirmPasswordField, dossierField)) {
                dialog.dispose();
                loadPatients();
            }
        });
        
        buttonPanel.add(annulerBtn);
        buttonPanel.add(validerBtn);
        
        gbc.anchor = GridBagConstraints.CENTER;
        mainPanel.add(buttonPanel, gbc);

        dialog.add(mainPanel, BorderLayout.CENTER);
        
        // Enter pour sauvegarder
        dialog.getRootPane().setDefaultButton(validerBtn);
        
        // Afficher la boîte de dialogue
        dialog.setVisible(true);
    }

    private boolean validerPatientForm(JTextField cinField, JTextField nomField, JTextField prenomField,
                                      JTextField emailField, JTextField telephoneField,
                                      JTextField dateField, JComboBox<String> sexeCombo,
                                      JPasswordField passwordField, JPasswordField confirmPasswordField,
                                      JTextField dossierField) {
        
        // Validation des champs obligatoires
        if (cinField.getText().trim().isEmpty()) {
            showMessage("Le CIN est obligatoire", "Champ manquant", JOptionPane.WARNING_MESSAGE);
            cinField.requestFocus();
            return false;
        }
        
        if (nomField.getText().trim().isEmpty()) {
            showMessage("Le nom est obligatoire", "Champ manquant", JOptionPane.WARNING_MESSAGE);
            nomField.requestFocus();
            return false;
        }
        
        if (prenomField.getText().trim().isEmpty()) {
            showMessage("Le prénom est obligatoire", "Champ manquant", JOptionPane.WARNING_MESSAGE);
            prenomField.requestFocus();
            return false;
        }
        
        if (emailField.getText().trim().isEmpty()) {
            showMessage("L'email est obligatoire", "Champ manquant", JOptionPane.WARNING_MESSAGE);
            emailField.requestFocus();
            return false;
        }
        
        // Validation de la date de naissance
        java.util.Date dateNaissance = null;
        String dateText = dateField.getText().trim();
        if (!dateText.isEmpty()) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
                sdf.setLenient(false);
                dateNaissance = sdf.parse(dateText);
                
                // Vérifier que la date n'est pas dans le futur
                Calendar cal = Calendar.getInstance();
                if (dateNaissance.after(cal.getTime())) {
                    showMessage("La date de naissance ne peut pas être dans le futur", 
                               "Erreur de saisie", JOptionPane.ERROR_MESSAGE);
                    dateField.requestFocus();
                    return false;
                }
            } catch (ParseException e) {
                showMessage("Format de date invalide. Utilisez JJ/MM/AAAA", 
                           "Erreur de saisie", JOptionPane.ERROR_MESSAGE);
                dateField.requestFocus();
                return false;
            }
        } else {
            showMessage("La date de naissance est obligatoire", "Champ manquant", JOptionPane.WARNING_MESSAGE);
            dateField.requestFocus();
            return false;
        }
        
        // Validation du mot de passe
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());
        
        if (password.isEmpty()) {
            showMessage("Le mot de passe est obligatoire", "Champ manquant", JOptionPane.WARNING_MESSAGE);
            passwordField.requestFocus();
            return false;
        }
        
        if (!password.equals(confirmPassword)) {
            showMessage("Les mots de passe ne correspondent pas", "Erreur de saisie", JOptionPane.ERROR_MESSAGE);
            passwordField.setText("");
            confirmPasswordField.setText("");
            passwordField.requestFocus();
            return false;
        }
        
        // Validation email
        if (!emailField.getText().contains("@") || !emailField.getText().contains(".")) {
            showMessage("Email invalide", "Erreur de saisie", JOptionPane.ERROR_MESSAGE);
            emailField.requestFocus();
            return false;
        }
        
        // Créer l'utilisateur
        try {
            // Récupérer le sexe
            String sexe = (String) sexeCombo.getSelectedItem();
            
            // Créer l'utilisateur avec Builder
            Utilisateur utilisateur = new Utilisateur.Builder()
                .cin(cinField.getText().trim())
                .nom(nomField.getText().trim())
                .prenom(prenomField.getText().trim())
                .email(emailField.getText().trim())
                .telephone(telephoneField.getText().trim())
                .dateNaissance(dateNaissance)
                .sexe(sexe)
                .motDePasse(password)
                .role("patient")
                .build();
            
            // Récupérer le dossier médical (vide si génération automatique)
            String dossierMedical = dossierField.getText().trim();
            
            // Créer le patient via AuthService
            boolean success = authService.createPatient(utilisateur, dossierMedical);
            
            if (success) {
                showMessage("Patient ajouté avec succès!", "Succès", JOptionPane.INFORMATION_MESSAGE);
                return true;
            } else {
                showMessage("Erreur lors de l'ajout du patient", "Erreur", JOptionPane.ERROR_MESSAGE);
                return false;
            }
            
        } catch (Exception e) {
            showMessage("Erreur: " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    // ========== Méthode EDIT principale (ouvre la JDialog de modification) ==========
    private void editPatient(int patientId) {
        Optional<Patient> patientOpt = authService.getPatientById(patientId);
        if (patientOpt.isEmpty()) {
            showMessage("Patient non trouvé avec ID: " + patientId, "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Patient patient = patientOpt.get();

        // Ouvrir dialog de modification
        UpdatePatientDialog dialog = new UpdatePatientDialog(this, patient);
        dialog.setVisible(true);

        if (dialog.isUpdated()) {
            // Rafraîchir la liste
            loadPatients();
        }
    }

    private void deletePatient(int patientId) {
        Optional<Patient> patientOpt = authService.getPatientById(patientId);
        if (patientOpt.isPresent()) {
            Patient patient = patientOpt.get();
            int confirm = JOptionPane.showConfirmDialog(this,
                    "<html><div style='text-align: center; padding: 15px;'>"
                            + "<h3 style='margin-top: 0; color: #dc3545;'>Confirmation de suppression</h3>"
                            + "<p>Voulez-vous vraiment supprimer le patient:</p>"
                            + "<p style='font-size: 16px; font-weight: bold;'>"
                            + patient.getUtilisateur().getPrenom() + " " + patient.getUtilisateur().getNom()
                            + "</p>"
                            + "<p>CIN: " + patient.getUtilisateur().getCin() + "</p>"
                            + "<p><small>Cette action est irréversible</small></p>"
                            + "</div></html>",
                    "Confirmation",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);

            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    boolean success = authService.deletePatient(patientId);
                    if (success) {
                        showMessage("Patient supprimé avec succès!", "Suppression réussie", JOptionPane.INFORMATION_MESSAGE);
                        loadPatients();
                    } else {
                        showMessage("Erreur lors de la suppression", "Erreur", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception e) {
                    showMessage("Erreur lors de la suppression: " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
                }
            }
        } else {
            showMessage("Patient non trouvé avec ID: " + patientId, "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showMessage(String message, String title, int messageType) {
        JOptionPane.showMessageDialog(this,
                "<html><div style='padding: 10px;'>" + message + "</div></html>",
                title,
                messageType);
    }

    // ========== DIALOG DE MISE À JOUR ==========
    /**
     * UpdatePatientDialog : JDialog modal qui permet de modifier un patient et son utilisateur associé.
     * - Pré-remplit les champs avec les données existantes
     * - Valide la date (JJ/MM/YYYY)
     * - Permet mot de passe optionnel (si rempli, il sera envoyé au service)
     *
     * IMPORTANT : j'appelle authService.updatePatient(patient, newPassword).
     * Si ton AuthService a un autre nom/signature, adapte l'appel dans performUpdate().
     */
    private class UpdatePatientDialog extends JDialog {
        private final Patient patient;
        private JTextField cinField;
        private JTextField nomField;
        private JTextField prenomField;
        private JTextField emailField;
        private JTextField telephoneField;
        private JTextField dateField;
        private JComboBox<String> sexeCombo;
        private JTextField dossierField;
        private JPasswordField passwordField;
        private boolean updated = false;
        private SimpleDateFormat dbDateFormat = new SimpleDateFormat("yyyy-MM-dd");
        private SimpleDateFormat displayDateFormat = new SimpleDateFormat("dd/MM/yyyy");

        UpdatePatientDialog(Frame parent, Patient patient) {
            super(parent, "Modifier Patient", true);
            this.patient = patient;
            initDialog();
        }

        private void initDialog() {
            setSize(600, 600); // Augmenté de 500 à 600
            setLocationRelativeTo(GestionPatientsFrame.this);
            setLayout(new BorderLayout());
            setResizable(false);

            JPanel mainPanel = new JPanel();
            mainPanel.setLayout(new GridBagLayout());
            mainPanel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25)); // Augmenté les marges
            mainPanel.setBackground(Color.WHITE);

            GridBagConstraints gbc = new GridBagConstraints();
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.insets = new Insets(8, 8, 8, 8); // Augmenté l'espacement

            // CIN (lecture seule)
            gbc.gridx = 0; gbc.gridy = 0;
            mainPanel.add(new JLabel("CIN:"), gbc);
            gbc.gridx = 2; gbc.gridwidth = 1;
            cinField = new JTextField(25); // Largeur de 25 colonnes
            cinField.setEditable(false);
            if (patient.getUtilisateur() != null && patient.getUtilisateur().getCin() != null)
                cinField.setText(patient.getUtilisateur().getCin());
            mainPanel.add(cinField, gbc);

            // Nom
            gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1;
            mainPanel.add(new JLabel("Nom *:"), gbc);
            gbc.gridx = 1; gbc.gridwidth = 2;
            nomField = new JTextField(25);
            if (patient.getUtilisateur() != null && patient.getUtilisateur().getNom() != null)
                nomField.setText(patient.getUtilisateur().getNom());
            mainPanel.add(nomField, gbc);

            // Prénom
            gbc.gridx = 0; gbc.gridy = 2;
            mainPanel.add(new JLabel("Prénom *:"), gbc);
            gbc.gridx = 1; gbc.gridwidth = 2;
            prenomField = new JTextField(25);
            if (patient.getUtilisateur() != null && patient.getUtilisateur().getPrenom() != null)
                prenomField.setText(patient.getUtilisateur().getPrenom());
            mainPanel.add(prenomField, gbc);

            // Email
            gbc.gridx = 0; gbc.gridy = 3;
            mainPanel.add(new JLabel("Email *:"), gbc);
            gbc.gridx = 1; gbc.gridwidth = 2;
            emailField = new JTextField(25);
            if (patient.getUtilisateur() != null && patient.getUtilisateur().getEmail() != null)
                emailField.setText(patient.getUtilisateur().getEmail());
            mainPanel.add(emailField, gbc);

            // Téléphone
            gbc.gridx = 0; gbc.gridy = 4;
            mainPanel.add(new JLabel("Téléphone:"), gbc);
            gbc.gridx = 1; gbc.gridwidth = 2;
            telephoneField = new JTextField(25);
            if (patient.getUtilisateur() != null && patient.getUtilisateur().getTelephone() != null)
                telephoneField.setText(patient.getUtilisateur().getTelephone());
            mainPanel.add(telephoneField, gbc);

            // Date de naissance
            gbc.gridx = 0; gbc.gridy = 5;
            mainPanel.add(new JLabel("Date naissance:"), gbc);
            gbc.gridx = 1; gbc.gridwidth = 2;
            dateField = new JTextField(25);
            try {
                if (patient.getUtilisateur() != null && patient.getUtilisateur().getDateNaissance() != null) {
                    dateField.setText(displayDateFormat.format(patient.getUtilisateur().getDateNaissance()));
                }
            } catch (Exception e) {
                dateField.setText("");
            }
            mainPanel.add(dateField, gbc);

            // Sexe
            gbc.gridx = 0; gbc.gridy = 6;
            mainPanel.add(new JLabel("Sexe:"), gbc);
            gbc.gridx = 1; gbc.gridwidth = 2;
            sexeCombo = new JComboBox<>(new String[]{"Homme", "Femme", "Autre"});
            sexeCombo.setPreferredSize(new Dimension(250, 25)); // Taille fixe
            if (patient.getUtilisateur() != null && patient.getUtilisateur().getSexe() != null) {
                String sexe = patient.getUtilisateur().getSexe();
                if (sexe.equals("Homme") || sexe.equals("Femme") || sexe.equals("Autre")) {
                    sexeCombo.setSelectedItem(sexe);
                }
            }
            mainPanel.add(sexeCombo, gbc);

            // Dossier médical
            gbc.gridx = 0; gbc.gridy = 7;
            mainPanel.add(new JLabel("Dossier médical:"), gbc);
            gbc.gridx = 2; gbc.gridwidth = 1;
            dossierField = new JTextField(25);
            if (patient.getDossierMedical() != null)
                dossierField.setText(patient.getDossierMedical());
            mainPanel.add(dossierField, gbc);

            // Mot de passe optionnel
            gbc.gridx = 0; gbc.gridy = 8;
            mainPanel.add(new JLabel("Nouveau mot de passe:"), gbc);
            gbc.gridx = 1; gbc.gridwidth = 2;
            passwordField = new JPasswordField(25);
            passwordField.setToolTipText("Laisser vide pour ne pas changer le mot de passe");
            mainPanel.add(passwordField, gbc);

            // Espace vide
            gbc.gridx = 0; gbc.gridy = 9; gbc.gridwidth = 3;
            gbc.fill = GridBagConstraints.NONE;
            gbc.weighty = 1.0; // Pousse les boutons vers le bas
            mainPanel.add(Box.createVerticalStrut(20), gbc);
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.weighty = 0.0;

            // Boutons
            gbc.gridx = 0; gbc.gridy = 10; gbc.gridwidth = 3;
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 15));
            buttonPanel.setBackground(Color.WHITE);
            
            JButton cancelBtn = new JButton("Annuler");
            cancelBtn.setPreferredSize(new Dimension(120, 35));
            cancelBtn.setFont(new Font("Arial", Font.BOLD, 12));
            cancelBtn.addActionListener(e -> dispose());
            
            JButton saveBtn = new JButton("Enregistrer");
            saveBtn.setPreferredSize(new Dimension(120, 35));
            saveBtn.setFont(new Font("Arial", Font.BOLD, 12));
            saveBtn.setBackground(new Color(40, 167, 69));
            saveBtn.setForeground(Color.black);
            saveBtn.addActionListener(e -> performUpdate());
            
            buttonPanel.add(cancelBtn);
            buttonPanel.add(saveBtn);
            
            gbc.anchor = GridBagConstraints.CENTER;
            mainPanel.add(buttonPanel, gbc);

            add(mainPanel, BorderLayout.CENTER);
            
            // Enter pour sauvegarder
            getRootPane().setDefaultButton(saveBtn);
        }

        private void performUpdate() {
            // Validation des champs obligatoires
            if (nomField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Le nom est obligatoire", "Erreur", JOptionPane.ERROR_MESSAGE);
                nomField.requestFocus();
                return;
            }
            
            if (prenomField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Le prénom est obligatoire", "Erreur", JOptionPane.ERROR_MESSAGE);
                prenomField.requestFocus();
                return;
            }
            
            if (emailField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "L'email est obligatoire", "Erreur", JOptionPane.ERROR_MESSAGE);
                emailField.requestFocus();
                return;
            }
            
            // Validation de l'email
            if (!emailField.getText().contains("@") || !emailField.getText().contains(".")) {
                JOptionPane.showMessageDialog(this, "Email invalide", "Erreur", JOptionPane.ERROR_MESSAGE);
                emailField.requestFocus();
                return;
            }
            
            // Validation de la date
            java.util.Date parsedDate = null;
            String dateText = dateField.getText().trim();
            if (!dateText.isEmpty()) {
                try {
                    parsedDate = displayDateFormat.parse(dateText);
                } catch (ParseException e) {
                    JOptionPane.showMessageDialog(this, 
                        "Format de date invalide. Utilisez JJ/MM/AAAA", 
                        "Erreur", JOptionPane.ERROR_MESSAGE);
                    dateField.requestFocus();
                    return;
                }
            }

            // Préparer l'utilisateur avec les nouvelles données
            Utilisateur updatedUser = new Utilisateur.Builder()
                .cin(cinField.getText().trim().toUpperCase())
                .nom(nomField.getText().trim())
                .prenom(prenomField.getText().trim())
                .email(emailField.getText().trim().toLowerCase())
                .telephone(telephoneField.getText().trim())
                .dateNaissance(parsedDate)
                .sexe((String) sexeCombo.getSelectedItem())
                .motDePasse("") // Le mot de passe sera géré séparément
                .role("patient")
                .build();
            updatedUser.setId(patient.getUtilisateur().getId());

            // Préparer le patient avec les nouvelles données
            Patient updatedPatient = new Patient();
            updatedPatient.setId(patient.getId());
            updatedPatient.setDossierMedical(dossierField.getText().trim());
            updatedPatient.setUtilisateur(updatedUser);

            // Récupérer le nouveau mot de passe
            String newPassword = new String(passwordField.getPassword()).trim();

            try {
                // Appeler le service de mise à jour
                boolean success = authService.updatePatient(updatedPatient, newPassword);
                
                if (success) {
                    updated = true;
                    JOptionPane.showMessageDialog(this, 
                        "Patient mis à jour avec succès !", 
                        "Succès", JOptionPane.INFORMATION_MESSAGE);
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(this, 
                        "Échec de la mise à jour", 
                        "Erreur", JOptionPane.ERROR_MESSAGE);
                }
            } catch (IllegalArgumentException e) {
                JOptionPane.showMessageDialog(this, 
                    e.getMessage(), 
                    "Erreur de validation", JOptionPane.ERROR_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, 
                    "Erreur lors de la mise à jour: " + e.getMessage(), 
                    "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }

        public boolean isUpdated() {
            return updated;
        }
    }
}