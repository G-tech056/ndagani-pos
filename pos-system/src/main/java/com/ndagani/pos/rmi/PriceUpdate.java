package com.ndagani.pos.rmi;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * A price change decided at head office.
 *
 * <p>This class is immutable: it is final, its fields are private and final,
 * and there are no setters. It implements Serializable so RMI can send it
 * from the server to the client.</p>
 */
public final class PriceUpdate implements Serializable {

    private static final long serialVersionUID = 1L;

    private final int productId;
    private final BigDecimal newPrice;

    /**
     * @param productId the product whose price changes
     * @param newPrice  the new unit price in KES
     */
    public PriceUpdate(int productId, BigDecimal newPrice) {
        this.productId = productId;
        this.newPrice = newPrice;
    }

    /** @return the id of the product whose price changes */
    public int getProductId() {
        return productId;
    }

    /** @return the new unit price in KES */
    public BigDecimal getNewPrice() {
        return newPrice;
    }

    @Override
    public String toString() {
        return "PriceUpdate[product=" + productId + ", newPrice=" + newPrice + "]";
    }
}