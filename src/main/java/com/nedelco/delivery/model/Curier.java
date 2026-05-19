package com.nedelco.delivery.model;

/**
 * Modelul pentru Curier.
 * Extinde Persoana → BaseModel (MOȘTENIRE pe mai multe nivele).
 */
public class Curier extends Persoana {

    private TipVehicul vehicul;
    private String     status; // DISPONIBIL / IN_LIVRARE / INACTIV

    public Curier() {}

    public Curier(int id, String nume, String prenume,
                  String telefon, String email, TipVehicul vehicul, String status) {
        super(id, nume, prenume, email, telefon);
        this.vehicul = vehicul;
        this.status  = status;
    }

    @Override
    public boolean isValid() {
        return nume != null && !nume.trim().isEmpty()
            && prenume != null && !prenume.trim().isEmpty()
            && telefon != null && !telefon.trim().isEmpty()
            && vehicul != null;
    }

    @Override
    public String toDisplayString() {
        return String.format("%s %s | %s | %s",
            vehicul != null ? vehicul.getIcon() : "🛵",
            getNumeComplet(), telefon, status);
    }

    // Getters & Setters
    public TipVehicul getVehicul()         { return vehicul; }
    public String     getStatus()          { return status; }
    public void setVehicul(TipVehicul v)   { this.vehicul = v; }
    public void setStatus(String status)   { this.status = status; }

    public boolean isDisponibil() {
        return "DISPONIBIL".equalsIgnoreCase(status);
    }

    @Override
    public String toString() {
        return (vehicul != null ? vehicul.getIcon() : "") + " " + getNumeComplet();
    }
}
