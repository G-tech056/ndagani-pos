package com.ndagani.pos.security;

/** One-off tool: prints the INSERT statement for the sample users. */
public final class UserHashTool {

    private UserHashTool() {
    }

    public static void main(String[] args) {
        // username, password, role
        String[][] users = {
            {"cashier", "Cashier@2026", "CASHIER"},
            {"supervisor", "Super@2026", "SUPERVISOR"},
            {"admin", "Admin@2026", "ADMIN"}
        };
        System.out.println("INSERT INTO users (username, password_hash, role) VALUES");
        for (int i = 0; i < users.length; i++) {
            String hash = PasswordHasher.hash(users[i][1]);
            String end = (i < users.length - 1) ? "," : ";";
            System.out.println("('" + users[i][0] + "', '" + hash + "', '"
                    + users[i][2] + "')" + end);
        }
        String sample = PasswordHasher.hash(users[0][1]);
        System.out.println("-- right password: " + PasswordHasher.verify(users[0][1], sample));
        System.out.println("-- wrong password: " + PasswordHasher.verify("wrong", sample));
    }
}