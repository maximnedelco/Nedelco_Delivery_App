package com.nedelco.delivery.model;

/**
 * Enumerare pentru statusul comenzii.
 */
public enum StatusComanda {
    NOUA("Nouă"),
    CONFIRMATA("Confirmată"),
    IN_PREPARARE("În preparare"),
    IN_LIVRARE("În livrare"),
    LIVRATA("Livrată"),
    ANULATA("Anulată");

    private final String label;

    StatusComanda(String label) {
        this.label = label;
    }

    public String getLabel() { return label; }

    @Override
    public String toString() { return label; }

    public static StatusComanda fromString(String value) {
        for (StatusComanda s : values()) {
            if (s.name().equalsIgnoreCase(value) || s.label.equalsIgnoreCase(value)) {
                return s;
            }
        }
        return NOUA;
    }
}
