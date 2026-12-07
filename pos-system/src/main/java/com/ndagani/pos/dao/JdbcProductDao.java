package com.ndagani.pos.dao;

import com.ndagani.pos.model.Product;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** JDBC implementation of {@link ProductDao}. Every query is a PreparedStatement. */
public class JdbcProductDao implements ProductDao {

    private static final String COLUMNS =
            "product_id, name, category, unit_price, stock, reorder_level";
    
     /** {@inheritDoc} */
    @Override
    public List<Product> findAll() throws SQLException {
        return query("SELECT " + COLUMNS + " FROM products ORDER BY name");
    }

    @Override
    public List<Product> searchByName(String text) throws SQLException {
        String pattern = "%" + text + "%";
        return query("SELECT " + COLUMNS + " FROM products "
                   + "WHERE name LIKE ? OR category LIKE ? ORDER BY name",
                   pattern, pattern);
    }

    @Override
    public Optional<Product> findById(int id) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM products WHERE product_id = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    @Override
    public int insert(Product p) throws SQLException {
        String sql = "INSERT INTO products "
                   + "(name, category, unit_price, stock, reorder_level) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.name());
            ps.setString(2, p.category());
            ps.setBigDecimal(3, p.unitPrice());
            ps.setInt(4, p.stock());
            ps.setInt(5, p.reorderLevel());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    @Override
    public void update(Product p) throws SQLException {
        String sql = "UPDATE products SET name = ?, category = ?, unit_price = ?, "
                   + "stock = ?, reorder_level = ? WHERE product_id = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.name());
            ps.setString(2, p.category());
            ps.setBigDecimal(3, p.unitPrice());
            ps.setInt(4, p.stock());
            ps.setInt(5, p.reorderLevel());
            ps.setInt(6, p.id());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(int productId) throws SQLException {
        String sql = "DELETE FROM products WHERE product_id = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, productId);
            ps.executeUpdate();
        }
    }

    @Override
    public void updatePrice(int productId, BigDecimal newPrice) throws SQLException {
        String sql = "UPDATE products SET unit_price = ? WHERE product_id = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBigDecimal(1, newPrice);
            ps.setInt(2, productId);
            ps.executeUpdate();
        }
    }

    /** Runs a SELECT whose ? placeholders are all text values. */
    private List<Product> query(String sql, String... params) throws SQLException {
        List<Product> result = new ArrayList<>();
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setString(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(map(rs));
                }
            }
        }
        return result;
    }

    private Product map(ResultSet rs) throws SQLException {
        return new Product(
                rs.getInt("product_id"),
                rs.getString("name"),
                rs.getString("category"),
                rs.getBigDecimal("unit_price"),
                rs.getInt("stock"),
                rs.getInt("reorder_level"));
    }
}