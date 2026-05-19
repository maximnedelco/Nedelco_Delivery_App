package com.nedelco.delivery.model;

/**
 * Modelul pentru Client.
 * Extinde Persoana → BaseModel (MOȘTENIRE pe mai multe nivele).
 */
public class Client extends Persoana {

    private String adresa;

    public Client() {}

    public Client(int id, String nume, String prenume,
                  String email, String telefon, String adresa) {
        super(id, nume, prenume, email, telefon);
        this.adresa = adresa;
    }

    @Override
    public boolean isValid() {
        return nume != null && !nume.trim().isEmpty()
            && prenume != null && !prenume.trim().isEmpty()
            && isEmailValid()
            && adresa != null && !adresa.trim().isEmpty();
    }

    @Override
    public String toDisplayString() {
        return String.format("👤 %s | 📞 %s | 📍 %s", getNumeComplet(), telefon, adresa);
    }

    // Getters & Setters
    public String getAdresa() { return adresa; }
    public void setAdresa(String adresa) { this.adresa = adresa; }
}
