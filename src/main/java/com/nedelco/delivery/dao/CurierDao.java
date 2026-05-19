package com.nedelco.delivery.dao;

import com.nedelco.delivery.db.DatabaseManager;
import com.nedelco.delivery.model.Curier;
import com.nedelco.delivery.model.TipVehicul;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO pentru entitatea Curier.
 * Implementează GenericDao (INTERFAȚĂ).
 */
public class CurierDao implements GenericDao<Curier, Integer> {

    private Connection conn() {
        return DatabaseManager.getInstance().getConnection();
    }

    @Override
    public int save(Curier c) throws Exception {
        String sql = "INSERT INTO curieri (nume, prenume, telefon, email, vehicul, status) VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = conn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getNume());
            ps.setString(2, c.getPrenume());
            ps.setString(3, c.getTelefon());
            ps.setString(4, c.getEmail());
            ps.setString(5, c.getVehicul() != null ? c.getVehicul().name() : "SCUTER");
            ps.setString(6, c.getStatus() != null ? c.getStatus() : "DISPONIBIL");
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) return rs.getInt(1);
        }
        return -1;
    }

    @Override
    public boolean update(Curier c) throws Exception {
        String sql = "UPDATE curieri SET nume=?, prenume=?, telefon=?, email=?, vehicul=?, status=? WHERE id=?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, c.getNume());
            ps.setString(2, c.getPrenume());
            ps.setString(3, c.getTelefon());
            ps.setString(4, c.getEmail());
            ps.setString(5, c.getVehicul() != null ? c.getVehicul().name() : "SCUTER");
            ps.setString(6, c.getStatus() != null ? c.getStatus() : "DISPONIBIL");
            ps.setInt(7, c.getId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(Integer id) throws Exception {
        try (PreparedStatement ps = conn().prepareStatement("DELETE FROM curieri WHERE id=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Optional<Curier> findById(Integer id) throws Exception {
        try (PreparedStatement ps = conn().prepareStatement("SELECT * FROM curieri WHERE id=?")) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(mapRow(rs));
        }
        return Optional.empty();
    }

    @Override
    public List<Curier> findAll() throws Exception {
        List<Curier> list = new ArrayList<>();
        try (Statement st = conn().createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM curieri ORDER BY nume")) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    /** Returnează doar curierii disponibili. */
    public List<Curier> findDisponibili() throws Exception {
        List<Curier> list = new ArrayList<>();
        try (PreparedStatement ps = conn().prepareStatement(
                "SELECT * FROM curieri WHERE status='DISPONIBIL' ORDER BY nume")) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    /** Căutare după nume sau vehicul. */
    public List<Curier> search(String query) throws Exception {
        List<Curier> list = new ArrayList<>();
        String sql = "SELECT * FROM curieri WHERE CONCAT(nume,' ',prenume) LIKE ? OR vehicul LIKE ? ORDER BY nume";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            String like = "%" + query + "%";
            ps.setString(1, like);
            ps.setString(2, like);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    private Curier mapRow(ResultSet rs) throws SQLException {
        return new Curier(
            rs.getInt("id"),
            rs.getString("nume"),
            rs.getString("prenume"),
            rs.getString("telefon"),
            rs.getString("email"),
            TipVehicul.fromString(rs.getString("vehicul")),
            rs.getString("status")
        );
    }
}
