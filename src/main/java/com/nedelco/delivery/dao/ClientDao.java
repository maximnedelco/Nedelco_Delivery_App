package com.nedelco.delivery.dao;

import com.nedelco.delivery.db.DatabaseManager;
import com.nedelco.delivery.model.Client;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO pentru entitatea Client.
 * Implementează GenericDao (INTERFAȚĂ).
 */
public class ClientDao implements GenericDao<Client, Integer> {

    private Connection conn() {
        return DatabaseManager.getInstance().getConnection();
    }

    @Override
    public int save(Client c) throws Exception {
        String sql = "INSERT INTO clienti (nume, prenume, email, telefon, adresa) VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = conn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getNume());
            ps.setString(2, c.getPrenume());
            ps.setString(3, c.getEmail());
            ps.setString(4, c.getTelefon());
            ps.setString(5, c.getAdresa());
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) return rs.getInt(1);
        }
        return -1;
    }

    @Override
    public boolean update(Client c) throws Exception {
        String sql = "UPDATE clienti SET nume=?, prenume=?, email=?, telefon=?, adresa=? WHERE id=?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, c.getNume());
            ps.setString(2, c.getPrenume());
            ps.setString(3, c.getEmail());
            ps.setString(4, c.getTelefon());
            ps.setString(5, c.getAdresa());
            ps.setInt(6, c.getId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(Integer id) throws Exception {
        try (PreparedStatement ps = conn().prepareStatement("DELETE FROM clienti WHERE id=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Optional<Client> findById(Integer id) throws Exception {
        try (PreparedStatement ps = conn().prepareStatement("SELECT * FROM clienti WHERE id=?")) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(mapRow(rs));
        }
        return Optional.empty();
    }

    @Override
    public List<Client> findAll() throws Exception {
        List<Client> list = new ArrayList<>();
        try (Statement st = conn().createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM clienti ORDER BY nume, prenume")) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    /** Căutare după nume, prenume sau email. */
    public List<Client> search(String query) throws Exception {
        List<Client> list = new ArrayList<>();
        String sql = "SELECT * FROM clienti WHERE CONCAT(nume,' ',prenume) LIKE ? OR email LIKE ? ORDER BY nume";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            String like = "%" + query + "%";
            ps.setString(1, like);
            ps.setString(2, like);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    private Client mapRow(ResultSet rs) throws SQLException {
        return new Client(
            rs.getInt("id"),
            rs.getString("nume"),
            rs.getString("prenume"),
            rs.getString("email"),
            rs.getString("telefon"),
            rs.getString("adresa")
        );
    }
}
