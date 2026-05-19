package com.nedelco.delivery.model;

/**
 * Clasă abstractă Persoana – bază pentru Client și Curier.
 * Demonstrează MOȘTENIREA pe mai multe nivele.
 */
public abstract class Persoana extends BaseModel {

    protected String prenume;
    protected String email;
    protected String telefon;

    public Persoana() {}

    public Persoana(int id, String nume, String prenume, String email, String telefon) {
        super(id, nume);
        this.prenume = prenume;
        this.email   = email;
        this.telefon = telefon;
    }

    public String getNumeComplet() { return nume + " " + prenume; }

    // Getters & Setters
    public String getPrenume() { return prenume; }
    public String getEmail()   { return email; }
    public String getTelefon() { return telefon; }

    public void setPrenume(String prenume) { this.prenume = prenume; }
    public void setEmail(String email)     { this.email = email; }
    public void setTelefon(String telefon) { this.telefon = telefon; }

    /**
     * Validare email simplă (POLIMORFISM – poate fi suprascris).
     */
    public boolean isEmailValid() {
        return email != null && email.matches("^[\\w.+-]+@[\\w-]+\\.[a-z]{2,}$");
    }

    @Override
    public String toString() { return getNumeComplet(); }
}
