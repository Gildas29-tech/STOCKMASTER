package com.stockmaster.model;

/**
 * Méthode de paiement.
 */
public enum PaymentMethod {
    CASH("Espèces"),
    CARD("Carte bancaire"),
    CHECK("Chèque"),
    TRANSFER("Virement"),
    MOBILE_MONEY("Mobile Money"),
    CREDIT("Crédit"),
    OTHER("Autre");

    private final String label;

    PaymentMethod(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}