package com.nedelco.delivery.dao;

import com.nedelco.delivery.db.DatabaseManager;
import com.nedelco.delivery.model.Comanda;
import com.nedelco.delivery.model.DetaliiComanda;
import com.nedelco.delivery.model.StatusComanda;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO pentru entitățile Comanda și DetaliiComanda.
 * Implementează GenericDao (INTERFAȚĂ).
 */
public class ComandaDao implements GenericDao<Comanda, Integer> {

    private Connection conn() {
        return DatabaseManager.getInstance().getConnection();
    }

    @Override
    public int save(Comanda c) throws Exception {
        String sql = "INSERT INTO comenzi (client_id, curier_id, status, total, adresa_livrare, observatii) " +
                     "VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = conn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, c.getClientId());
            if (c.getCurierId() != null) ps.setInt(2, c.getCurierId());
            else ps.setNull(2, Types.INTEGER);
            ps.setString(3, c.getStatus().name());
            ps.setDouble(4, c.getTotal());
            ps.setString(5, c.getAdresaLivrare());
            ps.setString(6, c.getObservatii());
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                int newId = rs.getInt(1);
                // Salvăm detaliile
                for (DetaliiComanda d : c.getDetalii()) {
                    saveDetaliu(newId, d);
                }
                return newId;
            }
        }
        return -1;
    }

    private void saveDetaliu(int comandaId, DetaliiComanda d) throws Exception {
        String sql = "INSERT INTO detalii_comenzi (comanda_id, produs_id, cantitate, pret_unitar) VALUES (?,?,?,?)";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, comandaId);
            ps.setInt(2, d.getProdusId());
            ps.setInt(3, d.getCantitate());
            ps.setDouble(4, d.getPretUnitar());
            ps.executeUpdate();
        }
    }

    @Override
    public boolean update(Comanda c) throws Exception {
        String sql = "UPDATE comenzi SET client_id=?, curier_id=?, status=?, total=?, adresa_livrare=?, observatii=? WHERE id=?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, c.getClientId());
            if (c.getCurierId() != null) ps.setInt(2, c.getCurierId());
            else ps.setNull(2, Types.INTEGER);
            ps.setString(3, c.getStatus().name());
            ps.setDouble(4, c.getTotal());
            ps.setString(5, c.getAdresaLivrare());
            ps.setString(6, c.getObservatii());
            ps.setInt(7, c.getId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(Integer id) throws Exception {
        // detalii_comenzi se șterg automat CASCADE
        try (PreparedStatement ps = conn().prepareStatement("DELETE FROM comenzi WHERE id=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Optional<Comanda> findById(Integer id) throws Exception {
        String sql = "SELECT co.*, cl.nume AS cl_nume, cl.prenume AS cl_prenume, " +
                     "cu.nume AS cu_nume, cu.prenume AS cu_prenume " +
                     "FROM comenzi co " +
                     "JOIN clienti cl ON co.client_id = cl.id " +
                     "LEFT JOIN curieri cu ON co.curier_id = cu.id " +
                     "WHERE co.id=?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Comanda c = mapRow(rs);
                c.setDetalii(findDetalii(id));
                return Optional.of(c);
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Comanda> findAll() throws Exception {
        List<Comanda> list = new ArrayList<>();
        String sql = "SELECT co.*, cl.nume AS cl_nume, cl.prenume AS cl_prenume, " +
                     "cu.nume AS cu_nume, cu.prenume AS cu_prenume " +
                     "FROM comenzi co " +
                     "JOIN clienti cl ON co.client_id = cl.id " +
                     "LEFT JOIN curieri cu ON co.curier_id = cu.id " +
                     "ORDER BY co.creat_la DESC";
        try (Statement st = conn().createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    /** Filtrare după status. */
    public List<Comanda> findByStatus(StatusComanda status) throws Exception {
        List<Comanda> list = new ArrayList<>();
        String sql = "SELECT co.*, cl.nume AS cl_nume, cl.prenume AS cl_prenume, " +
                     "cu.nume AS cu_nume, cu.prenume AS cu_prenume " +
                     "FROM comenzi co " +
                     "JOIN clienti cl ON co.client_id = cl.id " +
                     "LEFT JOIN curieri cu ON co.curier_id = cu.id " +
                     "WHERE co.status=? ORDER BY co.creat_la DESC";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, status.name());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    /** Căutare după client. */
    public List<Comanda> searchByClient(String query) throws Exception {
        List<Comanda> list = new ArrayList<>();
        String sql = "SELECT co.*, cl.nume AS cl_nume, cl.prenume AS cl_prenume, " +
                     "cu.nume AS cu_nume, cu.prenume AS cu_prenume " +
                     "FROM comenzi co " +
                     "JOIN clienti cl ON co.client_id = cl.id " +
                     "LEFT JOIN curieri cu ON co.curier_id = cu.id " +
                     "WHERE CONCAT(cl.nume,' ',cl.prenume) LIKE ? ORDER BY co.creat_la DESC";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, "%" + query + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    /** Detaliile unei comenzi. */
    public List<DetaliiComanda> findDetalii(int comandaId) throws Exception {
        List<DetaliiComanda> list = new ArrayList<>();
        String sql = "SELECT dc.*, p.nume AS prod_nume FROM detalii_comenzi dc " +
                     "JOIN produse p ON dc.produs_id = p.id WHERE dc.comanda_id=?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, comandaId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new DetaliiComanda(
                    rs.getInt("id"),
                    comandaId,
                    rs.getInt("produs_id"),
                    rs.getString("prod_nume"),
                    rs.getInt("cantitate"),
                    rs.getDouble("pret_unitar")
                ));
            }
        }
        return list;
    }

    // ─── RAPOARTE ────────────────────────────────────────

    /** Raport 1: Vânzări totale pe status. */
    public List<String[]> raportVanzariPeStatus() throws Exception {
        List<String[]> rows = new ArrayList<>();
        String sql = "SELECT status, COUNT(*) AS nr, SUM(total) AS total_val " +
                     "FROM comenzi GROUP BY status ORDER BY total_val DESC";
        try (Statement st = conn().createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                rows.add(new String[]{
                    StatusComanda.fromString(rs.getString("status")).getLabel(),
                    String.valueOf(rs.getInt("nr")),
                    String.format("%.2f MDL", rs.getDouble("total_val"))
                });
            }
        }
        return rows;
    }

    /** Raport 2: Top 5 clienți după valoarea comenzilor. */
    public List<String[]> raportTopClienti() throws Exception {
        List<String[]> rows = new ArrayList<>();
        String sql = "SELECT CONCAT(cl.nume,' ',cl.prenume) AS client, " +
                     "COUNT(co.id) AS nr_comenzi, SUM(co.total) AS total_val " +
                     "FROM comenzi co JOIN clienti cl ON co.client_id=cl.id " +
                     "GROUP BY cl.id ORDER BY total_val DESC LIMIT 5";
        try (Statement st = conn().createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                rows.add(new String[]{
                    rs.getString("client"),
                    String.valueOf(rs.getInt("nr_comenzi")),
                    String.format("%.2f MDL", rs.getDouble("total_val"))
                });
            }
        }
        return rows;
    }

    /** Raport 3: Activitatea curierilor. */
    public List<String[]> raportCurieri() throws Exception {
        List<String[]> rows = new ArrayList<>();
        String sql = "SELECT CONCAT(cu.nume,' ',cu.prenume) AS curier, cu.vehicul, " +
                     "COUNT(co.id) AS nr_livrari, COALESCE(SUM(co.total),0) AS total_val " +
                     "FROM curieri cu LEFT JOIN comenzi co ON cu.id=co.curier_id " +
                     "GROUP BY cu.id ORDER BY nr_livrari DESC";
        try (Statement st = conn().createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                rows.add(new String[]{
                    rs.getString("curier"),
                    rs.getString("vehicul"),
                    String.valueOf(rs.getInt("nr_livrari")),
                    String.format("%.2f MDL", rs.getDouble("total_val"))
                });
            }
        }
        return rows;
    }

    private Comanda mapRow(ResultSet rs) throws SQLException {
        int curierId = rs.getInt("curier_id");
        String curierNume = null;
        if (!rs.wasNull()) {
            curierNume = rs.getString("cu_nume") + " " + rs.getString("cu_prenume");
        }
        return new Comanda(
            rs.getInt("id"),
            rs.getInt("client_id"),
            rs.getString("cl_nume") + " " + rs.getString("cl_prenume"),
            rs.wasNull() ? null : curierId,
            curierNume,
            StatusComanda.fromString(rs.getString("status")),
            rs.getDouble("total"),
            rs.getString("adresa_livrare"),
            rs.getString("observatii"),
            rs.getTimestamp("creat_la") != null
                ? rs.getTimestamp("creat_la").toLocalDateTime()
                : LocalDateTime.now()
        );
    }
}
