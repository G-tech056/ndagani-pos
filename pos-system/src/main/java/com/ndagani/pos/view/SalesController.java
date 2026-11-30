package com.ndagani.pos.view;

import com.ndagani.pos.dao.JdbcProductDao;
import com.ndagani.pos.dao.ProductDao;
import com.ndagani.pos.model.Product;
import com.ndagani.pos.model.User;
import com.ndagani.pos.viewmodel.CartLine;
import com.ndagani.pos.viewmodel.PosViewModel;
import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

/**
 * Controller for sales.fxml. It only connects the screen to the
 * {@link PosViewModel}; the rules live in the view model.
 */
public class SalesController {

    @FXML private TextField searchField;
    @FXML private ProgressIndicator progress;
    @FXML private TableView<Product> productTable;
    @FXML private TableColumn<Product, String> nameColumn;
    @FXML private TableColumn<Product, String> categoryColumn;
    @FXML private TableColumn<Product, String> priceColumn;
    @FXML private TableColumn<Product, Number> stockColumn;
    @FXML private TextField quantityField;
    @FXML private Button addButton;
    @FXML private TableView<CartLine> cartTable;
    @FXML private TableColumn<CartLine, String> cartNameColumn;
    @FXML private TableColumn<CartLine, Number> cartQuantityColumn;
    @FXML private TableColumn<CartLine, String> cartTotalColumn;
    @FXML private Label totalLabel;
    @FXML private Button checkoutButton;
    @FXML private Label statusLabel;

    private final PosViewModel viewModel = new PosViewModel();
    private final ProductDao productDao = new JdbcProductDao();
    private User currentUser;

    /** Runs once after the FXML is loaded: sets up the columns and bindings. */
    @FXML
    private void initialize() {
        nameColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().name()));
        categoryColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().category()));
        priceColumn.setCellValueFactory(c -> new SimpleStringProperty(kes(c.getValue().unitPrice())));
        stockColumn.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().stock()));
        cartNameColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().product().name()));
        cartQuantityColumn.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().quantity()));
        cartTotalColumn.setCellValueFactory(c -> new SimpleStringProperty(kes(c.getValue().lineTotal())));

        productTable.setItems(viewModel.getProducts());
        cartTable.setItems(viewModel.getCart());

        // The view model follows the screen, and the screen follows the view model.
        viewModel.selectedProductProperty().bind(productTable.getSelectionModel().selectedItemProperty());
        quantityField.textProperty().bindBidirectional(viewModel.quantityTextProperty());
        addButton.disableProperty().bind(viewModel.quantityValidProperty().not());
        totalLabel.textProperty().bind(viewModel.totalTextProperty());
        checkoutButton.disableProperty().bind(viewModel.checkoutDisabledProperty());
        viewModel.quantityErrorProperty().addListener((obs, was, error) -> markQuantity(error));
    }

    /**
     * Receives the logged-in user and loads all products.
     *
     * @param user the user who is selling
     */
    void initData(User user) {
        this.currentUser = user;
        loadProducts("");
    }

    @FXML
    private void handleSearch() {
        loadProducts(searchField.getText().trim());
    }

    @FXML
    private void handleShowAll() {
        searchField.clear();
        loadProducts("");
    }

    @FXML
    private void handleAdd() {
        if (viewModel.addToCart()) {
            statusLabel.setText("Added to cart.");
        }
    }

    @FXML
    private void handleRemove() {
        CartLine selected = cartTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            viewModel.removeLine(selected);
        }
    }

    @FXML
    private void handleCheckout() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setHeaderText("Checkout is built in the next step.");
        alert.showAndWait();
    }

    /** Searches in a background Task so the window never freezes. */
    private void loadProducts(String text) {
        Task<List<Product>> task = new Task<>() {
            @Override
            protected List<Product> call() throws Exception {
                return productDao.searchByName(text);
            }
        };
        progress.visibleProperty().bind(task.runningProperty());
        task.setOnSucceeded(e -> {
            viewModel.setProducts(task.getValue());
            statusLabel.setText(task.getValue().size() + " products found.");
        });
        task.setOnFailed(e -> showError("Could not load the products", task.getException()));
        Thread worker = new Thread(task);
        worker.setDaemon(true);
        worker.start();
    }

    /** Adds or removes the "invalid" style class, which draws the red border. */
    private void markQuantity(boolean invalid) {
        quantityField.getStyleClass().remove("invalid");
        if (invalid) {
            quantityField.getStyleClass().add("invalid");
        }
    }

    private void showError(String header, Throwable error) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Database error");
        alert.setHeaderText(header);
        alert.setContentText(error == null ? "Unknown error" : error.getMessage());
        alert.showAndWait();
    }

    private static String kes(BigDecimal amount) {
        return String.format(Locale.ROOT, "KES %,.2f", amount);
    }
}