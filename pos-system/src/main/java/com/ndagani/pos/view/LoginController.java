package com.ndagani.pos.view;

import com.ndagani.pos.dao.JdbcUserDao;
import com.ndagani.pos.dao.UserDao;
import com.ndagani.pos.model.User;
import com.ndagani.pos.security.PasswordHasher;
import java.sql.SQLException;
import java.util.Optional;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/** Controller for login.fxml. */
public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Button loginButton;
    @FXML private Label messageLabel;

    private final UserDao userDao = new JdbcUserDao();

    /** Handles the Login button and the Enter key. */
    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();
        if (username.isEmpty() || password.isEmpty()) {
            messageLabel.setText("Enter your username and password.");
            return;
        }
        try {
            Optional<User> user = userDao.findByUsername(username);
            // The same message for a wrong username and a wrong password.
            if (user.isPresent()
                    && PasswordHasher.verify(password, user.get().passwordHash())) {
                messageLabel.setText("Welcome, " + user.get().username()
                        + " (" + user.get().role() + ")");
            } else {
                messageLabel.setText("Wrong username or password.");
            }
        } catch (SQLException e) {
            messageLabel.setText("Database error: " + e.getMessage());
        }
        passwordField.clear();
    }
}