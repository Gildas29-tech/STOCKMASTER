package com.stockmaster.model;

/**
 * Statut d'un approvisionnement.
 */
public enum PurchaseStatus {
    DRAFT("Brouillon"),
    ORDERED("Commandé"),
    PARTIAL("Partiellement reçu"),
    RECEIVED("Reçu"),
    CANCELLED("Annulé"),
    RETURNED("Retourné");

    private final String label;

    PurchaseStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}