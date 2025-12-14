package com.gestionmedicale.exceptions;

public class DatabaseException extends Exception {
    private String operation;
    private String table;
    
    public DatabaseException(String operation, String table, Throwable cause) {
        super("Erreur lors de l'opération '" + operation + "' sur la table '" + table + "'", cause);
        this.operation = operation;
        this.table = table;
    }
    
    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public String getOperation() {
        return operation;
    }
    
    public String getTable() {
        return table;
    }
    
    @Override
    public String getMessage() {
        return "💾 Erreur Base de Données: " + super.getMessage();
    }
}