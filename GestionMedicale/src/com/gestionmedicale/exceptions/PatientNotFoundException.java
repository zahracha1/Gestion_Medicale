package com.gestionmedicale.exceptions;

public class PatientNotFoundException extends Exception {
    private String cin;
    private String nom;
    
    public PatientNotFoundException(String message) {
        super(message);
    }
    
    public PatientNotFoundException(String cin, String nom) {
        super("Patient non trouvé avec CIN: " + cin + " et Nom: " + nom);
        this.cin = cin;
        this.nom = nom;
    }
    
    public PatientNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public String getCin() {
        return cin;
    }
    
    public String getNom() {
        return nom;
    }
    
    @Override
    public String getMessage() {
        return "❌ " + super.getMessage() + ". Veuillez vérifier les informations saisies.";
    }
}