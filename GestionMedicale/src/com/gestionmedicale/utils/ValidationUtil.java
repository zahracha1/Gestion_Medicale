package com.gestionmedicale.utils;

import java.util.regex.Pattern;

public class ValidationUtil {
    
    // Patterns de validation
    private static final Pattern EMAIL_PATTERN = 
        Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    
    private static final Pattern PHONE_PATTERN = 
        Pattern.compile("^(06|07|05)[0-9]{8}$");
    
    private static final Pattern CIN_PATTERN = 
        Pattern.compile("^[A-Z]{2}[0-9]{6}$");
    
    private static final Pattern DATE_PATTERN = 
        Pattern.compile("^\\d{2}/\\d{2}/\\d{4}$");
    
    // Validation email
    public static void validateEmail(String email) throws IllegalArgumentException {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("L'email ne peut pas être vide");
        }
        
        String cleanEmail = email.trim().toLowerCase();
        if (!EMAIL_PATTERN.matcher(cleanEmail).matches()) {
            throw new IllegalArgumentException(
                "Email invalide. Format attendu: exemple@domaine.com"
            );
        }
    }
    
    // Validation téléphone marocain
    public static void validatePhone(String phone) throws IllegalArgumentException {
        if (phone == null || phone.trim().isEmpty()) {
            throw new IllegalArgumentException("Le téléphone ne peut pas être vide");
        }
        
        String cleanPhone = phone.trim().replaceAll("[\\s-]", "");
        if (!PHONE_PATTERN.matcher(cleanPhone).matches()) {
            throw new IllegalArgumentException(
                "Numéro de téléphone invalide. Format: 06XXXXXXXX ou 07XXXXXXXX"
            );
        }
    }
    
    // Validation CIN (2 lettres + 6 chiffres)
    public static void validateCIN(String cin) throws IllegalArgumentException {
        if (cin == null || cin.trim().isEmpty()) {
            throw new IllegalArgumentException("Le CIN ne peut pas être vide");
        }
        
        String cleanCIN = cin.trim().toUpperCase();
        if (!CIN_PATTERN.matcher(cleanCIN).matches()) {
            throw new IllegalArgumentException(
                "CIN invalide. Format: 2 lettres + 6 chiffres (ex: AA123456)"
            );
        }
    }
    
    // Validation mot de passe
    public static void validatePassword(String password) throws IllegalArgumentException {
        if (password == null || password.length() < 6) {
            throw new IllegalArgumentException(
                "Le mot de passe doit contenir au moins 6 caractères"
            );
        }
    }
    
    // Validation date française
    public static void validateDate(String date) throws IllegalArgumentException {
        if (date == null || date.trim().isEmpty()) {
            throw new IllegalArgumentException("La date ne peut pas être vide");
        }
        
        if (!DATE_PATTERN.matcher(date.trim()).matches()) {
            throw new IllegalArgumentException(
                "Date invalide. Format: jj/mm/aaaa (ex: 01/01/1990)"
            );
        }
    }
    
    // Convertir date string en java.util.Date
    public static java.util.Date parseFrenchDate(String dateStr) 
            throws IllegalArgumentException {
        validateDate(dateStr);
        
        try {
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd/MM/yyyy");
            sdf.setLenient(false);
            return sdf.parse(dateStr);
        } catch (java.text.ParseException e) {
            throw new IllegalArgumentException("Date invalide: " + dateStr, e);
        }
    }
    
    // Formater date pour affichage
    public static String formatFrenchDate(java.util.Date date) {
        if (date == null) return "";
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd/MM/yyyy");
        return sdf.format(date);
    }
    
    // Capitaliser un nom (Première lettre majuscule)
    public static String capitalizeName(String name) {
        if (name == null || name.trim().isEmpty()) return "";
        
        String trimmed = name.trim();
        return trimmed.substring(0, 1).toUpperCase() + 
               trimmed.substring(1).toLowerCase();
    }
    
    // Nettoyer un numéro de téléphone
    public static String cleanPhoneNumber(String phone) {
        if (phone == null) return "";
        return phone.replaceAll("[\\s-]", "");
    }
    
    // Valider l'âge (adulte)
    public static boolean isAdult(java.util.Date birthDate) {
        if (birthDate == null) return false;
        
        java.util.Calendar now = java.util.Calendar.getInstance();
        java.util.Calendar birth = java.util.Calendar.getInstance();
        birth.setTime(birthDate);
        
        int age = now.get(java.util.Calendar.YEAR) - birth.get(java.util.Calendar.YEAR);
        
        if (now.get(java.util.Calendar.MONTH) < birth.get(java.util.Calendar.MONTH)) {
            age--;
        } else if (now.get(java.util.Calendar.MONTH) == birth.get(java.util.Calendar.MONTH) &&
                   now.get(java.util.Calendar.DAY_OF_MONTH) < birth.get(java.util.Calendar.DAY_OF_MONTH)) {
            age--;
        }
        
        return age >= 18;
    }
}