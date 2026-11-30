package com.ndagani.pos.viewmodel;

import com.ndagani.pos.model.PaymentMethod;
import com.ndagani.pos.model.Product;
import com.ndagani.pos.model.Sale;
import com.ndagani.pos.model.SaleItem;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.binding.ObjectBinding;
import javafx.beans.binding.StringBinding;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * The view model of the sales screen (the "VM" of Model-View-ViewModel).
 *
 * <p>It holds the state of the screen and the rules about it. It contains
 * no SQL and no JavaFX controls. The screen binds to its properties, so
 * the total label, the Checkout button and the quantity field update
 * themselves.</p>
 */
public class PosViewModel {

    private final ObservableList<Product> products = FXCollections.observableArrayList();
    private final ObservableList<CartLine> cart = FXCollections.observableArrayList();
    private final ObjectProperty<Product> selectedProduct = new SimpleObjectProperty<>();
    private final StringProperty quantityText = new SimpleStringProperty("");

    private final ObjectBinding<BigDecimal> total;
    private final StringBinding totalText;
    private final BooleanBinding checkoutDisabled;
    private final BooleanBinding quantityValid;
    private final BooleanBinding quantityError;

    /** Creates a view model with an empty cart. */
    public PosViewModel() {
        // Recalculated whenever a line is added, replaced or removed.
        total = Bindings.createObjectBinding(
                () -> cart.stream()
                        .map(CartLine::lineTotal)
                        .reduce(BigDecimal.ZERO, BigDecimal::add),
                cart);
        totalText = Bindings.createStringBinding(
                () -> "Total: " + formatKes(total.get()), total);
        checkoutDisabled = Bindings.isEmpty(cart);
        quantityValid = Bindings.createBooleanBinding(
                this::isQuantityValid, quantityText, selectedProduct, cart);
        // Red border only when something has been typed and it is not valid.
        quantityError = Bindings.createBooleanBinding(
                () -> !quantityText.get().isBlank() && !quantityValid.get(),
                quantityText, quantityValid);
    }

    //  state the screen binds to 

    /** @return the products shown in the product table (search results) */
    public ObservableList<Product> getProducts() { return products; }

    /** @return the cart lines */
    public ObservableList<CartLine> getCart() { return cart; }

    /** @return the product selected in the product table */
    public ObjectProperty<Product> selectedProductProperty() { return selectedProduct; }

    /** @return the text typed in the quantity field */
    public StringProperty quantityTextProperty() { return quantityText; }

    /** @return the cart total as text, for example "Total: KES 1,250.00" */
    public StringBinding totalTextProperty() { return totalText; }

    /** @return the cart total as a number */
    public BigDecimal getTotal() { return total.get(); }

    /** @return true while the cart is empty, so Checkout must be disabled */
    public BooleanBinding checkoutDisabledProperty() { return checkoutDisabled; }

    /** @return true when the quantity can be added to the cart */
    public BooleanBinding quantityValidProperty() { return quantityValid; }

    /** @return true when text has been typed and it is not a valid quantity */
    public BooleanBinding quantityErrorProperty() { return quantityError; }

    //  actions 

    /**
     * Replaces the products shown in the product table.
     *
     * @param found the products to show
     */
    public void setProducts(List<Product> found) {
        products.setAll(found);
    }

    /**
     * Adds the selected product and typed quantity to the cart. If the product
     * is already in the cart, its quantity is increased, because a sale can
     * hold only one line per product.
     *
     * @return true if the line was added, false if the quantity is not valid
     */
    public boolean addToCart() {
        if (!quantityValid.get()) {
            return false;
        }
        Product product = selectedProduct.get();
        int quantity = Integer.parseInt(quantityText.get());
        for (int i = 0; i < cart.size(); i++) {
            CartLine line = cart.get(i);
            if (line.product().id() == product.id()) {
                cart.set(i, new CartLine(product, line.quantity() + quantity));
                quantityText.set("");
                return true;
            }
        }
        cart.add(new CartLine(product, quantity));
        quantityText.set("");
        return true;
    }

    /** @param line the cart line to remove */
    public void removeLine(CartLine line) {
        cart.remove(line);
    }

    /** Empties the cart. */
    public void clearCart() {
        cart.clear();
    }

    /**
     * Builds the sale for the current cart, ready for SaleDao.saveSale().
     *
     * @param userId     the logged-in user
     * @param method     how the customer paid
     * @param mpesaCode  the M-Pesa code, or null for cash
     * @return the sale, with id 0 until it is saved
     */
    public Sale buildSale(int userId, PaymentMethod method, String mpesaCode) {
        List<SaleItem> items = new ArrayList<>();
        for (CartLine line : cart) {
            items.add(new SaleItem(line.product().id(), line.quantity(), line.lineTotal()));
        }
        return new Sale(0, userId, LocalDateTime.now(), method, mpesaCode,
                total.get(), items);
    }

    //  rules 

    /** A positive whole number that does not exceed the stock still available. */
    private boolean isQuantityValid() {
        Product product = selectedProduct.get();
        String text = quantityText.get();
        if (product == null || text == null || !text.matches("[0-9]{1,6}")) {
            return false;
        }
        int quantity = Integer.parseInt(text);
        return quantity > 0 && quantity <= product.stock() - quantityInCart(product.id());
    }

    private int quantityInCart(int productId) {
        return cart.stream()
                .filter(line -> line.product().id() == productId)
                .mapToInt(CartLine::quantity)
                .sum();
    }

    private static String formatKes(BigDecimal amount) {
        return String.format(Locale.ROOT, "KES %,.2f", amount);
    }
}