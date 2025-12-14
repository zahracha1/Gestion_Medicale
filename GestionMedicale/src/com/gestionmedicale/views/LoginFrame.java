package com.gestionmedicale.views;

import com.gestionmedicale.services.AuthService;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import javax.imageio.ImageIO;

public class LoginFrame extends JFrame {
    private JTextField emailField;
    private JPasswordField passwordField;
    private AuthService authService;
    private Image backgroundImage;
    private boolean isMaximized = false;
    private Rectangle normalBounds;
    
    public LoginFrame() {
        authService = new AuthService();
        loadBackgroundImage();
        initializeUI();
    }
    
    private void loadBackgroundImage() {
        try {
            File imageFile = new File("src\\ressources\\images\\login-bg.jpeg");
            System.out.println("Recherche de l'image à: " + imageFile.getAbsolutePath());
            System.out.println("Le fichier existe: " + imageFile.exists());
            
            if (imageFile.exists()) {
                backgroundImage = ImageIO.read(imageFile);
                System.out.println("Image chargée avec succès!");
            } else {
                System.out.println("Fichier image non trouvé.");
                backgroundImage = null;
            }
            
        } catch (Exception e) {
            System.err.println("Erreur de chargement de l'image: " + e.getMessage());
            backgroundImage = null;
        }
    }
    
    private void initializeUI() {
        setTitle("Connexion - Gestion Médicale");
        setSize(1100, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setUndecorated(true);
        
        initComponents();
    }
    
    private void initComponents() {
        // Panel principal avec BorderLayout
        JPanel mainPanel = new JPanel(new BorderLayout());
        
        // ========== PARTIE GAUCHE (IMAGE) ==========
        JPanel leftPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                if (backgroundImage != null) {
                    // Ajuster l'image pour remplir le panel sans déformation
                    int panelWidth = getWidth();
                    int panelHeight = getHeight();
                    int imgWidth = backgroundImage.getWidth(null);
                    int imgHeight = backgroundImage.getHeight(null);
                    
                    double imgRatio = (double) imgWidth / imgHeight;
                    double panelRatio = (double) panelWidth / panelHeight;
                    
                    int drawWidth, drawHeight, drawX, drawY;
                    
                    if (panelRatio > imgRatio) {
                        // Panel plus large que l'image - ajuster la hauteur
                        drawHeight = panelHeight;
                        drawWidth = (int) (drawHeight * imgRatio);
                        drawX = (panelWidth - drawWidth) / 2;
                        drawY = 0;
                    } else {
                        // Panel plus étroit que l'image - ajuster la largeur
                        drawWidth = panelWidth;
                        drawHeight = (int) (drawWidth / imgRatio);
                        drawX = 0;
                        drawY = (panelHeight - drawHeight) / 2;
                    }
                    
                    // Dessiner l'image avec qualité
                    g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                    g2d.drawImage(backgroundImage, drawX, drawY, drawWidth, drawHeight, this);
                    
                    // Superposer un dégradé sombre
                    GradientPaint gradient = new GradientPaint(
                        0, 0, new Color(74, 107, 175, 180),
                        0, panelHeight, new Color(58, 83, 155, 200)
                    );
                    g2d.setPaint(gradient);
                    g2d.fillRect(0, 0, panelWidth, panelHeight);
                    
                } else {
                    // Fond par défaut
                    GradientPaint gradient = new GradientPaint(
                        0, 0, new Color(74, 107, 175),
                        getWidth(), getHeight(), new Color(58, 83, 155)
                    );
                    g2d.setPaint(gradient);
                    g2d.fillRect(0, 0, getWidth(), getHeight());
                }
            }
        };
        leftPanel.setPreferredSize(new Dimension(600, 800));
        
        // Contenu de la partie gauche (centré)
        JPanel leftContent = new JPanel(new GridBagLayout());
        leftContent.setOpaque(false);
        
        GridBagConstraints leftGbc = new GridBagConstraints();
        leftGbc.gridwidth = GridBagConstraints.REMAINDER;
        leftGbc.insets = new Insets(10, 0, 10, 0);
        
        // Logo
        JLabel medicalIcon = new JLabel("⚕") {
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(120, 120);
            }
        };
        medicalIcon.setFont(new Font("Segoe UI", Font.PLAIN, 100));
        medicalIcon.setForeground(Color.WHITE);
        medicalIcon.setHorizontalAlignment(SwingConstants.CENTER);
        
        leftGbc.gridy = 0;
        leftGbc.insets = new Insets(0, 0, 30, 0);
        leftContent.add(medicalIcon, leftGbc);
        
        // Titre principal
        JLabel mainTitle = new JLabel("GESTION MÉDICALE");
        mainTitle.setFont(new Font("Segoe UI", Font.BOLD, 42));
        mainTitle.setForeground(Color.WHITE);
        mainTitle.setHorizontalAlignment(SwingConstants.CENTER);
        
        leftGbc.gridy = 1;
        leftGbc.insets = new Insets(0, 0, 20, 0);
        leftContent.add(mainTitle, leftGbc);
        
        // Description
        JLabel description = new JLabel("<html><div style='text-align: center; width: 400px;'>Votre solution complète pour la gestion<br>des dossiers médicaux et des patients</div></html>");
        description.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        description.setForeground(new Color(240, 240, 240));
        description.setHorizontalAlignment(SwingConstants.CENTER);
        
        leftGbc.gridy = 2;
        leftGbc.insets = new Insets(0, 0, 0, 0);
        leftContent.add(description, leftGbc);
        
        leftPanel.add(leftContent, BorderLayout.CENTER);
        
        // ========== PARTIE DROITE (FORMULAIRE) ==========
        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBackground(new Color(250, 250, 255));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridwidth = 1;
        
        // Boutons de contrôle de fenêtre
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        controlPanel.setBackground(new Color(250, 250, 255));
        controlPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 40, 20));
        
        // Bouton réduire
        JButton minimizeButton = createControlButton("─", 18);
        minimizeButton.addActionListener(e -> setState(JFrame.ICONIFIED));
        
        // Bouton agrandir/restaurer
        JButton maximizeButton = createControlButton("□", 16);
        maximizeButton.addActionListener(e -> toggleMaximize());
        
        // Bouton fermer
        JButton closeButton = createControlButton("×", 22);
        closeButton.addActionListener(e -> System.exit(0));
        
        controlPanel.add(minimizeButton);
        controlPanel.add(maximizeButton);
        controlPanel.add(closeButton);
        
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 0, 0);
        rightPanel.add(controlPanel, gbc);
        
        // Conteneur pour le formulaire
        JPanel formContainer = new JPanel(new GridBagLayout());
        formContainer.setBackground(new Color(250, 250, 255));
        formContainer.setBorder(BorderFactory.createEmptyBorder(0, 80, 0, 80));
        
        GridBagConstraints formGbc = new GridBagConstraints();
        formGbc.fill = GridBagConstraints.HORIZONTAL;
        formGbc.gridx = 0;
        formGbc.gridwidth = 1;
        
        // Titre du formulaire
        JLabel welcomeLabel = new JLabel("Content de vous revoir");
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        welcomeLabel.setForeground(new Color(50, 50, 50));
        
        formGbc.gridy = 0;
        formGbc.insets = new Insets(0, 0, 10, 0);
        formContainer.add(welcomeLabel, formGbc);
        
        // Sous-titre
        JLabel subtitleLabel = new JLabel("Connectez-vous à votre compte");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subtitleLabel.setForeground(new Color(120, 120, 120));
        
        formGbc.gridy = 1;
        formGbc.insets = new Insets(0, 0, 50, 0);
        formContainer.add(subtitleLabel, formGbc);
        
        // Champ Email
        JLabel emailLabel = new JLabel("Adresse Email");
        emailLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        emailLabel.setForeground(new Color(80, 80, 80));
        
        formGbc.gridy = 2;
        formGbc.insets = new Insets(0, 0, 8, 0);
        formContainer.add(emailLabel, formGbc);
        
        emailField = createModernTextField("exemple@email.com");
        emailField.setPreferredSize(new Dimension(400, 50));
        formGbc.gridy = 3;
        formGbc.insets = new Insets(0, 0, 25, 0);
        formContainer.add(emailField, formGbc);
        
        // Champ Mot de passe
        JLabel passwordLabel = new JLabel("Mot de passe");
        passwordLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        passwordLabel.setForeground(new Color(80, 80, 80));
        
        formGbc.gridy = 4;
        formGbc.insets = new Insets(0, 0, 8, 0);
        formContainer.add(passwordLabel, formGbc);
        
        passwordField = createModernPasswordField();
        passwordField.setPreferredSize(new Dimension(400, 50));
        formGbc.gridy = 5;
        formGbc.insets = new Insets(0, 0, 15, 0);
        formContainer.add(passwordField, formGbc);
        
        // Lien mot de passe oublié
        JButton forgotPasswordBtn = new JButton("Mot de passe oublié ?");
        forgotPasswordBtn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        forgotPasswordBtn.setForeground(new Color(74, 107, 175));
        forgotPasswordBtn.setBorderPainted(false);
        forgotPasswordBtn.setContentAreaFilled(false);
        forgotPasswordBtn.setFocusPainted(false);
        forgotPasswordBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        forgotPasswordBtn.setHorizontalAlignment(SwingConstants.RIGHT);
        
        forgotPasswordBtn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                forgotPasswordBtn.setForeground(new Color(58, 83, 155));
                forgotPasswordBtn.setText("<html><u>Mot de passe oublié ?</u></html>");
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                forgotPasswordBtn.setForeground(new Color(74, 107, 175));
                forgotPasswordBtn.setText("Mot de passe oublié ?");
            }
        });
        
        formGbc.gridy = 6;
        formGbc.anchor = GridBagConstraints.EAST;
        formGbc.insets = new Insets(0, 0, 30, 0);
        formContainer.add(forgotPasswordBtn, formGbc);
        
        // Bouton Connexion
        JButton loginButton = createPrimaryButton("Se connecter");
        loginButton.setPreferredSize(new Dimension(400, 55));
        formGbc.gridy = 7;
        formGbc.anchor = GridBagConstraints.CENTER;
        formGbc.insets = new Insets(10, 0, 40, 0);
        formContainer.add(loginButton, formGbc);
        
        // Séparateur avec "ou"
        JPanel separatorPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        separatorPanel.setBackground(new Color(250, 250, 255));
        
        JSeparator sep1 = new JSeparator();
        sep1.setPreferredSize(new Dimension(150, 1));
        sep1.setForeground(new Color(220, 220, 220));
        
        JLabel orLabel = new JLabel("ou");
        orLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        orLabel.setForeground(new Color(150, 150, 150));
        
        JSeparator sep2 = new JSeparator();
        sep2.setPreferredSize(new Dimension(150, 1));
        sep2.setForeground(new Color(220, 220, 220));
        
        separatorPanel.add(sep1);
        separatorPanel.add(orLabel);
        separatorPanel.add(sep2);
        
        formGbc.gridy = 8;
        formGbc.insets = new Insets(0, 0, 40, 0);
        formContainer.add(separatorPanel, formGbc);
        
        // Texte inscription
        JPanel registerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        registerPanel.setBackground(new Color(250, 250, 255));
        
        JLabel registerLabel = new JLabel("Nouveau sur Gestion Médicale ?");
        registerLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        registerLabel.setForeground(new Color(150, 150, 150));
        
        JButton registerButton = new JButton("Créer un compte");
        registerButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        registerButton.setForeground(new Color(74, 107, 175));
        registerButton.setBorderPainted(false);
        registerButton.setContentAreaFilled(false);
        registerButton.setFocusPainted(false);
        registerButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        registerButton.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));
        
        registerButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                registerButton.setForeground(new Color(58, 83, 155));
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                registerButton.setForeground(new Color(74, 107, 175));
            }
        });
        
        registerPanel.add(registerLabel);
        registerPanel.add(registerButton);
        
        formGbc.gridy = 9;
        formGbc.insets = new Insets(0, 0, 0, 0);
        formContainer.add(registerPanel, formGbc);
        
        gbc.gridy = 1;
        gbc.weighty = 1;
        gbc.anchor = GridBagConstraints.CENTER;
        rightPanel.add(formContainer, gbc);
        
        // Ajouter les deux panels au panel principal
        mainPanel.add(leftPanel, BorderLayout.WEST);
        mainPanel.add(rightPanel, BorderLayout.CENTER);
        
        add(mainPanel);
        
        // ========== ACTIONS ==========
        
        // Connexion
        loginButton.addActionListener(e -> performLogin());
        
        // Enter pour se connecter
        emailField.addActionListener(e -> performLogin());
        passwordField.addActionListener(e -> performLogin());
        
        // Créer compte
        registerButton.addActionListener(e -> {
            new RegisterFrame().setVisible(true);
            dispose();
        });
        
        // Mot de passe oublié
        forgotPasswordBtn.addActionListener(e -> showForgotPasswordDialog());
        
        // Focus sur email au démarrage
        SwingUtilities.invokeLater(() -> emailField.requestFocus());
    }
    
    private JButton createControlButton(String text, int fontSize) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.PLAIN, fontSize));
        button.setForeground(new Color(120, 120, 120));
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (text.equals("×")) {
                    button.setForeground(new Color(220, 53, 69));
                } else {
                    button.setForeground(new Color(74, 107, 175));
                }
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                button.setForeground(new Color(120, 120, 120));
            }
        });
        
        return button;
    }
    
    private void toggleMaximize() {
        if (normalBounds == null) {
            normalBounds = getBounds();
        }
        
        if (isMaximized) {
            // Restaurer la taille normale
            setBounds(normalBounds);
            isMaximized = false;
        } else {
            // Maximiser
            GraphicsDevice gd = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
            Rectangle bounds = gd.getDefaultConfiguration().getBounds();
            
            // Réduire légèrement pour voir la barre des tâches
            bounds.y += 30;
            bounds.height -= 60;
            
            setBounds(bounds);
            isMaximized = true;
        }
    }
    
    private JTextField createModernTextField(String placeholder) {
        return new JTextField(30) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Fond
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                
                // Bordure
                if (hasFocus()) {
                    g2.setColor(new Color(74, 107, 175));
                    g2.setStroke(new BasicStroke(2));
                } else {
                    g2.setColor(new Color(230, 230, 230));
                    g2.setStroke(new BasicStroke(1));
                }
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 10, 10);
                
                super.paintComponent(g);
                
                // Placeholder
                if (getText().isEmpty() && !hasFocus()) {
                    g2.setColor(new Color(180, 180, 180));
                    g2.setFont(getFont().deriveFont(Font.PLAIN, 14f));
                    FontMetrics fm = g2.getFontMetrics();
                    int x = 15;
                    int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                    g2.drawString(placeholder, x, y);
                }
            }
            
            @Override
            public Insets getInsets() {
                return new Insets(15, 20, 15, 20);
            }
        };
    }
    
    private JPasswordField createModernPasswordField() {
        return new JPasswordField(30) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Fond
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                
                // Bordure
                if (hasFocus()) {
                    g2.setColor(new Color(74, 107, 175));
                    g2.setStroke(new BasicStroke(2));
                } else {
                    g2.setColor(new Color(230, 230, 230));
                    g2.setStroke(new BasicStroke(1));
                }
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 10, 10);
                
                super.paintComponent(g);
                
                // Placeholder
                if (getPassword().length == 0 && !hasFocus()) {
                    g2.setColor(new Color(180, 180, 180));
                    g2.setFont(getFont().deriveFont(Font.PLAIN, 14f));
                    FontMetrics fm = g2.getFontMetrics();
                    int x = 15;
                    int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                    g2.drawString("Votre mot de passe", x, y);
                }
            }
            
            @Override
            public Insets getInsets() {
                return new Insets(15, 20, 15, 20);
            }
        };
    }
    
    private JButton createPrimaryButton(String text) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Fond avec effet hover
                if (getModel().isPressed()) {
                    g2.setColor(new Color(58, 83, 155));
                } else if (getModel().isRollover()) {
                    g2.setColor(new Color(64, 97, 165));
                } else {
                    g2.setColor(new Color(74, 107, 175));
                }
                
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                
                // Ombre légère
                g2.setColor(new Color(74, 107, 175, 100));
                g2.fillRoundRect(0, 5, getWidth(), getHeight()-5, 10, 10);
                
                // Texte
                g2.setColor(Color.WHITE);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(getText(), x, y);
            }
        };
        
        button.setFont(new Font("Segoe UI", Font.BOLD, 16));
        button.setForeground(Color.WHITE);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(400, 55));
        
        return button;
    }
    
    private void showForgotPasswordDialog() {
        JDialog dialog = new JDialog(this, "Réinitialiser le mot de passe", true);
        dialog.setSize(350, 180);
        dialog.setLocationRelativeTo(this);
        dialog.setUndecorated(true);
        
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                g2d.setColor(Color.WHITE);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                
                g2d.setColor(new Color(74, 107, 175));
                g2d.setStroke(new BasicStroke(2));
                g2d.drawRoundRect(1, 1, getWidth()-2, getHeight()-2, 15, 15);
            }
        };
        
        panel.setLayout(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.insets = new Insets(5, 0, 10, 0);
        
        JLabel label = new JLabel("Entrez votre email pour réinitialisation:");
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        panel.add(label, gbc);
        
        JTextField emailField = new JTextField(20);
        emailField.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        panel.add(emailField, gbc);
        
        JButton sendButton = createPrimaryButton("Envoyer");
        sendButton.setPreferredSize(new Dimension(120, 35));
        
        gbc.insets = new Insets(15, 0, 0, 0);
        panel.add(sendButton, gbc);
        
        sendButton.addActionListener(e -> {
            String email = emailField.getText().trim();
            if (email.isEmpty()) {
                JOptionPane.showMessageDialog(dialog,
                    "Veuillez entrer votre adresse email",
                    "Erreur",
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            JOptionPane.showMessageDialog(dialog,
                "Un lien de réinitialisation a été envoyé à " + email,
                "Email envoyé",
                JOptionPane.INFORMATION_MESSAGE);
            dialog.dispose();
        });
        
        // Fermer en cliquant en dehors
        dialog.addWindowFocusListener(new WindowAdapter() {
            @Override
            public void windowLostFocus(WindowEvent e) {
                dialog.dispose();
            }
        });
        
        dialog.add(panel, BorderLayout.CENTER);
        dialog.setVisible(true);
    }
    
    private void performLogin() {
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());
        
        if (email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Veuillez remplir tous les champs",
                "Champs requis",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Stocker le bouton dans une variable finale
        final JButton[] loginButtonRef = new JButton[1];
        
        // Trouver le bouton et le stocker
        Component[] components = getContentPane().getComponents();
        for (Component comp : components) {
            if (comp instanceof JButton && "Se connecter".equals(((JButton) comp).getText())) {
                loginButtonRef[0] = (JButton) comp;
                break;
            }
        }
        
        if (loginButtonRef[0] != null) {
            loginButtonRef[0].setText("Connexion...");
            loginButtonRef[0].setEnabled(false);
        }
        
        new Thread(() -> {
            try {
                var userOpt = authService.login(email, password);
                
                SwingUtilities.invokeLater(() -> {
                    if (loginButtonRef[0] != null) {
                        loginButtonRef[0].setText("Se connecter");
                        loginButtonRef[0].setEnabled(true);
                    }
                    
                    if (userOpt.isPresent()) {
                        var user = userOpt.get();
                        String message = "Bienvenue " + user.getNomComplet();
                        
                        if (authService.isMedecin(user)) {
                            message = "Bienvenue Docteur " + user.getNomComplet();
                            new DashboardMedecinFrame(user).setVisible(true);
                        } else {
                            new DashboardPatientFrame(user).setVisible(true);
                        }
                        
                        JOptionPane.showMessageDialog(LoginFrame.this,
                            message,
                            "Connexion réussie",
                            JOptionPane.INFORMATION_MESSAGE);
                        
                        dispose();
                        
                    } else {
                        JOptionPane.showMessageDialog(LoginFrame.this,
                            "Email ou mot de passe incorrect",
                            "Échec de connexion",
                            JOptionPane.ERROR_MESSAGE);
                        
                        passwordField.setText("");
                        passwordField.requestFocus();
                    }
                });
                
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> {
                    if (loginButtonRef[0] != null) {
                        loginButtonRef[0].setText("Se connecter");
                        loginButtonRef[0].setEnabled(true);
                    }
                    
                    JOptionPane.showMessageDialog(LoginFrame.this,
                        "Erreur de connexion au serveur",
                        "Erreur",
                        JOptionPane.ERROR_MESSAGE);
                });
            }
        }).start();
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }
}