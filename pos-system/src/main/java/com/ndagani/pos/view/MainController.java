package com.ndagani.pos.view;

import com.ndagani.pos.backoffice.BackOfficeApp;
import com.ndagani.pos.model.Role;
import com.ndagani.pos.model.User;
import com.ndagani.pos.rmi.HeadOfficeClient;
import com.ndagani.pos.rmi.HeadOfficeOfflineException;
import java.io.IOException;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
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

    private User currentUser;
    private boolean syncing = false;

    /**
     * Receives the logged-in user and enables only the menu items that the
     * user's role may use: cashiers sell; supervisors also view stock and
     * synchronise with head office; administrators can also open the
     * back office.
     *
     * @param user the user who has just logged in
     */
    void initData(User user) {
        this.currentUser = user;
        boolean cashier = user.role() == Role.CASHIER;
        stockItem.setDisable(cashier);
        syncItem.setDisable(cashier);
        backOfficeItem.setDisable(user.role() != Role.ADMIN);
        infoLabel.setText("Logged in as " + user.username()
                + " (" + user.role() + ")");
    }

    /** Opens the sales screen in its own window. */
    @FXML
    private void handleNewSale() {
        try {
            FXMLLoader loader = new FXMLLoader(MainController.class.getResource("sales.fxml"));
            Parent root = loader.load();
            SalesController controller = loader.getController();
            controller.initData(currentUser);
            Stage stage = new Stage();
            stage.setTitle("New Sale - " + currentUser.username());
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            infoLabel.setText("Could not open the sales screen: " + e.getMessage());
        }
    }

    @FXML
    private void handleStock() {
        infoLabel.setText("The stock view is built in a later step.");
    }

    /**
     * Synchronises with head office in a background Task: applies the price
     * updates and sends today's total. If the server cannot be reached the
     * message "Head office offline" is shown and the program keeps working.
     */
    @FXML
    private void handleSync() {
        if (syncing) {
            return;
        }
        syncing = true;
        infoLabel.setText("Synchronising with head office...");
        Task<String> task = new Task<>() {
            @Override
            protected String call() throws Exception {
                return new HeadOfficeClient().synchronise();
            }
        };
        task.setOnSucceeded(e -> {
            syncing = false;
            infoLabel.setText(task.getValue());
        });
        task.setOnFailed(e -> {
            syncing = false;
            Throwable error = task.getException();
            if (error instanceof HeadOfficeOfflineException) {
                infoLabel.setText("Head office offline");
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("Sync with Head Office");
                alert.setHeaderText("Head office offline");
                alert.setContentText("The shop can keep selling. Try the sync again later.");
                alert.show();
            } else {
                infoLabel.setText("Sync failed: " + error.getMessage());
            }
        });
        Thread worker = new Thread(task);
        worker.setDaemon(true);
        worker.start();
    }

    /** Opens the Swing back office (the menu item is enabled for administrators only). */
    @FXML
    private void handleBackOffice() {
        BackOfficeApp.open();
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