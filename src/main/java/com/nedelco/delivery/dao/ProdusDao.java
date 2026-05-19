package com.nedelco.delivery.dao;

import com.nedelco.delivery.db.DatabaseManager;
import com.nedelco.delivery.model.Categorie;
import com.nedelco.delivery.model.Produs;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// ─────────────────────────────────────────────
// DAO pentru Produse
// ─────────────────────────────────────────────
/**
 * DAO pentru entitatea Produs.
 * Expus public; CategorieDao este package-private (folosit intern).
 */
public class ProdusDao implements GenericDao<Produs, Integer> {

    private final CategorieDao categorieDao = new CategorieDao();

    private Connection conn() {
        return DatabaseManager.getInstance().getConnection();
    }

    public CategorieDao getCategorieDao() { return categorieDao; }

    @Override
    public int save(Produs p) throws Exception {
        String sql = "INSERT INTO produse (nume, descriere, pret, categorie_id, disponibil) VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = conn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getNume());
            ps.setString(2, p.getDescriere());
            ps.setDouble(3, p.getPret());
            ps.setInt(4, p.getCategorieId());
            ps.setBoolean(5, p.isDisponibil());
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) return rs.getInt(1);
        }
        return -1;
    }

    @Override
    public boolean update(Produs p) throws Exception {
        String sql = "UPDATE produse SET nume=?, descriere=?, pret=?, categorie_id=?, disponibil=? WHERE id=?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, p.getNume());
            ps.setString(2, p.getDescriere());
            ps.setDouble(3, p.getPret());
            ps.setInt(4, p.getCategorieId());
            ps.setBoolean(5, p.isDisponibil());
            ps.setInt(6, p.getId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(Integer id) throws Exception {
        try (PreparedStatement ps = conn().prepareStatement("DELETE FROM produse WHERE id=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Optional<Produs> findById(Integer id) throws Exception {
        String sql = "SELECT p.*, c.nume AS cat_nume FROM produse p JOIN categorii c ON p.categorie_id=c.id WHERE p.id=?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(mapRow(rs));
        }
        return Optional.empty();
    }

    @Override
    public List<Produs> findAll() throws Exception {
        List<Produs> list = new ArrayList<>();
        String sql = "SELECT p.*, c.nume AS cat_nume FROM produse p JOIN categorii c ON p.categorie_id=c.id ORDER BY p.nume";
        try (Statement st = conn().createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    /** Căutare după nume sau categorie. */
    public List<Produs> search(String query) throws Exception {
        List<Produs> list = new ArrayList<>();
        String sql = "SELECT p.*, c.nume AS cat_nume FROM produse p JOIN categorii c ON p.categorie_id=c.id " +
                     "WHERE p.nume LIKE ? OR c.nume LIKE ? ORDER BY p.nume";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            String like = "%" + query + "%";
            ps.setString(1, like);
            ps.setString(2, like);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    /** Filtrare după categorie. */
    public List<Produs> findByCategorie(int categorieId) throws Exception {
        List<Produs> list = new ArrayList<>();
        String sql = "SELECT p.*, c.nume AS cat_nume FROM produse p JOIN categorii c ON p.categorie_id=c.id " +
                     "WHERE p.categorie_id=? ORDER BY p.nume";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, categorieId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    private Produs mapRow(ResultSet rs) throws SQLException {
        return new Produs(
            rs.getInt("id"),
            rs.getString("nume"),
            rs.getString("descriere"),
            rs.getDouble("pret"),
            rs.getInt("categorie_id"),
            rs.getString("cat_nume"),
            rs.getBoolean("disponibil")
        );
    }
}
