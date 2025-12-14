package com.gestionmedicale.utils;

import java.util.stream.Collectors;
import java.util.Arrays;
import java.util.List;

public class StringUtil {
    
    // Générer ID de dossier médical
    public static String generateDossierMedicalId(String prenom, String nom, 
                                                 java.util.Date dateNaissance) {
        if (prenom == null || nom == null || dateNaissance == null || 
            prenom.isEmpty() || nom.isEmpty()) {
            throw new IllegalArgumentException("Informations manquantes pour générer l'ID");
        }
        
        String initials = (prenom.charAt(0) + "" + nom.charAt(0)).toUpperCase();
        String dateStr = new java.text.SimpleDateFormat("yyyy-MM-dd").format(dateNaissance);
        
        return initials + "-" + dateStr;
    }
    
    // Masquer des parties sensibles (email, téléphone)
    public static String maskEmail(String email) {
        if (email == null || email.isEmpty()) return "";
        
        int atIndex = email.indexOf('@');
        if (atIndex <= 2) return email;
        
        String localPart = email.substring(0, atIndex);
        String domain = email.substring(atIndex);
        
        String maskedLocal = localPart.charAt(0) + 
                           "***" + 
                           localPart.charAt(localPart.length() - 1);
        
        return maskedLocal + domain;
    }
    
    public static String maskPhone(String phone) {
        if (phone == null || phone.length() < 6) return phone;
        
        String cleanPhone = phone.replaceAll("[\\s-]", "");
        if (cleanPhone.length() < 6) return phone;
        
        return cleanPhone.substring(0, 4) + 
               "****" + 
               cleanPhone.substring(cleanPhone.length() - 2);
    }
    
    // Formater le CIN
    public static String formatCIN(String cin) {
        if (cin == null || cin.length() != 8) return cin;
        return cin.substring(0, 2) + " " + 
               cin.substring(2, 5) + " " + 
               cin.substring(5);
    }
    
    // Formater le nom complet
    public static String formatFullName(String prenom, String nom) {
        return ValidationUtil.capitalizeName(prenom) + " " + 
               ValidationUtil.capitalizeName(nom);
    }
    
    // Formater l'argent
    public static String formatMoney(double amount) {
        return String.format("%,.2f DHS", amount);
    }
    
    // Tronquer le texte avec "..."
    public static String truncate(String text, int maxLength) {
        if (text == null) return "";
        if (text.length() <= maxLength) return text;
        
        return text.substring(0, maxLength - 3) + "...";
    }
    
    // Extraire les initiales
    public static String getInitials(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) return "";
        
        return Arrays.stream(fullName.trim().split("\\s+"))
            .filter(word -> !word.isEmpty())
            .map(word -> word.substring(0, 1).toUpperCase())
            .collect(Collectors.joining());
    }
    
    // Vérifier si une chaîne contient uniquement des lettres et espaces
    public static boolean isAlphaSpace(String str) {
        if (str == null) return false;
        return str.matches("^[a-zA-Z\\sàáâäãåèéêëìíîïòóôöõøùúûüÿýñçčšžÀÁÂÄÃÅÈÉÊËÌÍÎÏÒÓÔÖÕØÙÚÛÜŸÝÑßÇŒÆČŠŽÐÞ]+$");
    }
}