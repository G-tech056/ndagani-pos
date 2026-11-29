package com.ndagani.pos.model;

import java.math.BigDecimal;

/** One line of a sale: a product, its quantity and the line total. */
public record SaleItem(int productId, int quantity, BigDecimal lineTotal) { }