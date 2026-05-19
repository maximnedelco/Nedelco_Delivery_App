package com.nedelco.delivery.model;

/**
 * Modelul pentru Categorii de produse.
 * Extinde BaseModel (MOȘTENIRE).
 */
public class Categorie extends BaseModel {

    private String descriere;
    private String icon;

    public Categorie() {}

    public Categorie(int id, String nume, String descriere, String icon) {
        super(id, nume);
        this.descriere = descriere;
        this.icon      = icon;
    }

    @Override
    public boolean isValid() {
        return nume != null && !nume.trim().isEmpty();
    }

    @Override
    public String toDisplayString() {
        return icon + " " + nume;
    }

    // Getters & Setters
    public String getDescriere() { return descriere; }
    public void setDescriere(String descriere) { this.descriere = descriere; }

    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }

    @Override
    public String toString() { return icon + " " + nume; }
}
