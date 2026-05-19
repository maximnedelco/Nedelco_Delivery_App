package com.nedelco.delivery.service;

import com.nedelco.delivery.model.Client;
import com.nedelco.delivery.model.Comanda;
import com.nedelco.delivery.model.Curier;
import com.nedelco.delivery.model.Produs;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Serviciu pentru exportul datelor în fișiere .txt și .csv.
 */
public class ExportService {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    // ─── Export CSV ──────────────────────────────────────

    public void exportClientiCSV(List<Client> list, File file) throws IOException {
        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(file), StandardCharsets.UTF_8))) {
            pw.println("ID,Nume,Prenume,Email,Telefon,Adresa");
            for (Client c : list) {
                pw.printf("%d,%s,%s,%s,%s,%s%n",
                    c.getId(), esc(c.getNume()), esc(c.getPrenume()),
                    esc(c.getEmail()), esc(c.getTelefon()), esc(c.getAdresa()));
            }
        }
    }

    public void exportCurieriCSV(List<Curier> list, File file) throws IOException {
        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(file), StandardCharsets.UTF_8))) {
            pw.println("ID,Nume,Prenume,Telefon,Email,Vehicul,Status");
            for (Curier c : list) {
                pw.printf("%d,%s,%s,%s,%s,%s,%s%n",
                    c.getId(), esc(c.getNume()), esc(c.getPrenume()),
                    esc(c.getTelefon()), esc(c.getEmail()),
                    c.getVehicul() != null ? c.getVehicul().getLabel() : "",
                    esc(c.getStatus()));
            }
        }
    }

    public void exportComenziCSV(List<Comanda> list, File file) throws IOException {
        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(file), StandardCharsets.UTF_8))) {
            pw.println("ID,Client,Curier,Status,Total(MDL),AdresaLivrare,Data");
            for (Comanda c : list) {
                pw.printf("%d,%s,%s,%s,%.2f,%s,%s%n",
                    c.getId(),
                    esc(c.getClientNume()),
                    esc(c.getCurierNume() != null ? c.getCurierNume() : "Neasignat"),
                    c.getStatus().getLabel(),
                    c.getTotal(),
                    esc(c.getAdresaLivrare()),
                    c.getCreatLa() != null ? c.getCreatLa().format(FMT) : "");
            }
        }
    }

    public void exportProduseCSV(List<Produs> list, File file) throws IOException {
        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(file), StandardCharsets.UTF_8))) {
            pw.println("ID,Nume,Categorie,Pret(MDL),Disponibil");
            for (Produs p : list) {
                pw.printf("%d,%s,%s,%.2f,%s%n",
                    p.getId(), esc(p.getNume()), esc(p.getCategorieNume()),
                    p.getPret(), p.isDisponibil() ? "Da" : "Nu");
            }
        }
    }

    // ─── Export TXT (Raport formatat) ───────────────────

    public void exportRaportTXT(String titlu, String[] coloane,
                                 List<String[]> date, File file) throws IOException {
        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(file), StandardCharsets.UTF_8))) {
            String linie = "═".repeat(70);
            pw.println(linie);
            pw.println("  NEDELCO DELIVERY APP — " + titlu.toUpperCase());
            pw.println("  Generat: " + LocalDateTime.now().format(FMT));
            pw.println(linie);
            pw.println();

            // Header
            StringBuilder header = new StringBuilder();
            int[] latime = calcLatime(coloane, date);
            for (int i = 0; i < coloane.length; i++) {
                header.append(pad(coloane[i], latime[i])).append(" | ");
            }
            pw.println(header.toString().stripTrailing());
            pw.println("─".repeat(70));

            // Rânduri
            for (String[] row : date) {
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < row.length && i < latime.length; i++) {
                    sb.append(pad(row[i] != null ? row[i] : "—", latime[i])).append(" | ");
                }
                pw.println(sb.toString().stripTrailing());
            }

            pw.println(linie);
            pw.printf("  Total rânduri: %d%n", date.size());
            pw.println(linie);
        }
    }

    // ─── Utilitar ────────────────────────────────────────

    private String esc(String s) {
        if (s == null) return "";
        if (s.contains(",") || s.contains("\"") || s.contains("\n")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }

    private String pad(String s, int w) {
        if (s == null) s = "";
        if (s.length() >= w) return s.substring(0, w);
        return s + " ".repeat(w - s.length());
    }

    private int[] calcLatime(String[] coloane, List<String[]> date) {
        int[] w = new int[coloane.length];
        for (int i = 0; i < coloane.length; i++) w[i] = coloane[i].length();
        for (String[] row : date) {
            for (int i = 0; i < row.length && i < w.length; i++) {
                if (row[i] != null && row[i].length() > w[i]) w[i] = row[i].length();
            }
        }
        return w;
    }
}
