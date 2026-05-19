package com.nedelco.delivery.model;

/**
 * Modelul pentru detaliile unui rând de comandă (produs + cantitate).
 */
public class DetaliiComanda {

    private int    id;
    private int    comandaId;
    private int    produsId;
    private String produsNume;
    private int    cantitate;
    private double pretUnitar;

    public DetaliiComanda() {}

    public DetaliiComanda(int id, int comandaId, int produsId,
                          String produsNume, int cantitate, double pretUnitar) {
        this.id         = id;
        this.comandaId  = comandaId;
        this.produsId   = produsId;
        this.produsNume = produsNume;
        this.cantitate  = cantitate;
        this.pretUnitar = pretUnitar;
    }

    public double getSubtotal() { return cantitate * pretUnitar; }

    // Getters & Setters
    public int    getId()          { return id; }
    public int    getComandaId()   { return comandaId; }
    public int    getProdusId()    { return produsId; }
    public String getProdusNume()  { return produsNume; }
    public int    getCantitate()   { return cantitate; }
    public double getPretUnitar()  { return pretUnitar; }

    public void setId(int id)                { this.id = id; }
    public void setComandaId(int id)         { this.comandaId = id; }
    public void setProdusId(int id)          { this.produsId = id; }
    public void setProdusNume(String n)      { this.produsNume = n; }
    public void setCantitate(int c)          { this.cantitate = c; }
    public void setPretUnitar(double p)      { this.pretUnitar = p; }

    @Override
    public String toString() {
        return String.format("%s x%d = %.2f MDL", produsNume, cantitate, getSubtotal());
    }
}
