package com.ndagani.pos.dao;

/** Thrown when a sale asks for more of a product than the shop has in stock. */
public class InsufficientStockException extends Exception {

    private final int productId;

    /**
     * @param productId the product that is short
     * @param message   a message that can be shown to the cashier
     */
    public InsufficientStockException(int productId, String message) {
        super(message);
        this.productId = productId;
    }

    /** @return the id of the product that is short */
    public int getProductId() {
        return productId;
    }
}