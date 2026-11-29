package com.ndagani.pos.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** A sale and its items. The id is 0 until the sale is saved. */
public record Sale(int id, int userId, LocalDateTime saleTime,
                   PaymentMethod paymentMethod, String mpesaCode,
                   BigDecimal total, List<SaleItem> items) { }