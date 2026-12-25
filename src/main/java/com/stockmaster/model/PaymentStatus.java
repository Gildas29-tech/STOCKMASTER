package com.stockmaster.model;

/**
 * Statut d'un paiement.
 */
public enum PaymentStatus {
    PENDING("En attente"),
    COMPLETED("Validé"),
    FAILED("Échoué"),
    REFUNDED("Remboursé"),
    CANCELLED("Annulé");

    private final String label;

    PaymentStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}