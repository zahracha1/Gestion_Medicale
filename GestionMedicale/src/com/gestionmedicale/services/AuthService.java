package com.gestionmedicale.services;

import com.gestionmedicale.dao.PatientDAO;
import com.gestionmedicale.dao.UtilisateurDAO;
import com.gestionmedicale.exceptions.InvalidEmailException;
import com.gestionmedicale.exceptions.InvalidPhoneException;
import com.gestionmedicale.exceptions.PatientNotFoundException;
import com.gestionmedicale.models.Patient;
import com.gestionmedicale.models.Utilisateur;
import com.gestionmedicale.utils.ValidationUtil;
import java.util.Date;
import java.util.List;
import java.util.Optional;

public class AuthService {
    private UtilisateurDAO utilisateurDAO;
    private PatientDAO patientDAO;
    
    public AuthService() {
        this.utilisateurDAO = new UtilisateurDAO();
        this.patientDAO = new PatientDAO();
    }
    
    
  
    public Optional<Utilisateur> login(String email, String password) {
        if (email == null || email.trim().isEmpty() || 
            password == null || password.trim().isEmpty()) {
            return Optional.empty();
        }
        
        return utilisateurDAO.authenticate(email.trim(), password.trim());
    }
    

    public boolean register(Utilisateur utilisateur, boolean isPatient) 
            throws InvalidEmailException, InvalidPhoneException {
        

        validateUtilisateur(utilisateur);

        if (utilisateurDAO.emailExists(utilisateur.getEmail())) {
            throw new IllegalArgumentException("Cet email est déjà utilisé");
        }
        
   
        if (utilisateurDAO.findByCin(utilisateur.getCin()).isPresent()) {
            throw new IllegalArgumentException("Ce CIN est déjà utilisé");
        }
        

        utilisateur.setRole(isPatient ? "patient" : "medecin");
        
   
        boolean userCreated = utilisateurDAO.create(utilisateur);
        
        if (userCreated && isPatient) {
     
            String dossierMedical = generateDossierMedical(utilisateur);
            Patient patient = new Patient(utilisateur.getId(), dossierMedical);
            return patientDAO.create(patient);
        }
        
        return userCreated;
    }
    
    /**
     * Valide les données d'un utilisateur
     */
    private void validateUtilisateur(Utilisateur utilisateur) 
            throws InvalidEmailException, InvalidPhoneException {
        
        if (utilisateur == null) {
            throw new IllegalArgumentException("L'utilisateur ne peut pas être null");
        }

        try {
            ValidationUtil.validateEmail(utilisateur.getEmail());
        } catch (IllegalArgumentException e) {
            throw new InvalidEmailException(utilisateur.getEmail(), e.getMessage());
        }
        
        if (utilisateur.getTelephone() != null && !utilisateur.getTelephone().trim().isEmpty()) {
            try {
                ValidationUtil.validatePhone(utilisateur.getTelephone());
            } catch (IllegalArgumentException e) {
                throw new InvalidPhoneException(utilisateur.getTelephone(), e.getMessage());
            }
        }
        
        try {
            ValidationUtil.validateCIN(utilisateur.getCin());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("CIN invalide: " + e.getMessage());
        }
        
        try {
            ValidationUtil.validatePassword(utilisateur.getMotDePasse());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Mot de passe invalide: " + e.getMessage());
        }
        
        // Validation date de naissance
        if (utilisateur.getDateNaissance() == null) {
            throw new IllegalArgumentException("La date de naissance est requise");
        }
        
        if (utilisateur.getDateNaissance().after(new Date())) {
            throw new IllegalArgumentException("La date de naissance ne peut pas être future");
        }
    }
    

    private String generateDossierMedical(Utilisateur utilisateur) {
        String initials = "";
        if (utilisateur.getPrenom().length() > 0 && utilisateur.getNom().length() > 0) {
            initials = (utilisateur.getPrenom().charAt(0) + "" + 
                       utilisateur.getNom().charAt(0)).toUpperCase();
        }
        
        String dateNaissance = new java.text.SimpleDateFormat("yyyy-MM-dd")
            .format(utilisateur.getDateNaissance());
        
        return initials + "-" + dateNaissance;
    }
    
    
  
    public boolean updatePatient(int patientId, Patient patient) {
        Optional<Patient> existingPatientOpt = patientDAO.findById(patientId);
        if (existingPatientOpt.isEmpty()) {
            return false;
        }
        
        Patient existingPatient = existingPatientOpt.get();
        
        if (patient.getDossierMedical() != null && !patient.getDossierMedical().trim().isEmpty()) {
            existingPatient.setDossierMedical(patient.getDossierMedical());
        }
        
        return patientDAO.update(existingPatient);
    }
    
    public boolean updatePatientWithUserInfo(int patientId, Utilisateur userInfo, String dossierMedical) 
            throws InvalidEmailException, InvalidPhoneException {
        
        Optional<Patient> patientOpt = patientDAO.findById(patientId);
        if (patientOpt.isEmpty()) {
            throw new IllegalArgumentException("Patient non trouvé avec ID: " + patientId);
        }
        
        Patient patient = patientOpt.get();
        Utilisateur existingUser = patient.getUtilisateur();
        
        if (existingUser == null) {
            throw new IllegalArgumentException("Utilisateur non trouvé pour le patient ID: " + patientId);
        }
        
        validateUtilisateurForUpdate(existingUser, userInfo);
        
        if (userInfo.getNom() != null) existingUser.setNom(userInfo.getNom().trim());
        if (userInfo.getPrenom() != null) existingUser.setPrenom(userInfo.getPrenom().trim());
        
        if (userInfo.getEmail() != null) {
            String email = userInfo.getEmail().trim();
            if (!email.equalsIgnoreCase(existingUser.getEmail())) {
                Optional<Utilisateur> otherUser = utilisateurDAO.findByEmail(email);
                if (otherUser.isPresent() && otherUser.get().getId() != existingUser.getId()) {
                    throw new IllegalArgumentException("Cet email est déjà utilisé");
                }
                ValidationUtil.validateEmail(email);
                existingUser.setEmail(email);
            }
        }
        
        if (userInfo.getTelephone() != null) {
            String phone = userInfo.getTelephone().trim();
            if (!phone.equals(existingUser.getTelephone())) {
                ValidationUtil.validatePhone(phone);
                existingUser.setTelephone(phone);
            }
        }
        
        if (userInfo.getSexe() != null) existingUser.setSexe(userInfo.getSexe());
        if (userInfo.getDateNaissance() != null) existingUser.setDateNaissance(userInfo.getDateNaissance());
        
        boolean userUpdated = utilisateurDAO.update(existingUser);
        
        boolean patientUpdated = true;
        if (dossierMedical != null && !dossierMedical.trim().isEmpty()) {
            patient.setDossierMedical(dossierMedical.trim());
            patientUpdated = patientDAO.update(patient);
        }
        
        return userUpdated && patientUpdated;
    }
    
    private void validateUtilisateurForUpdate(Utilisateur existingUser, Utilisateur newInfo) 
            throws InvalidEmailException, InvalidPhoneException {
        
        if (newInfo.getEmail() != null && !newInfo.getEmail().trim().isEmpty()) {
            try {
                ValidationUtil.validateEmail(newInfo.getEmail().trim());
            } catch (IllegalArgumentException e) {
                throw new InvalidEmailException(newInfo.getEmail(), e.getMessage());
            }
        }
        
        if (newInfo.getTelephone() != null && !newInfo.getTelephone().trim().isEmpty()) {
            try {
                ValidationUtil.validatePhone(newInfo.getTelephone().trim());
            } catch (IllegalArgumentException e) {
                throw new InvalidPhoneException(newInfo.getTelephone(), e.getMessage());
            }
        }
    }
    
 
    public boolean deletePatient(int patientId) {
        // Récupérer le patient
        Optional<Patient> patientOpt = patientDAO.findById(patientId);
        if (patientOpt.isEmpty()) {
            throw new IllegalArgumentException("Patient non trouvé avec ID: " + patientId);
        }
        
        Patient patient = patientOpt.get();
        Utilisateur utilisateur = patient.getUtilisateur();
        
        if (utilisateur == null) {
            throw new IllegalArgumentException("Utilisateur non trouvé pour le patient ID: " + patientId);
        }
        
        int userId = utilisateur.getId();
        
        boolean patientDeleted = patientDAO.delete(patientId);
        
        if (patientDeleted) {
           
            return utilisateurDAO.delete(userId);
        }
        
        return false;
    }

    public boolean createPatient(Utilisateur userInfo, String dossierMedical) 
            throws InvalidEmailException, InvalidPhoneException {
        
        validateUtilisateur(userInfo);
        
        if (utilisateurDAO.emailExists(userInfo.getEmail())) {
            throw new IllegalArgumentException("Cet email est déjà utilisé");
        }

        if (utilisateurDAO.findByCin(userInfo.getCin()).isPresent()) {
            throw new IllegalArgumentException("Ce CIN est déjà utilisé");
        }
        
        userInfo.setRole("patient");
        

        boolean userCreated = utilisateurDAO.create(userInfo);
        
        if (userCreated) {
            String finalDossierMedical = dossierMedical;
            if (finalDossierMedical == null || finalDossierMedical.trim().isEmpty()) {
                finalDossierMedical = generateDossierMedical(userInfo);
            }

            Patient patient = new Patient(userInfo.getId(), finalDossierMedical.trim());
            return patientDAO.create(patient);
        }
        
        return false;
    }

    public List<Patient> advancedPatientSearch(String nom, String prenom, String cin, 
                                             String dossierMedical, String telephone) {
        return patientDAO.advancedSearch(nom, prenom, cin, dossierMedical, telephone);
    }
    

    public long countPatients() {
        return patientDAO.count();
    }
    

    public List<Patient> getRecentPatients(int limit) {
        return patientDAO.findRecent(limit);
    }
    
    public boolean dossierMedicalExists(String dossierMedical) {
        return patientDAO.findByDossierMedical(dossierMedical).isPresent();
    }
    
 
    public String generateUniqueDossierMedical(Utilisateur utilisateur) {
        String baseDossier = generateDossierMedical(utilisateur);
        String dossier = baseDossier;
        int counter = 1;
        
        while (dossierMedicalExists(dossier)) {
            dossier = baseDossier + "-" + counter;
            counter++;
        }
        
        return dossier;
    }

    public Optional<Utilisateur> getUserById(int id) {
        return utilisateurDAO.findById(id);
    }
    
 
    public Utilisateur getUserByIdOrThrow(int id) {
        return utilisateurDAO.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Utilisateur non trouvé avec ID: " + id));
    }
    
    /**
     * Récupère un utilisateur par son email
     */
    public Optional<Utilisateur> getUserByEmail(String email) {
        return utilisateurDAO.findByEmail(email);
    }
    
    /**
     * Récupère un utilisateur par son CIN
     */
    public Optional<Utilisateur> getUserByCin(String cin) {
        return utilisateurDAO.findByCin(cin);
    }
    
    /**
     * Récupère un utilisateur par son téléphone
     */
    public Optional<Utilisateur> getUserByTelephone(String telephone) {
        // On utilise la recherche générale avec filtre
        return utilisateurDAO.search(telephone).stream()
            .filter(u -> telephone.equals(u.getTelephone()))
            .findFirst();
    }
    
    // ========== RECHERCHE DE PATIENTS ==========
    
    /**
     * Récupère un patient par son ID
     */
    public Optional<Patient> getPatientById(int id) {
        return patientDAO.findById(id);
    }
    
    /**
     * Récupère un patient par son ID (avec exception)
     */
    public Patient getPatientByIdOrThrow(int id) throws PatientNotFoundException {
        return patientDAO.findById(id)
            .orElseThrow(() -> new PatientNotFoundException(
                "Patient non trouvé avec ID: " + id
            ));
    }
    
    /**
     * Récupère le patient associé à un utilisateur
     */
    public Optional<Patient> getPatientForUser(int userId) {
        return patientDAO.findByUserId(userId);
    }
    
    /**
     * Récupère le patient associé à un utilisateur (avec exception)
     */
    public Patient getPatientForUserOrThrow(int userId) throws PatientNotFoundException {
        return patientDAO.findByUserId(userId)
            .orElseThrow(() -> new PatientNotFoundException(
                "Aucun patient trouvé pour l'utilisateur ID: " + userId
            ));
    }
    
    /**
     * Récupère un patient par son CIN
     */
    public Optional<Patient> findPatientByCin(String cin) {
        return patientDAO.findByCin(cin);
    }
    
    public Optional<Patient> getPatientByCin(String cin) {
        return findPatientByCin(cin);
    }

    /**
     * Récupère un patient par son CIN (avec exception)
     */
    public Patient findPatientByCinOrThrow(String cin) throws PatientNotFoundException {
        return patientDAO.findByCin(cin)
            .orElseThrow(() -> new PatientNotFoundException(
                "Aucun patient trouvé avec le CIN: " + cin
            ));
    }
  
    /**
     * Récupère un patient par son dossier médical
     */
    public Optional<Patient> findPatientByDossierMedical(String dossierMedical) {
        return patientDAO.findByDossierMedical(dossierMedical);
    }
    
    
    /**
     * Vérifie si un utilisateur est médecin
     */
    public boolean isMedecin(Utilisateur utilisateur) {
        return utilisateur != null && "medecin".equalsIgnoreCase(utilisateur.getRole());
    }
    
    /**
     * Vérifie si un utilisateur est patient
     */
    public boolean isPatient(Utilisateur utilisateur) {
        return utilisateur != null && "patient".equalsIgnoreCase(utilisateur.getRole());
    }
    
    /**
     * Vérifie si un email est disponible
     */
    public boolean isEmailAvailable(String email) {
        try {
            ValidationUtil.validateEmail(email);
            return !utilisateurDAO.emailExists(email);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
    
    /**
     * Vérifie si un CIN est disponible
     */
    public boolean isCinAvailable(String cin) {
        try {
            ValidationUtil.validateCIN(cin);
            return utilisateurDAO.findByCin(cin).isEmpty();
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
    
    /**
     * Vérifie si un téléphone est disponible
     */
    public boolean isPhoneAvailable(String phone) {
        try {
            if (phone == null || phone.trim().isEmpty()) {
                return true; // Téléphone optionnel
            }
            ValidationUtil.validatePhone(phone);
            // Vérifier si le téléphone existe déjà
            return getUserByTelephone(phone).isEmpty();
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
    
    
    /**
     * Change le mot de passe d'un utilisateur
     */
    public boolean changePassword(String email, String oldPassword, String newPassword) {
        // Vérifier l'ancien mot de passe
        Optional<Utilisateur> userOpt = login(email, oldPassword);
        if (userOpt.isEmpty()) {
            return false;
        }
        
        // Valider le nouveau mot de passe
        try {
            ValidationUtil.validatePassword(newPassword);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Nouveau mot de passe invalide: " + e.getMessage());
        }
        
        // Mettre à jour en base
        Utilisateur user = userOpt.get();
        return utilisateurDAO.updatePassword(user.getId(), newPassword);
    }
    
    /**
     * Met à jour les informations d'un utilisateur
     */
    public boolean updateUserInfo(Utilisateur utilisateur) {
        return utilisateurDAO.update(utilisateur);
    }
    
    /**
     * Génère un mot de passe temporaire
     */
    public String generateTemporaryPassword() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder password = new StringBuilder();
        for (int i = 0; i < 8; i++) {
            password.append(chars.charAt((int) (Math.random() * chars.length())));
        }
        return password.toString();
    }
    
    /**
     * Réinitialise le mot de passe d'un utilisateur
     */
    public boolean resetPassword(String email) {
        Optional<Utilisateur> userOpt = utilisateurDAO.findByEmail(email);
        if (userOpt.isPresent()) {
            Utilisateur user = userOpt.get();
            String tempPassword = generateTemporaryPassword();
            
            if (utilisateurDAO.updatePassword(user.getId(), tempPassword)) {
                System.out.println("Mot de passe temporaire pour " + email + ": " + tempPassword);
                // Envoyer par email dans une vraie application
                return true;
            }
        }
        return false;
    }
    
    
    /**
     * Récupère tous les médecins
     */
    public List<Utilisateur> getAllMedecins() {
        return utilisateurDAO.findAllMedecins();
    }
    
    /**
     * Récupère tous les patients
     */
    public List<Patient> getAllPatients() {
        return patientDAO.findAll();
    }
    
    /**
     * Recherche des patients par nom/prénom
     */
    public List<Patient> searchPatients(String keyword) {
        return patientDAO.searchPatients(keyword);
    }
    
    /**
     * Recherche des utilisateurs
     */
    public List<Utilisateur> searchUsers(String keyword) {
        return utilisateurDAO.search(keyword);
    }
    
    /**
     * Récupère les statistiques des patients
     */
    public java.util.Map<String, Long> getPatientStatistics() {
        return patientDAO.getStatistics();
    }
    
    /**
     * Récupère les statistiques des utilisateurs
     */
    public java.util.Map<String, Long> getUserStatistics() {
        return utilisateurDAO.getStatisticsByRole();
    }
    
    /**
     * Récupère les statistiques par sexe
     */
    public java.util.Map<String, Long> getUserStatisticsBySexe() {
        return utilisateurDAO.getStatisticsBySexe();
    }
    
    
    /**
     * Valide une date de naissance
     */
    public boolean isAdult(Date birthDate) {
        return ValidationUtil.isAdult(birthDate);
    }
    
    /**
     * Calcule l'âge à partir d'une date de naissance
     */
    public int calculateAge(Date birthDate) {
        if (birthDate == null) return 0;
        
        Date now = new Date();
        long diff = now.getTime() - birthDate.getTime();
        return (int) (diff / (1000L * 60 * 60 * 24 * 365));
    }
    
    /**
     * Formate un numéro de téléphone
     */
    public String formatPhoneNumber(String phone) {
        return ValidationUtil.cleanPhoneNumber(phone);
    }
    
    /**
     * Capitalise un nom/prénom
     */
    public String capitalizeName(String name) {
        return ValidationUtil.capitalizeName(name);
    }
    
    /**
     * Formate une date française
     */
    public String formatFrenchDate(Date date) {
        return ValidationUtil.formatFrenchDate(date);
    }
    
    /**
     * Parse une date française
     */
    public Date parseFrenchDate(String dateStr) throws IllegalArgumentException {
        return ValidationUtil.parseFrenchDate(dateStr);
    }
    
    // ========== MÉTHODES DE TEST ==========
    
    /**
     * Teste la connexion à la base de données
     */
    public boolean testDatabaseConnection() {
        try {
            var medecins = getAllMedecins();
            var patients = getAllPatients();
            System.out.println("✅ Connexion BD OK - Médecins: " + medecins.size() + 
                             ", Patients: " + patients.size());
            return true;
        } catch (Exception e) {
            System.err.println("❌ Erreur connexion BD: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Vérifie si un utilisateur existe
     */
    public boolean userExists(int userId) {
        return getUserById(userId).isPresent();
    }
    
    /**
     * Vérifie si un patient existe
     */
    public boolean patientExists(int patientId) {
        return getPatientById(patientId).isPresent();
    }
    
    // ========== GESTION DES SESSIONS ==========
    
    private Utilisateur currentUser;
    
    /**
     * Définit l'utilisateur courant
     */
    public void setCurrentUser(Utilisateur user) {
        this.currentUser = user;
    }
    
    /**
     * Récupère l'utilisateur courant
     */
    public Utilisateur getCurrentUser() {
        return currentUser;
    }
    
    /**
     * Vérifie si un utilisateur est connecté
     */
    public boolean isLoggedIn() {
        return currentUser != null;
    }
    
    /**
     * Déconnecte l'utilisateur courant
     */
    public void logout() {
        this.currentUser = null;
    }
    
    /**
     * Vérifie les permissions (exemple)
     */
    public boolean hasPermission(String permission) {
        if (currentUser == null) return false;
        
        // Logique des permissions selon le rôle
        switch (permission) {
            case "view_patients":
                return isMedecin(currentUser) || isPatient(currentUser);
            case "manage_patients":
                return isMedecin(currentUser);
            case "take_appointment":
                return isPatient(currentUser);
            case "manage_appointments":
                return isMedecin(currentUser);
            default:
                return false;
        }
    }
    
    public boolean updatePatient(Patient patient, String newPassword) throws InvalidEmailException, InvalidPhoneException {
        if (patient == null || patient.getId() <= 0) {
            throw new IllegalArgumentException("Patient invalide");
        }
        
        // Récupérer le patient existant
        Optional<Patient> existingPatientOpt = patientDAO.findById(patient.getId());
        if (existingPatientOpt.isEmpty()) {
            throw new IllegalArgumentException("Patient non trouvé avec ID: " + patient.getId());
        }
        
        Patient existingPatient = existingPatientOpt.get();
        Utilisateur existingUser = existingPatient.getUtilisateur();
        
        if (existingUser == null) {
            throw new IllegalArgumentException("Utilisateur non trouvé pour le patient ID: " + patient.getId());
        }
        
        // Récupérer l'utilisateur du nouveau patient (si fourni)
        Utilisateur newUser = patient.getUtilisateur();
        
        // 1. Mettre à jour les informations de l'utilisateur
        if (newUser != null) {
            // Vérifier que l'email n'est pas déjà utilisé par un autre utilisateur
            if (newUser.getEmail() != null && !newUser.getEmail().trim().isEmpty()) {
                String newEmail = newUser.getEmail().trim().toLowerCase();
                if (!newEmail.equalsIgnoreCase(existingUser.getEmail())) {
                    // Vérifier si l'email est déjà utilisé par un autre utilisateur
                    Optional<Utilisateur> userWithEmail = utilisateurDAO.findByEmail(newEmail);
                    if (userWithEmail.isPresent() && userWithEmail.get().getId() != existingUser.getId()) {
                        throw new IllegalArgumentException("Cet email est déjà utilisé par un autre utilisateur");
                    }
                }
            }
            
            // Validation des données
            if (newUser.getEmail() != null) {
                try {
                    ValidationUtil.validateEmail(newUser.getEmail());
                } catch (IllegalArgumentException e) {
                    throw new InvalidEmailException(newUser.getEmail(), e.getMessage());
                }
            }
            
            if (newUser.getTelephone() != null) {
                try {
                    ValidationUtil.validatePhone(newUser.getTelephone());
                } catch (IllegalArgumentException e) {
                    throw new InvalidPhoneException(newUser.getTelephone(), e.getMessage());
                }
            }
            
            // Mettre à jour les champs de l'utilisateur
            if (newUser.getCin() != null) existingUser.setCin(newUser.getCin().trim().toUpperCase());
            if (newUser.getNom() != null) existingUser.setNom(newUser.getNom().trim());
            if (newUser.getPrenom() != null) existingUser.setPrenom(newUser.getPrenom().trim());
            if (newUser.getEmail() != null) existingUser.setEmail(newUser.getEmail().trim().toLowerCase());
            if (newUser.getTelephone() != null) existingUser.setTelephone(newUser.getTelephone().trim());
            if (newUser.getDateNaissance() != null) existingUser.setDateNaissance(newUser.getDateNaissance());
            if (newUser.getSexe() != null) existingUser.setSexe(newUser.getSexe());
            
            // Mettre à jour le mot de passe si fourni
            if (newPassword != null && !newPassword.trim().isEmpty()) {
                try {
                    ValidationUtil.validatePassword(newPassword);
                    existingUser.setMotDePasse(newPassword.trim());
                } catch (IllegalArgumentException e) {
                    throw new IllegalArgumentException("Mot de passe invalide: " + e.getMessage());
                }
            }
            
            // Mettre à jour l'utilisateur en base
            boolean userUpdated = utilisateurDAO.update(existingUser);
            if (!userUpdated) {
                return false;
            }
        }
        
        // 2. Mettre à jour le dossier médical
        if (patient.getDossierMedical() != null && !patient.getDossierMedical().trim().isEmpty()) {
            existingPatient.setDossierMedical(patient.getDossierMedical().trim());
        }
        
        // Mettre à jour le patient en base
        boolean patientUpdated = patientDAO.update(existingPatient);
        
        return patientUpdated;
    }
}