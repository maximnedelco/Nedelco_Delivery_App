package com.nedelco.delivery.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Modelul pentru Comandă.
 * Extinde BaseModel (MOȘTENIRE).
 */
public class Comanda extends BaseModel {

    private int           clientId;
    private String        clientNume;
    private Integer       curierId;     // nullable
    private String        curierNume;
    private StatusComanda status;
    private double        total;
    private String        adresaLivrare;
    private String        observatii;
    private LocalDateTime creatLa;
    private List<DetaliiComanda> detalii = new ArrayList<>();

    public Comanda() {}

    public Comanda(int id, int clientId, String clientNume,
                   Integer curierId, String curierNume,
                   StatusComanda status, double total,
                   String adresaLivrare, String observatii,
                   LocalDateTime creatLa) {
        super(id, "Comanda #" + id);
        this.clientId     = clientId;
        this.clientNume   = clientNume;
        this.curierId     = curierId;
        this.curierNume   = curierNume;
        this.status       = status;
        this.total        = total;
        this.adresaLivrare= adresaLivrare;
        this.observatii   = observatii;
        this.creatLa      = creatLa;
    }

    @Override
    public boolean isValid() {
        return clientId > 0
            && adresaLivrare != null && !adresaLivrare.trim().isEmpty()
            && total >= 0;
    }

    @Override
    public String toDisplayString() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
        return String.format("#%d | %s | %s | %.2f MDL | %s",
            id, clientNume, status.getLabel(), total,
            creatLa != null ? creatLa.format(fmt) : "—");
    }

    // Recalculează totalul din detalii
    public void recalculeazaTotal() {
        total = detalii.stream()
            .mapToDouble(d -> d.getCantitate() * d.getPretUnitar())
            .sum();
    }

    // Getters & Setters
    public int           getClientId()      { return clientId; }
    public String        getClientNume()    { return clientNume; }
    public Integer       getCurierId()      { return curierId; }
    public String        getCurierNume()    { return curierNume; }
    public StatusComanda getStatus()        { return status; }
    public double        getTotal()         { return total; }
    public String        getAdresaLivrare() { return adresaLivrare; }
    public String        getObservatii()    { return observatii; }
    public LocalDateTime getCreatLa()       { return creatLa; }
    public List<DetaliiComanda> getDetalii(){ return detalii; }

    public void setClientId(int id)            { this.clientId = id; }
    public void setClientNume(String n)        { this.clientNume = n; }
    public void setCurierId(Integer id)        { this.curierId = id; }
    public void setCurierNume(String n)        { this.curierNume = n; }
    public void setStatus(StatusComanda s)     { this.status = s; }
    public void setTotal(double t)             { this.total = t; }
    public void setAdresaLivrare(String a)     { this.adresaLivrare = a; }
    public void setObservatii(String o)        { this.observatii = o; }
    public void setCreatLa(LocalDateTime dt)   { this.creatLa = dt; }
    public void setDetalii(List<DetaliiComanda> d) { this.detalii = d; }

    @Override
    public String getNume() { return "Comanda #" + id; }
}
