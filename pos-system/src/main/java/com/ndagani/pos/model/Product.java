package com.ndagani.pos.model;

import java.math.BigDecimal;

/** A row of the products table. */
public record Product(int id, String name, String category,
                      BigDecimal unitPrice, int stock, int reorderLevel) {

    /** @return true if the stock is at or below the reorder level */
    public boolean isLowStock() {
        return stock <= reorderLevel;
    }
}