package com.ndagani.pos.view;

import com.ndagani.pos.dao.InsufficientStockException;
import com.ndagani.pos.dao.JdbcProductDao;
import com.ndagani.pos.dao.JdbcSaleDao;
import com.ndagani.pos.dao.ProductDao;
import com.ndagani.pos.dao.SaleDao;
import com.ndagani.pos.model.CashPayment;
import com.ndagani.pos.model.MpesaPayment;
import com.ndagani.pos.model.Payment;
import com.ndagani.pos.model.PaymentMethod;
import com.ndagani.pos.model.Product;
import com.ndagani.pos.model.Receipt;
import com.ndagani.pos.model.Sale;
import com.ndagani.pos.model.User;
import com.ndagani.pos.viewmodel.CartLine;
import com.ndagani.pos.viewmodel.PosViewModel;
import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

/**
 * Controller for sales.fxml. It connects the screen to the
 * {@link PosViewModel}; the rules live in the view model and all SQL
 * lives in the DAOs.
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
    private final SaleDao saleDao = new JdbcSaleDao();
    /** True while a sale is being saved, so Checkout cannot be pressed twice. */
    private final BooleanProperty busy = new SimpleBooleanProperty(false);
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
        checkoutButton.disableProperty().bind(viewModel.checkoutDisabledProperty().or(busy));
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

    /**
     * Asks how the customer pays, processes the payment through a
     * {@link Payment} reference, and saves the sale in a background Task.
     */
    @FXML
    private void handleCheckout() {
        BigDecimal total = viewModel.getTotal();

        // 1. Ask how the customer pays.
        ChoiceBox<PaymentMethod> methodBox =
                new ChoiceBox<>(FXCollections.observableArrayList(PaymentMethod.values()));
        methodBox.setValue(PaymentMethod.CASH);
        Label inputLabel = new Label("Cash received (KES):");
        TextField inputField = new TextField();
        methodBox.valueProperty().addListener((obs, old, method) -> {
            inputLabel.setText(method == PaymentMethod.CASH
                    ? "Cash received (KES):" : "M-Pesa transaction code:");
            inputField.clear();
        });
        VBox box = new VBox(10,
                new Label("Amount due: " + kes(total)),
                new Label("Payment method:"), methodBox, inputLabel, inputField);
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Checkout");
        dialog.getDialogPane().setContent(box);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        Optional<ButtonType> answer = dialog.showAndWait();
        if (answer.isEmpty() || answer.get() != ButtonType.OK) {
            return;
        }

        // 2. Process the payment. The variable is a Payment; the object decides how.
        PaymentMethod method = methodBox.getValue();
        String text = inputField.getText().trim();
        String mpesaCode = null;
        Receipt receipt;
        try {
            Payment payment;
            if (method == PaymentMethod.CASH) {
                payment = new CashPayment(Double.parseDouble(text));
            } else {
                payment = new MpesaPayment(text);
                mpesaCode = text.toUpperCase();
            }
            receipt = payment.process(total.doubleValue());
        } catch (NumberFormatException e) {
            showWarning("Payment not accepted", "Enter the cash received as a number.");
            return;
        } catch (IllegalArgumentException e) {
            showWarning("Payment not accepted", e.getMessage());
            return;
        }

        // 3. Save the sale in a background Task.
        Sale sale = viewModel.buildSale(currentUser.id(), method, mpesaCode);
        Task<Integer> task = new Task<>() {
            @Override
            protected Integer call() throws Exception {
                return saleDao.saveSale(sale);
            }
        };
        busy.set(true);
        progress.visibleProperty().bind(task.runningProperty());
        task.setOnSucceeded(e -> {
            busy.set(false);
            showReceipt(task.getValue(), receipt);
            viewModel.clearCart();
            statusLabel.setText("Sale " + task.getValue() + " saved.");
            loadProducts(searchField.getText().trim());
        });
        task.setOnFailed(e -> {
            busy.set(false);
            Throwable error = task.getException();
            if (error instanceof InsufficientStockException) {
                // The rollback has already undone everything.
                showWarning("Sale rejected - nothing was saved", error.getMessage());
            } else {
                showError("The sale could not be saved", error);
            }
            // Show the stock as it really is now.
            loadProducts(searchField.getText().trim());
        });
        Thread worker = new Thread(task);
        worker.setDaemon(true);
        worker.start();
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

    private void showReceipt(int saleId, Receipt receipt) {
        String text = String.format(Locale.ROOT,
                "Sale no: %d%nMethod: %s%nAmount due: KES %,.2f%nAmount paid: KES %,.2f%nChange due: KES %,.2f",
                saleId, receipt.getMethod(), receipt.getAmountDue(),
                receipt.getAmountPaid(), receipt.getChangeDue());
        if (receipt.getReference() != null) {
            text += "\nM-Pesa code: " + receipt.getReference();
        }
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Receipt");
        alert.setHeaderText("Payment received");
        alert.setContentText(text);
        alert.showAndWait();
    }

    private void showWarning(String header, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Checkout");
        alert.setHeaderText(header);
        alert.setContentText(message);
        alert.showAndWait();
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