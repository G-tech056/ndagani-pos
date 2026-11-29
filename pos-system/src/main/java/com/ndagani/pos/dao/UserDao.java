package com.ndagani.pos.dao;

import com.ndagani.pos.model.User;
import java.sql.SQLException;
import java.util.Optional;

/** Data access for the users table. */
public interface UserDao {

    /**
     * Finds a user by username.
     *
     * @param username the username to look for
     * @return the user, or an empty Optional if there is no such user
     * @throws SQLException if the database cannot be read
     */
    Optional<User> findByUsername(String username) throws SQLException;
}