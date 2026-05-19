package com.nedelco.delivery.model;

/**
 * Clasă abstractă de bază pentru toate modelele.
 * Demonstrează MOȘTENIREA și POLIMORFISMUL.
 */
public abstract class BaseModel implements Entitate {

    protected int id;
    protected String nume;

    public BaseModel() {}

    public BaseModel(int id, String nume) {
        this.id   = id;
        this.nume = nume;
    }

    @Override
    public int getId() { return id; }

    @Override
    public String getNume() { return nume; }

    public void setId(int id)       { this.id = id; }
    public void setNume(String nume) { this.nume = nume; }

    /**
     * Metodă abstractă - fiecare subclasă implementează propria validare (POLIMORFISM).
     */
    @Override
    public abstract boolean isValid();

    /**
     * Returnează un rezumat text al obiectului (suprascris în fiecare subclasă).
     */
    public abstract String toDisplayString();

    @Override
    public String toString() {
        return getNume();
    }
}
