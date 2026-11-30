package com.ndagani.pos.view;

import com.ndagani.pos.model.Role;
import com.ndagani.pos.model.User;
import java.io.IOException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.stage.Stage;

/** Controller for main.fxml, the main window shown after a successful login. */
public class MainController {

    @FXML private Label infoLabel;
    @FXML private MenuItem newSaleItem;
    @FXML private MenuItem stockItem;
    @FXML private MenuItem syncItem;
    @FXML private MenuItem backOfficeItem;

    /**
     * Receives the logged-in user and enables only the menu items that the
     * user's role may use: cashiers sell; supervisors also view stock and
     * synchronise with head office; administrators can also open the
     * back office.
     *
     * @param user the user who has just logged in
     */
    void initData(User user) {
        boolean cashier = user.role() == Role.CASHIER;
        stockItem.setDisable(cashier);
        syncItem.setDisable(cashier);
        backOfficeItem.setDisable(user.role() != Role.ADMIN);
        infoLabel.setText("Logged in as " + user.username()
                + " (" + user.role() + ")");
    }

    @FXML
    private void handleNewSale() {
        infoLabel.setText("The sales screen is built in a later step.");
    }

    @FXML
    private void handleStock() {
        infoLabel.setText("The stock view is built in a later step.");
    }

    @FXML
    private void handleSync() {
        infoLabel.setText("Head-office sync is built in a later step.");
    }

    @FXML
    private void handleBackOffice() {
        infoLabel.setText("The back office is built in a later step.");
    }

    /** Returns to the login screen. */
    @FXML
    private void handleLogout() throws IOException {
        Stage stage = (Stage) infoLabel.getScene().getWindow();
        Parent root = FXMLLoader.load(MainController.class.getResource("login.fxml"));
        stage.setTitle("Ndagani Agrovet - Login");
        stage.setScene(new Scene(root));
    }
}