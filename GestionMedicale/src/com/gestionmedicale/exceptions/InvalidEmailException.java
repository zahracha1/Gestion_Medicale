package com.gestionmedicale.exceptions;

public class InvalidEmailException extends Exception {
    private String email;
    
    public InvalidEmailException(String email) {
        super("Email invalide: " + email);
        this.email = email;
    }
    
    public InvalidEmailException(String email, String message) {
        super(message);
        this.email = email;
    }
    
    public String getEmail() {
        return email;
    }
    
    @Override
    public String getMessage() {
        return "📧 " + super.getMessage() + " - Format attendu: exemple@domaine.com";
    }
}