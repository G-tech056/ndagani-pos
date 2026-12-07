package com.ndagani.pos.dao;

import com.ndagani.pos.model.Product;
import com.ndagani.pos.model.ProductSales;
import java.math.BigDecimal;
import java.time.LocalDate;
import com.ndagani.pos.model.Sale;
import com.ndagani.pos.model.SaleItem;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;

/** JDBC implementation of {@link SaleDao}. Every query is a PreparedStatement. */
public class JdbcSaleDao implements SaleDao {
    
     /** {@inheritDoc} */
    @Override
    public int saveSale(Sale sale) throws SQLException, InsufficientStockException {
        try (Connection con = DatabaseConnection.getConnection()) {
            // Start a transaction: nothing is permanent until commit().
            con.setAutoCommit(false);
            try {
                int saleId = insertSale(con, sale);
                for (SaleItem item : sale.items()) {
                    insertItem(con, saleId, item);
                    reduceStock(con, item);
                }
                con.commit();
                return saleId;
            } catch (SQLException | InsufficientStockException | RuntimeException e) {
                // Any failure undoes every step done so far.
                con.rollback();
                throw e;
            }
        }
    }

    private int insertSale(Connection con, Sale sale) throws SQLException {
        String sql = "INSERT INTO sales "
                   + "(user_id, sale_time, payment_method, mpesa_code, total) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, sale.userId());
            ps.setTimestamp(2, Timestamp.valueOf(sale.saleTime()));
            ps.setString(3, sale.paymentMethod().name());
            ps.setString(4, sale.mpesaCode());      // null for cash sales
            ps.setBigDecimal(5, sale.total());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    private void insertItem(Connection con, int saleId, SaleItem item) throws SQLException {
        String sql = "INSERT INTO sale_items (sale_id, product_id, quantity, line_total) "
                   + "VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, saleId);
            ps.setInt(2, item.productId());
            ps.setInt(3, item.quantity());
            ps.setBigDecimal(4, item.lineTotal());
            ps.executeUpdate();
        }
    }

    /**
     * Reduces the stock only if enough is left. The check and the change are
     * one statement, so two cashiers cannot both sell the last bags.
     */
    private void reduceStock(Connection con, SaleItem item)
            throws SQLException, InsufficientStockException {
        String sql = "UPDATE products SET stock = stock - ? "
                   + "WHERE product_id = ? AND stock >= ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, item.quantity());
            ps.setInt(2, item.productId());
            ps.setInt(3, item.quantity());
            if (ps.executeUpdate() == 0) {
                throw new InsufficientStockException(item.productId(),
                        describeShortage(con, item));
            }
        }
    }

    private String describeShortage(Connection con, SaleItem item) throws SQLException {
        String sql = "SELECT name, stock FROM products WHERE product_id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, item.productId());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return "Not enough stock for " + rs.getString("name")
                            + ": wanted " + item.quantity()
                            + ", have " + rs.getInt("stock");
                }
            }
        }
        return "Not enough stock for product " + item.productId();
    }
    
     /** {@inheritDoc} */
       @Override
    public ProductSales productSalesOn(Product product, LocalDate date) throws SQLException {
        String sql = "SELECT COALESCE(SUM(si.quantity), 0), COALESCE(SUM(si.line_total), 0) "
                   + "FROM sale_items si JOIN sales s ON s.sale_id = si.sale_id "
                   + "WHERE si.product_id = ? AND s.sale_time >= ? AND s.sale_time < ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, product.id());
            ps.setTimestamp(2, Timestamp.valueOf(date.atStartOfDay()));
            ps.setTimestamp(3, Timestamp.valueOf(date.plusDays(1).atStartOfDay()));
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                BigDecimal amount = rs.getBigDecimal(2);
                return new ProductSales(product.name(), rs.getInt(1), amount);
            }
        }
    }
    
     /** {@inheritDoc} */
     @Override
    public BigDecimal totalOn(LocalDate date) throws SQLException {
        String sql = "SELECT COALESCE(SUM(total), 0) FROM sales "
                   + "WHERE sale_time >= ? AND sale_time < ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(date.atStartOfDay()));
            ps.setTimestamp(2, Timestamp.valueOf(date.plusDays(1).atStartOfDay()));
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getBigDecimal(1);
            }
        }
    }
}