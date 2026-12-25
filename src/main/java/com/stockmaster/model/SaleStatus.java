package com.stockmaster.model;

/**
 * Statut d'une vente.
 */
public enum SaleStatus {
    DRAFT("Brouillon"),
    PENDING("En attente"),
    COMPLETED("Terminée"),
    CANCELLED("Annulée"),
    REFUNDED("Remboursée"),
    PARTIAL_REFUND("Remboursement partiel");

    private final String label;

    SaleStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}