package com.nedelco.delivery.model;

/**
 * Interfață de bază pentru toate entitățile din aplicație.
 */
public interface Entitate {
    int getId();
    String getNume();
    boolean isValid();
}
