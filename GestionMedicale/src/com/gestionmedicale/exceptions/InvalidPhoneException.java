package com.gestionmedicale.exceptions;

public class InvalidPhoneException extends Exception {
    private String phone;
    
    public InvalidPhoneException(String phone) {
        super("Numéro de téléphone invalide: " + phone);
        this.phone = phone;
    }
    
    public InvalidPhoneException(String phone, String message) {
        super(message);
        this.phone = phone;
    }
    
    public String getPhone() {
        return phone;
    }
    
    @Override
    public String getMessage() {
        return "📱 " + super.getMessage() + " - Format attendu: 06XXXXXXXX ou 07XXXXXXXX";
    }
}