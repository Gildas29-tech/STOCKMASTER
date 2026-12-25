package com.stockmaster.model;

/**
 * Type de mouvement de stock.
 */
public enum MovementType {
    PURCHASE("Achat", true),
    PURCHASE_RETURN("Retour achat", false),
    SALE("Vente", false),
    SALE_RETURN("Retour vente", true),
    ADJUSTMENT_IN("Ajustement +", true),
    ADJUSTMENT_OUT("Ajustement -", false),
    TRANSFER_IN("Transfert entrant", true),
    TRANSFER_OUT("Transfert sortant", false),
    INITIAL_STOCK("Stock initial", true),
    INVENTORY("Inventaire", true),
    LOSS("Perte", false),
    DAMAGED("Endommagé", false),
    EXPIRED("Expiré", false),
    PROMOTION("Promotion", false);

    private final String label;
    private final boolean increasesStock;

    MovementType(String label, boolean increasesStock) {
        this.label = label;
        this.increasesStock = increasesStock;
    }

    public String getLabel() {
        return label;
    }

    public boolean increasesStock() {
        return increasesStock;
    }
}