package com.ndagani.pos;

import com.ndagani.pos.dao.DatabaseConnection;
import com.ndagani.pos.dao.InsufficientStockException;
import com.ndagani.pos.dao.JdbcProductDao;
import com.ndagani.pos.dao.JdbcSaleDao;
import com.ndagani.pos.dao.ProductDao;
import com.ndagani.pos.dao.SaleDao;
import com.ndagani.pos.model.PaymentMethod;
import com.ndagani.pos.model.Sale;
import com.ndagani.pos.model.SaleItem;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

/** Temporary saveSale test. Replaced later by the real start-up code. */
public class PosSystem {

    public static void main(String[] args) throws Exception {
        ProductDao products = new JdbcProductDao();
        SaleDao sales = new JdbcSaleDao();

        // 1. A normal sale: 2 x Maize Seed (product 1, KES 450.00 each), by user 1.
        int before = products.findById(1).orElseThrow().stock();
        Sale ok = new Sale(0, 1, LocalDateTime.now(), PaymentMethod.CASH, null,
                new BigDecimal("900.00"),
                List.of(new SaleItem(1, 2, new BigDecimal("900.00"))));
        int saleId = sales.saveSale(ok);
        int after = products.findById(1).orElseThrow().stock();
        System.out.println("Sale " + saleId + " saved. Maize stock " + before + " -> " + after);

        // 2. A sale that must fail: 1 x Maize Seed + 12 x DAP (only 4 DAP in stock).
        int salesBefore = count("SELECT COUNT(*) FROM sales");
        Sale bad = new Sale(0, 1, LocalDateTime.now(), PaymentMethod.CASH, null,
                new BigDecimal("70050.00"),
                List.of(new SaleItem(1, 1, new BigDecimal("450.00")),
                        new SaleItem(5, 12, new BigDecimal("69600.00"))));
        try {
            sales.saveSale(bad);
            System.out.println("ERROR: the sale should have failed");
        } catch (InsufficientStockException e) {
            System.out.println("Rejected: " + e.getMessage());
        }
        System.out.println("Sales rows unchanged: "
                + (count("SELECT COUNT(*) FROM sales") == salesBefore));
        System.out.println("Maize stock unchanged: "
                + (products.findById(1).orElseThrow().stock() == after));
    }

    private static int count(String sql) throws SQLException {
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }
}