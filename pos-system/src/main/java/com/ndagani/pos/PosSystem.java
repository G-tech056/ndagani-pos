package com.ndagani.pos;

import com.ndagani.pos.dao.JdbcProductDao;
import com.ndagani.pos.dao.JdbcUserDao;
import com.ndagani.pos.dao.ProductDao;
import com.ndagani.pos.dao.UserDao;
import com.ndagani.pos.model.Product;
import com.ndagani.pos.model.User;
import java.math.BigDecimal;
import java.sql.SQLException;

/** Temporary DAO test. Replaced later by the real start-up code. */
public class PosSystem {

    public static void main(String[] args) {
        try {
            UserDao users = new JdbcUserDao();
            ProductDao products = new JdbcProductDao();

            System.out.println("cashier role: "
                    + users.findByUsername("cashier").map(User::role).orElse(null));
            System.out.println("'nobody' exists: "
                    + users.findByUsername("nobody").isPresent());
            System.out.println("Products: " + products.findAll().size());
            System.out.println("Search 'dap':");
            products.searchByName("dap").forEach(p -> System.out.println("  " + p));

            // Add, change and delete a test product.
            int id = products.insert(new Product(0, "Test Item", "Seeds",
                    new BigDecimal("10.00"), 5, 2));
            products.updatePrice(id, new BigDecimal("12.50"));
            System.out.println("After price update: " + products.findById(id).orElseThrow());
            products.delete(id);
            System.out.println("Deleted: " + products.findById(id).isEmpty());
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }
}