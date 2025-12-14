package com.gestionmedicale.views;

import com.gestionmedicale.exceptions.InvalidEmailException;
import com.gestionmedicale.exceptions.InvalidPhoneException;
import com.gestionmedicale.models.Utilisateur;
import com.gestionmedicale.services.AuthService;
import com.gestionmedicale.utils.ValidationUtil;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class RegisterFrame extends JFrame {
    // Composants du formulaire
    private JRadioButton hommeRadio, femmeRadio;
    private JTextField nomField, prenomField, cinField, telephoneField;
    private JTextField dateNaissanceField, emailField;
    private JPasswordField passwordField, confirmPasswordField;
    private ButtonGroup sexeGroup;
    private AuthService authService;
    
    // Couleurs
    private static final Color PRIMARY_COLOR = new Color(70, 130, 180);
    private static final Color SECONDARY_COLOR = new Color(240, 245, 250);
    private static final Color ERROR_COLOR = new Color(220, 53, 69);
    private static final Color SUCCESS_COLOR = new Color(40, 167, 69);
    
    public RegisterFrame() {
        authService = new AuthService();
        initializeUI();
    }
    
    private void initializeUI() {
        setTitle("Inscription - Gestion Médicale");
        setSize(800, 800);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        initComponents();
    }
    
    private void initComponents() {
        // Panel principal avec défilement
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(SECONDARY_COLOR);
        
        // Header
        JPanel headerPanel = createHeaderPanel();
        
        // Panel de formulaire avec défilement
        JPanel formPanel = createFormPanel();
        JScrollPane scrollPane = new JScrollPane(formPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        add(mainPanel);
        
        // Focus sur le premier champ
        SwingUtilities.invokeLater(() -> prenomField.requestFocus());
    }
    
    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(PRIMARY_COLOR);
        headerPanel.setPreferredSize(new Dimension(600, 100));
        headerPanel.setLayout(new GridBagLayout());
        
        JLabel titleLabel = new JLabel("CRÉER VOTRE COMPTE");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setForeground(Color.WHITE);
        
        JLabel subLabel = new JLabel("Inscrivez-vous en tant que patient ou médecin");
        subLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        subLabel.setForeground(new Color(220, 220, 220));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 0, 5, 0);
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        
        headerPanel.add(titleLabel, gbc);
        headerPanel.add(subLabel, gbc);
        
        return headerPanel;
    }
    
    private JPanel createFormPanel() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 5, 8, 5);
        gbc.gridx = 0;
        
        // ========== LIGNE 1: Genre ==========
        JLabel genreLabel = createLabel("Genre:");
        gbc.gridy = 0;
        gbc.gridwidth = 1;
        formPanel.add(genreLabel, gbc);
        
        JPanel genrePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 0));
        genrePanel.setBackground(Color.WHITE);
        
        hommeRadio = new JRadioButton("Homme");
        femmeRadio = new JRadioButton("Femme");
        
        hommeRadio.setFont(new Font("Arial", Font.PLAIN, 14));
        femmeRadio.setFont(new Font("Arial", Font.PLAIN, 14));
        
        sexeGroup = new ButtonGroup();
        sexeGroup.add(hommeRadio);
        sexeGroup.add(femmeRadio);
        hommeRadio.setSelected(true); // Par défaut
        
        genrePanel.add(hommeRadio);
        genrePanel.add(femmeRadio);
        
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        formPanel.add(genrePanel, gbc);
        
        // ========== LIGNE 2: Nom et Prénom ==========
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        
        JLabel nomLabel = createLabel("Nom:");
        formPanel.add(nomLabel, gbc);
        
        nomField = createTextField();
        gbc.gridx = 1;
        formPanel.add(nomField, gbc);
        
        JLabel prenomLabel = createLabel("Prénom:");
        gbc.gridx = 2;
        formPanel.add(prenomLabel, gbc);
        
        prenomField = createTextField();
        gbc.gridx = 3;
        formPanel.add(prenomField, gbc);
        
        // ========== LIGNE 3: CIN et Téléphone ==========
        gbc.gridx = 0;
        gbc.gridy = 2;
        
        JLabel cinLabel = createLabel("CIN:");
        formPanel.add(cinLabel, gbc);
        
        cinField = createTextField();
        cinField.setToolTipText("Format: 2 lettres + 6 chiffres (ex: AA123456)");
        gbc.gridx = 1;
        formPanel.add(cinField, gbc);
        
        JLabel telephoneLabel = createLabel("Téléphone:");
        gbc.gridx = 2;
        formPanel.add(telephoneLabel, gbc);
        
        telephoneField = createTextField();
        telephoneField.setToolTipText("Format: 06XXXXXXXX ou 07XXXXXXXX");
        gbc.gridx = 3;
        formPanel.add(telephoneField, gbc);
        
        // ========== LIGNE 4: Date de naissance ==========
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 1;
        
        JLabel dateLabel = createLabel("Date de naissance:");
        formPanel.add(dateLabel, gbc);
        
        dateNaissanceField = createTextField();
        dateNaissanceField.setToolTipText("Format: jj/mm/aaaa (ex: 01/01/1990)");
        gbc.gridx = 1;
        formPanel.add(dateNaissanceField, gbc);
        
        // Bouton calendrier
        JButton calendarBtn = new JButton("📅");
        calendarBtn.setFont(new Font("Arial", Font.PLAIN, 14));
        calendarBtn.setPreferredSize(new Dimension(40, 30));
        calendarBtn.setToolTipText("Sélectionner une date");
        calendarBtn.addActionListener(e -> showDatePicker());
        
        gbc.gridx = 2;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(calendarBtn, gbc);
        
        // Espace vide
        gbc.gridx = 3;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(Box.createHorizontalStrut(10), gbc);
        
        // ========== LIGNE 5: Email ==========
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 1;
        
        JLabel emailLabel = createLabel("Adresse Email:");
        formPanel.add(emailLabel, gbc);
        
        emailField = createTextField();
        emailField.setToolTipText("Format: exemple@domaine.com");
        gbc.gridx = 1;
        gbc.gridwidth = 3;
        formPanel.add(emailField, gbc);
        
        // ========== LIGNE 6: Mot de passe ==========
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 1;
        
        JLabel passwordLabel = createLabel("Mot de passe:");
        formPanel.add(passwordLabel, gbc);
        
        passwordField = createPasswordField();
        passwordField.setToolTipText("Au moins 6 caractères");
        gbc.gridx = 1;
        gbc.gridwidth = 3;
        formPanel.add(passwordField, gbc);
        
        // ========== LIGNE 7: Confirmation mot de passe ==========
        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.gridwidth = 1;
        
        JLabel confirmLabel = createLabel("Confirmation:");
        formPanel.add(confirmLabel, gbc);
        
        confirmPasswordField = createPasswordField();
        gbc.gridx = 1;
        gbc.gridwidth = 3;
        formPanel.add(confirmPasswordField, gbc);
        
        // ========== LIGNE 8: Type de compte ==========
        gbc.gridx = 0;
        gbc.gridy = 7;
        gbc.gridwidth = 1;
        
        JLabel typeLabel = createLabel("Type de compte:");
        formPanel.add(typeLabel, gbc);
        
        JPanel typePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 0));
        typePanel.setBackground(Color.WHITE);
        
        JRadioButton patientRadio = new JRadioButton("Patient");
        JRadioButton medecinRadio = new JRadioButton("Médecin");
        
        patientRadio.setFont(new Font("Arial", Font.PLAIN, 14));
        medecinRadio.setFont(new Font("Arial", Font.PLAIN, 14));
        
        ButtonGroup typeGroup = new ButtonGroup();
        typeGroup.add(patientRadio);
        typeGroup.add(medecinRadio);
        patientRadio.setSelected(true); // Par défaut patient
        
        typePanel.add(patientRadio);
        typePanel.add(medecinRadio);
        
        gbc.gridx = 1;
        gbc.gridwidth = 3;
        formPanel.add(typePanel, gbc);
        
        // ========== LIGNE 9: Boutons ==========
        gbc.gridx = 0;
        gbc.gridy = 8;
        gbc.gridwidth = 4;
        gbc.insets = new Insets(30, 0, 10, 0);
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        buttonPanel.setBackground(Color.WHITE);
        
        // Bouton S'inscrire
        JButton registerButton = createPrimaryButton("S'inscrire");
        registerButton.addActionListener(e -> performRegistration(
            patientRadio.isSelected()
        ));
        
        // Bouton Annuler
        JButton cancelButton = createSecondaryButton("Annuler");
        cancelButton.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(
                this,
                "Voulez-vous vraiment annuler l'inscription?",
                "Confirmation",
                JOptionPane.YES_NO_OPTION
            );
            
            if (confirm == JOptionPane.YES_OPTION) {
                new LoginFrame().setVisible(true);
                dispose();
            }
        });
        
        buttonPanel.add(registerButton);
        buttonPanel.add(cancelButton);
        
        formPanel.add(buttonPanel, gbc);
        
        // ========== LIGNE 10: Lien vers connexion ==========
        gbc.gridy = 9;
        gbc.insets = new Insets(20, 0, 0, 0);
        
        JPanel loginPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        loginPanel.setBackground(Color.WHITE);
        
        JLabel haveAccountLabel = new JLabel("Vous avez déjà un compte?");
        haveAccountLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        
        JButton loginButton = new JButton("Se connecter");
        loginButton.setBorderPainted(false);
        loginButton.setContentAreaFilled(false);
        loginButton.setForeground(PRIMARY_COLOR);
        loginButton.setFont(new Font("Arial", Font.BOLD, 12));
        loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginButton.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });
        
        loginPanel.add(haveAccountLabel);
        loginPanel.add(loginButton);
        
        formPanel.add(loginPanel, gbc);
        
        return formPanel;
    }
    
    // ========== MÉTHODES UTILITAIRES ==========
    
    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 12));
        label.setForeground(new Color(80, 80, 80));
        return label;
    }
    
    private JTextField createTextField() {
        JTextField field = new JTextField(15);
        field.setFont(new Font("Arial", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
        return field;
    }
    
    private JPasswordField createPasswordField() {
        JPasswordField field = new JPasswordField(15);
        field.setFont(new Font("Arial", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
        
        // Ajouter un bouton pour afficher/masquer le mot de passe
        JButton showPasswordBtn = new JButton("👁");
        showPasswordBtn.setFont(new Font("Arial", Font.PLAIN, 10));
        showPasswordBtn.setMargin(new Insets(0, 2, 0, 2));
        showPasswordBtn.setFocusPainted(false);
        showPasswordBtn.setBorderPainted(false);
        showPasswordBtn.setContentAreaFilled(false);
        showPasswordBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        showPasswordBtn.addActionListener(e -> {
            if (field.getEchoChar() == '\u2022') {
                field.setEchoChar((char) 0);
                showPasswordBtn.setText("🙈");
            } else {
                field.setEchoChar('\u2022');
                showPasswordBtn.setText("👁");
            }
        });
        
        // Créer un panel avec le champ et le bouton
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(field, BorderLayout.CENTER);
        panel.add(showPasswordBtn, BorderLayout.EAST);
        panel.setBackground(Color.WHITE);
        
        return field; // Retourner quand même le champ pour les événements
    }
    
    private JButton createPrimaryButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(PRIMARY_COLOR);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 30));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Effet hover
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(PRIMARY_COLOR.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(PRIMARY_COLOR);
            }
        });
        
        return button;
    }
    
    private JButton createSecondaryButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(Color.WHITE);
        button.setForeground(new Color(100, 100, 100));
        button.setFont(new Font("Arial", Font.PLAIN, 14));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(10, 30, 10, 30)
        ));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Effet hover
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(240, 240, 240));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(Color.WHITE);
            }
        });
        
        return button;
    }
    
    private void showDatePicker() {
        // Simuler un sélecteur de date simple
        String[] days = new String[31];
        String[] months = {"Janvier", "Février", "Mars", "Avril", "Mai", "Juin",
                          "Juillet", "Août", "Septembre", "Octobre", "Novembre", "Décembre"};
        String[] years = new String[100];
        
        // Remplir les arrays
        for (int i = 0; i < 31; i++) days[i] = String.valueOf(i + 1);
        for (int i = 0; i < 100; i++) years[i] = String.valueOf(1924 + i);
        
        JComboBox<String> dayCombo = new JComboBox<>(days);
        JComboBox<String> monthCombo = new JComboBox<>(months);
        JComboBox<String> yearCombo = new JComboBox<>(years);
        
        // Positionner sur l'année 2000
        yearCombo.setSelectedItem("2000");
        
        JPanel panel = new JPanel(new FlowLayout());
        panel.add(new JLabel("Jour:"));
        panel.add(dayCombo);
        panel.add(new JLabel("Mois:"));
        panel.add(monthCombo);
        panel.add(new JLabel("Année:"));
        panel.add(yearCombo);
        
        int result = JOptionPane.showConfirmDialog(
            this,
            panel,
            "Sélectionner la date de naissance",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );
        
        if (result == JOptionPane.OK_OPTION) {
            int day = Integer.parseInt((String) dayCombo.getSelectedItem());
            int month = monthCombo.getSelectedIndex() + 1;
            int year = Integer.parseInt((String) yearCombo.getSelectedItem());
            
            String dateStr = String.format("%02d/%02d/%04d", day, month, year);
            dateNaissanceField.setText(dateStr);
        }
    }
    
    // ========== LOGIQUE D'INSCRIPTION ==========
    
    private void performRegistration(boolean isPatient) {
        try {
            // 1. Valider tous les champs
            if (!validateAllFields()) {
                return;
            }
            
            // 2. Vérifier la disponibilité de l'email et CIN
            if (!authService.isEmailAvailable(emailField.getText().trim())) {
                JOptionPane.showMessageDialog(this,
                    "Cet email est déjà utilisé. Veuillez en choisir un autre.",
                    "Email indisponible",
                    JOptionPane.WARNING_MESSAGE);
                emailField.requestFocus();
                return;
            }
            
            if (!authService.isCinAvailable(cinField.getText().trim())) {
                JOptionPane.showMessageDialog(this,
                    "Ce CIN est déjà utilisé. Veuillez vérifier votre numéro de CIN.",
                    "CIN indisponible",
                    JOptionPane.WARNING_MESSAGE);
                cinField.requestFocus();
                return;
            }
            
            // 3. Créer l'objet Utilisateur
            Utilisateur utilisateur = new Utilisateur.Builder()
                .cin(cinField.getText().trim().toUpperCase())
                .nom(nomField.getText().trim())
                .prenom(prenomField.getText().trim())
                .email(emailField.getText().trim().toLowerCase())
                .telephone(telephoneField.getText().trim())
                .dateNaissance(ValidationUtil.parseFrenchDate(dateNaissanceField.getText().trim()))
                .sexe(hommeRadio.isSelected() ? "Homme" : "Femme")
                .motDePasse(new String(passwordField.getPassword()))
                .build();
            
            // 4. Effectuer l'inscription
            boolean success = authService.register(utilisateur, isPatient);
            
            if (success) {
                String message = isPatient ? 
                    "✅ Inscription réussie ! Votre dossier médical a été créé.\n" +
                    "Vous pouvez maintenant vous connecter." :
                    "✅ Compte médecin créé avec succès !\n" +
                    "Vous pouvez maintenant vous connecter.";
                
                JOptionPane.showMessageDialog(this,
                    message,
                    "Inscription réussie",
                    JOptionPane.INFORMATION_MESSAGE);
                
                // Retour à la page de login
                new LoginFrame().setVisible(true);
                dispose();
                
            } else {
                JOptionPane.showMessageDialog(this,
                    "❌ Une erreur est survenue lors de l'inscription.\n" +
                    "Veuillez réessayer ou contacter l'administrateur.",
                    "Erreur d'inscription",
                    JOptionPane.ERROR_MESSAGE);
            }
            
        } catch (InvalidEmailException e) {
            JOptionPane.showMessageDialog(this,
                "❌ " + e.getMessage(),
                "Email invalide",
                JOptionPane.ERROR_MESSAGE);
            emailField.requestFocus();
            
        } catch (InvalidPhoneException e) {
            JOptionPane.showMessageDialog(this,
                "❌ " + e.getMessage(),
                "Téléphone invalide",
                JOptionPane.ERROR_MESSAGE);
            telephoneField.requestFocus();
            
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this,
                "❌ " + e.getMessage(),
                "Données invalides",
                JOptionPane.ERROR_MESSAGE);
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "❌ Erreur inattendue: " + e.getMessage(),
                "Erreur",
                JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    private boolean validateAllFields() {
        // Vérifier que tous les champs sont remplis
        if (nomField.getText().trim().isEmpty()) {
            showFieldError(nomField, "Le nom est requis");
            return false;
        }
        
        if (prenomField.getText().trim().isEmpty()) {
            showFieldError(prenomField, "Le prénom est requis");
            return false;
        }
        
        if (cinField.getText().trim().isEmpty()) {
            showFieldError(cinField, "Le CIN est requis");
            return false;
        }
        
        if (telephoneField.getText().trim().isEmpty()) {
            showFieldError(telephoneField, "Le téléphone est requis");
            return false;
        }
        
        if (dateNaissanceField.getText().trim().isEmpty()) {
            showFieldError(dateNaissanceField, "La date de naissance est requise");
            return false;
        }
        
        if (emailField.getText().trim().isEmpty()) {
            showFieldError(emailField, "L'email est requis");
            return false;
        }
        
        if (passwordField.getPassword().length == 0) {
            showFieldError(passwordField, "Le mot de passe est requis");
            return false;
        }
        
        if (confirmPasswordField.getPassword().length == 0) {
            showFieldError(confirmPasswordField, "Veuillez confirmer votre mot de passe");
            return false;
        }
        
        // Vérifier la correspondance des mots de passe
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());
        
        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this,
                "❌ Les mots de passe ne correspondent pas",
                "Mot de passe incorrect",
                JOptionPane.ERROR_MESSAGE);
            
            passwordField.setText("");
            confirmPasswordField.setText("");
            passwordField.requestFocus();
            return false;
        }
        
        // Valider la date de naissance
        try {
            Date birthDate = ValidationUtil.parseFrenchDate(dateNaissanceField.getText().trim());
            
            // Vérifier si la personne est majeure (pour patient)
            if (!ValidationUtil.isAdult(birthDate)) {
                int confirm = JOptionPane.showConfirmDialog(this,
                    "Le patient est mineur. Voulez-vous continuer?",
                    "Patient mineur",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
                
                if (confirm != JOptionPane.YES_OPTION) {
                    return false;
                }
            }
            
        } catch (IllegalArgumentException e) {
            showFieldError(dateNaissanceField, "Date invalide. Format: jj/mm/aaaa");
            return false;
        }
        
        return true;
    }
    
    private void showFieldError(JComponent component, String message) {
        component.setBorder(BorderFactory.createLineBorder(ERROR_COLOR, 2));
        component.requestFocus();
        
        // Timer pour retirer la bordure rouge après 3 secondes
        Timer timer = new Timer(3000, e -> {
            if (component instanceof JTextField) {
                component.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                    BorderFactory.createEmptyBorder(5, 8, 5, 8)
                ));
            } else if (component instanceof JPasswordField) {
                component.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                    BorderFactory.createEmptyBorder(5, 8, 5, 8)
                ));
            }
        });
        timer.setRepeats(false);
        timer.start();
        
        JOptionPane.showMessageDialog(this,
            "❌ " + message,
            "Champ invalide",
            JOptionPane.WARNING_MESSAGE);
    }
}