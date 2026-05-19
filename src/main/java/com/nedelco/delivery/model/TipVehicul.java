package com.nedelco.delivery.model;

/**
 * Enumerare pentru tipul vehiculului curierului.
 */
public enum TipVehicul {
    BICICLETA("Bicicletă", "🚲"),
    SCUTER("Scuter", "🛵"),
    AUTO("Automobil", "🚗"),
    PE_JOS("Pe jos", "🚶");

    private final String label;
    private final String icon;

    TipVehicul(String label, String icon) {
        this.label = label;
        this.icon  = icon;
    }

    public String getLabel() { return label; }
    public String getIcon()  { return icon; }

    @Override
    public String toString() { return icon + " " + label; }

    public static TipVehicul fromString(String value) {
        for (TipVehicul t : values()) {
            if (t.name().equalsIgnoreCase(value)) return t;
        }
        return SCUTER;
    }
}
