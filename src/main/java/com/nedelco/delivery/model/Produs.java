package com.nedelco.delivery.model;

/**
 * Modelul pentru Produse (meniu).
 * Extinde BaseModel (MOȘTENIRE).
 */
public class Produs extends BaseModel {

    private String  descriere;
    private double  pret;
    private int     categorieId;
    private String  categorieNume;
    private boolean disponibil;

    public Produs() {}

    public Produs(int id, String nume, String descriere, double pret,
                  int categorieId, String categorieNume, boolean disponibil) {
        super(id, nume);
        this.descriere     = descriere;
        this.pret          = pret;
        this.categorieId   = categorieId;
        this.categorieNume = categorieNume;
        this.disponibil    = disponibil;
    }

    @Override
    public boolean isValid() {
        return nume != null && !nume.trim().isEmpty()
            && pret >= 0
            && categorieId > 0;
    }

    @Override
    public String toDisplayString() {
        return String.format("%s — %.2f MDL [%s]", nume, pret, categorieNume);
    }

    // Getters & Setters
    public String  getDescriere()     { return descriere; }
    public double  getPret()          { return pret; }
    public int     getCategorieId()   { return categorieId; }
    public String  getCategorieNume() { return categorieNume; }
    public boolean isDisponibil()     { return disponibil; }

    public void setDescriere(String descriere)       { this.descriere = descriere; }
    public void setPret(double pret)                 { this.pret = pret; }
    public void setCategorieId(int categorieId)      { this.categorieId = categorieId; }
    public void setCategorieNume(String cat)         { this.categorieNume = cat; }
    public void setDisponibil(boolean disponibil)    { this.disponibil = disponibil; }

    @Override
    public String toString() { return nume + " (" + String.format("%.2f", pret) + " MDL)"; }
}
