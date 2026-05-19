package com.nedelco.delivery.dao;

import com.nedelco.delivery.db.DatabaseManager;
import com.nedelco.delivery.model.Categorie;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// ─────────────────────────────────────────────
// DAO pentru Categorii
// ─────────────────────────────────────────────
// ─────────────────────────────────────────────
// DAO pentru Categorii
// ─────────────────────────────────────────────
public class CategorieDao implements GenericDao<Categorie, Integer> {

    private Connection conn() {
        return DatabaseManager.getInstance().getConnection();
    }

    @Override
    public int save(Categorie c) throws Exception {
        String sql = "INSERT INTO categorii (nume, descriere, icon) VALUES (?,?,?)";
        try (PreparedStatement ps = conn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getNume());
            ps.setString(2, c.getDescriere());
            ps.setString(3, c.getIcon());
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) return rs.getInt(1);
        }
        return -1;
    }

    @Override
    public boolean update(Categorie c) throws Exception {
        String sql = "UPDATE categorii SET nume=?, descriere=?, icon=? WHERE id=?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, c.getNume());
            ps.setString(2, c.getDescriere());
            ps.setString(3, c.getIcon());
            ps.setInt(4, c.getId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(Integer id) throws Exception {
        try (PreparedStatement ps = conn().prepareStatement("DELETE FROM categorii WHERE id=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Optional<Categorie> findById(Integer id) throws Exception {
        try (PreparedStatement ps = conn().prepareStatement("SELECT * FROM categorii WHERE id=?")) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(mapRow(rs));
        }
        return Optional.empty();
    }

    @Override
    public List<Categorie> findAll() throws Exception {
        List<Categorie> list = new ArrayList<>();
        try (Statement st = conn().createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM categorii ORDER BY nume")) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    private Categorie mapRow(ResultSet rs) throws SQLException {
        return new Categorie(
                rs.getInt("id"),
                rs.getString("nume"),
                rs.getString("descriere"),
                rs.getString("icon")
        );
    }
}
