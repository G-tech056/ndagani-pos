package com.ndagani.pos.view;

import com.ndagani.pos.dao.JdbcUserDao;
import com.ndagani.pos.dao.UserDao;
import com.ndagani.pos.model.User;
import com.ndagani.pos.security.PasswordHasher;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;
import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.util.Duration;

/** Controller for login.fxml. */
public class LoginController {

    private static final int MAX_ATTEMPTS = 3;
    private static final Duration LOCK_TIME = Duration.seconds(30);

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Button loginButton;
    @FXML private Label messageLabel;

    private final UserDao userDao = new JdbcUserDao();
    private int failedAttempts = 0;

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
                failedAttempts = 0;
                openMainWindow(user.get());
                return;
            }
            registerFailure();
        } catch (SQLException e) {
            // A database problem is not a failed login, so it is not counted.
            messageLabel.setText("Database error: " + e.getMessage());
        } catch (IOException e) {
            messageLabel.setText("Could not open the main window: " + e.getMessage());
        }
        passwordField.clear();
    }

    /** Counts a failed attempt and locks the Login button after three. */
    private void registerFailure() {
        failedAttempts++;
        if (failedAttempts >= MAX_ATTEMPTS) {
            loginButton.setDisable(true);
            messageLabel.setText("Too many failed attempts. Login is disabled for 30 seconds.");
            PauseTransition pause = new PauseTransition(LOCK_TIME);
            pause.setOnFinished(e -> {
                loginButton.setDisable(false);
                failedAttempts = 0;
                messageLabel.setText("You can try again.");
            });
            pause.play();
        } else {
            messageLabel.setText("Wrong username or password. Attempts left: "
                    + (MAX_ATTEMPTS - failedAttempts));
        }
    }

    /** Replaces the login screen with the main window for this user. */
    private void openMainWindow(User user) throws IOException {
        FXMLLoader loader = new FXMLLoader(LoginController.class.getResource("main.fxml"));
        Parent root = loader.load();
        MainController controller = loader.getController();
        controller.initData(user);
        Stage stage = (Stage) loginButton.getScene().getWindow();
        stage.setTitle("Ndagani Agrovet - " + user.username() + " (" + user.role() + ")");
        stage.setScene(new Scene(root));
    }
}