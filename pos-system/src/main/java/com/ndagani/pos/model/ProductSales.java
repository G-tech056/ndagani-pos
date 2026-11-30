package com.ndagani.pos.model;

import java.math.BigDecimal;

/** One row of the daily sales report: what one product sold on one day. */
public record ProductSales(String productName, int quantitySold, BigDecimal amountEarned) { }