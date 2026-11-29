package com.ndagani.pos;

import com.ndagani.pos.dao.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Temporary connection test. Replaced later by the real start-up code. */
public class PosSystem {

    public static void main(String[] args) {
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM products");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            System.out.println("Connected to ndagani_pos. Products: " + rs.getInt(1));
        } catch (SQLException e) {
            System.out.println("Connection failed: " + e.getMessage());
        }
    }
}