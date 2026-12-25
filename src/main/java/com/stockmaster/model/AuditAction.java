package com.stockmaster.model;

/**
 * Action d'audit.
 */
public enum AuditAction {
    CREATE("Création"),
    READ("Consultation"),
    UPDATE("Modification"),
    DELETE("Suppression"),
    LOGIN("Connexion"),
    LOGOUT("Déconnexion"),
    LOGIN_FAILED("Échec connexion"),
    EXPORT("Export"),
    IMPORT("Import"),
    PRINT("Impression"),
    APPROVE("Validation"),
    REJECT("Rejet"),
    CANCEL("Annulation"),
    RESTORE("Restauration"),
    PAYMENT("Paiement"),
    REFUND("Remboursement"),
    INVENTORY("Inventaire"),
    ADJUSTMENT("Ajustement"),
    TRANSFER("Transfert"),
    OTHER("Autre");

    private final String label;

    AuditAction(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}